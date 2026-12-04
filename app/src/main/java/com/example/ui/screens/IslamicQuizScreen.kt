package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.util.BanglaUtils
import com.example.util.IslamicQuizRepository
import com.example.util.LocalAppLanguage
import com.example.util.QuizCategory
import com.example.util.tr

/**
 * Feature 5 — Islamic Quiz (ইসলামিক কুইজ).
 * Verified questions only across Quran, Hadith, Seerah, Fiqh, and Daily Life.
 * Wrong answers immediately show the correct answer together with its authentic source.
 */
@Composable
fun IslamicQuizScreen(
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val allQuestions = remember(context) { IslamicQuizRepository.loadQuestions(context) }

    var selectedCategory by remember { mutableStateOf(QuizCategory.ALL) }
    val questions = remember(allQuestions, selectedCategory) {
        IslamicQuizRepository.filterByCategory(allQuestions, selectedCategory)
    }

    var currentIndex by remember(selectedCategory) { mutableIntStateOf(0) }
    var selectedOption by remember(selectedCategory) { mutableStateOf<Int?>(null) }
    var score by remember(selectedCategory) { mutableIntStateOf(0) }
    var finished by remember(selectedCategory) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("islamic_quiz_screen")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("islamic_quiz_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = tr(lang, "পেছনে যান", "Back", "वापस")
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tr(lang, "ইসলামিক কুইজ", "Islamic Quiz", "इस्लामिक क्विज़"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = tr(
                        lang,
                        "যাচাইকৃত ${BanglaUtils.formatNumber(allQuestions.size, lang)}টি প্রশ্ন ও প্রামাণ্য সূত্র",
                        "${allQuestions.size} verified questions with authentic sources",
                        "${BanglaUtils.formatNumber(allQuestions.size, lang)} प्रमाणित प्रश्न और स्रोत"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Category selector row
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(QuizCategory.entries) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat.title(lang)) },
                    modifier = Modifier.testTag("quiz_cat_${cat.id}")
                )
            }
        }

        if (finished || questions.isEmpty()) {
            val total = questions.size.coerceAtLeast(1)
            val pct = (score * 100) / total
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quiz_result_card"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = tr(lang, "কুইজ সম্পন্ন!", "Quiz Completed!", "क्विज़ पूर्ण!"),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = tr(
                                    lang,
                                    "আপনার স্কোর: ${BanglaUtils.formatNumber(score, lang)} / ${BanglaUtils.formatNumber(questions.size, lang)} (${BanglaUtils.formatNumber(pct, lang)}%)",
                                    "Your Score: $score / ${questions.size} ($pct%)",
                                    "आपका स्कोर: ${BanglaUtils.formatNumber(score, lang)} / ${BanglaUtils.formatNumber(questions.size, lang)} (${BanglaUtils.formatNumber(pct, lang)}%)"
                                ),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.testTag("quiz_final_score")
                            )
                            Button(
                                onClick = {
                                    currentIndex = 0
                                    selectedOption = null
                                    score = 0
                                    finished = false
                                },
                                modifier = Modifier.testTag("quiz_restart_button")
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null)
                                Text(tr(lang, "আবার শুরু করুন", "Play Again", "फिर से खेलें"))
                            }
                        }
                    }
                }
            }
        } else {
            val q = questions[currentIndex.coerceIn(0, questions.lastIndex)]
            val options = q.options(lang)
            val answered = selectedOption != null
            val isCorrect = selectedOption == q.correctIndex

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = tr(
                                    lang,
                                    "প্রশ্ন ${BanglaUtils.formatNumber(currentIndex + 1, lang)} / ${BanglaUtils.formatNumber(questions.size, lang)}",
                                    "Question ${currentIndex + 1} / ${questions.size}",
                                    "प्रश्न ${BanglaUtils.formatNumber(currentIndex + 1, lang)} / ${BanglaUtils.formatNumber(questions.size, lang)}"
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = tr(
                                    lang,
                                    "স্কোর: ${BanglaUtils.formatNumber(score, lang)}",
                                    "Score: $score",
                                    "स्कोर: ${BanglaUtils.formatNumber(score, lang)}"
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (currentIndex + 1).toFloat() / questions.size.toFloat() },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = q.category.title(lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = q.question(lang),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("quiz_question_text")
                            )
                        }
                    }
                }

                options.forEachIndexed { idx, optText ->
                    item(key = "${q.id}_opt_$idx") {
                        val bgColor = when {
                            !answered -> MaterialTheme.colorScheme.surface
                            idx == q.correctIndex -> MaterialTheme.colorScheme.primaryContainer
                            idx == selectedOption -> MaterialTheme.colorScheme.errorContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        }
                        Card(
                            onClick = {
                                if (!answered) {
                                    selectedOption = idx
                                    if (idx == q.correctIndex) score++
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_option_$idx"),
                            colors = CardDefaults.cardColors(containerColor = bgColor),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = optText,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (answered && idx == q.correctIndex) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.weight(1f)
                                )
                                if (answered && idx == q.correctIndex) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = tr(lang, "সঠিক উত্তর", "Correct answer", "सही उत्तर"),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                if (answered) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_feedback_card"),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isCorrect) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                } else {
                                    MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
                                }
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (isCorrect) {
                                        tr(lang, "মাশাআল্লাহ! সঠিক উত্তর", "MashaAllah! Correct", "माशाअल्लाह! सही उत्तर")
                                    } else {
                                        tr(
                                            lang,
                                            "ভুল উত্তর — সঠিক উত্তর: ${q.correctAnswerText(lang)}",
                                            "Incorrect — Correct Answer: ${q.correctAnswerText(lang)}",
                                            "गलत उत्तर — सही उत्तर: ${q.correctAnswerText(lang)}"
                                        )
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = q.explanation(lang),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "${tr(lang, "সূত্র", "Source", "स्रोत")}: ${q.source(lang)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.testTag("quiz_answer_source")
                                )
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { finished = true },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(tr(lang, "ফলাফল দেখুন", "Finish", "परिणाम"))
                            }
                            Button(
                                onClick = {
                                    if (currentIndex + 1 < questions.size) {
                                        currentIndex++
                                        selectedOption = null
                                    } else {
                                        finished = true
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quiz_next_button")
                            ) {
                                Text(
                                    if (currentIndex + 1 < questions.size) {
                                        tr(lang, "পরবর্তী প্রশ্ন", "Next", "अगला")
                                    } else {
                                        tr(lang, "স্কোর দেখুন", "See Score", "स्कोर देखें")
                                    }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}
