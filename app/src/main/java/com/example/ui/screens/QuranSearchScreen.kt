package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Ayah
import com.example.data.model.Surah
import com.example.ui.NoorUiState
import com.example.ui.components.DailyShareSheet
import com.example.ui.theme.AmiriFontFamily
import com.example.util.AudioPlaybackSpeed
import com.example.util.AyahPassageLength
import com.example.util.BanglaUtils
import com.example.util.DailyAyahItem
import com.example.util.DailyAyahPassage
import com.example.util.DailyInspirationCatalog
import com.example.util.DailyInspirationEntry
import com.example.util.LocalAppLanguage
import com.example.util.QuranAudioState
import com.example.util.QuranReciter
import com.example.util.ShareCardDesign
import com.example.util.ShareCardItemType
import com.example.util.isHindiLang
import com.example.util.tr
import java.util.Calendar

private data class QuranShareSheetRequest(
    val entry: DailyInspirationEntry,
    val fixedAyahPassage: DailyAyahPassage? = null,
    val readerSurah: Surah? = null
)

fun buildReaderAyahItem(surah: Surah, ayah: Ayah): DailyAyahItem {
    return DailyAyahItem(
        id = "reader_${surah.number}_${ayah.number}",
        arabic = ayah.arabic,
        bangla = ayah.bangla,
        english = ayah.english,
        hindi = "",
        sourceBn = "কুরআন — ${surah.nameBangla} (${BanglaUtils.toBanglaNumber(surah.number)}:${BanglaUtils.toBanglaNumber(ayah.number)})",
        sourceEn = "Quran — ${surah.nameEnglish} (${surah.number}:${ayah.number})",
        sourceHi = "क़ुरआन — ${surah.nameEnglish} (${BanglaUtils.toHindiNumber(surah.number)}:${BanglaUtils.toHindiNumber(ayah.number)})"
    )
}

fun buildReaderAyahPassage(surah: Surah, ayah: Ayah): DailyAyahPassage {
    return DailyAyahPassage(
        ayahs = listOf(buildReaderAyahItem(surah, ayah)),
        surahNumber = surah.number,
        startAyahNumber = ayah.number,
        endAyahNumber = ayah.number,
        surahNameBn = surah.nameBangla,
        surahNameEn = surah.nameEnglish,
        surahNameHi = surah.nameEnglish,
        requestedCount = 1
    )
}

fun buildReaderSurahPassage(
    surah: Surah,
    startAyah: Int = 1,
    endAyah: Int = surah.ayahs.size
): DailyAyahPassage {
    val total = surah.ayahs.size.coerceAtLeast(1)
    val safeStart = startAyah.coerceIn(1, total)
    val safeEnd = endAyah.coerceIn(safeStart, total)
    val selectedAyahs = surah.ayahs.filter { it.number in safeStart..safeEnd }
        .ifEmpty { surah.ayahs.subList((safeStart - 1).coerceIn(0, surah.ayahs.lastIndex), safeEnd.coerceIn(1, surah.ayahs.size)) }
    val items = selectedAyahs.map { buildReaderAyahItem(surah, it) }
    val firstNum = selectedAyahs.firstOrNull()?.number ?: safeStart
    val lastNum = selectedAyahs.lastOrNull()?.number ?: safeEnd
    return DailyAyahPassage(
        ayahs = items,
        surahNumber = surah.number,
        startAyahNumber = firstNum,
        endAyahNumber = lastNum,
        surahNameBn = surah.nameBangla,
        surahNameEn = surah.nameEnglish,
        surahNameHi = surah.nameEnglish,
        requestedCount = items.size
    )
}

fun buildReaderShareEntry(
    passage: DailyAyahPassage,
    hijriDayOffset: Int = 0,
    baseEntry: DailyInspirationEntry? = null
): DailyInspirationEntry {
    val base = baseEntry ?: DailyInspirationCatalog.forDate(
        calendar = Calendar.getInstance(),
        hijriDayOffset = hijriDayOffset
    )
    return base.copy(
        dateKey = "${base.dateKey}_s${passage.surahNumber}_${passage.startAyahNumber}_${passage.endAyahNumber}",
        ayah = passage.ayahs.first()
    )
}

