package com.example.util

import android.content.ClipData
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.annotation.RawRes
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.model.DuaItem
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.roundToInt

enum class ShareVideoDuration(
    val seconds: Int,
    val labelBn: String,
    val labelEn: String,
    val labelHi: String
) {
    SEC_15(15, "১৫ সেকেন্ড", "15 sec", "१५ सेकंड"),
    SEC_30(30, "৩০ সেকেন্ড", "30 sec", "३० सेकंड"),
    SEC_60(60, "৬০ সেকেন্ড", "60 sec", "६० सेकंड");

    fun label(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> labelBn
        LANG_HI -> labelHi
        else -> labelEn
    }

    fun label(isEnglish: Boolean): String = if (isEnglish) labelEn else labelBn
}

/**
 * User-approved royalty-free bundled background music tracks for Share Card Story/Reels videos.
 * All five tracks are full-length, 44.1 kHz Stereo MP3 encoded at 96 kbps (~9.25 MB total) so
 * background music stays crisp while keeping APK size reasonable.
 *
 * Audio License & Provenance (v1.13):
 * 1. `res/raw/bg_garden_oasis_echoes.mp3` ("Garden Oasis Echoes" — MAIN / DEFAULT TRACK):
 *    ~1.78 MB (1,864,560 bytes), 96 kbps 44.1 kHz Stereo MP3, 2m 35s.
 *    Source: VibeWave (vibewave.net), royalty-free, commercial use permitted, no attribution needed.
 * 2. `res/raw/bg_shadows_of_the_cypress.mp3` ("Shadows of the Cypress"):
 *    ~2.02 MB (2,118,471 bytes), 96 kbps 44.1 kHz Stereo MP3, 2m 56s.
 *    Source: VibeWave (vibewave.net), royalty-free, commercial use permitted, no attribution needed.
 * 3. `res/raw/bg_whispering_nightingales.mp3` ("Whispering Nightingales"):
 *    ~2.01 MB (2,104,678 bytes), 96 kbps 44.1 kHz Stereo MP3, 2m 55s (60 BPM, ney + santur, no vocals/drums).
 *    Source: VibeWave (vibewave.net), royalty-free, commercial use permitted, no attribution needed.
 * 4. `res/raw/bg_persian_santur_in_rain.mp3` ("Persian Santur in Rain"):
 *    ~2.08 MB (2,186,180 bytes), 96 kbps 44.1 kHz Stereo MP3, 3m 02s (60 BPM, santur + rain, no vocals/drums).
 *    Source: VibeWave (vibewave.net), royalty-free, commercial use permitted, no attribution needed.
 * 5. `res/raw/bg_serene_moments.mp3` ("Serene Moments"):
 *    ~1.36 MB (1,422,882 bytes), 96 kbps 44.1 kHz Stereo MP3, 1m 58s (slow ambient, no vocals/drums).
 *    Source: Mixkit (mixkit.co), royalty-free, commercial use permitted, no attribution needed.
 * 6. `NO_MUSIC`: No background music (silent for Hadith videos; recitation-only for Ayah videos
 *    when EveryAyah audio downloads).
 */
enum class ShareVideoMusic(
    @RawRes val rawResId: Int?,
    val labelBn: String,
    val labelEn: String,
    val labelHi: String
) {
    GARDEN_OASIS_ECHOES(
        rawResId = R.raw.bg_garden_oasis_echoes,
        labelBn = "Garden Oasis Echoes",
        labelEn = "Garden Oasis Echoes",
        labelHi = "Garden Oasis Echoes"
    ),
    SHADOWS_OF_THE_CYPRESS(
        rawResId = R.raw.bg_shadows_of_the_cypress,
        labelBn = "Shadows of the Cypress",
        labelEn = "Shadows of the Cypress",
        labelHi = "Shadows of the Cypress"
    ),
    WHISPERING_NIGHTINGALES(
        rawResId = R.raw.bg_whispering_nightingales,
        labelBn = "Whispering Nightingales",
        labelEn = "Whispering Nightingales",
        labelHi = "Whispering Nightingales"
    ),
    PERSIAN_SANTUR_IN_RAIN(
        rawResId = R.raw.bg_persian_santur_in_rain,
        labelBn = "Persian Santur in Rain",
        labelEn = "Persian Santur in Rain",
        labelHi = "Persian Santur in Rain"
    ),
    SERENE_MOMENTS(
        rawResId = R.raw.bg_serene_moments,
        labelBn = "Serene Moments",
        labelEn = "Serene Moments",
        labelHi = "Serene Moments"
    ),
    NO_MUSIC(
        rawResId = null,
        labelBn = "কোনো মিউজিক নয়",
        labelEn = "No Music",
        labelHi = "कोई संगीत नहीं"
    );

    fun label(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> labelBn
        LANG_HI -> labelHi
        else -> labelEn
    }

    fun label(isEnglish: Boolean): String = if (isEnglish) labelEn else labelBn

    companion object {
        val DEFAULT: ShareVideoMusic = GARDEN_OASIS_ECHOES
    }
}

enum class VideoShareDestination(
    val candidatePackages: List<String>,
    val labelBn: String,
    val labelEn: String,
    val labelHi: String,
    val storyAction: String? = null
) {
    FACEBOOK_ALL(
        candidatePackages = listOf("com.facebook.katana"),
        labelBn = "ভিডিও — Facebook",
        labelEn = "Video — Facebook",
        labelHi = "वीडियो — Facebook"
    ),
    FACEBOOK_STORY(
        candidatePackages = listOf("com.facebook.katana"),
        labelBn = "ভিডিও — Facebook Story",
        labelEn = "Video — Facebook Story",
        labelHi = "वीडियो — Facebook Story",
        storyAction = "com.facebook.stories.ADD_TO_STORY"
    ),
    INSTAGRAM_STORY_REELS(
        candidatePackages = listOf("com.instagram.android"),
        labelBn = "ভিডিও — Instagram Story / Reels",
        labelEn = "Video — Instagram Story / Reels",
        labelHi = "वीडियो — Instagram Story / Reels",
        storyAction = "com.instagram.share.ADD_TO_STORY"
    ),
    WHATSAPP_STATUS(
        candidatePackages = listOf("com.whatsapp", "com.whatsapp.w4b"),
        labelBn = "ভিডিও — WhatsApp Status",
        labelEn = "Video — WhatsApp Status",
        labelHi = "वीडियो — WhatsApp Status"
    ),
    TELEGRAM(
        candidatePackages = listOf("org.telegram.messenger", "org.telegram.messenger.web"),
        labelBn = "ভিডিও — Telegram",
        labelEn = "Video — Telegram",
        labelHi = "वीडियो — Telegram"
    );

    fun label(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> labelBn
        LANG_HI -> labelHi
        else -> labelEn
    }

    fun label(isEnglish: Boolean): String = if (isEnglish) labelEn else labelBn
}

sealed class RecitationFetchResult {
    data class Success(
        val files: List<File>,
        val reciter: QuranReciter
    ) : RecitationFetchResult()

    data class Failure(
        val reason: String
    ) : RecitationFetchResult()
}

sealed class RecitationVideoBundleResult {
    data class Success(
        val passage: DailyAyahPassage,
        val files: List<File>,
        val ayahDurationsMs: List<Long>,
        val reciter: QuranReciter
    ) : RecitationVideoBundleResult() {
        val totalRecitationSeconds: Double
            get() {
                val gapsMs = if (ayahDurationsMs.size > 1) (ayahDurationsMs.size - 1) * 260L else 0L
                return (ayahDurationsMs.sum() + gapsMs) / 1000.0
            }
    }

    data class Failure(
        val fallbackPassage: DailyAyahPassage,
        val reason: String
    ) : RecitationVideoBundleResult()
}

/**
 * Renders any Nur Bangla Share Card into a vertical 1080x1920 H.264 MP4 video with:
 * - Subtle Ken Burns slow zoom (1.00x -> 1.06x smooth ease-in-out so the frame is never frozen)
 * - User-approved VibeWave royalty-free background music (Garden Oasis Echoes / Shadows of the Cypress)
 *   trimmed or looped seamlessly for 15 / 30 / 60s at user's chosen volume (10/20/30/40%, default 30%)
 * - For Ayah videos (v1.13): downloads real human Tajweed MP3 recitation for every ayat in the
 *   passage from EveryAyah.com (`https://everyayah.com/data`), plays recitation at FULL volume (100%)
 *   with soft background music (~10% gain) underneath, auto-extends duration up to 90s so no ayat is
 *   ever cut off, and cleanly falls back to music-only if offline (never partial recitation, never TTS).
 * - Direct video share to Facebook, Facebook Story, Instagram Story/Reels, WhatsApp Status,
 *   Telegram, plus zero-permission Gallery save (Movies/NurBangla).
 */
class VideoDurationLimitExceededException(
    val estimatedSeconds: Int,
    val maxSeconds: Int = ShareCardVideoGenerator.MAX_EXPORT_VIDEO_DURATION_SECONDS
) : IllegalArgumentException("Video length (${estimatedSeconds}s) exceeds maximum allowed ${maxSeconds}s")

data class VideoDurationLimitCheck(
    val estimatedSeconds: Int,
    val maxAllowedSeconds: Int = ShareCardVideoGenerator.MAX_EXPORT_VIDEO_DURATION_SECONDS,
    val exceedsLimit: Boolean
)

object ShareCardVideoGenerator {

