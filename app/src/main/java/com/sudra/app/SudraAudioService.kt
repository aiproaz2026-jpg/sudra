package com.sudra.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat

/** خدمة تلاوة في الخلفية: تشغيل آية آية من المصحف المحمّل أو مباشرة من الشبكة، مع إشعار فيه إيقاف مؤقت/آية تالية/إنهاء. */
class SudraAudioService : Service() {
    private var mp: MediaPlayer? = null
    private var surah = 1
    private var ayah = 1
    private var paused = false
    private var speed = 1f

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.getStringExtra("action") ?: "play") {
            "toggle" -> {
                val p = mp ?: return START_NOT_STICKY
                try {
                    if (p.isPlaying) p.pause() else p.start()
                    paused = !p.isPlaying
                } catch (_: Exception) {}
                refreshNotif()
                return START_NOT_STICKY
            }
            "next" -> { stopPlayer(); ayah += 1; playAyah(); return START_NOT_STICKY }
            "stop" -> { stopAll(); return START_NOT_STICKY }
        }
        surah = intent?.getIntExtra("surah", 1) ?: 1
        ayah = intent?.getIntExtra("from", 1) ?: 1
        speed = when (UserStore.reciterSpeed.coerceIn(0, 3)) { 0 -> 0.75f; 1 -> 1f; 2 -> 1.25f; else -> 1.5f }
        stopPlayer()
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(1001, buildNotification(), android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        } else {
            startForeground(1001, buildNotification())
        }
        playAyah()
        return START_NOT_STICKY
    }

    private fun playAyah() {
        val s = QuranData.surahByNum[surah] ?: run { stopAll(); return }
        if (ayah > s.ayahs.size) { stopAll(); return }
        val folder = SudraReciters.all[UserStore.reciter.coerceIn(0, SudraReciters.all.size - 1)].folder
        val local = SudraAudioStore.ayahFile(this, folder, surah, ayah)
        val url = if (local.exists() && local.length() > 0) local.absolutePath
            else SudraReciters.ayahUrl(SudraReciters.reciterIdx(), surah, ayah, SudraReciters.globalNo(surah, ayah))
        try {
            val p = MediaPlayer()
            p.setAudioAttributes(
                AudioAttributes.Builder().setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).setUsage(AudioAttributes.USAGE_MEDIA).build()
            )
            p.setDataSource(url)
            p.setOnPreparedListener {
                try { if (speed != 1f) p.playbackParams = p.playbackParams.setSpeed(speed) } catch (_: Exception) {}
                p.start()
            }
            p.setOnCompletionListener { ayah += 1; playAyah() }
            p.setOnErrorListener { _, _, _ -> ayah += 1; playAyah(); true }
            p.prepareAsync()
            mp = p
            paused = false
            refreshNotif()
        } catch (_: Exception) { stopAll() }
    }

    private fun stopPlayer() { try { mp?.release() } catch (_: Exception) {} ; mp = null }

    private fun stopAll() {
        stopPlayer()
        try { stopForeground(true) } catch (_: Exception) {}
        stopSelf()
    }

    private fun label(): String {
        val s = QuranData.surahByNum[surah] ?: return "تلاوة"
        return "سورة ${s.name} · آية ${arNum(ayah)}"
    }

    private fun buildNotification(): Notification {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(NotificationChannel("sudra_audio", "تشغيل التلاوة", NotificationManager.IMPORTANCE_LOW))
        }
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java).setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val toggle = PendingIntent.getService(this, 1, Intent(this, SudraAudioService::class.java).putExtra("action", "toggle"), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val next = PendingIntent.getService(this, 2, Intent(this, SudraAudioService::class.java).putExtra("action", "next"), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val stop = PendingIntent.getService(this, 3, Intent(this, SudraAudioService::class.java).putExtra("action", "stop"), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        return NotificationCompat.Builder(this, "sudra_audio")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle("سُدرة · تلاوة")
            .setContentText(label())
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(open)
            .addAction(0, if (paused) "تشغيل" else "إيقاف مؤقت", toggle)
            .addAction(0, "الآية التالية", next)
            .addAction(0, "إنهاء", stop)
            .build()
    }

    private fun refreshNotif() {
        try {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.notify(1001, buildNotification())
        } catch (_: Exception) {}
    }
}
