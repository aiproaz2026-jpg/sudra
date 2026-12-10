package com.sudra.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

/**
 * ويدجت الشاشة الرئيسية: يعرض «آية اليوم» (نفس آية الإشعار اليومي) وينقل عند الضغط إلى التطبيق.
 * يتحدث عند كل فتح للتطبيق وعند وصول الإشعار اليومي.
 */
object AyahWidget {
    const val ACTION_REFRESH = "com.sudra.app.WIDGET_REFRESH"

    fun push(context: Context) {
        try {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, AyahWidgetReceiver::class.java))
            if (ids.isEmpty()) return
            val (s, a, txt) = DailyAyahReminder.ayahOfToday()
            val name = QuranData.surahByNum[s]?.name ?: ""
            val short = if (txt.length > 260) txt.take(260).trimEnd() + "…﴾" else txt
            val views = RemoteViews(context.packageName, R.layout.ayah_widget)
            views.setTextViewText(R.id.widget_ayah, short)
            views.setTextViewText(R.id.widget_source, "سورة $name · الآية ${arNum(a)}")
            val open = PendingIntent.getActivity(
                context, 11,
                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, open)
            mgr.updateAppWidget(ids, views)
        } catch (_: Exception) {
        }
    }
}

class AyahWidgetReceiver : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        AyahWidget.push(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == AyahWidget.ACTION_REFRESH || intent.action == Intent.ACTION_TIME_CHANGED ||
            intent.action == Intent.ACTION_DATE_CHANGED || intent.action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
            AyahWidget.push(context)
        }
    }
}