    const val VIDEO_WIDTH = 1080
    const val VIDEO_HEIGHT = 1920
    const val VIDEO_FPS = 15
    const val MIN_AYAH_VIDEO_DURATION_SECONDS = 30
    const val MAX_EXPORT_VIDEO_DURATION_SECONDS = 60
    const val MAX_VIDEO_DURATION_SECONDS = 90
    const val MAX_AYAH_VIDEO_DURATION_SECONDS = 300
    private const val VIDEO_BITRATE = 3_500_000
    private const val MAX_ZOOM_DELTA = 0.06f

    const val TARGET_SAMPLE_RATE = 44_100
    const val TARGET_CHANNELS = 2
    private const val AYAH_GAP_MS = 260

    val VOLUME_OPTIONS_PERCENT: List<Int> = listOf(10, 20, 30, 40)
    const val DEFAULT_VOLUME_PERCENT: Int = 30

    /**
     * Soft music gain (~10% perceived loudness) played underneath full-volume Quran recitation
     * so Tajweed voice always remains crystal clear.
     */
    const val RECITATION_UNDERLAY_MUSIC_GAIN: Float = 0.14f

    /**
     * Maps user volume preset (10% / 20% / 30% / 40%) to a pleasant, clearly audible
     * linear amplitude gain for both in-app MediaPlayer preview and MP4 AAC mixing.
     * At default 30%, gain is 0.62f (clearly audible on phone speakers while remaining soft & calm).
     */
    fun volumePercentToGain(volumePercent: Int): Float {
        return when (volumePercent.coerceIn(10, 40)) {
            in 0..14 -> 0.24f
            in 15..24 -> 0.42f
            in 25..34 -> 0.62f
            else -> 0.85f
        }
    }

    /**
     * Smooth ease-in-out Ken Burns zoom scale in [1.0f, 1.06f] for progress in [0f, 1f].
     */
    fun kenBurnsScale(progress: Float): Float {
        val p = progress.coerceIn(0f, 1f)
        val eased = (1.0 - cos(p * PI)) * 0.5
        return 1.0f + (MAX_ZOOM_DELTA * eased.toFloat())
    }

    /**
     * Computes final video duration in seconds (v1.14 + v1.16):
     * - For [ShareCardItemType.AYAH] with [AyahPassageLength.FULL]: enforces at least
     *   [MIN_AYAH_VIDEO_DURATION_SECONDS] (30s) and auto-extends up to 300s to fit the entire recitation.
     * - For [ShareCardItemType.AYAH] with fixed ayat count (`1`, `3`, `5`): when real recitation is
     *   available, video duration equals the exact recitation duration (never padded to 30s, never looped,
     *   never cut mid-ayat).
     * - For [ShareCardItemType.HADITH]: when Bangla narration audio is available, fits the complete
     *   narration; otherwise respects user's chosen 15 / 30 / 60s music duration unchanged.
     */
    fun computeEffectiveVideoDurationSeconds(
        requestedSeconds: Int,
        recitationDurationSeconds: Double?,
        itemType: ShareCardItemType = ShareCardItemType.HADITH,
        passageLength: AyahPassageLength = AyahPassageLength.FULL
    ): Int {
        if (itemType == ShareCardItemType.AYAH) {
            if (passageLength != AyahPassageLength.FULL) {
                if (recitationDurationSeconds != null && recitationDurationSeconds > 0.0) {
                    return ceil(recitationDurationSeconds + 0.8).toInt()
                        .coerceIn(2, MAX_AYAH_VIDEO_DURATION_SECONDS)
                }
                return requestedSeconds.coerceIn(1, MAX_VIDEO_DURATION_SECONDS)
            }
            val baseMin = maxOf(requestedSeconds, MIN_AYAH_VIDEO_DURATION_SECONDS)
                .coerceAtMost(MAX_AYAH_VIDEO_DURATION_SECONDS)
            if (recitationDurationSeconds == null || recitationDurationSeconds <= 0.0) {
                return baseMin
            }
            val needed = ceil(recitationDurationSeconds + 1.0).toInt()
            return maxOf(baseMin, needed).coerceAtMost(MAX_AYAH_VIDEO_DURATION_SECONDS)
        }
        val safeRequested = requestedSeconds.coerceIn(1, MAX_VIDEO_DURATION_SECONDS)
        if (recitationDurationSeconds == null || recitationDurationSeconds <= 0.0) {
            return safeRequested
        }
        val needed = ceil(recitationDurationSeconds + 0.8).toInt()
        return maxOf(safeRequested, needed).coerceAtMost(MAX_VIDEO_DURATION_SECONDS)
    }

    /**
     * Scales a raw millisecond duration by [speedRate] (e.g. 30_000ms at 1.25x -> 24_000ms,
     * 30_000ms at 0.95x -> 31_579ms).
     */
    internal fun computeScaledDurationMs(rawDurationMs: Long, speedRate: Float): Long {
        val safeSpeed = AudioPlaybackSpeed.sanitizeRate(speedRate).toDouble()
        return kotlin.math.round(rawDurationMs.coerceAtLeast(1L).toDouble() / safeSpeed)
            .toLong()
            .coerceAtLeast(250L)
    }

    /**
     * Scales per-ayah millisecond durations by [speedRate] so scrolling text timing matches the
     * time-scaled audio track in the exported MP4.
     */
    internal fun computeSpeedScaledAyahDurationsMs(
        rawDurationsMs: List<Long>,
        speedRate: Float
    ): List<Long> {
        if (rawDurationsMs.isEmpty()) return emptyList()
        return rawDurationsMs.map { computeScaledDurationMs(it, speedRate) }
    }

    /**
     * Upfront check of whether the selected content, duration, and playback speed would exceed
     * the strict 60-second ([MAX_EXPORT_VIDEO_DURATION_SECONDS]) maximum video export limit.
     *
     * Called BEFORE starting MediaCodec rendering so the user sees the notice immediately
     * without waiting for a long render.
     */
    fun evaluateExportVideoDuration(
        requestedSeconds: Int,
        itemType: ShareCardItemType,
        playbackSpeedRate: Float = AudioPlaybackSpeed.DEFAULT.rate,
        passage: DailyAyahPassage? = null,
        measuredAudioDurationSeconds: Double? = null,
        passageLength: AyahPassageLength = AyahPassageLength.FULL
    ): VideoDurationLimitCheck {
        val safeSpeed = AudioPlaybackSpeed.sanitizeRate(playbackSpeedRate).toDouble()
        val effectiveAudioSec: Double? = when {
            measuredAudioDurationSeconds != null && measuredAudioDurationSeconds > 0.0 ->
                measuredAudioDurationSeconds / safeSpeed
            itemType == ShareCardItemType.AYAH && passage != null && passage.ayahs.isNotEmpty() -> {
                val rawAyahSum = passage.ayahs.sumOf { DailyInspirationCatalog.estimateAyahRecitationSeconds(it) }
                val rawGaps = if (passage.ayahs.size > 1) (passage.ayahs.size - 1) * (AYAH_GAP_MS / 1000.0) else 0.0
                (rawAyahSum + rawGaps) / safeSpeed
            }
            else -> null
        }

        val estimatedSec = when {
            effectiveAudioSec != null -> {
                if (itemType == ShareCardItemType.AYAH && passageLength == AyahPassageLength.FULL && passage?.requestedCount == null) {
                    val baseMin = maxOf(requestedSeconds, MIN_AYAH_VIDEO_DURATION_SECONDS)
                        .coerceAtMost(MAX_EXPORT_VIDEO_DURATION_SECONDS)
                    maxOf(baseMin, ceil(effectiveAudioSec + 0.8).toInt())
                } else {
                    ceil(effectiveAudioSec + 0.8).toInt().coerceAtLeast(2)
                }
            }
            else -> {
                // Non-recitation (music-only / Dua): scale requested duration when slowed down,
                // or keep requestedSeconds if within 15/30/60s preset.
                val scaledReq = ceil(requestedSeconds.coerceAtLeast(1).toDouble() / safeSpeed).toInt()
                if (safeSpeed < 1.0) scaledReq else requestedSeconds.coerceAtLeast(1)
            }
        }

        return VideoDurationLimitCheck(
            estimatedSeconds = estimatedSec,
            maxAllowedSeconds = MAX_EXPORT_VIDEO_DURATION_SECONDS,
            exceedsLimit = estimatedSec > MAX_EXPORT_VIDEO_DURATION_SECONDS
        )
    }

    /**
     * Localized upfront notice shown whenever a video would exceed the 60-second maximum.
     */
    fun maxDurationExceededMessage(lang: String, estimatedSeconds: Int? = null): String {
        val norm = normalizeLanguageCode(lang)
        val estPart = if (estimatedSeconds != null && estimatedSeconds > MAX_EXPORT_VIDEO_DURATION_SECONDS) {
            when (norm) {
                LANG_BN -> " (আনুমানিক ${BanglaUtils.toBanglaNumber(estimatedSeconds)} সেকেন্ড)"
                LANG_HI -> " (अनुमानित ${BanglaUtils.toHindiNumber(estimatedSeconds)} सेकंड)"
                else -> " (estimated ${estimatedSeconds}s)"
            }
        } else {
            ""
        }
        return when (norm) {
            LANG_BN -> "ভিডিওর দৈর্ঘ্য ১ মিনিটের (৬০ সেকেন্ড) বেশি$estPart — সর্বোচ্চ ১ মিনিটের বেশি ভিডিও তৈরি করা যাবে না। কম আয়াত নির্বাচন করুন বা গতি বাড়ান।"
            LANG_HI -> "वीडियो की अवधि १ मिनट (६० सेकंड) से अधिक है$estPart — १ मिनट से अधिक लंबा वीडियो नहीं बनाया जा सकता। कम आयतें चुनें या गति बढ़ाएँ।"
            else -> "Video length exceeds the 1-minute (60s) maximum$estPart — cannot render beyond 1 minute. Choose fewer ayats or increase playback speed."
        }
    }

