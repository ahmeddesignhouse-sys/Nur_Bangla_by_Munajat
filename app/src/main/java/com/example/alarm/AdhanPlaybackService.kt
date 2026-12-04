package com.example.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.annotation.RawRes
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.AdhanVoice
import com.example.data.model.WaqtType
import com.example.util.DEFAULT_LANGUAGE_CODE
import com.example.util.LANG_BN
import com.example.util.LANG_EN
import com.example.util.isEnglishLang
import com.example.util.normalizeLanguageCode
import com.example.util.tr
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class AdhanPlaybackState(
    val isPlaying: Boolean = false,
    val waqt: WaqtType = WaqtType.FAJR,
    val voice: AdhanVoice = AdhanVoice.MAKKAH,
    val isTestMode: Boolean = false,
    val isEnglish: Boolean = true,
    val languageCode: String = DEFAULT_LANGUAGE_CODE,
    val positionMs: Int = 0,
    val durationMs: Int = 0
)

/**
 * Dedicated mediaPlayback foreground service that plays the FULL offline Makkah, Madinah, or
 * Al-Aqsa Azan MP3 on the Android ALARM audio stream (USAGE_ALARM) with WakeLock, AudioFocus,
 * an ongoing notification with a Stop button, and a full-screen lockscreen alarm screen.
 */
