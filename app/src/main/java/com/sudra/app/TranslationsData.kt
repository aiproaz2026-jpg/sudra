package com.sudra.app

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray

/**
 * Official multi-language Quran translations, bundled offline as gzipped
 * array-of-surahs assets (api.alquran.cloud translation editions, per-ayah):
 * Saheeh International, Pickthall (EN), Hamidullah (FR), Cortes (ES),
 * Kuliev (RU), Diyanet (TR), Jalandhry (UR), Indonesian MRA (ID),
 * Muhiuddin Khan (BN), Farooq/Nadwi (HI), Fooladvand (FA), Abu Rida (DE), Ma Jian (ZH).
 */
object TranslationsData {
    data class TransBook(val label: String, val key: String)

    val books: List<TransBook> = listOf(
        TransBook("الإنجليزية · سعيد الدولي", "en_sahih"),
        TransBook("الإنجليزية · بيكثال", "en_pickthall"),
        TransBook("الفرنسية · حميد الله", "fr_hamidullah"),
        TransBook("الإسبانية · كورتيس", "es_cortes"),
        TransBook("الروسية · كولييف", "ru_kuliev"),
        TransBook("التركية · ديانت", "tr_diyanet"),
        TransBook("الأوردية · جالندري", "ur_jalandhry"),
        TransBook("الإندونيسية · وزارة الشؤون الدينية", "id_indonesian"),
        TransBook("البنغالية · مهي الدين خان", "bn_bengali"),
        TransBook("الهندية · فاروق خان وندي", "hi_hindi"),
        TransBook("الفارسية · فولادوند", "fa_fooladvand"),
        TransBook("الألمانية · أبو ريدة", "de_aburida"),
        TransBook("الصينية · ما جيان", "zh_jian"),
        TransBook("الإنجليزية · هلالي-خان", "en_hilali"),
        TransBook("الإيطالية · بيكاردو", "it_piccardo"),
        TransBook("الهولندية · كيزار", "nl_keyzer"),
        TransBook("الأذرية · ممد علييف", "az_mammadaliyev"),
        TransBook("البوسنية · كوركوت", "bs_korkut"),
        TransBook("اليابانية · الجمعية الإسلامية اليابانية", "ja_japanese"),
        TransBook("الكورية · الجمعية الإسلامية الكورية", "ko_korean"),
        TransBook("الفارسية · مكارم شيرازي", "fa_makarem")
    )

    private val mutex = Mutex()
    private val cache = HashMap<String, List<List<String>>>()

    suspend fun load(context: Context, bookKey: String) {
        if (cache.containsKey(bookKey)) return
        withContext(Dispatchers.IO) {
            mutex.withLock {
                if (cache.containsKey(bookKey)) return@withLock
                val raw = java.util.zip.GZIPInputStream(context.assets.open("tafsir/trans_$bookKey.json.gz"))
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
