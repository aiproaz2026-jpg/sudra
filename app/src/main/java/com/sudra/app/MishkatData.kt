package com.sudra.app

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/** موضوع من مشكاة القرآن: عنوانه وعائلته وتصنيفه ومواضع آياته في المصحف. */
data class MishkatTopic(val title: String, val fam: Int, val cat: Int, val ranges: List<List<Int>>)
data class MishkatFam(val name: String, val color: String, val cats: List<Pair<String, String>>)

/**
 * مشكاة القرآن — التقسيم الموضوعي لآيات القرآن الكريم من كتاب
 * «التفسير الموضوعي للحافظ المتقن» (دار غار حراء، دمشق): 1149 موضوعًا في
 * 7 عائلات و21 تصنيفًا تغطي آيات القرآن كلها (6236 آية برواية حفص عن عاصم)،
 * مضمّنة في التطبيق وتعمل دون إنترنت.
 */
object MishkatData {
    private val mutex = Mutex()
    @Volatile private var cache: List<MishkatTopic>? = null
    @Volatile private var fams: List<MishkatFam> = emptyList()
    @Volatile private var ayahMap: List<IntArray> = emptyList()

    suspend fun load(context: Context) {
        if (cache != null) return
        withContext(Dispatchers.IO) {
            mutex.withLock {
                if (cache != null) return@withLock
                val text = readAsset(context, "mishkat/mishkat.json.gz")
                val root = JSONObject(text)
                val fArr = root.getJSONArray("fams")
                val fList = ArrayList<MishkatFam>(fArr.length())
                for (i in 0 until fArr.length()) {
                    val f = fArr.getJSONObject(i)
                    val cArr = f.getJSONArray("cats")
                    val cats = ArrayList<Pair<String, String>>(cArr.length())
                    for (j in 0 until cArr.length()) {
                        val c = cArr.getJSONObject(j)
                        cats.add(c.getString("n") to c.getString("c"))
                    }
                    fList.add(MishkatFam(f.getString("n"), f.getString("c"), cats))
                }
                fams = fList
                val tArr = root.getJSONArray("topics")
                val tList = ArrayList<MishkatTopic>(tArr.length())
                for (i in 0 until tArr.length()) {
                    val t = tArr.getJSONObject(i)
                    val rArr = t.getJSONArray("r")
                    val rs = ArrayList<List<Int>>(rArr.length())
                    for (j in 0 until rArr.length()) {
                        val r = rArr.getJSONArray(j)
                        rs.add(listOf(r.getInt(0), r.getInt(1), r.getInt(2)))
                    }
                    tList.add(MishkatTopic(t.getString("t"), t.getInt("f"), t.getInt("c"), rs))
                }
                cache = tList
                val aArr = root.getJSONArray("ayah")
                val maps = ArrayList<IntArray>(aArr.length())
                for (i in 0 until aArr.length()) {
                    val row = aArr.getJSONArray(i)
                    val arr = IntArray(row.length())
                    for (j in 0 until row.length()) arr[j] = row.getInt(j)
                    maps.add(arr)
                }
                ayahMap = maps
            }
        }
    }

    fun ready(): Boolean = cache != null
    fun topics(): List<MishkatTopic> = cache ?: emptyList()
    fun families(): List<MishkatFam> = fams
    fun topic(idx: Int): MishkatTopic? = cache?.getOrNull(idx)
    fun famOf(idx: Int): MishkatFam? = fams.getOrNull(idx)

    /** عدد الآيات التي يغطيها الموضوع في المصحف. */
    fun ayahCount(t: MishkatTopic): Int {
        var n = 0
        for (r in t.ranges) n += r[2] - r[1] + 1
        return n
    }

    fun topicOf(surah: Int, ayah: Int): MishkatTopic? {
        val row = ayahMap.getOrNull(surah - 1) ?: return null
        val idx = row.getOrNull(ayah - 1) ?: return null
        return if (idx >= 0) cache?.getOrNull(idx) else null
    }

    /** نص الآية كما هي في المصحف. */
    fun ayahText(surah: Int, ayah: Int): String {
        val s = QuranData.surahByNum[surah] ?: return ""
        val idx = ayah - 1
        return if (idx in s.ayahs.indices) s.ayahs[idx].text else ""
    }

    fun label(surah: Int, from: Int, to: Int): String =
        "سورة " + (QuranData.surahByNum[surah]?.name ?: surah.toString()) +
            " : " + (if (from == to) arNum(from) else arNum(from) + "-" + arNum(to))

    private fun readAsset(context: Context, path: String): String =
        java.util.zip.GZIPInputStream(context.assets.open(path)).bufferedReader().use { it.readText() }
}
