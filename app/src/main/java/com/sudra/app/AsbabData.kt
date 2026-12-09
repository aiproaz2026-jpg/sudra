package com.sudra.app

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * أسباب النزول — bundled offline from "صحيح أسباب النزول دراسة حديثية"
 * (إبراهيم محمد العلي; open dataset mostafaahmed97/asbab-al-nuzul-dataset).
 * 276 ayah occasions across 50 surahs, per-ayah lookup.
 */
object AsbabData {
    private val mutex = Mutex()
    @Volatile private var cache: Map<String, List<String>>? = null
    @Volatile private var counts: Map<Int, Int>? = null

    suspend fun load(context: Context) {
        if (cache != null) return
        withContext(Dispatchers.IO) {
            mutex.withLock {
                if (cache != null) return@withLock
                val root = JSONObject(readAsset(context, "asbab/asbab.json.gz"))
                val m = LinkedHashMap<String, List<String>>()
                val keys = root.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val arr = root.getJSONArray(k)
                    val list = ArrayList<String>(arr.length())
                    for (i in 0 until arr.length()) list.add(arr.getString(i))
                    m[k] = list
                }
                val c = HashMap<Int, Int>()
                for (k in m.keys) {
                    val s = k.substringBefore(':').toInt()
                    c[s] = (c[s] ?: 0) + 1
                }
                cache = m
                counts = c
            }
        }
    }

    fun asbabFor(surah: Int, ayah: Int): List<String> = cache?.get("$surah:$ayah") ?: emptyList()

    fun hasAny(): Boolean = (cache?.isNotEmpty() == true)

    /** Surah number -> count of ayat with asbab, sorted by surah number. */
    fun surahCounts(): List<Pair<Int, Int>> =
        (counts ?: emptyMap()).entries.map { it.key to it.value }.sortedBy { it.first }

    fun countFor(surah: Int): Int = counts?.get(surah) ?: 0

    private fun readAsset(context: Context, path: String): String =
        java.util.zip.GZIPInputStream(context.assets.open(path)).bufferedReader().use { it.readText() }
}
