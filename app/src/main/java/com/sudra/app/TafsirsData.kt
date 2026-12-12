package com.sudra.app

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray

/**
 * Tafsirs beyond the bundled Muyassar/Jalalayn, loaded lazily per book from
 * gzipped array-of-surahs assets:     * السعدي، البغوي، القرطبي، التحرير والتنوير، الوسيط، المختصر
 * (SAFI174/tafsir-json والنص الرقمي للمصحف، بيانات تفسير لكل آية).
 */
object TafsirsData {
    val books: List<Pair<String, String>> = listOf(
        "ابن كثير" to "ibnkathir",
        "الطبري" to "tabari",
        "السعدي" to "saddi",
        "البغوي" to "baghawi",
        "القرطبي" to "qurtubi",
        "التحرير والتنوير" to "tanwir",
        "الوسيط (طنطاوي)" to "wasit",
        "المختصر (الكاظمي)" to "mukhtasar",
        "روح المعاني (اللوسي)" to "alusi",
        "الموسوعة المأثورة" to "mathur",
        "أضواء البيان (الشنقيطي)" to "adwa",
        "بحر العلوم (السمرقندي)" to "samarqandi",
        "فتح القدر (الشوكاني)" to "fath",
        "أبي السعود (إرشاد العقل السليم)" to "suood",
        "أنوار التنزيل (البيضاوي)" to "baydawi",
        "الوجيز (الواحدي)" to "wajiz",
        "مختصر تفسير ابن كثير (الصابوني)" to "sabuni",
        "مفاتيح الغيب (الرازي)" to "razi",
        "مدارك التنزيل (النسفي)" to "nasafi",
        "التفسير المنير (الزحيلي)" to "manir",
        "الدور المنثور (السيوطي)" to "durr",
        "كشف التنزيل (الزمخشري)" to "kashshaf",
        "فتح البيان (القانوجي)" to "fathbayan",
        "جامع البيان (الإيجي)" to "iji",
        "فتح القدير (الشوكاني)" to "shawkani",
        "البحر المحيط (أبو حيان)" to "bahr",
        "المحرر الوجيز (ابن عطية)" to "atiyyah",
        "صفوة التفاسير (الجزائري)" to "safwa",
        "اللباب في علوم الكتاب (ابن عادل)" to "lubab",
        "زاد المسير (ابن الجوزي)" to "jawzi",
        "النكت والعيون (الماوردي)" to "mawardi",
        "نظم الدرر (البقاعي)" to "biqai",
        "تفسير ابن أبي زمنين" to "zamanin",
        "تفسير مكّي (مكّي القيسي)" to "makhi",
        "فتح الرحمن (العليمي)" to "alimi",
        "التفسير الوجيز (آل غازي)" to "alghazi"
    )

    private val mutex = Mutex()
    private val cache = HashMap<String, List<List<String>>>()

    suspend fun load(context: Context, bookKey: String) {
        if (cache.containsKey(bookKey)) return
        withContext(Dispatchers.IO) {
            mutex.withLock {
                if (cache.containsKey(bookKey)) return@withLock
                val raw = java.util.zip.GZIPInputStream(context.assets.open("tafsir/tafsir_$bookKey.json.gz"))
                    .bufferedReader().use { it.readText() }
                val root = JSONArray(raw)
                val out = ArrayList<List<String>>(root.length())
                for (i in 0 until root.length()) {
                    val row = root.getJSONArray(i)
                    val list = ArrayList<String>(row.length())
                    for (j in 0 until row.length()) list.add(row.getString(j))
                    out.add(list)
                }
                cache[bookKey] = out
            }
        }
    }

    fun isReady(bookKey: String): Boolean = cache.containsKey(bookKey)

    fun get(bookKey: String, surah: Int, ayahIdx: Int): String =
        cache[bookKey]?.getOrNull(surah - 1)?.getOrNull(ayahIdx) ?: ""
}