class AdhanPlaybackService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var audioFocusRequest: AudioFocusRequest? = null
    private var progressJob: Job? = null
    private var hasEnteredForeground: Boolean = false
    private var latestStartId: Int = -1

    override fun onCreate() {
        super.onCreate()
        isServiceRunning = true
        hasEnteredForeground = false
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        latestStartId = startId
        ensurePlaybackChannel(this)

        when (intent?.action) {
            ACTION_STOP -> {
                // If startForegroundService() was previously called on this ServiceRecord,
                // Android requires startForeground() before stopSelf() or it throws
                // ForegroundServiceDidNotStartInTimeException.
                if (!hasEnteredForeground) {
                    promoteToForeground(
                        buildOngoingNotification(
                            waqt = _playbackState.value.waqt,
                            voice = _playbackState.value.voice,
                            languageCode = _playbackState.value.languageCode,
                            isTestMode = _playbackState.value.isTestMode
                        )
                    )
                }
                stopPlaybackAndSelf(startId)
                return START_NOT_STICKY
            }
            ACTION_PLAY -> {
                val waqt = WaqtType.fromKey(intent.getStringExtra(EXTRA_WAQT_KEY) ?: WaqtType.FAJR.key)
                val voice = AdhanVoice.safeValueOf(intent.getStringExtra(EXTRA_VOICE_NAME))
                val languageCode = resolveLanguageCode(intent)
                val isTestMode = intent.getBooleanExtra(EXTRA_IS_TEST_MODE, false)
                val endMinuteOfDay = intent.getIntExtra(EXTRA_WAQT_END_MINUTE, -1)

                // Always promote to foreground IMMEDIATELY before any media/audio work
                promoteToForeground(buildOngoingNotification(waqt, voice, languageCode, isTestMode, endMinuteOfDay))

                if (pendingStopRequested) {
                    pendingStopRequested = false
                    stopPlaybackAndSelf(startId)
                    return START_NOT_STICKY
                }

                beginFullAdhanPlayback(waqt, voice, languageCode, isTestMode, startId)
                return START_NOT_STICKY
            }
            else -> {
                if (!hasEnteredForeground) {
                    promoteToForeground(
                        buildOngoingNotification(
                            waqt = _playbackState.value.waqt,
                            voice = _playbackState.value.voice,
                            languageCode = _playbackState.value.languageCode,
                            isTestMode = _playbackState.value.isTestMode
                        )
                    )
                }
                stopPlaybackAndSelf(startId)
                return START_NOT_STICKY
            }
        }
    }

    private fun resolveLanguageCode(intent: Intent): String {
        val explicit = intent.getStringExtra(EXTRA_LANGUAGE_CODE)
        if (!explicit.isNullOrBlank()) {
            return normalizeLanguageCode(explicit)
        }
        return if (intent.hasExtra(EXTRA_IS_ENGLISH)) {
            if (intent.getBooleanExtra(EXTRA_IS_ENGLISH, true)) LANG_EN else LANG_BN
        } else {
            DEFAULT_LANGUAGE_CODE
        }
    }

    private fun promoteToForeground(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
        hasEnteredForeground = true
    }

    private fun beginFullAdhanPlayback(
        waqt: WaqtType,
        voice: AdhanVoice,
        languageCode: String,
        isTestMode: Boolean,
        startId: Int
    ) {
        val lang = normalizeLanguageCode(languageCode)
        releasePlaybackResources()
        acquireWakeLock()
        requestAlarmAudioFocus()

        val rawResId = rawResIdForVoice(voice)
        try {
            val afd = resources.openRawResourceFd(rawResId)
            val player = MediaPlayer()
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            afd.close()
            player.isLooping = false
            player.prepare()
            player.setOnCompletionListener {
                if (mediaPlayer === player) {
                    stopPlaybackAndSelf(latestStartId)
                }
            }
            player.setOnErrorListener { _, _, _ ->
                if (mediaPlayer === player) {
                    stopPlaybackAndSelf(latestStartId)
                }
                true
            }
            player.start()
            mediaPlayer = player
            val duration = player.duration.coerceAtLeast(0)
            _playbackState.value = AdhanPlaybackState(
                isPlaying = true,
                waqt = waqt,
                voice = voice,
                isTestMode = isTestMode,
                isEnglish = isEnglishLang(lang),
                languageCode = lang,
                positionMs = 0,
                durationMs = duration
            )

            progressJob = serviceScope.launch {
                while (isActive) {
                    val p = mediaPlayer
                    if (p != null && p.isPlaying) {
                        _playbackState.value = _playbackState.value.copy(
                            positionMs = p.currentPosition.coerceAtLeast(0),
                            durationMs = p.duration.coerceAtLeast(duration)
                        )
                    }
                    delay(500L)
                }
            }
        } catch (_: Exception) {
            stopPlaybackAndSelf(startId)
        }
    }

    private fun buildOngoingNotification(
        waqt: WaqtType,
        voice: AdhanVoice,
        languageCode: String,
        isTestMode: Boolean,
        endMinuteOfDay: Int = -1
    ): Notification {
        val lang = normalizeLanguageCode(languageCode)
        val prefix = if (isTestMode) {
            tr(lang, "[পরীক্ষামূলক] ", "[Test] ", "[परीक्षण] ")
        } else {
            ""
        }
        val title = prefix + tr(
            lang,
            "${waqt.titleBn} আযান — ${voice.titleBn}",
            "${waqt.titleEn} Adhan — ${voice.titleEn}",
            "${waqt.titleHi} अज़ान — ${voice.titleHi}"
        )
        val body = AdhanAlarmReceiver.formatPrayerStartNotificationText(waqt, endMinuteOfDay, lang)

        val stopIntent = Intent(this, AdhanPlaybackService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            9901,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmScreenIntent = Intent(this, AdhanAlarmActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_WAQT_KEY, waqt.key)
            putExtra(EXTRA_VOICE_NAME, voice.name)
            putExtra(EXTRA_LANGUAGE_CODE, lang)
            putExtra(EXTRA_IS_ENGLISH, isEnglishLang(lang))
            putExtra(EXTRA_IS_TEST_MODE, isTestMode)
        }
        val alarmScreenPendingIntent = PendingIntent.getActivity(
            this,
            9902,
            alarmScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(this, PLAYBACK_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setOngoing(true)
            .setContentIntent(alarmScreenPendingIntent)
            .addAction(
                R.mipmap.ic_launcher,
                tr(lang, "আযান বন্ধ করুন", "Stop Adhan", "अज़ान बंद करें"),
                stopPendingIntent
            )

        if (!isTestMode) {
            builder.setFullScreenIntent(alarmScreenPendingIntent, true)
        }

        return builder.build()
    }

    private fun acquireWakeLock() {
        try {
            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
            val wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "NurBangla:AdhanPlaybackWakeLock")
            wl.setReferenceCounted(false)
            wl.acquire(5 * 60 * 1000L) // Max 5 minutes safety bound
            wakeLock = wl
        } catch (_: Exception) {
        }
    }

    private fun requestAlarmAudioFocus() {
        try {
            val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
                val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                    .setAudioAttributes(attrs)
                    .setAcceptsDelayedFocusGain(false)
                    .setWillPauseWhenDucked(false)
                    .build()
                audioFocusRequest = req
                am.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(null, AudioManager.STREAM_ALARM, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
            }
        } catch (_: Exception) {
        }
    }

    private fun releasePlaybackResources() {
        progressJob?.cancel()
        progressJob = null

        try {
            mediaPlayer?.let { p ->
                if (p.isPlaying) p.stop()
                p.release()
            }
        } catch (_: Exception) {
        } finally {
            mediaPlayer = null
        }

        try {
            val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                audioFocusRequest?.let { am.abandonAudioFocusRequest(it) }
            }
        } catch (_: Exception) {
        } finally {
            audioFocusRequest = null
        }

        try {
            wakeLock?.let { if (it.isHeld) it.release() }
        } catch (_: Exception) {
        } finally {
            wakeLock = null
        }

        _playbackState.value = _playbackState.value.copy(isPlaying = false, positionMs = 0)
    }

    private fun stopPlaybackAndSelf(startId: Int = -1) {
        releasePlaybackResources()
        val shouldRemoveForeground = if (startId > 0) {
            stopSelfResult(startId)
        } else {
            stopSelf()
            true
        }
        if (shouldRemoveForeground) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                stopForeground(STOP_FOREGROUND_REMOVE)
            } else {
                @Suppress("DEPRECATION")
                stopForeground(true)
            }
            hasEnteredForeground = false
        }
    }

    override fun onDestroy() {
        isServiceRunning = false
        hasEnteredForeground = false
        releasePlaybackResources()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_PLAY = "com.noorbangla.islam.ACTION_PLAY_FULL_ADHAN"
        const val ACTION_STOP = "com.noorbangla.islam.ACTION_STOP_FULL_ADHAN"
        const val EXTRA_WAQT_KEY = "extra_waqt_key"
        const val EXTRA_VOICE_NAME = "extra_voice_name"
        const val EXTRA_IS_ENGLISH = "extra_is_english"
        const val EXTRA_LANGUAGE_CODE = "extra_language_code"
        const val EXTRA_IS_TEST_MODE = "extra_is_test_mode"
        const val EXTRA_WAQT_END_MINUTE = "extra_waqt_end_minute"

        const val PLAYBACK_CHANNEL_ID = "noor_bangla_full_adhan_alarm_v17"
        private const val NOTIFICATION_ID = 4401

        @Volatile
        private var isServiceRunning: Boolean = false

        @Volatile
        private var pendingStopRequested: Boolean = false

        private val _playbackState = MutableStateFlow(AdhanPlaybackState())
        val playbackState: StateFlow<AdhanPlaybackState> = _playbackState.asStateFlow()

        @RawRes
        fun rawResIdForVoice(voice: AdhanVoice): Int = when (voice) {
            AdhanVoice.MAKKAH -> R.raw.adhan_makkah
            AdhanVoice.MADINAH -> R.raw.adhan_madinah
            AdhanVoice.AL_AQSA -> R.raw.adhan_alaqsa
            AdhanVoice.ADHAN_TONE -> R.raw.adhan_tone
            AdhanVoice.SHORT_BEEP, AdhanVoice.SILENT_VIBRATE -> R.raw.adhan_tone
        }

        fun ensurePlaybackChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                if (nm.getNotificationChannel(PLAYBACK_CHANNEL_ID) == null) {
                    val channel = NotificationChannel(
                        PLAYBACK_CHANNEL_ID,
                        "Full Adhan Alarm (আযান অ্যালার্ম)",
                        NotificationManager.IMPORTANCE_HIGH
                    ).apply {
                        description = "Plays full offline Makkah, Madinah, and Al-Aqsa Adhan at prayer times."
                        setSound(null, null) // Audio is played directly via MediaPlayer on USAGE_ALARM
                        enableVibration(true)
                        lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                    }
                    nm.createNotificationChannel(channel)
                }
            }
        }

        fun startPlayback(
            context: Context,
            waqt: WaqtType,
            voice: AdhanVoice,
            isEnglish: Boolean,
            isTestMode: Boolean
        ) {
            startPlayback(
                context = context,
                waqt = waqt,
                voice = voice,
                languageCode = if (isEnglish) LANG_EN else LANG_BN,
                isTestMode = isTestMode
            )
        }

        fun startPlayback(
            context: Context,
            waqt: WaqtType,
            voice: AdhanVoice,
            languageCode: String = DEFAULT_LANGUAGE_CODE,
            isTestMode: Boolean = false,
            endMinuteOfDay: Int = -1
        ) {
            val lang = normalizeLanguageCode(languageCode)
            pendingStopRequested = false
            val appContext = context.applicationContext
            val intent = Intent(appContext, AdhanPlaybackService::class.java).apply {
                action = ACTION_PLAY
                putExtra(EXTRA_WAQT_KEY, waqt.key)
                putExtra(EXTRA_VOICE_NAME, voice.name)
                putExtra(EXTRA_LANGUAGE_CODE, lang)
                putExtra(EXTRA_IS_ENGLISH, isEnglishLang(lang))
                putExtra(EXTRA_IS_TEST_MODE, isTestMode)
                putExtra(EXTRA_WAQT_END_MINUTE, endMinuteOfDay)
            }
            try {
                ContextCompat.startForegroundService(appContext, intent)
            } catch (_: Exception) {
                // Fallback if OS blocks foreground service start from restricted background state
                try {
                    appContext.startService(intent)
                } catch (_: Exception) {
                    _playbackState.value = _playbackState.value.copy(isPlaying = false, positionMs = 0)
                }
            }
        }

        fun stopPlayback(context: Context) {
            pendingStopRequested = true
            _playbackState.value = _playbackState.value.copy(isPlaying = false, positionMs = 0)
            if (!isServiceRunning) {
                return
            }
            val appContext = context.applicationContext
            try {
                val intent = Intent(appContext, AdhanPlaybackService::class.java).apply {
                    action = ACTION_STOP
                }
                appContext.startService(intent)
            } catch (_: Exception) {
                runCatching {
                    appContext.stopService(Intent(appContext, AdhanPlaybackService::class.java))
                }
            }
        }
    }
}
