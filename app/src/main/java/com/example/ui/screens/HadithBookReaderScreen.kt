package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.util.AudioPlaybackSpeed
import com.example.util.BanglaUtils
import com.example.util.BukhariFullCatalogRepository
import com.example.util.DailyHadithItem
import com.example.util.DailyInspirationCatalog
import com.example.util.HadithAudioRepository
import com.example.util.HadithAudioState
import com.example.util.HadithBook
import com.example.util.LANG_BN
import com.example.util.LANG_HI
import com.example.util.normalizeLanguageCode
import com.example.util.tr
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Distraction-free Hadith Book Reader mode (v1.21 Feature 3, enhanced in v1.24).
 *
 * Rules:
 * - Reads all hadiths of [book] in catalog order, continuous scroll, completely offline.
 * - Translation ONLY in the app-selected language (Bangla / English / Hindi) — NO Arabic text at all.
 * - Clean book typography respecting [fontSizeSp] with generous line spacing and clear separators.
 * - In v1.24, Bangla narration audio Play buttons and [HadithAudioPlayerBar] appear ONLY for
 *   books where [HadithBook.bookReaderAudioEnabled] is true (Sahih al-Bukhari only in v1.24).
 */
@Composable
fun HadithBookReaderScreen(
    book: HadithBook,
    languageCode: String,
    fontSizeSp: Int = 20,
    audioState: HadithAudioState = HadithAudioState(),
    onPlayHadithAudio: (DailyHadithItem) -> Unit = {},
    onToggleHadithAudioPlayPause: () -> Unit = {},
    onAudioPlaybackSpeedChanged: (AudioPlaybackSpeed) -> Unit = {},
    onStopHadithAudio: () -> Unit = {},
    onBack: () -> Unit,
    enableFullBukhariCatalog: Boolean = true,
    bukhariCatalogLoader: (suspend (Context, (Float) -> Unit) -> Result<List<DailyHadithItem>>)? = null
) {
    val context = LocalContext.current
    val normLang = normalizeLanguageCode(languageCode)
    val bundledHadiths = remember(book) { DailyInspirationCatalog.hadithsForBook(book) }
    var fullBukhariHadiths by remember(book) { mutableStateOf<List<DailyHadithItem>?>(null) }
    var isDownloadingCatalog by remember(book) { mutableStateOf(false) }
    var catalogDownloadProgress by remember(book) { mutableFloatStateOf(0f) }
    var catalogDownloadFailed by remember(book) { mutableStateOf(false) }
    var catalogRetryTrigger by remember(book) { mutableIntStateOf(0) }

    LaunchedEffect(book, enableFullBukhariCatalog, catalogRetryTrigger) {
        if (book != HadithBook.BUKHARI || !enableFullBukhariCatalog) {
            fullBukhariHadiths = null
            isDownloadingCatalog = false
            catalogDownloadFailed = false
            return@LaunchedEffect
        }
        isDownloadingCatalog = true
        catalogDownloadFailed = false
        catalogDownloadProgress = if (BukhariFullCatalogRepository.isCached(context)) 0.85f else 0.05f
        val loader: suspend (Context, (Float) -> Unit) -> Result<List<DailyHadithItem>> =
            bukhariCatalogLoader ?: { ctx, onProg ->
                BukhariFullCatalogRepository.loadOrDownloadFullBukhari(
                    context = ctx,
                    onProgress = onProg
                )
            }
        val result = loader(context) { p ->
            if (isActive) {
                launch {
                    catalogDownloadProgress = p
                }
            }
        }
        if (!isActive) return@LaunchedEffect
        isDownloadingCatalog = false
        if (result.isSuccess) {
            val loaded = result.getOrDefault(emptyList())
            if (loaded.isNotEmpty()) {
                fullBukhariHadiths = loaded
                catalogDownloadFailed = false
            } else {
                catalogDownloadFailed = true
            }
        } else {
            catalogDownloadFailed = true
        }
    }

    val hadiths = if (book == HadithBook.BUKHARI && !fullBukhariHadiths.isNullOrEmpty()) {
        fullBukhariHadiths!!
    } else {
        bundledHadiths
    }
    val audioEnabled = book.bookReaderAudioEnabled
    val safeFontSp = fontSizeSp.coerceIn(14, 32)
    val bodyLineHeightSp = (safeFontSp * 1.65f)
    val metaFontSp = (safeFontSp - 5).coerceIn(12, 18)

    val languageOnlyBadge = when (normLang) {
        LANG_BN -> "বাংলা অনুবাদ"
        LANG_HI -> "हिन्दी अनुवाद"
        else -> "English Translation"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("hadith_book_reader_screen")
    ) {
        // Minimal editorial top bar — back button + book title + count/language subtitle only
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("hadith_book_reader_top_bar")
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
                        .testTag("hadith_book_reader_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = tr(normLang, "পিছনে যান", "Back", "वापस जाएं")
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = book.title(normLang),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("hadith_book_reader_title")
                    )
                    Text(
                        text = tr(
                            normLang,
                            "${BanglaUtils.toBanglaNumber(hadiths.size)}টি হাদিস • $languageOnlyBadge",
                            "${hadiths.size} hadiths • $languageOnlyBadge",
                            "${BanglaUtils.toHindiNumber(hadiths.size)} हदीसें • $languageOnlyBadge"
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Compact one-time download progress bar when fetching the full 7,563 Bukhari catalog
        if (book == HadithBook.BUKHARI && isDownloadingCatalog) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("book_reader_catalog_download_bar")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudDownload,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        val pct = (catalogDownloadProgress * 100).toInt().coerceIn(0, 100)
                        Text(
                            text = tr(
                                normLang,
                                "পূর্ণ সহিহ বুখারী (৭,৫৬৩ হাদিস) ডাউনলোড হচ্ছে — একবার ডাউনলোড হলে অফলাইনে পড়তে পারবেন (${BanglaUtils.toBanglaNumber(pct)}%)",
                                "Downloading full Sahih al-Bukhari (7,563 hadiths) for offline reading ($pct%)",
                                "पूर्ण सहीह अल-बुख़ारी (७,५६३ हदीसें) ऑफ़लाइन पढ़ने हेतु डाउनलोड हो रही हैं (${BanglaUtils.toHindiNumber(pct)}%)"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    LinearProgressIndicator(
                        progress = { catalogDownloadProgress.coerceIn(0.05f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }
        } else if (book == HadithBook.BUKHARI && catalogDownloadFailed && fullBukhariHadiths == null) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("book_reader_catalog_offline_notice")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = tr(
                            normLang,
                            "অফলাইন মোড: ${BanglaUtils.toBanglaNumber(bundledHadiths.size)}টি হাদিস দেখাচ্ছে। পূর্ণ ৭,৫৬৩ হাদিস পেতে ইন্টারনেট চালু করে চেষ্টা করুন।",
                            "Offline: showing ${bundledHadiths.size} built-in hadiths. Connect to internet to download all 7,563.",
                            "ऑफ़लाइन: ${BanglaUtils.toHindiNumber(bundledHadiths.size)} हदीसें दिख रही हैं। सभी ७,५६३ डाउनलोड करने के लिए इंटरनेट जोड़ें।"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = { catalogRetryTrigger += 1 },
                        modifier = Modifier.testTag("book_reader_catalog_retry_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text(
                            text = tr(normLang, "আবার চেষ্টা", "Retry", "पुनः प्रयास"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Continuous reading scroll centered cleanly on wide screens
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .testTag("hadith_book_reader_list"),
                contentPadding = PaddingValues(horizontal = 22.dp, vertical = 20.dp)
            ) {
                // Book title banner at top of the manuscript
                item(key = "book_reader_intro") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(
                                text = tr(
                                    normLang,
                                    "বই পাঠ মোড • $languageOnlyBadge",
                                    "Book Reader • $languageOnlyBadge",
                                    "पुस्तक पठन मोड • $languageOnlyBadge"
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                        Text(
                            text = book.title(normLang),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        HorizontalDivider(
                            modifier = Modifier
                                .fillMaxWidth(0.35f)
                                .padding(top = 6.dp),
                            thickness = 1.5.dp,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                        )
                    }
                }

                itemsIndexed(hadiths, key = { _, item -> item.id }) { index, item ->
                    val isCached = if (audioEnabled) {
                        remember(item.id, audioState.activeHadithId, audioState.isPlaying, audioState.isFromCache) {
                            HadithAudioRepository.isCached(context, item.id)
                        }
                    } else {
                        false
                    }
                    BookReaderHadithEntry(
                        book = book,
                        item = item,
                        orderNumber = index + 1,
                        languageCode = normLang,
                        fontSizeSp = safeFontSp,
                        bodyLineHeightSp = bodyLineHeightSp,
                        metaFontSp = metaFontSp,
                        audioEnabled = audioEnabled,
                        audioState = audioState,
                        isCached = isCached,
                        onPlayClick = { onPlayHadithAudio(item) }
                    )

                    if (index < hadiths.lastIndex) {
                        BookReaderSeparator(index = index)
                    }
                }

                item(key = "book_reader_end_footer") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 28.dp, bottom = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HorizontalDivider(
                            modifier = Modifier.fillMaxWidth(0.4f),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                        Text(
                            text = tr(
                                normLang,
                                "${book.title(normLang)} সমাপ্ত (${BanglaUtils.toBanglaNumber(hadiths.size)}টি হাদিস)",
                                "End of ${book.title(normLang)} (${hadiths.size} hadiths)",
                                "${book.title(normLang)} समाप्त (${BanglaUtils.toHindiNumber(hadiths.size)} हदीसें)"
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        if (audioEnabled && audioState.isActive) {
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

@Composable
private fun BookReaderHadithEntry(
    book: HadithBook,
    item: DailyHadithItem,
    orderNumber: Int,
    languageCode: String,
    fontSizeSp: Int,
    bodyLineHeightSp: Float,
    metaFontSp: Int,
    audioEnabled: Boolean,
    audioState: HadithAudioState,
    isCached: Boolean,
    onPlayClick: () -> Unit
) {
    val displayNumber = item.bukhariNumber ?: orderNumber
    val numberLabel = when (languageCode) {
        LANG_BN -> "${book.titleBn} • হাদিস ${BanglaUtils.toBanglaNumber(displayNumber)}"
        LANG_HI -> "${book.titleHi} • हदीस ${BanglaUtils.toHindiNumber(displayNumber)}"
        else -> "${book.titleEn} • Hadith #$displayNumber"
    }

    val narratorText = item.narrator(languageCode).trim()
    val sourceLine = if (narratorText.isNotEmpty()) {
        "— ${item.source(languageCode)} • $narratorText"
    } else {
        "— ${item.source(languageCode)}"
    }

    val canShowPlayButton = audioEnabled && item.canPlayBookReaderAudio
    val introHeading = item.intro(languageCode)

    val isThisActive = audioState.activeHadithId == item.id
    val isThisPlaying = isThisActive && audioState.isPlaying
    val isThisLoading = isThisActive && audioState.isLoading

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("book_reader_item_${item.id}"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Book name + hadith number header, with optional Bangla audio Play pill (Bukhari only; hidden on 34 no-Bangla entries)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f, fill = false)
            ) {
                Text(
                    text = numberLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("book_reader_header_${item.id}")
                )
            }

            if (canShowPlayButton) {
                Spacer(modifier = Modifier.size(8.dp))
                val containerColor = if (isThisPlaying || isThisLoading) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.secondaryContainer
                }
                val contentColor = if (isThisPlaying || isThisLoading) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSecondaryContainer
                }
                val buttonLabel = if (isThisPlaying) {
                    tr(languageCode, "বিরতি • বাংলা অডিও", "Pause • বাংলা অডিও", "रोकें • বাংলা অডিও")
                } else {
                    "বাংলা অডিও"
                }
                val a11yDescription = if (isThisPlaying) {
                    tr(
                        languageCode,
                        "বাংলা অডিও বিরতি দিন — হাদিস ${BanglaUtils.toBanglaNumber(displayNumber)}",
                        "Pause Bangla audio for Hadith #$displayNumber",
                        "बांग्ला ऑडियो रोकें — हदीस ${BanglaUtils.toHindiNumber(displayNumber)}"
                    )
                } else {
                    tr(
                        languageCode,
                        "বাংলা অডিও শুনুন — হাদিস ${BanglaUtils.toBanglaNumber(displayNumber)}",
                        "Play Bangla audio for Hadith #$displayNumber",
                        "बांग्ला ऑडियो सुनें — हदीस ${BanglaUtils.toHindiNumber(displayNumber)}"
                    )
                }

                Surface(
                    onClick = onPlayClick,
                    color = containerColor,
                    contentColor = contentColor,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .semantics {
                            role = Role.Button
                            contentDescription = a11yDescription
                        }
                        .testTag("book_reader_play_${item.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (isThisLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(15.dp),
                                strokeWidth = 2.dp,
                                color = contentColor
                            )
                        } else {
                            Icon(
                                imageVector = if (isThisPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = contentColor,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        Text(
                            text = buttonLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = contentColor,
                            maxLines = 1,
                            softWrap = false
                        )
                        if (isCached && !isThisLoading && !isThisPlaying) {
                            Icon(
                                imageVector = Icons.Default.DownloadDone,
                                contentDescription = null,
                                tint = contentColor.copy(alpha = 0.85f),
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }

        if (introHeading.isNotEmpty()) {
            Text(
                text = introHeading,
                fontSize = (safeFontSpForIntro(fontSizeSp)).sp,
                lineHeight = (safeFontSpForIntro(fontSizeSp) * 1.4f).sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("book_reader_intro_${item.id}")
            )
        }

        if (languageCode == LANG_HI && !item.hasHindiTranslation) {
            Text(
                text = DailyInspirationCatalog.HINDI_FALLBACK_NOTE,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Translation ONLY in the selected app language — strictly NO Arabic text
        Text(
            text = item.meaning(languageCode),
            fontSize = fontSizeSp.sp,
            lineHeight = bodyLineHeightSp.sp,
            color = if (languageCode == LANG_BN && item.isNoBanglaText) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onBackground
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("book_reader_translation_${item.id}")
        )

        // Source reference under each hadith
        Text(
            text = sourceLine,
            fontSize = metaFontSp.sp,
            lineHeight = (metaFontSp * 1.45f).sp,
            fontWeight = FontWeight.SemiBold,
            fontStyle = FontStyle.Italic,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp)
                .testTag("book_reader_source_${item.id}")
        )
    }
}

private fun safeFontSpForIntro(bodyFontSp: Int): Int = (bodyFontSp - 4).coerceIn(13, 20)

@Composable
private fun BookReaderSeparator(index: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 22.dp)
            .testTag("book_reader_separator_$index"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.55f))
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
    }
}
