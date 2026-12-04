package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Surah
import com.example.data.repository.HafeziMushafIndex
import com.example.ui.theme.AmiriFontFamily
import com.example.util.BanglaUtils
import com.example.util.DailyAyahPassage
import com.example.util.LocalAppLanguage
import com.example.util.tr

/**
 * Feature 12 — Hafezi Quran View (হাফেজি কুরআন ভিউ).
 * Arabic-first 30-Para (Juz) / 604-page Mushaf reading mode with parchment or night palette,
 * Juz quick-jump bar, page slider, and optional translation reveal.
 */
@Composable
fun HafeziQuranView(
    surahs: List<Surah>,
    quranDark: Boolean,
    fontSize: Int,
    onQuranDarkModeChanged: (Boolean) -> Unit,
    onQuranFontSizeChanged: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val lang = LocalAppLanguage.current
    var currentPage by remember { mutableIntStateOf(HafeziMushafIndex.MIN_PAGE) }
    var showTranslation by remember { mutableStateOf(false) }

    val pageData = remember(surahs, currentPage) {
        HafeziMushafIndex.buildPage(surahs, currentPage)
    }

    val mushafBg = if (quranDark) Color(0xFF101513) else Color(0xFFFBF6E9)
    val mushafCard = if (quranDark) Color(0xFF18221E) else Color(0xFFFFFDF7)
    val mushafInk = if (quranDark) Color(0xFFEBEFE9) else Color(0xFF1E221D)
    val mushafBorder = if (quranDark) Color(0xFF334B42) else Color(0xFFD5BE8A)
    val mushafAccent = if (quranDark) Color(0xFF81C7A5) else Color(0xFF0E6B47)

    // Group entries on this Mushaf page by Surah in exact order so Surah headers appear cleanly
    val surahSections = remember(pageData) {
        val grouped = mutableListOf<Pair<Surah, MutableList<com.example.data.model.Ayah>>>()
        pageData.entries.forEach { entry ->
            val last = grouped.lastOrNull()
            if (last != null && last.first.number == entry.surah.number) {
                last.second.add(entry.ayah)
            } else {
                grouped.add(entry.surah to mutableListOf(entry.ayah))
            }
        }
        grouped
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(mushafBg)
            .testTag("hafezi_quran_view")
    ) {
        // Top Mushaf header bar
        Surface(
            color = mushafCard,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("hafezi_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = tr(lang, "ফিরে যান", "Back"),
                        tint = mushafInk
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr(lang, "হাফেজি কুরআন ভিউ", "Hafezi Quran Mushaf"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = mushafInk
                    )
                    Text(
                        text = "${tr(lang, "পারা", "Juz")} ${BanglaUtils.formatNumber(pageData.juzNumber, lang)} • ${tr(lang, "পৃষ্ঠা", "Page")} ${BanglaUtils.formatNumber(pageData.pageNumber, lang)} / ${BanglaUtils.formatNumber(HafeziMushafIndex.MAX_PAGE, lang)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = mushafAccent,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                FilterChip(
                    selected = showTranslation,
                    onClick = { showTranslation = !showTranslation },
                    label = { Text(tr(lang, "অনুবাদ", "Meaning")) },
                    modifier = Modifier.testTag("hafezi_toggle_translation")
                )
                IconButton(onClick = { onQuranDarkModeChanged(!quranDark) }) {
                    Icon(
                        imageVector = Icons.Default.DarkMode,
                        contentDescription = tr(lang, "নাইট মোড", "Night Mode"),
                        tint = if (quranDark) mushafAccent else mushafInk
                    )
                }
            }
        }

        // 30-Para (Juz) quick selector strip
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items((1..HafeziMushafIndex.TOTAL_JUZ).toList(), key = { it }) { juzNum ->
                FilterChip(
                    selected = pageData.juzNumber == juzNum,
                    onClick = {
                        currentPage = HafeziMushafIndex.firstPageOfJuz(surahs, juzNum)
                    },
                    label = {
                        Text("${tr(lang, "পারা", "Juz")} ${BanglaUtils.formatNumber(juzNum, lang)}")
                    },
                    modifier = Modifier.testTag("hafezi_juz_$juzNum")
                )
            }
        }

        // Mushaf Page Body
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hafezi_page_card"),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, mushafBorder),
                    colors = CardDefaults.cardColors(containerColor = mushafCard)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        surahSections.forEach { (surah, ayahsOnPage) ->
                            // Ornamental Surah header banner at the top of each Surah section
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = mushafAccent.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, mushafBorder.copy(alpha = 0.7f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${BanglaUtils.formatNumber(surah.number, lang)}. ${surah.displayName(lang)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = mushafAccent
                                    )
                                    Text(
                                        text = surah.nameArabic,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = mushafInk
                                    )
                                }
                            }

                            if (!showTranslation) {
                                // Traditional flowing Hafezi Mushaf Arabic block with verse-end medallions
                                val combinedArabic = remember(ayahsOnPage) {
                                    ayahsOnPage.joinToString("  ") { ayah ->
                                        "${ayah.arabic} ﴿${DailyAyahPassage.toArabicIndicNumber(ayah.number)}﴾"
                                    }
                                }
                                Text(
                                    text = combinedArabic,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = (fontSize + 6).coerceIn(22, 38).sp,
                                    lineHeight = ((fontSize + 6).coerceIn(22, 38) * 1.9f).sp,
                                    color = mushafInk,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    ayahsOnPage.forEach { ayah ->
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "${ayah.arabic} ﴿${DailyAyahPassage.toArabicIndicNumber(ayah.number)}﴾",
                                                fontFamily = AmiriFontFamily,
                                                fontSize = (fontSize + 4).coerceIn(20, 34).sp,
                                                lineHeight = ((fontSize + 4).coerceIn(20, 34) * 1.75f).sp,
                                                color = mushafInk,
                                                textAlign = TextAlign.End,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            Text(
                                                text = "(${BanglaUtils.formatNumber(ayah.number, lang)}) ${ayah.translation(lang)}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = mushafInk.copy(alpha = 0.82f)
                                            )
                                            HorizontalDivider(color = mushafBorder.copy(alpha = 0.35f))
                                        }
                                    }
                                }
                            }
                        }

                        // Page footer number
                        Text(
                            text = "— ${BanglaUtils.formatNumber(pageData.pageNumber, lang)} —",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = mushafAccent,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // Bottom Mushaf Navigation Controls (Prev / Page Slider / Next + Font size)
        Surface(
            color = mushafCard,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { if (currentPage > HafeziMushafIndex.MIN_PAGE) currentPage-- },
                        enabled = currentPage > HafeziMushafIndex.MIN_PAGE,
                        modifier = Modifier.testTag("hafezi_prev_page_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.NavigateBefore,
                            contentDescription = tr(lang, "আগের পৃষ্ঠা", "Previous page")
                        )
                        Text(tr(lang, "পূর্ব", "Prev"))
                    }

                    Slider(
                        value = currentPage.toFloat(),
                        onValueChange = { currentPage = it.toInt().coerceIn(HafeziMushafIndex.MIN_PAGE, HafeziMushafIndex.MAX_PAGE) },
                        valueRange = HafeziMushafIndex.MIN_PAGE.toFloat()..HafeziMushafIndex.MAX_PAGE.toFloat(),
                        modifier = Modifier.weight(1f)
                    )

                    Button(
                        onClick = { if (currentPage < HafeziMushafIndex.MAX_PAGE) currentPage++ },
                        enabled = currentPage < HafeziMushafIndex.MAX_PAGE,
                        modifier = Modifier.testTag("hafezi_next_page_button")
                    ) {
                        Text(tr(lang, "পরবর্তী", "Next"))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.NavigateNext,
                            contentDescription = tr(lang, "পরবর্তী পৃষ্ঠা", "Next page")
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${tr(lang, "ফন্ট", "Font")}: ${BanglaUtils.formatNumber(fontSize, lang)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = mushafInk.copy(alpha = 0.75f)
                    )
                    Slider(
                        value = fontSize.toFloat(),
                        onValueChange = { onQuranFontSizeChanged(it.toInt()) },
                        valueRange = 14f..32f,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
