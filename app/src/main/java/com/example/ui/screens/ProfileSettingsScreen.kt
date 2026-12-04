package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import kotlinx.coroutines.launch
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.compose.material3.LinearProgressIndicator
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.alarm.AdhanAlarmReceiver
import com.example.alarm.AdhanPlaybackService
import com.example.data.model.AccentTheme
import com.example.data.model.AdhanVoice
import com.example.data.model.AsrMethod
import com.example.data.model.BdDistrict
import com.example.data.model.CalculationMethod
import com.example.data.model.ThemeMode
import com.example.data.model.WaqtType
import com.example.ui.NoorUiState
import com.example.ui.onGoogleSignInClicked
import com.example.ui.components.DistrictPickerSheet
import com.example.ui.theme.StatusOnTimeColor
import com.example.util.AppLinks
import com.example.util.AyahPassageLength
import com.example.util.BanglaUtils
import com.example.util.LANG_BN
import com.example.util.LANG_EN
import com.example.util.LANG_HI
import com.example.util.LocalAppLanguage
import com.example.util.LocationHelper
import com.example.util.QuranReciter
import com.example.util.isBanglaLang
import com.example.util.isEnglishLang
import com.example.util.isHindiLang
import com.example.util.tr
import com.example.widget.PrayerTimesWidgetProvider
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

