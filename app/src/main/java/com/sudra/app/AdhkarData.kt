package com.sudra.app

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.zip.GZIPInputStream

data class Dhikr(val id: Int, val text: String, val count: Int)
data class AdhkarSection(val key: String, val title: String, val sub: String)

object AdhkarData {
    private val mutex = Mutex()
    private val cache = HashMap<String, List<Dhikr>>()

    val sections = listOf(
        AdhkarSection("morning_evening", "أذكار الصباح والمساء", "من حصن المسلم"),
        AdhkarSection("after_prayer", "أذكار بعد الصلاة", "من حصن المسلم"),
        AdhkarSection("sleep", "أذكار النوم", "من حصن المسلم"),
        AdhkarSection("waking", "أذكار الاستيقاظ", "من حصن المسلم"),
        AdhkarSection("home", "دخول وخروج المنزل", "من حصن المسلم"),
        AdhkarSection("food", "أذكار الطعام", "قبل وبعد الأكل"),
        AdhkarSection("travel", "أذكار السفر", "الركوب والعودة والنزول"),
        AdhkarSection("masjid", "أذكار المسجد", "الدخول والخروج وبعد الأذان"),
        AdhkarSection("friday", "أذكار الجمعة", "الكهف والصلاة على النبي وساعة الاستجابة"),
        AdhkarSection("dhikr_fadl", "فضل الذكر", "أذكار عامة من السنة الصحيحة"),
        AdhkarSection("karb", "أذكار الهم والكرب", "عند الضيق والهم من السنة الصحيحة"),
        AdhkarSection("tahara", "أذكار الطهارة", "الوضوء ودخول وخروج الخلاء"),
        AdhkarSection("mrid", "أذكار المريض والعيادة", "الشفاء والدعاء للمريض من السنة الصحيحة"),
        AdhkarSection("safar", "أذكار السفر", "دعاء الركوب والنزول والعودة من السنة الصحيحة"),
        AdhkarSection("taam", "أذكار الطعام والشراب", "بسم الله والحمد بعد الإفطار"),
        AdhkarSection("lbas", "أذكار اللباس والمنزل", "الثوب الجديد ودخول وخروج المنزل"),
        AdhkarSection("sleep", "أذكار النوم والاستيقاظ", "دعاء النوم والتسبيح والاستيقاظ من الصحيحين"),
        AdhkarSection("salah", "أذكار الصلاة", "الاستفتاح والركوع والسجود والبعد السلام من السنة الصحيحة")
    )

    suspend fun loadSection(context: Context, key: String): List<Dhikr> = withContext(Dispatchers.IO) {
        mutex.withLock {
            val c = cache[key]
            if (c != null) c
            else {
                val bytes = context.assets.open("adhkar/$key.json.gz").use { it.readBytes() }
                val text = GZIPInputStream(bytes.inputStream()).use { gz -> gz.readBytes().toString(Charsets.UTF_8) }
                val arr = JSONObject(text).getJSONArray("items")
                val out = ArrayList<Dhikr>(arr.length())
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    out.add(Dhikr(o.getInt("id"), o.getString("text"), o.optInt("count", 1)))
                }
                cache[key] = out
                out
            }
        }
    }

    // progress persistence
    private fun prefs(c: Context) = c.getSharedPreferences("adhkar", Context.MODE_PRIVATE)

    fun doneCount(context: Context, key: String, id: Int): Int =
        prefs(context).getInt("$key:$id", 0)

    fun increment(context: Context, key: String, id: Int, target: Int): Int {
        val p = prefs(context)
        val v = (p.getInt("$key:$id", 0) + 1).coerceAtMost(target)
        p.edit().putInt("$key:$id", v).apply()
        return v
    }

    fun resetDhikr(context: Context, key: String, id: Int) {
        prefs(context).edit().putInt("$key:$id", 0).apply()
    }

    fun resetSection(context: Context, key: String) {
        val p = prefs(context)
        val e = p.edit()
        val all = p.all.keys.filter { it.startsWith("$key:") }
        for (k in all) e.remove(k)
        e.apply()
    }
}
