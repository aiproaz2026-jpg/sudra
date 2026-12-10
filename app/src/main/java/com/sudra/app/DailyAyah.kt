package com.sudra.app

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import java.util.Calendar

/**
 * إشعار آية يومية: إشعار صباحي في وقت ثابت يختاره المستخدم، بآية مختارة تتغير كل يوم
 * من المصحف المدمج. يعيد جدولة نفسه بعد كل إشعار وبعد إعادة تشغيل الجهاز.
 */
object DailyAyahReminder {
    private const val CHANNEL = "daily_ayah"
    private const val CODE = 900
    const val NOTIF_ID = 3000

    private fun pending(context: Context): PendingIntent {
        val it = Intent(context, DailyAyahReceiver::class.java)
        return PendingIntent.getBroadcast(context, CODE, it, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    fun cancel(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(pending(context))
    }

    fun reschedule(context: Context) {
        cancel(context)
        if (!UserStore.dailyAyahOn) return
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, UserStore.dailyAyahHour)
        cal.set(Calendar.MINUTE, UserStore.dailyAyahMinute)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        if (cal.timeInMillis <= now + 60_000L) cal.add(Calendar.DAY_OF_YEAR, 1)
        val canExact = Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()
        if (canExact) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pending(context))
        else am.setWindow(AlarmManager.RTC_WAKEUP, cal.timeInMillis, 10 * 60_000L, pending(context))
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val ch = NotificationChannel(CHANNEL, "آية يومية", NotificationManager.IMPORTANCE_DEFAULT)
            ch.description = "آية القرآن كل يوم في وقت ثابت"
            nm.createNotificationChannel(ch)
        }
    }

    /** آية اليوم: آية ثابتة لكل يوم من السنة (حسب ترتيب الآيات في المصحف). */
    fun ayahOfToday(): Triple<Int, Int, String> {
        val total = QuranData.surahs.sumOf { it.ayahs.size }
        val idx = (Calendar.getInstance().get(Calendar.DAY_OF_YEAR) - 1) % total
        var acc = 0
        for (s in QuranData.surahs) {
            if (idx < acc + s.ayahs.size) {
                val i = idx - acc
                return Triple(s.num, i + 1, s.ayahs[i].text)
            }
            acc += s.ayahs.size
        }
        val last = QuranData.surahs.last()
        return Triple(last.num, last.ayahs.size, last.ayahs.last().text)
    }
}

class DailyAyahReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        try {
            UserStore.init(context)
            if (!UserStore.dailyAyahOn) return
            DailyAyahReminder.ensureChannel(context)
            val (s, a, txt) = DailyAyahReminder.ayahOfToday()
            val name = QuranData.surahByNum[s]?.name ?: ""
            val short = if (txt.length > 180) txt.take(180).trimEnd() + "…" else txt
            val open = PendingIntent.getActivity(
                context, 0,
                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notif = NotificationCompat.Builder(context, "daily_ayah")
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("آية اليوم")
                .setContentText("سورة $name · الآية ${arNum(a)}")
                .setStyle(NotificationCompat.BigTextStyle().bigText(short))
                .setContentIntent(open)
                .setAutoCancel(true)
                .build()
            (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).notify(DailyAyahReminder.NOTIF_ID, notif)
            AyahWidget.push(context)
            DailyAyahReminder.reschedule(context)
        } catch (_: Exception) {
        }
    }
}
