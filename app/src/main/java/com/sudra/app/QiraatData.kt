package com.sudra.app

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class QiraatVariant(val text: String, val who: String, val desc: String)
data class QiraatItem(
    val surah: Int,
    val ayah: Int,
    val word: String,
    val context: String,
    val variants: List<QiraatVariant>,
    val ref: String,
    val chk: String
)
data class QiraatSurah(val surah: Int, val source: String, val items: List<QiraatItem>)

/**
 * القراءات العشر — مواضع الخلاف في كلمات المصحف (فرش الحروف) لكل القراء العشرين.
 * المصدر: "النشر في القراءات العشر" لابن الجزري، تحقيق الذهبي (مجموعة بيانات مفتوحة)،
 * مع تصنيف تحقق لكل موضع. 2270 موضعًا مضمّنة في التطبيق وتعمل دون إنترنت.
 */
object QiraatData {
    private val mutex = Mutex()
    @Volatile private var cache: List<QiraatSurah>? = null
    @Volatile private var counts: Map<Int, Int>? = null

    suspend fun load(context: Context) {
        if (cache != null) return
        withContext(Dispatchers.IO) {
            mutex.withLock {
                if (cache != null) return@withLock
                val text = readAsset(context, "qiraat/qiraat.json.gz")
                val root = JSONArray(text)
                val list = ArrayList<QiraatSurah>(root.length())
                val c = HashMap<Int, Int>()
                for (i in 0 until root.length()) {
                    val o = root.getJSONObject(i)
                    val surahNum = o.getInt("s")
                    val arr = o.getJSONArray("items")
                    val items = ArrayList<QiraatItem>(arr.length())
                    for (j in 0 until arr.length()) {
                        val it = arr.getJSONObject(j)
                        val vArr = it.getJSONArray("v")
                        val variants = ArrayList<QiraatVariant>(vArr.length())
                        for (k in 0 until vArr.length()) {
                            val v = vArr.getJSONObject(k)
                            variants.add(
                                QiraatVariant(
                                    text = v.optString("t", ""),
                                    who = v.optString("who", ""),
                                    desc = v.optString("d", "")
                                )
                            )
                        }
                        items.add(
                            QiraatItem(
                                surah = surahNum,
                                ayah = it.getInt("a"),
                                word = it.optString("w", ""),
                                context = it.optString("ctx", ""),
                                variants = variants,
                                ref = it.optString("ref", ""),
                                chk = it.optString("chk", "")
                            )
                        )
                    }
                    list.add(QiraatSurah(surahNum, o.optString("src", ""), items))
                    c[surahNum] = items.size
                }
                cache = list
                counts = c
            }
        }
    }

    fun ready(): Boolean = cache != null
    fun surahs(): List<QiraatSurah> = cache ?: emptyList()
    fun surah(n: Int): QiraatSurah? = cache?.firstOrNull { it.surah == n }
    fun itemsFor(surah: Int, ayah: Int): List<QiraatItem> =
        surah(surah)?.items?.filter { it.ayah == ayah } ?: emptyList()

    fun surahCounts(): List<Pair<Int, Int>> =
        (counts ?: emptyMap()).entries.map { it.key to it.value }.sortedBy { it.first }

    fun countFor(surah: Int): Int = counts?.get(surah) ?: 0
    fun total(): Int = counts?.values?.sum() ?: 0

    private fun readAsset(context: Context, path: String): String =
        java.util.zip.GZIPInputStream(context.assets.open(path)).bufferedReader().use { it.readText() }
}
