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
 * تنبيهات مواقيت الصلاة: جدولة إشعار عند كل صلاة من مواقيت اليوم المحسوبة أوفلاين،
 * وكل إشعار يعيد جدولة الصلاة التالية تلقائيًا. الفجر/الظهر/العصر/المغرب/العشاء فقط.
 */
object PrayerReminder {
    private const val CHANNEL = "prayers"
    private val notifyIdx = listOf(0, 2, 3, 4, 5)

    private fun pending(context: Context, code: Int, seed: Int): PendingIntent {
        val it = Intent(context, PrayerAlarmReceiver::class.java)
            .putExtra("idx", code)
            .putExtra("seed", seed)
        return PendingIntent.getBroadcast(
            context, code, it,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun pendingPre(context: Context, code: Int, seed: Int, minutes: Int): PendingIntent {
        val it = Intent(context, PrayerAlarmReceiver::class.java)
            .putExtra("idx", code)
            .putExtra("seed", seed)
            .putExtra("pre", true)
            .putExtra("premin", minutes)
        return PendingIntent.getBroadcast(
            context, 100 + code, it,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun timeOfDayMs(base: Calendar, hours: Double): Long {
        val minutes = ((hours * 60.0).toInt() + 1440) % 1440
        val c = base.clone() as Calendar
        c.set(Calendar.HOUR_OF_DAY, minutes / 60)
        c.set(Calendar.MINUTE, minutes % 60)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    private fun setAlarm(am: AlarmManager, context: Context, at: Long, pi: PendingIntent) {
        val canExact = Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()
        if (canExact) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
        } else {
            am.setWindow(AlarmManager.RTC_WAKEUP, at, 10 * 60_000L, pi)
        }
    }

    fun cancel(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        for (i in notifyIdx) am.cancel(pending(context, i, 0))
        for (i in notifyIdx) am.cancel(pendingPre(context, i, 0, 0))
    }

    fun reschedule(context: Context) {
        cancel(context)
        if (!UserStore.prayerAlerts) return
        val city = PrayerEngine.cities[UserStore.cityIndex.coerceIn(0, PrayerEngine.cities.size - 1)]
        val fajrA = if (UserStore.prayerMethod == 0) 19.5 else 18.0
        val ishaA = if (UserStore.prayerMethod == 0) 17.5 else 17.0
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance()
        val y = cal.get(Calendar.YEAR); val m = cal.get(Calendar.MONTH) + 1; val d = cal.get(Calendar.DAY_OF_MONTH)
        val tz = PrayerEngine.zoneOffsetHours(city.zone, y, m, d)
        val times = PrayerEngine.times(y, m, d, city.lat, city.lon, tz, fajrA, ishaA)
        var scheduled = false
        for (i in notifyIdx) {
            val at = timeOfDayMs(cal, times[i])
            if (at > now + 60_000L) {
                setAlarm(am, context, at, pending(context, i, (at / 1000).toInt()))
                val pre = UserStore.prayerPreAlert
                if (pre > 0) {
                    val preAt = at - pre * 60_000L
                    if (preAt > now + 60_000L) setAlarm(am, context, preAt, pendingPre(context, i, (preAt / 1000).toInt(), pre))
                }
                scheduled = true
                break
            }
        }
        if (!scheduled) {
            val tmr = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
            val y2 = tmr.get(Calendar.YEAR); val m2 = tmr.get(Calendar.MONTH) + 1; val d2 = tmr.get(Calendar.DAY_OF_MONTH)
            val tz2 = PrayerEngine.zoneOffsetHours(city.zone, y2, m2, d2)
            val t2 = PrayerEngine.times(y2, m2, d2, city.lat, city.lon, tz2, fajrA, ishaA)
            val at = timeOfDayMs(tmr, t2[0])
            setAlarm(am, context, at, pending(context, 0, (at / 1000).toInt()))
            val pre2 = UserStore.prayerPreAlert
            if (pre2 > 0) {
                val preAt2 = at - pre2 * 60_000L
                if (preAt2 > now + 60_000L) setAlarm(am, context, preAt2, pendingPre(context, 0, (preAt2 / 1000).toInt(), pre2))
            }
        }
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val ch = NotificationChannel(CHANNEL, "تنبيهات الصلاة", NotificationManager.IMPORTANCE_HIGH)
            ch.description = "إشعار عند كل موعد صلاة"
            nm.createNotificationChannel(ch)
        }
    }

    fun prayerName(idx: Int): String = when (idx) {
        0 -> "الفجر"
        2 -> "الظهر"
        3 -> "العصر"
        4 -> "المغرب"
        else -> "العشاء"
    }
}

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        try {
            UserStore.init(context)
            if (!UserStore.prayerAlerts) return
            val idx = intent.getIntExtra("idx", 0)
            val isPre = intent.getBooleanExtra("pre", false)
            val premin = intent.getIntExtra("premin", 0)
            val name = PrayerReminder.prayerName(idx)
            val city = PrayerEngine.cities[UserStore.cityIndex.coerceIn(0, PrayerEngine.cities.size - 1)]
            PrayerReminder.ensureChannel(context)
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val title = if (isPre) "متبقي ${arNum(premin)} دقيقة على صلاة $name" else "حان الآن موعد صلاة $name"
            val notif = NotificationCompat.Builder(context, "prayers")
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText("حسب مواقيت ${city.name}")
                .setAutoCancel(true)
                .build()
            nm.notify(if (isPre) 2000 + idx else 1000 + idx, notif)
            PrayerReminder.reschedule(context)
        } catch (_: Exception) {
        }
    }
}

class SudraBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        try {
            UserStore.init(context)
            if (UserStore.prayerAlerts) PrayerReminder.reschedule(context)
            if (UserStore.dailyAyahOn) DailyAyahReminder.reschedule(context)
            if (UserStore.hadithAlerts) DailyHadithReminder.reschedule(context)
            if (UserStore.adhkarAlerts) AdhkarReminder.schedule(context)
        } catch (_: Exception) {
        }
    }
}

