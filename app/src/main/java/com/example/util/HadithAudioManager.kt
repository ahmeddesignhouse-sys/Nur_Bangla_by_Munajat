package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.abs

/**
 * Playback speed options shared across Hadith narration audio, Quran/Ayah recitation audio,
 * and Daily Share video preview. Persisted in PreferencesDataStore.
 */
enum class AudioPlaybackSpeed(
    val rate: Float,
    val label: String
) {
    SPEED_0_75(0.75f, "0.75x"),
    SPEED_1_0(1.0f, "1x"),
    SPEED_1_25(1.25f, "1.25x"),
    SPEED_1_5(1.5f, "1.5x");

    companion object {
        val DEFAULT: AudioPlaybackSpeed = SPEED_1_0

        fun fromRate(rate: Float?): AudioPlaybackSpeed {
            if (rate == null || !rate.isFinite()) return DEFAULT
            return entries.minByOrNull { abs(it.rate - rate) } ?: DEFAULT
        }
    }
}

sealed class HadithAudioFetchResult {
    data class Success(
        val file: File,
        val fromCache: Boolean
    ) : HadithAudioFetchResult()

    data class ComingSoon(
        val message: String,
        val httpStatusCode: Int? = null,
        val detail: String = ""
    ) : HadithAudioFetchResult()
}

data class HadithAudioState(
    val activeHadithId: String? = null,
    val activeHadithSourceBn: String = "",
    val activeHadithSourceEn: String = "",
    val activeHadithSourceHi: String = "",
    val isPlaying: Boolean = false,
    val isLoading: Boolean = false,
    val playbackSpeed: AudioPlaybackSpeed = AudioPlaybackSpeed.DEFAULT,
    val isFromCache: Boolean = false,
    val isComingSoon: Boolean = false,
    val statusMessage: String? = null
) {
    val isActive: Boolean
        get() = activeHadithId != null || isLoading || isPlaying || statusMessage != null

    fun sourceTitle(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> activeHadithSourceBn.ifBlank { activeHadithSourceEn }
        LANG_HI -> activeHadithSourceHi.ifBlank { activeHadithSourceEn }
        else -> activeHadithSourceEn.ifBlank { activeHadithSourceBn }
    }
}

/**
 * Manages Bangla Hadith narration audio (.opus) download + persistent local caching.
 *
 * Design notes (v1.16):
 * - Audio files are hosted externally as `h001.opus` .. `h1095.opus` (NOT bundled inside APK).
 * - Base URL is configurable in a single constant [DEFAULT_HADITH_AUDIO_BASE_URL].
 * - First Play downloads over HTTPS and saves to `context.cacheDir/hadith_audio/<id>.opus`.
 * - Subsequent Plays read straight from local cache with ZERO internet required.
 * - Missing / 404 / network errors gracefully return [HadithAudioFetchResult.ComingSoon]
 *   ("অডিও শীঘ্রই আসছে" / "Audio coming soon") and NEVER crash or use synthetic TTS.
 */
object HadithAudioRepository {

    /**
     * Single configurable base URL for hosted Bangla Hadith narration `.opus` files.
     * Example resolved URL: `<DEFAULT_HADITH_AUDIO_BASE_URL>/h001.opus`
     */
    const val DEFAULT_HADITH_AUDIO_BASE_URL: String =
        "https://github.com/ahmeddesignhouse-sys/nur-bangla-updates/releases/download/hadith-audio-v1"

    /**
     * Fallback GitHub Release base URL for Bangla Hadith narration `.opus` files
     * beyond the 1,000-asset single-release cap (e.g. `h905.opus` .. `h999.opus`).
     * Retried ONCE only when [DEFAULT_HADITH_AUDIO_BASE_URL] returns HTTP 404.
     */
    const val FALLBACK_HADITH_AUDIO_BASE_URL: String =
        "https://github.com/ahmeddesignhouse-sys/nur-bangla-updates/releases/download/hadith-audio-v2"