const val SETTINGS_SECTION_LOCATION = "location"
const val SETTINGS_SECTION_APPEARANCE = "appearance"
private const val SETTINGS_LOCATION_ITEM_INDEX = 7
private const val SETTINGS_APPEARANCE_ITEM_INDEX = 8

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ProfileSettingsScreen(
    uiState: NoorUiState,
    onLanguageChanged: (String) -> Unit,
    onHijriDayOffsetChanged: (Int) -> Unit,
    onQuranReciterChanged: (QuranReciter) -> Unit,
    onDailyQuranGoalChanged: (Int) -> Unit,
    onAyahPassageLengthChanged: (AyahPassageLength) -> Unit = {},
    onUseGpsChanged: (Boolean) -> Unit,
    onGpsResolved: (Double, Double, String?, Boolean) -> Unit,
    onSelectDistrict: (BdDistrict) -> Unit,
    onCalculationMethodChanged: (CalculationMethod) -> Unit,
    onAsrMethodChanged: (AsrMethod) -> Unit,
    onThemeModeChanged: (ThemeMode) -> Unit,
    onAccentThemeChanged: (AccentTheme) -> Unit,
    onWaqtEnabledChanged: (WaqtType, Boolean) -> Unit,
    onWaqtAdhanVoiceChanged: (WaqtType, AdhanVoice) -> Unit,
    onApplyAllWaqtsAdhanVoice: (AdhanVoice) -> Unit = {},
    onWaqtReminderMinutesChanged: (WaqtType, Int) -> Unit,
    onGuestGoogleSignInSuccess: (String) -> Unit,
    onSignOutClick: () -> Unit,
    onStatusMessage: (String) -> Unit,
    initialScrollSection: String? = null,
    onConsumeScrollSection: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val lang = LocalAppLanguage.current
    val currentUser = if (uiState.isGuest) null else Firebase.auth.currentUser
    val userName = currentUser?.displayName?.takeIf { it.isNotBlank() }
        ?: tr(lang, "মুসলিম ব্যবহারকারী", "Muslim User")
    val userEmail = currentUser?.email ?: ""

    var isSigningIn by remember { mutableStateOf(false) }
    var showDistrictSheet by remember { mutableStateOf(false) }
    var showWidgetGuideDialog by remember { mutableStateOf(false) }
    val adhanPlayback by AdhanPlaybackService.playbackState.collectAsStateWithLifecycle()

    var hasNotifPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else true
        )
    }

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
        if (granted) {
            scope.launch(kotlinx.coroutines.Dispatchers.Default) {
                com.example.alarm.AdhanAlarmScheduler.ensureNotificationChannel(context)
                com.example.alarm.AdhanAlarmScheduler.scheduleUpcomingAlarms(context, uiState.settings)
            }
        }
        onStatusMessage(
            if (granted) tr(lang, "আযান নোটিফিকেশন অনুমতি চালু হয়েছে", "Adhan notification permission enabled", "अज़ान नोटिफ़िकेशन अनुमति चालू हो गई है")
            else tr(lang, "নোটিফিকেশন অনুমতি ছাড়া আযান অ্যালার্ট দেখানো যাবে না", "Notification permission is required for Adhan alerts", "नोटिफ़िकेशन अनुमति के बिना अज़ान अलर्ट नहीं दिखेंगे")
        )
    }

    val fetchGpsNow: () -> Unit = {
        LocationHelper.fetchCurrentGpsLocation(
            context = context,
            scope = scope,
            languageCode = lang,
            showToast = true,
            onResolved = onGpsResolved,
            onError = onStatusMessage
        )
    }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            fetchGpsNow()
        } else {
            onUseGpsChanged(false)
            onStatusMessage(
                tr(
                    lang,
                    "লোকেশন অনুমতি দেওয়া হয়নি; ম্যানুয়াল জেলা ব্যবহার করা হচ্ছে।",
                    "Location permission denied; using manual district."
                )
            )
        }
    }

    val listState = rememberLazyListState()
    LaunchedEffect(initialScrollSection) {
        when (initialScrollSection) {
            SETTINGS_SECTION_LOCATION -> {
                listState.animateScrollToItem(SETTINGS_LOCATION_ITEM_INDEX)
                onConsumeScrollSection()
            }
            SETTINGS_SECTION_APPEARANCE -> {
                listState.animateScrollToItem(SETTINGS_APPEARANCE_ITEM_INDEX)
                onConsumeScrollSection()
            }
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // User Profile / Guest Mode Banner Card
        item {
            if (uiState.isGuest) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("guest_mode_banner_card"),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                    ),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CloudOff,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tr(lang, "অতিথি মোড (লোকাল সংরক্ষণ)", "Guest Mode (Local Storage)"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = tr(
                                        lang,
                                        "ক্লাউড সিঙ্ক বন্ধ • সকল তথ্য আপনার ফোনেই সংরক্ষিত",
                                        "Cloud Sync Off • All data saved locally on device"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Text(
                            text = tr(
                                lang,
                                "আপনি অতিথি মোডে ব্যবহার করছেন — আপনার বুকমার্ক ও সেটিংস ক্লাউডে ব্যাকআপ রাখতে গুগল দিয়ে সাইন ইন করুন।",
                                "You are using Guest Mode — sign in with Google to back up your bookmarks & settings to the cloud."
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )

                        Button(
                            onClick = {
                                isSigningIn = true
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    languageCode = lang,
                                    onAuthSuccess = {
                                        isSigningIn = false
                                        val uid = Firebase.auth.currentUser?.uid
                                        if (!uid.isNullOrBlank()) {
                                            onGuestGoogleSignInSuccess(uid)
                                        }
                                    },
                                    onAuthError = { msg ->
                                        isSigningIn = false
                                        onStatusMessage(msg)
                                    },
                                    onAuthCancelled = {
                                        isSigningIn = false
                                    },
                                    scope = scope
                                )
                            },
                            enabled = !isSigningIn,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_google_sign_in_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            if (isSigningIn) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Login,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(tr(lang, "গুগল দিয়ে সাইন ইন করুন", "Sign in with Google"))
                            }
                        }
                    }
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Column {
                                Text(userName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                if (userEmail.isNotBlank()) {
                                    Text(userEmail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    text = tr(lang, "গুগল ক্লাউড সিঙ্ক যুক্ত", "Google Cloud Sync Connected"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StatusOnTimeColor
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onSignOutClick,
                            modifier = Modifier.testTag("sign_out_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(tr(lang, "সাইন আউট", "Sign Out"))
                        }
                    }
                }
            }
        }

        // Language Setting Card (Immediate English / বাংলা / हिन्दी switch)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text(
                                text = tr(lang, "ভাষা (Language)", "Language / ভাষা / भाषा", "भाषा (Language)"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = tr(
                                    lang,
                                    "রিস্টার্ট ছাড়াই সম্পূর্ণ অ্যাপের ভাষা পরিবর্তন করুন",
                                    "Switch the entire app language immediately without restart",
                                    "बिना रीस्टार्ट किए पूरे ऐप की भाषा तुरंत बदलें"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LanguageOptionCard(
                            title = "English",
                            subtitle = tr(lang, "ইংরেজি (ডিফল্ট)", "Default", "अंग्रेज़ी (डिफ़ॉल्ट)"),
                            selected = isEnglishLang(lang),
                            onClick = { onLanguageChanged(LANG_EN) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lang_option_en")
                        )
                        LanguageOptionCard(
                            title = "বাংলা",
                            subtitle = tr(lang, "বাংলা", "Bangla", "बांग्ला"),
                            selected = isBanglaLang(lang),
                            onClick = { onLanguageChanged(LANG_BN) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lang_option_bn")
                        )
                        LanguageOptionCard(
                            title = "हिन्दी",
                            subtitle = tr(lang, "হিন্দি", "Hindi", "हिन्दी"),
                            selected = isHindiLang(lang),
                            onClick = { onLanguageChanged(LANG_HI) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lang_option_hi")
                        )
                    }
                }
            }
        }

        // App Version, What's New & About Card (Play Store release — no self-update)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("app_about_settings_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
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
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column {
                                Text(
                                    text = tr(lang, "অ্যাপ ভার্সন ও পরিচিতি", "App Version & About"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = tr(
                                        lang,
                                        "নূর বাংলা — ইসলামিক নামাজ, কুরআন ও দোয়া অ্যাপ",
                                        "Nur Bangla — Islamic Prayer Times, Quran & Dua App",
                                        "नूर बांग्ला — इस्लामिक नमाज़, क़ुरआन और दुआ ऐप"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("settings_app_version_badge")
                        ) {
                            Text(
                                text = "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("whats_new_section")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = tr(
                                    lang,
                                    "নতুন যা যুক্ত হয়েছে (v${BuildConfig.VERSION_NAME}):",
                                    "What's New (v${BuildConfig.VERSION_NAME}):",
                                    "नया क्या है (v${BuildConfig.VERSION_NAME}):"
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = tr(
                                    lang,
                                    "• নতুন ব্যবহারকারীদের জন্য ডিফল্ট ভাষা ইংরেজি + প্রথমবার ওপেনে ভাষা বাছাই স্ক্রিন (English / বাংলা / हिन्दी)।\n• সম্পূর্ণ হিন্দি ভাষা যুক্ত হয়েছে — সকল স্ক্রিন, দেবনাগরী সংখ্যা, তারিখ, ১,০৯৫ দৈনিক আয়াত ও হাদিস সমর্থন।\n• শেয়ার কার্ডে ৩০টি ভিন্ন ইসলামিক কার্ড ডিজাইন (বর্ডার, আর্চ, ক্যালিগ্রাফি, মসজিদ, কা'বা, সূর্যাস্ত, রমজান ও আরও অনেক কিছু)।",
                                    "• English is now the default language with a first-run language picker (English / বাংলা / हिन्दी).\n• Full Hindi language added across all screens, Devanagari digits, dates, 1,095 Daily Ayahs & Daily Hadiths.\n• 30 distinct Islamic Share Card Designs (Mosque Arch, Kaaba Silhouette, Calligraphy, Lanterns, Sunset, Watercolors & more) combinable with all 12 themes, 2 formats & 5 font sizes.",
                                    "• नए यूज़र्स के लिए अंग्रेज़ी डिफ़ॉल्ट भाषा + पहली बार खोलने पर भाषा चुनने की स्क्रीन (English / বাংলা / हिन्दी)।\n• पूरा हिन्दी सपोर्ट — सभी स्क्रीन, देवनागरी अंक, तारीख़, १,०९५ दैनिक आयतें और हदीसें।\n• शेयर कार्ड के लिए ३० अलग इस्लामिक कार्ड डिज़ाइन (मस्जिद मेहराब, काबा, कैलीग्राफ़ी, रमज़ान लालटेन, सूर्यास्त व अन्य)।"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    // Dedicated App Download Link Card inside Settings (Single source: AppLinks.APP_DOWNLOAD_URL)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .combinedClickable(
                                onClick = {
                                    val opened = AppLinks.openDownloadPage(context)
                                    if (!opened) {
                                        onStatusMessage(
                                            tr(lang, "ব্রাউজার খোলা যায়নি", "Could not open browser")
                                        )
                                    }
                                },
                                onLongClick = {
                                    AppLinks.copyDownloadLink(context, showToast = true, lang = lang)
                                }
                            )
                            .testTag("settings_app_download_link_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Link,
                                    contentDescription = "GitHub repo and app link to download",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "GitHub repo and app link to download",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = tr(
                                            lang,
                                            "গিটহাব রিপো ও অ্যাপ ডাউনলোড লিংক",
                                            "গিটহাব রিপো ও অ্যাপ ডাউনলোড লিংক",
                                            "गिटहब रिपो और ऐप डाउनलोड लिंक"
                                        ),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            Text(
                                text = tr(
                                    lang,
                                    "অ্যাপ লিংক — একবার চাপলে খুলবে, চেপে ধরে রাখলে কপি হবে / Tap to open, long-press to copy",
                                    "Tap to open, long-press to copy / অ্যাপ লিংক — একবার চাপলে খুলবে, চেপে ধরে রাখলে কপি হবে",
                                    "खोलने के लिए टैप करें, कॉपी करने के लिए दबाकर रखें / Tap to open, long-press to copy"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = AppLinks.APP_DOWNLOAD_URL,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    // About Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_about_developer_row"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = tr(lang, "পরিচিতি (About)", "About"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = tr(
                                    lang,
                                    "ডেভেলপার: বুলবুল আহমেদ • Developed by Bulbul Ahmed © 2026",
                                    "Developed by Bulbul Ahmed © 2026",
                                    "डेवलपर: बुलबुल अहमद • Developed by Bulbul Ahmed © 2026"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Share Section — Ayah Count / Passage Length Control (v1.16)
        item {
            val selectedLength = AyahPassageLength.fromId(uiState.settings.ayahPassageLengthId)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_share_section_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = tr(lang, "শেয়ার সেটিংস", "Share", "शेयर सेटिंग्स"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = tr(
                            lang,
                            "আয়াত সংখ্যা (দৈনিক আয়াত শেয়ার কার্ড, প্রিভিউ ও ভিডিও)",
                            "Ayah count (Daily Ayah share card, preview & video)",
                            "आयत संख्या (दैनिक आयत शेयर कार्ड, प्रीव्यू और वीडियो)"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AyahPassageLength.entries.forEach { option ->
                            FilterChip(
                                selected = selectedLength == option,
                                onClick = { onAyahPassageLengthChanged(option) },
                                label = {
                                    Text(
                                        text = option.label(lang),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                modifier = Modifier
                                    .weight(if (option == AyahPassageLength.FULL) 1.55f else 0.85f)
                                    .testTag("settings_ayah_count_${option.id}")
                            )
                        }
                    }
                }
            }
        }

        // Hijri Date Moon-Sighting Adjustment (+/- 1 day)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                text = tr(lang, "হিজরি তারিখ সমন্বয় (চাঁদ দেখা)", "Hijri Date Adjustment (Moon Sighting)"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = tr(
                                    lang,
                                    "স্থানীয় চাঁদ দেখার পার্থক্যের জন্য ±১ দিন সমন্বয় করুন",
                                    "Adjust ±1 day to match local moon sighting"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(-1, 0, 1).forEach { offset ->
                            val label = when (offset) {
                                -1 -> tr(lang, "-১ দিন", "-1 Day", "-१ दिन")
                                1 -> tr(lang, "+১ দিন", "+1 Day", "+१ दिन")
                                else -> tr(lang, "০ (অটো)", "0 (Auto)", "० (ऑटो)")
                            }
                            FilterChip(
                                selected = uiState.settings.hijriDayOffset == offset,
                                onClick = { onHijriDayOffsetChanged(offset) },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_hijri_offset_$offset")
                            )
                        }
                    }

                    Text(
                        text = "${tr(lang, "বর্তমান হিজরি তারিখ", "Current Hijri Date")}: ${uiState.hijriDate}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Quran Audio Reciter & Daily Goal Settings
        item {
            val activeReciter = QuranReciter.fromId(uiState.settings.quranReciterId)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.RecordVoiceOver,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                text = tr(lang, "কুরআন অডিও ও দৈনিক লক্ষ্য", "Quran Audio & Daily Goal"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = tr(
                                    lang,
                                    "আরবি তিলাওয়াতের ক্বারী ও প্রতিদিনের আয়াত লক্ষ্য নির্ধারণ করুন",
                                    "Choose Arabic reciter & daily Ayah reading goal"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Text(
                        text = tr(lang, "ক্বারী নির্বাচন করুন (অনলাইন স্ট্রিমিং):", "Select Reciter (Online Streaming):"),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        QuranReciter.entries.forEach { reciter ->
                            val selected = activeReciter == reciter
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onQuranReciterChanged(reciter) }
                                    .testTag("settings_reciter_${reciter.id}"),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(12.dp)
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
                                            text = reciter.displayName(lang),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                        Text(
                                            text = reciter.style(lang),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = tr(lang, "নির্বাচিত", "Selected"),
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider()

                    Text(
                        text = tr(lang, "দৈনিক কুরআন লক্ষ্য (প্রতিদিন আয়াত সংখ্যা):", "Daily Quran Goal (Ayahs per Day):"),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(listOf(5, 10), listOf(20, 30)).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { goalCount ->
                                    FilterChip(
                                        selected = uiState.settings.dailyQuranGoal == goalCount,
                                        onClick = { onDailyQuranGoalChanged(goalCount) },
                                        label = {
                                            Text(
                                                tr(
                                                    lang,
                                                    "${BanglaUtils.toBanglaNumber(goalCount)} আয়াত",
                                                    "$goalCount Ayahs",
                                                    "${BanglaUtils.toHindiNumber(goalCount)} आयतें"
                                                )
                                            )
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("settings_quran_goal_$goalCount")
                                    )
                                }
                            }
                        }
                    }
                    Text(
                        text = tr(
                            lang,
                            "আজকের অগ্রগতি: ${BanglaUtils.toBanglaNumber(uiState.dailyQuranReadCount)} / ${BanglaUtils.toBanglaNumber(uiState.settings.dailyQuranGoal)} আয়াত (প্রতিদিন মধ্যরাতে রিসেট হয়)",
                            "Today's progress: ${uiState.dailyQuranReadCount} / ${uiState.settings.dailyQuranGoal} Ayahs (resets daily)",
                            "आज की प्रगति: ${BanglaUtils.toHindiNumber(uiState.dailyQuranReadCount)} / ${BanglaUtils.toHindiNumber(uiState.settings.dailyQuranGoal)} आयतें (रोज़ रीसेट)"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Home Screen Widget Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Widgets,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                text = tr(lang, "হোম স্ক্রিন উইজেট", "Home Screen Widget"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = tr(
                                    lang,
                                    "পরবর্তী নামাজ, লাইভ কাউন্টডাউন, সাহরি, ইফতার ও হিজরি তারিখ সরাসরি হোম স্ক্রিনে দেখুন",
                                    "See next prayer, live countdown, Sehri, Iftar & Hijri date right on your home screen"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val pinned = PrayerTimesWidgetProvider.requestPinWidget(context)
                                if (pinned) {
                                    onStatusMessage(
                                        tr(
                                            lang,
                                            "হোম স্ক্রিনে উইজেট যোগ করার পপ-আপ খোলা হয়েছে",
                                            "System prompt opened to pin widget to home screen"
                                        )
                                    )
                                } else {
                                    showWidgetGuideDialog = true
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("add_widget_home_button")
                        ) {
                            Icon(Icons.Default.Widgets, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(tr(lang, "হোম স্ক্রিনে উইজেট যোগ করুন", "Add widget to home screen"))
                        }
                        OutlinedButton(
                            onClick = { showWidgetGuideDialog = true },
                            modifier = Modifier.testTag("widget_help_button")
                        ) {
                            Text(tr(lang, "নিয়ম", "Guide"))
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val pinned = com.example.widget.CompactPrayerCountdownWidgetProvider.requestPinWidget(context)
                                if (pinned) {
                                    onStatusMessage(
                                        tr(
                                            lang,
                                            "কম্প্যাক্ট ২×১ উইজেট যোগ করার পপ-আপ খোলা হয়েছে",
                                            "System prompt opened to pin Compact 2x1 widget"
                                        )
                                    )
                                } else {
                                    showWidgetGuideDialog = true
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("add_compact_widget_home_button")
                        ) {
                            Text(tr(lang, "কম্প্যাক্ট (২×১)", "Compact (2×1)"))
                        }
                        OutlinedButton(
                            onClick = {
                                val pinned = com.example.widget.DailyInspirationWidgetProvider.requestPinWidget(context)
                                if (pinned) {
                                    onStatusMessage(
                                        tr(
                                            lang,
                                            "দৈনিক আয়াত/হাদিস উইজেট যোগ করার পপ-আপ খোলা হয়েছে",
                                            "System prompt opened to pin Daily Ayah/Hadith widget"
                                        )
                                    )
                                } else {
                                    showWidgetGuideDialog = true
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("add_daily_widget_home_button")
                        ) {
                            Text(tr(lang, "দৈনিক আয়াত/হাদিস", "Daily Ayah/Hadith"))
                        }
                    }
                }
            }
        }

        // Auto Location (GPS), Manual 64-District Selector & Calculation Method Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_location_section"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.GpsFixed, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = tr(lang, "লোকেশন ও নামাজ গণনা", "Location & Prayer Calculation"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // GPS Toggle at top of Location section
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr(lang, "বর্তমান লোকেশন ব্যবহার করুন (জিপিএস)", "Use my current location (GPS)"),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = tr(
                                    lang,
                                    "বিদেশে ভ্রমণ করলে স্বয়ংক্রিয়ভাবে দেশ, শহর ও টাইমজোন অনুযায়ী সময় দেখাবে",
                                    "Auto-detects country, city & timezone when traveling abroad"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.size(8.dp))
                        Switch(
                            checked = uiState.settings.useGps,
                            onCheckedChange = { checked ->
                                if (checked) {
                                    val hasPerm = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (hasPerm) {
                                        onUseGpsChanged(true)
                                        fetchGpsNow()
                                    } else {
                                        locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                    }
                                } else {
                                    onUseGpsChanged(false)
                                }
                            },
                            modifier = Modifier.testTag("gps_location_switch")
                        )
                    }

                    // Active location & timezone summary pill
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "${tr(lang, "সক্রিয় অবস্থান", "Active Location")}: ${uiState.locationDisplayTitle}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "${tr(lang, "টাইমজোন", "Timezone")}: ${uiState.activeTimeZoneId} (${uiState.todaySchedule?.timeZoneLabel ?: ""})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Detect GPS Location button (moved from Prayer tab top bar into Location settings)
                    OutlinedButton(
                        onClick = {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                onUseGpsChanged(true)
                                fetchGpsNow()
                            } else {
                                locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_gps_detect_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.GpsFixed,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = tr(
                                lang,
                                "অটো জিপিএস লোকেশন নিন",
                                "Detect Current GPS Location",
                                "वर्तमान जीपीएस लोकेशन पता करें"
                            ),
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Manual 64-district selector below GPS toggle
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showDistrictSheet = true }
                            .testTag("settings_district_selector"),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Column {
                                    Text(
                                        text = tr(lang, "ম্যানুয়াল জেলা নির্বাচন (বাংলাদেশ ৬৪ জেলা)", "Manual District (Bangladesh 64 Districts)"),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${uiState.activeDistrict.displayName(lang)} • ${uiState.activeDistrict.displayDivision(lang)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = tr(lang, "পরিবর্তন", "Select"),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    HorizontalDivider()

                    // Asr Juristic Method
                    Text(
                        text = tr(lang, "আসরের হিসাব (মাজহাব):", "Asr Calculation Method:"),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AsrMethod.entries.forEach { method ->
                            FilterChip(
                                selected = uiState.settings.asrMethod == method,
                                onClick = { onAsrMethodChanged(method) },
                                label = { Text(method.shortTitle(lang)) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Calculation Method Selector (Auto, IFB/Karachi, MWL, ISNA, Umm al-Qura, Egypt)
                    Text(
                        text = tr(lang, "নামাজ গণনা পদ্ধতি:", "Prayer Calculation Method:"),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CalculationMethod.entries.forEach { method ->
                            val selected = uiState.settings.calculationMethod == method
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onCalculationMethodChanged(method) },
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = method.title(lang),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = 8.dp)
                                    )
                                    if (selected) {
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = tr(lang, "নির্বাচিত", "Selected"),
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Appearance & Theme Engine (moved quick theme action into Settings Appearance section)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_appearance_section"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = tr(lang, "অ্যাপিয়ারেন্স ও থিম", "Appearance & Theme", "अपीयरेंस और थीम"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = uiState.settings.themeMode == mode,
                                onClick = { onThemeModeChanged(mode) },
                                label = { Text(mode.title(lang), style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_theme_mode_${mode.name.lowercase()}")
                            )
                        }
                    }

                    Text(
                        text = tr(lang, "থিমের রঙ বেছে নিন (৬টি থিম):", "Choose Color Theme (6 Themes):"),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        AccentTheme.entries.chunked(3).forEach { rowThemes ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowThemes.forEach { accent ->
                                    AccentSwatch(
                                        title = accent.title(lang),
                                        primaryColor = Color(accent.primaryColorHex),
                                        secondaryColor = Color(accent.secondaryColorHex),
                                        selected = uiState.settings.accentTheme == accent,
                                        onClick = { onAccentThemeChanged(accent) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("accent_swatch_${accent.name}")
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Per-Prayer Adhan Sound & Notification Settings (merged with pre-prayer reminder)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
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
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text(
                                    text = tr(lang, "প্রতি ওয়াক্তের আযান ও নোটিফিকেশন", "Per-Prayer Adhan & Notifications"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = tr(
                                        lang,
                                        "প্রতিটি নামাজের জন্য আলাদা চালু/বন্ধ, আযানের সুর ও পূর্ব-রিমাইন্ডার বেছে নিন",
                                        "Toggle notifications, choose Adhan voice & pre-prayer reminder per prayer"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        TextButton(
                            onClick = {
                                AdhanAlarmReceiver.stopActiveAudio(context)
                                onStatusMessage(
                                    tr(lang, "আযান শব্দ বন্ধ করা হয়েছে", "Adhan sound stopped")
                                )
                            },
                            modifier = Modifier.testTag("stop_adhan_audio_button")
                        ) {
                            Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(tr(lang, "বন্ধ", "Stop"))
                        }
                    }

                    if (adhanPlayback.isPlaying) {
                        val posSec = (adhanPlayback.positionMs / 1000).coerceAtLeast(0)
                        val durSec = (adhanPlayback.durationMs / 1000).coerceAtLeast(1)
                        val progress = (adhanPlayback.positionMs.toFloat() / adhanPlayback.durationMs.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                        val timeText = String.format(
                            java.util.Locale.US,
                            "%02d:%02d / %02d:%02d",
                            posSec / 60, posSec % 60,
                            durSec / 60, durSec % 60
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("adhan_now_playing_banner")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = tr(
                                                lang,
                                                "চলছে: ${adhanPlayback.voice.titleBn}",
                                                "Playing: ${adhanPlayback.voice.titleEn}",
                                                "चल रहा है: ${adhanPlayback.voice.titleHi}"
                                            ),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            text = BanglaUtils.formatDigits(timeText, lang),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            AdhanAlarmReceiver.stopActiveAudio(context)
                                            onStatusMessage(tr(lang, "আযান বন্ধ করা হয়েছে", "Adhan stopped"))
                                        },
                                        modifier = Modifier.testTag("adhan_banner_stop_button")
                                    ) {
                                        Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.size(4.dp))
                                        Text(tr(lang, "থামান", "Stop"))
                                    }
                                }
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(4.dp))
                                )
                            }
                        }
                    }

                    if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_notification_explanation_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = tr(
                                        lang,
                                        "নামাজ শুরু হওয়ার সাথে সাথে আযান ও শেষ সময়সহ নোটিফিকেশন পেতে অনুগ্রহ করে নোটিফিকেশন অনুমতি চালু করুন।",
                                        "Turn on notification permission so prayer-time alerts arrive reliably with Adhan and each prayer's end time.",
                                        "नमाज़ शुरू होते ही अज़ान और समाप्ति समय के साथ नोटिफ़िकेशन पाने के लिए कृपया नोटिफ़िकेशन अनुमति चालू करें।"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Button(
                                    onClick = { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("allow_notifications_button")
                                ) {
                                    Text(tr(lang, "নোটিফিকেশন অনুমতি দিন", "Allow Notifications", "नोटिफ़िकेशन अनुमति दें"))
                                }
                            }
                        }
                    }

                    Text(
                        text = tr(
                            lang,
                            "ভ্রমণের সময় অটো-সিঙ্ক টাইমজোন (${uiState.activeTimeZoneId}) অনুযায়ী স্থানীয় সময়ে অ্যালার্ট বাজবে।",
                            "Alerts automatically sync to your local travel timezone (${uiState.activeTimeZoneId}).",
                            "यात्रा के दौरान अलर्ट आपके स्थानीय टाइमज़ोन (${uiState.activeTimeZoneId}) के अनुसार अपने आप सिंक होंगे।"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )

                    WaqtType.entries.forEach { waqt ->
                        val setting = uiState.settings.alertConfig.settingFor(waqt)
                        Surface(
                            color = if (setting.enabled) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("prayer_alert_card_${waqt.key}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = waqt.title(lang),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (setting.enabled) {
                                                val remStr = if (setting.reminderMinutesBefore > 0) {
                                                    tr(
                                                        lang,
                                                        " • ${BanglaUtils.toBanglaNumber(setting.reminderMinutesBefore)} মি. আগে",
                                                        " • ${setting.reminderMinutesBefore}m before",
                                                        " • ${BanglaUtils.toHindiNumber(setting.reminderMinutesBefore)} मि. पहले"
                                                    )
                                                } else {
                                                    ""
                                                }
                                                "${setting.voice.title(lang)}$remStr"
                                            } else {
                                                tr(lang, "নোটিফিকেশন বন্ধ আছে", "Notifications off")
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = setting.enabled,
                                        onCheckedChange = { enabled -> onWaqtEnabledChanged(waqt, enabled) },
                                        modifier = Modifier.testTag("prayer_toggle_${waqt.key}")
                                    )
                                }

                                if (setting.enabled) {
                                    // Adhan Sound Selection (3 Adhan voices + Beep + Silent/Vibrate)
                                    Text(
                                        text = tr(lang, "আযানের সুর:", "Adhan Sound:"),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        listOf(AdhanVoice.MAKKAH, AdhanVoice.MADINAH, AdhanVoice.AL_AQSA).forEach { voice ->
                                            FilterChip(
                                                selected = setting.voice == voice,
                                                onClick = { onWaqtAdhanVoiceChanged(waqt, voice) },
                                                label = {
                                                    Text(
                                                        text = voice.shortTitle(lang),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        maxLines = 1
                                                    )
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("prayer_voice_${waqt.key}_${voice.name.lowercase()}")
                                            )
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        listOf(AdhanVoice.ADHAN_TONE, AdhanVoice.SHORT_BEEP, AdhanVoice.SILENT_VIBRATE).forEach { voice ->
                                            FilterChip(
                                                selected = setting.voice == voice,
                                                onClick = { onWaqtAdhanVoiceChanged(waqt, voice) },
                                                label = {
                                                    Text(
                                                        text = when (voice) {
                                                            AdhanVoice.ADHAN_TONE -> voice.shortTitle(lang)
                                                            AdhanVoice.SILENT_VIBRATE -> tr(lang, "ভাইব্রেট", "Vibrate")
                                                            else -> tr(lang, "বিপ", "Beep")
                                                        },
                                                        style = MaterialTheme.typography.labelSmall,
                                                        maxLines = 1
                                                    )
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("prayer_voice_${waqt.key}_${voice.name.lowercase()}")
                                            )
                                        }
                                    }

                                    // Per-prayer "Remind X minutes before" (Off / 5 / 10 / 15 min)
                                    Text(
                                        text = tr(lang, "কত মিনিট আগে রিমাইন্ডার:", "Remind before prayer:"),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        listOf(listOf(0, 5), listOf(10, 15)).forEach { pair ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                pair.forEach { mins ->
                                                    FilterChip(
                                                        selected = setting.reminderMinutesBefore == mins,
                                                        onClick = { onWaqtReminderMinutesChanged(waqt, mins) },
                                                        label = {
                                                            Text(
                                                                text = if (mins == 0) {
                                                                    tr(lang, "বন্ধ", "Off")
                                                                } else {
                                                                    "${BanglaUtils.formatNumber(mins, lang)} ${tr(lang, "মিনিট", "min")}"
                                                                },
                                                                style = MaterialTheme.typography.labelSmall
                                                            )
                                                        },
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .testTag("prayer_reminder_${waqt.key}_$mins")
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // Test Notification Button for this prayer
                                    OutlinedButton(
                                        onClick = {
                                            AdhanAlarmReceiver.triggerAlert(
                                                context = context,
                                                waqt = waqt,
                                                voice = setting.voice,
                                                isPreReminder = false,
                                                preMinutes = setting.reminderMinutesBefore,
                                                languageCode = lang,
                                                isTestMode = true
                                            )
                                            onStatusMessage(
                                                tr(
                                                    lang,
                                                    "${waqt.titleBn} টেস্ট নোটিফিকেশন পাঠানো হয়েছে (${setting.voice.shortTitleBn})",
                                                    "Test notification triggered for ${waqt.titleEn} (${setting.voice.shortTitleEn})",
                                                    "${waqt.titleHi} टेस्ट नोटिफिकेशन भेजा गया (${setting.voice.shortTitleHi})"
                                                )
                                            )
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("test_notif_${waqt.key}"),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.size(6.dp))
                                        Text(
                                            tr(
                                                lang,
                                                "${waqt.titleBn} টেস্ট নোটিফিকেশন",
                                                "Test ${waqt.titleEn} notification",
                                                "${waqt.titleHi} टेस्ट नोटिफिकेशन"
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDistrictSheet) {
        DistrictPickerSheet(
            selectedDistrictId = if (uiState.settings.useGps) "" else uiState.activeDistrict.id,
            onSelect = { district ->
                onSelectDistrict(district)
                showDistrictSheet = false
            },
            onDismiss = { showDistrictSheet = false }
        )
    }

    if (showWidgetGuideDialog) {
        AlertDialog(
            onDismissRequest = { showWidgetGuideDialog = false },
            title = {
                Text(
                    text = tr(lang, "হোম স্ক্রিনে উইজেট যোগ করার নিয়ম", "How to Add Home Screen Widget"),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = tr(
                        lang,
                        "১. ফোনের হোম স্ক্রিনের ফাঁকা জায়গায় কিছুক্ষণ চেপে ধরুন।\n২. নিচের মেনু থেকে \"উইজেট (Widgets)\" অপশনে ট্যাপ করুন।\n৩. তালিকা থেকে \"নূর বাংলা নামাজের সময়সূচী\" খুঁজে বের করে হোম স্ক্রিনে টেনে বসিয়ে দিন।\n\nউইজেটটি আপনার ভাষা (English/বাংলা/हिन्दी), লাইট/ডার্ক থিম, লোকেশন ও টাইমজোন অনুযায়ী স্বয়ংক্রিয়ভাবে আপডেট হবে।",
                        "1. Touch and hold an empty space on your phone's Home screen.\n2. Tap \"Widgets\" from the menu.\n3. Find \"Nur Bangla Prayer Times\" and drag it onto your Home screen.\n\nThe widget automatically syncs with your app language (English/Bangla/Hindi), Light/Dark theme, location, and timezone.",
                        "१. अपने फ़ोन की होम स्क्रीन पर खाली जगह को दबाकर रखें।\n२. मेन्यू से \"Widgets\" पर टैप करें।\n३. \"Nur Bangla Prayer Times\" खोजें और होम स्क्रीन पर रखें।\n\nविजेट आपकी ऐप भाषा (English/বাংলা/हिन्दी), लाइट/डार्क थीम, लोकेशन और टाइमज़ोन के अनुसार अपने आप अपडेट होगा।"
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = { showWidgetGuideDialog = false }) {
                    Text(tr(lang, "বুঝেছি", "Got it"))
                }
            }
        )
    }
}

@Composable
private fun LanguageOptionCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .then(
                if (selected) Modifier.border(2.dp, primary, RoundedCornerShape(14.dp))
                else Modifier
            ),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun AccentSwatch(
    title: String,
    primaryColor: Color,
    secondaryColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .then(
                if (selected) Modifier.border(2.dp, primaryColor, RoundedCornerShape(14.dp))
                else Modifier
            ),
        color = primaryColor.copy(alpha = 0.12f),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(primaryColor)
                )
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(secondaryColor)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}
