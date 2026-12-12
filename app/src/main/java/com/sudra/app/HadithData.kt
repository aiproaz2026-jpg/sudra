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

    val translationLangs = mapOf(
        "en" to "الإنجليزية",
        "fra" to "الفرنسية",
        "tur" to "التركية",
        "urd" to "الأردية",
        "ind" to "الإندونيسية",
        "rus" to "الروسية"
    )

    // اللغات المتوفرة لكل كتاب (ملفات trans_<lang>_<key>.json.gz)
    val transLangsFor: Map<String, List<String>> = mapOf(
        "bukhari" to listOf("en", "fra", "tur", "urd", "ind", "rus"),
        "muslim" to listOf("en", "fra", "tur", "urd"),
        "nasai" to listOf("en", "fra", "ind"),
        "abudawud" to listOf("en", "fra", "tur", "urd", "ind", "rus"),
        "ibnmajah" to listOf("en", "fra", "tur", "urd", "ind"),
        "tirmidhi" to listOf("en", "tur", "urd", "ind"),
        "malik" to listOf("en"),
        "nawawi" to listOf("en", "fra", "tur"),
        "qudsi" to listOf("en", "fra"),
        "dehlawi" to listOf("en", "fra")
    )

    suspend fun loadTranslations(context: Context, key: String, lang: String = "en"): List<String> = withContext(Dispatchers.IO) {
        mutex.withLock {
            val ck = lang + ":" + key
            val cached = transCache[ck]
            if (cached != null) {
                cached
            } else {
                try {
                    val bytes = context.assets.open("hadith/trans_" + lang + "_" + key + ".json.gz").use { it.readBytes() }
                    val text = GZIPInputStream(bytes.inputStream()).use { gz ->
                        gz.readBytes().toString(Charsets.UTF_8)
                    }
                    val arr = JSONArray(text)
                    val list = ArrayList<String>(arr.length())
                    for (i in 0 until arr.length()) list.add(arr.getString(i))
                    transCache[ck] = list
                    list
                } catch (e: Exception) {
                    ArrayList()
                }
            }
        }
    }

    fun transFor(key: String, idx: Int, lang: String = "en"): String = transCache[lang + ":" + key]?.getOrNull(idx) ?: ""
    fun transReady(key: String, lang: String = "en"): Boolean = transCache.containsKey(lang + ":" + key)

    private val secCache = HashMap<String, List<Triple<String, Int, Int>>>()

    suspend fun loadSections(context: Context, key: String): List<Triple<String, Int, Int>> = withContext(Dispatchers.IO) {
        mutex.withLock {
            secCache[key] ?: run {
                try {
                    val bytes = context.assets.open("hadith/sections_" + key + ".json.gz").use { it.readBytes() }
                    val text = GZIPInputStream(bytes.inputStream()).use { gz ->
                        gz.readBytes().toString(Charsets.UTF_8)
                    }
                    val obj = JSONObject(text)
                    val arr = obj.getJSONArray("groups")
                    val list = ArrayList<Triple<String, Int, Int>>()
                    for (i in 0 until arr.length()) {
                        val g = arr.getJSONObject(i)
                        list.add(Triple(g.getString("n"), g.getInt("from"), g.getInt("to")))
                    }
                    secCache[key] = list
                    list
                } catch (e: Exception) {
                    emptyList()
                }
            }
        }
    }

    private val gradeCache = HashMap<String, List<List<List<String>>>>()

    suspend fun loadGrades(context: Context, key: String): List<List<List<String>>> = withContext(Dispatchers.IO) {
        mutex.withLock {
            gradeCache[key] ?: run {
                try {
                    val bytes = context.assets.open("hadith/grades_" + key + ".json.gz").use { it.readBytes() }
                    val text = GZIPInputStream(bytes.inputStream()).use { gz ->
                        gz.readBytes().toString(Charsets.UTF_8)
                    }
                    val arr = JSONArray(text)
                    val out = ArrayList<List<List<String>>>()
                    for (i in 0 until arr.length()) {
                        val it = arr.getJSONArray(i)
                        val list = ArrayList<List<String>>()
                        for (j in 0 until it.length()) {
                            val e = it.getJSONArray(j)
                            list.add(listOf(e.getString(0), e.getString(1)))
                        }
                        out.add(list)
                    }
                    gradeCache[key] = out
                    out
                } catch (e: Exception) {
                    emptyList()
                }
            }
        }
    }

    fun gradesFor(key: String, idx: Int): List<List<String>> = gradeCache[key]?.getOrNull(idx) ?: emptyList()

    fun secNameFor(key: String, idx: Int): String {
        val l = secCache[key] ?: return ""
        var lo = 0
        var hi = l.size - 1
        while (lo <= hi) {
            val m = (lo + hi) / 2
            val g = l[m]
            if (idx < g.second) hi = m - 1
            else if (idx > g.third) lo = m + 1
            else return g.first
        }
        return ""
    }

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
