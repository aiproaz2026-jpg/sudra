package com.sudra.app

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/** تخزين التلاوة المُحمّلة أوفلاين: ملفات الآيات لكل قارئ وكل سورة داخل ملفات التطبيق. */
object SudraAudioStore {
    fun rootDir(context: Context): File = File(context.filesDir, "audio")

    fun surahDir(context: Context, reciterFolder: String, surah: Int): File =
        File(File(rootDir(context), reciterFolder), surah.toString())

    fun ayahFile(context: Context, reciterFolder: String, surah: Int, ayah: Int): File =
        File(surahDir(context, reciterFolder, surah), String.format("%03d%03d.mp3", surah, ayah))

    fun hasAyah(context: Context, reciterFolder: String, surah: Int, ayah: Int): Boolean {
        val f = ayahFile(context, reciterFolder, surah, ayah)
        return f.exists() && f.length() > 0
    }

    fun downloadedCount(context: Context, reciterFolder: String, surah: Int): Int =
        surahDir(context, reciterFolder, surah).listFiles()?.count { it.name.endsWith(".mp3") && it.length() > 0 } ?: 0

    fun deleteSurah(context: Context, reciterFolder: String, surah: Int) {
        surahDir(context, reciterFolder, surah).deleteRecursively()
    }
}

/** حالة تحميل سورة (مرصودة من واجهة التلاوة). تحميل آية بآية بالتتابع مع إمكانية الإلغاء. */
object SudraDownloads {
    var activeSurah: Int by mutableStateOf(0)
    var done: Int by mutableStateOf(0)
    var total: Int by mutableStateOf(0)
    var pulse: Int by mutableStateOf(0)
    @Volatile var cancelled: Boolean = false

    fun start(context: Context, reciterFolder: String, surah: Int, ayahCount: Int, globalEdition: String? = null, onDone: (Boolean) -> Unit) {
        if (activeSurah != 0) return
        cancelled = false
        activeSurah = surah
        total = ayahCount
        done = SudraAudioStore.downloadedCount(context, reciterFolder, surah).coerceAtMost(ayahCount)
        val appContext = context.applicationContext
        Thread {
            var ok = true
            for (a in 1..ayahCount) {
                if (cancelled) { ok = false; break }
                if (SudraAudioStore.hasAyah(appContext, reciterFolder, surah, a)) continue
                val url = if (globalEdition != null)
                    "https://cdn.islamic.network/quran/audio/128/" + globalEdition + "/" + (QuranData.surahByNum[surah]?.ayahs?.firstOrNull { it.nInSurah == a }?.nInQuran ?: 0) + ".mp3"
                else String.format("https://everyayah.com/data/%s/%03d%03d.mp3", reciterFolder, surah, a)
                try {
                    val conn = URL(url).openConnection() as HttpURLConnection
                    conn.connectTimeout = 10000
                    conn.readTimeout = 20000
                    conn.setRequestProperty("User-Agent", "SudraApp/1.0")
                    if (conn.responseCode != 200) { ok = false; break }
                    conn.inputStream.use { inp ->
                        val dir = SudraAudioStore.surahDir(appContext, reciterFolder, surah)
                        dir.mkdirs()
                        val tmp = File(dir, String.format("%03d%03d.tmp", surah, a))
                        tmp.outputStream().use { out -> inp.copyTo(out) }
                        if (tmp.length() > 0) {
                            val f = SudraAudioStore.ayahFile(appContext, reciterFolder, surah, a)
                            if (!tmp.renameTo(f)) {
                                tmp.delete()
                            }
                        } else {
                            tmp.delete()
                        }
                        Unit
                    }
                    done = SudraAudioStore.downloadedCount(appContext, reciterFolder, surah)
                } catch (e: Exception) {
                    ok = false
                    break
                }
            }
            activeSurah = 0
            pulse++
            if (!cancelled) onDone(ok)
        }.start()
    }
}
