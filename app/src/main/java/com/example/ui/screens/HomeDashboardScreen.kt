package com.example.ui.screens

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.alarm.AdhanPlaybackService
import com.example.data.model.AccentTheme
import com.example.data.model.AdhanAlertMode
import com.example.data.model.AdhanVoice
import com.example.data.model.AsrMethod
import com.example.data.model.BdDistrict
import com.example.data.model.CalculationMethod
import com.example.data.model.DailyPrayerSchedule
import com.example.data.model.NextWaqtInfo
import com.example.data.model.ThemeMode
import com.example.data.model.WaqtType
import com.example.ui.NoorUiState
import com.example.ui.components.DistrictPickerSheet
import com.example.util.BanglaUtils
import com.example.util.LocalAppLanguage
import com.example.util.LocationHelper
import com.example.util.ShareCardDesign
import com.example.util.AudioPlaybackSpeed
import com.example.util.AyahPassageLength
import com.example.util.isBanglaLang
import com.example.util.PrayerTimeCalculator
import com.example.util.tr

const val SLIM_LOCATION_BAR_HEIGHT_DP = 44

/**
 * Formats a concise single-line "City, Country" label for the slim Prayer tab header bar.
 */
fun formatSlimLocationLabel(uiState: NoorUiState, lang: String): String {
    val countryBd = tr(lang, "বাংলাদেশ", "Bangladesh", "बांग्लादेश")
    val settings = uiState.settings
    val rawGpsLabel = settings.gpsLocationLabel?.trim()?.takeIf { it.isNotBlank() }
    val isManual = !settings.useGps || settings.gpsLatitude == null || settings.gpsLongitude == null
    if (isManual) {
        return "${uiState.activeDistrict.displayName(lang)}, $countryBd"
    }
    val insideBd = PrayerTimeCalculator.isInsideBangladesh(
        uiState.activeLatitude,
        uiState.activeLongitude
    )
    if (rawGpsLabel != null) {
        return if (rawGpsLabel.contains(",")) {
            rawGpsLabel
        } else if (insideBd) {
            "$rawGpsLabel, $countryBd"
        } else {
            rawGpsLabel
        }
    }
    return if (insideBd) {
        "${uiState.activeDistrict.displayName(lang)}, $countryBd"
    } else {
        uiState.locationDisplayTitle
            .removeSuffix(" (GPS)")
            .removeSuffix(" (জিপিএস)")
            .removeSuffix(" (जीपीएस)")
            .trim()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeDashboardScreen(
    uiState: NoorUiState,
    onSelectDistrict: (BdDistrict) -> Unit,
    onGpsResolved: (Double, Double, String?, Boolean) -> Unit,
    onTimezoneChanged: () -> Unit,
    onAsrMethodChanged: (AsrMethod) -> Unit,
    onCalculationMethodChanged: (CalculationMethod) -> Unit,
    onWaqtAlertModeChanged: (WaqtType, AdhanAlertMode) -> Unit,
    onThemeModeChanged: (ThemeMode) -> Unit,
    onAccentThemeChanged: (AccentTheme) -> Unit,
    onOpenHijriCalendar: () -> Unit,
    onOpenRamadanCalendar: () -> Unit,
    onOpenDailyInspiration: () -> Unit = {},
    onOpenQuranTab: () -> Unit = {},
    onRamadanModeChanged: (Boolean) -> Unit,
    onShareCardDesignChanged: (ShareCardDesign) -> Unit = {},
    onAyahPassageLengthChanged: (AyahPassageLength) -> Unit = {},
    onAudioPlaybackSpeedChanged: (AudioPlaybackSpeed) -> Unit = {},
    onOpenLocationSettings: () -> Unit = {},
    onOpenVideoPreview: (VideoPreviewRequest) -> Unit = {},
    onTogglePrayerTracked: (WaqtType) -> Unit = {},
    onUpdateJamaatTimes: (com.example.util.JamaatTimesConfig) -> Unit = {},
    onOpenPermanentTimetable: () -> Unit = {},
    onOpenMosqueJamaatBoard: () -> Unit = {},
    onApplyAllWaqtsAdhanVoice: (AdhanVoice) -> Unit = {},
    onOpenPrayerGuide: (WaqtType) -> Unit = {},
    onStatusMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    val lang = LocalAppLanguage.current

    var showMethodSheet by remember { mutableStateOf(false) }
    var showJamaatSheet by remember { mutableStateOf(false) }
    var showAzanVoiceSheet by remember { mutableStateOf(false) }
    var alertDialogWaqt by remember { mutableStateOf<WaqtType?>(null) }
    val isDarkSurface = MaterialTheme.colorScheme.background.luminance() < 0.5f

    val fetchGps: (Boolean) -> Unit = { showToast ->
        LocationHelper.fetchCurrentGpsLocation(
            context = context,
            scope = scope,
            languageCode = lang,
            showToast = showToast,
            onResolved = onGpsResolved,
            onError = onStatusMessage
        )
    }

    // Auto-detect GPS on launch if permission is already granted
    LaunchedEffect(Unit) {
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm && (uiState.settings.useGps || uiState.settings.gpsLatitude == null)) {
            fetchGps(false)
        }
    }

    // Refresh GPS on resume (when GPS is ON) and react immediately to device timezone changes
    DisposableEffect(lifecycleOwner, uiState.settings.useGps, lang) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && uiState.settings.useGps) {
                val hasPerm = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                if (hasPerm) {
                    fetchGps(false)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        val tzReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                val hasPerm = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                if (hasPerm && uiState.settings.useGps) {
                    fetchGps(false)
                }
                onTimezoneChanged()
            }
        }
        val filter = IntentFilter(Intent.ACTION_TIMEZONE_CHANGED)
        ContextCompat.registerReceiver(context, tzReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            try {
                context.unregisterReceiver(tzReceiver)
            } catch (_: IllegalArgumentException) {
            }
        }
    }

    val schedule = uiState.todaySchedule
    val slimLocationLabel = remember(uiState.activeDistrict, uiState.settings.useGps, uiState.settings.gpsLocationLabel, uiState.locationDisplayTitle, lang) {
        formatSlimLocationLabel(uiState, lang)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_dashboard_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Slim single-line Location Bar: City + Country on left, small GPS icon on right; taps open Location settings
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(SLIM_LOCATION_BAR_HEIGHT_DP.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onOpenLocationSettings() }
                    .testTag("slim_location_bar"),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = tr(lang, "লোকেশন সেটিংস", "Location settings", "लोकेशन सेटिंग्स"),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = slimLocationLabel,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("slim_location_text")
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.GpsFixed,
                        contentDescription = tr(lang, "জিপিএস লোকেশন", "GPS location", "जीपीएस लोकेशन"),
                        tint = if (uiState.settings.useGps) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier
                            .size(18.dp)
                            .testTag("slim_location_gps_icon")
                    )
                }
            }
        }

        // Clean Mosque Hero Banner — ONLY App Name (zero prayer text over photo)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .testTag("home_hero_banner")
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_islamic_hero),
                    contentDescription = tr(lang, "নূর বাংলা", "Nur Bangla", "नूर बांग्ला"),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.25f),
                                    Color.Black.copy(alpha = 0.72f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = tr(lang, "নূর বাংলা", "Nur Bangla", "नूर बांग्ला"),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    if (!isBanglaLang(lang)) {
                        Text(
                            text = "নূর বাংলা",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFFFE28A)
                        )
                    }
                }
            }
        }

        // Separate Solid Current Prayer Card (solid WHITE in light mode, solid DARK in dark mode)
        item {
            val cardBg = if (isDarkSurface) Color(0xFF1A2421) else Color.White
            val cardBorder = if (isDarkSurface) Color(0xFF2D4039) else Color(0xFFDCE5E1)
            val titleInk = if (isDarkSurface) Color.White else Color(0xFF0E2920)
            val subInk = if (isDarkSurface) Color(0xFFC4D4CE) else Color(0xFF3E524B)
            val accentInk = if (isDarkSurface) Color(0xFFFFD875) else MaterialTheme.colorScheme.primary
            val progressTrack = if (isDarkSurface) Color(0xFF2B3C36) else Color(0xFFE3ECE8)

            val currentWaqt = uiState.currentWaqt
            val activeForbidden = uiState.currentForbiddenWindow
            val next = uiState.nextWaqtInfo
            val elapsedProgress = calculateWaqtProgress(
                schedule = schedule,
                currentWaqt = currentWaqt,
                nextWaqtInfo = next
            )
            val forbiddenBadgeColor = if (isDarkSurface) Color(0xFFD97706) else Color(0xFFB45309)

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = if (activeForbidden != null) forbiddenBadgeColor.copy(alpha = 0.7f) else cardBorder,
                        shape = RoundedCornerShape(22.dp)
                    )
                    .testTag("home_current_prayer_card"),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(22.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = if (activeForbidden != null) forbiddenBadgeColor else MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = when {
                                    activeForbidden != null -> tr(lang, "নিষিদ্ধ সময়", "Forbidden Time", "निषिद्ध समय")
                                    currentWaqt != null -> tr(lang, "চলমান ওয়াক্ত", "Current Prayer", "वर्तमान वक़्त")
                                    else -> tr(lang, "বিরতি সময়", "Interval Time", "अंतराल समय")
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                                    .testTag("home_current_waqt_badge")
                            )
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showMethodSheet = true },
                            color = if (isDarkSurface) Color(0xFF263631) else Color(0xFFF0F5F3)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = null,
                                    tint = accentInk,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = schedule?.appliedMethodTitle(lang)
                                        ?: CalculationMethod.BANGLADESH_KARACHI.title(lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = titleInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Large bold current prayer name (or active Makruh window name — NEVER a prayer name during makruh!)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = when {
                                    activeForbidden != null -> activeForbidden.activeStateTitle(lang)
                                    currentWaqt != null -> currentWaqt.title(lang)
                                    else -> tr(lang, "বিরতি সময়", "Interval Time", "अंतराल समय")
                                },
                                fontSize = if (activeForbidden != null) 23.sp else 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (activeForbidden != null) forbiddenBadgeColor else titleInk,
                                modifier = Modifier.testTag("home_current_waqt_title")
                            )
                            if (activeForbidden != null) {
                                val startStr = BanglaUtils.formatTime12h(activeForbidden.startMinute, lang)
                                val endStr = BanglaUtils.formatTime12h(activeForbidden.endMinute, lang)
                                Text(
                                    text = "$startStr — $endStr • ${activeForbidden.untilLabel(lang)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = subInk,
                                    modifier = Modifier.testTag("home_current_waqt_window")
                                )
                            } else if (currentWaqt != null && schedule != null) {
                                val startStr = BanglaUtils.formatTime12h(schedule.minuteFor(currentWaqt), lang)
                                val endStr = BanglaUtils.formatTime12h(schedule.endMinuteFor(currentWaqt), lang)
                                Text(
                                    text = "$startStr — $endStr",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = subInk,
                                    modifier = Modifier.testTag("home_current_waqt_window")
                                )
                            }
                        }

                        // Live Countdown bar (spacious full-width strip so text never squeezes at Large font)
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = if (isDarkSurface) Color(0xFF22312C) else Color(0xFFF3F7F5),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp)
                                ) {
                                    Text(
                                        text = if (next != null) {
                                            "${tr(lang, "পরবর্তী", "Next")}: ${next.waqt.title(lang)}"
                                        } else {
                                            tr(lang, "পরবর্তী ওয়াক্ত", "Next Prayer")
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = titleInk
                                    )
                                    if (next != null) {
                                        Text(
                                            text = BanglaUtils.formatTime12h(next.targetMinuteOfDay, lang),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = subInk
                                        )
                                    }
                                }
                                Text(
                                    text = if (next != null) {
                                        BanglaUtils.formatCountdown(next.remainingSeconds, lang)
                                    } else {
                                        BanglaUtils.formatDigits("00:00:00", lang)
                                    },
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = accentInk
                                )
                            }
                        }
                    }

                    // Elapsed Waqt Progress Bar
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        LinearProgressIndicator(
                            progress = { elapsedProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .testTag("home_current_prayer_progress"),
                            color = accentInk,
                            trackColor = progressTrack
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = tr(lang, "ওয়াক্তের অগ্রগতি", "Waqt Progress"),
                                style = MaterialTheme.typography.labelSmall,
                                color = subInk
                            )
                            val pct = (elapsedProgress * 100f).toInt()
                            Text(
                                text = "${BanglaUtils.formatNumber(pct, lang)}%",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = accentInk
                            )
                        }
                    }
                }
            }
        }

        // Active 5-minute Jamaat Reminder Card (Feature 2) — shown only when a known jamaat is <= 5 min away
        val activeJamaat = uiState.activeJamaatReminder
        if (activeJamaat != null) {
            item {
                val announcement = com.example.util.JamaatReminderEngine.formatAnnouncement(
                    waqt = activeJamaat.waqt,
                    jamaatMinuteOfDay = activeJamaat.jamaatMinuteOfDay,
                    mosqueName = activeJamaat.mosqueName,
                    languageCode = lang
                )
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_jamaat_reminder_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(26.dp)
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = tr(lang, "জামাত রিমাইন্ডার", "Jamaat Reminder", "जमात रिमाइंडर"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = announcement,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.testTag("home_jamaat_reminder_text")
                            )
                        }
                    }
                }
            }
        }

        // Daily Prayer Tracker (নামাজ ট্র্যাকার) — one tap per waqt, today's status, 7-day weekly view & streak
        item {
            PrayerTrackerCard(
                summary = uiState.prayerTrackerSummary,
                lang = lang,
                onToggleWaqt = onTogglePrayerTracked
            )
        }

        // Ramadan Mode / Live Sehri & Iftar Countdown Banner (shown during Ramadan or when Ramadan Mode is ON)
        if (schedule != null && (uiState.settings.ramadanMode || uiState.isCurrentlyRamadan)) {
            item {
                val cd = uiState.sehriIftarCountdown
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenRamadanCalendar)
                        .testTag("open_ramadan_from_home"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NightsStay,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = tr(lang, "রমজান সাহরি ও ইফতার", "Ramadan Sehri & Iftar"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = tr(lang, "৩০ দিন", "30 Days"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }

                        if (cd != null) {
                            Text(
                                text = cd.label(lang),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.testTag("home_ramadan_countdown")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = tr(lang, "সাহরি শেষ", "Sehri Ends"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = BanglaUtils.formatTime12h(schedule.sehriEndMinute, lang),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Surface(
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = tr(lang, "ইফতার", "Iftar"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = BanglaUtils.formatTime12h(schedule.iftarMinute, lang),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Triple Date Strip (Hijri, Bangla, English) — Tap to open Hijri Calendar
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenHijriCalendar)
                    .testTag("open_hijri_calendar_home"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = uiState.hijriDate,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tr(lang, "ক্যালেন্ডার", "Calendar"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = tr(lang, "হিজরি ক্যালেন্ডার খুলুন", "Open Hijri Calendar"),
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "${tr(lang, "বাংলা", "Bangla")}: ${uiState.banglaDate}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${tr(lang, "ইংরেজি", "Date")}: ${uiState.englishDate}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Asr Method & Calculation Method Row (Prayer tab holds ONLY prayer/timetable features)
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    Text(
                        text = tr(lang, "আসর:", "Asr:"),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(AsrMethod.entries) { method ->
                    FilterChip(
                        selected = uiState.settings.asrMethod == method,
                        onClick = { onAsrMethodChanged(method) },
                        label = { Text(method.shortTitle(lang)) }
                    )
                }
                item {
                    FilterChip(
                        selected = false,
                        onClick = { showMethodSheet = true },
                        leadingIcon = { Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = {
                            Text(
                                "${tr(lang, "পদ্ধতি", "Method")}: ${uiState.settings.calculationMethod.title(lang)}"
                            )
                        }
                    )
                }
                item {
                    FilterChip(
                        selected = uiState.settings.ramadanMode,
                        onClick = { onRamadanModeChanged(!uiState.settings.ramadanMode) },
                        leadingIcon = { Icon(Icons.Default.NightsStay, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(tr(lang, "রমজান মোড", "Ramadan Mode")) },
                        modifier = Modifier.testTag("home_ramadan_mode_chip")
                    )
                }
                item {
                    FilterChip(
                        selected = uiState.jamaatConfig.hasAnyKnownTime,
                        onClick = { showJamaatSheet = true },
                        leadingIcon = { Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(tr(lang, "জামাত সময়", "Jamaat Times", "जमात समय")) },
                        modifier = Modifier.testTag("home_jamaat_times_chip")
                    )
                }
                item {
                    FilterChip(
                        selected = false,
                        onClick = onOpenPermanentTimetable,
                        leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(tr(lang, "স্থায়ী ক্যালেন্ডার", "12-Month Timetable", "स्थायी कैलेंडर")) },
                        modifier = Modifier.testTag("home_permanent_timetable_chip")
                    )
                }
                item {
                    FilterChip(
                        selected = false,
                        onClick = onOpenMosqueJamaatBoard,
                        leadingIcon = { Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(tr(lang, "লাইভ জামাত বোর্ড", "Live Jamaat Board", "लाइव जमात बोर्ड")) },
                        modifier = Modifier.testTag("home_mosque_jamaat_board_chip")
                    )
                }
                item {
                    FilterChip(
                        selected = false,
                        onClick = { showAzanVoiceSheet = true },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(tr(lang, "আজান বাছাই", "Azan Voice", "अज़ान आवाज़")) },
                        modifier = Modifier.testTag("home_azan_voice_chip")
                    )
                }
            }
        }

        // Sehri, Sunrise, Sunset, Iftar Quick Grid
        if (schedule != null) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MiniSolarCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Restaurant,
                        label = tr(lang, "সাহরি শেষ", "Sahri Ends"),
                        timeText = BanglaUtils.formatTime12h(schedule.sehriEndMinute, lang)
                    )
                    MiniSolarCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Restaurant,
                        label = tr(lang, "ইফতার", "Iftar"),
                        timeText = BanglaUtils.formatTime12h(schedule.iftarMinute, lang)
                    )
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MiniSolarCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.WbSunny,
                        label = tr(lang, "সূর্যোদয়", "Sunrise"),
                        timeText = BanglaUtils.formatTime12h(schedule.sunriseMinute, lang)
                    )
                    MiniSolarCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.WbTwilight,
                        label = tr(lang, "সূর্যাস্ত", "Sunset"),
                        timeText = BanglaUtils.formatTime12h(schedule.sunsetMinute, lang)
                    )
                }
            }

            // 5 Daily Prayers List (Start & End Time per Waqt)
            item {
                Text(
                    text = tr(
                        lang,
                        "পাঁচ ওয়াক্ত নামাজের শুরু ও শেষ সময়",
                        "5 Daily Prayers — Start & End Times"
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(WaqtType.entries) { waqt ->
                val isCurrent = uiState.currentWaqt == waqt
                val isNext = uiState.nextWaqtInfo?.waqt == waqt && !uiState.nextWaqtInfo.isTomorrow
                val alertMode = uiState.settings.alertConfig.modeFor(waqt)
                val startTimeStr = BanglaUtils.formatTime12h(schedule.minuteFor(waqt), lang)
                val endTimeStr = BanglaUtils.formatTime12h(schedule.endMinuteFor(waqt), lang)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { alertDialogWaqt = waqt }
                        .testTag("waqt_card_${waqt.key}"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCurrent) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    ),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isCurrent) 3.dp else 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = waqt.title(lang),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCurrent) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                    if (isCurrent) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.primary,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = tr(lang, "চলমান", "Now"),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    } else if (isNext) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = tr(lang, "পরবর্তী", "Next"),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = waqt.rakatInfo(lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isCurrent) {
                                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }

                            IconButton(
                                onClick = { alertDialogWaqt = waqt },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = alertIconFor(alertMode),
                                    contentDescription = tr(
                                        lang,
                                        "${waqt.titleBn} আযান সেটিংস",
                                        "${waqt.titleEn} Adhan settings",
                                        "${waqt.title(lang)} अज़ान सेटिंग्स"
                                    ),
                                    tint = if (alertMode == AdhanAlertMode.SILENT) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    }
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = if (isCurrent) {
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = tr(lang, "ওয়াক্ত শুরু", "Starts"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = startTimeStr,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = tr(lang, "ওয়াক্ত শেষ", "Ends"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = endTimeStr,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                        val knownJamaatMin = uiState.jamaatConfig.minuteFor(waqt)
                        if (knownJamaatMin != null) {
                            Text(
                                text = tr(
                                    lang,
                                    "জামাত: ${BanglaUtils.formatTime12h(knownJamaatMin, lang)} (৫ মিনিট আগে রিমাইন্ডার)",
                                    "Jamaat: ${BanglaUtils.formatTime12h(knownJamaatMin, lang)} (5 min reminder)",
                                    "जमात: ${BanglaUtils.formatTime12h(knownJamaatMin, lang)} (५ मिनट पहले रिमाइंडर)"
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.testTag("waqt_jamaat_time_${waqt.key}")
                            )
                        }

                        // Beginner Prayer Guide entry button on EACH prayer row (Prayer tab ONLY)
                        OutlinedButton(
                            onClick = { onOpenPrayerGuide(waqt) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("waqt_how_to_pray_${waqt.key}")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = tr(lang, "কীভাবে পড়বেন", "How to Pray", "कैसे पढ़ें"),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Forbidden (Makruh) Prayer Times Card — High-contrast cream/amber palette
            item {
                val makruhBg = if (isDarkSurface) Color(0xFF2B2118) else Color(0xFFFFF8E1)
                val makruhBorder = if (isDarkSurface) Color(0xFF8C6239) else Color(0xFFE0B973)
                val makruhHeading = if (isDarkSurface) Color(0xFFFFE0B2) else Color(0xFF3E2723)
                val makruhBody = if (isDarkSurface) Color(0xFFFFF8E1) else Color(0xFF212121)
                val makruhIconTint = if (isDarkSurface) Color(0xFFFFCA28) else Color(0xFFB45309)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.2.dp, makruhBorder, RoundedCornerShape(18.dp))
                        .testTag("home_makruh_times_card"),
                    colors = CardDefaults.cardColors(containerColor = makruhBg),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.WarningAmber,
                                contentDescription = tr(lang, "সতর্কতা", "Warning"),
                                tint = makruhIconTint,
                                modifier = Modifier.size(26.dp)
                            )
                            Text(
                                text = tr(
                                    lang,
                                    "নামাজের নিষিদ্ধ (মাকরুহ) সময়সমূহ",
                                    "Forbidden (Makruh) Prayer Times"
                                ),
                                fontSize = 19.sp,
                                lineHeight = 25.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = makruhHeading
                            )
                        }
                        HorizontalDivider(color = makruhBorder.copy(alpha = 0.55f))
                        schedule.forbiddenTimes.forEach { window ->
                            Surface(
                                color = if (isDarkSurface) Color(0xFF3A2C1F) else Color(0xFFFFF1C6),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = window.label(lang),
                                        fontSize = 16.sp,
                                        lineHeight = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = makruhBody,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Text(
                                        text = "${BanglaUtils.formatTime12h(window.startMinute, lang)} — ${BanglaUtils.formatTime12h(window.endMinute, lang)}",
                                        fontSize = 17.sp,
                                        lineHeight = 23.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = makruhHeading,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showMethodSheet) {
        ModalBottomSheet(onDismissRequest = { showMethodSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = tr(
                        lang,
                        "নামাজ গণনা পদ্ধতি নির্বাচন করুন",
                        "Select Prayer Calculation Method"
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                CalculationMethod.entries.forEach { method ->
                    val selected = uiState.settings.calculationMethod == method
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onCalculationMethodChanged(method)
                                showMethodSheet = false
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(method.title(lang), style = MaterialTheme.typography.titleMedium)
                            if (selected) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = tr(lang, "নির্বাচিত", "Selected"),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    alertDialogWaqt?.let { waqt ->
        val currentMode = uiState.settings.alertConfig.modeFor(waqt)
        ModalBottomSheet(onDismissRequest = { alertDialogWaqt = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = tr(
                        lang,
                        "${waqt.titleBn} ওয়াক্তের অ্যালার্ট মোড",
                        "${waqt.titleEn} Alert Mode",
                        "${waqt.title(lang)} अलर्ट मोड"
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                AdhanAlertMode.entries.forEach { mode ->
                    val selected = mode == currentMode
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onWaqtAlertModeChanged(waqt, mode)
                                alertDialogWaqt = null
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(alertIconFor(mode), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Column {
                                    Text(mode.title(lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    Text(mode.description(lang), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            if (selected) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = tr(lang, "নির্বাচিত", "Selected"),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showAzanVoiceSheet) {
        ModalBottomSheet(onDismissRequest = { showAzanVoiceSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .testTag("home_azan_voice_sheet"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = tr(
                        lang,
                        "আজান বাছাই (সব ওয়াক্তের জন্য একসাথে প্রয়োগ করুন)",
                        "Azan Voice Choice (Apply to All Prayers)",
                        "अज़ान आवाज़ चुनें (सभी नमाज़ों के लिए)"
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = tr(
                        lang,
                        "অ্যাপে সংযুক্ত ৪টি অফলাইন আজান রেকর্ডিং থেকে পছন্দ করুন — ইন্টারনেট বা ডাউনলোড ছাড়াই বাজবে।",
                        "Pick from all 4 offline bundled Azan recordings — works completely offline.",
                        "ऐप में संलग्न ४ ऑफ़लाइन अज़ान रिकॉर्डिंग में से चुनें।"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val allSameVoice = WaqtType.entries
                    .map { uiState.settings.alertConfig.settingFor(it).voice }
                    .distinct()
                    .singleOrNull()
                AdhanVoice.bundledRecordings().forEach { voice ->
                    val isGlobalSelected = allSameVoice == voice
                    Surface(
                        color = if (isGlobalSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onApplyAllWaqtsAdhanVoice(voice)
                                showAzanVoiceSheet = false
                            }
                            .testTag("global_azan_voice_${voice.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = voice.title(lang),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = voice.subtitle(lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TextButton(
                                onClick = {
                                    AdhanPlaybackService.startPlayback(
                                        context = context,
                                        waqt = WaqtType.FAJR,
                                        voice = voice,
                                        languageCode = lang,
                                        isTestMode = true
                                    )
                                },
                                modifier = Modifier.testTag("preview_azan_voice_${voice.name.lowercase()}")
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text(tr(lang, "শুনুন", "Play", "सुनें"))
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showJamaatSheet) {
        JamaatTimesEditorSheet(
            initialConfig = uiState.jamaatConfig,
            lang = lang,
            onSave = { updated ->
                onUpdateJamaatTimes(updated)
                showJamaatSheet = false
            },
            onDismiss = { showJamaatSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JamaatTimesEditorSheet(
    initialConfig: com.example.util.JamaatTimesConfig,
    lang: String,
    onSave: (com.example.util.JamaatTimesConfig) -> Unit,
    onDismiss: () -> Unit
) {
    fun formatForEdit(min: Int?): String {
        if (min == null) return ""
        val h24 = (min / 60) % 24
        val m = min % 60
        return String.format(java.util.Locale.US, "%02d:%02d", h24, m)
    }
    var mosqueName by remember { mutableStateOf(initialConfig.mosqueName) }
    var fajrInput by remember { mutableStateOf(formatForEdit(initialConfig.minuteFor(WaqtType.FAJR))) }
    var dhuhrInput by remember { mutableStateOf(formatForEdit(initialConfig.minuteFor(WaqtType.DHUHR))) }
    var asrInput by remember { mutableStateOf(formatForEdit(initialConfig.minuteFor(WaqtType.ASR))) }
    var maghribInput by remember { mutableStateOf(formatForEdit(initialConfig.minuteFor(WaqtType.MAGHRIB))) }
    var ishaInput by remember { mutableStateOf(formatForEdit(initialConfig.minuteFor(WaqtType.ISHA))) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = tr(lang, "মসজিদের জামাত সময় (৫ মিনিট আগে রিমাইন্ডার)", "Mosque Jamaat Times (5-min Reminder)", "मस्जिद जमात समय (५ मिनट पहले रिमाइंडर)"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = tr(
                    lang,
                    "যে ওয়াক্তের জামাত সময় জানা নেই তা খালি রাখুন — সেই ওয়াক্ত স্বয়ংক্রিয়ভাবে বাদ থাকবে। ফরম্যাট: 05:15 বা 1:30 PM",
                    "Leave unknown waqts blank — they will be skipped silently. Format: 05:15 or 1:30 PM",
                    "अज्ञात वक़्त खाली छोड़ें — वे स्वचालित रूप से छूट जाएंगे।"
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            androidx.compose.material3.OutlinedTextField(
                value = mosqueName,
                onValueChange = { mosqueName = it },
                label = { Text(tr(lang, "মসজিদের নাম (ঐচ্ছিক)", "Mosque Name (Optional)", "मस्जिद का नाम (वैकल्पिक)")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            val rows = listOf(
                Triple(WaqtType.FAJR, fajrInput) { v: String -> fajrInput = v },
                Triple(WaqtType.DHUHR, dhuhrInput) { v: String -> dhuhrInput = v },
                Triple(WaqtType.ASR, asrInput) { v: String -> asrInput = v },
                Triple(WaqtType.MAGHRIB, maghribInput) { v: String -> maghribInput = v },
                Triple(WaqtType.ISHA, ishaInput) { v: String -> ishaInput = v }
            )
            rows.forEach { (waqt, value, setter) ->
                androidx.compose.material3.OutlinedTextField(
                    value = value,
                    onValueChange = setter,
                    label = { Text("${waqt.title(lang)} (${tr(lang, "যেমন 13:30 বা 1:30 PM", "e.g. 13:30 or 1:30 PM", "जैसे 13:30")})") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("jamaat_input_${waqt.key}")
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onSave(com.example.util.JamaatTimesConfig()) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(tr(lang, "সব মুছুন", "Clear All", "साफ़ करें"))
                }
                androidx.compose.material3.Button(
                    onClick = {
                        val map = linkedMapOf<WaqtType, Int>()
                        listOf(
                            WaqtType.FAJR to fajrInput,
                            WaqtType.DHUHR to dhuhrInput,
                            WaqtType.ASR to asrInput,
                            WaqtType.MAGHRIB to maghribInput,
                            WaqtType.ISHA to ishaInput
                        ).forEach { (waqt, raw) ->
                            com.example.util.JamaatReminderEngine.parseTimeToMinuteOfDay(raw)?.let { m ->
                                map[waqt] = m
                            }
                        }
                        onSave(
                            com.example.util.JamaatTimesConfig(
                                mosqueName = mosqueName.trim(),
                                timesByWaqtMinute = map
                            )
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("jamaat_save_button")
                ) {
                    Text(tr(lang, "সংরক্ষণ", "Save", "सहेजें"))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/**
 * Computes the elapsed progress [0f..1f] inside the currently active Waqt window
 * (handling overnight Isha wrap cleanly).
 */
fun calculateWaqtProgress(
    schedule: DailyPrayerSchedule?,
    currentWaqt: WaqtType?,
    nextWaqtInfo: NextWaqtInfo?
): Float {
    if (schedule == null || currentWaqt == null || nextWaqtInfo == null) return 0f
    val startMin = schedule.minuteFor(currentWaqt)
    val endMin = schedule.endMinuteFor(currentWaqt)
    val durationMinutes = if (endMin >= startMin) {
        endMin - startMin
    } else {
        (24 * 60 - startMin) + endMin
    }
    val totalSeconds = (durationMinutes * 60L).coerceAtLeast(60L)
    val nextTargetSec = (if (nextWaqtInfo.isTomorrow) 1440L else 0L) * 60L +
        nextWaqtInfo.targetMinuteOfDay * 60L
    val rawNowSec = nextTargetSec - nextWaqtInfo.remainingSeconds
    val nowSec = ((rawNowSec % 86400L) + 86400L) % 86400L
    val startSec = startMin * 60L
    val endSec = endMin * 60L
    val elapsedSeconds = if (endSec >= startSec) {
        nowSec - startSec
    } else if (nowSec >= startSec) {
        nowSec - startSec
    } else {
        (86400L - startSec) + nowSec
    }
    return (elapsedSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
}

@Composable
private fun MiniSolarCard(
    modifier: Modifier,
    icon: ImageVector,
    label: String,
    timeText: String
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column {
                Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(timeText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

fun alertIconFor(mode: AdhanAlertMode): ImageVector = when (mode) {
    AdhanAlertMode.FULL_ADHAN -> Icons.AutoMirrored.Filled.VolumeUp
    AdhanAlertMode.BEEP -> Icons.Default.NotificationsActive
    AdhanAlertMode.VIBRATE -> Icons.Default.Vibration
    AdhanAlertMode.SILENT -> Icons.Default.NotificationsOff
}

@Composable
private fun PrayerTrackerCard(
    summary: com.example.util.PrayerTrackerSummary,
    lang: String,
    onToggleWaqt: (WaqtType) -> Unit
) {
    val prayedCount = summary.todayPrayedCount
    val streak = summary.currentStreakDays
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_prayer_tracker_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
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
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = tr(lang, "নামাজ ট্র্যাকার", "Prayer Tracker", "नमाज़ ट्रैकर"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = tr(
                                lang,
                                "আজ: ${BanglaUtils.formatNumber(prayedCount, lang)}/${BanglaUtils.formatNumber(5, lang)} ওয়াক্ত",
                                "Today: $prayedCount/5 prayers",
                                "आज: ${BanglaUtils.formatNumber(prayedCount, lang)}/${BanglaUtils.formatNumber(5, lang)} नमाज़"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.testTag("prayer_tracker_today_status")
                        )
                    }
                }
                Surface(
                    color = if (streak > 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("prayer_tracker_streak_badge")
                ) {
                    Text(
                        text = tr(
                            lang,
                            "স্ট্রিক: ${BanglaUtils.formatNumber(streak, lang)} দিন",
                            "Streak: $streak d",
                            "स्ट्रीक: ${BanglaUtils.formatNumber(streak, lang)} दिन"
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (streak > 0) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // One-tap row for all 5 waqts (48dp+ min touch height)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                WaqtType.entries.forEach { waqt ->
                    val prayed = summary.todayPrayed.contains(waqt)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onToggleWaqt(waqt) }
                            .minimumInteractiveComponentSize()
                            .testTag("prayer_tracker_toggle_${waqt.key}"),
                        color = if (prayed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = waqt.title(lang),
                                tint = if (prayed) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = waqt.title(lang),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (prayed) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Simple 7-day weekly overview
            if (summary.weeklyDays.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("prayer_tracker_weekly_row"),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    summary.weeklyDays.forEach { day ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                color = when {
                                    day.isAllFivePrayed -> MaterialTheme.colorScheme.primary
                                    day.prayedCount > 0 -> MaterialTheme.colorScheme.primaryContainer
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                },
                                shape = CircleShape,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = BanglaUtils.formatNumber(day.prayedCount, lang),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = when {
                                            day.isAllFivePrayed -> MaterialTheme.colorScheme.onPrimary
                                            day.prayedCount > 0 -> MaterialTheme.colorScheme.onPrimaryContainer
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            }
                            Text(
                                text = day.dayShort(lang),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Normal,
                                color = if (day.isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
