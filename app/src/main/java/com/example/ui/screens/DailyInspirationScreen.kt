package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.DailyShareSheet
import com.example.ui.theme.AmiriFontFamily
import com.example.util.AudioPlaybackSpeed
import com.example.util.AyahPassageLength
import com.example.util.BanglaUtils
import com.example.util.DailyInspirationCatalog
import com.example.util.DailyInspirationEntry
import com.example.util.LANG_BN
import com.example.util.LANG_HI
import com.example.util.LocalAppLanguage
import com.example.util.QuranReciter
import com.example.util.ShareCardDesign
import com.example.util.ShareCardItemType
import com.example.util.isBanglaLang
import com.example.util.isEnglishLang
import com.example.util.isHindiLang
import com.example.util.normalizeLanguageCode
import com.example.util.tr

@Composable
fun DailyInspirationScreen(
    entries: List<DailyInspirationEntry>,
    nextSlotCountdown: String = "",
    initialShareCardDesignId: String = ShareCardDesign.DEFAULT.name,
    initialAyahPassageLengthId: String = AyahPassageLength.DEFAULT.id,
    initialAudioPlaybackSpeed: Float = AudioPlaybackSpeed.DEFAULT.rate,
    quranReciterId: String = QuranReciter.ALAFASY.id,
    onShareCardDesignChanged: (ShareCardDesign) -> Unit = {},
    onAyahPassageLengthChanged: (AyahPassageLength) -> Unit = {},
    onAudioPlaybackSpeedChanged: (AudioPlaybackSpeed) -> Unit = {},
    onStatusMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    BackHandler(onBack = onBack)

    var selectedDateKey by remember(entries) {
        mutableStateOf(entries.firstOrNull()?.dateKey)
    }
    val activeEntry = entries.find { it.dateKey == selectedDateKey } ?: entries.firstOrNull()
    val previousDays = remember(entries) { entries.drop(1) }
    var shareSheetEntry by remember { mutableStateOf<DailyInspirationEntry?>(null) }
    var shareSheetItemType by remember { mutableStateOf(ShareCardItemType.HADITH) }

    val copyText: (String) -> Unit = { text ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("Nur Bangla Daily", text))
        onStatusMessage(tr(lang, "ক্লিপবোর্ডে কপি করা হয়েছে", "Copied to clipboard"))
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Header Bar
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
                        .testTag("daily_inspiration_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = tr(lang, "ফিরে যান", "Back")
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr(lang, "দৈনিক হাদিস ও আয়াত", "Hadith of the Day & Daily Ayah"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    if (activeEntry != null) {
                        Text(
                            text = "${activeEntry.gregorianDate(lang)} • ${activeEntry.hijriDate(lang)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (activeEntry == null) {
            BoxEmptyDaily(lang)
            return
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Day indicator + Separate single-item Share Hadith & Share Ayah buttons
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = dayLabel(activeEntry.daysAgo, lang),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = {
                                shareSheetItemType = ShareCardItemType.HADITH
                                shareSheetEntry = activeEntry
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("daily_share_hadith_button")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = ShareCardItemType.HADITH.shareActionLabel(lang),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                shareSheetItemType = ShareCardItemType.AYAH
                                shareSheetEntry = activeEntry
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("daily_share_ayah_button")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = ShareCardItemType.AYAH.shareActionLabel(lang),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Slot info + Special-day badge + Live next-slot countdown
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    activeEntry.specialDayLabel(lang)?.let { specialLabel ->
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("daily_screen_special_day_badge")
                        ) {
                            Text(
                                text = "★ $specialLabel",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("daily_screen_slot_countdown_bar")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "${tr(lang, "স্লট", "Slot")}: ${activeEntry.slotLabel(lang)}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (activeEntry.daysAgo == 0 && nextSlotCountdown.isNotBlank()) {
                                Text(
                                    text = nextSlotCountdown,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Full Hadith Card (Arabic + Bangla Meaning + English Meaning)
            item {
                val hadith = activeEntry.hadith
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("daily_hadith_full_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column {
                                    Text(
                                        text = tr(lang, "আজকের হাদিস", "Hadith of the Day"),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = hadith.narrator(lang),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Row {
                                IconButton(
                                    onClick = { copyText(activeEntry.formatShareText(ShareCardItemType.HADITH, lang)) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("daily_hadith_copy_button")
                                ) {
                                    Icon(
                                        Icons.Default.ContentCopy,
                                        contentDescription = tr(lang, "হাদিস কপি করুন", "Copy Hadith"),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        shareSheetItemType = ShareCardItemType.HADITH
                                        shareSheetEntry = activeEntry
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("daily_hadith_card_share_button")
                                ) {
                                    Icon(
                                        Icons.Default.Share,
                                        contentDescription = tr(lang, "হাদিস শেয়ার করুন", "Share Hadith"),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        // Arabic always shown
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = hadith.arabic,
                                fontFamily = AmiriFontFamily,
                                fontSize = 24.sp,
                                lineHeight = 38.sp,
                                textAlign = TextAlign.End,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                            )
                        }

                        if (isHindiLang(lang)) {
                            if (hadith.hasHindiTranslation) {
                                MeaningBlock(
                                    label = "हिन्दी अर्थ",
                                    text = hadith.hindi,
                                    emphasized = true
                                )
                            } else {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = DailyInspirationCatalog.HINDI_FALLBACK_NOTE,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            MeaningBlock(
                                label = tr(lang, "ইংরেজি অর্থ", "English Meaning"),
                                text = hadith.english,
                                emphasized = !hadith.hasHindiTranslation
                            )
                        } else {
                            MeaningBlock(
                                label = tr(lang, "ইংরেজি অর্থ", "English Meaning"),
                                text = hadith.english,
                                emphasized = isEnglishLang(lang)
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            MeaningBlock(
                                label = tr(lang, "বাংলা অর্থ", "Bangla Meaning"),
                                text = hadith.bangla,
                                emphasized = isBanglaLang(lang)
                            )
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "${tr(lang, "সূত্র", "Source")}: ${hadith.source(lang)}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Full Daily Ayah Card (Arabic + Active Language + English/Bangla)
            item {
                val ayah = activeEntry.ayah
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("daily_ayah_full_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = tr(lang, "আজকের আয়াত", "Daily Ayah"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = { copyText(activeEntry.formatShareText(ShareCardItemType.AYAH, lang)) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("daily_ayah_copy_button")
                                ) {
                                    Icon(
                                        Icons.Default.ContentCopy,
                                        contentDescription = tr(lang, "আয়াত কপি করুন", "Copy Ayah"),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        shareSheetItemType = ShareCardItemType.AYAH
                                        shareSheetEntry = activeEntry
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("daily_ayah_card_share_button")
                                ) {
                                    Icon(
                                        Icons.Default.Share,
                                        contentDescription = tr(lang, "আয়াত শেয়ার করুন", "Share Ayah"),
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = ayah.arabic,
                                fontFamily = AmiriFontFamily,
                                fontSize = 24.sp,
                                lineHeight = 38.sp,
                                textAlign = TextAlign.End,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                            )
                        }

                        if (isHindiLang(lang) && ayah.hasHindiTranslation) {
                            MeaningBlock(
                                label = "हिन्दी अनुवाद",
                                text = ayah.hindi,
                                emphasized = true
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            MeaningBlock(
                                label = tr(lang, "ইংরেজি অনুবাদ", "English Translation"),
                                text = ayah.english,
                                emphasized = false
                            )
                        } else {
                            MeaningBlock(
                                label = tr(lang, "ইংরেজি অনুবাদ", "English Translation"),
                                text = ayah.english,
                                emphasized = isEnglishLang(lang)
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            MeaningBlock(
                                label = tr(lang, "বাংলা অনুবাদ", "Bangla Translation"),
                                text = ayah.bangla,
                                emphasized = isBanglaLang(lang)
                            )
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "${tr(lang, "সূত্র", "Source")}: ${ayah.source(lang)}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Previous 7 Days Archive
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = tr(lang, "বিগত ৭ দিনের হাদিস ও আয়াত", "Previous Days (Last 7 Days)"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Allow jumping back to Today if currently viewing a past day
            if (activeEntry.daysAgo > 0 && entries.isNotEmpty()) {
                val todayItem = entries.first()
                item {
                    PreviousDayRowCard(
                        entry = todayItem,
                        selected = false,
                        languageCode = lang,
                        onClick = { selectedDateKey = todayItem.dateKey }
                    )
                }
            }

            items(previousDays, key = { it.dateKey }) { pastEntry ->
                PreviousDayRowCard(
                    entry = pastEntry,
                    selected = pastEntry.dateKey == activeEntry.dateKey,
                    languageCode = lang,
                    onClick = { selectedDateKey = pastEntry.dateKey }
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    shareSheetEntry?.let { entry ->
        DailyShareSheet(
            entry = entry,
            languageCode = lang,
            initialItemType = shareSheetItemType,
            initialDesignId = initialShareCardDesignId,
            initialAyahPassageLengthId = initialAyahPassageLengthId,
            initialPlaybackSpeed = AudioPlaybackSpeed.fromRate(initialAudioPlaybackSpeed),
            quranReciterId = quranReciterId,
            onDesignSelected = onShareCardDesignChanged,
            onAyahPassageLengthSelected = onAyahPassageLengthChanged,
            onPlaybackSpeedSelected = onAudioPlaybackSpeedChanged,
            onStatusMessage = onStatusMessage,
            onDismiss = { shareSheetEntry = null }
        )
    }
}

@Composable
private fun MeaningBlock(
    label: String,
    text: String,
    emphasized: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = if (emphasized) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (emphasized) FontWeight.Medium else FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun PreviousDayRowCard(
    entry: DailyInspirationEntry,
    selected: Boolean,
    languageCode: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("previous_day_item_${entry.daysAgo}"),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dayLabel(entry.daysAgo, languageCode),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = entry.gregorianDate(languageCode),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "• ${entry.hadith.meaning(languageCode)}",
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${entry.hadith.source(languageCode)}  •  ${entry.ayah.source(languageCode)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun BoxEmptyDaily(lang: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = tr(lang, "দৈনিক হাদিস ও আয়াত লোড হচ্ছে...", "Loading Daily Hadith & Ayah..."),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun dayLabel(daysAgo: Int, lang: String): String {
    return when (daysAgo) {
        0 -> tr(lang, "আজ", "Today", "आज")
        1 -> tr(lang, "গতকাল", "Yesterday", "कल")
        else -> when (normalizeLanguageCode(lang)) {
            LANG_BN -> "${BanglaUtils.toBanglaNumber(daysAgo)} দিন আগে"
            LANG_HI -> "${BanglaUtils.toHindiNumber(daysAgo)} दिन पहले"
            else -> "$daysAgo days ago"
        }
    }
}