    /**
     * Builds the deterministic cached output MP4 filename including the playback speed tag
     * so changing speed always writes to a distinct file and never serves a stale 1x render.
     */
    internal fun buildVideoOutputFilename(
        dateKey: String,
        itemType: ShareCardItemType,
        durationSeconds: Int,
        music: ShareVideoMusic,
        volumePercent: Int,
        hasRecitation: Boolean,
        playbackSpeedRate: Float
    ): String {
        val safeSpeed = AudioPlaybackSpeed.sanitizeRate(playbackSpeedRate)
        val speedTag = "_spd${(safeSpeed * 100f).roundToInt()}"
        val recTag = if (hasRecitation) "_rec" else ""
        return "nur_bangla_${dateKey}_${itemType.name.lowercase()}_${durationSeconds}s_${music.name.lowercase()}_v${volumePercent}${speedTag}${recTag}.mp4"
    }

    /**
     * Pitch-preserving WSOLA (Waveform Similarity Overlap-Add) time-scaler for canonical 44.1 kHz
     * stereo 16-bit PCM. Scales audio duration by `1 / speedRate` (e.g. `1.25x` -> 80% length,
     * `0.95x` -> 105.26% length, `0.75x` -> 133.33% length) while keeping natural voice pitch.
     */
    internal fun timeScaleStereoPcm(pcm: ShortArray, speedRate: Float): ShortArray {
        val safeSpeed = AudioPlaybackSpeed.sanitizeRate(speedRate)
        if (pcm.size < TARGET_CHANNELS * 4 || kotlin.math.abs(safeSpeed - 1.0f) < 0.005f) {
            return pcm
        }
        val srcFrames = pcm.size / TARGET_CHANNELS
        val dstFrames = kotlin.math.round(srcFrames.toDouble() / safeSpeed.toDouble())
            .toInt()
            .coerceAtLeast(1)

        // Very short buffers fall back to linear interpolation
        val windowFrames = 1764 // 40ms @ 44.1 kHz
        val synthesisHop = windowFrames / 2 // 20ms (50% Hann overlap sums to exact 1.0)
        if (srcFrames <= windowFrames * 2 || dstFrames <= windowFrames) {
            val dst = ShortArray(dstFrames * TARGET_CHANNELS)
            val ratio = srcFrames.toDouble() / dstFrames.toDouble()
            for (f in 0 until dstFrames) {
                val pos = f * ratio
                val i0 = pos.toInt().coerceIn(0, srcFrames - 1)
                val i1 = (i0 + 1).coerceAtMost(srcFrames - 1)
                val frac = (pos - i0).toFloat()
                val l = pcm[i0 * 2] + (pcm[i1 * 2] - pcm[i0 * 2]) * frac
                val r = pcm[i0 * 2 + 1] + (pcm[i1 * 2 + 1] - pcm[i0 * 2 + 1]) * frac
                dst[f * 2] = l.roundToInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                dst[f * 2 + 1] = r.roundToInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            return dst
        }

        val hann = FloatArray(windowFrames) { i ->
            (0.5 * (1.0 - cos(2.0 * PI * i.toDouble() / windowFrames.toDouble()))).toFloat()
        }
        val outAccumL = FloatArray(dstFrames)
        val outAccumR = FloatArray(dstFrames)
        val weightSum = FloatArray(dstFrames)

        val searchRadius = 180 // ~4ms cross-correlation alignment window
        var outPos = 0
        var prevSrcEnd = 0

        while (outPos < dstFrames) {
            val nominalSrcStart = kotlin.math.round(outPos.toDouble() * safeSpeed.toDouble()).toInt()
                .coerceIn(0, (srcFrames - windowFrames).coerceAtLeast(0))

            // Fine phase alignment near nominalSrcStart against expected continuation from previous grain
            val bestSrcStart = if (outPos == 0 || prevSrcEnd <= 0) {
                nominalSrcStart
            } else {
                val minStart = (nominalSrcStart - searchRadius).coerceAtLeast(0)
                val maxStart = (nominalSrcStart + searchRadius).coerceAtMost((srcFrames - windowFrames).coerceAtLeast(0))
                val refStart = (prevSrcEnd - synthesisHop).coerceIn(0, (srcFrames - synthesisHop).coerceAtLeast(0))
                var bestOffset = nominalSrcStart
                var bestScore = Double.NEGATIVE_INFINITY
                val step = 6 // coarse stride keeps DSP < 15ms on mobile CPUs
                var cand = minStart
                while (cand <= maxStart) {
                    var dot = 0.0
                    var idx = 0
                    while (idx < synthesisHop) {
                        dot += pcm[(refStart + idx) * 2].toDouble() * pcm[(cand + idx) * 2].toDouble()
                        idx += step
                    }
                    if (dot > bestScore) {
                        bestScore = dot
                        bestOffset = cand
                    }
                    cand += step
                }
                bestOffset
            }

            val framesToCopy = minOf(windowFrames, dstFrames - outPos, srcFrames - bestSrcStart)
            for (i in 0 until framesToCopy) {
                val w = hann[i]
                val sIdx = (bestSrcStart + i) * 2
                val dIdx = outPos + i
                outAccumL[dIdx] += pcm[sIdx] * w
                outAccumR[dIdx] += pcm[sIdx + 1] * w
                weightSum[dIdx] += w
            }
            prevSrcEnd = bestSrcStart + windowFrames
            outPos += synthesisHop
        }

        val out = ShortArray(dstFrames * TARGET_CHANNELS)
        for (i in 0 until dstFrames) {
            val norm = if (weightSum[i] > 0.001f) 1f / weightSum[i] else 1f
            out[i * 2] = (outAccumL[i] * norm).roundToInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            out[i * 2 + 1] = (outAccumR[i] * norm).roundToInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    /**
     * Builds the ordered EveryAyah MP3 URLs for every ayat in [passage] using [reciter].
     */
    fun buildPassageRecitationUrls(
        passage: DailyAyahPassage,
        reciter: QuranReciter
    ): List<String> {
        if (passage.surahNumber <= 0 || passage.ayahNumbers.isEmpty()) return emptyList()
        return passage.ayahNumbers.map { ayahNum ->
            QuranReciter.buildAyahUrl(reciter, passage.surahNumber, ayahNum)
        }
    }

    /**
     * Clear localized message shown whenever EveryAyah recitation cannot be downloaded
     * (offline or network error) and video falls back to music-only.
     */
    fun recitationDownloadFailedMessage(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> "তেলাওয়াত ডাউনলোড হয়নি — ইন্টারনেট চালু করে আবার চেষ্টা করুন"
        LANG_HI -> "तिलावत डाउनलोड नहीं हो सकी — इंटरनेट चालू करके फिर से कोशिश करें"
        else -> "Recitation could not be downloaded — check internet and try again"
    }

    /**
     * Downloads (or reuses cached) real EveryAyah reciter MP3s for EVERY ayat in [passage] in exact
     * order. Strict all-or-nothing: if ANY ayat fails to download, returns [RecitationFetchResult.Failure]
     * so we NEVER ship partial recitation or synthesized voice.
     */
    fun fetchPassageRecitationFiles(
        context: Context,
        passage: DailyAyahPassage,
        reciter: QuranReciter = QuranReciter.ALAFASY
    ): RecitationFetchResult {
        if (passage.surahNumber <= 0 || passage.ayahNumbers.isEmpty()) {
            return RecitationFetchResult.Failure("Invalid Surah/Ayah reference")
        }
        val cacheDir = File(context.cacheDir, "everyayah_recitations/${reciter.id}").apply { mkdirs() }
        val resultFiles = ArrayList<File>(passage.ayahNumbers.size)

        for (ayahNum in passage.ayahNumbers) {
            val fileResult = downloadSingleAyahRecitationFile(cacheDir, reciter, passage.surahNumber, ayahNum)
            if (fileResult.isFailure) {
                return RecitationFetchResult.Failure(
                    fileResult.exceptionOrNull()?.message ?: "Download failed"
                )
            }
            resultFiles.add(fileResult.getOrThrow())
        }

        return RecitationFetchResult.Success(files = resultFiles, reciter = reciter)
    }

    /**
     * Fetches the EveryAyah recitation bundle for an Ayah video (v1.14):
     * 1. Builds a contiguous same-surah passage from `ayahs_catalog.json` pre-sized toward
     *    [minTargetSeconds] (~30s).
     * 2. Downloads real EveryAyah MP3s for every ayat in order (strict all-or-nothing — never
     *    partial recitation, never TTS).
     * 3. Measures real audio duration of each MP3 via [MediaExtractor]. If total measured recitation
     *    is still under [minTargetSeconds], appends the next consecutive real ayat from the SAME
     *    surah in `ayahs_catalog.json` and downloads its MP3 until >= [minTargetSeconds] or the
     *    surah/catalog sequence ends.
     */
    fun fetchVideoRecitationBundle(
        context: Context,
        startAyah: DailyAyahItem,
        reciter: QuranReciter = QuranReciter.ALAFASY,
        minTargetSeconds: Double = MIN_AYAH_VIDEO_DURATION_SECONDS.toDouble(),
        passageLength: AyahPassageLength = AyahPassageLength.FULL,
        fixedPassage: DailyAyahPassage? = null
    ): RecitationVideoBundleResult {
        var passage = fixedPassage ?: DailyInspirationCatalog.buildAyahPassageForVideo(
            startAyah = startAyah,
            minTargetSeconds = minTargetSeconds,
            length = passageLength
        )
        if (passage.surahNumber <= 0 || passage.ayahNumbers.isEmpty()) {
            return RecitationVideoBundleResult.Failure(passage, "Invalid Surah/Ayah reference")
        }

        val cacheDir = File(context.cacheDir, "everyayah_recitations/${reciter.id}").apply { mkdirs() }
        val files = ArrayList<File>(passage.ayahNumbers.size)
        val durationsMs = ArrayList<Long>(passage.ayahNumbers.size)

        for ((idx, ayahNum) in passage.ayahNumbers.withIndex()) {
            val dl = downloadSingleAyahRecitationFile(cacheDir, reciter, passage.surahNumber, ayahNum)
            if (dl.isFailure) {
                return RecitationVideoBundleResult.Failure(
                    fallbackPassage = passage,
                    reason = dl.exceptionOrNull()?.message ?: "Download failed"
                )
            }
            val file = dl.getOrThrow()
            files.add(file)
            val fallbackMs = (DailyInspirationCatalog.estimateAyahRecitationSeconds(passage.ayahs[idx]) * 1000.0).toLong()
            durationsMs.add(measureAudioFileDurationMs(file) ?: fallbackMs)
        }

        // Only auto-extend toward ~30s when user selected Full passage on Daily Ayah (never extend a fixed reader passage).
        if (fixedPassage == null && passageLength == AyahPassageLength.FULL) {
            fun totalSec(): Double {
                val gaps = if (durationsMs.size > 1) (durationsMs.size - 1) * AYAH_GAP_MS.toLong() else 0L
                return (durationsMs.sum() + gaps) / 1000.0
            }

            while (totalSec() < minTargetSeconds) {
                val extended = DailyInspirationCatalog.extendPassageByOneAyah(passage) ?: break
                val extraNum = extended.endAyahNumber
                val dl = downloadSingleAyahRecitationFile(cacheDir, reciter, extended.surahNumber, extraNum)
                if (dl.isFailure) break
                val file = dl.getOrThrow()
                val extraAyah = extended.ayahs.last()
                val fallbackMs = (DailyInspirationCatalog.estimateAyahRecitationSeconds(extraAyah) * 1000.0).toLong()
                passage = extended
                files.add(file)
                durationsMs.add(measureAudioFileDurationMs(file) ?: fallbackMs)
            }
        }

        return RecitationVideoBundleResult.Success(
            passage = passage,
            files = files,
            ayahDurationsMs = durationsMs,
            reciter = reciter
        )
    }

    private fun downloadSingleAyahRecitationFile(
        cacheDir: File,
        reciter: QuranReciter,
        surahNumber: Int,
        ayahNumber: Int
    ): Result<File> {
        val targetFile = File(cacheDir, "${surahNumber}_${ayahNumber}.mp3")
        if (targetFile.exists() && targetFile.length() > 1024L) {
            return Result.success(targetFile)
        }

        val urlStr = QuranReciter.buildAyahUrl(reciter, surahNumber, ayahNumber)
        val tmpFile = File(cacheDir, "${surahNumber}_${ayahNumber}.mp3.tmp")
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8_000
                readTimeout = 12_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "NurBangla/1.14 (Android)")
            }
            val code = conn.responseCode
            if (code != HttpURLConnection.HTTP_OK) {
                tmpFile.delete()
                return Result.failure(IllegalStateException("HTTP $code for $urlStr"))
            }
            conn.inputStream.use { input ->
                FileOutputStream(tmpFile).use { output ->
                    input.copyTo(output, bufferSize = 16 * 1024)
                    output.flush()
                }
            }
            if (!tmpFile.exists() || tmpFile.length() <= 1024L) {
                tmpFile.delete()
                return Result.failure(IllegalStateException("Empty MP3 response for $urlStr"))
            }
            if (targetFile.exists()) targetFile.delete()
            if (!tmpFile.renameTo(targetFile)) {
                tmpFile.copyTo(targetFile, overwrite = true)
                tmpFile.delete()
            }
            Result.success(targetFile)
        } catch (e: Exception) {
            tmpFile.delete()
            Result.failure(e)
        } finally {
            runCatching { conn?.disconnect() }
        }
    }

