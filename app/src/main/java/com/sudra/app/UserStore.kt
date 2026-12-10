package com.sudra.app

import android.content.Context
import android.content.SharedPreferences

object UserStore {
    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.getSharedPreferences("sudra_prefs", Context.MODE_PRIVATE)
    }

    var lastSurah: Int
        get() = prefs.getInt("last_surah", 0)
        set(value) { prefs.edit().putInt("last_surah", value).apply() }

    var lastAyah: Int
        get() = prefs.getInt("last_ayah", 0)
        set(value) { prefs.edit().putInt("last_ayah", value).apply() }

    var fontSp: Int
        get() = prefs.getInt("font_sp", 22)
        set(value) { prefs.edit().putInt("font_sp", value).apply() }

    var fontChoice: Int
        get() = prefs.getInt("font_choice", 0)
        set(value) { prefs.edit().putInt("font_choice", value).apply() }

    /** خط الواجهة العامة: 0 كايرو (الافتراضي) / 1 رقعة / 2 كوفي. */
    var uiFontChoice: Int
        get() = prefs.getInt("ui_font_choice", 0)
        set(value) { prefs.edit().putInt("ui_font_choice", value).apply() }

    var dailyAyahOn: Boolean
        get() = prefs.getBoolean("daily_ayah_on", false)
        set(value) { prefs.edit().putBoolean("daily_ayah_on", value).apply() }

    var dailyAyahHour: Int
        get() = prefs.getInt("daily_ayah_hour", 7)
        set(value) { prefs.edit().putInt("daily_ayah_hour", value).apply() }

    var dailyAyahMinute: Int
        get() = prefs.getInt("daily_ayah_minute", 0)
        set(value) { prefs.edit().putInt("daily_ayah_minute", value).apply() }

    /** تصدير كل إعدادات وبيانات المستخدم كسلسلة JSON (فواصل، ملاحظات، حفظ، إعدادات). */
    fun exportJson(): String {
        val arr = org.json.JSONArray()
        for ((k, v) in prefs.all) {
            val o = org.json.JSONObject()
            o.put("k", k)
            when (v) {
                is Int -> { o.put("t", "i"); o.put("v", v) }
                is Boolean -> { o.put("t", "b"); o.put("v", v) }
                is String -> { o.put("t", "s"); o.put("v", v) }
                is Long -> { o.put("t", "l"); o.put("v", v) }
                is Float -> { o.put("t", "f"); o.put("v", v.toDouble()) }
                is Set<*> -> { o.put("t", "set"); o.put("v", org.json.JSONArray((v as Set<String>).toList())) }
                else -> continue
            }
            arr.put(o)
        }
        val root = org.json.JSONObject()
        root.put("app", "sudra")
        root.put("v", 1)
        root.put("prefs", arr)
        return root.toString()
    }

    /** استيراد نسخة احتياطية: يدمج المفاتيح ويُرجع عدد ما استُورد، أو -1 لو الملف غير صالح. */
    fun importJson(json: String): Int {
        val root = org.json.JSONObject(json)
        val arr = root.optJSONArray("prefs") ?: return -1
        val e = prefs.edit()
        var n = 0
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val k = o.getString("k")
            when (o.getString("t")) {
                "i" -> e.putInt(k, o.getInt("v"))
                "b" -> e.putBoolean(k, o.getBoolean("v"))
                "s" -> e.putString(k, o.getString("v"))
                "l" -> e.putLong(k, o.getLong("v"))
                "f" -> e.putFloat(k, o.getDouble("v").toFloat())
                "set" -> {
                    val a2 = o.getJSONArray("v")
                    val set = HashSet<String>()
                    for (j in 0 until a2.length()) set.add(a2.getString(j))
                    e.putStringSet(k, set)
                }
            }
            n++
        }
        e.apply()
        return n
    }

    var themeIndex: Int
        get() = prefs.getInt("theme_index", 0)
        set(value) { prefs.edit().putInt("theme_index", value).apply() }

    var cityIndex: Int
        get() = prefs.getInt("city_index", 0)
        set(value) { prefs.edit().putInt("city_index", value).apply() }

    var prayerMethod: Int
        get() = prefs.getInt("prayer_method", 0)
        set(value) { prefs.edit().putInt("prayer_method", value).apply() }

    var prayerAlerts: Boolean
        get() = prefs.getBoolean("prayer_alerts", false)
        set(value) { prefs.edit().putBoolean("prayer_alerts", value).apply() }

    var prayerPreAlert: Int
        get() = prefs.getInt("prayer_pre_alert", 0)
        set(value) { prefs.edit().putInt("prayer_pre_alert", value).apply() }

    var adhkarAlerts: Boolean
        get() = prefs.getBoolean("adhkar_alerts", false)
        set(value) { prefs.edit().putBoolean("adhkar_alerts", value).apply() }

    var adhkarMorningMin: Int
        get() = prefs.getInt("adhkar_morning_min", 420)
        set(value) { prefs.edit().putInt("adhkar_morning_min", value).apply() }

    var adhkarEveningMin: Int
        get() = prefs.getInt("adhkar_evening_min", 1020)
        set(value) { prefs.edit().putInt("adhkar_evening_min", value).apply() }

    var hadithAlerts: Boolean
        get() = prefs.getBoolean("hadith_alerts", false)
        set(value) { prefs.edit().putBoolean("hadith_alerts", value).apply() }

    var hadithHour: Int
        get() = prefs.getInt("hadith_hour", 7)
        set(value) { prefs.edit().putInt("hadith_hour", value).apply() }

    var hadithMinute: Int
        get() = prefs.getInt("hadith_minute", 0)
        set(value) { prefs.edit().putInt("hadith_minute", value).apply() }

    var tasbihCount: Int
        get() = prefs.getInt("tasbih_count", 0)
        set(value) { prefs.edit().putInt("tasbih_count", value).apply() }

    var tasbihTarget: Int
        get() = prefs.getInt("tasbih_target", 33)
        set(value) { prefs.edit().putInt("tasbih_target", value).apply() }

    var tasbihTotal: Int
        get() = prefs.getInt("tasbih_total", 0)
        set(value) { prefs.edit().putInt("tasbih_total", value).apply() }

    var wirdTarget: Int
        get() = prefs.getInt("wird_target", 0)
        set(value) { prefs.edit().putInt("wird_target", value).apply() }

    // ---- سجل القراءة ----
    private fun readLogJson(): org.json.JSONObject {
        return try { org.json.JSONObject(prefs.getString("reading_log", "{}") ?: "{}") } catch (_: Exception) { org.json.JSONObject() }
    }

    private fun writeLogJson(j: org.json.JSONObject) {
        prefs.edit().putString("reading_log", j.toString()).apply()
    }

    private fun todayKey(): String {
        return java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
    }

    fun recordAyahRead(surah: Int, ayah: Int) {
        try {
            val key = todayKey()
            val log = readLogJson()
            val day = log.optJSONObject(key) ?: org.json.JSONObject().also { log.put(key, it) }
            val suras = day.optJSONObject("sur") ?: org.json.JSONObject().also { day.put("sur", it) }
            val k = "$surah:$ayah"
            if (!suras.has(k)) {
                suras.put(k, 1)
                day.put("ayat", day.optInt("ayat", 0) + 1)
                writeLogJson(log)
            }
        } catch (_: Exception) {}
    }

    fun readingDayCount(dateKey: String): Int =
        readLogJson().optJSONObject(dateKey)?.optInt("ayat", 0) ?: 0

    fun readingToday(): Int = readingDayCount(todayKey())

    fun readingTotalAyat(): Int {
        var t = 0
        val log = readLogJson()
        val e = log.keys()
        while (e.hasNext()) t += log.optJSONObject(e.next())?.optInt("ayat", 0) ?: 0
        return t
    }

    fun readingStreak(): Int {
        var streak = 0
        val cal = java.util.Calendar.getInstance()
        val fmt = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        if (readingDayCount(fmt.format(cal.time)) == 0) cal.add(java.util.Calendar.DAY_OF_YEAR, -1)
        while (readingDayCount(fmt.format(cal.time)) > 0) {
            streak++
            cal.add(java.util.Calendar.DAY_OF_YEAR, -1)
        }
        return streak
    }

    // ختمة القرآن
    fun khatmaJuz(): Set<Int> {
        return (prefs.getStringSet("khatma_juz", emptySet()) ?: emptySet()).mapNotNull { it.toIntOrNull() }.toSet()
    }

    fun toggleKhatmaJuz(j: Int) {
        val cur = khatmaJuz().toMutableSet()
        if (!cur.add(j)) cur.remove(j)
        prefs.edit().putStringSet("khatma_juz", cur.map { it.toString() }.toSet()).apply()
    }

    fun khatmaCount(): Int = prefs.getInt("khatma_count", 0)

    fun completeKhatma(): Boolean {
        if (khatmaJuz().size >= 30) {
            prefs.edit().putInt("khatma_count", khatmaCount() + 1).putStringSet("khatma_juz", emptySet<String>()).apply()
            return true
        }
        return false
    }

    fun resetKhatma() {
        prefs.edit().putStringSet("khatma_juz", emptySet<String>()).apply()
    }

    var bgPlay: Boolean
        get() = prefs.getBoolean("bg_play", false)
        set(value) { prefs.edit().putBoolean("bg_play", value).apply() }

    // خطة الحفظ اليومية
    fun memPlanSurah(): Int = prefs.getInt("mem_plan_surah", 0)
    fun memPlanDaily(): Int = prefs.getInt("mem_plan_daily", 3)
    fun memPlanDone(): Int = prefs.getInt("mem_plan_done", 0)
    fun setMemPlan(surah: Int, daily: Int) {
        prefs.edit().putInt("mem_plan_surah", surah).putInt("mem_plan_daily", daily).putInt("mem_plan_done", 0).apply()
    }
    fun advanceMemPlan(): Boolean {
        val s = memPlanSurah()
        if (s == 0) return false
        val total = QuranData.surahByNum[s]?.ayahs?.size ?: 0
        val done = (memPlanDone() + memPlanDaily()).coerceAtMost(total)
        prefs.edit().putInt("mem_plan_done", done).apply()
        return done >= total
    }
    fun clearMemPlan() {
        prefs.edit().putInt("mem_plan_surah", 0).putInt("mem_plan_done", 0).apply()
    }

    fun favoriteKey(surah: Int, ayah: Int) = "$surah:$ayah"

    fun favorites(): Set<String> {
        return prefs.getStringSet("favorites", emptySet()) ?: emptySet()
    }

    fun isFavorite(surah: Int, ayah: Int): Boolean {
        return favorites().contains(favoriteKey(surah, ayah))
    }

    fun toggleFavorite(surah: Int, ayah: Int): Boolean {
        val key = favoriteKey(surah, ayah)
        val set = favorites().toMutableSet()
        val now: Boolean
        if (set.contains(key)) {
            set.remove(key)
            now = false
        } else {
            set.add(key)
            now = true
        }
        prefs.edit().putStringSet("favorites", set).apply()
        return now
    }

    fun noteKey(surah: Int, ayah: Int) = "note:$surah:$ayah"

    fun getNote(surah: Int, ayah: Int): String {
        return prefs.getString(noteKey(surah, ayah), "") ?: ""
    }

    fun allNotes(): List<Triple<Int, Int, String>> {
        val out = mutableListOf<Triple<Int, Int, String>>()
        for ((k, v) in prefs.all) {
            if (!k.startsWith("note:")) continue
            val parts = k.split(":")
            val su = parts.getOrNull(1)?.toIntOrNull() ?: continue
            val ay = parts.getOrNull(2)?.toIntOrNull() ?: continue
            val t = v as? String ?: continue
            if (t.isNotBlank()) out.add(Triple(su, ay, t))
        }
        return out.sortedWith(compareBy({ it.first }, { it.second }))
    }

    fun setNote(surah: Int, ayah: Int, text: String) {
        if (text.isBlank()) {
            prefs.edit().remove(noteKey(surah, ayah)).apply()
        } else {
            prefs.edit().putString(noteKey(surah, ayah), text).apply()
        }
    }

    var mushafNight: Boolean
        get() = prefs.getBoolean("mushaf_night", false)
        set(value) { prefs.edit().putBoolean("mushaf_night", value).apply() }

    var tajweedOn: Boolean
        get() = prefs.getBoolean("tajweed_on", false)
        set(value) { prefs.edit().putBoolean("tajweed_on", value).apply() }

    var readMode: String
        get() = prefs.getString("read_mode", "ayah") ?: "ayah"
        set(value) { prefs.edit().putString("read_mode", value).apply() }

    var lineH: Float
        get() = prefs.getFloat("read_lineh", 1.9f)
        set(value) { prefs.edit().putFloat("read_lineh", value).apply() }

    var themeLight: Int
        get() = prefs.getInt("theme_light", 0)
        set(value) { prefs.edit().putInt("theme_light", value).apply() }

    var mushafBg: Int
        get() = prefs.getInt("mushaf_bg", 0)
        set(value) { prefs.edit().putInt("mushaf_bg", value).apply() }

    var mushafByAyah: Boolean
        get() = prefs.getBoolean("mushaf_byayah", false)
        set(value) { prefs.edit().putBoolean("mushaf_byayah", value).apply() }

    var mushafVertical: Boolean
        get() = prefs.getBoolean("mushaf_vertical", false)
        set(value) { prefs.edit().putBoolean("mushaf_vertical", value).apply() }

    var mushafColoring: Boolean
        get() = prefs.getBoolean("mushaf_coloring", true)
        set(value) { prefs.edit().putBoolean("mushaf_coloring", value).apply() }

    var reciter: Int
        get() = prefs.getInt("reciter", 0)
        set(value) { prefs.edit().putInt("reciter", value).apply() }

    var reciterSpeed: Int
        get() = prefs.getInt("reciter_speed", 1)
        set(value) { prefs.edit().putInt("reciter_speed", value).apply() }

    var reciterRepeat: Boolean
        get() = prefs.getBoolean("reciter_repeat", false)
        set(value) { prefs.edit().putBoolean("reciter_repeat", value).apply() }

    var reciterRepeatCount: Int
        get() = prefs.getInt("reciter_repeat_count", 0)
        set(value) { prefs.edit().putInt("reciter_repeat_count", value).apply() }

    var memRangeFrom: Int
        get() = prefs.getInt("mem_range_from", 0)
        set(value) { prefs.edit().putInt("mem_range_from", value).apply() }

    var memRangeTo: Int
        get() = prefs.getInt("mem_range_to", 0)
        set(value) { prefs.edit().putInt("mem_range_to", value).apply() }

    var memRangeLoop: Boolean
        get() = prefs.getBoolean("mem_range_loop", false)
        set(value) { prefs.edit().putBoolean("mem_range_loop", value).apply() }

    var reciterAutoNext: Boolean
        get() = prefs.getBoolean("reciter_auto_next", true)
        set(value) { prefs.edit().putBoolean("reciter_auto_next", value).apply() }

    var quizBest: Int
        get() = prefs.getInt("quiz_best", 0)
        set(value) { prefs.edit().putInt("quiz_best", value).apply() }

    var quizRounds: Int
        get() = prefs.getInt("quiz_rounds", 0)
        set(value) { prefs.edit().putInt("quiz_rounds", value).apply() }

    var lastPage: Int
        get() = prefs.getInt("last_page", 1)
        set(value) { prefs.edit().putInt("last_page", value).apply() }

    private fun catJson(): org.json.JSONObject {
        val raw = prefs.getString("bookmark_cats", "{}") ?: "{}"
        return try { org.json.JSONObject(raw) } catch (e: Exception) { org.json.JSONObject() }
    }

    fun bookmarkCat(surah: Int, ayah: Int): String {
        return catJson().optString("$surah:$ayah", "")
    }

    fun setBookmarkCat(surah: Int, ayah: Int, cat: String) {
        val json = catJson()
        if (cat.isBlank()) json.remove("$surah:$ayah") else json.put("$surah:$ayah", cat)
        prefs.edit().putString("bookmark_cats", json.toString()).apply()
    }

    // ---- memorization (الحفظ) ----
    fun memorized(): Set<String> = prefs.getStringSet("memorized", emptySet()) ?: emptySet()

    fun memorizedCount(): Int = memorized().size

    fun memorizedInSurah(surah: Int): Int = memorized().count { it.startsWith("$surah:") }

    fun surahsInMemorization(): Int = memorized().mapNotNull { it.split(":").firstOrNull()?.toIntOrNull() }.distinct().size

    fun isMemorized(surah: Int, ayah: Int): Boolean = memorized().contains("$surah:$ayah")

    fun setMemorized(surah: Int, ayah: Int, on: Boolean) {
        val set = memorized().toMutableSet()
        if (on) set.add("$surah:$ayah") else set.remove("$surah:$ayah")
        prefs.edit().putStringSet("memorized", set).apply()
    }

    // stores current ayah index per surah, packed as surah*10000+index (0 when none)
    var sessionPos: Int
        get() = prefs.getInt("memorize_pos", 0)
        set(value) { prefs.edit().putInt("memorize_pos", value).apply() }

    fun sessionPos(surah: Int): Int {
        val packed = prefs.getInt("memorize_pos", 0)
        return if (packed / 10000 == surah) packed % 10000 else 0
    }

    var memorizeLevel: Int
        get() = prefs.getInt("memorize_level", 2)
        set(value) { prefs.edit().putInt("memorize_level", value).apply() }

}
