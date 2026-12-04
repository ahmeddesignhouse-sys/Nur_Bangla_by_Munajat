package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.WaqtType
import com.example.ui.theme.AmiriFontFamily
import com.example.util.BanglaUtils
import com.example.util.CommonPrayerMistake
import com.example.util.LocalAppLanguage
import com.example.util.PrayerGuideCatalog
import com.example.util.PrayerGuideGender
import com.example.util.PrayerGuideImageRepository
import com.example.util.PrayerGuideImageResult
import com.example.util.PrayerLessonStep
import com.example.util.PrayerPostureImage
import com.example.util.PrayerRecitationItem
import com.example.util.tr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Beginner-friendly step-by-step Prayer Guide screen for a selected daily prayer ([waqt]).
 * Lives exclusively in the Prayer tab — opened via the "কীভাবে পড়বেন" button on each prayer row.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrayerGuideScreen(
    waqt: WaqtType,
    selectedGender: PrayerGuideGender,
    onGenderChanged: (PrayerGuideGender) -> Unit,
    onBack: () -> Unit,
    imageNetworkFetcher: ((String) -> Pair<Int, ByteArray?>)? = null
) {
    val lang = LocalAppLanguage.current
    val context = LocalContext.current
    val guideInfo = remember(waqt) { PrayerGuideCatalog.guideInfoFor(waqt) }
    val recitations = remember(waqt) { PrayerGuideCatalog.recitationsFor(waqt) }
    val rakatDifferences = remember(waqt) { PrayerGuideCatalog.rakatDifferencesFor(waqt) }

    // Pre-warm disk cache for all 7 postures of the chosen gender so subsequent offline views work smoothly
    LaunchedEffect(selectedGender) {
        withContext(Dispatchers.IO) {
            PrayerPostureImage.entries.forEach { posture ->
                PrayerGuideImageRepository.fetchOrGetCachedImage(
                    context = context,
                    posture = posture,
                    gender = selectedGender,
                    networkFetcher = imageNetworkFetcher
                )
            }
        }
    }

    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("prayer_guide_screen_${waqt.key}")
    ) {
        // Top Header + Persisted Man / Woman Toggle
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("prayer_guide_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = tr(lang, "পেছনে যান", "Go back", "पीछे जाएं")
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr(
                                lang,
                                "${waqt.titleBn} — কীভাবে পড়বেন",
                                "How to Pray ${waqt.titleEn}",
                                "${waqt.titleHi} — कैसे पढ़ें"
                            ),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = tr(
                                lang,
                                "নতুনদের জন্য ধাপে ধাপে সহজ নামাজ শিক্ষা (হানাফি)",
                                "Beginner step-by-step prayer guide (Hanafi)",
                                "शुरुआती लोगों के लिए चरण-दर-चरण नमाज़ गाइड (हनफ़ी)"
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // পুরুষ / মহিলা (Man / Woman) toggle — switches ALL posture illustrations & saves preference
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp)
                        .testTag("prayer_guide_gender_toggle"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PrayerGuideGender.entries.forEach { gender ->
                        val isSelected = selectedGender == gender
                        Surface(
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                            },
                            shape = RoundedCornerShape(14.dp),
                            border = if (isSelected) null else BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .minimumInteractiveComponentSize()
                                .clickable { onGenderChanged(gender) }
                                .testTag("prayer_guide_gender_${gender.key}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = gender.label(lang),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("prayer_guide_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Section 1: Hanafi Rakat Structure & Per-Prayer Notes
            item(key = "rakat_structure") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("prayer_guide_rakat_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = tr(
                                    lang,
                                    "${waqt.titleBn} নামাজের রাকাত (মোট ${BanglaUtils.toBanglaNumber(guideInfo.totalRakats)} রাকাত)",
                                    "${waqt.titleEn} Rakat Structure (Total ${guideInfo.totalRakats} Rakats)",
                                    "${waqt.titleHi} की रकातें (कुल ${BanglaUtils.toHindiNumber(guideInfo.totalRakats)} रकात)"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            guideInfo.rakatParts.forEach { part ->
                                Surface(
                                    color = if (part.isFardOrWajib) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    border = if (part.isFardOrWajib) null else BorderStroke(
                                        1.dp,
                                        MaterialTheme.colorScheme.outlineVariant
                                    )
                                ) {
                                    Text(
                                        text = part.label(lang),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (part.isFardOrWajib) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = guideInfo.note(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Section 2: Wudu in Brief (6 Ordered Steps)
            item(key = "wudu_brief") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("prayer_guide_wudu_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.WaterDrop,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = tr(
                                    lang,
                                    "সংক্ষেপে অযু করার নিয়ম (৬ ধাপ)",
                                    "Wudu in Brief (6 Ordered Steps)",
                                    "संक्षिप्त वुज़ू का तरीका (६ चरण)"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        PrayerGuideCatalog.wuduSteps.forEach { step ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = BanglaUtils.formatNumber(step.number, lang),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = step.title(lang),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = step.detail(lang),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = PrayerGuideCatalog.wuduTip(lang),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }

            // Section 3: Niyyah (Intention)
            item(key = "niyyah_section") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("prayer_guide_niyyah_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = tr(
                                    lang,
                                    "নিয়ত (অন্তরের সংকল্প)",
                                    "Niyyah (Intention)",
                                    "नीयत (दिल का इरादा)"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = PrayerGuideCatalog.niyyahExplanation(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = guideInfo.niyyahExample(lang),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            // Section 4 Header: 10 Numbered Lesson Steps
            item(key = "steps_header") {
                Text(
                    text = tr(
                        lang,
                        "ধাপে ধাপে নামাজ পড়ার ১০টি নিয়ম (${selectedGender.label(lang)})",
                        "10 Step-by-Step Prayer Lessons (${selectedGender.label(lang)})",
                        "नमाज़ पढ़ने के १० आसान चरण (${selectedGender.label(lang)})"
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(PrayerGuideCatalog.lessonSteps, key = { it.id }) { step ->
                PrayerLessonStepCard(
                    step = step,
                    gender = selectedGender,
                    lang = lang,
                    imageNetworkFetcher = imageNetworkFetcher
                )
            }

            // Section 5: Verified Recitations (Arabic + Transliteration + Meaning; Dua Qunut ONLY in Isha)
            item(key = "recitations_header") {
                Column(
                    modifier = Modifier.padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = tr(
                            lang,
                            "নামাজের তাসবীহ, সূরা ও দোয়াসমূহ",
                            "Prayer Recitations (Arabic, Transliteration & Meaning)",
                            "नमाज़ की सूरह, तस्बीह और दुआएं"
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (waqt == WaqtType.ISHA) {
                            tr(
                                lang,
                                "এশার বিতর নামাজের পূর্ণ দোয়া কুনূতসহ সকল প্রমাণিত পাঠ।",
                                "Includes full Dua Qunut for Isha's Witr prayer along with all verified recitations.",
                                "इशा की वित्र नमाज़ की पूरी दुआ क़ुनूत सहित सभी प्रामाणिक पाठ।"
                            )
                        } else {
                            tr(
                                lang,
                                "${waqt.titleBn} নামাজের সকল প্রমাণিত সূরা, তাসবীহ ও দোয়া।",
                                "All verified recitations needed for ${waqt.titleEn} prayer.",
                                "${waqt.titleHi} की नमाज़ के सभी प्रामाणिक पाठ।"
                            )
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(recitations, key = { it.id }) { recitation ->
                PrayerRecitationCard(recitation = recitation, lang = lang)
            }

            // Section 6: What Changes Between Rakats
            item(key = "rakat_changes_section") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("prayer_guide_rakat_changes_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = tr(
                                    lang,
                                    "রাকাত ভেদে যা পরিবর্তন হয়",
                                    "What Changes Between Rakats",
                                    "रकात के अनुसार क्या बदलता है"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        rakatDifferences.forEachIndexed { idx, diff ->
                            if (idx > 0) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = diff.title(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = diff.detail(lang),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Section 7: Common Mistakes (5 Items)
            item(key = "common_mistakes_section") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("prayer_guide_common_mistakes_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.28f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.WarningAmber,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = tr(
                                    lang,
                                    "সাধারণ ৫টি ভুল ও সংশোধন",
                                    "5 Common Mistakes to Avoid",
                                    "५ आम गलतियां और उनका सुधार"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        PrayerGuideCatalog.commonMistakes.forEach { mistake ->
                            CommonMistakeRow(mistake = mistake, lang = lang)
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun PrayerLessonStepCard(
    step: PrayerLessonStep,
    gender: PrayerGuideGender,
    lang: String,
    imageNetworkFetcher: ((String) -> Pair<Int, ByteArray?>)?
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("prayer_guide_step_${step.number}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = BanglaUtils.formatNumber(step.number, lang),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
                Text(
                    text = step.title(lang),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }

            // Hosted & Disk-Cached Posture Illustration (switches immediately on Man / Woman toggle)
            PrayerGuideIllustrationBox(
                stepNumber = step.number,
                posture = step.postureImage,
                gender = gender,
                lang = lang,
                imageNetworkFetcher = imageNetworkFetcher
            )

            Text(
                text = step.body(lang),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = step.postureNote(gender, lang),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun PrayerGuideIllustrationBox(
    stepNumber: Int,
    posture: PrayerPostureImage,
    gender: PrayerGuideGender,
    lang: String,
    imageNetworkFetcher: ((String) -> Pair<Int, ByteArray?>)?
) {
    val context = LocalContext.current
    var bitmap by remember(posture, gender) { mutableStateOf<Bitmap?>(null) }
    var isLoading by remember(posture, gender) { mutableStateOf(true) }
    var fromCache by remember(posture, gender) { mutableStateOf(false) }
    var loadFailed by remember(posture, gender) { mutableStateOf(false) }
    var retryTick by remember(posture, gender) { mutableIntStateOf(0) }

    val expectedFileName = remember(posture, gender) {
        PrayerGuideImageRepository.fileNameFor(posture, gender)
    }

    LaunchedEffect(posture, gender, retryTick) {
        isLoading = true
        loadFailed = false
        val (decoded, result) = PrayerGuideImageRepository.loadOrFetchBitmap(
            context = context,
            posture = posture,
            gender = gender,
            networkFetcher = imageNetworkFetcher
        )
        bitmap = decoded
        fromCache = (result as? PrayerGuideImageResult.Success)?.fromCache == true
        loadFailed = decoded == null
        isLoading = false
    }

    val caption = posture.caption(gender, lang)
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("prayer_guide_step_image_${stepNumber}_${gender.key}")
            .semantics { contentDescription = "$caption ($expectedFileName)" }
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .background(Color(0xFFF7F4EC)),
                contentAlignment = Alignment.Center
            ) {
                val loadedBitmap = bitmap
                when {
                    loadedBitmap != null -> {
                        Image(
                            bitmap = loadedBitmap.asImageBitmap(),
                            contentDescription = caption,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("prayer_guide_loaded_bitmap_${stepNumber}_${gender.key}")
                        )
                        if (fromCache) {
                            Surface(
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CloudDone,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = tr(lang, "অফলাইন সংরক্ষিত", "Saved offline", "ऑफ़लाइन सहेजा गया"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                    isLoading -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(28.dp),
                                strokeWidth = 2.5.dp
                            )
                            Text(
                                text = tr(lang, "চিত্র লোড হচ্ছে...", "Loading illustration...", "चित्र लोड हो रहा है..."),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    loadFailed -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = tr(
                                    lang,
                                    "চিত্রটি প্রথমবার লোড করতে ইন্টারনেট প্রয়োজন (এরপর অফলাইনে দেখাবে)",
                                    "Connect once to load and cache this illustration for offline use",
                                    "पहली बार चित्र लोड करने के लिए इंटरनेट आवश्यक है (बाद में ऑफ़लाइन दिखेगा)"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(onClick = { retryTick++ }) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(tr(lang, "আবার চেষ্টা করুন", "Retry", "पुनः प्रयास करें"))
                            }
                        }
                    }
                }
            }
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun PrayerRecitationCard(
    recitation: PrayerRecitationItem,
    lang: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("prayer_guide_recitation_${recitation.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = recitation.title(lang),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
            }
            Text(
                text = recitation.whenRecited(lang),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = recitation.arabic,
                    fontFamily = AmiriFontFamily,
                    fontSize = 22.sp,
                    lineHeight = 38.sp,
                    textAlign = TextAlign.End,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                )
            }

            Text(
                text = recitation.transliteration,
                style = MaterialTheme.typography.bodyMedium,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.secondary
            )

            Text(
                text = recitation.meaning(lang),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun CommonMistakeRow(
    mistake: CommonPrayerMistake,
    lang: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("prayer_guide_mistake_${mistake.number}"),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(MaterialTheme.colorScheme.error.copy(alpha = 0.16f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = BanglaUtils.formatNumber(mistake.number, lang),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.error
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = mistake.title(lang),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = mistake.fix(lang),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