    const val CACHE_SUBDIR: String = "hadith_audio"
    const val AUDIO_EXTENSION: String = "opus"

    fun normalizeHadithId(hadithId: String): String {
        return hadithId.trim().lowercase().replace(Regex("[^a-z0-9_-]"), "")
    }

    fun audioFileName(hadithId: String): String {
        val clean = normalizeHadithId(hadithId)
        return "$clean.$AUDIO_EXTENSION"
    }

    fun buildHadithAudioUrl(
        hadithId: String,
        baseUrl: String = DEFAULT_HADITH_AUDIO_BASE_URL
    ): String {
        val trimmedBase = baseUrl.trimEnd('/')
        return "$trimmedBase/${audioFileName(hadithId)}"
    }

    fun cacheDir(context: Context): File {
        return File(context.cacheDir, CACHE_SUBDIR).apply { mkdirs() }
    }

    fun cacheFileFor(context: Context, hadithId: String): File {
        return File(cacheDir(context), audioFileName(hadithId))
    }

    fun isCached(context: Context, hadithId: String): Boolean {
        val f = cacheFileFor(context, hadithId)
        return f.exists() && f.isFile && f.length() > 128L
    }

    fun comingSoonMessage(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> "অডিও শীঘ্রই আসছে"
        LANG_HI -> "ऑडियो जल्द आ रहा है"
        else -> "Audio coming soon"
    }

    fun videoFallbackComingSoonMessage(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> "হাদিস অডিও শীঘ্রই আসছে — ব্যাকগ্রাউন্ড মিউজিকসহ ভিডিও তৈরি হচ্ছে"
        LANG_HI -> "हदीस ऑडियो जल्द आ रहा है — बैकग्राउंड म्यूज़िक के साथ वीडियो बनाया जा रहा है"
        else -> "Hadith audio coming soon — creating video with background music"
    }

    /**
     * Fetches the Bangla narration `.opus` file for [hadithId]:
     * 1. Returns cached local file immediately if already downloaded (works offline).
     * 2. Otherwise downloads from [baseUrl]/[hadithId].opus into local cache atomically.
     * 3. On HTTP 404, non-200 response, empty payload, or network failure, returns
     *    [HadithAudioFetchResult.ComingSoon] cleanly without throwing.
     *
     * [networkFetcher] can be injected in unit/Robolectric tests for deterministic verification
     * of 404 handling and offline cache reuse.
     */
    fun fetchOrGetCachedHadithAudio(
        context: Context,
        hadithId: String,
        languageCode: String = LANG_BN,
        baseUrl: String = DEFAULT_HADITH_AUDIO_BASE_URL,
        networkFetcher: ((String) -> Pair<Int, ByteArray?>)? = null
    ): HadithAudioFetchResult {
        val cleanId = normalizeHadithId(hadithId)
        if (cleanId.isBlank()) {
            return HadithAudioFetchResult.ComingSoon(
                message = comingSoonMessage(languageCode),
                detail = "Invalid hadith id"
            )
        }

        val target = cacheFileFor(context, cleanId)
        if (target.exists() && target.isFile && target.length() > 128L) {
            return HadithAudioFetchResult.Success(file = target, fromCache = true)
        }

        val urlStr = buildHadithAudioUrl(cleanId, baseUrl)
        val fallbackUrlStr = buildHadithAudioUrl(cleanId, FALLBACK_HADITH_AUDIO_BASE_URL)
        return try {
            if (networkFetcher != null) {
                val (code, bytes) = networkFetcher(urlStr)
                if (code == HttpURLConnection.HTTP_OK && bytes != null && bytes.size > 128) {
                    writeAtomically(target, bytes)
                    return HadithAudioFetchResult.Success(file = target, fromCache = false)
                }
                if (code == HttpURLConnection.HTTP_NOT_FOUND && fallbackUrlStr != urlStr) {
                    val (fallbackCode, fallbackBytes) = networkFetcher(fallbackUrlStr)
                    if (fallbackCode == HttpURLConnection.HTTP_OK &&
                        fallbackBytes != null &&
                        fallbackBytes.size > 128
                    ) {
                        writeAtomically(target, fallbackBytes)
                        return HadithAudioFetchResult.Success(file = target, fromCache = false)
                    }
                    return HadithAudioFetchResult.ComingSoon(
                        message = comingSoonMessage(languageCode),
                        httpStatusCode = fallbackCode,
                        detail = "HTTP $fallbackCode"
                    )
                }
                return HadithAudioFetchResult.ComingSoon(
                    message = comingSoonMessage(languageCode),
                    httpStatusCode = code,
                    detail = "HTTP $code"
                )
            }

            val primaryResult = downloadHadithAudioFromUrl(
                urlStr = urlStr,
                target = target,
                languageCode = languageCode
            )
            if (primaryResult is HadithAudioFetchResult.ComingSoon &&
                primaryResult.httpStatusCode == HttpURLConnection.HTTP_NOT_FOUND &&
                fallbackUrlStr != urlStr
            ) {
                downloadHadithAudioFromUrl(
                    urlStr = fallbackUrlStr,
                    target = target,
                    languageCode = languageCode
                )
            } else {
                primaryResult
            }
        } catch (t: Throwable) {
            HadithAudioFetchResult.ComingSoon(
                message = comingSoonMessage(languageCode),
                detail = t.message ?: "Unavailable"
            )
        }
    }

