package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaPlayer
import android.view.Gravity
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import android.os.Build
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
import com.example.util.VideoShareDestination
import com.example.util.tr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Interactive Share Card Customizer & Direct Image/Video Share Sheet (v1.13):
 * - Single-item share rule: Hadith OR full contiguous Ayah passage (never both)
 * - 3 separate pickers: Card Design (30), Theme (12), Format (Story 9:16 & Post 1:1)
 * - 5 font sizes (Small..XXL) & DataStore persistence for selected Design
 * - Live PNG card preview + full-screen animated Ken Burns preview with VibeWave music
 *   (and real EveryAyah Tajweed recitation + soft ~10% music for Ayah videos!)
 * - Image share (PNG), installed direct share targets, Save PNG, Share Text, Copy
 * - Video share (15 / 30 / 60s H.264 1080x1920 MP4, auto-extended up to 90s for full recitation)
 * - Honest Facebook Account Switch helper + App download link row (NO QR code)
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun DailyShareSheet(
    entry: DailyInspirationEntry,
    languageCode: String = LocalAppLanguage.current,
    initialItemType: ShareCardItemType = ShareCardItemType.HADITH,
    initialDesignId: String = ShareCardDesign.DEFAULT.name,
    initialAyahPassageLengthId: String = AyahPassageLength.DEFAULT.id,
    initialPlaybackSpeed: AudioPlaybackSpeed = AudioPlaybackSpeed.DEFAULT,
    quranReciterId: String = QuranReciter.ALAFASY.id,
    onDesignSelected: (ShareCardDesign) -> Unit = {},
    onAyahPassageLengthSelected: (AyahPassageLength) -> Unit = {},
    onPlaybackSpeedSelected: (AudioPlaybackSpeed) -> Unit = {},
    onStatusMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val lang = languageCode
    val activeReciter = remember(quranReciterId) { QuranReciter.fromId(quranReciterId) }

    var selectedItemType by remember(initialItemType) { mutableStateOf(initialItemType) }
    var selectedDesign by remember(initialDesignId) {
        mutableStateOf(ShareCardDesign.fromId(initialDesignId))
    }
    var selectedPassageLength by remember(initialAyahPassageLengthId) {
        mutableStateOf(AyahPassageLength.fromId(initialAyahPassageLengthId))
    }
    var selectedPlaybackSpeed by remember(initialPlaybackSpeed) {
        mutableStateOf(initialPlaybackSpeed)
    }
    var selectedFormat by remember { mutableStateOf(ShareCardFormat.STORY) }
    var selectedTheme by remember { mutableStateOf(ShareCardTheme.DARK_MOSQUE) }
    var selectedFontSize by remember { mutableStateOf(ShareCardFontSize.DEFAULT) }
    var selectedVideoDuration by remember { mutableStateOf(ShareVideoDuration.SEC_30) }
    var selectedVideoMusic by remember { mutableStateOf(ShareVideoMusic.DEFAULT) }
    var selectedVolumePercent by remember { mutableIntStateOf(ShareCardVideoGenerator.DEFAULT_VOLUME_PERCENT) }

    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var fullScreenStoryBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var designThumbnails by remember { mutableStateOf<Map<ShareCardDesign, Bitmap>>(emptyMap()) }
    var isWorking by remember { mutableStateOf(false) }
    var isEncodingVideo by remember { mutableStateOf(false) }
    var videoProgress by remember { mutableFloatStateOf(0f) }
    var videoStatusText by remember { mutableStateOf<String?>(null) }
    var showFullScreenPreview by remember { mutableStateOf(false) }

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

    // Re-render live single-item card preview whenever item, passage length, entry, language, design, format, theme, or font size changes
    LaunchedEffect(
        entry.dateKey,
        entry.slot,
        lang,
        selectedItemType,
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
                ayahPassageLength = selectedPassageLength
            ).bitmap
        }
    }

    // Render crisp 1080x1920 vertical story bitmap when Full-Screen Video Preview opens (fixed 9:16 for video)
    LaunchedEffect(
        showFullScreenPreview,
        entry.dateKey,
        entry.slot,
        lang,
        selectedItemType,
        selectedPassageLength,
        selectedDesign,
        selectedTheme,
        selectedFontSize,
        activeReciter
    ) {
        if (showFullScreenPreview) {
            val previewCredit = if (selectedItemType == ShareCardItemType.AYAH) {
                activeReciter.recitationCreditLine(lang)
            } else {
                null
            }
            fullScreenStoryBitmap = withContext(Dispatchers.Default) {
                DailyShareCardGenerator.renderDailyCard(
                    context = context,
                    entry = entry,
                    languageCode = lang,
                    format = ShareCardFormat.STORY,
                    theme = selectedTheme,
                    fontSize = selectedFontSize,
                    design = selectedDesign,
                    itemType = selectedItemType,
                    allowTallerCard = false,
                    reciterCreditLine = previewCredit,
                    ayahPassageLength = selectedPassageLength
                ).bitmap
            }
        }
    }

    fun generateAndHandleVideo(
        destination: VideoShareDestination?,
        saveOnly: Boolean,
        socialPlatform: SocialSharePlatform? = null
    ) {
        if (isWorking || isEncodingVideo) return
        auditioningMusic = null
        showFullScreenPreview = false
        isEncodingVideo = true
        videoProgress = 0.04f
        videoStatusText = null
        val itemTypeSnapshot = selectedItemType
        val passageLengthSnapshot = selectedPassageLength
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

            if (itemTypeSnapshot == ShareCardItemType.AYAH) {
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
                        passageLength = passageLengthSnapshot
                    )
                }
                when (bundleResult) {
                    is RecitationVideoBundleResult.Success -> {
                        resolvedAyahPassage = bundleResult.passage
                        recitationFiles = bundleResult.files
                        estimatedAyahDurationsMs = bundleResult.ayahDurationsMs
                        reciterCreditForVideo = reciterSnapshot.recitationCreditLine(lang)
                    }
                    is RecitationVideoBundleResult.Failure -> {
                        resolvedAyahPassage = bundleResult.fallbackPassage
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
            } else {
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
                    ayahPassageLength = passageLengthSnapshot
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
                    passageLength = passageLengthSnapshot,
                    scrollingRendererFactory = scrollingFactory,
                    onDurationResolved = { sec -> resolvedDurationSeconds = sec },
                    onProgress = { p -> videoProgress = (0.10f + p * 0.90f).coerceIn(0.10f, 1f) }
                )
            }
            if (result.isFailure) {
                isEncodingVideo = false
                videoProgress = 0f
                videoStatusText = null
                onStatusMessage(
                    tr(
                        lang,
                        "ভিডিও তৈরি করা যায়নি। আবার চেষ্টা করুন।",
                        "Could not generate MP4 video. Please try again."
                    )
                )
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
                        ayahPassageLength = passageLengthSnapshot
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
                    ayahPassageLength = passageLengthSnapshot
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
                    ayahPassageOverride = resolvedAyahPassage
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
            showFullScreenPreview = false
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
                },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = tr(
                    lang,
                    "এক পোস্টে শুধু একটি (হাদিস বা আয়াত) — বড় ও স্পষ্ট লেখা, ৪০টি ডিজাইন, ১২টি থিম, ছবি বা মিউজিকসহ ভিডিও",
                    "One item per post (Hadith or Ayah) — large readable text, 40 designs, 12 themes, PNG or MP4 video with music",
                    "एक पोस्ट में केवल एक (हदीस या आयत) — बड़ा व स्पष्ट पाठ, ४० डिज़ाइन, १२ थीम, PNG या संगीत सहित MP4 वीडियो"
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Single-Item Selector: Share Hadith OR Share Ayah (never both in one card/post)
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
                ShareCardItemType.entries.forEach { itemType ->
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

            // Feature 1 (v1.16): Ayah Passage Length Control (ONLY for Ayah share, never for Hadith)
            if (selectedItemType == ShareCardItemType.AYAH) {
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
                    showFullScreenPreview = false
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
                                ayahPassageLength = selectedPassageLength,
                                reciterCreditLine = if (selectedItemType == ShareCardItemType.AYAH) activeReciter.recitationCreditLine(lang) else null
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
                                    showFullScreenPreview = false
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
                                                ayahPassageLength = selectedPassageLength,
                                                reciterCreditLine = if (selectedItemType == ShareCardItemType.AYAH) {
                                                    activeReciter.recitationCreditLine(lang)
                                                } else {
                                                    null
                                                }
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
                                showFullScreenPreview = false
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
                                            ayahPassageLength = selectedPassageLength,
                                            reciterCreditLine = if (selectedItemType == ShareCardItemType.AYAH) {
                                                activeReciter.recitationCreditLine(lang)
                                            } else {
                                                null
                                            }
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
                                ayahPassageLength = selectedPassageLength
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
                            ayahPassageLength = selectedPassageLength,
                            reciterCreditLine = if (selectedItemType == ShareCardItemType.AYAH) {
                                activeReciter.recitationCreditLine(lang)
                            } else {
                                null
                            }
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
                                    ayahPassageLength = selectedPassageLength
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
                                ayahPassageLength = selectedPassageLength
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

                    // Ayah video recitation note (only for Ayah shares)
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

                    // Full-Screen Video + Music Preview Popup Button
                    FilledTonalButton(
                        onClick = {
                            auditioningMusic = null
                            showFullScreenPreview = true
                        },
                        enabled = !isEncodingVideo,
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
                            text = tr(lang, "প্রিভিউ দেখুন", "Preview Video"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            textAlign = TextAlign.Center
                        )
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
                                        ayahPassageLength = selectedPassageLength
                                    ).bitmap
                                    DailyShareCardGenerator.saveCardAndCopyCaption(
                                        context = context,
                                        bitmap = bmp,
                                        entry = entry,
                                        languageCode = lang,
                                        format = selectedFormat,
                                        itemType = selectedItemType,
                                        ayahPassageLength = selectedPassageLength,
                                        reciterCreditLine = if (selectedItemType == ShareCardItemType.AYAH) {
                                            activeReciter.recitationCreditLine(lang)
                                        } else {
                                            null
                                        }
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

    if (showFullScreenPreview) {
        FullScreenVideoPreviewDialog(
            bitmap = fullScreenStoryBitmap ?: previewBitmap,
            entry = entry,
            itemType = selectedItemType,
            passageLength = selectedPassageLength,
            theme = selectedTheme,
            design = selectedDesign,
            fontSize = selectedFontSize,
            reciter = activeReciter,
            duration = selectedVideoDuration,
            music = selectedVideoMusic,
            volumePercent = selectedVolumePercent,
            playbackSpeed = selectedPlaybackSpeed,
            onPlaybackSpeedSelected = { speed ->
                selectedPlaybackSpeed = speed
                onPlaybackSpeedSelected(speed)
            },
            languageCode = lang,
            onStatusMessage = onStatusMessage,
            onClose = { showFullScreenPreview = false }
        )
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
internal fun FullScreenVideoPreviewDialog(
    bitmap: Bitmap?,
    entry: DailyInspirationEntry,
    itemType: ShareCardItemType,
    passageLength: AyahPassageLength,
    theme: ShareCardTheme,
    design: ShareCardDesign,
    fontSize: ShareCardFontSize,
    reciter: QuranReciter,
    duration: ShareVideoDuration,
    music: ShareVideoMusic,
    volumePercent: Int,
    playbackSpeed: AudioPlaybackSpeed,
    onPlaybackSpeedSelected: (AudioPlaybackSpeed) -> Unit,
    languageCode: String,
    onStatusMessage: (String) -> Unit = {},
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var recitationFiles by remember(entry.dateKey, entry.slot, itemType, passageLength, reciter) {
        mutableStateOf<List<File>?>(null)
    }
    var resolvedPassage by remember(entry.dateKey, entry.slot, itemType, passageLength, reciter) {
        mutableStateOf<DailyAyahPassage?>(null)
    }
    var resolvedAyahDurationsMs by remember(entry.dateKey, entry.slot, itemType, passageLength, reciter) {
        mutableStateOf<List<Long>>(emptyList())
    }
    var resolvedDurationSec by remember(entry.dateKey, entry.slot, itemType, passageLength, reciter, duration) {
        mutableIntStateOf(
            ShareCardVideoGenerator.computeEffectiveVideoDurationSeconds(
                requestedSeconds = duration.seconds,
                recitationDurationSeconds = null,
                itemType = itemType,
                passageLength = passageLength
            )
        )
    }
    var recitationLoading by remember(entry.dateKey, entry.slot, itemType, passageLength, reciter) {
        mutableStateOf(true)
    }
    var recitationFailedMessage by remember(entry.dateKey, entry.slot, itemType, passageLength, reciter) {
        mutableStateOf<String?>(null)
    }

    // Fetch EveryAyah recitation bundle (Ayah) OR cached/hosted Bangla narration .opus (Hadith)
    LaunchedEffect(entry.dateKey, entry.slot, itemType, passageLength, reciter) {
        recitationLoading = true
        recitationFailedMessage = null
        if (itemType == ShareCardItemType.AYAH) {
            val bundleRes = withContext(Dispatchers.IO) {
                ShareCardVideoGenerator.fetchVideoRecitationBundle(
                    context = context,
                    startAyah = entry.ayah,
                    reciter = reciter,
                    minTargetSeconds = ShareCardVideoGenerator.MIN_AYAH_VIDEO_DURATION_SECONDS.toDouble(),
                    passageLength = passageLength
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
        } else {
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
    }

    // Build live scrolling renderer for Ayah previews (and Hadith previews when narration .opus exists)
    var scrollingRenderer by remember { mutableStateOf<AyahScrollingVideoRenderer?>(null) }
    val hasRecitation = !recitationFiles.isNullOrEmpty()

    LaunchedEffect(
        itemType,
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
        passageLength,
        theme,
        design,
        fontSize,
        reciter,
        duration,
        music,
        volumePercent,
        languageCode,
        recitationFiles
    ) {
        mutableStateOf<File?>(null)
    }

    val previewSharePlatforms = remember(itemType) {
        SocialSharePlatform.availableFor(isVideo = true, itemType = itemType)
    }

    fun sharePreviewedVideo(platform: SocialSharePlatform?) {
        if (isEncodingForShare) return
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
            val activePassage = resolvedPassage ?: if (itemType == ShareCardItemType.AYAH) {
                DailyInspirationCatalog.buildAyahPassage(entry.ayah, passageLength)
            } else {
                null
            }

            val videoFile: File = cachedPreviewMp4?.takeIf { it.exists() && it.length() > 1024L } ?: run {
                isEncodingForShare = true
                shareEncodingProgress = 0.06f
                val encodedRes = withContext(Dispatchers.Default) {
                    val storyBitmap = DailyShareCardGenerator.renderDailyCard(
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
                        ayahPassageLength = passageLength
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
                        } else {
                            null
                        }

                    ShareCardVideoGenerator.generateVideoMp4(
                        context = context,
                        cardBitmap = storyBitmap,
                        dateKey = entry.dateKey,
                        duration = duration,
                        music = effectiveMusic,
                        volumePercent = volumePercent,
                        itemType = itemType,
                        recitationFiles = activeFiles,
                        passageLength = passageLength,
                        scrollingRendererFactory = scrollingFactory,
                        onProgress = { p -> shareEncodingProgress = (0.06f + p * 0.94f).coerceIn(0.06f, 1f) }
                    )
                }
                isEncodingForShare = false
                shareEncodingProgress = 0f
                if (encodedRes.isFailure) {
                    val err = tr(
                        languageCode,
                        "ভিডিও তৈরি করা যায়নি। আবার চেষ্টা করুন।",
                        "Could not prepare MP4 video. Please try again.",
                        "MP4 वीडियो तैयार नहीं हो सका। कृपया फिर से प्रयास करें।"
                    )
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
                ayahPassageLength = passageLength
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

    Dialog(
        onDismissRequest = {
            if (showSharePicker) {
                showSharePicker = false
            } else {
                onClose()
            }
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = true,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        val dialogView = LocalView.current
        SideEffect {
            (dialogView.parent as? DialogWindowProvider)?.window?.let { dialogWindow ->
                WindowCompat.setDecorFitsSystemWindows(dialogWindow, true)
                dialogWindow.clearFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS)
                dialogWindow.setLayout(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT
                )
                dialogWindow.setGravity(Gravity.FILL)
                dialogWindow.setBackgroundDrawableResource(android.R.color.black)
                dialogWindow.setDimAmount(1f)
            }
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

        // Background music player (full chosen volume for fallback; soft ~10% underneath recitation/narration)
        DisposableEffect(music, volumePercent, hasRecitation) {
            var musicPlayer: MediaPlayer? = null
            val resId = music.rawResId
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
                        start()
                    }
                }.getOrNull()
            }
            onDispose {
                runCatching {
                    if (musicPlayer?.isPlaying == true) {
                        musicPlayer.stop()
                    }
                    musicPlayer?.release()
                }
            }
        }

        // Sequential EveryAyah recitation / Hadith narration player at FULL volume (1.0f) + live speed + clock sync
        var activeRecitationPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
        var activeAyahOffsetMs by remember { mutableLongStateOf(0L) }
        var recitationCompleted by remember { mutableStateOf(false) }

        LaunchedEffect(playbackSpeed, activeRecitationPlayer) {
            val p = activeRecitationPlayer ?: return@LaunchedEffect
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                runCatching {
                    val params = p.playbackParams
                    params.speed = playbackSpeed.rate
                    p.playbackParams = params
                }
            }
        }

        DisposableEffect(recitationFiles, resolvedAyahDurationsMs) {
            val files = recitationFiles.orEmpty()
            val durs = resolvedAyahDurationsMs
            var currentPlayer: MediaPlayer? = null
            var disposed = false
            recitationCompleted = false

            fun cumulativeOffsetBefore(index: Int): Long {
                var sum = 0L
                for (i in 0 until index) {
                    sum += durs.getOrElse(i) { 4_000L } + 260L
                }
                return sum
            }

            fun playAt(index: Int) {
                if (disposed || index !in files.indices) return
                runCatching {
                    currentPlayer?.stop()
                    currentPlayer?.release()
                }
                val file = files[index]
                activeAyahOffsetMs = cumulativeOffsetBefore(index)
                currentPlayer = runCatching {
                    MediaPlayer().apply {
                        setDataSource(file.absolutePath)
                        setVolume(1.0f, 1.0f)
                        setOnCompletionListener {
                            if (!disposed) {
                                val nextIdx = index + 1
                                if (nextIdx in files.indices) {
                                    playAt(nextIdx)
                                } else {
                                    recitationCompleted = true
                                }
                            }
                        }
                        prepare()
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            runCatching {
                                val params = playbackParams
                                params.speed = playbackSpeed.rate
                                playbackParams = params
                            }
                        }
                        if (!disposed) {
                            start()
                        }
                    }
                }.getOrNull()
                activeRecitationPlayer = currentPlayer
            }

            if (files.isNotEmpty()) {
                playAt(0)
            }

            onDispose {
                disposed = true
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

        // Live preview clock synced to real MediaPlayer position (or smooth duration clock when offline / music-only)
        val totalPreviewMs = (scrollingRenderer?.totalDurationMs ?: (resolvedDurationSec.toLong() * 1_000L))
            .coerceAtLeast(1_000L)
        var previewTimeMs by remember { mutableLongStateOf(0L) }
        LaunchedEffect(scrollingRenderer, hasRecitation, resolvedDurationSec, playbackSpeed) {
            val startFrameMs = withFrameMillis { it }
            while (true) {
                val frameNow = withFrameMillis { it }
                previewTimeMs = if (hasRecitation) {
                    val p = activeRecitationPlayer
                    if (recitationCompleted) {
                        totalPreviewMs
                    } else {
                        val pos = runCatching { p?.currentPosition?.toLong() ?: 0L }.getOrDefault(0L)
                        (activeAyahOffsetMs + pos).coerceIn(0L, totalPreviewMs)
                    }
                } else {
                    val scaledElapsed = ((frameNow - startFrameMs) * playbackSpeed.rate).toLong()
                    scaledElapsed % totalPreviewMs
                }
            }
        }

        val transition = rememberInfiniteTransition(label = "fullscreen_ken_burns")
        val kenBurnsZoom by transition.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.06f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 6500, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "fullscreen_zoom"
        )

        val badgeText = when {
            recitationLoading -> if (itemType == ShareCardItemType.AYAH) {
                tr(
                    languageCode,
                    "তেলাওয়াত লোড হচ্ছে...",
                    "Loading recitation...",
                    "तिलावत लोड हो रही है..."
                )
            } else {
                tr(
                    languageCode,
                    "হাদিস অডিও লোড হচ্ছে...",
                    "Loading Hadith audio...",
                    "हदीस ऑडियो लोड हो रहा है..."
                )
            }
            hasRecitation -> {
                val durStr = "${BanglaUtils.formatNumber(resolvedDurationSec, languageCode)}s"
                val musicPart = if (music.rawResId != null) " + ${music.label(languageCode)}" else ""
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
                val volSuffix = if (music.rawResId != null) {
                    " • ${BanglaUtils.formatNumber(volumePercent, languageCode)}%"
                } else {
                    ""
                }
                "${BanglaUtils.formatNumber(resolvedDurationSec, languageCode)}s • ${music.label(languageCode)}$volSuffix"
            }
        }

        val reciterCreditForCopy = if (itemType == ShareCardItemType.AYAH && hasRecitation) {
            reciter.recitationCreditLine(languageCode)
        } else {
            null
        }
        val activePassageForCopy = resolvedPassage ?: if (itemType == ShareCardItemType.AYAH) {
            DailyInspirationCatalog.buildAyahPassage(entry.ayah, passageLength)
        } else {
            null
        }

        FullScreenVideoPreviewContent(
            languageCode = languageCode,
            badgeText = badgeText,
            bitmap = bitmap,
            scrollingRenderer = scrollingRenderer,
            previewTimeMs = previewTimeMs,
            totalDurationMs = totalPreviewMs,
            kenBurnsZoom = kenBurnsZoom,
            playbackSpeed = playbackSpeed,
            onPlaybackSpeedSelected = onPlaybackSpeedSelected,
            recitationFailedMessage = recitationFailedMessage,
            previewShareNotice = previewShareNotice,
            shortenedPassageNote = activePassageForCopy?.shortenedNotice(languageCode),
            ayahCountIndicator = activePassageForCopy?.ayahCountIndicator(languageCode),
            showSharePicker = showSharePicker,
            onToggleSharePicker = { showSharePicker = !showSharePicker },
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
                    ayahPassageLength = passageLength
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
    return when (com.example.util.normalizeLanguageCode(lang)) {
        com.example.util.LANG_BN -> BanglaUtils.toBanglaDigits(raw)
        com.example.util.LANG_HI -> BanglaUtils.toHindiDigits(raw)
        else -> raw
    }
}

/**
 * Pure 3-zone full-screen video preview layout (extracted for deterministic phone-size layout
 * testing with simulated status + navigation bar insets):
 * - Zone 1 (Top Bar): audio/reciter status pill + 48dp Close (X) button
 * - Zone 2 (Center Canvas): `BoxWithConstraints` explicitly fits the 9:16 preview inside the
 *   remaining height & width so it can NEVER push Zone 3 off-screen on any real phone!
 * - Zone 3 (Bottom Control Bar): Preview-ONLY progress bar + `elapsed / total` timer + playback
 *   speed selector (`0.75x..1.5x`) + prominent always-visible Share button.
 */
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
    ayahCountIndicator: String? = null
) {
    val safeTotalMs = totalDurationMs.coerceAtLeast(1_000L)
    val clampedTimeMs = previewTimeMs.coerceIn(0L, safeTotalMs)
    val progressFraction = (clampedTimeMs.toFloat() / safeTotalMs.toFloat()).coerceIn(0f, 1f)
    val progressTimeLabel = "${formatPreviewTimeMmSs(clampedTimeMs, languageCode)} / ${formatPreviewTimeMmSs(safeTotalMs, languageCode)}"
    var selectedPreviewCopyFormat by remember { mutableStateOf(ShareCaptionFormat.FACEBOOK_REEL) }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(top = extraTopInset, bottom = extraBottomInset)
            .testTag("fullscreen_video_preview_dialog"),
        containerColor = Color.Black,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            // Zone 1: Pinned Top Bar (audio/reciter status pill + Close X button)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black)
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color.Black.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = Color(0xFFFFD875),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(48.dp)
                        .minimumInteractiveComponentSize()
                        .background(Color.Black.copy(alpha = 0.78f), CircleShape)
                        .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                        .testTag("fullscreen_preview_close_x")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = tr(languageCode, "প্রিভিউ বন্ধ করুন", "Close preview"),
                        tint = Color.White
                    )
                }
            }
        },
        bottomBar = {
            // Zone 3: Strictly Pinned Bottom Control Bar OUTSIDE the card area.
            // Guaranteed visible on ALL real phones (status + nav bar aware; NEVER pushed off-screen by the 9:16 card).
            Surface(
                color = Color(0xFF12161B),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .testTag("fullscreen_preview_bottom_bar")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Preview-ONLY live progress bar + current / total time (e.g. 0:12 / 1:00)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = { progressFraction },
                            color = Color(0xFFFFD875),
                            trackColor = Color.White.copy(alpha = 0.22f),
                            modifier = Modifier
                                .weight(1f)
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .testTag("preview_progress_bar")
                        )
                        Text(
                            text = progressTimeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.testTag("preview_progress_time")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Playback Speed Bar (0.75x / 1x / 1.25x / 1.5x)
                        Surface(
                            color = Color.Black.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("preview_playback_speed_bar")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AudioPlaybackSpeed.entries.forEach { speed ->
                                    val selected = playbackSpeed == speed
                                    Surface(
                                        onClick = { onPlaybackSpeedSelected(speed) },
                                        color = if (selected) Color(0xFFFFD875) else Color.White.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(40.dp)
                                            .testTag("preview_speed_${speed.label}")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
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
                            }
                        }

                        // Prominent Always-Visible Share Button (side-by-side with speed control)
                        Button(
                            onClick = onToggleSharePicker,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFFD875),
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("fullscreen_preview_share_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = tr(languageCode, "ভিডিও শেয়ার করুন", "Share video", "वीडियो शेयर करें"),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = tr(languageCode, "শেয়ার", "Share", "शेयर"),
                                style = MaterialTheme.typography.titleSmall,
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
                    contentDescription = tr(languageCode, "ভিডিও প্রিভিউ", "Full-screen video preview"),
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
                                    contentDescription = tr(languageCode, "বন্ধ করুন", "Close"),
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

                        // Feature 8 (v1.18): Copy ready-to-post caption for any video platform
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
