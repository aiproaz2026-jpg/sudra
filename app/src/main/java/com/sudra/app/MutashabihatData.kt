package com.sudra.app

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray

/** موضع متشابهات: الآية المصدر (قد تكون مقطعًا متصلًا) وآياتها المشابهة. */
data class MutRef(val surah: Int, val ayah: Int)
data class MutItem(val src: List<MutRef>, val muts: List<List<MutRef>>, val ctx: Int)
data class MutSurah(val surah: Int, val items: List<MutItem>)

/**
 * متشابهات القرآن الكريم — المواضع المتشابهة لفظيًا التي يلتبس عليها الحفاظ.
 * المصدر: مجموعة بيانات مفتوحة مبنية على عمل القارئ إدريس الأقصى (رخصة CC0)،
 * 1348 موضعًا في 82 سورة، مضمّنة في التطبيق وتعمل دون إنترنت.
 */
object MutashabihatData {
    private val mutex = Mutex()
    @Volatile private var cache: List<MutSurah>? = null
    @Volatile private var counts: Map<Int, Int>? = null

    private fun ref(arr: JSONArray): MutRef =
        MutRef(arr.getInt(0), arr.getInt(1))

    suspend fun load(context: Context) {
        if (cache != null) return
        withContext(Dispatchers.IO) {
            mutex.withLock {
                if (cache != null) return@withLock
                val text = readAsset(context, "mutashabihat/mut.json.gz")
                val root = JSONArray(text)
                val list = ArrayList<MutSurah>(root.length())
                val c = HashMap<Int, Int>()
                for (i in 0 until root.length()) {
                    val o = root.getJSONObject(i)
                    val surahNum = o.getInt("s")
                    val arr = o.getJSONArray("items")
                    val items = ArrayList<MutItem>(arr.length())
                    for (j in 0 until arr.length()) {
                        val it = arr.getJSONObject(j)
                        val srcArr = it.getJSONArray("src")
                        val src = (0 until srcArr.length()).map { ref(srcArr.getJSONArray(it)) }
                        val mutsArr = it.getJSONArray("muts")
                        val muts = (0 until mutsArr.length()).map { g ->
                            val gArr = mutsArr.getJSONArray(g)
                            (0 until gArr.length()).map { ref(gArr.getJSONArray(it)) }
                        }
                        items.add(MutItem(src = src, muts = muts, ctx = it.optInt("ctx", 0)))
                    }
                    list.add(MutSurah(surahNum, items))
                    c[surahNum] = items.size
                }
                cache = list
                counts = c
            }
        }
    }

    fun ready(): Boolean = cache != null
    fun surahs(): List<MutSurah> = cache ?: emptyList()
    fun surah(n: Int): MutSurah? = cache?.firstOrNull { it.surah == n }
    fun itemsFor(surah: Int, ayah: Int): List<MutItem> =
        surah(surah)?.items?.filter { item -> item.src.any { it.surah == surah && it.ayah == ayah } } ?: emptyList()

    fun surahCounts(): List<Pair<Int, Int>> =
        (counts ?: emptyMap()).entries.map { it.key to it.value }.sortedBy { it.first }

    fun total(): Int = (counts ?: emptyMap()).values.sum()

    /** نص الآية مع سطر السياق إن طُلب (الآية السابقة أو التالية). */
    fun ayahText(surah: Int, ayah: Int, ctx: Int): String {
        val s = QuranData.surahByNum[surah] ?: return ""
        val idx = ayah - 1
        if (idx !in s.ayahs.indices) return ""
        var t = s.ayahs[idx].text
        when (ctx) {
            1 -> if (idx > 0) t = s.ayahs[idx - 1].text + " " + t
            2 -> if (idx + 1 < s.ayahs.size) t = t + " " + s.ayahs[idx + 1].text
        }
        return t
    }

    private fun readAsset(context: Context, path: String): String =
        java.util.zip.GZIPInputStream(context.assets.open(path)).bufferedReader().use { it.readText() }

    fun label(r: MutRef): String = "سورة " + (QuranData.surahByNum[r.surah]?.name ?: r.surah.toString()) + " : " + arNum(r.ayah)
}