    internal fun measureAudioFileDurationMs(file: File): Long? {
        val extractor = MediaExtractor()
        return try {
            extractor.setDataSource(file.absolutePath)
            for (i in 0 until extractor.trackCount) {
                val fmt = extractor.getTrackFormat(i)
                val mime = fmt.getString(MediaFormat.KEY_MIME).orEmpty()
                if (mime.startsWith("audio/") && fmt.containsKey(MediaFormat.KEY_DURATION)) {
                    val us = fmt.getLong(MediaFormat.KEY_DURATION)
                    if (us > 0L) return (us / 1000L).coerceAtLeast(500L)
                }
            }
            null
        } catch (_: Exception) {
            null
        } finally {
            runCatching { extractor.release() }
        }
    }

    /**
     * Mixes full-volume Quran recitation PCM (when present) with soft background music PCM into
     * 16-bit little-endian stereo PCM bytes of length `totalStereoFrames * 2 * 2`.
     *
     * Rules:
     * - When [recitationPcm] is present: recitation plays at FULL volume (1.0f), never faded or cut;
     *   background music (if [musicPcm] is present) plays softly underneath at ~10% gain
     *   ([RECITATION_UNDERLAY_MUSIC_GAIN]) with a gentle 0.6s fade-out at the very end.
     * - When [recitationPcm] is null/empty (Hadith video or Ayah offline fallback): background music
     *   plays at user's chosen [musicVolumePercent] (10/20/30/40%, default 30%) with 0.5s end fade-out.
     */
    fun mixRecitationAndMusicPcm(
        recitationPcm: ShortArray?,
        musicPcm: ShortArray?,
        totalStereoFrames: Int,
        musicVolumePercent: Int = DEFAULT_VOLUME_PERCENT
    ): ByteArray {
        val totalShorts = (totalStereoFrames * TARGET_CHANNELS).coerceAtLeast(TARGET_CHANNELS)
        val hasRecitation = recitationPcm != null && recitationPcm.isNotEmpty()
        val hasMusic = musicPcm != null && musicPcm.isNotEmpty()

        val musicGain = if (hasRecitation) {
            RECITATION_UNDERLAY_MUSIC_GAIN
        } else {
            volumePercentToGain(musicVolumePercent)
        }
        val fadeOutShorts = ((if (hasRecitation) 0.6f else 0.5f) * TARGET_SAMPLE_RATE * TARGET_CHANNELS)
            .toInt()
            .coerceAtMost(totalShorts / 4)

        val outBytes = ByteArray(totalShorts * 2)
        val outBuf = ByteBuffer.wrap(outBytes).order(ByteOrder.LITTLE_ENDIAN)

        for (i in 0 until totalShorts) {
            var mixed = 0f
            if (hasRecitation && i < recitationPcm!!.size) {
                // Recitation at FULL 100% volume — never cut or faded out mid-ayat
                mixed += recitationPcm[i].toFloat()
            }
            if (hasMusic) {
                val fadeMul = if (i >= totalShorts - fadeOutShorts && fadeOutShorts > 0) {
                    (totalShorts - i).toFloat() / fadeOutShorts.toFloat()
                } else {
                    1f
                }
                mixed += musicPcm!![i % musicPcm.size].toFloat() * musicGain * fadeMul
            }
            val clamped = mixed.roundToInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            outBuf.putShort(clamped.toShort())
        }
        return outBytes
    }

    private data class EncodedAacTrack(
        val format: MediaFormat,
        val samples: List<Pair<ByteArray, Long>> // (encoded bytes, ptsUs)
    )

    private data class DecodedRecitationSequence(
        val pcm: ShortArray,
        val ayahDurationsMs: List<Long>
    )

