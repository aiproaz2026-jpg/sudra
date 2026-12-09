package com.sudra.app

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.zip.GZIPInputStream

data class HadithCollection(val key: String, val title: String, val count: Int)

data class HadithHit(
    val collectionKey: String,
    val collectionTitle: String,
    val number: Int,
    val text: String
)

object HadithData {
    private val mutex = Mutex()
    private val cache = LinkedHashMap<String, List<String>>()

    val collections = listOf(
        HadithCollection("nawawi", "الأربعون النووية", 42),
        HadithCollection("qudsi", "الأحاديث القدسية", 40),
        HadithCollection("dehlawi", "حديث حياتي (الدهلوي)", 40),
        HadithCollection("bukhari", "صحيح البخاري", 7554),
        HadithCollection("muslim", "صحيح مسلم", 7360),
        HadithCollection("nasai", "سنن النسائي", 5672),
        HadithCollection("abudawud", "سنن أبي داود", 5272),
        HadithCollection("ibnmajah", "سنن ابن ماجه", 4336),
        HadithCollection("tirmidhi", "جامع الترمذي", 3889),
        HadithCollection("malik", "موطأ الإمام مالك", 1829)
    )

    private val transCache = HashMap<String, List<String>>()

    suspend fun loadTranslations(context: Context, key: String): List<String> = withContext(Dispatchers.IO) {
        mutex.withLock {
            val cached = transCache[key]
            if (cached != null) {
                cached
            } else {
                val bytes = context.assets.open("hadith/trans_en_" + key + ".json.gz").use { it.readBytes() }
                val text = GZIPInputStream(bytes.inputStream()).use { gz ->
                    gz.readBytes().toString(Charsets.UTF_8)
                }
                val arr = JSONArray(text)
                val list = ArrayList<String>(arr.length())
                for (i in 0 until arr.length()) list.add(arr.getString(i))
                transCache[key] = list
                list
            }
        }
    }

    fun transFor(key: String, idx: Int): String = transCache[key]?.getOrNull(idx) ?: ""
    fun transReady(key: String): Boolean = transCache.containsKey(key)

    suspend fun loadCollection(context: Context, key: String): List<String> = withContext(Dispatchers.IO) {
        mutex.withLock {
            val cached = cache[key]
            if (cached != null) {
                cached
            } else {
                val bytes = context.assets.open("hadith/" + key + ".json.gz").use { it.readBytes() }
                val text = GZIPInputStream(bytes.inputStream()).use { gz ->
                    gz.readBytes().toString(Charsets.UTF_8)
                }
                val arr = JSONObject(text).getJSONArray("hadiths")
                val list = ArrayList<String>(arr.length())
                for (i in 0 until arr.length()) list.add(arr.getString(i))
                cache[key] = list
                if (cache.size > 2) {
                    val iter = cache.entries.iterator()
                    iter.next()
                    iter.remove()
                }
                list
            }
        }
    }

    suspend fun searchAll(context: Context, query: String, maxResults: Int): List<HadithHit> = withContext(Dispatchers.IO) {
        val nq = normalizeAr(query)
        val out = ArrayList<HadithHit>()
        if (nq.length < 2) {
            out
        } else {
            outer@ for (c in collections) {
                val hads = loadCollection(context, c.key)
                for (i in hads.indices) {
                    if (out.size >= maxResults) break@outer
                    if (normalizeAr(hads[i]).contains(nq)) {
                        out.add(HadithHit(c.key, c.title, i + 1, hads[i]))
                    }
                }
            }
            out
        }
    }

    fun titleFor(key: String): String {
        return collections.firstOrNull { it.key == key }?.title ?: key
    }
}
