package com.sudra.app

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray

/**
 * وقفات التدبر — من «التحرير والتنوير» لابن عاشور (الوقفات التدبرية لكل آية).
 * Bundled offline (dataset tadabbur-wa-amal)، 114 سورة بعدد آيات مطابق للمصحف المضمّن، gzipped array-of-surahs.
 */
object TadabburData {
    private val mutex = Mutex()
    @Volatile private var cache: List<List<String>>? = null

    suspend fun load(context: Context) {
        if (cache != null) return
        withContext(Dispatchers.IO) {
            mutex.withLock {
                if (cache != null) return@withLock
                val raw = java.util.zip.GZIPInputStream(context.assets.open("tafsir/tadabbur.json.gz")).bufferedReader().use { it.readText() }
                val root = JSONArray(raw)
                val out = ArrayList<List<String>>(root.length())
                for (i in 0 until root.length()) {
                    val row = root.getJSONArray(i)
                    val list = ArrayList<String>(row.length())
                    for (j in 0 until row.length()) list.add(row.getString(j))
                    out.add(list)
                }
                cache = out
            }
        }
    }

    fun isReady(): Boolean = cache != null

    fun ayahTadabbur(surah: Int, ayahIdx: Int): String =
        cache?.getOrNull(surah - 1)?.getOrNull(ayahIdx) ?: ""
}