    fun generateVideoMp4(
        context: Context,
        cardBitmap: Bitmap,
        dateKey: String,
        duration: ShareVideoDuration,
        music: ShareVideoMusic,
        volumePercent: Int = DEFAULT_VOLUME_PERCENT,
        itemType: ShareCardItemType = ShareCardItemType.HADITH,
        recitationFiles: List<File> = emptyList(),
        passageLength: AyahPassageLength = AyahPassageLength.FULL,
        playbackSpeedRate: Float = AudioPlaybackSpeed.DEFAULT.rate,
        scrollingRendererFactory: ((effectiveDurationSeconds: Int, decodedAyahDurationsMs: List<Long>) -> AyahScrollingVideoRenderer)? = null,
        onDurationResolved: (Int) -> Unit = {},
        onProgress: (Float) -> Unit = {}
    ): Result<File> = runCatching {
        val outDir = File(context.cacheDir, "shared_videos").apply { mkdirs() }
        outDir.listFiles()?.forEach { old ->
            if (old.isFile && System.currentTimeMillis() - old.lastModified() > 24 * 60 * 60 * 1000L) {
                old.delete()
            }
        }
        val safeVol = volumePercent.coerceIn(10, 40)
        val safeSpeedRate = AudioPlaybackSpeed.sanitizeRate(playbackSpeedRate)

        // Step 1: Decode EveryAyah recitation MP3s (Ayah) or Bangla narration Opus (Hadith) to 44.1kHz stereo PCM
        // and apply user's chosen playback speed (preset or custom e.g. 0.95x / 1.25x).
        val decodedRecitation: DecodedRecitationSequence? = if (recitationFiles.isNotEmpty()) {
            decodeRecitationSequenceToCanonicalPcm(recitationFiles)
        } else {
            null
        }
        val rawRecitationPcm: ShortArray? = decodedRecitation?.pcm
        val recitationPcm: ShortArray? = rawRecitationPcm?.let { pcm ->
            timeScaleStereoPcm(pcm, safeSpeedRate)
        }
        val scaledAyahDurationsMs: List<Long> = computeSpeedScaledAyahDurationsMs(
            rawDurationsMs = decodedRecitation?.ayahDurationsMs.orEmpty(),
            speedRate = safeSpeedRate
        )
        val recitationDurationSec: Double? = recitationPcm?.let { pcm ->
            (pcm.size.toDouble() / TARGET_CHANNELS) / TARGET_SAMPLE_RATE.toDouble()
        }
        val rawEffectiveDurationSeconds = if (recitationDurationSec != null) {
            computeEffectiveVideoDurationSeconds(
                requestedSeconds = duration.seconds,
                recitationDurationSeconds = recitationDurationSec,
                itemType = itemType,
                passageLength = passageLength
            )
        } else {
            // Music-only / scrolling text without recitation: apply user playback speed to duration
            if (kotlin.math.abs(safeSpeedRate - 1.0f) >= 0.005f) {
                ceil(duration.seconds.toDouble() / safeSpeedRate.toDouble()).toInt().coerceAtLeast(2)
            } else {
                computeEffectiveVideoDurationSeconds(
                    requestedSeconds = duration.seconds,
                    recitationDurationSeconds = null,
                    itemType = itemType,
                    passageLength = passageLength
                )
            }
        }

        // Feature 3 (v1.25): Enforce strict 60-second maximum — NEVER render past 1 minute.
        if (rawEffectiveDurationSeconds > MAX_EXPORT_VIDEO_DURATION_SECONDS) {
            throw VideoDurationLimitExceededException(
                estimatedSeconds = rawEffectiveDurationSeconds,
                maxSeconds = MAX_EXPORT_VIDEO_DURATION_SECONDS
            )
        }
        val effectiveDurationSeconds = rawEffectiveDurationSeconds.coerceAtMost(MAX_EXPORT_VIDEO_DURATION_SECONDS)
        onDurationResolved(effectiveDurationSeconds)

        // v1.18 Fix 5: Ayah videos (always) and Hadith videos with narration MUST use the scrolling
        // renderer. Never silently fall back to a static Ken Burns card — fail loudly instead.
        val requiresScrolling = itemType == ShareCardItemType.AYAH ||
            (itemType == ShareCardItemType.HADITH && recitationPcm != null)
        val activeScrollingRenderer: AyahScrollingVideoRenderer? = if (requiresScrolling) {
            val factory = checkNotNull(scrollingRendererFactory) {
                "Scrolling video renderer is required for ${itemType.name} video export"
            }
            factory.invoke(
                effectiveDurationSeconds,
                scaledAyahDurationsMs
            )
        } else {
            scrollingRendererFactory?.invoke(effectiveDurationSeconds, scaledAyahDurationsMs)
        }

        val outFile = File(
            outDir,
            buildVideoOutputFilename(
                dateKey = dateKey,
                itemType = itemType,
                durationSeconds = effectiveDurationSeconds,
                music = music,
                volumePercent = safeVol,
                hasRecitation = recitationPcm != null,
                playbackSpeedRate = safeSpeedRate
            )
        )
        if (outFile.exists()) outFile.delete()

        // Ensure card bitmap matches 1080x1920 vertical video aspect cleanly (used only for music-only Hadith video)
        val sourceBitmap = if (activeScrollingRenderer != null) {
            null
        } else if (cardBitmap.width == VIDEO_WIDTH && cardBitmap.height == VIDEO_HEIGHT) {
            cardBitmap
        } else {
            Bitmap.createScaledBitmap(cardBitmap, VIDEO_WIDTH, VIDEO_HEIGHT, true)
        }

        val totalFrames = effectiveDurationSeconds * VIDEO_FPS
        val targetDurationUs = effectiveDurationSeconds * 1_000_000L

        // Step 2: Decode only needed seconds of background music & mix with recitation (if any) into AAC
        val preScaledAudio: EncodedAacTrack? = if (music.rawResId != null || recitationPcm != null) {
            runCatching {
                buildMixedAacTrack(
                    context = context,
                    musicRawResId = music.rawResId,
                    recitationPcm = recitationPcm,
                    durationSeconds = effectiveDurationSeconds,
                    musicVolumePercent = safeVol
                )
            }.getOrNull()
        } else {
            null
        }

        var encoder: MediaCodec? = null
        var muxer: MediaMuxer? = null
        var inputSurface: android.view.Surface? = null
        var muxerStarted = false

        try {
            val videoFormat = MediaFormat.createVideoFormat(
                MediaFormat.MIMETYPE_VIDEO_AVC,
                VIDEO_WIDTH,
                VIDEO_HEIGHT
            ).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
                setInteger(MediaFormat.KEY_BIT_RATE, VIDEO_BITRATE)
                setInteger(MediaFormat.KEY_FRAME_RATE, VIDEO_FPS)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 2)
            }

            encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
            encoder.configure(videoFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            inputSurface = encoder.createInputSurface()
            encoder.start()

            muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)

            val audioFormat: MediaFormat? = preScaledAudio?.format

            var videoTrackIndex = -1
            var audioTrackIndex = -1
            val bufferInfo = MediaCodec.BufferInfo()
            val drawPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            val matrix = Matrix()
            var outputVideoFrameIndex = 0L

            // Software offscreen bitmap guarantees 100% visual parity with preview frames across all SoCs
            // (eliminates hardware-canvas shadow/clipRect differences on Qualcomm/MediaTek/Exynos).
            val frameBitmap: Bitmap? = if (activeScrollingRenderer != null) {
                Bitmap.createBitmap(VIDEO_WIDTH, VIDEO_HEIGHT, Bitmap.Config.ARGB_8888)
            } else {
                null
            }
            val frameCanvas: Canvas? = frameBitmap?.let { Canvas(it) }

