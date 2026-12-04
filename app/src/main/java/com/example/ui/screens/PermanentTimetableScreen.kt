package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.NoorUiState
import com.example.util.AnnualPrayerTimetableEngine
import com.example.util.BanglaUtils
import com.example.util.LocalAppLanguage
import com.example.util.tr
import java.util.Calendar
import java.util.TimeZone

/**
 * Feature 4 — 12-Month Permanent Prayer Timetable (স্থায়ী ক্যালেন্ডার).
 * All times (Fajr, Sunrise, Zuhr, Asr, Maghrib, Isha + Sehri/Iftar) are computed dynamically
 * via PrayerTimeCalculator for the user's active location, calculation method, and Asr method.
 */
@Composable
fun PermanentTimetableScreen(
    uiState: NoorUiState,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val lang = LocalAppLanguage.current
    val tz = remember(uiState.activeTimeZoneId) { TimeZone.getTimeZone(uiState.activeTimeZoneId) }
    val todayCal = remember(tz) { Calendar.getInstance(tz) }
    val currentYear = todayCal.get(Calendar.YEAR)
    val currentMonth = todayCal.get(Calendar.MONTH)
    val currentDay = todayCal.get(Calendar.DAY_OF_MONTH)

    var selectedMonth by remember { mutableIntStateOf(currentMonth) }

    val monthTable = remember(
        currentYear,
        selectedMonth,
        uiState.activeLatitude,
        uiState.activeLongitude,
        uiState.settings.asrMethod,
        uiState.settings.calculationMethod,
        uiState.activeTimeZoneId,
        lang
    ) {
        AnnualPrayerTimetableEngine.computeMonth(
            year = currentYear,
            monthIndex = selectedMonth,
            latitude = uiState.activeLatitude,
            longitude = uiState.activeLongitude,
            asrMethod = uiState.settings.asrMethod,
            calculationMethod = uiState.settings.calculationMethod,
            timeZone = tz,
            languageCode = lang
        )
    }

    val hScroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("permanent_timetable_screen")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("permanent_timetable_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = tr(lang, "পেছনে যান", "Back", "वापस")
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tr(lang, "স্থায়ী নামাজের ক্যালেন্ডার (১২ মাস)", "12-Month Prayer Timetable", "स्थायी नमाज़ कैलेंडर (१२ माह)"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${uiState.locationDisplayTitle} • ${uiState.settings.asrMethod.shortTitle(lang)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 12-Month Selector Strip
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.testTag("permanent_timetable_month_row")
        ) {
            items((0..11).toList()) { monthIdx ->
                FilterChip(
                    selected = selectedMonth == monthIdx,
                    onClick = { selectedMonth = monthIdx },
                    label = { Text(AnnualPrayerTimetableEngine.monthName(monthIdx, lang)) },
                    modifier = Modifier.testTag("timetable_month_$monthIdx")
                )
            }
        }

        // Table Header + Rows (synchronized horizontal scroll)
        Card(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .horizontalScroll(hScroll)
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TableCell(tr(lang, "তারিখ", "Day", "दिन"), 46, bold = true)
                    TableCell(tr(lang, "সাহরি", "Sehri", "सहरी"), 76, bold = true)
                    TableCell(tr(lang, "ফজর", "Fajr", "फ़ज्र"), 76, bold = true)
                    TableCell(tr(lang, "সূর্যোদয়", "Sunrise", "सूर्योदय"), 76, bold = true)
                    TableCell(tr(lang, "যোহর", "Zuhr", "ज़ुहर"), 76, bold = true)
                    TableCell(tr(lang, "আসর", "Asr", "अस्र"), 76, bold = true)
                    TableCell(tr(lang, "মাগরিব/ইফতার", "Maghrib/Iftar", "मग़रिब/इफ़्तार"), 92, bold = true)
                    TableCell(tr(lang, "এশা", "Isha", "इशा"), 76, bold = true)
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("permanent_timetable_list")
                ) {
                    items(monthTable.days, key = { "${it.monthIndex}_${it.dayOfMonth}" }) { row ->
                        val isToday = row.monthIndex == currentMonth && row.dayOfMonth == currentDay
                        val rowBg = if (isToday) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(rowBg)
                                .horizontalScroll(hScroll)
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TableCell(BanglaUtils.formatNumber(row.dayOfMonth, lang), 46, bold = isToday)
                            TableCell(BanglaUtils.formatTime12h(row.schedule.sehriEndMinute, lang), 76, bold = isToday)
                            TableCell(BanglaUtils.formatTime12h(row.schedule.fajrMinute, lang), 76, bold = isToday)
                            TableCell(BanglaUtils.formatTime12h(row.schedule.sunriseMinute, lang), 76, bold = isToday)
                            TableCell(BanglaUtils.formatTime12h(row.schedule.dhuhrMinute, lang), 76, bold = isToday)
                            TableCell(BanglaUtils.formatTime12h(row.schedule.asrMinute, lang), 76, bold = isToday)
                            TableCell(BanglaUtils.formatTime12h(row.schedule.maghribMinute, lang), 92, bold = isToday)
                            TableCell(BanglaUtils.formatTime12h(row.schedule.ishaMinute, lang), 76, bold = isToday)
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                    }
                }
            }
        }
    }
}

@Composable
private fun TableCell(text: String, widthDp: Int, bold: Boolean = false) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        textAlign = TextAlign.Center,
        modifier = Modifier.width(widthDp.dp)
    )
}
