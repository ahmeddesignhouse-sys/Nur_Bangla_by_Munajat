package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.util.BanglaUtils
import com.example.util.LocalAppLanguage
import com.example.util.QuranLearningLesson
import com.example.util.QuranLearningRepository
import com.example.util.QuranLearningStage
import com.example.util.tr

/**
 * Feature 9 — Quran Learning / Noorani Qaida (কুরআন শিখুন / নূরানী কায়েদা).
 * Structured Bangla & English step-by-step lessons with completion progress tracking.
 */
@Composable
fun QuranLearningScreen(
    completedLessonIds: Set<String>,
    onToggleLessonCompleted: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val allLessons = remember(context) { QuranLearningRepository.loadLessons(context) }

    var selectedStage by remember { mutableStateOf<QuranLearningStage?>(null) }
    var expandedLessonId by remember { mutableStateOf<String?>(allLessons.firstOrNull()?.id) }

    val visibleLessons = remember(allLessons, selectedStage) {
        if (selectedStage == null) allLessons else allLessons.filter { it.stage == selectedStage }
    }
    val completedCount = remember(allLessons, completedLessonIds) {
        allLessons.count { it.id in completedLessonIds }
    }
    val progressFraction = if (allLessons.isEmpty()) 0f else completedCount.toFloat() / allLessons.size.toFloat()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("quran_learning_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("quran_learning_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = tr(lang, "ফিরে যান", "Back")
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr(lang, "কুরআন শিখুন (নূরানী কায়েদা)", "Learn Quran (Noorani Qaida)"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = tr(
                            lang,
                            "হরফ, মাখরাজ, হরকত ও তাজবীদের ধাপে ধাপে পাঠ",
                            "Step-by-step Arabic letters, Makhraj, vowels & Tajweed"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Progress summary card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quran_learning_progress_card"),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                ),
                shape = RoundedCornerShape(18.dp)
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
                        Text(
                            text = tr(lang, "শেখার অগ্রগতি", "Learning Progress"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "${BanglaUtils.formatNumber(completedCount, lang)} / ${BanglaUtils.formatNumber(allLessons.size, lang)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                    )
                }
            }
        }

        // Stage filter chips
        item {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedStage == null,
                        onClick = { selectedStage = null },
                        label = { Text(tr(lang, "সব পাঠ", "All Lessons")) },
                        modifier = Modifier.testTag("quran_learning_stage_all")
                    )
                }
                items(QuranLearningStage.entries, key = { it.name }) { stage ->
                    FilterChip(
                        selected = selectedStage == stage,
                        onClick = { selectedStage = stage },
                        label = { Text(stage.label(lang)) },
                        modifier = Modifier.testTag("quran_learning_stage_${stage.name.lowercase()}")
                    )
                }
            }
        }

        items(visibleLessons, key = { it.id }) { lesson ->
            val isCompleted = lesson.id in completedLessonIds
            val isExpanded = expandedLessonId == lesson.id
            QuranLearningLessonCard(
                lesson = lesson,
                lang = lang,
                isCompleted = isCompleted,
                isExpanded = isExpanded,
                onToggleExpand = {
                    expandedLessonId = if (isExpanded) null else lesson.id
                },
                onToggleCompleted = { onToggleLessonCompleted(lesson.id) }
            )
        }
    }
}

@Composable
private fun QuranLearningLessonCard(
    lesson: QuranLearningLesson,
    lang: String,
    isCompleted: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onToggleCompleted: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quran_learning_lesson_${lesson.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = if (isCompleted) {
                        tr(lang, "সম্পন্ন", "Completed")
                    } else {
                        tr(lang, "বাকি", "Not completed")
                    },
                    tint = if (isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${tr(lang, "পাঠ", "Lesson")} ${BanglaUtils.formatNumber(lesson.stepNumber, lang)} • ${lesson.stage.label(lang)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = lesson.title(lang),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (isExpanded) tr(lang, "সংকুচিত করুন", "Collapse") else tr(lang, "বিস্তারিত", "Expand")
                )
            }

            Text(
                text = lesson.summary(lang),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (isExpanded) {
                HorizontalDivider()
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    lesson.items.forEach { item ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = item.arabic,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 28.sp,
                                    lineHeight = 42.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = item.translit(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = item.note(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))
                if (isCompleted) {
                    OutlinedButton(
                        onClick = onToggleCompleted,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quran_learning_complete_${lesson.id}")
                    ) {
                        Text(tr(lang, "পাঠটি সম্পন্ন হয়েছে ✓ (পরিবর্তন করুন)", "Lesson Completed ✓ (Mark Unread)"))
                    }
                } else {
                    Button(
                        onClick = onToggleCompleted,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quran_learning_complete_${lesson.id}")
                    ) {
                        Text(tr(lang, "পাঠটি সম্পন্ন হিসেবে চিহ্নিত করুন", "Mark Lesson Completed"))
                    }
                }
            }
        }
    }
}
