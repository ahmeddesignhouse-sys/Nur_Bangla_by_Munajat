package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaPlayer
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DuaItem
import com.example.util.AudioPlaybackSpeed
import com.example.util.AyahPassageLength
import com.example.util.AyahScrollingVideoRenderer
import com.example.util.BanglaUtils
import com.example.util.DailyAyahPassage
import com.example.util.DailyInspirationCatalog
import com.example.util.DailyInspirationEntry
import com.example.util.DailyShareCardGenerator
import com.example.util.HadithAudioFetchResult
import com.example.util.HadithAudioRepository
import com.example.util.LANG_BN
import com.example.util.LANG_HI
import com.example.util.QuranReciter
import com.example.util.RecitationVideoBundleResult
import com.example.util.ShareCaptionFormat
import com.example.util.ShareCardDesign
import com.example.util.ShareCardFontSize
import com.example.util.ShareCardFormat
import com.example.util.ShareCardItemType
import com.example.util.ShareCardTheme
import com.example.util.ShareCardVideoGenerator
import com.example.util.ShareVideoDuration
import com.example.util.ShareVideoMusic
import com.example.util.SocialShareOutcome
import com.example.util.SocialSharePlatform
import com.example.util.normalizeLanguageCode
import com.example.util.tr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Navigation payload for [FullScreenVideoPreviewScreen] (v1.20 Feature 1).
 * Replaces the dialog-based video preview with a real full-screen NavHost destination
 * rendered directly in the main Activity window.
 */
data class VideoPreviewRequest(
    val entry: DailyInspirationEntry,
    val itemType: ShareCardItemType,
    val duaItem: DuaItem? = null,
    val passageLength: AyahPassageLength = AyahPassageLength.DEFAULT,
    val theme: ShareCardTheme = ShareCardTheme.DARK_MOSQUE,
    val design: ShareCardDesign = ShareCardDesign.DEFAULT,
    val fontSize: ShareCardFontSize = ShareCardFontSize.DEFAULT,
    val reciter: QuranReciter = QuranReciter.ALAFASY,
    val duration: ShareVideoDuration = ShareVideoDuration.SEC_30,
    val music: ShareVideoMusic = ShareVideoMusic.DEFAULT,
    val volumePercent: Int = ShareCardVideoGenerator.DEFAULT_VOLUME_PERCENT,
    val playbackSpeed: AudioPlaybackSpeed = AudioPlaybackSpeed.DEFAULT,
    val playbackSpeedRate: Float = playbackSpeed.rate,
    val fixedAyahPassage: DailyAyahPassage? = null,
    val languageCode: String = LANG_BN
)

/**
 * Localized note shown for Dua videos when narration audio is not yet available (music-only playback).
 */
internal fun duaVideoMusicOnlyNote(lang: String): String = tr(
    lang,
    "দোয়ার অডিও বর্ণনা এখনো যুক্ত হয়নি — ব্যাকগ্রাউন্ড মিউজিকসহ ভিডিও প্লে ও শেয়ার হচ্ছে",
    "Dua narration audio is not available yet — playing and sharing with background music",
    "दुआ का ऑडियो वर्णन अभी उपलब्ध नहीं है — बैकग्राउंड संगीत के साथ वीडियो चल और शेयर हो रहा है"
)

internal data class RecitationSeekTarget(
    val fileIndex: Int,
    val offsetInFileMs: Int,
    val ayahStartOffsetMs: Long
)

/**
 * Maps a timeline seek position [targetMs] across a sequential playlist of ayah/narration audio files
 * (with 260ms inter-ayah gap matching sequential playback offsets).
 */
internal fun resolveRecitationSeekTarget(
    targetMs: Long,
    ayahDurationsMs: List<Long>,
    fileCount: Int
): RecitationSeekTarget {
    if (fileCount <= 0) return RecitationSeekTarget(0, 0, 0L)
    val clamped = targetMs.coerceAtLeast(0L)
    var cursor = 0L
    for (i in 0 until fileCount) {
        val dur = ayahDurationsMs.getOrElse(i) { 4_000L }.coerceAtLeast(1L)
        val nextCursor = cursor + dur + 260L
        if (clamped < nextCursor || i == fileCount - 1) {
            val within = (clamped - cursor).coerceIn(0L, (dur - 50L).coerceAtLeast(0L)).toInt()
            return RecitationSeekTarget(
                fileIndex = i,
                offsetInFileMs = within,
                ayahStartOffsetMs = cursor
            )
        }
        cursor = nextCursor
    }
    return RecitationSeekTarget(0, 0, 0L)
}

/**
 * Real full-screen video preview destination (NO Dialog window!).
 *
 * Uses a real Material 3 [Scaffold] directly in the Activity's navigation host so that:
 * - [topBar] (duration + reciter/music + Close X) is pinned by the framework with `statusBarsPadding()`
 * - [bottomBar] (preview-only progress bar + `current / total` timer + playback speed `0.75x..1.5x`
 *   + clearly visible Share button) is ALWAYS pinned by the framework with `navigationBarsPadding()`
 *   and can NEVER be clipped or pushed off-screen by a Dialog window or 9:16 card.
 */
