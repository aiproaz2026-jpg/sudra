package com.sudra.app

import android.content.Context
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * المصحف الملوّن (تجويد) — tajweed rule annotations for every ayah, bundled offline
 * from cpfair/quran-tajweed (CC-BY 4.0, built on the Tanzil Uthmani Hafs text,
 * pause-and-sajdah variant). Each ayah carries its Tanzil source text and the
 * rule spans as codepoint ranges, so coloring is index-exact.
 */
object TajweedData {
    data class Seg(val rule: String, val start: Int, val end: Int)

    val palette: Map<String, Color> = mapOf(
        "madd_2" to Color(0xFFF44336),
        "madd_muttasil" to Color(0xFFF44336),
        "madd_munfasil" to Color(0xFFE91E63),
        "madd_246" to Color(0xFF9CCC65),
        "madd_6" to Color(0xFFBA68C8),
        "qalqalah" to Color(0xFF42A5F5),
        "iqlab" to Color(0xFF4DD0E1),
        "ghunnah" to Color(0xFFFFB74D),
        "ikhfa" to Color(0xFFF48FB1),
        "idghaam_ghunnah" to Color(0xFF66BB6A),
        "idghaam_no_ghunnah" to Color(0xFF66BB6A),
        "idghaam_shafawi" to Color(0xFF66BB6A),
        "ikhfa_shafawi" to Color(0xFF66BB6A),
        "idghaam_mutajanisayn" to Color(0xFF66BB6A),
        "idghaam_mutaqaribayn" to Color(0xFF66BB6A),
        "hamzat_wasl" to Color(0xFF9E9E9E),
        "silent" to Color(0xFF9E9E9E),
        "lam_shamsiyyah" to Color(0xFF9E9E9E)
    )

    val legend: List<Pair<String, String>> = listOf(
        "madd_2" to "مد طبيعي",
        "madd_muttasil" to "مد واجب متصل",
        "madd_munfasil" to "مد منفصل",
        "madd_246" to "مد عارض للسكون",
        "madd_6" to "مد لازم",
        "qalqalah" to "قلقلة",
        "iqlab" to "إقلاب",
        "ghunnah" to "غنّة",
        "ikhfa" to "إخفاء",
        "idghaam_ghunnah" to "إدغام بغنّة",
        "idghaam_no_ghunnah" to "إدغام بلا غنّة",
        "idghaam_shafawi" to "إدغام شفوي",
        "ikhfa_shafawi" to "إخفاء شفوي",
        "idghaam_mutajanisayn" to "إدغام متجانسين",
        "idghaam_mutaqaribayn" to "إدغام متقاربين",
        "hamzat_wasl" to "همزة وصل",
        "silent" to "حرف لا يُنطق",
        "lam_shamsiyyah" to "لام شمسية"
    )

    fun colorFor(rule: String): Color? = palette[rule]

    private val mutex = Mutex()
    @Volatile private var cache: Map<String, Pair<String, List<Seg>>>? = null

    suspend fun load(context: Context) {
        if (cache != null) return
        withContext(Dispatchers.IO) {
            mutex.withLock {
                if (cache != null) return@withLock
                val raw = java.util.zip.GZIPInputStream(context.assets.open("tajweed/tajweed.json.gz"))
                    .bufferedReader().use { it.readText() }
                val root = JSONObject(raw)
                val m = HashMap<String, Pair<String, List<Seg>>>(root.length())
                val keys = root.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val obj = root.getJSONObject(k)
                    val text = obj.getString("t")
                    val arr = obj.getJSONArray("a")
                    val segs = ArrayList<Seg>(arr.length())
                    for (i in 0 until arr.length()) {
                        val parts = arr.getString(i).split(':')
                        if (parts.size != 2) continue
                        val range = parts[1].split('-')
                        if (range.size != 2) continue
                        segs.add(Seg(parts[0], range[0].toInt(), range[1].toInt()))
                    }
                    m[k] = text to segs
                }
                cache = m
            }
        }
    }

    fun ready(): Boolean = cache != null

    fun text(surah: Int, ayah: Int): String? = cache?.get("$surah:$ayah")?.first

    fun segments(surah: Int, ayah: Int): List<Seg> = cache?.get("$surah:$ayah")?.second ?: emptyList()
}
