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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.NoorUiState
import com.example.ui.components.DailyShareSheet
import com.example.ui.theme.AmiriFontFamily
import com.example.util.AudioPlaybackSpeed
import com.example.util.AyahPassageLength
import com.example.util.BanglaUtils
import com.example.util.DailyHadithItem
import com.example.util.DailyInspirationCatalog
import com.example.util.DailyInspirationEntry
import com.example.util.HadithAudioRepository
import com.example.util.HadithAudioState
import com.example.util.HadithBook
import com.example.util.LANG_BN
import com.example.util.LANG_HI
import com.example.util.LocalAppLanguage
import com.example.util.ShareCardDesign
import com.example.util.ShareCardItemType
import com.example.util.normalizeLanguageCode
import com.example.util.tr

@Composable
fun HadithTabScreen(
    uiState: NoorUiState,
    onPlayHadithAudio: (DailyHadithItem) -> Unit,
    onToggleHadithAudioPlayPause: () -> Unit,
    onStopHadithAudio: () -> Unit,
    onAudioPlaybackSpeedChanged: (AudioPlaybackSpeed) -> Unit,
    onShareCardDesignChanged: (ShareCardDesign) -> Unit,
    onAyahPassageLengthChanged: (AyahPassageLength) -> Unit,
    onStatusMessage: (String) -> Unit,
    onOpenVideoPreview: (VideoPreviewRequest) -> Unit = {}
) {
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val normLang = normalizeLanguageCode(lang)
    val audioState = uiState.hadithAudioState
    val todayEntry = uiState.todayInspiration

    val bookCounts = remember { DailyInspirationCatalog.hadithBookCounts() }
    val totalHadiths = remember(bookCounts) { bookCounts.values.sum() }

    var selectedBook by remember { mutableStateOf<HadithBook?>(null) }
    var readingBook by remember { mutableStateOf<HadithBook?>(null) }
    var selectedReadingHadith by remember { mutableStateOf<DailyHadithItem?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var libraryTopicQuery by remember { mutableStateOf("") }
    var shareEntry by remember { mutableStateOf<DailyInspirationEntry?>(null) }

    val openShareForHadith: (DailyHadithItem) -> Unit = { hadithItem ->
        val base = todayEntry ?: DailyInspirationCatalog.forDate(
            calendar = java.util.Calendar.getInstance(DailyInspirationCatalog.DHAKA_TIMEZONE),
            hijriDayOffset = uiState.settings.hijriDayOffset
        )
        shareEntry = base.copy(hadith = hadithItem)
    }

    if (readingBook != null) {
        val activeReaderBook = readingBook!!
        BackHandler {
            readingBook = null
        }
        HadithBookReaderScreen(
            book = activeReaderBook,
            languageCode = normLang,
            fontSizeSp = uiState.settings.quranFontSize,
            audioState = audioState,
            onPlayHadithAudio = onPlayHadithAudio,
            onToggleHadithAudioPlayPause = onToggleHadithAudioPlayPause,
            onAudioPlaybackSpeedChanged = onAudioPlaybackSpeedChanged,
            onStopHadithAudio = onStopHadithAudio,
            onBack = { readingBook = null }
        )
    } else if (selectedReadingHadith != null) {
        val readingItem = selectedReadingHadith!!
        BackHandler {
            selectedReadingHadith = null
        }
        HadithReadingView(
            item = readingItem,
            languageCode = normLang,
            audioState = audioState,
            isCached = HadithAudioRepository.isCached(context, readingItem.id),
            onBack = { selectedReadingHadith = null },
            onPlayClick = { onPlayHadithAudio(readingItem) },
            onTogglePlayPause = onToggleHadithAudioPlayPause,
            onSpeedSelected = onAudioPlaybackSpeedChanged,
            onStopAudio = onStopHadithAudio,
            onShareClick = { openShareForHadith(readingItem) }
        )
    } else if (selectedBook != null) {
        val book = selectedBook!!
        BackHandler {
            selectedBook = null
            searchQuery = ""
        }

        val allBookHadiths = remember(book) { DailyInspirationCatalog.hadithsForBook(book) }
        val filteredHadiths = remember(allBookHadiths, searchQuery) {
            val q = searchQuery.trim()
            if (q.isEmpty()) {
                allBookHadiths
            } else {
                allBookHadiths.filter { item ->
                    item.bangla.contains(q, ignoreCase = true) ||
                        item.english.contains(q, ignoreCase = true) ||
                        item.hindi.contains(q, ignoreCase = true) ||
                        item.arabic.contains(q, ignoreCase = true) ||
                        item.sourceEn.contains(q, ignoreCase = true) ||
                        item.sourceBn.contains(q, ignoreCase = true) ||
                        item.narratorEn.contains(q, ignoreCase = true)
                }
            }
        }

        Column(modifier = Modifier.fillMaxSize()) {
            // Book Header Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            selectedBook = null
                            searchQuery = ""
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("hadith_book_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = tr(lang, "পিছনে যান", "Back", "वापस जाएं")
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = book.title(lang),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = tr(
                                lang,
                                "${BanglaUtils.toBanglaNumber(allBookHadiths.size)}টি সহিহ হাদিস • বাংলা অডিও",
                                "${allBookHadiths.size} authentic hadiths • Bangla audio",
                                "${BanglaUtils.toHindiNumber(allBookHadiths.size)} प्रामाणिक हदीसें • बांग्ला ऑडियो"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("hadith_book_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "book_search") {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                tr(
                                    lang,
                                    "এই কিতাবে হাদিস খুঁজুন...",
                                    "Search hadiths in this book...",
                                    "इस किताब में हदीस खोजें..."
                                )
                            )
                        },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = tr(lang, "মুছুন", "Clear"))
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hadith_book_search_input")
                    )
                }

                items(filteredHadiths, key = { it.id }) { item ->
                    val isThisActive = audioState.activeHadithId == item.id
                    val isCached = HadithAudioRepository.isCached(context, item.id)
                    HadithRowCard(
                        item = item,
                        languageCode = normLang,
                        isPlaying = isThisActive && audioState.isPlaying,
                        isLoading = isThisActive && audioState.isLoading,
                        isComingSoon = isThisActive && audioState.isComingSoon,
                        isCached = isCached,
                        onOpenReadingView = { selectedReadingHadith = item },
                        onPlayClick = { onPlayHadithAudio(item) },
                        onShareClick = { openShareForHadith(item) }
                    )
                }

                item { Spacer(modifier = Modifier.height(12.dp)) }
            }

            if (audioState.isActive) {
                HadithAudioPlayerBar(
                    audioState = audioState,
                    languageCode = normLang,
                    onTogglePlayPause = onToggleHadithAudioPlayPause,
                    onSpeedSelected = onAudioPlaybackSpeedChanged,
                    onClose = onStopHadithAudio
                )
            }
        }
    } else {
        // Main Hadith Tab: Today's Hadith at top + 7 Books below
        Column(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("hadith_tab_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "hadith_tab_header") {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = tr(lang, "হাদিস ও বাংলা অডিও", "Hadith & Bangla Audio", "हदीस और बांग्ला ऑडियो"),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = tr(
                                lang,
                                "মোট ${BanglaUtils.toBanglaNumber(totalHadiths)}টি সহিহ হাদিস • ৭টি প্রসিদ্ধ হাদিস গ্রন্থ",
                                "$totalHadiths authentic hadiths • 7 classic Hadith books",
                                "कुल ${BanglaUtils.toHindiNumber(totalHadiths)} प्रामाणिक हदीसें • ७ प्रसिद्ध हदीस ग्रंथ"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Today's Hadith Card at Top
                if (todayEntry != null) {
                    item(key = "todays_hadith_card") {
                        val todayHadith = todayEntry.hadith
                        val isThisActive = audioState.activeHadithId == todayHadith.id
                        val isCached = HadithAudioRepository.isCached(context, todayHadith.id)

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { selectedReadingHadith = todayHadith }
                                .testTag("hadith_tab_todays_card"),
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
                                            text = tr(lang, "আজকের হাদিস", "Today's Hadith", "आज की हदीस"),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Text(
                                        text = todayEntry.hijriDate(normLang),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                Text(
                                    text = todayHadith.arabic,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 21.sp,
                                    lineHeight = 34.sp,
                                    textAlign = TextAlign.End,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                if (normLang == LANG_HI && !todayHadith.hasHindiTranslation) {
                                    Text(
                                        text = DailyInspirationCatalog.HINDI_FALLBACK_NOTE,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Text(
                                    text = todayHadith.meaning(normLang),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.testTag("hadith_tab_today_meaning")
                                )

                                Text(
                                    text = "— ${todayHadith.source(normLang)} • ${todayHadith.narrator(normLang)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { onPlayHadithAudio(todayHadith) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("hadith_today_play_button")
                                    ) {
                                        if (isThisActive && audioState.isLoading) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                strokeWidth = 2.dp,
                                                color = MaterialTheme.colorScheme.onPrimary
                                            )
                                        } else {
                                            Icon(
                                                imageVector = if (isThisActive && audioState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isThisActive && audioState.isPlaying) {
                                                tr(lang, "বিরতি", "Pause", "रोकें")
                                            } else if (isCached) {
                                                tr(lang, "অডিও শুনুন (অফলাইন)", "Play Audio (Cached)", "ऑडियो सुनें")
                                            } else {
                                                tr(lang, "বাংলা অডিও শুনুন", "Play Bangla Audio", "बांग्ला ऑडियो सुनें")
                                            },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = { openShareForHadith(todayHadith) },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("hadith_today_share_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Share,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(tr(lang, "শেয়ার", "Share", "शेयर"))
                                    }
                                }

                                if (isThisActive && audioState.isComingSoon && !audioState.statusMessage.isNullOrBlank()) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Info,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                            Text(
                                                text = audioState.statusMessage,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Playback Speed Card (always accessible & synced with Quran Audio)
                item(key = "hadith_speed_row") {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Speed,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = tr(
                                        lang,
                                        "অডিও গতি (হাদিস ও কুরআন)",
                                        "Audio Speed (Hadith & Quran)",
                                        "ऑडियो गति (हदीस और क़ुरआन)"
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            PlaybackSpeedChipRow(
                                selectedSpeed = audioState.playbackSpeed,
                                onSpeedSelected = onAudioPlaybackSpeedChanged,
                                tagPrefix = "hadith_tab_speed"
                            )
                        }
                    }
                }

                // Feature 5 (v1.20): Hadith Library (হাদিস গ্রন্থাগার) — 7 verified books + 3-language topic search
                item(key = "hadith_library_header") {
                    val quickTopics = remember(normLang) {
                        listOf(
                            Triple("নামাজ", "Prayer", "नमाज़"),
                            Triple("রোজা", "Fasting", "रोज़ा"),
                            Triple("সদকা", "Charity", "सदका"),
                            Triple("সবর", "Patience", "सब्र"),
                            Triple("পিতা-মাতা", "Parents", "माता-पिता"),
                            Triple("ক্ষমা", "Forgiveness", "क्षमा"),
                            Triple("রহমত", "Mercy", "रहम"),
                            Triple("জ্ঞান", "Knowledge", "ज्ञान")
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                            .testTag("hadith_library_section"),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = tr(
                                lang,
                                "হাদিস গ্রন্থাগার (৭টি কিতাব • ${BanglaUtils.toBanglaNumber(totalHadiths)} হাদিস)",
                                "Hadith Library (7 Books • $totalHadiths Hadiths)",
                                "हदीस पुस्तकालय (७ किताबें • ${BanglaUtils.toHindiNumber(totalHadiths)} हदीसें)"
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedTextField(
                            value = libraryTopicQuery,
                            onValueChange = { libraryTopicQuery = it },
                            placeholder = {
                                Text(
                                    tr(
                                        lang,
                                        "বিষয় দিয়ে খুঁজুন (বাংলা / English / हिन्दी — সব ১,০৯৫ হাদিসে)...",
                                        "Search by topic across all 1,095 hadiths (Bangla / English / Hindi)...",
                                        "विषय से खोजें (बांग्ला / English / हिन्दी — सभी १,०९५ हदीसों में)..."
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            trailingIcon = {
                                if (libraryTopicQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { libraryTopicQuery = "" },
                                        modifier = Modifier.testTag("hadith_library_search_clear")
                                    ) {
                                        Icon(
                                            Icons.Default.Clear,
                                            contentDescription = tr(lang, "মুছুন", "Clear", "साफ़ करें")
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("hadith_library_search_input")
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(quickTopics, key = { it.second }) { (bn, en, hi) ->
                                val label = when (normLang) {
                                    LANG_BN -> bn
                                    LANG_HI -> hi
                                    else -> en
                                }
                                FilterChip(
                                    selected = libraryTopicQuery.equals(label, ignoreCase = true),
                                    onClick = {
                                        libraryTopicQuery = if (libraryTopicQuery.equals(label, ignoreCase = true)) {
                                            ""
                                        } else {
                                            label
                                        }
                                    },
                                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.testTag("hadith_topic_chip_${en.lowercase()}")
                                )
                            }
                        }
                    }
                }

                val topicSearchResults = if (libraryTopicQuery.isNotBlank()) {
                    DailyInspirationCatalog.searchAllHadiths(libraryTopicQuery)
                } else {
                    emptyList()
                }

                if (libraryTopicQuery.isNotBlank()) {
                    item(key = "hadith_library_search_summary") {
                        Text(
                            text = if (topicSearchResults.isEmpty()) {
                                tr(
                                    lang,
                                    "“${libraryTopicQuery.trim()}” বিষয়ে কোনো হাদিস পাওয়া যায়নি",
                                    "No hadiths matched “${libraryTopicQuery.trim()}”",
                                    "“${libraryTopicQuery.trim()}” के लिए कोई हदीस नहीं मिली"
                                )
                            } else {
                                tr(
                                    lang,
                                    "পাওয়া গেছে ${BanglaUtils.toBanglaNumber(topicSearchResults.size)}টি হাদিস — সম্পূর্ণ পড়তে ট্যাপ করুন",
                                    "Found ${topicSearchResults.size} hadiths — tap any result to open reading view",
                                    "${BanglaUtils.toHindiNumber(topicSearchResults.size)} हदीसें मिलीं — पूरा पढ़ने के लिए टैप करें"
                                )
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("hadith_library_search_results")
                        )
                    }

                    items(topicSearchResults, key = { "search_${it.id}" }) { item ->
                        val isThisActive = audioState.activeHadithId == item.id
                        val isCached = HadithAudioRepository.isCached(context, item.id)
                        HadithRowCard(
                            item = item,
                            languageCode = normLang,
                            isPlaying = isThisActive && audioState.isPlaying,
                            isLoading = isThisActive && audioState.isLoading,
                            isComingSoon = isThisActive && audioState.isComingSoon,
                            isCached = isCached,
                            onOpenReadingView = { selectedReadingHadith = item },
                            onPlayClick = { onPlayHadithAudio(item) },
                            onShareClick = { openShareForHadith(item) },
                            cardTag = "hadith_search_result_${item.id}"
                        )
                    }
                } else {
                    items(HadithBook.entries, key = { it.id }) { book ->
                        val count = bookCounts[book] ?: 0
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { selectedBook = book }
                                .testTag("hadith_book_card_${book.id}"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(42.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            Column {
                                                Text(
                                                    text = book.title(normLang),
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = if (normLang == LANG_BN || normLang == LANG_HI) {
                                                        "${book.titleEn} • ${BanglaUtils.formatNumber(count, normLang)} ${tr(lang, "হাদিস", "hadiths", "हदीसें")}"
                                                    } else {
                                                        "$count hadiths"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.secondaryContainer,
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    text = BanglaUtils.formatNumber(count, normLang),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                    )

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        FilledTonalButton(
                                            onClick = { readingBook = book },
                                            shape = RoundedCornerShape(12.dp),
                                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .minimumInteractiveComponentSize()
                                                .testTag("hadith_book_read_button_${book.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = tr(lang, "বইটি পড়ুন", "Read Book", "किताब पढ़ें"),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(12.dp)) }
            }

            if (audioState.isActive) {
                HadithAudioPlayerBar(
                    audioState = audioState,
                    languageCode = normLang,
                    onTogglePlayPause = onToggleHadithAudioPlayPause,
                    onSpeedSelected = onAudioPlaybackSpeedChanged,
                    onClose = onStopHadithAudio
                )
            }
        }
    }

    shareEntry?.let { entry ->
        DailyShareSheet(
            entry = entry,
            languageCode = lang,
            initialItemType = ShareCardItemType.HADITH,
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
            onDismiss = { shareEntry = null }
        )
    }
}

/**
 * Full-screen Hadith Reading View (v1.20 Feature 5):
 * Displays Arabic + ONLY the selected app language's translation (never other languages' translations),
 * alongside the existing Bangla audio player and single-item share action.
 */
@Composable
private fun HadithReadingView(
    item: DailyHadithItem,
    languageCode: String,
    audioState: HadithAudioState,
    isCached: Boolean,
    onBack: () -> Unit,
    onPlayClick: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSpeedSelected: (AudioPlaybackSpeed) -> Unit,
    onStopAudio: () -> Unit,
    onShareClick: () -> Unit
) {
    val isThisActive = audioState.activeHadithId == item.id
    val book = remember(item.sourceEn) { HadithBook.fromSourceEn(item.sourceEn) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("hadith_reading_view")
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("hadith_reading_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = tr(languageCode, "পিছনে যান", "Back", "वापस जाएं")
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = book.title(languageCode),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.source(languageCode),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onShareClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("hadith_reading_share_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = tr(languageCode, "হাদিস শেয়ার করুন", "Share Hadith", "हदीस शेयर करें")
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(
                        modifier = Modifier.testTag("hadith_reading_source"),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = item.source(languageCode),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        if (item.narrator(languageCode).isNotBlank()) {
                            Text(
                                text = item.narrator(languageCode),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Full Arabic text
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hadith_reading_arabic")
                    ) {
                        Text(
                            text = item.arabic,
                            fontFamily = AmiriFontFamily,
                            fontSize = 24.sp,
                            lineHeight = 40.sp,
                            textAlign = TextAlign.End,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        )
                    }

                    // Strictly selected app language translation ONLY (never other languages)
                    if (languageCode == LANG_HI && !item.hasHindiTranslation) {
                        Text(
                            text = DailyInspirationCatalog.HINDI_FALLBACK_NOTE,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = item.meaning(languageCode),
                        style = MaterialTheme.typography.bodyLarge,
                        lineHeight = 26.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hadith_reading_meaning")
                    )

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onPlayClick,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("hadith_reading_play_button")
                        ) {
                            if (isThisActive && audioState.isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Icon(
                                    imageVector = if (isThisActive && audioState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isThisActive && audioState.isPlaying) {
                                    tr(languageCode, "বিরতি", "Pause", "रोकें")
                                } else if (isCached) {
                                    tr(languageCode, "অডিও শুনুন (অফলাইন)", "Play Audio (Cached)", "ऑडियो सुनें")
                                } else {
                                    tr(languageCode, "বাংলা অডিও শুনুন", "Play Bangla Audio", "बांग्ला ऑडियो सुनें")
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = onShareClick,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tr(languageCode, "শেয়ার", "Share", "शेयर"))
                        }
                    }
                }
            }
        }

        if (audioState.isActive) {
            HadithAudioPlayerBar(
                audioState = audioState,
                languageCode = languageCode,
                onTogglePlayPause = onTogglePlayPause,
                onSpeedSelected = onSpeedSelected,
                onClose = onStopAudio
            )
        }
    }
}

@Composable
private fun HadithRowCard(
    item: DailyHadithItem,
    languageCode: String,
    isPlaying: Boolean,
    isLoading: Boolean,
    isComingSoon: Boolean,
    isCached: Boolean,
    onOpenReadingView: () -> Unit,
    onPlayClick: () -> Unit,
    onShareClick: () -> Unit,
    cardTag: String = "hadith_row_${item.id}"
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onOpenReadingView() }
            .testTag(cardTag),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.source(languageCode),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = item.narrator(languageCode),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onPlayClick,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("hadith_play_${item.id}")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isPlaying) {
                                    tr(languageCode, "বিরতি", "Pause", "रोकें")
                                } else {
                                    tr(languageCode, "বাংলা অডিও শুনুন", "Play Bangla audio", "बांग्ला ऑडियो सुनें")
                                },
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    IconButton(
                        onClick = onShareClick,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("hadith_share_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = tr(languageCode, "হাদিস শেয়ার করুন", "Share Hadith", "हदीस शेयर करें"),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Arabic text
            Text(
                text = item.arabic,
                fontFamily = AmiriFontFamily,
                fontSize = 20.sp,
                lineHeight = 32.sp,
                textAlign = TextAlign.End,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth()
            )

            // Translation strictly in the selected app language ONLY (Feature 2)
            if (languageCode == LANG_HI && !item.hasHindiTranslation) {
                Text(
                    text = DailyInspirationCatalog.HINDI_FALLBACK_NOTE,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = item.meaning(languageCode),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("hadith_row_meaning_${item.id}")
            )

            if (isCached || isComingSoon) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (isComingSoon) Icons.Default.Info else Icons.Default.Headphones,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = if (isComingSoon) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (isComingSoon) {
                            HadithAudioRepository.comingSoonMessage(languageCode)
                        } else {
                            tr(languageCode, "অফলাইন অডিও সংরক্ষিত", "Audio cached offline", "ऑडियो ऑफ़लाइन सहेजा गया")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isComingSoon) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun PlaybackSpeedChipRow(
    selectedSpeed: AudioPlaybackSpeed,
    onSpeedSelected: (AudioPlaybackSpeed) -> Unit,
    tagPrefix: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        AudioPlaybackSpeed.entries.forEach { speed ->
            FilterChip(
                selected = selectedSpeed == speed,
                onClick = { onSpeedSelected(speed) },
                label = {
                    Text(
                        text = speed.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selectedSpeed == speed) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("${tagPrefix}_${speed.label}")
            )
        }
    }
}

@Composable
internal fun HadithAudioPlayerBar(
    audioState: HadithAudioState,
    languageCode: String,
    onTogglePlayPause: () -> Unit,
    onSpeedSelected: (AudioPlaybackSpeed) -> Unit,
    onClose: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 6.dp,
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hadith_audio_player_bar")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (!audioState.statusMessage.isNullOrBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = audioState.statusMessage,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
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
                        text = audioState.sourceTitle(languageCode).ifBlank {
                            tr(languageCode, "হাদিস অডিও", "Hadith Audio", "हदीस ऑडियो")
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (audioState.isFromCache) {
                            tr(languageCode, "বাংলা অডিও • অফলাইন ক্যাশ", "Bangla Audio • Cached offline", "बांग्ला ऑडियो • ऑफ़लाइन कैश")
                        } else {
                            tr(languageCode, "বাংলা হাদিস অডিও", "Bangla Hadith Audio", "बांग्ला हदीस ऑडियो")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!audioState.isComingSoon) {
                        IconButton(
                            onClick = onTogglePlayPause,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .background(MaterialTheme.colorScheme.primary, CircleShape)
                                .testTag("hadith_player_play_pause_button")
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
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("hadith_player_close_button")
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
                tagPrefix = "hadith_player_speed"
            )
        }
    }
}
