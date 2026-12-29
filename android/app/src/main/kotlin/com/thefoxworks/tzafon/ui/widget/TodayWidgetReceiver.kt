package com.thefoxworks.tzafon.ui.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.updateAll
import com.thefoxworks.tzafon.TzafonApp
import com.thefoxworks.tzafon.domain.dates.Dates
import com.thefoxworks.tzafon.domain.recurrence.Recurrence
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

/** The system's handle on the Today widget. */
class TodayWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TodayWidget()

    // runs when a widget is placed, after a reboot and after an app update
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        (context.applicationContext as? TzafonApp)?.container?.todayWidgetFeed?.refreshDay()
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        WidgetDay.scheduleNext(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        WidgetDay.cancel(context)
    }
}

/** FR-WIDGET-3.2 — midnight, a clock change or a new time zone: show the right day. */
class WidgetDayReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as? TzafonApp ?: return
        if (!WidgetDay.anyPlaced(context)) return
        val result = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                WidgetDay.scheduleNext(context)
                // repeating tasks need today's occurrence even if the app stays closed
                if (app.container.authRepository.currentUid != null) {
                    app.container.taskRepository.topUp(Dates.todayIso(), Recurrence.HORIZON_DAYS)
                }
                app.container.todayWidgetFeed.refreshDay()
                TodayWidget().updateAll(context)
            } finally {
                result.finish()
            }
        }
    }
}

internal object WidgetDay {
    private const val WINDOW_MS = 10 * 60 * 1000L

    fun anyPlaced(context: Context): Boolean =
        AppWidgetManager.getInstance(context)
            .getAppWidgetIds(ComponentName(context, TodayWidgetReceiver::class.java)).isNotEmpty()

    /** Just after the next midnight. It never wakes the phone: nobody is looking. */
    fun scheduleNext(context: Context) {
        val midnight = LocalDate.now().plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        alarms(context).setWindow(AlarmManager.RTC, midnight, WINDOW_MS, pending(context))
    }

    fun cancel(context: Context) = alarms(context).cancel(pending(context))

    private fun alarms(context: Context) = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    private fun pending(context: Context) = PendingIntent.getBroadcast(
        context, 0, Intent(context, WidgetDayReceiver::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
}