    private fun downloadHadithAudioFromUrl(
        urlStr: String,
        target: File,
        languageCode: String
    ): HadithAudioFetchResult {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            connectTimeout = 9000
            readTimeout = 15000
            instanceFollowRedirects = true
            requestMethod = "GET"
            setRequestProperty("User-Agent", "NurBangla-Android/1.16")
        }
        return try {
            val code = conn.responseCode
            if (code != HttpURLConnection.HTTP_OK) {
                return HadithAudioFetchResult.ComingSoon(
                    message = comingSoonMessage(languageCode),
                    httpStatusCode = code,
                    detail = "HTTP $code"
                )
            }
            val tmp = File(target.parentFile, "${target.name}.tmp")
            conn.inputStream.use { input ->
                FileOutputStream(tmp).use { out ->
                    input.copyTo(out)
                    out.flush()
                }
            }
            if (tmp.length() <= 128L) {
                tmp.delete()
                return HadithAudioFetchResult.ComingSoon(
                    message = comingSoonMessage(languageCode),
                    httpStatusCode = code,
                    detail = "Empty audio response"
                )
            }
            if (target.exists()) target.delete()
            if (!tmp.renameTo(target)) {
                tmp.copyTo(target, overwrite = true)
                tmp.delete()
            }
            HadithAudioFetchResult.Success(file = target, fromCache = false)
        } finally {
            conn.disconnect()
        }
    }

    private fun writeAtomically(target: File, bytes: ByteArray) {
        target.parentFile?.mkdirs()
        val tmp = File(target.parentFile, "${target.name}.tmp")
        FileOutputStream(tmp).use { out ->
            out.write(bytes)
            out.flush()
        }
        if (target.exists()) target.delete()
        if (!tmp.renameTo(target)) {
            tmp.copyTo(target, overwrite = true)
            tmp.delete()
        }
    }
}

/**
 * Streams/plays cached Bangla Hadith narration `.opus` audio using Android [MediaPlayer]
 * with live playback speed control (0.75x / 1x / 1.25x / 1.5x).
 *
 * Strictly NO TTS / TextToSpeech fallback — plays genuine pre-recorded narration files only,
 * and shows localized "অডিও শীঘ্রই আসছে" / "Audio coming soon" when a file is not yet uploaded.
 */