            fun drainEncoder(endOfStream: Boolean) {
                if (endOfStream) {
                    encoder.signalEndOfInputStream()
                }
                while (true) {
                    val outIdx = encoder.dequeueOutputBuffer(bufferInfo, 10_000L)
                    when {
                        outIdx == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                            if (!endOfStream) break
                        }
                        outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            check(!muxerStarted) { "Video output format changed after muxer started" }
                            videoTrackIndex = muxer.addTrack(encoder.outputFormat)
                            if (audioFormat != null) {
                                audioTrackIndex = muxer.addTrack(audioFormat)
                            }
                            muxer.start()
                            muxerStarted = true
                        }
                        outIdx >= 0 -> {
                            val encodedData = encoder.getOutputBuffer(outIdx)
                            if (encodedData != null && bufferInfo.size > 0 &&
                                (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 &&
                                muxerStarted
                            ) {
                                encodedData.position(bufferInfo.offset)
                                encodedData.limit(bufferInfo.offset + bufferInfo.size)
                                // v1.18 Fix 5: Always stamp deterministic 0-based monotonic PTS matching audio track!
                                // Surface.lockCanvas/lockHardwareCanvas stamps device-uptime wall-clock PTS (thousands
                                // of seconds, spaced by encode time ~5ms), which froze frame 0 in MP4 players/Facebook.
                                val pts = computeVideoFramePtsUs(outputVideoFrameIndex++, VIDEO_FPS)
                                bufferInfo.presentationTimeUs = pts
                                muxer.writeSampleData(videoTrackIndex, encodedData, bufferInfo)
                            }
                            encoder.releaseOutputBuffer(outIdx, false)
                            if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                                break
                            }
                        }
                    }
                }
            }

            try {
                // Render frames: synced karaoke scrolling for Ayah & narrated Hadith videos, Ken Burns for music-only Hadith
                for (frameIdx in 0 until totalFrames) {
                    val frameTimeMs = (frameIdx.toLong() * 1000L) / VIDEO_FPS.toLong()
                    val progress = if (totalFrames > 1) frameIdx.toFloat() / (totalFrames - 1).toFloat() else 0f
                    if (activeScrollingRenderer != null && frameBitmap != null && frameCanvas != null) {
                        activeScrollingRenderer.drawFrameAt(frameCanvas, frameTimeMs)
                        val surfaceCanvas = inputSurface.lockCanvas(null)
                        try {
                            surfaceCanvas.drawBitmap(frameBitmap, 0f, 0f, null)
                        } finally {
                            inputSurface.unlockCanvasAndPost(surfaceCanvas)
                        }
                    } else if (sourceBitmap != null) {
                        val surfaceCanvas = inputSurface.lockCanvas(null)
                        try {
                            val zoom = kenBurnsScale(progress)
                            matrix.reset()
                            matrix.postScale(zoom, zoom, VIDEO_WIDTH / 2f, VIDEO_HEIGHT / 2f)
                            surfaceCanvas.drawBitmap(sourceBitmap, matrix, drawPaint)
                        } finally {
                            inputSurface.unlockCanvasAndPost(surfaceCanvas)
                        }
                    }
                    drainEncoder(endOfStream = false)
                    if (frameIdx % 10 == 0 || frameIdx == totalFrames - 1) {
                        onProgress((frameIdx + 1).toFloat() / totalFrames.toFloat() * 0.88f)
                    }
                }
                drainEncoder(endOfStream = true)
            } finally {
                frameBitmap?.recycle()
            }

            // Write mixed AAC samples cleanly into MP4 muxer
            if (muxerStarted && audioTrackIndex >= 0 && preScaledAudio != null && preScaledAudio.samples.isNotEmpty()) {
                val audioInfo = MediaCodec.BufferInfo()
                var lastAudioPtsUs = -1L
                for ((bytes, ptsUs) in preScaledAudio.samples) {
                    if (ptsUs >= targetDurationUs) break
                    if (ptsUs > lastAudioPtsUs) {
                        val buf = ByteBuffer.wrap(bytes)
                        audioInfo.offset = 0
                        audioInfo.size = bytes.size
                        audioInfo.presentationTimeUs = ptsUs
                        audioInfo.flags = 0
                        muxer.writeSampleData(audioTrackIndex, buf, audioInfo)
                        lastAudioPtsUs = ptsUs
                    }
                }
            }

            onProgress(1.0f)
        } finally {
            runCatching { encoder?.stop() }
            runCatching { encoder?.release() }
            runCatching { inputSurface?.release() }
            if (muxerStarted) {
                runCatching { muxer?.stop() }
            }
            runCatching { muxer?.release() }
            if (sourceBitmap != null && sourceBitmap !== cardBitmap) {
                sourceBitmap.recycle()
            }
            runCatching { activeScrollingRenderer?.recycle() }
        }

        check(outFile.exists() && outFile.length() > 1024L) { "Generated MP4 is empty" }
        outFile
    }

    /**
     * Computes exact deterministic 0-based presentation timestamp (in microseconds) for encoded
     * video frame [frameIndex] at [fps], keeping video track perfectly synchronized with AAC audio.
     */
    internal fun computeVideoFramePtsUs(frameIndex: Long, fps: Int = VIDEO_FPS): Long {
        val safeFps = fps.coerceAtLeast(1).toLong()
        return (frameIndex.coerceAtLeast(0L) * 1_000_000L) / safeFps
    }

    /**
     * Decodes every EveryAyah MP3 file in [recitationFiles] in exact passage order and concatenates
     * them into a single canonical 44.1 kHz stereo 16-bit PCM array with a natural 260 ms pause
     * between consecutive ayats. Never truncates at 90s (allows up to [MAX_AYAH_VIDEO_DURATION_SECONDS]).
     * Returns null if ANY file fails to decode (never partial).
     */
    private fun decodeRecitationSequenceToCanonicalPcm(recitationFiles: List<File>): DecodedRecitationSequence? {
        if (recitationFiles.isEmpty()) return null
        val chunks = ArrayList<ShortArray>(recitationFiles.size)
        val durationsMs = ArrayList<Long>(recitationFiles.size)
        val gapShorts = (TARGET_SAMPLE_RATE * TARGET_CHANNELS * AYAH_GAP_MS) / 1000
        var totalShorts = 0
        val maxTotalShorts = MAX_AYAH_VIDEO_DURATION_SECONDS * TARGET_SAMPLE_RATE * TARGET_CHANNELS

        for ((idx, file) in recitationFiles.withIndex()) {
            if (!file.exists() || file.length() <= 1024L) return null
            val decoded = decodeAudioFileToCanonicalPcm(
                file = file,
                maxDurationSec = MAX_AYAH_VIDEO_DURATION_SECONDS
            ) ?: return null
            if (decoded.isEmpty()) return null
            chunks.add(decoded)
            val chunkMs = ((decoded.size / TARGET_CHANNELS).toLong() * 1000L) / TARGET_SAMPLE_RATE.toLong()
            durationsMs.add(chunkMs.coerceAtLeast(500L))
            totalShorts += decoded.size
            if (idx < recitationFiles.lastIndex) {
                totalShorts += gapShorts
            }
        }

        val cappedTotal = totalShorts.coerceAtMost(maxTotalShorts)
        val combined = ShortArray(cappedTotal)
        var offset = 0
        for ((idx, chunk) in chunks.withIndex()) {
            val copyLen = chunk.size.coerceAtMost(cappedTotal - offset)
            if (copyLen <= 0) break
            System.arraycopy(chunk, 0, combined, offset, copyLen)
            offset += copyLen
            if (idx < chunks.lastIndex) {
                offset = (offset + gapShorts).coerceAtMost(cappedTotal)
            }
        }
        return if (combined.isNotEmpty()) DecodedRecitationSequence(combined, durationsMs) else null
    }

    private fun buildMixedAacTrack(
        context: Context,
        @RawRes musicRawResId: Int?,
        recitationPcm: ShortArray?,
        durationSeconds: Int,
        musicVolumePercent: Int
    ): EncodedAacTrack? {
        val musicPcm: ShortArray? = if (musicRawResId != null) {
            decodeRawResourceToCanonicalPcm(
                context = context,
                rawResId = musicRawResId,
                maxDurationSec = durationSeconds + 1
            )
        } else {
            null
        }
        if (musicPcm == null && recitationPcm == null) return null

        val totalStereoFrames = durationSeconds * TARGET_SAMPLE_RATE
        val mixedPcmBytes = mixRecitationAndMusicPcm(
            recitationPcm = recitationPcm,
            musicPcm = musicPcm,
            totalStereoFrames = totalStereoFrames,
            musicVolumePercent = musicVolumePercent
        )
        return encodeCanonicalPcmToAac(mixedPcmBytes, durationSeconds)
    }

    private fun decodeRawResourceToCanonicalPcm(
        context: Context,
        @RawRes rawResId: Int,
        maxDurationSec: Int
    ): ShortArray? {
        val extractor = MediaExtractor()
        return try {
            val afd = context.resources.openRawResourceFd(rawResId)
            extractor.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            afd.close()
            decodeExtractorToCanonicalPcm(extractor, maxDurationSec)
        } catch (_: Exception) {
            null
        } finally {
            runCatching { extractor.release() }
        }
    }

    private fun decodeAudioFileToCanonicalPcm(
        file: File,
        maxDurationSec: Int
    ): ShortArray? {
        val extractor = MediaExtractor()
        return try {
            extractor.setDataSource(file.absolutePath)
            decodeExtractorToCanonicalPcm(extractor, maxDurationSec)
        } catch (_: Exception) {
            null
        } finally {
            runCatching { extractor.release() }
        }
    }

    /**
     * Decodes an audio stream (MP3/M4A) via [MediaCodec] up to [maxDurationSec] seconds,
     * converting channel layout (mono -> stereo) and sample rate (e.g. 48 kHz / 22.05 kHz -> 44.1 kHz)
     * into canonical 44.1 kHz stereo 16-bit interleaved PCM shorts.
     */
    private fun decodeExtractorToCanonicalPcm(
        extractor: MediaExtractor,
        maxDurationSec: Int
    ): ShortArray? {
        var decoder: MediaCodec? = null
        return try {
            var audioTrackIdx = -1
            var srcFormat: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val fmt = extractor.getTrackFormat(i)
                val mime = fmt.getString(MediaFormat.KEY_MIME).orEmpty()
                if (mime.startsWith("audio/")) {
                    audioTrackIdx = i
                    srcFormat = fmt
                    extractor.selectTrack(i)
                    break
                }
            }
            if (audioTrackIdx < 0 || srcFormat == null) return null

            var srcSampleRate = srcFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE)
            var srcChannels = srcFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
            val srcMime = srcFormat.getString(MediaFormat.KEY_MIME) ?: return null

            decoder = MediaCodec.createDecoderByType(srcMime)
            decoder.configure(srcFormat, null, null, 0)
            decoder.start()

            val maxInputBytes = (maxDurationSec.coerceAtLeast(1) + 1) * srcSampleRate * srcChannels * 2
            val pcmOut = ByteArrayOutputStream((maxInputBytes / 4).coerceIn(64 * 1024, 4 * 1024 * 1024))
            val decInfo = MediaCodec.BufferInfo()
            var decInputDone = false
            var decOutputDone = false

            while (!decOutputDone) {
                if (!decInputDone) {
                    val inIdx = decoder.dequeueInputBuffer(10_000L)
                    if (inIdx >= 0) {
                        val inBuf = decoder.getInputBuffer(inIdx)
                        if (inBuf != null) {
                            val sz = extractor.readSampleData(inBuf, 0)
                            if (sz < 0) {
                                decoder.queueInputBuffer(inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                                decInputDone = true
                            } else {
                                decoder.queueInputBuffer(inIdx, 0, sz, extractor.sampleTime, 0)
                                extractor.advance()
                            }
                        }
                    }
                }
                val outIdx = decoder.dequeueOutputBuffer(decInfo, 10_000L)
                when {
                    outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        val outFmt = decoder.outputFormat
                        if (outFmt.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                            srcSampleRate = outFmt.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                        }
                        if (outFmt.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                            srcChannels = outFmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                        }
                    }
                    outIdx >= 0 -> {
                        if (decInfo.size > 0) {
                            val outBuf = decoder.getOutputBuffer(outIdx)
                            if (outBuf != null) {
                                val chunk = ByteArray(decInfo.size)
                                outBuf.position(decInfo.offset)
                                outBuf.get(chunk)
                                pcmOut.write(chunk)
                            }
                        }
                        decoder.releaseOutputBuffer(outIdx, false)
                        val dynamicLimitBytes = (maxDurationSec.coerceAtLeast(1) + 1) * srcSampleRate * srcChannels * 2
                        if ((decInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0 ||
                            pcmOut.size() >= dynamicLimitBytes
                        ) {
                            decOutputDone = true
                        }
                    }
                }
            }

            val rawBytes = pcmOut.toByteArray()
            if (rawBytes.size < 4 || srcSampleRate <= 0 || srcChannels <= 0) return null
            val rawShorts = ShortArray(rawBytes.size / 2)
            ByteBuffer.wrap(rawBytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(rawShorts)

            normalizePcmToStereo44100(rawShorts, srcSampleRate, srcChannels)
        } catch (_: Exception) {
            null
        } finally {
            runCatching { decoder?.stop() }
            runCatching { decoder?.release() }
        }
    }

    /**
     * Converts arbitrary mono/stereo PCM at [srcSampleRate] to canonical 44.1 kHz stereo PCM
     * via clean linear interpolation.
     */
    internal fun normalizePcmToStereo44100(
        srcShorts: ShortArray,
        srcSampleRate: Int,
        srcChannels: Int
    ): ShortArray {
        val safeChannels = srcChannels.coerceAtLeast(1)
        val srcFrames = srcShorts.size / safeChannels
        if (srcFrames <= 0) return ShortArray(0)

        if (srcSampleRate == TARGET_SAMPLE_RATE && safeChannels == TARGET_CHANNELS) {
            return srcShorts
        }

        val dstFrames = ((srcFrames.toLong() * TARGET_SAMPLE_RATE.toLong()) / srcSampleRate.toLong())
            .toInt()
            .coerceAtLeast(1)
        val dst = ShortArray(dstFrames * TARGET_CHANNELS)
        val ratio = srcSampleRate.toDouble() / TARGET_SAMPLE_RATE.toDouble()

        for (outFrame in 0 until dstFrames) {
            val srcPos = outFrame * ratio
            val idx0 = srcPos.toInt().coerceIn(0, srcFrames - 1)
            val idx1 = (idx0 + 1).coerceAtMost(srcFrames - 1)
            val frac = (srcPos - idx0).toFloat()

            val base0 = idx0 * safeChannels
            val base1 = idx1 * safeChannels

            val left0 = srcShorts[base0].toFloat()
            val left1 = srcShorts[base1].toFloat()
            val left = (left0 + (left1 - left0) * frac)
                .roundToInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())

            val right = if (safeChannels >= 2) {
                val r0 = srcShorts[base0 + 1].toFloat()
                val r1 = srcShorts[base1 + 1].toFloat()
                (r0 + (r1 - r0) * frac)
                    .roundToInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            } else {
                left
            }

            dst[outFrame * 2] = left.toShort()
            dst[outFrame * 2 + 1] = right.toShort()
        }
        return dst
    }

    private fun encodeCanonicalPcmToAac(
        pcmBytes: ByteArray,
        durationSeconds: Int
    ): EncodedAacTrack? {
        var aacEncoder: MediaCodec? = null
        return try {
            val encFormat = MediaFormat.createAudioFormat(
                MediaFormat.MIMETYPE_AUDIO_AAC,
                TARGET_SAMPLE_RATE,
                TARGET_CHANNELS
            ).apply {
                setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
                setInteger(MediaFormat.KEY_BIT_RATE, 128_000)
                setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16 * 1024)
            }
            aacEncoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
            aacEncoder.configure(encFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            aacEncoder.start()

            val encodedPackets = ArrayList<Pair<ByteArray, Long>>(durationSeconds * 50)
            var outMediaFormat: MediaFormat? = null
            val encInfo = MediaCodec.BufferInfo()
            var offsetBytes = 0
            val bytesPerSampleFrame = 2 * TARGET_CHANNELS
            var encInputDone = false
            var encOutputDone = false

            while (!encOutputDone) {
                if (!encInputDone) {
                    val inIdx = aacEncoder.dequeueInputBuffer(10_000L)
                    if (inIdx >= 0) {
                        val inBuf = aacEncoder.getInputBuffer(inIdx)
                        if (inBuf != null) {
                            inBuf.clear()
                            val remaining = pcmBytes.size - offsetBytes
                            if (remaining <= 0) {
                                aacEncoder.queueInputBuffer(inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                                encInputDone = true
                            } else {
                                val toWrite = remaining.coerceAtMost(inBuf.capacity())
                                inBuf.put(pcmBytes, offsetBytes, toWrite)
                                val ptsUs = ((offsetBytes / bytesPerSampleFrame).toLong() * 1_000_000L) / TARGET_SAMPLE_RATE
                                aacEncoder.queueInputBuffer(inIdx, 0, toWrite, ptsUs, 0)
                                offsetBytes += toWrite
                            }
                        }
                    }
                }
                val outIdx = aacEncoder.dequeueOutputBuffer(encInfo, 10_000L)
                when {
                    outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        outMediaFormat = aacEncoder.outputFormat
                    }
                    outIdx >= 0 -> {
                        if (encInfo.size > 0 && (encInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                            val outBuf = aacEncoder.getOutputBuffer(outIdx)
                            if (outBuf != null) {
                                val packet = ByteArray(encInfo.size)
                                outBuf.position(encInfo.offset)
                                outBuf.get(packet)
                                encodedPackets.add(packet to encInfo.presentationTimeUs)
                            }
                        }
                        aacEncoder.releaseOutputBuffer(outIdx, false)
                        if ((encInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                            encOutputDone = true
                        }
                    }
                }
            }

            if (outMediaFormat != null && encodedPackets.isNotEmpty()) {
                EncodedAacTrack(outMediaFormat, encodedPackets)
            } else {
                null
            }
        } catch (_: Exception) {
            null
        } finally {
            runCatching { aacEncoder?.stop() }
            runCatching { aacEncoder?.release() }
        }
    }

    fun getVideoUri(context: Context, videoFile: File): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            videoFile
        )
    }

    /**
     * Saves the rendered MP4 video to Gallery (Movies/NurBangla) with zero storage permissions on API 29+.
     */
    fun saveVideoMp4ToGallery(
        context: Context,
        videoFile: File,
        dateKey: String,
        durationSeconds: Int,
        itemType: ShareCardItemType = ShareCardItemType.HADITH
    ): Result<Uri> = runCatching {
        val fileName = "NurBangla_${dateKey}_${itemType.name.lowercase()}_${durationSeconds}s_${System.currentTimeMillis() % 10000}.mp4"
        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(
                    MediaStore.Video.Media.RELATIVE_PATH,
                    "${Environment.DIRECTORY_MOVIES}/NurBangla"
                )
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
            ?: error("Could not create MediaStore video entry")
        resolver.openOutputStream(uri)?.use { out ->
            FileInputStream(videoFile).use { input ->
                input.copyTo(out)
            }
            out.flush()
        } ?: error("Could not open MediaStore video stream")

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val doneValues = ContentValues().apply {
                put(MediaStore.Video.Media.IS_PENDING, 0)
            }
            resolver.update(uri, doneValues, null, null)
        }
        uri
    }

    fun getInstalledVideoDestinations(context: Context): List<VideoShareDestination> {
        return VideoShareDestination.entries.filter { dest ->
            dest.candidatePackages.any { DailyShareCardGenerator.isPackageInstalled(context, it) }
        }
    }

    fun shareVideoToDestination(
        context: Context,
        destination: VideoShareDestination?,
        videoFile: File,
        entry: DailyInspirationEntry,
        isEnglish: Boolean,
        itemType: ShareCardItemType = ShareCardItemType.HADITH,
        reciterCreditLine: String? = null,
        ayahPassageOverride: DailyAyahPassage? = null,
        duaItem: DuaItem? = null
    ): Result<Unit> = shareVideoToDestination(
        context = context,
        destination = destination,
        videoFile = videoFile,
        entry = entry,
        languageCode = if (isEnglish) LANG_EN else LANG_BN,
        itemType = itemType,
        reciterCreditLine = reciterCreditLine,
        ayahPassageOverride = ayahPassageOverride,
        duaItem = duaItem
    )

    fun shareVideoToDestination(
        context: Context,
        destination: VideoShareDestination?,
        videoFile: File,
        entry: DailyInspirationEntry,
        languageCode: String,
        itemType: ShareCardItemType = ShareCardItemType.HADITH,
        reciterCreditLine: String? = null,
        ayahPassageOverride: DailyAyahPassage? = null,
        duaItem: DuaItem? = null
    ): Result<Unit> = runCatching {
        val uri = getVideoUri(context, videoFile)
        val caption = entry.formatShareText(
            itemType = itemType,
            lang = languageCode,
            reciterCreditLine = if (itemType == ShareCardItemType.AYAH) reciterCreditLine else null,
            ayahPassageOverride = if (itemType == ShareCardItemType.AYAH) ayahPassageOverride else null,
            duaItem = duaItem
        )
        val pm = context.packageManager

        val targetPackage = destination?.candidatePackages?.firstOrNull {
            DailyShareCardGenerator.isPackageInstalled(context, it)
        }

        if (destination?.storyAction != null && targetPackage != null) {
            context.grantUriPermission(targetPackage, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            val storyIntent = Intent(destination.storyAction).apply {
                setPackage(targetPackage)
                setDataAndType(uri, "video/mp4")
                putExtra("interactive_asset_uri", uri)
                putExtra("source_application", context.packageName)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (storyIntent.resolveActivity(pm) != null) {
                context.startActivity(storyIntent)
                return@runCatching
            }
        }

        if (targetPackage != null) {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "video/mp4"
                setPackage(targetPackage)
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, caption)
                clipData = ClipData.newUri(context.contentResolver, "Nur Bangla Share Video", uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (sendIntent.resolveActivity(pm) != null) {
                context.startActivity(sendIntent)
                return@runCatching
            }
        }

        val genericIntent = Intent(Intent.ACTION_SEND).apply {
            type = "video/mp4"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, caption)
            clipData = ClipData.newUri(context.contentResolver, "Nur Bangla Share Video", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(
            genericIntent,
            tr(languageCode, "ভিডিও কার্ড শেয়ার করুন", "Share Video Card", "वीडियो कार्ड शेयर करें")
        ).apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(chooser)
    }

    /**
     * Shares a generated MP4 video directly to a v1.16 [SocialSharePlatform] (WhatsApp, Facebook,
     * Messenger, Instagram, X, Telegram, or YouTube for Ayah video only) with the full Title +
     * hashtags + description caption in `EXTRA_TEXT` + FileProvider Uri.
     *
     * If the target app is NOT installed, does NOT crash: returns
     * [SocialShareOutcome.NotInstalledFallbackOpened] with a clear localized message and opens the
     * standard Android Share chooser.
     */
    fun shareVideoToSocialPlatform(
        context: Context,
        platform: SocialSharePlatform,
        videoFile: File,
        entry: DailyInspirationEntry,
        languageCode: String,
        itemType: ShareCardItemType = ShareCardItemType.HADITH,
        reciterCreditLine: String? = null,
        ayahPassageOverride: DailyAyahPassage? = null,
        ayahPassageLength: AyahPassageLength = AyahPassageLength.DEFAULT,
        duaItem: DuaItem? = null
    ): SocialShareOutcome {
        if (!platform.supportsVideo) {
            return SocialShareOutcome.Failed(
                tr(
                    languageCode,
                    "${platform.label(languageCode)} ভিডিও শেয়ার সমর্থন করে না",
                    "${platform.label(languageCode)} does not support video sharing",
                    "${platform.label(languageCode)} वीडियो शेयर का समर्थन नहीं करता"
                )
            )
        }
        return try {
            val uri = getVideoUri(context, videoFile)
            val caption = entry.formatPlatformShareText(
                platform = platform.toCaptionFormat(isVideo = true),
                itemType = itemType,
                lang = languageCode,
                reciterCreditLine = if (itemType == ShareCardItemType.AYAH) reciterCreditLine else null,
                ayahPassageOverride = if (itemType == ShareCardItemType.AYAH) ayahPassageOverride else null,
                ayahPassageLength = ayahPassageLength,
                duaItem = duaItem
            )
            val title = entry.formatShareTitle(
                itemType = itemType,
                lang = languageCode,
                ayahPassageOverride = if (itemType == ShareCardItemType.AYAH) ayahPassageOverride else null,
                ayahPassageLength = ayahPassageLength,
                duaItem = duaItem
            )
            val pm = context.packageManager
            val targetPackage = DailyShareCardGenerator.resolveInstalledPackage(context, platform)
            if (targetPackage != null) {
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "video/mp4"
                    setPackage(targetPackage)
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, title)
                    putExtra(Intent.EXTRA_TEXT, caption)
                    clipData = ClipData.newUri(context.contentResolver, "Nur Bangla Share Video", uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                if (sendIntent.resolveActivity(pm) != null) {
                    context.startActivity(sendIntent)
                    return SocialShareOutcome.Launched(platform, targetPackage)
                }
            }

            // Target app is not installed — show message & offer generic Share chooser without crashing
            val genericIntent = Intent(Intent.ACTION_SEND).apply {
                type = "video/mp4"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, caption)
                clipData = ClipData.newUri(context.contentResolver, "Nur Bangla Share Video", uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(
                genericIntent,
                tr(languageCode, "ভিডিও কার্ড শেয়ার করুন", "Share Video Card", "वीडियो कार्ड शेयर करें")
            ).apply {
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(chooser) }
            SocialShareOutcome.NotInstalledFallbackOpened(
                platform = platform,
                message = platform.notInstalledMessage(languageCode)
            )
        } catch (t: Throwable) {
            SocialShareOutcome.Failed(t.message ?: "Video share failed")
        }
    }

    /**
     * Builds the Android `ACTION_SEND` `video/mp4` [Intent] that attaches the MP4 file via
     * [FileProvider] (`content://...fileprovider/...`, NEVER a link) along with the exact
     * platform-formatted caption (Title with Hijri date only, single-item text, hashtags, reciter
     * credit for Ayah, and app link footer). Shared identically by Daily Share sheet and
     * Full-Screen Video Preview.
     */
    fun buildVideoShareIntent(
        context: Context,
        videoFile: File,
        entry: DailyInspirationEntry,
        languageCode: String,
        itemType: ShareCardItemType,
        targetPackage: String? = null,
        reciterCreditLine: String? = null,
        ayahPassageOverride: DailyAyahPassage? = null,
        ayahPassageLength: AyahPassageLength = AyahPassageLength.DEFAULT,
        platform: SocialSharePlatform? = null,
        duaItem: DuaItem? = null
    ): Intent {
        val uri = getVideoUri(context, videoFile)
        val caption = if (platform != null) {
            entry.formatPlatformShareText(
                platform = platform.toCaptionFormat(isVideo = true),
                itemType = itemType,
                lang = languageCode,
                reciterCreditLine = if (itemType == ShareCardItemType.AYAH) reciterCreditLine else null,
                ayahPassageOverride = if (itemType == ShareCardItemType.AYAH) ayahPassageOverride else null,
                ayahPassageLength = ayahPassageLength,
                duaItem = duaItem
            )
        } else {
            entry.formatShareText(
                itemType = itemType,
                lang = languageCode,
                reciterCreditLine = if (itemType == ShareCardItemType.AYAH) reciterCreditLine else null,
                ayahPassageOverride = if (itemType == ShareCardItemType.AYAH) ayahPassageOverride else null,
                ayahPassageLength = ayahPassageLength,
                duaItem = duaItem
            )
        }
        val title = entry.formatShareTitle(
            itemType = itemType,
            lang = languageCode,
            ayahPassageOverride = if (itemType == ShareCardItemType.AYAH) ayahPassageOverride else null,
            ayahPassageLength = ayahPassageLength,
            duaItem = duaItem
        )
        return Intent(Intent.ACTION_SEND).apply {
            type = "video/mp4"
            if (!targetPackage.isNullOrBlank()) {
                setPackage(targetPackage)
            }
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, caption)
            clipData = ClipData.newUri(context.contentResolver, "Nur Bangla Share Video", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    /**
     * Shares the exact previewed MP4 file from Full-Screen Video Preview to either a specific
     * [SocialSharePlatform] (WhatsApp, Facebook, Messenger, Instagram, X, Telegram, or YouTube for
     * Ayah, Hadith, and Dua videos) or the generic Android share chooser when [platform] is null.
     */
    fun sharePreviewVideoFile(
        context: Context,
        platform: SocialSharePlatform?,
        videoFile: File,
        entry: DailyInspirationEntry,
        languageCode: String,
        itemType: ShareCardItemType,
        reciterCreditLine: String? = null,
        ayahPassageOverride: DailyAyahPassage? = null,
        ayahPassageLength: AyahPassageLength = AyahPassageLength.DEFAULT,
        duaItem: DuaItem? = null
    ): SocialShareOutcome {
        if (platform != null) {
            if (platform == SocialSharePlatform.YOUTUBE) {
                val captionToCopy = entry.formatPlatformShareText(
                    platform = ShareCaptionFormat.YOUTUBE,
                    itemType = itemType,
                    lang = languageCode,
                    reciterCreditLine = if (itemType == ShareCardItemType.AYAH) reciterCreditLine else null,
                    ayahPassageOverride = if (itemType == ShareCardItemType.AYAH) ayahPassageOverride else null,
                    ayahPassageLength = ayahPassageLength,
                    duaItem = duaItem
                )
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                clipboard?.setPrimaryClip(ClipData.newPlainText("Nur Bangla YouTube Caption", captionToCopy))
            }
            return shareVideoToSocialPlatform(
                context = context,
                platform = platform,
                videoFile = videoFile,
                entry = entry,
                languageCode = languageCode,
                itemType = itemType,
                reciterCreditLine = reciterCreditLine,
                ayahPassageOverride = ayahPassageOverride,
                ayahPassageLength = ayahPassageLength,
                duaItem = duaItem
            )
        }
        return try {
            val genericIntent = buildVideoShareIntent(
                context = context,
                videoFile = videoFile,
                entry = entry,
                languageCode = languageCode,
                itemType = itemType,
                targetPackage = null,
                reciterCreditLine = reciterCreditLine,
                ayahPassageOverride = ayahPassageOverride,
                ayahPassageLength = ayahPassageLength,
                duaItem = duaItem
            )
            val chooser = Intent.createChooser(
                genericIntent,
                tr(languageCode, "ভিডিও কার্ড শেয়ার করুন", "Share Video Card", "वीडियो कार्ड शेयर करें")
            ).apply {
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            SocialShareOutcome.Launched(SocialSharePlatform.WHATSAPP, "chooser")
        } catch (t: Throwable) {
            SocialShareOutcome.Failed(t.message ?: "Video share failed")
        }
    }
}
