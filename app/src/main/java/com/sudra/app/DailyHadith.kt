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
import org.json.JSONObject
import java.util.Calendar
import java.util.zip.GZIPInputStream

/**
 * إشعار حديث يومي: إشعار في وقت ثابت يختاره المستخدم، بحديث يتغير كل يوم يُختار
 * من الأربعون النووية والأحاديث القدسية و«حديث حياتي» بالتناوب. يعيد جدولة نفسه
 * بعد كل إشعار وبعد إعادة تشغيل الجهاز.
 */
object DailyHadithReminder {
    private const val CHANNEL = "daily_hadith"
    private const val CODE = 910
    const val NOTIF_ID = 3100

    /** المجموعات الصغيرة المنسّقة التي يدور عليها الحديث اليومي. */
    private val pool = listOf("nawawi", "qudsi", "dehlawi")

    private fun pending(context: Context): PendingIntent {
        val it = Intent(context, DailyHadithReceiver::class.java)
        return PendingIntent.getBroadcast(context, CODE, it, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    fun cancel(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(pending(context))
    }

    fun reschedule(context: Context) {
        cancel(context)
        if (!UserStore.hadithAlerts) return
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, UserStore.hadithHour)
        cal.set(Calendar.MINUTE, UserStore.hadithMinute)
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
            val ch = NotificationChannel(CHANNEL, "حديث يومي", NotificationManager.IMPORTANCE_DEFAULT)
            ch.description = "حديث شريف كل يوم في وقت ثابت"
            nm.createNotificationChannel(ch)
        }
    }

    /** حديث اليوم: ينتقل بين المجموعات الثلاث، وحديث جديد من كل مجموعة كل دورة. */
    fun hadithOfToday(context: Context): Triple<String, String, String> {
        val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR) - 1
        val cKey = pool[day % pool.size]
        val title = HadithData.titleFor(cKey)
        val bytes = context.assets.open("hadith/" + cKey + ".json.gz").use { it.readBytes() }
        val text = GZIPInputStream(bytes.inputStream()).use { gz -> gz.readBytes().toString(Charsets.UTF_8) }
        val arr = JSONObject(text).getJSONArray("hadiths")
        val idx = (day / pool.size) % arr.length()
        return Triple(title, cKey, arr.getString(idx))
    }
}

class DailyHadithReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        try {
            UserStore.init(context)
            if (!UserStore.hadithAlerts) return
            DailyHadithReminder.ensureChannel(context)
            val (title, _, txt) = DailyHadithReminder.hadithOfToday(context)
            val short = if (txt.length > 170) txt.take(170).trimEnd() + "…" else txt
            val open = PendingIntent.getActivity(
                context, 0,
                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notif = NotificationCompat.Builder(context, "daily_hadith")
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("حديث اليوم · $title")
                .setContentText(short)
                .setStyle(NotificationCompat.BigTextStyle().bigText(txt))
                .setContentIntent(open)
                .setAutoCancel(true)
                .build()
            (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).notify(DailyHadithReminder.NOTIF_ID, notif)
            DailyHadithReminder.reschedule(context)
        } catch (_: Exception) {
        }
    }
}