@Composable
fun FullScreenVideoPreviewScreen(
    request: VideoPreviewRequest,
    playbackSpeed: AudioPlaybackSpeed = request.playbackSpeed,
    playbackSpeedRate: Float = if (kotlin.math.abs(request.playbackSpeedRate - request.playbackSpeed.rate) >= 0.005f) {
        AudioPlaybackSpeed.sanitizeRate(request.playbackSpeedRate)
    } else {
        playbackSpeed.rate
    },
    onPlaybackSpeedSelected: (AudioPlaybackSpeed) -> Unit = {},
    onPlaybackSpeedRateSelected: ((Float) -> Unit)? = null,
    onStatusMessage: (String) -> Unit = {},
    onClose: () -> Unit,
    initialBitmap: Bitmap? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val entry = request.entry
    val itemType = request.itemType
    val duaItem = request.duaItem
    val fixedAyahPassage = request.fixedAyahPassage
    val passageLength = request.passageLength
    val theme = request.theme
    val design = request.design
    val fontSize = request.fontSize
    val reciter = request.reciter
    val duration = request.duration
    val music = request.music
    val volumePercent = request.volumePercent
    val languageCode = request.languageCode

    // Local active speed rate supports presets (0.75x..1.5x) AND custom speeds (e.g. 0.95x)
    var activeSpeedRate by remember(playbackSpeedRate, playbackSpeed) {
        mutableFloatStateOf(AudioPlaybackSpeed.sanitizeRate(playbackSpeedRate))
    }
    val applySpeedRate: (Float) -> Unit = { newRate ->
        val safe = AudioPlaybackSpeed.sanitizeRate(newRate)
        activeSpeedRate = safe
        if (onPlaybackSpeedRateSelected != null) {
            onPlaybackSpeedRateSelected(safe)
        } else {
            onPlaybackSpeedSelected(AudioPlaybackSpeed.fromRate(safe))
        }
    }

    var storyBitmap by remember(
        entry.dateKey,
        entry.slot,
        itemType,
        duaItem?.id,
        passageLength,
        theme,
        design,
        fontSize,
        reciter,
        languageCode
    ) {
        mutableStateOf(initialBitmap)
    }

    LaunchedEffect(
        entry.dateKey,
        entry.slot,
        itemType,
        duaItem?.id,
        passageLength,
        theme,
        design,
        fontSize,
        reciter,
        languageCode
    ) {
        if (storyBitmap == null) {
            val previewCredit = if (itemType == ShareCardItemType.AYAH) {
                reciter.recitationCreditLine(languageCode)
            } else {
                null
            }
            storyBitmap = withContext(Dispatchers.Default) {
                DailyShareCardGenerator.renderDailyCard(
                    context = context,
                    entry = entry,
                    languageCode = languageCode,
                    format = ShareCardFormat.STORY,
                    theme = theme,
                    fontSize = fontSize,
                    design = design,
                    itemType = itemType,
                    allowTallerCard = false,
                    reciterCreditLine = previewCredit,
                    ayahPassageOverride = fixedAyahPassage,
                    ayahPassageLength = passageLength,
                    duaItem = duaItem
                ).bitmap
            }
        }
    }

    var recitationFiles by remember(entry.dateKey, entry.slot, itemType, duaItem?.id, passageLength, reciter) {
        mutableStateOf<List<File>?>(null)
    }
    var resolvedPassage by remember(entry.dateKey, entry.slot, itemType, duaItem?.id, passageLength, reciter) {
        mutableStateOf<DailyAyahPassage?>(null)
    }
    var resolvedAyahDurationsMs by remember(entry.dateKey, entry.slot, itemType, duaItem?.id, passageLength, reciter) {
        mutableStateOf<List<Long>>(emptyList())
    }
    var resolvedDurationSec by remember(entry.dateKey, entry.slot, itemType, duaItem?.id, passageLength, reciter, duration) {
        mutableIntStateOf(
            ShareCardVideoGenerator.computeEffectiveVideoDurationSeconds(
                requestedSeconds = duration.seconds,
                recitationDurationSeconds = null,
                itemType = itemType,
                passageLength = passageLength
            )
        )
    }
    var recitationLoading by remember(entry.dateKey, entry.slot, itemType, duaItem?.id, passageLength, reciter) {
        mutableStateOf(itemType != ShareCardItemType.DUA)
    }
    var recitationFailedMessage by remember(entry.dateKey, entry.slot, itemType, duaItem?.id, passageLength, reciter) {
        mutableStateOf<String?>(
            if (itemType == ShareCardItemType.DUA) duaVideoMusicOnlyNote(languageCode) else null
        )
    }

    // Fetch EveryAyah recitation bundle (Ayah) OR cached/hosted Bangla narration .opus (Hadith)
    // OR configure music-only scrolling playback with note (Dua)
    LaunchedEffect(entry.dateKey, entry.slot, itemType, duaItem?.id, passageLength, reciter) {
        when (itemType) {
            ShareCardItemType.AYAH -> {
                recitationLoading = true
                recitationFailedMessage = null
                val bundleRes = withContext(Dispatchers.IO) {
                    ShareCardVideoGenerator.fetchVideoRecitationBundle(
                        context = context,
                        startAyah = entry.ayah,
                        reciter = reciter,
                        minTargetSeconds = ShareCardVideoGenerator.MIN_AYAH_VIDEO_DURATION_SECONDS.toDouble(),
                        passageLength = passageLength,
                        fixedPassage = fixedAyahPassage
                    )
                }
                recitationLoading = false
                when (bundleRes) {
                    is RecitationVideoBundleResult.Success -> {
                        resolvedPassage = bundleRes.passage
                        recitationFiles = bundleRes.files
                        resolvedAyahDurationsMs = bundleRes.ayahDurationsMs
                        resolvedDurationSec = ShareCardVideoGenerator.computeEffectiveVideoDurationSeconds(
                            requestedSeconds = duration.seconds,
                            recitationDurationSeconds = bundleRes.totalRecitationSeconds,
                            itemType = ShareCardItemType.AYAH,
                            passageLength = passageLength
                        )
                        recitationFailedMessage = null
                    }
                    is RecitationVideoBundleResult.Failure -> {
                        resolvedPassage = bundleRes.fallbackPassage
                        recitationFiles = emptyList()
                        resolvedAyahDurationsMs = emptyList()
                        resolvedDurationSec = ShareCardVideoGenerator.computeEffectiveVideoDurationSeconds(
                            requestedSeconds = duration.seconds,
                            recitationDurationSeconds = null,
                            itemType = ShareCardItemType.AYAH,
                            passageLength = passageLength
                        )
                        recitationFailedMessage = ShareCardVideoGenerator.recitationDownloadFailedMessage(languageCode)
                    }
                }
            }

            ShareCardItemType.HADITH -> {
                recitationLoading = true
                recitationFailedMessage = null
                val narrationRes = withContext(Dispatchers.IO) {
                    HadithAudioRepository.fetchOrGetCachedHadithAudio(
                        context = context,
                        hadithId = entry.hadith.id,
                        languageCode = languageCode
                    )
                }
                recitationLoading = false
                when (narrationRes) {
                    is HadithAudioFetchResult.Success -> {
                        recitationFiles = listOf(narrationRes.file)
                        resolvedPassage = null
                        val measuredMs = withContext(Dispatchers.IO) {
                            ShareCardVideoGenerator.measureAudioFileDurationMs(narrationRes.file)
                        } ?: (duration.seconds * 1000L)
                        resolvedAyahDurationsMs = listOf(measuredMs)
                        resolvedDurationSec = ShareCardVideoGenerator.computeEffectiveVideoDurationSeconds(
                            requestedSeconds = duration.seconds,
                            recitationDurationSeconds = measuredMs / 1000.0,
                            itemType = ShareCardItemType.HADITH
                        )
                        recitationFailedMessage = null
                    }
                    is HadithAudioFetchResult.ComingSoon -> {
                        recitationFiles = emptyList()
                        resolvedPassage = null
                        resolvedAyahDurationsMs = emptyList()
                        resolvedDurationSec = duration.seconds
                        recitationFailedMessage = HadithAudioRepository.videoFallbackComingSoonMessage(languageCode)
                    }
                }
            }

            ShareCardItemType.DUA -> {
                recitationLoading = false
                recitationFiles = emptyList()
                resolvedPassage = null
                resolvedAyahDurationsMs = emptyList()
                resolvedDurationSec = duration.seconds
                recitationFailedMessage = duaVideoMusicOnlyNote(languageCode)
            }
        }
    }

    // Build live scrolling renderer for Ayah, Hadith (with narration), and Dua previews
    var scrollingRenderer by remember { mutableStateOf<AyahScrollingVideoRenderer?>(null) }
    val hasRecitation = !recitationFiles.isNullOrEmpty()

    LaunchedEffect(
        itemType,
        duaItem?.id,
        resolvedPassage,
        resolvedAyahDurationsMs,
        resolvedDurationSec,
        hasRecitation,
        theme,
        design,
        fontSize,
        languageCode,
        reciter
    ) {
        val old = scrollingRenderer
        if (itemType == ShareCardItemType.AYAH && resolvedPassage != null) {
            val credit = if (hasRecitation) reciter.recitationCreditLine(languageCode) else null
            val created = withContext(Dispatchers.Default) {
                AyahScrollingVideoRenderer.create(
                    context = context,
                    entry = entry,
                    passage = resolvedPassage!!,
                    languageCode = languageCode,
                    theme = theme,
                    design = design,
                    fontSize = fontSize,
                    reciterCreditLine = credit,
                    ayahDurationsMs = resolvedAyahDurationsMs,
                    totalDurationSeconds = resolvedDurationSec,
                    hasRecitationTiming = hasRecitation
                )
            }
            scrollingRenderer = created
            old?.recycle()
        } else if (itemType == ShareCardItemType.HADITH && hasRecitation) {
            val created = withContext(Dispatchers.Default) {
                AyahScrollingVideoRenderer.createForHadith(
                    context = context,
                    entry = entry,
                    languageCode = languageCode,
                    theme = theme,
                    fontSize = fontSize,
                    design = design,
                    totalDurationSeconds = resolvedDurationSec,
                    narrationDurationMs = resolvedAyahDurationsMs.firstOrNull()
                )
            }
            scrollingRenderer = created
            old?.recycle()
        } else if (itemType == ShareCardItemType.DUA && duaItem != null) {
            val created = withContext(Dispatchers.Default) {
                AyahScrollingVideoRenderer.createForDua(
                    context = context,
                    entry = entry,
                    dua = duaItem,
                    languageCode = languageCode,
                    theme = theme,
                    design = design,
                    fontSize = fontSize,
                    totalDurationSeconds = resolvedDurationSec,
                    narrationDurationMs = null
                )
            }
            scrollingRenderer = created
            old?.recycle()
        } else {
            scrollingRenderer = null
            old?.recycle()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { scrollingRenderer?.recycle() }
            scrollingRenderer = null
        }
    }

    var showSharePicker by remember { mutableStateOf(false) }
    var isEncodingForShare by remember { mutableStateOf(false) }
    var shareEncodingProgress by remember { mutableFloatStateOf(0f) }
    var previewShareNotice by remember { mutableStateOf<String?>(null) }
    var cachedPreviewMp4 by remember(
        entry.dateKey,
        entry.slot,
        itemType,
        duaItem?.id,
        fixedAyahPassage?.surahNumber,
        fixedAyahPassage?.startAyahNumber,
        fixedAyahPassage?.endAyahNumber,
        passageLength,
        theme,
        design,
        fontSize,
        reciter,
        duration,
        music,
        volumePercent,
        activeSpeedRate,
        languageCode,
        recitationFiles
    ) {
        mutableStateOf<File?>(null)
    }

    val activePassageSnapshot = resolvedPassage ?: fixedAyahPassage ?: if (itemType == ShareCardItemType.AYAH) {
        DailyInspirationCatalog.buildAyahPassage(entry.ayah, passageLength)
    } else {
        null
    }
    val measuredAudioSecSnapshot: Double? = if (resolvedAyahDurationsMs.isNotEmpty()) {
        val gapsMs = if (resolvedAyahDurationsMs.size > 1) (resolvedAyahDurationsMs.size - 1) * 260L else 0L
        (resolvedAyahDurationsMs.sum() + gapsMs) / 1000.0
    } else {
        null
    }
    val durationLimitCheck = remember(
        duration,
        itemType,
        activeSpeedRate,
        activePassageSnapshot,
        measuredAudioSecSnapshot,
        passageLength
    ) {
        ShareCardVideoGenerator.evaluateExportVideoDuration(
            requestedSeconds = duration.seconds,
            itemType = itemType,
            playbackSpeedRate = activeSpeedRate,
            passage = activePassageSnapshot,
            measuredAudioDurationSeconds = measuredAudioSecSnapshot,
            passageLength = passageLength
        )
    }
    val durationLimitNotice: String? = if (durationLimitCheck.exceedsLimit) {
        ShareCardVideoGenerator.maxDurationExceededMessage(languageCode, durationLimitCheck.estimatedSeconds)
    } else {
        null
    }

    val previewSharePlatforms = remember(itemType) {
        SocialSharePlatform.availableFor(isVideo = true, itemType = itemType)
    }

    BackHandler(
        onBack = {
            if (showSharePicker) {
                showSharePicker = false
            } else {
                onClose()
            }
        }
    )

    fun sharePreviewedVideo(platform: SocialSharePlatform?) {
        if (isEncodingForShare) return
        if (durationLimitCheck.exceedsLimit) {
            val limitMsg = ShareCardVideoGenerator.maxDurationExceededMessage(
                lang = languageCode,
                estimatedSeconds = durationLimitCheck.estimatedSeconds
            )
            previewShareNotice = limitMsg
            onStatusMessage(limitMsg)
            return
        }
        if (recitationLoading) {
            val waitMsg = tr(
                languageCode,
                "অডিও লোড হচ্ছে, এক মুহূর্ত অপেক্ষা করুন...",
                "Audio is still loading, please wait a moment...",
                "ऑडियो लोड हो रहा है, कृपया एक क्षण प्रतीक्षा करें..."
            )
            previewShareNotice = waitMsg
            onStatusMessage(waitMsg)
            return
        }
        previewShareNotice = null
        scope.launch {
            val activeFiles = recitationFiles.orEmpty()
            val effectiveMusic = if (activeFiles.isEmpty() && music == ShareVideoMusic.NO_MUSIC) {
                ShareVideoMusic.DEFAULT
            } else {
                music
            }
            val reciterCreditForVideo = if (itemType == ShareCardItemType.AYAH && activeFiles.isNotEmpty()) {
                reciter.recitationCreditLine(languageCode)
            } else {
                null
            }
            val activePassage = resolvedPassage ?: fixedAyahPassage ?: if (itemType == ShareCardItemType.AYAH) {
                DailyInspirationCatalog.buildAyahPassage(entry.ayah, passageLength)
            } else {
                null
            }

            val videoFile: File = cachedPreviewMp4?.takeIf { it.exists() && it.length() > 1024L } ?: run {
                isEncodingForShare = true
                shareEncodingProgress = 0.06f
                val encodedRes = withContext(Dispatchers.Default) {
                    val renderedStoryBitmap = DailyShareCardGenerator.renderDailyCard(
                        context = context,
                        entry = entry,
                        languageCode = languageCode,
                        format = ShareCardFormat.STORY,
                        theme = theme,
                        fontSize = fontSize,
                        design = design,
                        itemType = itemType,
                        allowTallerCard = false,
                        reciterCreditLine = reciterCreditForVideo,
                        ayahPassageOverride = activePassage,
                        ayahPassageLength = passageLength,
                        duaItem = duaItem
                    ).bitmap

                    val scrollingFactory: ((Int, List<Long>) -> AyahScrollingVideoRenderer)? =
                        if (itemType == ShareCardItemType.AYAH && activePassage != null) {
                            { effectiveSec, decodedDurations ->
                                val finalDurations = if (decodedDurations.size == activePassage.ayahs.size) {
                                    decodedDurations
                                } else {
                                    resolvedAyahDurationsMs
                                }
                                AyahScrollingVideoRenderer.create(
                                    context = context,
                                    entry = entry,
                                    passage = activePassage,
                                    languageCode = languageCode,
                                    theme = theme,
                                    design = design,
                                    fontSize = fontSize,
                                    reciterCreditLine = reciterCreditForVideo,
                                    ayahDurationsMs = finalDurations,
                                    totalDurationSeconds = effectiveSec,
                                    hasRecitationTiming = activeFiles.isNotEmpty()
                                )
                            }
                        } else if (itemType == ShareCardItemType.HADITH && activeFiles.isNotEmpty()) {
                            { effectiveSec, decodedDurations ->
                                AyahScrollingVideoRenderer.createForHadith(
                                    context = context,
                                    entry = entry,
                                    languageCode = languageCode,
                                    theme = theme,
                                    fontSize = fontSize,
                                    design = design,
                                    totalDurationSeconds = effectiveSec,
                                    narrationDurationMs = decodedDurations.firstOrNull()
                                )
                            }
                        } else if (itemType == ShareCardItemType.DUA && duaItem != null) {
                            { effectiveSec, decodedDurations ->
                                AyahScrollingVideoRenderer.createForDua(
                                    context = context,
                                    entry = entry,
                                    dua = duaItem,
                                    languageCode = languageCode,
                                    theme = theme,
                                    design = design,
                                    fontSize = fontSize,
                                    totalDurationSeconds = effectiveSec,
                                    narrationDurationMs = decodedDurations.firstOrNull()
                                )
                            }
                        } else {
                            null
                        }

                    ShareCardVideoGenerator.generateVideoMp4(
                        context = context,
                        cardBitmap = renderedStoryBitmap,
                        dateKey = entry.dateKey,
                        duration = duration,
                        music = effectiveMusic,
                        volumePercent = volumePercent,
                        itemType = itemType,
                        recitationFiles = activeFiles,
                        passageLength = passageLength,
                        playbackSpeedRate = activeSpeedRate,
                        scrollingRendererFactory = scrollingFactory,
                        onProgress = { p -> shareEncodingProgress = (0.06f + p * 0.94f).coerceIn(0.06f, 1f) }
                    )
                }
                isEncodingForShare = false
                shareEncodingProgress = 0f
                if (encodedRes.isFailure) {
                    val cause = encodedRes.exceptionOrNull()
                    val err = if (cause is com.example.util.VideoDurationLimitExceededException) {
                        ShareCardVideoGenerator.maxDurationExceededMessage(languageCode, cause.estimatedSeconds)
                    } else {
                        tr(
                            languageCode,
                            "ভিডিও তৈরি করা যায়নি। আবার চেষ্টা করুন।",
                            "Could not prepare MP4 video. Please try again.",
                            "MP4 वीडियो तैयार नहीं हो सका। कृपया फिर से प्रयास करें।"
                        )
                    }
                    previewShareNotice = err
                    onStatusMessage(err)
                    return@launch
                }
                encodedRes.getOrThrow().also { cachedPreviewMp4 = it }
            }

            val outcome = ShareCardVideoGenerator.sharePreviewVideoFile(
                context = context,
                platform = platform,
                videoFile = videoFile,
                entry = entry,
                languageCode = languageCode,
                itemType = itemType,
                reciterCreditLine = reciterCreditForVideo,
                ayahPassageOverride = activePassage,
                ayahPassageLength = passageLength,
                duaItem = duaItem
            )
            when (outcome) {
                is SocialShareOutcome.Launched -> {
                    if (platform == SocialSharePlatform.YOUTUBE) {
                        val ytMsg = tr(
                            languageCode,
                            "YouTube খোলা হয়েছে — শিরোনাম ও বিবরণ ক্লিপবোর্ডে কপি করা হয়েছে",
                            "Opened YouTube — title & description copied to clipboard",
                            "YouTube खोला गया — शीर्षक और विवरण क्लिपबोर्ड पर कॉपी किए गए"
                        )
                        previewShareNotice = ytMsg
                        onStatusMessage(ytMsg)
                    }
                    showSharePicker = false
                }
                is SocialShareOutcome.NotInstalledFallbackOpened -> {
                    previewShareNotice = outcome.message
                    onStatusMessage(outcome.message)
                }
                is SocialShareOutcome.Failed -> {
                    previewShareNotice = outcome.message
                    onStatusMessage(outcome.message)
                }
            }
        }
    }

    // Playback controls state: Play/Pause + live seekable position across audio & canvas
    var isPlaying by remember(entry.dateKey, entry.slot, itemType, duaItem?.id, passageLength, reciter) {
        mutableStateOf(true)
    }
    var isUserScrubbing by remember { mutableStateOf(false) }
    val latestIsPlaying by rememberUpdatedState(isPlaying)
    val latestPlaybackSpeedRate by rememberUpdatedState(activeSpeedRate)

    // Background music player (full chosen volume for fallback/Dua; soft ~10% underneath recitation/narration)
    val effectivePreviewMusic = if (!hasRecitation && music == ShareVideoMusic.NO_MUSIC && itemType == ShareCardItemType.DUA) {
        ShareVideoMusic.DEFAULT
    } else {
        music
    }
    var activeMusicPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    DisposableEffect(effectivePreviewMusic, volumePercent, hasRecitation) {
        var musicPlayer: MediaPlayer? = null
        val resId = effectivePreviewMusic.rawResId
        if (resId != null) {
            val gain = if (hasRecitation) {
                ShareCardVideoGenerator.RECITATION_UNDERLAY_MUSIC_GAIN
            } else {
                ShareCardVideoGenerator.volumePercentToGain(volumePercent)
            }
            musicPlayer = runCatching {
                MediaPlayer.create(context, resId)?.apply {
                    isLooping = true
                    setVolume(gain, gain)
                    if (latestIsPlaying) {
                        start()
                    }
                }
            }.getOrNull()
        }
        activeMusicPlayer = musicPlayer
        onDispose {
            activeMusicPlayer = null
            runCatching {
                if (musicPlayer?.isPlaying == true) {
                    musicPlayer.stop()
                }
                musicPlayer?.release()
            }
        }
    }

    LaunchedEffect(isPlaying, activeMusicPlayer) {
        val mp = activeMusicPlayer ?: return@LaunchedEffect
        runCatching {
            if (isPlaying) {
                if (!mp.isPlaying) mp.start()
            } else {
                if (mp.isPlaying) mp.pause()
            }
        }
    }

    // Sequential EveryAyah recitation / Hadith narration player at FULL volume (1.0f) + live speed + pause/seek sync
    var activeRecitationPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var activeAyahOffsetMs by remember { mutableLongStateOf(0L) }
    var recitationCompleted by remember { mutableStateOf(false) }
    var recitationSeekHandler by remember { mutableStateOf<((Long, Boolean) -> Unit)?>(null) }

    LaunchedEffect(activeSpeedRate, isPlaying, activeRecitationPlayer) {
        val p = activeRecitationPlayer ?: return@LaunchedEffect
        if (isPlaying) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                runCatching {
                    val params = p.playbackParams
                    params.speed = activeSpeedRate
                    p.playbackParams = params
                }
            }
            runCatching {
                if (!p.isPlaying && !recitationCompleted) {
                    p.start()
                }
            }
        } else {
            runCatching {
                if (p.isPlaying) {
                    p.pause()
                }
            }
        }
    }

    DisposableEffect(recitationFiles, resolvedAyahDurationsMs) {
        val files = recitationFiles.orEmpty()
        val durs = resolvedAyahDurationsMs
        var currentPlayer: MediaPlayer? = null
        var currentFileIndex = -1
        var disposed = false
        recitationCompleted = false

        fun cumulativeOffsetBefore(index: Int): Long {
            var sum = 0L
            for (i in 0 until index) {
                sum += durs.getOrElse(i) { 4_000L } + 260L
            }
            return sum
        }

        fun playAt(index: Int, startOffsetMs: Int = 0, autoStart: Boolean = latestIsPlaying) {
            if (disposed || index !in files.indices) return
            runCatching {
                currentPlayer?.stop()
                currentPlayer?.release()
            }
            val file = files[index]
            currentFileIndex = index
            activeAyahOffsetMs = cumulativeOffsetBefore(index)
            currentPlayer = runCatching {
                MediaPlayer().apply {
                    setDataSource(file.absolutePath)
                    setVolume(1.0f, 1.0f)
                    setOnCompletionListener {
                        if (!disposed) {
                            val nextIdx = index + 1
                            if (nextIdx in files.indices) {
                                playAt(nextIdx, startOffsetMs = 0, autoStart = latestIsPlaying)
                            } else {
                                recitationCompleted = true
                                isPlaying = false
                            }
                        }
                    }
                    prepare()
                    if (startOffsetMs > 0) {
                        runCatching { seekTo(startOffsetMs) }
                    }
                    if (!disposed && autoStart) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            runCatching {
                                val params = playbackParams
                                params.speed = latestPlaybackSpeedRate
                                playbackParams = params
                            }
                        }
                        start()
                    }
                }
            }.getOrNull()
            activeRecitationPlayer = currentPlayer
        }

        recitationSeekHandler = if (files.isNotEmpty()) {
            { targetMs, shouldPlay ->
                if (!disposed) {
                    val target = resolveRecitationSeekTarget(targetMs, durs, files.size)
                    recitationCompleted = false
                    val existing = currentPlayer
                    if (target.fileIndex == currentFileIndex && existing != null) {
                        activeAyahOffsetMs = target.ayahStartOffsetMs
                        runCatching {
                            existing.seekTo(target.offsetInFileMs)
                            if (shouldPlay) {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                    runCatching {
                                        val params = existing.playbackParams
                                        params.speed = latestPlaybackSpeedRate
                                        existing.playbackParams = params
                                    }
                                }
                                if (!existing.isPlaying) existing.start()
                            } else {
                                if (existing.isPlaying) existing.pause()
                            }
                        }
                    } else {
                        playAt(
                            index = target.fileIndex,
                            startOffsetMs = target.offsetInFileMs,
                            autoStart = shouldPlay
                        )
                    }
                }
            }
        } else {
            null
        }

        if (files.isNotEmpty()) {
            playAt(0, startOffsetMs = 0, autoStart = latestIsPlaying)
        }

        onDispose {
            disposed = true
            recitationSeekHandler = null
            runCatching {
                if (currentPlayer?.isPlaying == true) {
                    currentPlayer?.stop()
                }
                currentPlayer?.release()
            }
            currentPlayer = null
            activeRecitationPlayer = null
        }
    }

    // Live preview clock synced to real MediaPlayer position (or smooth pause/seek-aware delta clock)
    val totalPreviewMs = (scrollingRenderer?.totalDurationMs ?: (resolvedDurationSec.toLong() * 1_000L))
        .coerceAtLeast(1_000L)
    var previewTimeMs by remember(entry.dateKey, entry.slot, itemType, duaItem?.id, passageLength, reciter) {
        mutableLongStateOf(0L)
    }
    LaunchedEffect(scrollingRenderer, hasRecitation, resolvedDurationSec, isPlaying, isUserScrubbing) {
        if (!isPlaying || isUserScrubbing) return@LaunchedEffect
        var lastFrameMs = withFrameMillis { it }
        while (true) {
            val frameNow = withFrameMillis { it }
            val deltaMs = (frameNow - lastFrameMs).coerceIn(0L, 120L)
            lastFrameMs = frameNow
            if (hasRecitation) {
                val p = activeRecitationPlayer
                if (recitationCompleted) {
                    previewTimeMs = totalPreviewMs
                    isPlaying = false
                    break
                } else if (p != null) {
                    val pos = runCatching { p.currentPosition.toLong() }.getOrDefault(0L)
                    previewTimeMs = (activeAyahOffsetMs + pos).coerceIn(0L, totalPreviewMs)
                } else {
                    val next = previewTimeMs + (deltaMs * latestPlaybackSpeedRate).toLong()
                    previewTimeMs = if (next >= totalPreviewMs) next % totalPreviewMs else next
                }
            } else {
                val next = previewTimeMs + (deltaMs * latestPlaybackSpeedRate).toLong()
                previewTimeMs = if (next >= totalPreviewMs) next % totalPreviewMs else next
            }
        }
    }

    val transition = rememberInfiniteTransition(label = "fullscreen_ken_burns")
    val animatedKenBurnsZoom by transition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fullscreen_zoom"
    )
    var frozenZoom by remember { mutableFloatStateOf(1.0f) }
    val kenBurnsZoom = if (isPlaying) {
        frozenZoom = animatedKenBurnsZoom
        animatedKenBurnsZoom
    } else {
        frozenZoom
    }

    val badgeText = when {
        recitationLoading -> when (itemType) {
            ShareCardItemType.AYAH -> tr(
                languageCode,
                "তেলাওয়াত লোড হচ্ছে...",
                "Loading recitation...",
                "तिलावत लोड हो रही है..."
            )
            ShareCardItemType.HADITH -> tr(
                languageCode,
                "হাদিস অডিও লোড হচ্ছে...",
                "Loading Hadith audio...",
                "हदीस ऑडियो लोड हो रहा है..."
            )
            ShareCardItemType.DUA -> tr(
                languageCode,
                "দোয়া ভিডিও প্রস্তুত হচ্ছে...",
                "Preparing Dua video...",
                "दुआ वीडियो तैयार हो रहा है..."
            )
        }
        hasRecitation -> {
            val durStr = "${BanglaUtils.formatNumber(resolvedDurationSec, languageCode)}s"
            val musicPart = if (effectivePreviewMusic.rawResId != null) " + ${effectivePreviewMusic.label(languageCode)}" else ""
            val voiceLabel = if (itemType == ShareCardItemType.AYAH) {
                reciter.displayName(languageCode)
            } else {
                tr(
                    languageCode,
                    "বাংলা হাদিস অডিও",
                    "Bangla Hadith Audio",
                    "बांग्ला हदीस ऑडियो"
                )
            }
            "$durStr • $voiceLabel$musicPart"
        }
        else -> {
            val volSuffix = if (effectivePreviewMusic.rawResId != null) {
                " • ${BanglaUtils.formatNumber(volumePercent, languageCode)}%"
            } else {
                ""
            }
            "${BanglaUtils.formatNumber(resolvedDurationSec, languageCode)}s • ${effectivePreviewMusic.label(languageCode)}$volSuffix"
        }
    }

    val reciterCreditForCopy = if (itemType == ShareCardItemType.AYAH && hasRecitation) {
        reciter.recitationCreditLine(languageCode)
    } else {
        null
    }
    val activePassageForCopy = resolvedPassage ?: fixedAyahPassage ?: if (itemType == ShareCardItemType.AYAH) {
        DailyInspirationCatalog.buildAyahPassage(entry.ayah, passageLength)
    } else {
        null
    }

    FullScreenVideoPreviewContent(
        languageCode = languageCode,
        badgeText = badgeText,
        bitmap = storyBitmap,
        scrollingRenderer = scrollingRenderer,
        previewTimeMs = previewTimeMs,
        totalDurationMs = totalPreviewMs,
        kenBurnsZoom = kenBurnsZoom,
        isPlaying = isPlaying,
        onTogglePlayPause = {
            if (isPlaying) {
                isPlaying = false
            } else {
                val atEnd = recitationCompleted || previewTimeMs >= (totalPreviewMs - 250L)
                if (atEnd) {
                    previewTimeMs = 0L
                    recitationCompleted = false
                    recitationSeekHandler?.invoke(0L, true)
                }
                isPlaying = true
            }
        },
        onSeekChange = { targetMs, commitImmediately ->
            val clampedTarget = targetMs.coerceIn(0L, totalPreviewMs)
            previewTimeMs = clampedTarget
            recitationCompleted = false
            if (commitImmediately) {
                isUserScrubbing = false
                recitationSeekHandler?.invoke(clampedTarget, isPlaying)
            } else {
                isUserScrubbing = true
            }
        },
        onSeekFinished = {
            isUserScrubbing = false
            val clampedTarget = previewTimeMs.coerceIn(0L, totalPreviewMs)
            recitationCompleted = false
            recitationSeekHandler?.invoke(clampedTarget, isPlaying)
        },
        playbackSpeed = AudioPlaybackSpeed.fromRate(activeSpeedRate),
        playbackSpeedRate = activeSpeedRate,
        onPlaybackSpeedSelected = { preset -> applySpeedRate(preset.rate) },
        onPlaybackSpeedRateSelected = applySpeedRate,
        durationLimitNotice = durationLimitNotice,
        recitationFailedMessage = recitationFailedMessage,
        previewShareNotice = previewShareNotice,
        shortenedPassageNote = activePassageForCopy?.shortenedNotice(languageCode),
        ayahCountIndicator = activePassageForCopy?.ayahCountIndicator(languageCode),
        showSharePicker = showSharePicker,
        onToggleSharePicker = {
            if (durationLimitCheck.exceedsLimit) {
                val limitMsg = ShareCardVideoGenerator.maxDurationExceededMessage(
                    lang = languageCode,
                    estimatedSeconds = durationLimitCheck.estimatedSeconds
                )
                previewShareNotice = limitMsg
                onStatusMessage(limitMsg)
            } else {
                showSharePicker = !showSharePicker
            }
        },
        onCloseSharePicker = { showSharePicker = false },
        isEncodingForShare = isEncodingForShare,
        shareEncodingProgress = shareEncodingProgress,
        previewSharePlatforms = previewSharePlatforms,
        onSharePlatform = { platform -> sharePreviewedVideo(platform) },
        onCopyPlatformCaption = { captionFormat ->
            val captionText = entry.formatPlatformShareText(
                platform = captionFormat,
                itemType = itemType,
                lang = languageCode,
                reciterCreditLine = reciterCreditForCopy,
                ayahPassageOverride = activePassageForCopy,
                ayahPassageLength = passageLength,
                duaItem = duaItem
            )
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(
                ClipData.newPlainText("Nur Bangla ${captionFormat.labelEn}", captionText)
            )
            val copiedMsg = tr(
                languageCode,
                "${captionFormat.label(languageCode)} লেখা কপি হয়েছে",
                "${captionFormat.label(languageCode)} text copied",
                "${captionFormat.label(languageCode)} टेक्स्ट कॉपी हो गया"
            )
            previewShareNotice = copiedMsg
            onStatusMessage(copiedMsg)
        },
        onClose = onClose
    )
}

