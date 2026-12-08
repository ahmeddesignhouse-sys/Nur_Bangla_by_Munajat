package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaPlayer
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.DuaItem
import com.example.data.model.Surah
import com.example.ui.screens.VideoPreviewRequest
import com.example.ui.screens.buildReaderSurahPassage
import com.example.ui.screens.duaVideoMusicOnlyNote
import com.example.util.AppLinks
import com.example.util.AudioPlaybackSpeed
import com.example.util.AyahPassageLength
import com.example.util.AyahScrollingVideoRenderer
import com.example.util.BanglaUtils
import com.example.util.DailyAyahPassage
import com.example.util.DailyInspirationCatalog
import com.example.util.DailyInspirationEntry
import com.example.util.DailyShareCardGenerator
import com.example.util.DirectShareTarget
import com.example.util.HadithAudioFetchResult
import com.example.util.HadithAudioRepository
import com.example.util.LocalAppLanguage
import com.example.util.QuranReciter
import com.example.util.RecitationVideoBundleResult
import com.example.util.ShareCaptionFormat
import com.example.util.ShareCardDesign
import com.example.util.ShareCardDesignRenderer
import com.example.util.ShareCardFontSize
import com.example.util.ShareCardFormat
import com.example.util.ShareCardItemType
import com.example.util.ShareCardTheme
import com.example.util.ShareCardVideoGenerator
import com.example.util.ShareVideoDuration
import com.example.util.ShareVideoMusic
import com.example.util.SocialShareOutcome
import com.example.util.SocialSharePlatform
import com.example.util.VideoDurationLimitExceededException
import com.example.util.VideoShareDestination
import com.example.util.tr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Interactive Share Card Customizer & Direct Image/Video Share Sheet (v1.20):
 * - Single-item share rule: ONE Hadith, ONE Ayah passage, OR ONE Dua (never two items together)
 * - 3 separate pickers: Card Design (40), Theme (12), Format (Story 9:16 & Post 1:1)
 * - 7 font sizes (Small..XXXXL) & DataStore persistence for selected Design
 * - Live PNG card preview + navigation to real full-screen [FullScreenVideoPreviewScreen] (NO Dialog)
 * - Direct Share Video button next to Preview Video so sharing never depends on preview
 * - Image share (PNG), installed direct share targets, Save PNG, Share Text, Copy with hashtags
 * - Video share (15 / 30 / 60s H.264 1080x1920 MP4, auto-extended up to 90s for full recitation)
 * - Honest Facebook Account Switch helper + App download link row (NO QR code)
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun DailyShareSheet(
    entry: DailyInspirationEntry,
    languageCode: String = LocalAppLanguage.current,
    initialItemType: ShareCardItemType = ShareCardItemType.HADITH,
    duaItem: DuaItem? = null,
    fixedAyahPassage: DailyAyahPassage? = null,
    readerSurah: Surah? = null,
    initialDesignId: String = ShareCardDesign.DEFAULT.name,
    initialAyahPassageLengthId: String = AyahPassageLength.DEFAULT.id,
    initialPlaybackSpeed: AudioPlaybackSpeed = AudioPlaybackSpeed.DEFAULT,
    initialPlaybackSpeedRate: Float = initialPlaybackSpeed.rate,
    quranReciterId: String = QuranReciter.ALAFASY.id,
    onDesignSelected: (ShareCardDesign) -> Unit = {},
    onAyahPassageLengthSelected: (AyahPassageLength) -> Unit = {},
    onPlaybackSpeedSelected: (AudioPlaybackSpeed) -> Unit = {},
    onOpenVideoPreview: (VideoPreviewRequest) -> Unit = {},
    onStatusMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val lang = languageCode
    val activeReciter = remember(quranReciterId) { QuranReciter.fromId(quranReciterId) }

    val isDuaMode = duaItem != null
    val isReaderAyahMode = fixedAyahPassage != null || readerSurah != null
    var selectedItemType by remember(initialItemType, isDuaMode, isReaderAyahMode) {
        mutableStateOf(
            when {
                isDuaMode -> ShareCardItemType.DUA
                isReaderAyahMode -> ShareCardItemType.AYAH
                else -> initialItemType
            }
        )
    }
    var surahRangeStart by remember(readerSurah?.number, fixedAyahPassage?.startAyahNumber) {
        mutableIntStateOf((fixedAyahPassage?.startAyahNumber ?: 1).coerceAtLeast(1))
    }
    var surahRangeEnd by remember(readerSurah?.number, fixedAyahPassage?.endAyahNumber) {
        mutableIntStateOf(
            (fixedAyahPassage?.endAyahNumber ?: readerSurah?.ayahs?.size ?: 1)
                .coerceAtLeast(1)
        )
    }
    val effectiveFixedPassage: DailyAyahPassage? = remember(
        readerSurah,
        fixedAyahPassage,
        surahRangeStart,
        surahRangeEnd
    ) {
        when {
            readerSurah != null -> buildReaderSurahPassage(
                surah = readerSurah,
                startAyah = surahRangeStart,
                endAyah = surahRangeEnd
            )
            fixedAyahPassage != null -> fixedAyahPassage
            else -> null
        }
    }
    var selectedDesign by remember(initialDesignId) {
        mutableStateOf(ShareCardDesign.fromId(initialDesignId))
    }
    var selectedPassageLength by remember(initialAyahPassageLengthId) {
        mutableStateOf(AyahPassageLength.fromId(initialAyahPassageLengthId))
    }
    var selectedPlaybackSpeed by remember(initialPlaybackSpeed) {
        mutableStateOf(initialPlaybackSpeed)
    }
    val selectedPlaybackSpeedRate = remember(initialPlaybackSpeedRate, selectedPlaybackSpeed) {
        AudioPlaybackSpeed.sanitizeRate(initialPlaybackSpeedRate)
    }
    var selectedFormat by remember { mutableStateOf(ShareCardFormat.STORY) }
    var selectedTheme by remember { mutableStateOf(ShareCardTheme.DARK_MOSQUE) }
    var selectedFontSize by remember { mutableStateOf(ShareCardFontSize.DEFAULT) }
    var selectedVideoDuration by remember { mutableStateOf(ShareVideoDuration.SEC_30) }
    var selectedVideoMusic by remember { mutableStateOf(ShareVideoMusic.DEFAULT) }
    var selectedVolumePercent by remember { mutableIntStateOf(ShareCardVideoGenerator.DEFAULT_VOLUME_PERCENT) }

    val activeAyahPassageForEstimate: DailyAyahPassage? = remember(
        selectedItemType,
        effectiveFixedPassage,
        entry.ayah,
        selectedPassageLength
    ) {
        if (selectedItemType != ShareCardItemType.AYAH) {
            null
        } else {
            effectiveFixedPassage ?: DailyInspirationCatalog.buildAyahPassage(entry.ayah, selectedPassageLength)
        }
    }
    val videoDurationCheck = remember(
        selectedVideoDuration,
        selectedItemType,
        selectedPlaybackSpeedRate,
        activeAyahPassageForEstimate,
        selectedPassageLength,
        isReaderAyahMode
    ) {
        ShareCardVideoGenerator.evaluateExportVideoDuration(
            requestedSeconds = selectedVideoDuration.seconds,
            itemType = selectedItemType,
            playbackSpeedRate = selectedPlaybackSpeedRate,
            passage = activeAyahPassageForEstimate,
            passageLength = if (isReaderAyahMode) AyahPassageLength.ONE else selectedPassageLength
        )
    }

    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var designThumbnails by remember { mutableStateOf<Map<ShareCardDesign, Bitmap>>(emptyMap()) }
    var isWorking by remember { mutableStateOf(false) }
    var isEncodingVideo by remember { mutableStateOf(false) }
    var videoProgress by remember { mutableFloatStateOf(0f) }
    var videoStatusText by remember { mutableStateOf<String?>(null) }

    // Single-track audition player state (v1.14): plays full track at user's chosen volume without
    // changing selectedVideoMusic; stops automatically on selection, preview, export, or sheet close.
    var auditioningMusic by remember { mutableStateOf<ShareVideoMusic?>(null) }
    var activeAuditionPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    DisposableEffect(auditioningMusic) {
        val track = auditioningMusic
        var player: MediaPlayer? = null
        val resId = track?.rawResId
        if (resId != null) {
            val gain = ShareCardVideoGenerator.volumePercentToGain(selectedVolumePercent)
            player = runCatching {
                MediaPlayer.create(context, resId)?.apply {
                    isLooping = false
                    setVolume(gain, gain)
                    setOnCompletionListener {
                        if (auditioningMusic == track) {
                            auditioningMusic = null
                        }
                    }
                    start()
                }
            }.getOrNull()
            activeAuditionPlayer = player
        } else {
            activeAuditionPlayer = null
        }
        onDispose {
            runCatching {
                if (player?.isPlaying == true) {
                    player.stop()
                }
                player?.release()
            }
            if (activeAuditionPlayer === player) {
                activeAuditionPlayer = null
            }
        }
    }

    LaunchedEffect(selectedVolumePercent, activeAuditionPlayer) {
        val gain = ShareCardVideoGenerator.volumePercentToGain(selectedVolumePercent)
        runCatching { activeAuditionPlayer?.setVolume(gain, gain) }
    }

    val installedTargets = remember(context) {
        DailyShareCardGenerator.getInstalledShareTargets(context)
    }

    // Generate lightweight miniature visual thumbnails for all 30 designs whenever the Theme changes
    LaunchedEffect(selectedTheme) {
        designThumbnails = withContext(Dispatchers.Default) {
            ShareCardDesign.entries.associateWith { design ->
                ShareCardDesignRenderer.renderDesignThumbnail(design, selectedTheme)
            }
        }
    }

    // Re-render live single-item card preview whenever item, dua, reader passage, passage length, entry, language, design, format, theme, or font size changes
    LaunchedEffect(
        entry.dateKey,
        entry.slot,
        lang,
        selectedItemType,
        duaItem?.id,
        effectiveFixedPassage,
        selectedPassageLength,
        selectedDesign,
        selectedFormat,
        selectedTheme,
        selectedFontSize
    ) {
        previewBitmap = withContext(Dispatchers.Default) {
            DailyShareCardGenerator.renderDailyCard(
                context = context,
                entry = entry,
                languageCode = lang,
                format = selectedFormat,
                theme = selectedTheme,
                fontSize = selectedFontSize,
                design = selectedDesign,
                itemType = selectedItemType,
                allowTallerCard = true,
                ayahPassageOverride = effectiveFixedPassage,
                ayahPassageLength = selectedPassageLength,
                duaItem = duaItem
            ).bitmap
        }
    }

    fun generateAndHandleVideo(
        destination: VideoShareDestination?,
        saveOnly: Boolean,
        socialPlatform: SocialSharePlatform? = null
    ) {
        if (isWorking || isEncodingVideo) return
        // Upfront 60-second maximum check BEFORE rendering (Feature 3)
        if (videoDurationCheck.exceedsLimit) {
            onStatusMessage(
                ShareCardVideoGenerator.maxDurationExceededMessage(
                    lang = lang,
                    estimatedSeconds = videoDurationCheck.estimatedSeconds
                )
            )
            return
        }
        auditioningMusic = null
        isEncodingVideo = true
        videoProgress = 0.04f
        videoStatusText = null
        val itemTypeSnapshot = selectedItemType
        val duaSnapshot = duaItem
        val fixedPassageSnapshot = effectiveFixedPassage
        val passageLengthSnapshot = selectedPassageLength
        val speedRateSnapshot = selectedPlaybackSpeedRate
        val reciterSnapshot = activeReciter
        val designSnapshot = selectedDesign
        val themeSnapshot = selectedTheme
        val fontSizeSnapshot = selectedFontSize
        scope.launch {
            var recitationFiles: List<File> = emptyList()
            var reciterCreditForVideo: String? = null
            var effectiveMusic = selectedVideoMusic
            var resolvedAyahPassage: DailyAyahPassage? = null
            var estimatedAyahDurationsMs: List<Long> = emptyList()

            when (itemTypeSnapshot) {
                ShareCardItemType.AYAH -> {
                    videoStatusText = tr(
                        lang,
                        "EveryAyah থেকে তেলাওয়াত ডাউনলোড হচ্ছে...",
                        "Downloading recitation from EveryAyah...",
                        "EveryAyah से तिलावत डाउनलोड हो रही है..."
                    )
                    val bundleResult = withContext(Dispatchers.IO) {
                        ShareCardVideoGenerator.fetchVideoRecitationBundle(
                            context = context,
                            startAyah = entry.ayah,
                            reciter = reciterSnapshot,
                            minTargetSeconds = ShareCardVideoGenerator.MIN_AYAH_VIDEO_DURATION_SECONDS.toDouble(),
                            passageLength = passageLengthSnapshot,
                            fixedPassage = fixedPassageSnapshot
                        )
                    }
                    when (bundleResult) {
                        is RecitationVideoBundleResult.Success -> {
                            resolvedAyahPassage = bundleResult.passage
                            recitationFiles = bundleResult.files
                            estimatedAyahDurationsMs = bundleResult.ayahDurationsMs
                            reciterCreditForVideo = reciterSnapshot.recitationCreditLine(lang)
                            val measuredCheck = ShareCardVideoGenerator.evaluateExportVideoDuration(
                                requestedSeconds = selectedVideoDuration.seconds,
                                itemType = ShareCardItemType.AYAH,
                                playbackSpeedRate = speedRateSnapshot,
                                passage = bundleResult.passage,
                                measuredAudioDurationSeconds = bundleResult.totalRecitationSeconds,
                                passageLength = if (fixedPassageSnapshot != null) AyahPassageLength.ONE else passageLengthSnapshot
                            )
                            if (measuredCheck.exceedsLimit) {
                                isEncodingVideo = false
                                videoProgress = 0f
                                videoStatusText = null
                                onStatusMessage(
                                    ShareCardVideoGenerator.maxDurationExceededMessage(
                                        lang = lang,
                                        estimatedSeconds = measuredCheck.estimatedSeconds
                                    )
                                )
                                return@launch
                            }
                        }
                        is RecitationVideoBundleResult.Failure -> {
                            resolvedAyahPassage = fixedPassageSnapshot ?: bundleResult.fallbackPassage
                            recitationFiles = emptyList()
                            estimatedAyahDurationsMs = emptyList()
                            reciterCreditForVideo = null
                            // Never ship a silent video on Ayah offline fallback
                            if (effectiveMusic == ShareVideoMusic.NO_MUSIC) {
                                effectiveMusic = ShareVideoMusic.DEFAULT
                            }
                            onStatusMessage(ShareCardVideoGenerator.recitationDownloadFailedMessage(lang))
                        }
                    }
                }

                ShareCardItemType.HADITH -> {
                    // Hadith Video (v1.16): check cached/hosted Bangla narration `.opus`; fall back cleanly to music-only
                    videoStatusText = tr(
                        lang,
                        "হাদিস অডিও যাচাই করা হচ্ছে...",
                        "Checking Hadith narration audio...",
                        "हदीस ऑडियो जाँचा जा रहा है..."
                    )
                    val narrationRes = withContext(Dispatchers.IO) {
                        HadithAudioRepository.fetchOrGetCachedHadithAudio(
                            context = context,
                            hadithId = entry.hadith.id,
                            languageCode = lang
                        )
                    }
                    when (narrationRes) {
                        is HadithAudioFetchResult.Success -> {
                            recitationFiles = listOf(narrationRes.file)
                        }
                        is HadithAudioFetchResult.ComingSoon -> {
                            recitationFiles = emptyList()
                            if (effectiveMusic == ShareVideoMusic.NO_MUSIC) {
                                effectiveMusic = ShareVideoMusic.DEFAULT
                            }
                            onStatusMessage(HadithAudioRepository.videoFallbackComingSoonMessage(lang))
                        }
                    }
                }

                ShareCardItemType.DUA -> {
                    // Dua Video (v1.20): scrolling Dua text with background music (narration audio not yet available)
                    recitationFiles = emptyList()
                    if (effectiveMusic == ShareVideoMusic.NO_MUSIC) {
                        effectiveMusic = ShareVideoMusic.DEFAULT
                    }
                    onStatusMessage(duaVideoMusicOnlyNote(lang))
                }
            }

            videoStatusText = null
            videoProgress = 0.10f
            var resolvedDurationSeconds = ShareCardVideoGenerator.computeEffectiveVideoDurationSeconds(
                requestedSeconds = selectedVideoDuration.seconds,
                recitationDurationSeconds = null,
                itemType = itemTypeSnapshot,
                passageLength = passageLengthSnapshot
            )

            val result = withContext(Dispatchers.Default) {
                val storyBitmap = DailyShareCardGenerator.renderDailyCard(
                    context = context,
                    entry = entry,
                    languageCode = lang,
                    format = ShareCardFormat.STORY,
                    theme = themeSnapshot,
                    fontSize = fontSizeSnapshot,
                    design = designSnapshot,
                    itemType = itemTypeSnapshot,
                    allowTallerCard = false,
                    reciterCreditLine = reciterCreditForVideo,
                    ayahPassageOverride = resolvedAyahPassage,
                    ayahPassageLength = passageLengthSnapshot,
                    duaItem = duaSnapshot
                ).bitmap

                val scrollingFactory: ((Int, List<Long>) -> AyahScrollingVideoRenderer)? =
                    if (itemTypeSnapshot == ShareCardItemType.AYAH && resolvedAyahPassage != null) {
                        { effectiveSec, decodedDurations ->
                            val finalDurations = if (decodedDurations.size == resolvedAyahPassage.ayahs.size) {
                                decodedDurations
                            } else {
                                estimatedAyahDurationsMs
                            }
                            AyahScrollingVideoRenderer.create(
                                context = context,
                                entry = entry,
                                passage = resolvedAyahPassage,
                                languageCode = lang,
                                theme = themeSnapshot,
                                design = designSnapshot,
                                fontSize = fontSizeSnapshot,
                                reciterCreditLine = reciterCreditForVideo,
                                ayahDurationsMs = finalDurations,
                                totalDurationSeconds = effectiveSec,
                                hasRecitationTiming = recitationFiles.isNotEmpty()
                            )
                        }
                    } else if (itemTypeSnapshot == ShareCardItemType.HADITH && recitationFiles.isNotEmpty()) {
                        { effectiveSec, decodedDurations ->
                            AyahScrollingVideoRenderer.createForHadith(
                                context = context,
                                entry = entry,
                                languageCode = lang,
                                theme = themeSnapshot,
                                fontSize = fontSizeSnapshot,
                                design = designSnapshot,
                                totalDurationSeconds = effectiveSec,
                                narrationDurationMs = decodedDurations.firstOrNull()
                            )
                        }
                    } else if (itemTypeSnapshot == ShareCardItemType.DUA && duaSnapshot != null) {
                        { effectiveSec, decodedDurations ->
                            AyahScrollingVideoRenderer.createForDua(
                                context = context,
                                entry = entry,
                                dua = duaSnapshot,
                                languageCode = lang,
                                theme = themeSnapshot,
                                design = designSnapshot,
                                fontSize = fontSizeSnapshot,
                                totalDurationSeconds = effectiveSec,
                                narrationDurationMs = decodedDurations.firstOrNull()
                            )
                        }
                    } else {
                        null
                    }

                ShareCardVideoGenerator.generateVideoMp4(
                    context = context,
                    cardBitmap = storyBitmap,
                    dateKey = entry.dateKey,
                    duration = selectedVideoDuration,
                    music = effectiveMusic,
                    volumePercent = selectedVolumePercent,
                    itemType = itemTypeSnapshot,
                    recitationFiles = recitationFiles,
                    passageLength = if (fixedPassageSnapshot != null) AyahPassageLength.ONE else passageLengthSnapshot,
                    playbackSpeedRate = speedRateSnapshot,
                    scrollingRendererFactory = scrollingFactory,
                    onDurationResolved = { sec -> resolvedDurationSeconds = sec },
                    onProgress = { p -> videoProgress = (0.10f + p * 0.90f).coerceIn(0.10f, 1f) }
                )
            }
            if (result.isFailure) {
                isEncodingVideo = false
                videoProgress = 0f
                videoStatusText = null
                val ex = result.exceptionOrNull()
                if (ex is VideoDurationLimitExceededException) {
                    onStatusMessage(
                        ShareCardVideoGenerator.maxDurationExceededMessage(
                            lang = lang,
                            estimatedSeconds = ex.estimatedSeconds
                        )
                    )
                } else {
                    onStatusMessage(
                        tr(
                            lang,
                            "ভিডিও তৈরি করা যায়নি। আবার চেষ্টা করুন।",
                            "Could not generate MP4 video. Please try again."
                        )
                    )
                }
                return@launch
            }
            val videoFile = result.getOrThrow()
            if (saveOnly) {
                val saved = withContext(Dispatchers.IO) {
                    ShareCardVideoGenerator.saveVideoMp4ToGallery(
                        context = context,
                        videoFile = videoFile,
                        dateKey = entry.dateKey,
                        durationSeconds = resolvedDurationSeconds,
                        itemType = itemTypeSnapshot
                    )
                }
                isEncodingVideo = false
                videoProgress = 0f
                videoStatusText = null
                if (saved.isSuccess) {
                    onStatusMessage(
                        tr(
                            lang,
                            "ভিডিও গ্যালারিতে (Movies/NurBangla) সেভ হয়েছে",
                            "Video saved to Gallery (Movies/NurBangla)"
                        )
                    )
                } else {
                    onStatusMessage(
                        tr(
                            lang,
                            "ভিডিও গ্যালারিতে সেভ করা যায়নি",
                            "Could not save video to Gallery"
                        )
                    )
                }
            } else if (socialPlatform != null) {
                // For YouTube, copy the formatted YouTube Title+Description caption to clipboard
                if (socialPlatform == SocialSharePlatform.YOUTUBE) {
                    val captionToCopy = entry.formatPlatformShareText(
                        platform = ShareCaptionFormat.YOUTUBE,
                        itemType = itemTypeSnapshot,
                        lang = lang,
                        reciterCreditLine = reciterCreditForVideo,
                        ayahPassageOverride = resolvedAyahPassage,
                        ayahPassageLength = passageLengthSnapshot,
                        duaItem = duaSnapshot
                    )
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    clipboard?.setPrimaryClip(ClipData.newPlainText("Nur Bangla YouTube Caption", captionToCopy))
                }
                val outcome = ShareCardVideoGenerator.shareVideoToSocialPlatform(
                    context = context,
                    platform = socialPlatform,
                    videoFile = videoFile,
                    entry = entry,
                    languageCode = lang,
                    itemType = itemTypeSnapshot,
                    reciterCreditLine = reciterCreditForVideo,
                    ayahPassageOverride = resolvedAyahPassage,
                    ayahPassageLength = passageLengthSnapshot,
                    duaItem = duaSnapshot
                )
                isEncodingVideo = false
                videoProgress = 0f
                videoStatusText = null
                when (outcome) {
                    is SocialShareOutcome.Launched -> {
                        if (socialPlatform == SocialSharePlatform.YOUTUBE) {
                            onStatusMessage(
                                tr(
                                    lang,
                                    "YouTube খোলা হয়েছে — শিরোনাম ও বিবরণ ক্লিপবোর্ডে কপি করা হয়েছে (YouTube নিজে থেকে পূরণ করতে দেয় না)",
                                    "Opened YouTube — title & description copied to clipboard (YouTube requires pasting them there)"
                                )
                            )
                        }
                        onDismiss()
                    }
                    is SocialShareOutcome.NotInstalledFallbackOpened -> {
                        onStatusMessage(outcome.message)
                    }
                    is SocialShareOutcome.Failed -> {
                        onStatusMessage(outcome.message)
                    }
                }
            } else {
                val shared = ShareCardVideoGenerator.shareVideoToDestination(
                    context = context,
                    destination = destination,
                    videoFile = videoFile,
                    entry = entry,
                    languageCode = lang,
                    itemType = itemTypeSnapshot,
                    reciterCreditLine = reciterCreditForVideo,
                    ayahPassageOverride = resolvedAyahPassage,
                    duaItem = duaSnapshot
                )
                isEncodingVideo = false
                videoProgress = 0f
                videoStatusText = null
                if (shared.isFailure) {
                    onStatusMessage(
                        tr(
                            lang,
                            "ভিডিও শেয়ার করা যায়নি। আবার চেষ্টা করুন।",
                            "Could not share video. Please try again."
                        )
                    )
                } else {
                    onDismiss()
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = {
            auditioningMusic = null
            onDismiss()
        },
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = when (selectedItemType) {
                    ShareCardItemType.HADITH -> tr(lang, "হাদিস কার্ড শেয়ার করুন", "Share Hadith Card", "हदीस कार्ड शेयर करें")
                    ShareCardItemType.AYAH -> tr(lang, "আয়াত কার্ড শেয়ার করুন", "Share Ayah Card", "आयत कार्ड शेयर करें")
                    ShareCardItemType.DUA -> tr(lang, "দোয়া কার্ড শেয়ার করুন", "Share Dua Card", "दुआ कार्ड शेयर करें")
                },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (isDuaMode && duaItem != null) {
                    tr(
                        lang,
                        "এক পোস্টে শুধু এই একটি দোয়া — বড় ও স্পষ্ট লেখা, ৪০টি ডিজাইন, ১২টি থিম, টেক্সট, ছবি বা মিউজিকসহ ভিডিও",
                        "One Dua per post — large readable text, 40 designs, 12 themes, text, PNG image or MP4 video with music",
                        "एक पोस्ट में केवल एक दुआ — बड़ा व स्पष्ट पाठ, ४० डिज़ाइन, १२ थीम, टेक्स्ट, PNG या संगीत सहित MP4 वीडियो"
                    )
                } else {
                    tr(
                        lang,
                        "এক পোস্টে শুধু একটি (হাদিস বা আয়াত) — বড় ও স্পষ্ট লেখা, ৪০টি ডিজাইন, ১২টি থিম, ছবি বা মিউজিকসহ ভিডিও",
                        "One item per post (Hadith or Ayah) — large readable text, 40 designs, 12 themes, PNG or MP4 video with music",
                        "एक पोस्ट में केवल एक (हदीस या आयत) — बड़ा व स्पष्ट पाठ, ४० डिज़ाइन, १२ थीम, PNG या संगीत सहित MP4 वीडियो"
                    )
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Single-Item Selector: fixed badge for Dua or Quran Reader Surah/Ayah; Hadith OR Ayah for daily shares
            if (isDuaMode && duaItem != null) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_item_dua_badge")
                ) {
                    Text(
                        text = "${duaItem.category.title(lang)} • ${duaItem.title(lang)}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            } else if (isReaderAyahMode && effectiveFixedPassage != null) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_item_reader_ayah_badge")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = effectiveFixedPassage.formattedTitleRange(lang),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = effectiveFixedPassage.ayahCountIndicator(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    }
                }
                if (readerSurah != null && readerSurah.ayahs.size > 1) {
                    val totalInSurah = readerSurah.ayahs.size
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reader_surah_range_selector"),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = tr(
                                lang,
                                "সূরার আয়াত নির্বাচন করুন (পূর্ণ সূরা বা নির্দিষ্ট আয়াত)",
                                "Select Surah Ayats (Whole Surah or Range)",
                                "सूरह की आयतें चुनें (पूरी सूरह या सीमा)"
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            item {
                                val isFull = surahRangeStart == 1 && surahRangeEnd == totalInSurah
                                FilterChip(
                                    selected = isFull,
                                    onClick = {
                                        surahRangeStart = 1
                                        surahRangeEnd = totalInSurah
                                    },
                                    enabled = !isWorking && !isEncodingVideo,
                                    label = {
                                        Text(
                                            text = tr(
                                                lang,
                                                "পূর্ণ সূরা (${BanglaUtils.toBanglaNumber(totalInSurah)})",
                                                "Whole Surah ($totalInSurah)",
                                                "पूरी सूरह (${BanglaUtils.toHindiNumber(totalInSurah)})"
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    modifier = Modifier.testTag("reader_surah_range_full")
                                )
                            }
                            if (totalInSurah > 3) {
                                item {
                                    val is1To3 = surahRangeStart == 1 && surahRangeEnd == 3
                                    FilterChip(
                                        selected = is1To3,
                                        onClick = {
                                            surahRangeStart = 1
                                            surahRangeEnd = 3
                                        },
                                        enabled = !isWorking && !isEncodingVideo,
                                        label = {
                                            Text(
                                                text = "${BanglaUtils.formatNumber(1, lang)}–${BanglaUtils.formatNumber(3, lang)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1
                                            )
                                        },
                                        modifier = Modifier.testTag("reader_surah_range_1_3")
                                    )
                                }
                            }
                            if (totalInSurah > 5) {
                                item {
                                    val is1To5 = surahRangeStart == 1 && surahRangeEnd == 5
                                    FilterChip(
                                        selected = is1To5,
                                        onClick = {
                                            surahRangeStart = 1
                                            surahRangeEnd = 5
                                        },
                                        enabled = !isWorking && !isEncodingVideo,
                                        label = {
                                            Text(
                                                text = "${BanglaUtils.formatNumber(1, lang)}–${BanglaUtils.formatNumber(5, lang)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1
                                            )
                                        },
                                        modifier = Modifier.testTag("reader_surah_range_1_5")
                                    )
                                }
                            }
                            if (totalInSurah > 10) {
                                item {
                                    val is1To10 = surahRangeStart == 1 && surahRangeEnd == 10
                                    FilterChip(
                                        selected = is1To10,
                                        onClick = {
                                            surahRangeStart = 1
                                            surahRangeEnd = 10
                                        },
                                        enabled = !isWorking && !isEncodingVideo,
                                        label = {
                                            Text(
                                                text = "${BanglaUtils.formatNumber(1, lang)}–${BanglaUtils.formatNumber(10, lang)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1
                                            )
                                        },
                                        modifier = Modifier.testTag("reader_surah_range_1_10")
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = tr(
                        lang,
                        "কী শেয়ার করবেন (এক পোস্টে একটি)",
                        "What to Share (One Item per Post)",
                        "क्या शेयर करें (एक पोस्ट में एक)"
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_item_type_selector"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ShareCardItemType.DAILY_ENTRIES.forEach { itemType ->
                        FilterChip(
                            selected = selectedItemType == itemType,
                            onClick = { selectedItemType = itemType },
                            enabled = !isWorking && !isEncodingVideo,
                            label = {
                                Text(
                                    text = itemType.shareActionLabel(lang),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selectedItemType == itemType) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("share_item_${itemType.name.lowercase()}")
                        )
                    }
                }
            }

            // Feature 1 (v1.16): Ayah Passage Length Control (ONLY for Daily Ayah share, never for Hadith or fixed reader share)
            if (selectedItemType == ShareCardItemType.AYAH && !isReaderAyahMode) {
                val activePassage = remember(entry.ayah, selectedPassageLength) {
                    DailyInspirationCatalog.buildAyahPassage(entry.ayah, selectedPassageLength)
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_ayah_count_selector"),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tr(lang, "আয়াত সংখ্যা", "Ayah count", "आयत संख्या"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = activePassage.formattedTitleRange(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AyahPassageLength.entries.forEach { option ->
                            FilterChip(
                                selected = selectedPassageLength == option,
                                onClick = {
                                    selectedPassageLength = option
                                    onAyahPassageLengthSelected(option)
                                },
                                enabled = !isWorking && !isEncodingVideo,
                                label = {
                                    Text(
                                        text = option.label(lang),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selectedPassageLength == option) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                },
                                modifier = Modifier
                                    .weight(if (option == AyahPassageLength.FULL) 1.55f else 0.85f)
                                    .testTag("share_ayah_count_${option.id}")
                            )
                        }
                    }
                    val countLabel = activePassage.ayahCountIndicator(lang)
                    val shortNote = activePassage.shortenedNotice(lang)
                    Text(
                        text = if (!shortNote.isNullOrBlank()) "$countLabel • $shortNote" else countLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.testTag("share_sheet_ayah_count_indicator")
                    )
                }
            }

            // Live Rendered PNG Preview (dynamically adapts to taller cards for long texts)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 240.dp, max = 380.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                val bmp = previewBitmap
                if (bmp != null) {
                    val ratio = (bmp.width.toFloat() / bmp.height.toFloat()).coerceIn(0.42f, 1.25f)
                    Box(
                        modifier = Modifier
                            .heightIn(max = 358.dp)
                            .aspectRatio(ratio)
                            .clip(RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = tr(lang, "শেয়ার কার্ড প্রিভিউ", "Share card preview"),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                } else {
                    CircularProgressIndicator()
                }
            }

            // PICKER 1 of 3: 30 CARD DESIGNS (Scrollable 2-row visual thumbnail grid)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = tr(
                            lang,
                            "কার্ড ডিজাইন নির্বাচন করুন (৪০টি ডিজাইন)",
                            "Choose Card Design (40 Designs)",
                            "कार्ड डिज़ाइन चुनें (४० डिज़ाइन)"
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = selectedDesign.label(lang),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            val designColumns = remember { ShareCardDesign.entries.chunked(2) }
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("share_design_picker_grid"),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(designColumns, key = { col -> col.first().name }) { pair ->
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { design ->
                            DesignThumbnailTile(
                                design = design,
                                thumbnail = designThumbnails[design],
                                label = design.label(lang),
                                isSelected = selectedDesign == design,
                                onClick = {
                                    selectedDesign = design
                                    onDesignSelected(design)
                                }
                            )
                        }
                    }
                }
            }

            // PICKER 2 of 3: Format selector (Story 9:16 vs Post 1:1)
            Text(
                text = tr(lang, "কার্ড ফরম্যাট", "Card Format"),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ShareCardFormat.entries.forEach { fmt ->
                    FilterChip(
                        selected = selectedFormat == fmt,
                        onClick = { selectedFormat = fmt },
                        label = {
                            Text(
                                text = fmt.label(lang),
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_format_${fmt.name.lowercase()}")
                    )
                }
            }

            // PICKER 3 of 3: 12 Color Themes (2-column grid)
            Text(
                text = tr(lang, "থিম নির্বাচন করুন (১২টি থিম)", "Choose Theme (12 Themes)"),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            val themeRows = ShareCardTheme.entries.chunked(2)
            Column(
                modifier = Modifier.testTag("share_theme_picker_grid"),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                themeRows.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { cardTheme ->
                            val isSelected = selectedTheme == cardTheme
                            Surface(
                                onClick = { selectedTheme = cardTheme },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                },
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    }
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("share_theme_${cardTheme.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(Color(cardTheme.previewBgArgb))
                                            .border(2.dp, Color(cardTheme.previewAccentArgb), CircleShape)
                                    )
                                    Text(
                                        text = cardTheme.label(lang),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // 7 Font Sizes (Small..XXXXL)
            Text(
                text = tr(
                    lang,
                    "লেখার আকার (৭টি সাইজ)",
                    "Text Size (7 Sizes)",
                    "अक्षर का आकार (७ साइज़)"
                ),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val firstRowSizes = ShareCardFontSize.entries.take(4)
                val secondRowSizes = ShareCardFontSize.entries.drop(4)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    firstRowSizes.forEach { sizeOption ->
                        FilterChip(
                            selected = selectedFontSize == sizeOption,
                            onClick = { selectedFontSize = sizeOption },
                            label = {
                                Text(
                                    text = sizeOption.label(lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("share_font_${sizeOption.name.lowercase()}")
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    secondRowSizes.forEach { sizeOption ->
                        FilterChip(
                            selected = selectedFontSize == sizeOption,
                            onClick = { selectedFontSize = sizeOption },
                            label = {
                                Text(
                                    text = sizeOption.label(lang),
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("share_font_${sizeOption.name.lowercase()}")
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            // Primary CTA: Share as Image (PNG via FileProvider)
            Button(
                onClick = {
                    if (isWorking || isEncodingVideo) return@Button
                    isWorking = true
                    scope.launch {
                        val result = withContext(Dispatchers.IO) {
                            DailyShareCardGenerator.shareCardImage(
                                context = context,
                                entry = entry,
                                languageCode = lang,
                                format = selectedFormat,
                                theme = selectedTheme,
                                fontSize = selectedFontSize,
                                design = selectedDesign,
                                itemType = selectedItemType,
                                ayahPassageOverride = effectiveFixedPassage,
                                ayahPassageLength = selectedPassageLength,
                                reciterCreditLine = if (selectedItemType == ShareCardItemType.AYAH) activeReciter.recitationCreditLine(lang) else null,
                                duaItem = duaItem
                            )
                        }
                        isWorking = false
                        if (result.isFailure) {
                            onStatusMessage(
                                tr(
                                    lang,
                                    "ছবি শেয়ার করা যায়নি। আবার চেষ্টা করুন।",
                                    "Could not share image. Please try again."
                                )
                            )
                        } else {
                            onDismiss()
                        }
                    }
                },
                enabled = !isWorking && !isEncodingVideo,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("share_as_image_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (isWorking) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr(lang, "ছবি হিসেবে শেয়ার করুন (PNG)", "Share as Image (PNG)"),
                    fontWeight = FontWeight.Bold
                )
            }

            // Feature 2 (v1.16): Per-Platform Social Image Share Buttons (WhatsApp, Facebook, Messenger, Instagram, X, Telegram)
            // Note: YouTube is NEVER shown for images (Ayah video only).
            val imagePlatforms = remember(selectedItemType) {
                SocialSharePlatform.availableFor(isVideo = false, itemType = selectedItemType)
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("social_image_share_grid"),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = tr(
                        lang,
                        "সোশ্যাল মিডিয়ায় শেয়ার করুন (শিরোনাম, হ্যাশট্যাগ ও বিবরণসহ)",
                        "Share to Social Media (Title, Hashtags & Description)",
                        "सोशल मीडिया पर शेयर करें (शीर्षक, हैशटैग और विवरण सहित)"
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                imagePlatforms.chunked(3).forEach { rowPlatforms ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowPlatforms.forEach { platform ->
                            OutlinedButton(
                                onClick = {
                                    if (isWorking || isEncodingVideo) return@OutlinedButton
                                    isWorking = true
                                    scope.launch {
                                        val outcome = withContext(Dispatchers.IO) {
                                            DailyShareCardGenerator.shareImageToSocialPlatform(
                                                context = context,
                                                platform = platform,
                                                entry = entry,
                                                languageCode = lang,
                                                format = selectedFormat,
                                                theme = selectedTheme,
                                                fontSize = selectedFontSize,
                                                design = selectedDesign,
                                                itemType = selectedItemType,
                                                ayahPassageOverride = effectiveFixedPassage,
                                                ayahPassageLength = selectedPassageLength,
                                                reciterCreditLine = if (selectedItemType == ShareCardItemType.AYAH) {
                                                    activeReciter.recitationCreditLine(lang)
                                                } else {
                                                    null
                                                },
                                                duaItem = duaItem
                                            )
                                        }
                                        isWorking = false
                                        when (outcome) {
                                            is SocialShareOutcome.Launched -> onDismiss()
                                            is SocialShareOutcome.NotInstalledFallbackOpened -> {
                                                onStatusMessage(outcome.message)
                                            }
                                            is SocialShareOutcome.Failed -> {
                                                onStatusMessage(outcome.message)
                                            }
                                        }
                                    }
                                },
                                enabled = !isWorking && !isEncodingVideo,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.2.dp, Color(platform.badgeColorArgb).copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("social_image_share_${platform.id}")
                            ) {
                                Text(
                                    text = platform.label(lang),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Helpful tip for Facebook Story Music Sticker + Profile Picture image-only rule
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = tr(
                            lang,
                            "টিপস: ছবি শেয়ার করার পর Facebook/Instagram Story-তে Music sticker দিয়ে গান যোগ করতে পারবেন। কিছু অ্যাপ ক্যাপশন ছোট বা পরিবর্তন করতে পারে।",
                            "Tip: Images cannot carry music on Facebook/Instagram Story (add music via Story stickers). Some apps may shorten or reformat captions."
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = tr(
                            lang,
                            "প্রোফাইল ছবির জন্য শুধু ছবি (PNG) শেয়ার করা যায়, ভিডিও নয়।",
                            "Note: Only PNG images can be used for profile pictures, not videos."
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Direct App Image Share Targets (ONLY shown for installed apps on this device)
            if (installedTargets.isNotEmpty()) {
                Text(
                    text = tr(lang, "সরাসরি স্টোরি ও পোস্ট শর্টকাট", "Direct Story & Post Shortcuts"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("direct_share_targets_row"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(installedTargets, key = { it.name }) { target ->
                        DirectShareTargetChip(
                            target = target,
                            languageCode = lang,
                            enabled = !isWorking && !isEncodingVideo,
                            onClick = {
                                if (isWorking || isEncodingVideo) return@DirectShareTargetChip
                                isWorking = true
                                scope.launch {
                                    val result = withContext(Dispatchers.IO) {
                                        DailyShareCardGenerator.shareCardToDirectTarget(
                                            context = context,
                                            target = target,
                                            entry = entry,
                                            languageCode = lang,
                                            format = selectedFormat,
                                            theme = selectedTheme,
                                            fontSize = selectedFontSize,
                                            design = selectedDesign,
                                            itemType = selectedItemType,
                                            ayahPassageOverride = effectiveFixedPassage,
                                            ayahPassageLength = selectedPassageLength,
                                            reciterCreditLine = if (selectedItemType == ShareCardItemType.AYAH) {
                                                activeReciter.recitationCreditLine(lang)
                                            } else {
                                                null
                                            },
                                            duaItem = duaItem
                                        )
                                    }
                                    isWorking = false
                                    if (result.isFailure) {
                                        onStatusMessage(
                                            tr(
                                                lang,
                                                "${target.label(lang)}-এ শেয়ার করা যায়নি",
                                                "Could not open ${target.label(lang)}",
                                                "${target.label(lang)} में शेयर नहीं किया जा सका"
                                            )
                                        )
                                    } else {
                                        onDismiss()
                                    }
                                }
                            }
                        )
                    }
                }
            }

            // Save PNG to Gallery + Share Text + Copy
            OutlinedButton(
                onClick = {
                    if (isWorking || isEncodingVideo) return@OutlinedButton
                    isWorking = true
                    scope.launch {
                        val result = withContext(Dispatchers.IO) {
                            val bmp = previewBitmap ?: DailyShareCardGenerator.renderDailyCard(
                                context = context,
                                entry = entry,
                                languageCode = lang,
                                format = selectedFormat,
                                theme = selectedTheme,
                                fontSize = selectedFontSize,
                                design = selectedDesign,
                                itemType = selectedItemType,
                                allowTallerCard = true,
                                ayahPassageOverride = effectiveFixedPassage,
                                ayahPassageLength = selectedPassageLength,
                                duaItem = duaItem
                            ).bitmap
                            DailyShareCardGenerator.saveCardPngToGallery(
                                context = context,
                                bitmap = bmp,
                                dateKey = entry.dateKey,
                                format = selectedFormat,
                                itemType = selectedItemType
                            )
                        }
                        isWorking = false
                        if (result.isSuccess) {
                            onStatusMessage(
                                tr(
                                    lang,
                                    "কার্ডটি গ্যালারিতে (Pictures/NurBangla) সেভ হয়েছে",
                                    "Card saved to Gallery (Pictures/NurBangla)"
                                )
                            )
                        } else {
                            onStatusMessage(
                                tr(
                                    lang,
                                    "গ্যালারিতে সেভ করা যায়নি। আবার চেষ্টা করুন।",
                                    "Could not save PNG to Gallery. Please try again."
                                )
                            )
                        }
                    }
                },
                enabled = !isWorking && !isEncodingVideo,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_png_gallery_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr(lang, "গ্যালারিতে সেভ করুন (PNG)", "Save PNG to Gallery"),
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val result = DailyShareCardGenerator.sharePlainText(
                            context = context,
                            entry = entry,
                            languageCode = lang,
                            itemType = selectedItemType,
                            ayahPassageOverride = effectiveFixedPassage,
                            ayahPassageLength = selectedPassageLength,
                            reciterCreditLine = if (selectedItemType == ShareCardItemType.AYAH) {
                                activeReciter.recitationCreditLine(lang)
                            } else {
                                null
                            },
                            duaItem = duaItem
                        )
                        if (result.isFailure) {
                            onStatusMessage(
                                tr(lang, "শেয়ার অ্যাপ পাওয়া যায়নি", "No share app available")
                            )
                        } else {
                            onDismiss()
                        }
                    },
                    enabled = !isWorking && !isEncodingVideo,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("share_as_text_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.TextFields, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr(lang, "টেক্সট শেয়ার", "Share as Text"))
                }

                TextButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        clipboard?.setPrimaryClip(
                            ClipData.newPlainText(
                                "Nur Bangla ${selectedItemType.labelEn}",
                                entry.formatShareText(
                                    itemType = selectedItemType,
                                    lang = lang,
                                    reciterCreditLine = if (selectedItemType == ShareCardItemType.AYAH) {
                                        activeReciter.recitationCreditLine(lang)
                                    } else {
                                        null
                                    },
                                    ayahPassageOverride = effectiveFixedPassage,
                                    ayahPassageLength = selectedPassageLength,
                                    duaItem = duaItem
                                )
                            )
                        )
                        onStatusMessage(tr(lang, "সম্পূর্ণ লেখা কপি করা হয়েছে", "Full text copied"))
                    },
                    modifier = Modifier.testTag("share_copy_full_text_button")
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(tr(lang, "কপি", "Copy"))
                }
            }

            // Feature 8 (v1.18): Ready-to-Post Per-Platform Caption Copy Selector
            var selectedCaptionPlatform by remember { mutableStateOf(ShareCaptionFormat.FACEBOOK_POST) }
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("share_platform_caption_bar")
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = tr(
                            lang,
                            "প্ল্যাটফর্ম অনুযায়ী রেডি-টু-পোস্ট লেখা কপি করুন",
                            "Copy ready-to-post text by platform",
                            "प्लेटफ़ॉर्म के अनुसार रेडी-टू-पोस्ट टेक्स्ट कॉपी करें"
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(ShareCaptionFormat.entries, key = { it.name }) { fmt ->
                            FilterChip(
                                selected = selectedCaptionPlatform == fmt,
                                onClick = { selectedCaptionPlatform = fmt },
                                label = {
                                    Text(
                                        text = fmt.label(lang),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                modifier = Modifier.testTag("share_caption_chip_${fmt.name.lowercase()}")
                            )
                        }
                    }
                    FilledTonalButton(
                        onClick = {
                            val formattedCaption = entry.formatPlatformShareText(
                                platform = selectedCaptionPlatform,
                                itemType = selectedItemType,
                                lang = lang,
                                reciterCreditLine = if (selectedItemType == ShareCardItemType.AYAH) {
                                    activeReciter.recitationCreditLine(lang)
                                } else {
                                    null
                                },
                                ayahPassageOverride = effectiveFixedPassage,
                                ayahPassageLength = selectedPassageLength,
                                duaItem = duaItem
                            )
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            clipboard?.setPrimaryClip(
                                ClipData.newPlainText("Nur Bangla ${selectedCaptionPlatform.labelEn}", formattedCaption)
                            )
                            onStatusMessage(
                                tr(
                                    lang,
                                    "${selectedCaptionPlatform.label(lang)} লেখা কপি হয়েছে — সরাসরি পেস্ট করুন",
                                    "${selectedCaptionPlatform.label(lang)} text copied — ready to paste",
                                    "${selectedCaptionPlatform.label(lang)} टेक्स्ट कॉपी हो गया — सीधे पेस्ट करें"
                                )
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("share_copy_platform_caption_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tr(
                                lang,
                                "কপি করুন (${selectedCaptionPlatform.label(lang)})",
                                "Copy text (${selectedCaptionPlatform.label(lang)})",
                                "कॉपी करें (${selectedCaptionPlatform.label(lang)})"
                            ),
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            // VIDEO SHARE WITH BACKGROUND MUSIC (15 / 30 / 60 sec MP4, Default 30s)
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("share_video_section")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Videocam,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                text = tr(
                                    lang,
                                    "ভিডিও হিসেবে শেয়ার করুন (মিউজিক সহ)",
                                    "Share as Video (with Music)"
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            val volStr = BanglaUtils.formatNumber(selectedVolumePercent, lang)
                            Text(
                                text = tr(
                                    lang,
                                    "১০৮০×১৯২০ ভার্টিক্যাল MP4 • হালকা জুম • ভলিউম $volStr%",
                                    "1080×1920 vertical MP4 • subtle zoom • volume $volStr%",
                                    "१०८०×१९२० वर्टिकल MP4 • हल्का ज़ूम • वॉल्यूम $volStr%"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Duration Picker (15s / 30s / 60s)
                    Text(
                        text = tr(lang, "ভিডিওর সময়কাল", "Video Duration"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ShareVideoDuration.entries.forEach { dur ->
                            FilterChip(
                                selected = selectedVideoDuration == dur,
                                onClick = { selectedVideoDuration = dur },
                                enabled = !isEncodingVideo,
                                label = {
                                    Text(
                                        text = dur.label(lang),
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("video_duration_${dur.seconds}s")
                            )
                        }
                    }

                    // Ayah video recitation note / Dua music-only note
                    if (selectedItemType == ShareCardItemType.AYAH) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ayah_video_recitation_badge")
                        ) {
                            Text(
                                text = tr(
                                    lang,
                                    "আয়াত ভিডিও কমপক্ষে ~৩০ সেকেন্ড • তেলাওয়াত: ${activeReciter.displayName(lang)} (EveryAyah.com) • বড় লেখা অডিওর সাথে উপরে স্ক্রল করবে • হালকা মিউজিক (~১০%)",
                                    "Ayah video is min ~30s • Recitation: ${activeReciter.displayName(lang)} (EveryAyah.com) • large text scrolls upward in sync • soft music (~10%)",
                                    "आयत वीडियो न्यूनतम ~३० सेकंड • तिलावत: ${activeReciter.displayName(lang)} (EveryAyah.com) • बड़ा पाठ ऑडियो के साथ ऊपर स्क्रॉल होगा • हल्का संगीत (~१०%)"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    } else if (selectedItemType == ShareCardItemType.DUA) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dua_video_music_note")
                        ) {
                            Text(
                                text = duaVideoMusicOnlyNote(lang),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }

                    // Music Picker (5 royalty-free tracks with per-track Play/Pause audition + No Music)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tr(lang, "ব্যাকগ্রাউন্ড মিউজিক", "Background Music"),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = tr(
                                lang,
                                "রয়্যালটি-ফ্রি • VibeWave ও Mixkit",
                                "Royalty-free • VibeWave & Mixkit",
                                "रॉयल्टी-फ़्री • VibeWave व Mixkit"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ShareVideoMusic.entries.forEach { music ->
                            val isSelected = selectedVideoMusic == music
                            val isPlayingThisTrack = auditioningMusic == music
                            Surface(
                                onClick = {
                                    // Tapping row/name selects this track and stops any audition playback
                                    auditioningMusic = null
                                    selectedVideoMusic = music
                                },
                                enabled = !isEncodingVideo,
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("video_music_${music.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(
                                        start = 12.dp,
                                        end = if (music.rawResId != null) 4.dp else 12.dp,
                                        top = if (music.rawResId != null) 4.dp else 10.dp,
                                        bottom = if (music.rawResId != null) 4.dp else 10.dp
                                    ),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MusicNote,
                                        contentDescription = null,
                                        tint = if (isSelected || isPlayingThisTrack) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = music.label(lang),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (music.rawResId != null) {
                                        IconButton(
                                            onClick = {
                                                // Audition ONLY — never changes selectedVideoMusic
                                                auditioningMusic = if (isPlayingThisTrack) null else music
                                            },
                                            enabled = !isEncodingVideo,
                                            modifier = Modifier
                                                .size(48.dp)
                                                .minimumInteractiveComponentSize()
                                                .testTag("video_music_play_${music.name.lowercase()}")
                                        ) {
                                            Icon(
                                                imageVector = if (isPlayingThisTrack) {
                                                    Icons.Default.Pause
                                                } else {
                                                    Icons.Default.PlayArrow
                                                },
                                                contentDescription = if (isPlayingThisTrack) {
                                                    tr(
                                                        lang,
                                                        "${music.label(lang)} থামান",
                                                        "Pause ${music.label(lang)}",
                                                        "${music.label(lang)} रोकें"
                                                    )
                                                } else {
                                                    tr(
                                                        lang,
                                                        "${music.label(lang)} শুনুন",
                                                        "Play ${music.label(lang)}",
                                                        "${music.label(lang)} चलाएं"
                                                    )
                                                },
                                                tint = if (isPlayingThisTrack) {
                                                    MaterialTheme.colorScheme.primary
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Music Volume Selector (10% / 20% / 30% / 40%, Default 30%)
                    if (selectedVideoMusic.rawResId != null || auditioningMusic != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = tr(lang, "মিউজিক ভলিউম", "Music Volume"),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = tr(
                                    lang,
                                    "${BanglaUtils.toBanglaNumber(selectedVolumePercent)}% (ডিফল্ট ৩০%)",
                                    "$selectedVolumePercent% (Default 30%)",
                                    "${BanglaUtils.toHindiNumber(selectedVolumePercent)}% (डिफ़ॉल्ट ३०%)"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("video_volume_selector_row"),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ShareCardVideoGenerator.VOLUME_OPTIONS_PERCENT.forEach { vol ->
                                FilterChip(
                                    selected = selectedVolumePercent == vol,
                                    onClick = { selectedVolumePercent = vol },
                                    enabled = !isEncodingVideo,
                                    label = {
                                        Text(
                                            text = "${BanglaUtils.formatNumber(vol, lang)}%",
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("video_volume_${vol}")
                                )
                            }
                        }
                    }

                    // Upfront 60-second maximum video length notice (Feature 3)
                    if (videoDurationCheck.exceedsLimit) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("video_duration_limit_notice")
                        ) {
                            Text(
                                text = ShareCardVideoGenerator.maxDurationExceededMessage(
                                    lang = lang,
                                    estimatedSeconds = videoDurationCheck.estimatedSeconds
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }

                    // Preview Video (real full-screen screen) and Direct Share Video stacked vertically at full width
                    // so full Bangla / English / Hindi labels display cleanly with zero truncation.
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = {
                                auditioningMusic = null
                                val req = VideoPreviewRequest(
                                    entry = entry,
                                    itemType = selectedItemType,
                                    duaItem = duaItem,
                                    fixedAyahPassage = effectiveFixedPassage,
                                    passageLength = selectedPassageLength,
                                    theme = selectedTheme,
                                    design = selectedDesign,
                                    fontSize = selectedFontSize,
                                    reciter = activeReciter,
                                    duration = selectedVideoDuration,
                                    music = selectedVideoMusic,
                                    volumePercent = selectedVolumePercent,
                                    playbackSpeed = AudioPlaybackSpeed.fromRate(selectedPlaybackSpeedRate),
                                    playbackSpeedRate = selectedPlaybackSpeedRate,
                                    languageCode = lang
                                )
                                onDismiss()
                                onOpenVideoPreview(req)
                            },
                            enabled = !isWorking && !isEncodingVideo,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("video_preview_toggle_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = tr(lang, "প্রিভিউ দেখুন", "Preview Video", "प्रीव्यू देखें"),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        Button(
                            onClick = {
                                generateAndHandleVideo(destination = null, saveOnly = false)
                            },
                            enabled = !isWorking && !isEncodingVideo,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("share_video_direct_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = tr(lang, "ভিডিও শেয়ার", "Share Video", "वीडियो शेयर"),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    if (isEncodingVideo) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            LinearProgressIndicator(
                                progress = { videoProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                            val pct = (videoProgress * 100).toInt()
                            Text(
                                text = videoStatusText ?: tr(
                                    lang,
                                    "MP4 ভিডিও তৈরি হচ্ছে... ${BanglaUtils.toBanglaNumber(pct)}%",
                                    "Encoding MP4 video... $pct%",
                                    "MP4 वीडियो बन रहा है... ${BanglaUtils.toHindiNumber(pct)}%"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Feature 2 (v1.16): Per-Platform Video Share Buttons
                    // Includes WhatsApp, Facebook, Messenger, Instagram, X, Telegram + YouTube (Ayah video ONLY)
                    val videoPlatforms = remember(selectedItemType) {
                        SocialSharePlatform.availableFor(isVideo = true, itemType = selectedItemType)
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("social_video_share_grid"),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = tr(
                                lang,
                                "সোশ্যাল মিডিয়ায় ভিডিও শেয়ার করুন",
                                "Share Video to Social Media",
                                "सोशल मीडिया पर वीडियो शेयर करें"
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        videoPlatforms.chunked(3).forEach { rowPlatforms ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowPlatforms.forEach { platform ->
                                    OutlinedButton(
                                        onClick = {
                                            generateAndHandleVideo(
                                                destination = null,
                                                saveOnly = false,
                                                socialPlatform = platform
                                            )
                                        },
                                        enabled = !isWorking && !isEncodingVideo,
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.2.dp, Color(platform.badgeColorArgb).copy(alpha = 0.55f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("social_video_share_${platform.id}")
                                    ) {
                                        Text(
                                            text = platform.label(lang),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = tr(
                                lang,
                                "YouTube নোট: YouTube আপলোড স্ক্রিনে ভিডিও সংযুক্ত হবে; YouTube অন্য অ্যাপ থেকে স্বয়ংক্রিয়ভাবে Title/Description পূরণ করতে দেয় না, তাই শিরোনাম ও বিবরণ কপি করা হবে — সেখানে পেস্ট করে দিন।",
                                "YouTube note: Opens YouTube upload with the video attached. YouTube does not allow apps to auto-fill Title/Description, so we copy them to your clipboard to paste there.",
                                "YouTube नोट: वीडियो के साथ YouTube अपलोड स्क्रीन खुलेगी। YouTube शीर्षक/विवरण ऑटो-फ़िल नहीं करने देता, इसलिए वे क्लिपबोर्ड पर कॉपी हो जाएँगे — वहाँ पेस्ट कर दें।"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { generateAndHandleVideo(destination = null, saveOnly = false) },
                                enabled = !isWorking && !isEncodingVideo,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("share_video_generic_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = tr(lang, "অন্যান্য অ্যাপে শেয়ার", "More Apps (Share)", "अन्य ऐप में शेयर"),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            OutlinedButton(
                                onClick = { generateAndHandleVideo(destination = null, saveOnly = true) },
                                enabled = !isWorking && !isEncodingVideo,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("save_video_mp4_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Download,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = tr(lang, "ভিডিও সেভ করুন", "Save Video", "वीडियो सेव करें"),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Story/Reels Direct Shortcuts (FB Story, IG Story/Reels)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                VideoShareDestination.FACEBOOK_STORY,
                                VideoShareDestination.INSTAGRAM_STORY_REELS
                            ).forEach { dest ->
                                OutlinedButton(
                                    onClick = { generateAndHandleVideo(destination = dest, saveOnly = false) },
                                    enabled = !isWorking && !isEncodingVideo,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("share_video_${dest.name.lowercase()}")
                                ) {
                                    Text(
                                        text = dest.label(lang),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // HONEST FACEBOOK ACCOUNT SWITCH HELPER
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("facebook_account_helper_section")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = tr(lang, "ফেসবুক অ্যাকাউন্ট বদলান", "Switch Facebook Account"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = tr(
                            lang,
                            "Android ও Facebook অ্যাপের নিয়ম অনুযায়ী Nur Bangla থেকে অন্য Facebook অ্যাকাউন্ট বেছে নেওয়া যায় না — শেয়ার সবসময় Facebook অ্যাপে বর্তমানে লগ-ইন থাকা অ্যাকাউন্ট থেকে যায়।\n\nঅন্য অ্যাকাউন্টে শেয়ার করতে: Facebook অ্যাপ > Menu > আপনার নাম > অন্য অ্যাকাউন্টে Switch করুন > Nur Bangla-তে ফিরে আবার Share চাপুন — এবার নতুন অ্যাকাউন্ট থেকে যাবে।",
                            "By Facebook & Android security rules, third-party apps cannot switch your Facebook account directly — shares always open in the currently active Facebook account.\n\nTo post from another account: Open Facebook app > Menu > Your Name > Switch account > return to Nur Bangla and tap Share again."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = {
                            val opened = DailyShareCardGenerator.openFacebookAppToSwitchAccount(context)
                            if (!opened) {
                                onStatusMessage(
                                    tr(lang, "Facebook অ্যাপ বা ব্রাউজার খোলা যায়নি", "Could not open Facebook")
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("open_facebook_switch_account_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tr(
                                lang,
                                "Facebook অ্যাপে অ্যাকাউন্ট বদলান",
                                "Open Facebook App to Switch Account"
                            ),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    FilledTonalButton(
                        onClick = {
                            if (isWorking || isEncodingVideo) return@FilledTonalButton
                            isWorking = true
                            scope.launch {
                                val res = withContext(Dispatchers.IO) {
                                    val bmp = previewBitmap ?: DailyShareCardGenerator.renderDailyCard(
                                        context = context,
                                        entry = entry,
                                        languageCode = lang,
                                        format = selectedFormat,
                                        theme = selectedTheme,
                                        fontSize = selectedFontSize,
                                        design = selectedDesign,
                                        itemType = selectedItemType,
                                        allowTallerCard = true,
                                        ayahPassageOverride = effectiveFixedPassage,
                                        ayahPassageLength = selectedPassageLength,
                                        duaItem = duaItem
                                    ).bitmap
                                    DailyShareCardGenerator.saveCardAndCopyCaption(
                                        context = context,
                                        bitmap = bmp,
                                        entry = entry,
                                        languageCode = lang,
                                        format = selectedFormat,
                                        itemType = selectedItemType,
                                        ayahPassageOverride = effectiveFixedPassage,
                                        ayahPassageLength = selectedPassageLength,
                                        reciterCreditLine = if (selectedItemType == ShareCardItemType.AYAH) {
                                            activeReciter.recitationCreditLine(lang)
                                        } else {
                                            null
                                        },
                                        duaItem = duaItem
                                    )
                                }
                                isWorking = false
                                if (res.isSuccess) {
                                    onStatusMessage(
                                        tr(
                                            lang,
                                            "ছবি গ্যালারিতে সেভ ও সম্পূর্ণ লেখা কপি হয়েছে — যেকোনো অ্যাকাউন্ট বা পেজ থেকে পোস্ট করুন",
                                            "Image saved to Gallery & full caption copied — paste in any Facebook account or page"
                                        )
                                    )
                                } else {
                                    onStatusMessage(
                                        tr(
                                            lang,
                                            "ছবি সেভ করা যায়নি, তবে লেখা কপি হয়েছে",
                                            "Could not save image, but caption was copied"
                                        )
                                    )
                                }
                            }
                        },
                        enabled = !isWorking && !isEncodingVideo,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_image_copy_caption_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tr(lang, "ছবি সেভ + লেখা কপি", "Save Image + Copy Caption"),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // APP DOWNLOAD LINK ROW (Tap opens in browser, Long-Press copies — NO QR code)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .combinedClickable(
                        onClick = {
                            val opened = AppLinks.openDownloadPage(context)
                            if (!opened) {
                                onStatusMessage(
                                    tr(lang, "ব্রাউজার খোলা যায়নি", "Could not open browser")
                                )
                            }
                        },
                        onLongClick = {
                            AppLinks.copyDownloadLink(context, showToast = true, lang = lang)
                        }
                    )
                    .testTag("share_app_download_link_row")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Link,
                        contentDescription = tr(lang, "অ্যাপ ডাউনলোড লিংক", "App download link"),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = tr(
                                lang,
                                "অ্যাপ লিংক — একবার চাপলে খুলবে, চেপে ধরে রাখলে কপি হবে",
                                "App link — tap to open, long-press to copy"
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = AppLinks.APP_DOWNLOAD_URL,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DesignThumbnailTile(
    design: ShareCardDesign,
    thumbnail: Bitmap?,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        },
        border = BorderStroke(
            width = if (isSelected) 2.5.dp else 1.dp,
            color = if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        modifier = Modifier
            .width(104.dp)
            .testTag("share_design_${design.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (thumbnail != null) {
                    Image(
                        bitmap = thumbnail.asImageBitmap(),
                        contentDescription = label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                }
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .size(18.dp)
                            .background(Color.White, CircleShape)
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.height(30.dp)
            )
        }
    }
}



@Composable
private fun DirectShareTargetChip(
    target: DirectShareTarget,
    languageCode: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        color = Color(target.badgeColorArgb).copy(alpha = 0.14f),
        border = BorderStroke(1.dp, Color(target.badgeColorArgb).copy(alpha = 0.45f)),
        modifier = Modifier.testTag("direct_share_${target.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(Color(target.badgeColorArgb))
            )
            Icon(
                imageVector = Icons.Default.Share,
                contentDescription = null,
                tint = Color(target.badgeColorArgb),
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = target.label(languageCode),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
