package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmiriFontFamily
import com.example.util.LocalAppLanguage
import com.example.util.RuqyahRepository
import com.example.util.tr

/**
 * Feature 7 — Ruqyah Shariah (রুকইয়াহ শারইয়াহ).
 * Displays verified Quranic & Prophetic Ruqyah items following the app's Dua guidance style:
 * Heading -> ফজিলত (Benefit) + When & How -> অনুবাদ (Translation) -> উচ্চারণ (Transliteration) -> আরবি (Arabic) -> Verified Source.
 */
@Composable
fun RuqyahScreen(
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val allItems = remember(context) { RuqyahRepository.loadAll(context) }
    var filter by remember { mutableStateOf("all") }

    val visibleItems = remember(allItems, filter) {
        if (filter == "all") allItems else allItems.filter { it.category == filter }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ruqyah_screen")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("ruqyah_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = tr(lang, "পেছনে যান", "Back", "वापस")
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tr(lang, "রুকইয়াহ শারইয়াহ", "Ruqyah Shariah", "रुक़ियाह शरिया"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = tr(
                        lang,
                        "কুরআন ও সহীহ সুন্নাহ ভিত্তিক আরোগ্য ও সুরক্ষার আমল",
                        "Verified Quranic & Prophetic supplications for healing and protection",
                        "क़ुरआन और सहीह सुन्नत से प्रमाणित रुक़ियाह"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = filter == "all",
                onClick = { filter = "all" },
                label = { Text(tr(lang, "সব", "All", "सभी")) }
            )
            FilterChip(
                selected = filter == "quran",
                onClick = { filter = "quran" },
                label = { Text(tr(lang, "কুরআনের আয়াত", "Quran Verses", "क़ुरआन")) }
            )
            FilterChip(
                selected = filter == "sunnah",
                onClick = { filter = "sunnah" },
                label = { Text(tr(lang, "মাসনূন দোয়া", "Prophetic Duas", "सुन्नत दुआएँ")) }
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("ruqyah_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = tr(lang, "রুকইয়াহ করার সঠিক নিয়ম", "How to Perform Ruqyah", "रुक़ियाह करने का तरीका"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = tr(
                                lang,
                                "১. শিরকমুক্ত খাঁটি তাওহীদ ও আরোগ্যের মালিক একমাত্র আল্লাহ—এই বিশ্বাস রাখুন।\n২. ওযু করে শান্ত মনে কুরআনের আয়াত ও সহীহ হাদিসের দোয়া পড়ুন।\n৩. পড়ার পর হাতের তালুতে বা অসুস্থ স্থানে আলতোভাবে ফুঁ দিয়ে মাসেহ করুন।",
                                "1. Hold firm belief that healing comes from Allah alone.\n2. Perform Wudu and recite the verified Quranic verses and Sunnah duas calmly.\n3. Blow gently onto your palms or the affected area and wipe over it.",
                                "१. पूरा विश्वास रखें कि शिफ़ा केवल अल्लाह की तरफ़ से है।\n२. वुज़ू करके प्रमाणित आयतें और सुन्नत दुआएँ पढ़ें।\n३. हल्के से दम करें।"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            items(visibleItems, key = { it.id }) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // 1. Heading
                        Text(
                            text = item.title(lang),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        // 2. ফজিলত (Benefit) + When & How guidance
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${tr(lang, "ফজিলত", "Benefit", "फ़ज़ीलत")}: ${item.benefit(lang)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "${tr(lang, "কখন পড়বেন", "When", "कब पढ़ें")}: ${item.whenToRead(lang)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${tr(lang, "কীভাবে পড়বেন", "How", "कैसे पढ़ें")}: ${item.howToRead(lang)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // 3. অনুবাদ (Translation)
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = tr(lang, "অনুবাদ", "Translation", "अनुवाद"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = item.translation(lang),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        // 4. উচ্চারণ (Transliteration)
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = tr(lang, "উচ্চারণ", "Transliteration", "उच्चारण"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = item.transliteration(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                        // 5. আরবি (Arabic)
                        Text(
                            text = item.arabic,
                            fontFamily = AmiriFontFamily,
                            fontSize = 24.sp,
                            lineHeight = 40.sp,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Verified Source
                        Text(
                            text = "${tr(lang, "সূত্র", "Source", "स्रोत")}: ${item.source(lang)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
