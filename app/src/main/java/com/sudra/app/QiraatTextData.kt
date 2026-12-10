package com.sudra.app

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class QiraatRiwaya(val key: String, val name: String, val src: String)

/**
 * نص الراوية الكامل للقراءات المضمّنة (6236 آية لكل رواية، دون إنترنت).
 * حفص عن عاصم هو المصحف المعتمد، ومعه تسع روايات أخرى بنصها الكامل
 * (ورش، قالون، شعبة، البزي، قنبل، السوسي، اللاون السوسي، الدوري، اللاون الدوري).
 * المصدر: طنجيل / fawazahmed0 Quran-API — نصوص متناسقة حرفيًا مع المصحف.
 */
object QiraatTextData {
    val riwayat = listOf(
        QiraatRiwaya("hafs", "حفص عن عاصم", "المصحف المعتمد"),
        QiraatRiwaya("warsh", "ورش عن نافع", "المدينة"),
        QiraatRiwaya("qaloon", "قالون عن نافع", "المدينة"),
        QiraatRiwaya("bazz", "البزي عن ابن كثير", "مكة"),
        QiraatRiwaya("qumbul", "قنبل عن ابن كثير", "مكة"),
        QiraatRiwaya("shouba", "شعبة عن عاصم", "البصرة"),
        QiraatRiwaya("soosi", "السوسي عن أبي عمرو", "البصرة"),
        QiraatRiwaya("soosinonun", "السوسي بلا إدغام (اللاون)", "البصرة"),
        QiraatRiwaya("doori", "الدوري عن أبي عمرو", "البصرة"),
        QiraatRiwaya("doorinonun", "الدوري بلا إدغام (اللاون)", "البصرة")
    )

    private val mutex = Mutex()
    private val cache = HashMap<String, List<List<String>>>()

    suspend fun load(context: Context, key: String) {
        withContext(Dispatchers.IO) {
            mutex.withLock {
                if (cache.containsKey(key)) return@withLock
                val text: List<List<String>> = if (key == "hafs") {
                    val root = JSONObject(readAsset(context, "quran_hafs.json"))
                    val arr = root.getJSONArray("surahs")
                    (0 until arr.length()).map { i ->
                        val a = arr.getJSONObject(i).getJSONArray("ayahs")
                        (0 until a.length()).map { j -> a.getJSONArray(j).getString(5) }
                    }
                } else {
                    val root = JSONArray(readAsset(context, "qiraat/texts/qt_$key.json.gz"))
                    (0 until root.length()).map { i ->
                        val a = root.getJSONArray(i)
                        (0 until a.length()).map { j -> a.getString(j) }
                    }
                }
                cache[key] = text
            }
        }
    }

    fun isReady(key: String): Boolean = cache.containsKey(key)

    fun ayahText(key: String, surah: Int, ayah: Int): String? =
        cache[key]?.getOrNull(surah - 1)?.getOrNull(ayah - 1)

    /** ينزع التشكيل وعلامات الحذف والـRLE ويوحّد الألف لمقارنة الكلمات بين الروايات. */
    fun normalize(s: String): String {
        val sb = StringBuilder(s.length)
        for (c in s) {
            val cp = c.code
            val isMark = (cp in 0x064B..0x065F) || cp == 0x0670 || cp == 0x0640 ||
                (cp in 0x06D6..0x06ED) || (cp in 0x200B..0x200F) || cp == 0x0610 ||
                cp == 0x0611 || cp == 0x0612 || cp == 0x0613 || cp == 0x0614 ||
                cp == 0x064E || cp == 0xFEFF
            if (isMark) continue
            when (cp) {
                0x0671, 0x0622, 0x0623, 0x0625 -> sb.append('ا')
                else -> sb.append(c)
            }
        }
        return sb.toString().trim()
    }

    /**
     * يعيد مواضع الكلمات المختلفة عن حفص، أو null لو عدد الكلمات مختلف فلا يلزم تظليل.
     */
    fun diffAgainstHafs(key: String, surah: Int, ayah: Int): List<Int>? {
        val base = ayahText("hafs", surah, ayah)?.split(' ')?.map { normalize(it) } ?: return null
        val other = ayahText(key, surah, ayah)?.split(' ')?.map { normalize(it) } ?: return null
        if (base.size != other.size) return null
        val idx = ArrayList<Int>()
        for (i in base.indices) {
            if (base[i] != other[i]) {
                idx.add(i)
            }
        }
        return if (idx.size == base.size) null else idx
    }

    private fun readAsset(context: Context, path: String): String =
        java.util.zip.GZIPInputStream(context.assets.open(path)).bufferedReader().use { it.readText() }
}
