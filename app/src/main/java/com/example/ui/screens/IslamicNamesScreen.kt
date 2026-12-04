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
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmiriFontFamily
import com.example.util.BabyNameGender
import com.example.util.BanglaUtils
import com.example.util.IslamicNamesRepository
import com.example.util.LocalAppLanguage
import com.example.util.tr

/**
 * Feature 6 — Islamic Baby Names (ইসলামিক নাম):
 * 180 boys' names + 170 girls' names with verified Bangla + English meanings, searchable.
 * Strictly separate from Asmaul Husna (99 Names of Allah).
 */
@Composable
fun IslamicNamesScreen(
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val allNames = remember(context) { IslamicNamesRepository.loadAll(context) }
    val boyCount = remember(allNames) { allNames.count { it.gender == BabyNameGender.BOY } }
    val girlCount = remember(allNames) { allNames.count { it.gender == BabyNameGender.GIRL } }

    var genderFilter by remember { mutableStateOf<BabyNameGender?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val filtered = remember(allNames, genderFilter, searchQuery) {
        IslamicNamesRepository.search(allNames, genderFilter, searchQuery)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("islamic_names_screen")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("islamic_names_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = tr(lang, "পেছনে যান", "Back", "वापस")
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tr(lang, "ইসলামিক নাম (শিশুদের নাম)", "Islamic Baby Names", "इस्लामिक नाम"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = tr(
                        lang,
                        "ছেলেদের ${BanglaUtils.formatNumber(boyCount, lang)}টি • মেয়েদের ${BanglaUtils.formatNumber(girlCount, lang)}টি অর্থসহ নাম",
                        "$boyCount Boys • $girlCount Girls with verified meanings",
                        "लड़के ${BanglaUtils.formatNumber(boyCount, lang)} • लड़कियां ${BanglaUtils.formatNumber(girlCount, lang)}"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            placeholder = {
                Text(tr(lang, "নাম বা অর্থ দিয়ে খুঁজুন...", "Search by name or meaning...", "नाम या अर्थ से खोजें..."))
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .testTag("islamic_names_search_input")
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = genderFilter == null,
                onClick = { genderFilter = null },
                label = { Text(tr(lang, "সব (${BanglaUtils.formatNumber(allNames.size, lang)})", "All (${allNames.size})", "सभी")) },
                modifier = Modifier.testTag("names_filter_all")
            )
            FilterChip(
                selected = genderFilter == BabyNameGender.BOY,
                onClick = { genderFilter = BabyNameGender.BOY },
                label = { Text(tr(lang, "ছেলে (${BanglaUtils.formatNumber(boyCount, lang)})", "Boys ($boyCount)", "लड़के")) },
                modifier = Modifier.testTag("names_filter_boy")
            )
            FilterChip(
                selected = genderFilter == BabyNameGender.GIRL,
                onClick = { genderFilter = BabyNameGender.GIRL },
                label = { Text(tr(lang, "মেয়ে (${BanglaUtils.formatNumber(girlCount, lang)})", "Girls ($girlCount)", "लड़कियां")) },
                modifier = Modifier.testTag("names_filter_girl")
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("islamic_names_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.id }) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${item.nameBn} (${item.nameEn})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    color = if (item.gender == BabyNameGender.BOY) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    },
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = if (item.gender == BabyNameGender.BOY) {
                                            tr(lang, "ছেলে", "Boy", "लड़का")
                                        } else {
                                            tr(lang, "মেয়ে", "Girl", "लड़की")
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = item.arabic,
                                fontFamily = AmiriFontFamily,
                                fontSize = 24.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = "${tr(lang, "বাংলা অর্থ", "Bangla")}: ${item.meaningBn}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${tr(lang, "ইংরেজি অর্থ", "English")}: ${item.meaningEn}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