/**
 * Formats millisecond timestamp into concise `m:ss` localized text (e.g. `0:12`, `১:০০`)
 * used exclusively by the Preview-Only progress bar (never burned into exported MP4 frames).
 */
internal fun formatPreviewTimeMmSs(timeMs: Long, lang: String): String {
    val totalSec = (timeMs.coerceAtLeast(0L) / 1_000L).toInt()
    val mins = totalSec / 60
    val secs = totalSec % 60
    val raw = "%d:%02d".format(mins, secs)
    return when (normalizeLanguageCode(lang)) {
        LANG_BN -> BanglaUtils.toBanglaDigits(raw)
        LANG_HI -> BanglaUtils.toHindiDigits(raw)
        else -> raw
    }
}

/**
 * Real Material 3 3-zone full-screen video preview layout (NO Dialog):
 * - Zone 1 (Top Bar): duration + reciter/music pill + 48dp Close (X) button
 * - Zone 2 (Center Canvas): `BoxWithConstraints` explicitly fits the 9:16 preview inside the
 *   remaining height & width so it can NEVER push Zone 3 off-screen on any real phone!
 * - Zone 3 (Bottom Control Bar): Preview-ONLY progress bar + `elapsed / total` timer + playback
 *   speed selector (`0.75x..1.5x`) + prominent always-visible Share button.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FullScreenVideoPreviewContent(
    languageCode: String,
    badgeText: String,
    bitmap: Bitmap?,
    scrollingRenderer: AyahScrollingVideoRenderer?,
    previewTimeMs: Long,
    totalDurationMs: Long,
    kenBurnsZoom: Float,
    playbackSpeed: AudioPlaybackSpeed,
    onPlaybackSpeedSelected: (AudioPlaybackSpeed) -> Unit,
    recitationFailedMessage: String?,
    previewShareNotice: String?,
    shortenedPassageNote: String?,
    showSharePicker: Boolean,
    onToggleSharePicker: () -> Unit,
    onCloseSharePicker: () -> Unit,
    isEncodingForShare: Boolean,
    shareEncodingProgress: Float,
    previewSharePlatforms: List<SocialSharePlatform>,
    onSharePlatform: (SocialSharePlatform?) -> Unit,
    onCopyPlatformCaption: (ShareCaptionFormat) -> Unit,
    onClose: () -> Unit,
    extraTopInset: Dp = 0.dp,
    extraBottomInset: Dp = 0.dp,
    ayahCountIndicator: String? = null,
    isPlaying: Boolean = true,
    onTogglePlayPause: () -> Unit = {},
    onSeekChange: (targetMs: Long, commitImmediately: Boolean) -> Unit = { _, _ -> },
    onSeekFinished: () -> Unit = {},
    playbackSpeedRate: Float = playbackSpeed.rate,
    onPlaybackSpeedRateSelected: (Float) -> Unit = { rate -> onPlaybackSpeedSelected(AudioPlaybackSpeed.fromRate(rate)) },
    durationLimitNotice: String? = null
) {
    val safeTotalMs = totalDurationMs.coerceAtLeast(1_000L)
    val clampedTimeMs = previewTimeMs.coerceIn(0L, safeTotalMs)
    val progressFraction = (clampedTimeMs.toFloat() / safeTotalMs.toFloat()).coerceIn(0f, 1f)
    val progressTimeLabel = "${formatPreviewTimeMmSs(clampedTimeMs, languageCode)} / ${formatPreviewTimeMmSs(safeTotalMs, languageCode)}"
    var selectedPreviewCopyFormat by remember { mutableStateOf(ShareCaptionFormat.FACEBOOK_REEL) }
    var showCustomSpeedInput by remember { mutableStateOf(false) }
    var customSpeedDraft by remember(playbackSpeedRate) {
        mutableStateOf(AudioPlaybackSpeed.formatSpeedLabel(playbackSpeedRate).removeSuffix("x"))
    }
    var customSpeedError by remember { mutableStateOf<String?>(null) }
    val isCustomSpeedActive = !AudioPlaybackSpeed.isPresetRate(playbackSpeedRate)
    val sliderInteractionSource = remember { MutableInteractionSource() }
    val isSliderDragged by sliderInteractionSource.collectIsDraggedAsState()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(top = extraTopInset, bottom = extraBottomInset)
            .testTag("fullscreen_video_preview_screen"),
        containerColor = Color.Black,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            // Zone 1: Compact Pinned Top Bar (audio/reciter status pill + Close X button)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black)
                    .statusBarsPadding()
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color.Black.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = Color(0xFFFFD875),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color.Black.copy(alpha = 0.80f), CircleShape)
                        .border(1.dp, Color.White.copy(alpha = 0.42f), CircleShape)
                        .testTag("fullscreen_preview_close_x")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = tr(languageCode, "প্রিভিউ বন্ধ করুন", "Close preview", "प्रीव्यू बंद करें"),
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        },
        bottomBar = {
            // Zone 3: Compact Material 3 Scaffold-pinned Bottom Control Bar (small v1.20 sizing)
            // Includes compact Play/Pause + seekable Slider + timer, plus small speed chips & Share button.
            Surface(
                color = Color(0xFF12161B),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .testTag("fullscreen_preview_bottom_bar")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Row 1: Compact Play/Pause button + seekable draggable Slider + small current/total timer
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
                            Surface(
                                onClick = onTogglePlayPause,
                                color = Color(0xFFFFD875),
                                shape = CircleShape,
                                modifier = Modifier
                                    .size(26.dp)
                                    .testTag("preview_play_pause_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = if (isPlaying) {
                                            tr(languageCode, "বিরতি", "Pause", "रोकें")
                                        } else {
                                            tr(languageCode, "চালান", "Play", "चलाएँ")
                                        },
                                        tint = Color.Black,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            Slider(
                                value = progressFraction,
                                onValueChange = { fraction ->
                                    val targetMs = (fraction.coerceIn(0f, 1f) * safeTotalMs).toLong()
                                    onSeekChange(targetMs, !isSliderDragged)
                                },
                                onValueChangeFinished = onSeekFinished,
                                valueRange = 0f..1f,
                                interactionSource = sliderInteractionSource,
                                thumb = {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .background(Color(0xFFFFD875), CircleShape)
                                            .border(1.dp, Color.Black.copy(alpha = 0.45f), CircleShape)
                                    )
                                },
                                track = { sliderState ->
                                    val span = (sliderState.valueRange.endInclusive - sliderState.valueRange.start)
                                        .coerceAtLeast(0.0001f)
                                    val frac = ((sliderState.value - sliderState.valueRange.start) / span)
                                        .coerceIn(0f, 1f)
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(Color.White.copy(alpha = 0.25f))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(frac)
                                                .height(4.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(Color(0xFFFFD875))
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(22.dp)
                                    .testTag("preview_progress_bar")
                            )
                        }
                        Text(
                            text = progressTimeLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.92f),
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.testTag("preview_progress_time")
                        )
                    }

                    // Row 2: Compact single row with small speed chips (0.75x / 1x / 1.25x / 1.5x) + small Share button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = Color.Black.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .testTag("preview_playback_speed_bar")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 3.dp, vertical = 3.dp),
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AudioPlaybackSpeed.entries.forEach { speed ->
                                    val selected = !isCustomSpeedActive && kotlin.math.abs(playbackSpeedRate - speed.rate) < 0.005f
                                    Surface(
                                        onClick = {
                                            showCustomSpeedInput = false
                                            customSpeedError = null
                                            onPlaybackSpeedSelected(speed)
                                        },
                                        color = if (selected) Color(0xFFFFD875) else Color.White.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .height(28.dp)
                                            .testTag("preview_speed_${speed.label}")
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 6.dp)
                                        ) {
                                            Text(
                                                text = speed.label,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) Color.Black else Color.White,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                                Surface(
                                    onClick = {
                                        showCustomSpeedInput = !showCustomSpeedInput
                                        customSpeedError = null
                                    },
                                    color = if (isCustomSpeedActive || showCustomSpeedInput) {
                                        Color(0xFFFFD875)
                                    } else {
                                        Color.White.copy(alpha = 0.14f)
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .height(28.dp)
                                        .testTag("preview_speed_custom_chip")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 6.dp)
                                    ) {
                                        Text(
                                            text = if (isCustomSpeedActive) {
                                                AudioPlaybackSpeed.formatSpeedLabel(playbackSpeedRate)
                                            } else {
                                                tr(languageCode, "কাস্টম", "Custom", "कस्टम")
                                            },
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isCustomSpeedActive || showCustomSpeedInput) Color.Black else Color.White,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = onToggleSharePicker,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFFD875),
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier
                                .height(34.dp)
                                .testTag("fullscreen_preview_share_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = tr(languageCode, "ভিডিও শেয়ার করুন", "Share video", "वीडियो शेयर करें"),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = tr(languageCode, "শেয়ার", "Share", "शेयर"),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        // Zone 2: Center Video Preview Card strictly constrained inside Scaffold innerPadding
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .clipToBounds()
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            val videoAspect = ShareCardVideoGenerator.VIDEO_WIDTH.toFloat() /
                ShareCardVideoGenerator.VIDEO_HEIGHT.toFloat()
            val availW = (maxWidth - 16.dp).coerceAtLeast(0.dp)
            val availH = (maxHeight - 8.dp).coerceAtLeast(0.dp)
            val fittedW = minOf(availW, availH * videoAspect)
            val fittedH = minOf(availH, if (videoAspect > 0f) fittedW / videoAspect else 0.dp)

            if (scrollingRenderer != null) {
                Canvas(
                    modifier = Modifier
                        .size(width = fittedW, height = fittedH)
                        .clip(RoundedCornerShape(16.dp))
                        .testTag("fullscreen_ayah_scrolling_canvas")
                ) {
                    val scaleX = size.width / ShareCardVideoGenerator.VIDEO_WIDTH.toFloat()
                    val scaleY = size.height / ShareCardVideoGenerator.VIDEO_HEIGHT.toFloat()
                    drawIntoCanvas { composeCanvas ->
                        val native = composeCanvas.nativeCanvas
                        native.save()
                        native.scale(scaleX, scaleY)
                        scrollingRenderer.drawFrameAt(native, clampedTimeMs)
                        native.restore()
                    }
                }
            } else if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = tr(languageCode, "ভিডিও প্রিভিউ", "Full-screen video preview", "पूर्ण-स्क्रीन वीडियो प्रीव्यू"),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(width = fittedW, height = fittedH)
                        .clip(RoundedCornerShape(16.dp))
                        .graphicsLayer {
                            scaleX = kenBurnsZoom
                            scaleY = kenBurnsZoom
                        }
                )
            } else {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            // Compact overlay banners at top of center pane (never push bottom bar off-screen)
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ayahCountIndicator?.takeIf { it.isNotBlank() }?.let { countText ->
                    Surface(
                        color = Color(0xCC122B23),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0x88E8C468)),
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .testTag("fullscreen_preview_ayah_count_indicator")
                    ) {
                        Text(
                            text = countText,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFF3E6C3),
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                shortenedPassageNote?.let { shortNote ->
                    Surface(
                        color = Color(0xCC162922),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0x99FFD875)),
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .testTag("fullscreen_preview_shortened_note")
                    ) {
                        Text(
                            text = shortNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFFE59A),
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                recitationFailedMessage?.let { failMsg ->
                    Surface(
                        color = Color(0xD95D2A0C),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFFFB74D)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = failMsg,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                durationLimitNotice?.let { limitMsg ->
                    Surface(
                        color = Color(0xEB6B1D1D),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFFFB74D)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("preview_duration_limit_notice")
                    ) {
                        Text(
                            text = limitMsg,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }

                previewShareNotice?.let { noticeMsg ->
                    Surface(
                        color = Color(0xE6103B2C),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFFFD875)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("fullscreen_preview_share_notice")
                    ) {
                        Text(
                            text = noticeMsg,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Compact Custom Speed Input overlay (e.g. 0.95x) anchored cleanly above the small bottom bar
            if (showCustomSpeedInput && !showSharePicker) {
                Surface(
                    color = Color(0xF512161B),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color(0xFFFFD875).copy(alpha = 0.65f)),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("preview_custom_speed_panel")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            androidx.compose.material3.OutlinedTextField(
                                value = customSpeedDraft,
                                onValueChange = {
                                    customSpeedDraft = it
                                    customSpeedError = null
                                },
                                singleLine = true,
                                label = {
                                    Text(
                                        text = tr(
                                            languageCode,
                                            "কাস্টম গতি (০.৫ – ২.০)",
                                            "Custom speed (0.5 – 2.0)",
                                            "कस्टम गति (०.५ – २.०)"
                                        ),
                                        fontSize = 11.sp
                                    )
                                },
                                placeholder = { Text("0.95", fontSize = 12.sp) },
                                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color(0xFFFFD875),
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.45f),
                                    focusedLabelColor = Color(0xFFFFD875),
                                    unfocusedLabelColor = Color.White.copy(alpha = 0.72f),
                                    cursorColor = Color(0xFFFFD875)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("preview_custom_speed_input")
                            )
                            Button(
                                onClick = {
                                    val parsed = AudioPlaybackSpeed.parseCustomSpeed(customSpeedDraft)
                                    if (parsed != null) {
                                        customSpeedError = null
                                        onPlaybackSpeedRateSelected(parsed)
                                        showCustomSpeedInput = false
                                    } else {
                                        customSpeedError = tr(
                                            languageCode,
                                            "০.৫০ থেকে ২.০০ এর মধ্যে গতি লিখুন (যেমন 0.95)",
                                            "Enter a speed between 0.50 and 2.00 (e.g. 0.95)",
                                            "०.५० से २.०० के बीच गति दर्ज करें (जैसे 0.95)"
                                        )
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFFFD875),
                                    contentColor = Color.Black
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("preview_custom_speed_apply")
                            ) {
                                Text(
                                    text = tr(languageCode, "প্রয়োগ", "Apply", "लागू करें"),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        customSpeedError?.let { err ->
                            Text(
                                text = err,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFFB74D),
                                modifier = Modifier.testTag("preview_custom_speed_error")
                            )
                        }
                    }
                }
            }

            // Share Platform Picker Panel (opened via the bottom-bar Share button)
            if (showSharePicker) {
                Surface(
                    color = Color(0xF5121619),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .heightIn(max = (maxHeight - 12.dp).coerceAtLeast(220.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("fullscreen_preview_share_panel")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tr(
                                    languageCode,
                                    "প্রিভিউ ভিডিও শেয়ার করুন",
                                    "Share Previewed Video",
                                    "प्रीव्यू वीडियो शेयर करें"
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFD875)
                            )
                            IconButton(
                                onClick = onCloseSharePicker,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = tr(languageCode, "বন্ধ করুন", "Close", "बंद करें"),
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        if (isEncodingForShare) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                LinearProgressIndicator(
                                    progress = { shareEncodingProgress },
                                    color = Color(0xFFFFD875),
                                    trackColor = Color.White.copy(alpha = 0.20f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                                val pct = (shareEncodingProgress * 100).toInt()
                                Text(
                                    text = tr(
                                        languageCode,
                                        "MP4 ভিডিও তৈরি হচ্ছে... ${BanglaUtils.toBanglaNumber(pct)}%",
                                        "Preparing MP4 video... $pct%",
                                        "MP4 वीडियो तैयार हो रहा है... ${BanglaUtils.toHindiNumber(pct)}%"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFFD875),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        previewSharePlatforms.chunked(3).forEach { rowPlatforms ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowPlatforms.forEach { platform ->
                                    OutlinedButton(
                                        onClick = { onSharePlatform(platform) },
                                        enabled = !isEncodingForShare,
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = Color.White.copy(alpha = 0.08f),
                                            contentColor = Color.White
                                        ),
                                        border = BorderStroke(
                                            1.2.dp,
                                            Color(platform.badgeColorArgb).copy(alpha = 0.85f)
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("preview_social_share_${platform.id}")
                                    ) {
                                        Text(
                                            text = platform.label(languageCode),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        val previewCopyFormats = remember {
                            listOf(
                                ShareCaptionFormat.FACEBOOK_REEL,
                                ShareCaptionFormat.YOUTUBE,
                                ShareCaptionFormat.INSTAGRAM,
                                ShareCaptionFormat.X,
                                ShareCaptionFormat.WHATSAPP,
                                ShareCaptionFormat.TELEGRAM,
                                ShareCaptionFormat.MESSENGER
                            )
                        }
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(previewCopyFormats, key = { it.name }) { fmt ->
                                val isSel = selectedPreviewCopyFormat == fmt
                                Surface(
                                    onClick = { selectedPreviewCopyFormat = fmt },
                                    color = if (isSel) Color(0xFFFFD875) else Color.White.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("preview_copy_chip_${fmt.name.lowercase()}")
                                ) {
                                    Text(
                                        text = fmt.label(languageCode),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isSel) Color.Black else Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onCopyPlatformCaption(selectedPreviewCopyFormat) },
                                enabled = !isEncodingForShare,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color(0x33FFD875),
                                    contentColor = Color(0xFFFFE59A)
                                ),
                                border = BorderStroke(1.dp, Color(0xFFFFD875)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("preview_copy_caption_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = tr(languageCode, "কপি করুন", "Copy text", "कॉपी करें"),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            OutlinedButton(
                                onClick = { onSharePlatform(null) },
                                enabled = !isEncodingForShare,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color.White.copy(alpha = 0.12f),
                                    contentColor = Color.White
                                ),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("preview_social_share_generic")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = tr(
                                        languageCode,
                                        "অন্যান্য অ্যাপ",
                                        "More Apps",
                                        "अन्य ऐप"
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Text(
                            text = tr(
                                languageCode,
                                "YouTube নোট: ভিডিও সংযুক্ত হয়ে YouTube খুলবে; শিরোনাম ও বিবরণ কপি করা হবে — সেখানে পেস্ট করে দিন।",
                                "YouTube note: Opens YouTube with the video file attached and copies Title/Description to clipboard to paste there.",
                                "YouTube नोट: वीडियो फ़ाइल के साथ YouTube खुलेगा और शीर्षक/विवरण क्लिपबोर्ड पर कॉपी होंगे — वहाँ पेस्ट कर दें।"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                }
            }
        }
    }
}
