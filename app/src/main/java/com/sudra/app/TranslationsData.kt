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
 * Kuliev (RU), Diyanet (TR).
 */
object TranslationsData {
    data class TransBook(val label: String, val key: String)

    val books: List<TransBook> = listOf(
        TransBook("الإنجليزية · سعيد الدولي", "en_sahih"),
        TransBook("الإنجليزية · بيكثال", "en_pickthall"),
        TransBook("الفرنسية · حميد الله", "fr_hamidullah"),
        TransBook("الإسبانية · كورتيس", "es_cortes"),
        TransBook("الروسية · كولييف", "ru_kuliev"),
        TransBook("التركية · ديانت", "tr_diyanet")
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
