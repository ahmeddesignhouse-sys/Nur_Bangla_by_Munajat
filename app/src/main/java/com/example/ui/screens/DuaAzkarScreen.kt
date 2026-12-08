package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DuaCategory
import com.example.data.model.DuaItem
import com.example.data.repository.DuaRepository
import com.example.ui.components.DailyShareSheet
import com.example.ui.theme.AmiriFontFamily
import com.example.util.AudioPlaybackSpeed
import com.example.util.AyahPassageLength
import com.example.util.BanglaUtils
import com.example.util.DailyInspirationCatalog
import com.example.util.LocalAppLanguage
import com.example.util.QuranReciter
import com.example.util.ShareCardDesign
import com.example.util.ShareCardItemType
import com.example.util.tr
import java.util.Calendar

@Composable
fun DuaAzkarScreen(
    favoriteDuaIds: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onStatusMessage: (String) -> Unit,
    onBack: () -> Unit,
    hijriDayOffset: Int = 0,
    initialShareCardDesignId: String = ShareCardDesign.DEFAULT.name,
    initialAyahPassageLengthId: String = AyahPassageLength.DEFAULT.id,
    initialAudioPlaybackSpeed: Float = AudioPlaybackSpeed.DEFAULT.rate,
    quranReciterId: String = QuranReciter.ALAFASY.id,
    onShareCardDesignChanged: (ShareCardDesign) -> Unit = {},
    onAyahPassageLengthChanged: (AyahPassageLength) -> Unit = {},
    onAudioPlaybackSpeedChanged: (AudioPlaybackSpeed) -> Unit = {},
    onOpenVideoPreview: (VideoPreviewRequest) -> Unit = {}
) {
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val repository = remember(context) { DuaRepository(context) }

    var allDuas by remember { mutableStateOf<List<DuaItem>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<DuaCategory?>(null) }
    var favoritesOnly by remember { mutableStateOf(false) }
    var showTransliteration by remember { mutableStateOf(true) }
    var shareDuaItem by remember { mutableStateOf<DuaItem?>(null) }

    val todayShareEntry = remember(hijriDayOffset) {
        DailyInspirationCatalog.forDate(
            calendar = Calendar.getInstance(DailyInspirationCatalog.DHAKA_TIMEZONE),
            hijriDayOffset = hijriDayOffset
        )
    }

    LaunchedEffect(repository) {
        allDuas = repository.loadAllDuas()
    }

    val filteredDuas = remember(allDuas, searchQuery, selectedCategory, favoritesOnly, favoriteDuaIds) {
        repository.filterDuas(
            allDuas = allDuas,
            query = searchQuery,
            selectedCategory = selectedCategory,
            favoritesOnly = favoritesOnly,
            favoriteIds = favoriteDuaIds
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 6.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("dua_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = tr(lang, "পিছনে যান", "Back")
                    )
                }
                Column {
                    Text(
                        text = tr(lang, "দোয়া ও আজকার", "Dua & Azkar"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = tr(
                            lang,
                            "${BanglaUtils.formatNumber(allDuas.size, false)}টি মাসনুন দোয়া ও জিকির",
                            "${allDuas.size} Authentic Supplications & Adhkar",
                            "${BanglaUtils.toHindiNumber(allDuas.size)} मसनून दुआ और ज़िक्र"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            FilterChip(
                selected = showTransliteration,
                onClick = { showTransliteration = !showTransliteration },
                label = {
                    Text(
                        text = tr(lang, "উচ্চারণ", "Translit."),
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                modifier = Modifier
                    .padding(end = 8.dp)
                    .testTag("dua_translit_toggle")
            )
        }

        // Search Field
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    tr(
                        lang,
                        "দোয়া খুঁজুন (যেমন: সকাল, সফর, ইফতার, বিপদ)...",
                        "Search duas (e.g., Morning, Travel, Iftar, Hardship)..."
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
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("dua_search_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Category Filter Row (All + Favorites + Categories)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedCategory == null && !favoritesOnly,
                    onClick = {
                        selectedCategory = null
                        favoritesOnly = false
                    },
                    label = { Text(tr(lang, "সবগুলো", "All")) },
                    modifier = Modifier.testTag("dua_cat_all")
                )
            }
            item {
                FilterChip(
                    selected = favoritesOnly,
                    onClick = {
                        favoritesOnly = !favoritesOnly
                        if (favoritesOnly) selectedCategory = null
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text(
                            "${tr(lang, "প্রিয়", "Favorites")} (${BanglaUtils.formatNumber(favoriteDuaIds.size, lang)})"
                        )
                    },
                    modifier = Modifier.testTag("dua_cat_favorites")
                )
            }
            items(DuaCategory.entries, key = { it.key }) { cat ->
                FilterChip(
                    selected = selectedCategory == cat && !favoritesOnly,
                    onClick = {
                        favoritesOnly = false
                        selectedCategory = if (selectedCategory == cat) null else cat
                    },
                    label = { Text(cat.title(lang)) },
                    modifier = Modifier.testTag("dua_cat_${cat.key}")
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (filteredDuas.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (favoritesOnly) {
                        tr(
                            lang,
                            "এখনো কোনো দোয়া বুকমার্ক করা হয়নি। যেকোনো দোয়ার বুকমার্ক আইকনে ট্যাপ করে সংরক্ষণ করুন।",
                            "No bookmarked duas yet. Tap the bookmark icon on any dua to save it here."
                        )
                    } else {
                        tr(
                            lang,
                            "আপনার অনুসন্ধানের সাথে মিলে এমন কোনো দোয়া পাওয়া যায়নি।",
                            "No duas matched your search."
                        )
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredDuas, key = { it.id }) { dua ->
                    val isFav = favoriteDuaIds.contains(dua.id)
                    DuaCard(
                        dua = dua,
                        languageCode = lang,
                        isFavorite = isFav,
                        showTransliteration = showTransliteration,
                        onToggleFavorite = { onToggleFavorite(dua.id) },
                        onCopy = {
                            val textToCopy = todayShareEntry.formatShareText(
                                itemType = ShareCardItemType.DUA,
                                lang = lang,
                                duaItem = dua
                            )
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText(dua.title(lang), textToCopy))
                            onStatusMessage(
                                tr(lang, "দোয়া কপি করা হয়েছে", "Dua copied to clipboard", "दुआ क्लिपबोर्ड पर कॉपी की गई")
                            )
                        },
                        onShare = {
                            shareDuaItem = dua
                        }
                    )
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }

    // Feature 3 (v1.20): Full Dua Share Sheet (Text + Image Card + Scrolling Video + all platforms + hashtags)
    shareDuaItem?.let { dua ->
        DailyShareSheet(
            entry = todayShareEntry,
            languageCode = lang,
            initialItemType = ShareCardItemType.DUA,
            duaItem = dua,
            initialDesignId = initialShareCardDesignId,
            initialAyahPassageLengthId = initialAyahPassageLengthId,
            initialPlaybackSpeed = AudioPlaybackSpeed.fromRate(initialAudioPlaybackSpeed),
            initialPlaybackSpeedRate = AudioPlaybackSpeed.sanitizeRate(initialAudioPlaybackSpeed),
            quranReciterId = quranReciterId,
            onDesignSelected = onShareCardDesignChanged,
            onAyahPassageLengthSelected = onAyahPassageLengthChanged,
            onPlaybackSpeedSelected = onAudioPlaybackSpeedChanged,
            onOpenVideoPreview = onOpenVideoPreview,
            onStatusMessage = onStatusMessage,
            onDismiss = { shareDuaItem = null }
        )
    }
}

/**
 * Dua & Azkar entry card strictly following v1.20 Feature 2(b) display order:
 * (1) Heading (category + title)
 * (2) ফজিলত (Benefit, right under the heading when verified)
 * (3) অনুবাদ (Translation in app-selected language)
 * (4) উচ্চারণ (Transliteration in app-selected language script)
 * (5) আরবি (Arabic text)
 * (6) When / How practical guidance
 * (7) Reference
 */
@Composable
internal fun DuaCard(
    dua: DuaItem,
    languageCode: String,
    isFavorite: Boolean,
    showTransliteration: Boolean,
    onToggleFavorite: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dua_card_${dua.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // (1) Heading (category badge + dua title)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dua_heading_${dua.id}"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = dua.category.title(languageCode),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = dua.title(languageCode),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("dua_fav_${dua.id}")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = if (isFavorite) {
                            tr(languageCode, "বুকমার্ক সরান", "Remove bookmark", "बुकमार्क हटाएं")
                        } else {
                            tr(languageCode, "বুকমার্ক করুন", "Bookmark dua", "दुआ बुकमार्क करें")
                        },
                        tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // (2) ফজিলত / Benefit right under the heading (only renders verified non-blank benefit)
            val benefitText = dua.benefit(languageCode)
            if (benefitText.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.36f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dua_benefit_${dua.id}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = tr(languageCode, "ফজিলত", "Benefit", "फ़ज़ीलत"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = benefitText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // (3) অনুবাদ / Translation in the app-selected language
            Text(
                text = dua.meaning(languageCode),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dua_meaning_${dua.id}")
            )

            // (4) উচ্চারণ / Transliteration in the app-selected language script
            val localizedTransliteration = dua.transliteration(languageCode)
            if (showTransliteration && localizedTransliteration.isNotBlank()) {
                Text(
                    text = localizedTransliteration,
                    style = MaterialTheme.typography.bodyMedium,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dua_transliteration_${dua.id}")
                )
            }

            // (5) আরবি / Arabic text
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dua_arabic_${dua.id}"),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = dua.arabic,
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

            // (6) Verified When / How practical guidance (kept from v1.19; only renders non-blank fields)
            if (dua.hasWhenOrHow(languageCode)) {
                val whenText = dua.whenToRead(languageCode)
                val howText = dua.howToDo(languageCode)
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dua_guidance_${dua.id}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (whenText.isNotBlank()) {
                            DuaGuidanceLine(
                                label = tr(languageCode, "কখন পড়বেন", "When", "कब पढ़ें"),
                                body = whenText,
                                modifier = Modifier.testTag("dua_when_${dua.id}")
                            )
                        }
                        if (howText.isNotBlank()) {
                            DuaGuidanceLine(
                                label = tr(languageCode, "কীভাবে আমল করবেন", "How", "कैसे अमल करें"),
                                body = howText,
                                modifier = Modifier.testTag("dua_how_${dua.id}")
                            )
                        }
                    }
                }
            }

            // (7) Reference at the bottom
            if (dua.reference(languageCode).isNotBlank()) {
                Text(
                    text = "${tr(languageCode, "সূত্র", "Reference", "संदर्भ")}: ${dua.reference(languageCode)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dua_reference_${dua.id}")
                )
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onCopy,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dua_copy_${dua.id}")
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr(languageCode, "কপি করুন", "Copy", "कॉपी करें"))
                }
                OutlinedButton(
                    onClick = onShare,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dua_share_${dua.id}")
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr(languageCode, "শেয়ার করুন", "Share", "शेयर करें"))
                }
            }
        }
    }
}

@Composable
private fun DuaGuidanceLine(
    label: String,
    body: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

