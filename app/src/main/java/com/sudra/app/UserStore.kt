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

    var themeIndex: Int
        get() = prefs.getInt("theme_index", 0)
        set(value) { prefs.edit().putInt("theme_index", value).apply() }

    var cityIndex: Int
        get() = prefs.getInt("city_index", 0)
        set(value) { prefs.edit().putInt("city_index", value).apply() }

    var prayerMethod: Int
        get() = prefs.getInt("prayer_method", 0)
        set(value) { prefs.edit().putInt("prayer_method", value).apply() }

    var tasbihCount: Int
        get() = prefs.getInt("tasbih_count", 0)
        set(value) { prefs.edit().putInt("tasbih_count", value).apply() }

    var tasbihTarget: Int
        get() = prefs.getInt("tasbih_target", 33)
        set(value) { prefs.edit().putInt("tasbih_target", value).apply() }

    var tasbihTotal: Int
        get() = prefs.getInt("tasbih_total", 0)
        set(value) { prefs.edit().putInt("tasbih_total", value).apply() }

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

    var mushafBg: Int
        get() = prefs.getInt("mushaf_bg", 0)
        set(value) { prefs.edit().putInt("mushaf_bg", value).apply() }

    var mushafByAyah: Boolean
        get() = prefs.getBoolean("mushaf_byayah", false)
        set(value) { prefs.edit().putBoolean("mushaf_byayah", value).apply() }

    var mushafVertical: Boolean
        get() = prefs.getBoolean("mushaf_vertical", false)
        set(value) { prefs.edit().putBoolean("mushaf_vertical", value).apply() }

    var reciter: Int
        get() = prefs.getInt("reciter", 0)
        set(value) { prefs.edit().putInt("reciter", value).apply() }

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
}
