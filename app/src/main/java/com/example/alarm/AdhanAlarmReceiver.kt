package com.example.alarm

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.local.PreferencesDataStore
import com.example.data.model.AdhanAlertMode
import com.example.data.model.AdhanVoice
import com.example.data.model.WaqtType
import com.example.util.BanglaUtils
import com.example.util.DEFAULT_LANGUAGE_CODE
import com.example.util.LANG_BN
import com.example.util.LANG_EN
import com.example.util.normalizeLanguageCode
import com.example.util.tr
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AdhanAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val waqtKey = intent.getStringExtra(AdhanAlarmScheduler.EXTRA_WAQT_KEY) ?: WaqtType.FAJR.key
        val modeName = intent.getStringExtra(AdhanAlarmScheduler.EXTRA_ALERT_MODE) ?: AdhanAlertMode.FULL_ADHAN.name
        val voiceName = intent.getStringExtra(AdhanAlarmScheduler.EXTRA_ADHAN_VOICE)
        val isPreReminder = intent.getBooleanExtra(AdhanAlarmScheduler.EXTRA_IS_PRE_REMINDER, false)
        val preMinutes = intent.getIntExtra(AdhanAlarmScheduler.EXTRA_PRE_MINUTES, 15)
        val endMinuteOfDay = intent.getIntExtra(AdhanAlarmScheduler.EXTRA_WAQT_END_MINUTE, -1)
        val languageCode = normalizeLanguageCode(
            intent.getStringExtra(AdhanAlarmScheduler.EXTRA_LANGUAGE_CODE) ?: DEFAULT_LANGUAGE_CODE
        )

        val isJamaatReminder = intent.getBooleanExtra(AdhanAlarmScheduler.EXTRA_IS_JAMAAT_REMINDER, false)
        val waqt = WaqtType.fromKey(waqtKey)
        if (isJamaatReminder) {
            val jamaatMinute = intent.getIntExtra(AdhanAlarmScheduler.EXTRA_JAMAAT_MINUTE, -1)
            val mosqueName = intent.getStringExtra(AdhanAlarmScheduler.EXTRA_JAMAAT_MOSQUE_NAME).orEmpty()
            if (jamaatMinute in 0..1439) {
                triggerJamaatReminder(
                    context = context,
                    waqt = waqt,
                    jamaatMinuteOfDay = jamaatMinute,
                    mosqueName = mosqueName,
                    languageCode = languageCode
                )
            }
        } else {
            val mode = AdhanAlertMode.safeValueOf(modeName)
            val voice = if (voiceName != null) AdhanVoice.safeValueOf(voiceName) else AdhanVoice.fromLegacyMode(mode)

            triggerAlert(
                context = context,
                waqt = waqt,
                voice = voice,
                isPreReminder = isPreReminder,
                preMinutes = preMinutes,
                languageCode = languageCode,
                endMinuteOfDay = endMinuteOfDay
            )
        }

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = PreferencesDataStore(context).settingsFlow.first()
                AdhanAlarmScheduler.scheduleUpcomingAlarms(context, settings)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        @Volatile
        private var activeRingtone: Ringtone? = null

        /**
         * Formats prayer end time as localized 12-hour clock with AM/PM (e.g., "৫:৩৫ PM", "5:35 PM", "५:३५ PM").
         */
        fun formatEndTimeShort(minuteOfDay: Int, languageCode: String): String {
            val total = ((minuteOfDay % 1440) + 1440) % 1440
            val hour24 = total / 60
            val minute = total % 60
            val hour12 = when {
                hour24 == 0 -> 12
                hour24 > 12 -> hour24 - 12
                else -> hour24
            }
            val amPm = if (hour24 < 12) "AM" else "PM"
            val raw = String.format(java.util.Locale.US, "%d:%02d %s", hour12, minute, amPm)
            return BanglaUtils.formatDigits(raw, normalizeLanguageCode(languageCode))
        }

        /**
         * Exact v1.18 prayer-start notification message in the app language:
         * - BN: "{Prayer name} শুরু হয়েছে — নামাজ পড়ুন, শেষ সময় {end time}"
         * - EN: "{Prayer name} has started — pray now, ends at {end time}"
         * - HI: "{Prayer name} शुरू हो गई है — नमाज़ पढ़ें, समाप्ति समय {end time}"
         */
        fun formatPrayerStartNotificationText(
            waqt: WaqtType,
            endMinuteOfDay: Int,
            languageCode: String
        ): String {
            val lang = normalizeLanguageCode(languageCode)
            val endStr = if (endMinuteOfDay >= 0) formatEndTimeShort(endMinuteOfDay, lang) else null
            return if (endStr != null) {
                tr(
                    lang,
                    "${waqt.titleBn} শুরু হয়েছে — নামাজ পড়ুন, শেষ সময় $endStr",
                    "${waqt.titleEn} has started — pray now, ends at $endStr",
                    "${waqt.titleHi} शुरू हो गई है — नमाज़ पढ़ें, समाप्ति समय $endStr"
                )
            } else {
                tr(
                    lang,
                    "${waqt.titleBn} শুরু হয়েছে — নামাজ পড়ুন",
                    "${waqt.titleEn} has started — pray now",
                    "${waqt.titleHi} शुरू हो गई है — नमाज़ पढ़ें"
                )
            }
        }

        private fun stopLocalRingtone() {
            try {
                activeRingtone?.stop()
            } catch (_: Exception) {
            } finally {
                activeRingtone = null
            }
        }

        fun stopActiveAudio(context: Context? = null) {
            stopLocalRingtone()
            if (context != null) {
                AdhanPlaybackService.stopPlayback(context)
            }
        }

        fun triggerAlert(
            context: Context,
            waqt: WaqtType,
            mode: AdhanAlertMode,
            isPreReminder: Boolean = false,
            preMinutes: Int = 15,
            isEnglish: Boolean = true
        ) {
            triggerAlert(
                context = context,
                waqt = waqt,
                voice = AdhanVoice.fromLegacyMode(mode),
                isPreReminder = isPreReminder,
                preMinutes = preMinutes,
                languageCode = if (isEnglish) LANG_EN else LANG_BN
            )
        }

        fun triggerAlert(
            context: Context,
            waqt: WaqtType,
            voice: AdhanVoice,
            isPreReminder: Boolean = false,
            preMinutes: Int = 15,
            isEnglish: Boolean,
            isTestMode: Boolean = false
        ) {
            triggerAlert(
                context = context,
                waqt = waqt,
                voice = voice,
                isPreReminder = isPreReminder,
                preMinutes = preMinutes,
                languageCode = if (isEnglish) LANG_EN else LANG_BN,
                isTestMode = isTestMode
            )
        }

        fun triggerAlert(
            context: Context,
            waqt: WaqtType,
            voice: AdhanVoice,
            isPreReminder: Boolean = false,
            preMinutes: Int = 15,
            languageCode: String = DEFAULT_LANGUAGE_CODE,
            isTestMode: Boolean = false,
            endMinuteOfDay: Int = -1
        ) {
            val lang = normalizeLanguageCode(languageCode)
            AdhanAlarmScheduler.ensureNotificationChannel(context)

            val prefix = if (isTestMode) {
                tr(lang, "[পরীক্ষামূলক] ", "[Test] ", "[परीक्षण] ")
            } else {
                ""
            }

            val minsFormatted = BanglaUtils.formatNumber(preMinutes, lang)
            val title = prefix + if (isPreReminder) {
                tr(
                    lang,
                    "${waqt.titleBn} নামাজের $minsFormatted মিনিট বাকি",
                    "$preMinutes minutes left for ${waqt.titleEn} prayer",
                    "${waqt.titleHi} की नमाज़ में $minsFormatted मिनट बाकी हैं"
                )
            } else {
                tr(
                    lang,
                    "${waqt.titleBn} নামাজের ওয়াক্ত শুরু হয়েছে",
                    "${waqt.titleEn} prayer time has started",
                    "${waqt.titleHi} की नमाज़ का समय शुरू हो गया है"
                )
            }

            val body = if (isPreReminder) {
                tr(
                    lang,
                    "প্রস্তুতি নিন ও ওযু সম্পন্ন করুন।",
                    "Prepare for prayer and perform Wudu.",
                    "नमाज़ की तैयारी करें और वुज़ू कर लें।"
                )
            } else {
                formatPrayerStartNotificationText(waqt, endMinuteOfDay, lang)
            }

            val canNotify = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }

            // ALWAYS post a visible status-bar & shade notification with tap-to-open MainActivity
            // so prayer-time notifications ALWAYS arrive even if Android restricts background FGS start.
            if (canNotify) {
                try {
                    val openAppIntent = Intent(context, com.example.MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    }
                    val openAppPendingIntent = android.app.PendingIntent.getActivity(
                        context,
                        3000 + waqt.ordinal,
                        openAppIntent,
                        android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
                    )
                    val channelId = if (voice == AdhanVoice.SILENT_VIBRATE || (!isPreReminder && voice.isFullAdhan)) {
                        AdhanAlarmScheduler.VIBRATE_CHANNEL_ID
                    } else {
                        AdhanAlarmScheduler.CHANNEL_ID
                    }
                    val notification = NotificationCompat.Builder(context, channelId)
                        .setSmallIcon(R.mipmap.ic_launcher)
                        .setContentTitle(title)
                        .setContentText(body)
                        .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setCategory(NotificationCompat.CATEGORY_REMINDER)
                        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                        .setContentIntent(openAppPendingIntent)
                        .setAutoCancel(true)
                        .build()
                    NotificationManagerCompat.from(context).notify(
                        (waqt.ordinal * 10) + if (isPreReminder) 1 else 0,
                        notification
                    )
                } catch (_: SecurityException) {
                }
            }

            // Full offline Azan MP3 via dedicated mediaPlayback Foreground Service on USAGE_ALARM.
            if (!isPreReminder && voice.isFullAdhan) {
                stopLocalRingtone()
                AdhanPlaybackService.startPlayback(
                    context = context,
                    waqt = waqt,
                    voice = voice,
                    languageCode = lang,
                    isTestMode = isTestMode,
                    endMinuteOfDay = endMinuteOfDay
                )
                return
            }

            when {
                voice == AdhanVoice.SILENT_VIBRATE -> triggerVibration(context)
                else -> playBeepSound(context)
            }
        }

        fun triggerJamaatReminder(
            context: Context,
            waqt: WaqtType,
            jamaatMinuteOfDay: Int,
            mosqueName: String = "",
            languageCode: String = DEFAULT_LANGUAGE_CODE
        ) {
            val lang = normalizeLanguageCode(languageCode)
            AdhanAlarmScheduler.ensureNotificationChannel(context)
            val title = com.example.util.JamaatReminderEngine.formatTitle(waqt, lang)
            val body = com.example.util.JamaatReminderEngine.formatAnnouncement(
                waqt = waqt,
                jamaatMinuteOfDay = jamaatMinuteOfDay,
                mosqueName = mosqueName,
                languageCode = lang
            )
            val canNotify = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
            if (canNotify) {
                try {
                    val openAppIntent = Intent(context, com.example.MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    }
                    val openAppPendingIntent = android.app.PendingIntent.getActivity(
                        context,
                        3500 + waqt.ordinal,
                        openAppIntent,
                        android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
                    )
                    val notification = NotificationCompat.Builder(context, AdhanAlarmScheduler.CHANNEL_ID)
                        .setSmallIcon(R.mipmap.ic_launcher)
                        .setContentTitle(title)
                        .setContentText(body)
                        .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setCategory(NotificationCompat.CATEGORY_REMINDER)
                        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                        .setContentIntent(openAppPendingIntent)
                        .setAutoCancel(true)
                        .build()
                    NotificationManagerCompat.from(context).notify(
                        (waqt.ordinal * 10) + 5,
                        notification
                    )
                } catch (_: SecurityException) {
                }
            }
            playBeepSound(context)
        }

        private fun playBeepSound(context: Context) {
            stopActiveAudio(context)
            try {
                val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                val ringtone = RingtoneManager.getRingtone(context.applicationContext, uri)
                activeRingtone = ringtone
                ringtone?.play()
            } catch (_: Exception) {
            }
        }

        private fun triggerVibration(context: Context) {
            stopActiveAudio(context)
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                    vm.defaultVibrator.vibrate(
                        VibrationEffect.createWaveform(longArrayOf(0, 350, 150, 350), -1)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        vibrator.vibrate(
                            VibrationEffect.createWaveform(longArrayOf(0, 350, 150, 350), -1)
                        )
                    } else {
                        @Suppress("DEPRECATION")
                        vibrator.vibrate(400L)
                    }
                }
            } catch (_: Exception) {
            }
        }
    }
}