class HadithAudioController(
    private val context: Context,
    private val baseUrl: String = HadithAudioRepository.DEFAULT_HADITH_AUDIO_BASE_URL,
    private val networkFetcher: ((String) -> Pair<Int, ByteArray?>)? = null
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(HadithAudioState())
    val state: StateFlow<HadithAudioState> = _state.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var fetchJob: Job? = null

    fun setPlaybackSpeed(speed: AudioPlaybackSpeed) {
        _state.update { it.copy(playbackSpeed = speed) }
        applySpeedToCurrentPlayer(speed)
    }

    fun playHadith(
        item: DailyHadithItem,
        languageCode: String = LANG_BN
    ) {
        val current = _state.value
        if (current.activeHadithId == item.id && mediaPlayer != null && !current.isComingSoon) {
            togglePlayPause()
            return
        }

        fetchJob?.cancel()
        releasePlayer()

        _state.update {
            it.copy(
                activeHadithId = item.id,
                activeHadithSourceBn = item.sourceBn,
                activeHadithSourceEn = item.sourceEn,
                activeHadithSourceHi = item.sourceHi,
                isLoading = true,
                isPlaying = false,
                isComingSoon = false,
                statusMessage = null
            )
        }

        fetchJob = scope.launch {
            val result = withContext(Dispatchers.IO) {
                HadithAudioRepository.fetchOrGetCachedHadithAudio(
                    context = appContext,
                    hadithId = item.id,
                    languageCode = languageCode,
                    baseUrl = baseUrl,
                    networkFetcher = networkFetcher
                )
            }

            when (result) {
                is HadithAudioFetchResult.ComingSoon -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isPlaying = false,
                            isComingSoon = true,
                            isFromCache = false,
                            statusMessage = result.message
                        )
                    }
                }
                is HadithAudioFetchResult.Success -> {
                    startLocalFilePlayback(
                        file = result.file,
                        fromCache = result.fromCache,
                        languageCode = languageCode
                    )
                }
            }
        }
    }

    private fun startLocalFilePlayback(
        file: File,
        fromCache: Boolean,
        languageCode: String
    ) {
        releasePlayer()
        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(file.absolutePath)
                setOnPreparedListener { mp ->
                    applySpeedToPlayer(mp, _state.value.playbackSpeed)
                    mp.start()
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isPlaying = true,
                            isFromCache = fromCache,
                            isComingSoon = false,
                            statusMessage = null
                        )
                    }
                }
                setOnCompletionListener {
                    _state.update { it.copy(isPlaying = false, isLoading = false) }
                }
                setOnErrorListener { _, _, _ ->
                    // Remove corrupted cache file if playback decode failed
                    runCatching { if (file.exists()) file.delete() }
                    releasePlayer()
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isPlaying = false,
                            isComingSoon = true,
                            statusMessage = HadithAudioRepository.comingSoonMessage(languageCode)
                        )
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (_: Throwable) {
            releasePlayer()
            _state.update {
                it.copy(
                    isLoading = false,
                    isPlaying = false,
                    isComingSoon = true,
                    statusMessage = HadithAudioRepository.comingSoonMessage(languageCode)
                )
            }
        }
    }

    fun togglePlayPause() {
        val player = mediaPlayer ?: return
        runCatching {
            if (player.isPlaying) {
                player.pause()
                _state.update { it.copy(isPlaying = false) }
            } else {
                applySpeedToPlayer(player, _state.value.playbackSpeed)
                player.start()
                _state.update { it.copy(isPlaying = true, statusMessage = null) }
            }
        }
    }

    fun stop() {
        fetchJob?.cancel()
        fetchJob = null
        releasePlayer()
        _state.update {
            HadithAudioState(playbackSpeed = it.playbackSpeed)
        }
    }

    fun release() {
        stop()
    }

    private fun applySpeedToCurrentPlayer(speed: AudioPlaybackSpeed) {
        val player = mediaPlayer ?: return
        applySpeedToPlayer(player, speed)
    }

    private fun applySpeedToPlayer(player: MediaPlayer, speed: AudioPlaybackSpeed) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching {
                val wasPlaying = player.isPlaying
                val params = player.playbackParams
                params.speed = speed.rate
                player.playbackParams = params
                if (!wasPlaying && player.isPlaying) {
                    player.pause()
                }
            }
        }
    }

    private fun releasePlayer() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.reset()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }
}
