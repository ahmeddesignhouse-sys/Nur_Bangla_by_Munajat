package com.example.ui.screens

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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.util.BanglaUtils
import com.example.util.DailyHadithItem
import com.example.util.DailyInspirationCatalog
import com.example.util.HadithBook
import com.example.util.LANG_BN
import com.example.util.LANG_HI
import com.example.util.normalizeLanguageCode
import com.example.util.tr

/**
 * Distraction-free Hadith Book Reader mode (v1.21 Feature 3).
 *
 * Rules:
 * - Reads all hadiths of [book] in catalog order, continuous scroll, completely offline.
 * - Translation ONLY in the app-selected language (Bangla / English / Hindi) — NO Arabic text at all.
 * - Clean book typography respecting [fontSizeSp] with generous line spacing and clear separators.
 * - Zero audio player or share button clutter.
 */
@Composable
fun HadithBookReaderScreen(
    book: HadithBook,
    languageCode: String,
    fontSizeSp: Int = 20,
    onBack: () -> Unit
) {
    val normLang = normalizeLanguageCode(languageCode)
    val hadiths = remember(book) { DailyInspirationCatalog.hadithsForBook(book) }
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
                    BookReaderHadithEntry(
                        book = book,
                        item = item,
                        orderNumber = index + 1,
                        languageCode = normLang,
                        fontSizeSp = safeFontSp,
                        bodyLineHeightSp = bodyLineHeightSp,
                        metaFontSp = metaFontSp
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
    metaFontSp: Int
) {
    val numberLabel = when (languageCode) {
        LANG_BN -> "${book.titleBn} • হাদিস ${BanglaUtils.toBanglaNumber(orderNumber)}"
        LANG_HI -> "${book.titleHi} • हदीस ${BanglaUtils.toHindiNumber(orderNumber)}"
        else -> "${book.titleEn} • Hadith #$orderNumber"
    }

    val narratorText = item.narrator(languageCode).trim()
    val sourceLine = if (narratorText.isNotEmpty()) {
        "— ${item.source(languageCode)} • $narratorText"
    } else {
        "— ${item.source(languageCode)}"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("book_reader_item_${item.id}"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Book name + hadith number header
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(
                text = numberLabel,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("book_reader_header_${item.id}")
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
            color = MaterialTheme.colorScheme.onBackground,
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