@Composable
fun QuranSearchScreen(
    uiState: NoorUiState,
    onSearchChanged: (String) -> Unit,
    onToggleBookmark: (Surah, Int, String, String) -> Unit,
    onQuranDarkModeChanged: (Boolean) -> Unit,
    onQuranFontSizeChanged: (Int) -> Unit,
    onPlaySurahAudio: (Surah) -> Unit,
    onPlayAyahAudio: (Surah, Int) -> Unit,
    onToggleAudioPlayPause: () -> Unit,
    onNextAudioAyah: () -> Unit,
    onPreviousAudioAyah: () -> Unit,
    onStopAudio: () -> Unit,
    onAudioPlaybackSpeedChanged: (AudioPlaybackSpeed) -> Unit = {},
    onToggleAyahReadToday: (Int, Int) -> Unit,
    onQuranReciterChanged: (QuranReciter) -> Unit = {},
    onShareCardDesignChanged: (ShareCardDesign) -> Unit = {},
    onAyahPassageLengthChanged: (AyahPassageLength) -> Unit = {},
    onOpenVideoPreview: (VideoPreviewRequest) -> Unit = {},
    onOpenQuranLearning: () -> Unit = {},
    onStatusMessage: (String) -> Unit = {}
) {
    val lang = LocalAppLanguage.current
    var selectedSurah by remember { mutableStateOf<Surah?>(null) }
    var showHafeziMode by remember { mutableStateOf(false) }
    var showOnlyBookmarks by remember { mutableStateOf(false) }
    var showReaderSettings by remember { mutableStateOf(false) }
    var shareRequest by remember { mutableStateOf<QuranShareSheetRequest?>(null) }
    val audioState = uiState.quranAudioState

    val quranDark = uiState.settings.quranDarkMode
    val readerBg = if (quranDark) Color(0xFF101513) else MaterialTheme.colorScheme.background
    val readerCard = if (quranDark) Color(0xFF1A2320) else MaterialTheme.colorScheme.surface
    val readerText = if (quranDark) Color(0xFFE7EDE9) else MaterialTheme.colorScheme.onSurface
    val readerSubText = if (quranDark) Color(0xFFAEC0B9) else MaterialTheme.colorScheme.onSurfaceVariant

    if (showHafeziMode) {
        HafeziQuranView(
            surahs = uiState.surahs,
            quranDark = quranDark,
            fontSize = uiState.settings.quranFontSize,
            onQuranDarkModeChanged = onQuranDarkModeChanged,
            onQuranFontSizeChanged = onQuranFontSizeChanged,
            onBack = { showHafeziMode = false }
        )
        return
    }

    if (selectedSurah != null) {
        val surah = selectedSurah!!
        val listState = rememberLazyListState()
        val isThisSurahPlaying = audioState.surahNumber == surah.number && audioState.isPlaying
        val isThisSurahLoading = audioState.surahNumber == surah.number && audioState.isLoading

        LaunchedEffect(audioState.surahNumber, audioState.ayahIndex) {
            if (audioState.surahNumber == surah.number && audioState.ayahIndex in surah.ayahs.indices) {
                listState.animateScrollToItem(audioState.ayahIndex)
            }
        }

        BackHandler { selectedSurah = null }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(readerBg)
        ) {
            Surface(
                color = readerCard,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(
                                onClick = { selectedSurah = null },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = tr(lang, "ফিরে যান", "Back"),
                                    tint = readerText
                                )
                            }
                            Column {
                                Text(
                                    text = "${BanglaUtils.formatNumber(surah.number, lang)}. ${surah.displayName(lang)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = readerText
                                )
                                Text(
                                    text = "${surah.revelationType(lang)} • ${BanglaUtils.formatNumber(surah.ayahs.size, lang)} ${tr(lang, "আয়াত", "Ayahs")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = readerSubText
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onPlaySurahAudio(surah) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("reader_play_surah_button")
                            ) {
                                if (isThisSurahLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (isThisSurahPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = if (isThisSurahPlaying) {
                                            tr(lang, "তিলাওয়াত থামান", "Pause recitation")
                                        } else {
                                            tr(lang, "সূরা তিলাওয়াত শুনুন", "Play Surah recitation")
                                        },
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    val passage = buildReaderSurahPassage(surah)
                                    shareRequest = QuranShareSheetRequest(
                                        entry = buildReaderShareEntry(
                                            passage = passage,
                                            hijriDayOffset = uiState.settings.hijriDayOffset,
                                            baseEntry = uiState.todayInspiration
                                        ),
                                        fixedAyahPassage = passage,
                                        readerSurah = surah
                                    )
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("reader_share_surah_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = tr(lang, "সূরা শেয়ার করুন", "Share Surah", "सूरह शेयर करें"),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(onClick = { showReaderSettings = !showReaderSettings }) {
                                Icon(
                                    Icons.Default.FormatSize,
                                    contentDescription = tr(lang, "ফন্ট ও ডার্ক মোড", "Font & Dark Mode"),
                                    tint = readerText
                                )
                            }
                        }
                    }

                    if (showReaderSettings) {
                        HorizontalDivider(color = readerSubText.copy(alpha = 0.2f))
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp)
                            ) {
                                Icon(Icons.Default.DarkMode, contentDescription = null, tint = readerText)
                                Text(
                                    text = tr(lang, "চোখের আরামের ডার্ক মোড", "Eye-Comfort Dark Mode"),
                                    color = readerText,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            Switch(
                                checked = quranDark,
                                onCheckedChange = onQuranDarkModeChanged
                            )
                        }
                        Text(
                            text = "${tr(lang, "ফন্ট সাইজ", "Font Size")}: ${BanglaUtils.formatNumber(uiState.settings.quranFontSize, lang)}",
                            color = readerSubText,
                            style = MaterialTheme.typography.labelMedium
                        )
                        Slider(
                            value = uiState.settings.quranFontSize.toFloat(),
                            onValueChange = { onQuranFontSizeChanged(it.toInt()) },
                            valueRange = 14f..32f
                        )
                    }
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (isHindiLang(lang)) {
                    item(key = "hindi_coming_soon_reader") {
                        HindiQuranComingSoonBanner()
                    }
                }
                items(surah.ayahs, key = { it.number }) { ayah ->
                    val bId = "${surah.number}_${ayah.number}"
                    val isBookmarked = uiState.bookmarks.any { it.bookmarkId == bId }
                    val isReadToday = uiState.dailyQuranReadKeys.contains(bId)
                    val isAyahActive = audioState.surahNumber == surah.number && audioState.ayahNumber == ayah.number
                    val isAyahPlaying = isAyahActive && audioState.isPlaying
                    val isAyahLoading = isAyahActive && audioState.isLoading

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ayah_card_${surah.number}_${ayah.number}"),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isAyahActive) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (quranDark) 0.28f else 0.45f)
                            } else {
                                readerCard
                            }
                        ),
                        border = if (isAyahActive) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        color = if (isAyahActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                                        shape = CircleShape
                                    ) {
                                        Text(
                                            text = BanglaUtils.formatNumber(ayah.number, lang),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isAyahActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    if (isAyahActive && (audioState.isPlaying || audioState.isLoading)) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.primary,
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.GraphicEq,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Text(
                                                    text = if (isAyahLoading) tr(lang, "লোড হচ্ছে", "Loading")
                                                    else tr(lang, "চলছে", "Playing"),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { onPlayAyahAudio(surah, ayah.number) },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("ayah_play_${surah.number}_${ayah.number}")
                                    ) {
                                        if (isAyahLoading) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                strokeWidth = 2.dp
                                            )
                                        } else {
                                            Icon(
                                                imageVector = if (isAyahPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                contentDescription = if (isAyahPlaying) {
                                                    tr(lang, "আয়াত থামান", "Pause Ayah")
                                                } else {
                                                    tr(lang, "আয়াত শুনুন", "Play Ayah")
                                                },
                                                tint = if (isAyahActive) MaterialTheme.colorScheme.primary else readerSubText
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { onToggleAyahReadToday(surah.number, ayah.number) },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("ayah_read_${surah.number}_${ayah.number}")
                                    ) {
                                        Icon(
                                            imageVector = if (isReadToday) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                                            contentDescription = tr(lang, "আজকের পাঠে চিহ্নিত করুন", "Mark read for daily goal"),
                                            tint = if (isReadToday) MaterialTheme.colorScheme.primary else readerSubText
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            val passage = buildReaderAyahPassage(surah, ayah)
                                            shareRequest = QuranShareSheetRequest(
                                                entry = buildReaderShareEntry(
                                                    passage = passage,
                                                    hijriDayOffset = uiState.settings.hijriDayOffset,
                                                    baseEntry = uiState.todayInspiration
                                                ),
                                                fixedAyahPassage = passage,
                                                readerSurah = null
                                            )
                                        },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("ayah_share_${surah.number}_${ayah.number}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Share,
                                            contentDescription = tr(lang, "আয়াত শেয়ার করুন", "Share Ayah", "आयत शेयर करें"),
                                            tint = readerSubText
                                        )
                                    }
                                    IconButton(
                                        onClick = { onToggleBookmark(surah, ayah.number, ayah.arabic, ayah.bangla) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                            contentDescription = tr(lang, "বুকমার্ক", "Bookmark"),
                                            tint = if (isBookmarked) MaterialTheme.colorScheme.primary else readerSubText
                                        )
                                    }
                                }
                            }

                            // Arabic text is always preserved regardless of app language
                            Text(
                                text = ayah.arabic,
                                fontFamily = AmiriFontFamily,
                                fontSize = (uiState.settings.quranFontSize + 6).sp,
                                lineHeight = (uiState.settings.quranFontSize + 18).sp,
                                color = readerText,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Translation follows app language: Bangla in bn, English in en & hi (never blank/Bangla in hi)
                            Text(
                                text = ayah.translation(lang),
                                fontSize = uiState.settings.quranFontSize.sp,
                                lineHeight = (uiState.settings.quranFontSize + 8).sp,
                                color = readerSubText
                            )
                        }
                    }
                }
            }

            if (audioState.isActive) {
                QuranAudioPlayerBar(
                    audioState = audioState,
                    languageCode = lang,
                    onTogglePlayPause = onToggleAudioPlayPause,
                    onPrevious = onPreviousAudioAyah,
                    onNext = onNextAudioAyah,
                    onSpeedSelected = onAudioPlaybackSpeedChanged,
                    onClose = onStopAudio
                )
            }
        }
    } else {
        // Main Quran Index + Search + Sticky Audio Bar
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(readerBg)
        ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr(lang, "আল-কুরআন ও অনুসন্ধান", "Al-Quran & Search"),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = readerText,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    )
                    IconButton(onClick = { onQuranDarkModeChanged(!quranDark) }) {
                        Icon(
                            imageVector = Icons.Default.DarkMode,
                            contentDescription = tr(lang, "কুরআন ডার্ক মোড", "Quran Dark Mode"),
                            tint = if (quranDark) MaterialTheme.colorScheme.primary else readerSubText
                        )
                    }
                }
            }

            if (isHindiLang(lang)) {
                item(key = "hindi_coming_soon_index") {
                    HindiQuranComingSoonBanner()
                }
            }

            // Daily Ayah Card at Top of Quran Tab (moved from Prayer tab)
            val dailyInspiration = uiState.todayInspiration
            if (dailyInspiration != null) {
                item(key = "quran_todays_ayah_card") {
                    val todayAyah = dailyInspiration.ayah
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quran_todays_ayah_card"),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = tr(lang, "আজকের আয়াত", "Daily Ayah", "आज की आयत"),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = dailyInspiration.hijriDate(lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            dailyInspiration.specialDayLabel(lang)?.let { specialLabel ->
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "★ $specialLabel",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Text(
                                text = todayAyah.arabic,
                                fontFamily = AmiriFontFamily,
                                fontSize = 21.sp,
                                lineHeight = 34.sp,
                                textAlign = TextAlign.End,
                                color = readerText,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text(
                                text = todayAyah.meaning(lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = readerText,
                                modifier = Modifier.testTag("quran_today_ayah_meaning")
                            )

                            Text(
                                text = "— ${todayAyah.source(lang)}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            FilledTonalButton(
                                onClick = { shareRequest = QuranShareSheetRequest(entry = dailyInspiration) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quran_share_ayah_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = ShareCardItemType.AYAH.shareActionLabel(lang),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // Daily Quran Goal Card (lives ONLY in Quran tab)
            item(key = "quran_daily_goal_card") {
                val goal = uiState.settings.dailyQuranGoal.coerceAtLeast(1)
                val readCount = uiState.dailyQuranReadCount
                val progress = (readCount.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
                val completed = readCount >= goal
                Surface(
                    color = readerCard,
                    shape = RoundedCornerShape(16.dp),
                    tonalElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quran_daily_goal_card")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = tr(lang, "দৈনিক কুরআন তিলাওয়াত লক্ষ্য", "Daily Quran Goal", "दैनिक क़ुरआन लक्ष्य"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = readerText,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = if (completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = tr(
                                        lang,
                                        "আজ: ${BanglaUtils.toBanglaNumber(readCount)} / ${BanglaUtils.toBanglaNumber(goal)} আয়াত",
                                        "Today: $readCount / $goal Ayahs",
                                        "आज: ${BanglaUtils.toHindiNumber(readCount)} / ${BanglaUtils.toHindiNumber(goal)} आयत"
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (completed) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = audioState.reciter.displayName(lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = readerSubText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                }
            }

        item {
            OutlinedTextField(
                value = uiState.globalSearchQuery,
                onValueChange = onSearchChanged,
                placeholder = {
                    Text(
                        tr(
                            lang,
                            "কুরআনের সূরা বা আয়াত খুঁজুন...",
                            "Search Quran Surahs or verses..."
                        )
                    )
                },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (uiState.globalSearchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChanged("") }) {
                            Icon(Icons.Default.Clear, contentDescription = tr(lang, "মুছুন", "Clear"))
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("global_search_input"),
                shape = RoundedCornerShape(16.dp)
            )
        }

        if (uiState.globalSearchQuery.isNotBlank()) {
            item {
                Text(
                    text = "${tr(lang, "কুরআনের ফলাফল", "Quran Results")} (${BanglaUtils.formatNumber(uiState.quranSearchResults.size, lang)})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (uiState.quranSearchResults.isEmpty()) {
                item {
                    Text(
                        text = tr(
                            lang,
                            "এই শব্দে কোনো কুরআনের আয়াত পাওয়া যায়নি।",
                            "No Quran verses matched your search."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = readerSubText
                    )
                }
            } else {
                items(uiState.quranSearchResults, key = { "${it.surah.number}_${it.ayah.number}" }) { hit ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedSurah = hit.surah },
                        colors = CardDefaults.cardColors(containerColor = readerCard),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${hit.surah.displayName(lang)} • ${tr(lang, "আয়াত", "Ayah")} ${BanglaUtils.formatNumber(hit.ayah.number, lang)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = hit.ayah.arabic,
                                fontFamily = AmiriFontFamily,
                                fontSize = 20.sp,
                                color = readerText,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = hit.ayah.translation(lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = readerSubText
                            )
                        }
                    }
                }
            }
        } else {
            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = !showOnlyBookmarks,
                            onClick = { showOnlyBookmarks = false },
                            label = {
                                Text("${tr(lang, "সকল সূরা", "All Surahs")} (${BanglaUtils.formatNumber(uiState.surahs.size, lang)})")
                            },
                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.testTag("quran_filter_all_surahs")
                        )
                    }
                    item {
                        FilterChip(
                            selected = false,
                            onClick = { showHafeziMode = true },
                            label = {
                                Text(tr(lang, "হাফেজি কুরআন (৩০ পারা)", "Hafezi View (30 Juz)"))
                            },
                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.testTag("quran_open_hafezi_view")
                        )
                    }
                    item {
                        FilterChip(
                            selected = false,
                            onClick = onOpenQuranLearning,
                            label = {
                                Text(tr(lang, "কুরআন শিখুন", "Learn Quran", "क़ुरआन सीखें"))
                            },
                            leadingIcon = { Icon(Icons.Default.School, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.testTag("quran_open_learning_chip")
                        )
                    }
                    item {
                        FilterChip(
                            selected = showOnlyBookmarks,
                            onClick = { showOnlyBookmarks = true },
                            label = {
                                Text("${tr(lang, "বুকমার্ক", "Bookmarks")} (${BanglaUtils.formatNumber(uiState.bookmarks.size, lang)})")
                            },
                            leadingIcon = { Icon(Icons.Default.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.testTag("quran_filter_bookmarks")
                        )
                    }
                }
            }

            // Feature 13 — Quick 6-Reciter Selector right inside Quran tab
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = tr(lang, "ক্বারী বাছাই করুন (৬ জন)", "Choose Reciter (6 Qaris)"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = readerSubText
                    )
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quran_reciter_selector_row"),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(QuranReciter.entries, key = { it.id }) { reciter ->
                            val isSelected = uiState.settings.quranReciterId == reciter.id
                            FilterChip(
                                selected = isSelected,
                                onClick = { onQuranReciterChanged(reciter) },
                                label = { Text(reciter.displayName(lang)) },
                                modifier = Modifier.testTag("quran_reciter_chip_${reciter.id}")
                            )
                        }
                    }
                }
            }

            if (showOnlyBookmarks) {
                if (uiState.bookmarks.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = readerCard)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.BookmarkBorder, contentDescription = null, modifier = Modifier.size(36.dp), tint = readerSubText)
                                Text(
                                    text = tr(
                                        lang,
                                        "এখনো কোনো আয়াত বুকমার্ক করা হয়নি।",
                                        "No bookmarked verses yet."
                                    ),
                                    color = readerSubText
                                )
                            }
                        }
                    }
                } else {
                    items(uiState.bookmarks, key = { it.bookmarkId }) { bm ->
                        val matchingSurah = uiState.surahs.find { it.number == bm.surahNumber }
                        val matchingAyah = matchingSurah?.ayahs?.find { it.number == bm.ayahNumber }
                        val displaySurahName = matchingSurah?.displayName(lang) ?: bm.surahNameBn
                        val displayTranslation = matchingAyah?.translation(lang) ?: bm.banglaText

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { if (matchingSurah != null) selectedSurah = matchingSurah },
                            colors = CardDefaults.cardColors(containerColor = readerCard),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "$displaySurahName • ${tr(lang, "আয়াত", "Ayah")} ${BanglaUtils.formatNumber(bm.ayahNumber, lang)}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (matchingSurah != null) {
                                        IconButton(onClick = {
                                            onToggleBookmark(matchingSurah, bm.ayahNumber, bm.arabicText, bm.banglaText)
                                        }) {
                                            Icon(
                                                Icons.Default.Bookmark,
                                                contentDescription = tr(lang, "বুকমার্ক সরান", "Remove bookmark"),
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = bm.arabicText,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 20.sp,
                                    color = readerText,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = displayTranslation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = readerSubText
                                )
                            }
                        }
                    }
                }
            } else {
                items(uiState.surahs, key = { it.number }) { surah ->
                    val isSurahPlaying = audioState.surahNumber == surah.number && audioState.isPlaying
                    val isSurahLoading = audioState.surahNumber == surah.number && audioState.isLoading
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedSurah = surah }
                            .testTag("surah_card_${surah.number}"),
                        colors = CardDefaults.cardColors(containerColor = readerCard),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = BanglaUtils.formatNumber(surah.number, lang),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Column {
                                    Text(
                                        text = surah.displayName(lang),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = readerText
                                    )
                                    Text(
                                        text = "${surah.revelationType(lang)} • ${BanglaUtils.formatNumber(surah.ayahs.size, lang)} ${tr(lang, "আয়াত", "Ayahs")}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = readerSubText
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = surah.nameArabic,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 19.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                IconButton(
                                    onClick = {
                                        selectedSurah = surah
                                        onPlaySurahAudio(surah)
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("surah_play_${surah.number}")
                                ) {
                                    if (isSurahLoading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(
                                            imageVector = if (isSurahPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = if (isSurahPlaying) {
                                                tr(lang, "থামান", "Pause")
                                            } else {
                                                tr(lang, "তিলাওয়াত শুনুন", "Play recitation")
                                            },
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        }

        if (audioState.isActive) {
            QuranAudioPlayerBar(
                audioState = audioState,
                languageCode = lang,
                onTogglePlayPause = onToggleAudioPlayPause,
                onPrevious = onPreviousAudioAyah,
                onNext = onNextAudioAyah,
                onSpeedSelected = onAudioPlaybackSpeedChanged,
                onClose = onStopAudio
            )
        }
    }
    }

    shareRequest?.let { req ->
        DailyShareSheet(
            entry = req.entry,
            languageCode = lang,
            initialItemType = ShareCardItemType.AYAH,
            fixedAyahPassage = req.fixedAyahPassage,
            readerSurah = req.readerSurah,
            initialDesignId = uiState.settings.shareCardDesignId,
            initialAyahPassageLengthId = uiState.settings.ayahPassageLengthId,
            initialPlaybackSpeed = AudioPlaybackSpeed.fromRate(uiState.settings.audioPlaybackSpeed),
            initialPlaybackSpeedRate = AudioPlaybackSpeed.sanitizeRate(uiState.settings.audioPlaybackSpeed),
            quranReciterId = uiState.settings.quranReciterId,
            onDesignSelected = onShareCardDesignChanged,
            onAyahPassageLengthSelected = onAyahPassageLengthChanged,
            onPlaybackSpeedSelected = onAudioPlaybackSpeedChanged,
            onOpenVideoPreview = onOpenVideoPreview,
            onStatusMessage = onStatusMessage,
            onDismiss = { shareRequest = null }
        )
    }
}

@Composable
private fun HindiQuranComingSoonBanner() {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quran_hindi_coming_soon_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "हिंदी अनुवाद जल्द आ रहा है / Hindi translation coming soon",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
private fun QuranAudioPlayerBar(
    audioState: QuranAudioState,
    languageCode: String,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSpeedSelected: (AudioPlaybackSpeed) -> Unit,
    onClose: () -> Unit
) {
    val errorMsg = audioState.errorMessage(languageCode)
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 6.dp,
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quran_audio_player_bar")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (errorMsg != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.WifiOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = errorMsg,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${audioState.surahTitle(languageCode)} • ${tr(languageCode, "আয়াত", "Ayah")} ${BanglaUtils.formatNumber(audioState.ayahNumber ?: 0, languageCode)}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = audioState.reciter.displayName(languageCode),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onPrevious,
                        enabled = audioState.canGoPrevious,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("audio_prev_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipPrevious,
                            contentDescription = tr(languageCode, "আগের আয়াত", "Previous Ayah")
                        )
                    }
                    IconButton(
                        onClick = onTogglePlayPause,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                            .testTag("audio_play_pause_button")
                    ) {
                        if (audioState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Icon(
                                imageVector = if (audioState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (audioState.isPlaying) {
                                    tr(languageCode, "বিরতি", "Pause")
                                } else {
                                    tr(languageCode, "চালু করুন", "Play")
                                },
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                    IconButton(
                        onClick = onNext,
                        enabled = audioState.canGoNext,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("audio_next_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = tr(languageCode, "পরের আয়াত", "Next Ayah")
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("audio_stop_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = tr(languageCode, "বন্ধ করুন", "Close player")
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

            PlaybackSpeedChipRow(
                selectedSpeed = audioState.playbackSpeed,
                onSpeedSelected = onSpeedSelected,
                tagPrefix = "quran_player_speed"
            )
        }
    }
}
