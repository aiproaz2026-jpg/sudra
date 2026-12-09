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
}
