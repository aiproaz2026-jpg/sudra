package com.sudra.app

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * غريب القرآن — bundled offline from "السراج في بيان غريب القرآن"
 * (محمد بن عبد العزيز الخضيري, dataset Muhammad95959/Tafsir-Kalimat-DB).
 * 6,107 word glosses across all 114 surahs, per-ayah lookup.
 */
object GharibData {
    private val mutex = Mutex()
    @Volatile private var cache: Map<String, List<GharibWord>>? = null

    suspend fun load(context: Context) {
        if (cache != null) return
        withContext(Dispatchers.IO) {
            mutex.withLock {
                if (cache != null) return@withLock
                val root = JSONObject(readAsset(context, "tafsir/gharib.json.gz"))
                val m = HashMap<String, List<GharibWord>>()
                val keys = root.keys()
                while (keys.hasNext()) {
                    val sk = keys.next()
                    val ayat = root.getJSONObject(sk)
                    val ak = ayat.keys()
                    while (ak.hasNext()) {
                        val key = "$sk:${ak.next()}"
                        val arr = ayat.getJSONArray(key.substringAfter(':'))
                        val list = ArrayList<GharibWord>(arr.length())
                        for (i in 0 until arr.length()) {
                            val o = arr.getJSONObject(i)
                            list.add(GharibWord(o.optString("w", ""), o.optString("t", "")))
                        }
                        m[key] = list
                    }
                }
                cache = m
            }
        }
    }

    fun ayahWords(surah: Int, ayahIdx: Int): List<GharibWord> =
        cache?.get("$surah:${ayahIdx + 1}") ?: emptyList()

    fun hasAny(): Boolean = (cache?.isNotEmpty() == true)

    private fun readAsset(context: Context, path: String): String =
        java.util.zip.GZIPInputStream(context.assets.open(path)).bufferedReader().use { it.readText() }
}

data class GharibWord(val w: String, val t: String)
