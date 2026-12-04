package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.local.LocalAppSettings
import com.example.data.local.PreferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Feature 10 (Widget 1 of 2): Compact 2x1 Next-Prayer Countdown Home-Screen Widget.
 */
class CompactPrayerCountdownWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        if (appWidgetIds.isEmpty()) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = PreferencesDataStore(context).settingsFlow.first()
                updateWidgetsNow(context, appWidgetManager, appWidgetIds, settings)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        if (action == ACTION_COMPACT_WIDGET_REFRESH ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_DATE_CHANGED ||
            action == Intent.ACTION_LOCALE_CHANGED
        ) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, CompactPrayerCountdownWidgetProvider::class.java)
            )
            if (ids.isEmpty()) return
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val settings = PreferencesDataStore(context).settingsFlow.first()
                    updateWidgetsNow(context, manager, ids, settings)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    companion object {
        const val ACTION_COMPACT_WIDGET_REFRESH = "com.noorbangla.islam.ACTION_COMPACT_PRAYER_WIDGET_REFRESH"
        private const val COMPACT_CLICK_REQUEST_CODE = 510

        fun buildRemoteViews(
            context: Context,
            snapshot: PrayerWidgetSnapshot,
            elapsedRealtimeMillis: Long = SystemClock.elapsedRealtime()
        ): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_compact_prayer)
            views.setTextViewText(R.id.compact_widget_label, snapshot.nextLabel)
            views.setTextViewText(R.id.compact_widget_prayer_title, snapshot.nextPrayerTitle)

            val targetElapsed = elapsedRealtimeMillis + (snapshot.remainingSeconds * 1000L)
            views.setChronometer(R.id.compact_widget_chronometer, targetElapsed, "%s", true)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                views.setChronometerCountDown(R.id.compact_widget_chronometer, true)
            }

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val clickPi = PendingIntent.getActivity(
                context,
                COMPACT_CLICK_REQUEST_CODE,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.compact_widget_root, clickPi)
            return views
        }

        fun updateWidgetsNow(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray,
            settings: LocalAppSettings
        ) {
            if (appWidgetIds.isEmpty()) return
            val snapshot = PrayerTimesWidgetProvider.computeSnapshot(settings)
            val views = buildRemoteViews(context, snapshot)
            appWidgetIds.forEach { widgetId ->
                appWidgetManager.updateAppWidget(widgetId, views)
            }
        }

        fun requestWidgetUpdate(context: Context, settings: LocalAppSettings? = null) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val ids = manager.getAppWidgetIds(
                ComponentName(appContext, CompactPrayerCountdownWidgetProvider::class.java)
            )
            if (ids.isEmpty()) return
            if (settings != null) {
                updateWidgetsNow(appContext, manager, ids, settings)
            } else {
                CoroutineScope(Dispatchers.IO).launch {
                    val latest = PreferencesDataStore(appContext).settingsFlow.first()
                    updateWidgetsNow(appContext, manager, ids, latest)
                }
            }
        }

        fun requestPinWidget(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
            val manager = AppWidgetManager.getInstance(context)
            if (!manager.isRequestPinAppWidgetSupported) return false
            val provider = ComponentName(context, CompactPrayerCountdownWidgetProvider::class.java)
            return try {
                manager.requestPinAppWidget(provider, null, null)
            } catch (_: Exception) {
                false
            }
        }
    }
}
