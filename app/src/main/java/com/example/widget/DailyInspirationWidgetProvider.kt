package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.local.LocalAppSettings
import com.example.data.local.PreferencesDataStore
import com.example.util.DailyInspirationCatalog
import com.example.util.InspirationSlot
import com.example.util.normalizeLanguageCode
import com.example.util.tr
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar

data class DailyInspirationWidgetSnapshot(
    val header: String,
    val hijriDate: String,
    val bodyText: String,
    val sourceText: String
)

/**
 * Feature 10 (Widget 2 of 2): Daily Hadith / Ayah Home-Screen Widget.
 * Displays a single verified item (today's Ayah or Hadith) with its authentic source and Hijri date.
 */
class DailyInspirationWidgetProvider : AppWidgetProvider() {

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
        if (action == ACTION_DAILY_WIDGET_REFRESH ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_DATE_CHANGED ||
            action == Intent.ACTION_LOCALE_CHANGED
        ) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, DailyInspirationWidgetProvider::class.java)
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
        const val ACTION_DAILY_WIDGET_REFRESH = "com.noorbangla.islam.ACTION_DAILY_INSPIRATION_WIDGET_REFRESH"
        private const val DAILY_CLICK_REQUEST_CODE = 511

        fun computeSnapshot(
            context: Context,
            settings: LocalAppSettings,
            calendar: Calendar = Calendar.getInstance()
        ): DailyInspirationWidgetSnapshot {
            val lang = normalizeLanguageCode(settings.languageCode)
            DailyInspirationCatalog.initialize(context.applicationContext)
            val entry = DailyInspirationCatalog.forDate(
                calendar = calendar,
                hijriDayOffset = settings.hijriDayOffset
            )
            val appTitle = tr(lang, "নূর বাংলা", "Nur Bangla", "नूर बांग्ला")
            // Single-item rule: show EITHER Ayah (slot 1 & 3) OR Hadith (slot 2), never both together.
            val showAyah = entry.slot != InspirationSlot.SLOT_2
            val header = if (showAyah) {
                "$appTitle • ${tr(lang, "আজকের আয়াত", "Daily Ayah", "आज की आयत")}"
            } else {
                "$appTitle • ${tr(lang, "আজকের হাদিস", "Daily Hadith", "आज की हदीस")}"
            }
            val body = if (showAyah) entry.ayah.meaning(lang) else entry.hadith.meaning(lang)
            val source = if (showAyah) entry.ayah.source(lang) else entry.hadith.source(lang)

            return DailyInspirationWidgetSnapshot(
                header = header,
                hijriDate = entry.hijriDate(lang),
                bodyText = body,
                sourceText = source
            )
        }

        fun buildRemoteViews(
            context: Context,
            snapshot: DailyInspirationWidgetSnapshot
        ): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_daily_inspiration)
            views.setTextViewText(R.id.daily_widget_header, snapshot.header)
            views.setTextViewText(R.id.daily_widget_hijri, snapshot.hijriDate)
            views.setTextViewText(R.id.daily_widget_body, snapshot.bodyText)
            views.setTextViewText(R.id.daily_widget_source, snapshot.sourceText)

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val clickPi = PendingIntent.getActivity(
                context,
                DAILY_CLICK_REQUEST_CODE,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.daily_widget_root, clickPi)
            return views
        }

        fun updateWidgetsNow(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray,
            settings: LocalAppSettings
        ) {
            if (appWidgetIds.isEmpty()) return
            val snapshot = computeSnapshot(context, settings)
            val views = buildRemoteViews(context, snapshot)
            appWidgetIds.forEach { widgetId ->
                appWidgetManager.updateAppWidget(widgetId, views)
            }
        }

        fun requestWidgetUpdate(context: Context, settings: LocalAppSettings? = null) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val ids = manager.getAppWidgetIds(
                ComponentName(appContext, DailyInspirationWidgetProvider::class.java)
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
            val provider = ComponentName(context, DailyInspirationWidgetProvider::class.java)
            return try {
                manager.requestPinAppWidget(provider, null, null)
            } catch (_: Exception) {
                false
            }
        }
    }
}