/** تنبيهات الأذكار: إشعار يومي بأذكار الصباح والمساء في وقتين يختارهما المستخدم. */
object AdhkarReminder {
    private const val CHANNEL = "adhkar"
    private const val REQ_M = 7001
    private const val REQ_E = 7002

    private fun pending(context: Context, req: Int, morning: Boolean): PendingIntent {
        val i = Intent(context, AdhkarAlarmReceiver::class.java).putExtra("morning", morning)
        return PendingIntent.getBroadcast(context, req, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    fun schedule(context: Context) {
        try {
            val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val base = Calendar.getInstance()
            listOf(true to UserStore.adhkarMorningMin, false to UserStore.adhkarEveningMin).forEach { (morning, mins) ->
                val tmr = base.clone() as Calendar
                tmr.set(Calendar.HOUR_OF_DAY, mins / 60)
                tmr.set(Calendar.MINUTE, mins % 60)
                tmr.set(Calendar.SECOND, 0)
                var at = tmr.timeInMillis
                if (at <= System.currentTimeMillis()) at += 24L * 3600_000L
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending(context, if (morning) REQ_M else REQ_E, morning))
            }
        } catch (_: Exception) {}
    }

    fun cancel(context: Context) {
        try {
            val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            am.cancel(pending(context, REQ_M, true))
            am.cancel(pending(context, REQ_E, false))
        } catch (_: Exception) {}
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val ch = NotificationChannel(CHANNEL, "تنبيهات الأذكار", NotificationManager.IMPORTANCE_DEFAULT)
            ch.description = "تنبيه يومي بأذكار الصباح والمساء"
            nm.createNotificationChannel(ch)
        }
    }
}

class AdhkarAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        try {
            UserStore.init(context)
            if (!UserStore.adhkarAlerts) return
            val morning = intent.getBooleanExtra("morning", true)
            AdhkarReminder.ensureChannel(context)
            val open = PendingIntent.getActivity(
                context, 10,
                Intent(context, MainActivity::class.java).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            val b = NotificationCompat.Builder(context, "adhkar")
                .setSmallIcon(android.R.drawable.ic_menu_recent_history)
                .setContentTitle(if (morning) "أذكار الصباح" else "أذكار المساء")
                .setContentText(if (morning) "حان وقت أذكار الصباح، ابدأ يومك بذكر الله" else "حان وقت أذكار المساء، اختم يومك بذكر الله")
                .setAutoCancel(true)
                .setContentIntent(open)
            androidx.core.app.NotificationManagerCompat.from(context).notify(if (morning) 7003 else 7004, b.build())
            AdhkarReminder.schedule(context)
        } catch (_: Exception) {}
    }
}
