package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AccessTimeFilled
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.Settings
import androidx.core.content.ContextCompat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.alarm.AdhanAlarmScheduler
import com.example.data.local.LocalAppSettings
import com.example.data.local.PreferencesDataStore
import com.example.data.repository.NoorRepository
import com.example.ui.screens.AsmaulHusnaScreen
import com.example.ui.screens.DailyInspirationScreen
import com.example.ui.screens.DuaAzkarScreen
import com.example.ui.screens.FirstRunLanguagePickerScreen
import com.example.ui.screens.FullScreenVideoPreviewScreen
import com.example.ui.screens.HadithTabScreen
import com.example.ui.screens.HajjUmrahGuideScreen
import com.example.ui.screens.HalalFinderScreen
import com.example.ui.screens.HijriCalendarScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.IslamicToolsScreen
import com.example.ui.screens.MosqueFinderScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.QuranSearchScreen
import com.example.ui.screens.RamadanCalendarScreen
import com.example.ui.screens.VideoPreviewRequest
import com.example.ui.screens.ZakatCalculatorScreen
import com.example.ui.theme.NoorBanglaTheme
import com.example.util.AppLanguage
import com.example.util.AudioPlaybackSpeed
import com.example.util.LANG_BN
import com.example.util.LANG_HI
import com.example.util.LocalAppLanguage
import com.example.util.normalizeLanguageCode
import com.example.util.tr
import com.example.widget.PrayerTimesWidgetProvider
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import java.util.Locale

private const val ROUTE_HIJRI_CALENDAR = "hijri_calendar"
private const val ROUTE_DUA_AZKAR = "dua_azkar"
private const val ROUTE_ASMAUL_HUSNA = "asmaul_husna"
private const val ROUTE_RAMADAN_CALENDAR = "ramadan_calendar"
private const val ROUTE_ZAKAT_CALCULATOR = "zakat_calculator"
private const val ROUTE_MOSQUE_FINDER = "mosque_finder"
private const val ROUTE_DAILY_INSPIRATION = "daily_inspiration"
private const val ROUTE_HAJJ_UMRAH_GUIDE = "hajj_umrah_guide"
private const val ROUTE_HALAL_FINDER = "halal_finder"
private const val ROUTE_PERMANENT_TIMETABLE = "permanent_timetable"
private const val ROUTE_ISLAMIC_QUIZ = "islamic_quiz"
private const val ROUTE_ISLAMIC_NAMES = "islamic_names"
private const val ROUTE_RUQYAH = "ruqyah_shariah"
private const val ROUTE_DAILY_TALIM = "daily_talim"
private const val ROUTE_QURAN_LEARNING = "quran_learning"
private const val ROUTE_ISLAMIC_BOOKS = "islamic_books"
private const val ROUTE_MOSQUE_JAMAAT_BOARD = "mosque_jamaat_board"
private const val ROUTE_PRAYER_GUIDE = "prayer_guide/{waqtKey}"
private fun prayerGuideRoute(waqt: com.example.data.model.WaqtType): String = "prayer_guide/${waqt.key}"
internal const val ROUTE_VIDEO_PREVIEW = "video_preview"

internal enum class NoorRoute(
    val route: String,
    val labelBn: String,
    val labelEn: String,
    val labelHi: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "সময়সূচী", "Prayer", "नमाज़", Icons.Filled.AccessTimeFilled, Icons.Outlined.AccessTime),
    QURAN("quran", "কুরআন", "Quran", "क़ुरआन", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    HADITH("hadith", "হাদিস", "Hadith", "हदीस", Icons.Filled.LibraryBooks, Icons.Outlined.LibraryBooks),
    TOOLS("tools", "টুলস", "Tools", "टूल्स", Icons.Filled.Explore, Icons.Outlined.Explore),
    PROFILE("profile", "সেটিংস", "Settings", "सेटिंग्स", Icons.Filled.Settings, Icons.Outlined.Settings);

    fun label(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> labelBn
        LANG_HI -> labelHi
        else -> labelEn
    }
}

sealed class AppSessionState {
    data object Unauthenticated : AppSessionState()
    data class Guest(val guestUserId: String) : AppSessionState()
    data class GuestPendingMigration(val guestUserId: String, val signedInUserId: String) : AppSessionState()
    data class SignedIn(val userId: String) : AppSessionState()
}

/**
 * Pure session resolver determining whether the app shows AuthScreen, Guest Mode,
 * Guest -> Cloud migration prompt, or Signed-In Mode.
 */
fun resolveAppSession(
    firebaseUid: String?,
    isGuestMode: Boolean,
    guestUserId: String,
    isSigningOut: Boolean = false
): AppSessionState {
    if (isSigningOut && guestUserId.isNotBlank()) {
        return AppSessionState.Guest(guestUserId)
    }
    if (!firebaseUid.isNullOrBlank()) {
        return if (isGuestMode && guestUserId.isNotBlank()) {
            AppSessionState.GuestPendingMigration(
                guestUserId = guestUserId,
                signedInUserId = firebaseUid
            )
        } else {
            AppSessionState.SignedIn(firebaseUid)
        }
    }
    if (isGuestMode && guestUserId.isNotBlank()) {
        return AppSessionState.Guest(guestUserId)
    }
    return AppSessionState.Unauthenticated
}

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

@Composable
fun NoorApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefsStore = remember(context) { PreferencesDataStore(context) }
    val loadedSettings by prefsStore.settingsFlow.collectAsStateWithLifecycle(initialValue = null)
    val appSettings = loadedSettings ?: LocalAppSettings()

    LaunchedEffect(appSettings.languageCode) {
        Locale.setDefault(AppLanguage.fromCode(appSettings.languageCode).toLocale())
    }

    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    var isSigningOut by remember { mutableStateOf(false) }
    var isUploadingGuestData by remember { mutableStateOf(false) }
    var transitionMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(currentUser) {
        if (currentUser == null) {
            isSigningOut = false
        }
    }

    CompositionLocalProvider(LocalAppLanguage provides appSettings.languageCode) {
        NoorBanglaTheme(
            themeMode = appSettings.themeMode,
            accentTheme = appSettings.accentTheme
        ) {
            if (loadedSettings == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                )
            } else {
                val lang = appSettings.languageCode
                val session = resolveAppSession(
                    firebaseUid = currentUser?.uid,
                    isGuestMode = appSettings.isGuestMode,
                    guestUserId = appSettings.guestUserId,
                    isSigningOut = isSigningOut
                )

                when (session) {
                    is AppSessionState.Unauthenticated -> {
                        AuthScreen(
                            onAuthSuccess = {
                                // AuthStateListener automatically transitions to SignedIn or GuestPendingMigration
                            },
                            onContinueAsGuest = {
                                scope.launch {
                                    prefsStore.enableGuestMode()
                                }
                            },
                            onLanguageSelected = { code ->
                                scope.launch { prefsStore.setLanguageCode(code) }
                            }
                        )
                    }

                    is AppSessionState.Guest -> {
                        if (!appSettings.languagePickerCompleted) {
                            FirstRunLanguagePickerScreen(
                                onConfirmLanguage = { code ->
                                    scope.launch {
                                        prefsStore.completeFirstRunLanguageSelection(code)
                                    }
                                }
                            )
                        } else {
                            key(session.guestUserId) {
                                MainNoorContent(
                                    currentUserId = session.guestUserId,
                                    isGuest = true,
                                    initialBannerMessage = transitionMessage,
                                    onConsumeInitialBannerMessage = { transitionMessage = null },
                                    onGuestGoogleSignInSuccess = {
                                        // AuthStateListener detects firebaseUid while isGuestMode == true
                                        // and transitions deterministically to GuestPendingMigration.
                                    },
                                    onSignOutToGuest = {}
                                )
                            }
                        }
                    }

                    is AppSessionState.GuestPendingMigration -> {
                        if (!appSettings.languagePickerCompleted) {
                            FirstRunLanguagePickerScreen(
                                onConfirmLanguage = { code ->
                                    scope.launch {
                                        prefsStore.completeFirstRunLanguageSelection(code)
                                    }
                                }
                            )
                        } else {
                            key(session.guestUserId) {
                                MainNoorContent(
                                    currentUserId = session.guestUserId,
                                    isGuest = true,
                                    initialBannerMessage = transitionMessage,
                                    onConsumeInitialBannerMessage = { transitionMessage = null },
                                    onGuestGoogleSignInSuccess = {},
                                    onSignOutToGuest = {}
                                )
                            }
                        }

                        AlertDialog(
                            onDismissRequest = {
                                if (!isUploadingGuestData) {
                                    scope.launch {
                                        val repo = NoorRepository(context)
                                        repo.migrateLocalBookmarksToUser(session.guestUserId, session.signedInUserId)
                                        prefsStore.setGuestModeEnabled(false)
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = Icons.Default.CloudUpload,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            title = {
                                Text(
                                    text = tr(
                                        lang,
                                        "লোকাল ডেটা ক্লাউডে ব্যাকআপ করবেন?",
                                        "Upload Local Data to Cloud?"
                                    ),
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            text = {
                                Text(
                                    text = tr(
                                        lang,
                                        "অতিথি মোডে সংরক্ষিত আপনার কুরআন বুকমার্ক ও সেটিংস গুগল অ্যাকাউন্টে যুক্ত (মার্জ) করে ক্লাউডে আপলোড করতে চান? আপনার লোকাল কোনো ডেটা মুছে যাবে না।",
                                        "Would you like to merge and upload your local Guest Mode bookmarks and settings to your Google account? Your local data will not be deleted."
                                    )
                                )
                            },
                            confirmButton = {
                                Button(
                                    enabled = !isUploadingGuestData,
                                    onClick = {
                                        isUploadingGuestData = true
                                        scope.launch {
                                            val repo = NoorRepository(context)
                                            val res = repo.uploadLocalGuestDataToCloud(
                                                guestUserId = session.guestUserId,
                                                signedInUserId = session.signedInUserId,
                                                settings = appSettings
                                            )
                                            prefsStore.setGuestModeEnabled(false)
                                            transitionMessage = if (res.isSuccess) {
                                                tr(
                                                    lang,
                                                    "গুগল অ্যাকাউন্ট যুক্ত হয়েছে এবং লোকাল ডেটা ক্লাউডে ব্যাকআপ করা হয়েছে",
                                                    "Signed in with Google & local data backed up to cloud"
                                                )
                                            } else {
                                                tr(
                                                    lang,
                                                    "গুগল অ্যাকাউন্ট যুক্ত হয়েছে (লোকাল ডেটা সুরক্ষিত আছে)",
                                                    "Signed in with Google (local data preserved)"
                                                )
                                            }
                                            isUploadingGuestData = false
                                        }
                                    },
                                    modifier = Modifier.testTag("guest_migrate_upload_button")
                                ) {
                                    if (isUploadingGuestData) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(modifier = Modifier.size(6.dp))
                                    }
                                    Text(tr(lang, "আপলোড ও মার্জ করুন", "Upload & Merge"))
                                }
                            },
                            dismissButton = {
                                TextButton(
                                    enabled = !isUploadingGuestData,
                                    onClick = {
                                        scope.launch {
                                            val repo = NoorRepository(context)
                                            repo.migrateLocalBookmarksToUser(session.guestUserId, session.signedInUserId)
                                            prefsStore.setGuestModeEnabled(false)
                                            transitionMessage = tr(
                                                lang,
                                                "গুগল অ্যাকাউন্টে সাইন ইন সম্পন্ন হয়েছে (লোকাল ডেটা সংরক্ষিত)",
                                                "Signed in with Google (local data kept)"
                                            )
                                        }
                                    },
                                    modifier = Modifier.testTag("guest_migrate_skip_button")
                                ) {
                                    Text(tr(lang, "আপলোড ছাড়াই চালু করুন", "Keep Local & Switch"))
                                }
                            },
                            modifier = Modifier.testTag("guest_migration_dialog")
                        )
                    }

                    is AppSessionState.SignedIn -> {
                        if (!appSettings.languagePickerCompleted) {
                            FirstRunLanguagePickerScreen(
                                onConfirmLanguage = { code ->
                                    scope.launch {
                                        prefsStore.completeFirstRunLanguageSelection(code)
                                    }
                                }
                            )
                        } else {
                            key(session.userId) {
                                MainNoorContent(
                                    currentUserId = session.userId,
                                    isGuest = false,
                                    initialBannerMessage = transitionMessage,
                                    onConsumeInitialBannerMessage = { transitionMessage = null },
                                    onGuestGoogleSignInSuccess = {},
                                    onSignOutToGuest = { credentialManager ->
                                        isSigningOut = true
                                        scope.launch {
                                            val repo = NoorRepository(context)
                                            val guestId = prefsStore.enableGuestMode()
                                            repo.migrateLocalBookmarksToUser(session.userId, guestId)
                                            transitionMessage = tr(
                                                lang,
                                                "সাইন আউট সম্পন্ন — অতিথি মোডে চালু আছে (লোকাল ডেটা সুরক্ষিত)",
                                                "Signed out — continuing in Guest Mode (local data kept)"
                                            )
                                            performSignOut(credentialManager, scope)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MainNoorContent(
    currentUserId: String,
    isGuest: Boolean,
    initialBannerMessage: String?,
    onConsumeInitialBannerMessage: () -> Unit,
    onGuestGoogleSignInSuccess: (String) -> Unit,
    onSignOutToGuest: (CredentialManager) -> Unit
) {
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val viewModel: NoorViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val repository = NoorRepository(app)
                NoorViewModel(
                    appContext = app,
                    repository = repository,
                    currentUserId = currentUserId,
                    isGuest = isGuest
                )
            }
        }
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(initialBannerMessage) {
        if (initialBannerMessage != null) {
            snackbarHostState.showSnackbar(initialBannerMessage)
            onConsumeInitialBannerMessage()
        }
    }

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    LaunchedEffect(currentUserId, uiState.settings) {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            AdhanAlarmScheduler.ensureNotificationChannel(context)
            AdhanAlarmScheduler.scheduleUpcomingAlarms(context, uiState.settings)
            PrayerTimesWidgetProvider.requestWidgetUpdate(context, uiState.settings)
        }
    }

    // First-run prayer-time notification permission prompt (Android 13+) with clear explanation
    val notifScope = rememberCoroutineScope()
    val prefsForNotif = remember(context) { PreferencesDataStore(context) }
    var showFirstRunNotifDialog by remember { mutableStateOf(false) }
    val firstRunNotifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notifScope.launch {
            prefsForNotif.markNotificationPromptShown()
            if (granted) {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                    AdhanAlarmScheduler.ensureNotificationChannel(context)
                    AdhanAlarmScheduler.scheduleUpcomingAlarms(context, uiState.settings)
                }
            }
        }
    }

    LaunchedEffect(uiState.settings.notificationPromptShown, uiState.settings.languagePickerCompleted) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            uiState.settings.languagePickerCompleted &&
            !uiState.settings.notificationPromptShown
        ) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                prefsForNotif.markNotificationPromptShown()
            } else {
                showFirstRunNotifDialog = true
            }
        }
    }

    if (showFirstRunNotifDialog) {
        AlertDialog(
            onDismissRequest = {
                showFirstRunNotifDialog = false
                notifScope.launch { prefsForNotif.markNotificationPromptShown() }
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text(
                    text = tr(
                        lang,
                        "নামাজের সময়ের নোটিফিকেশন চালু করুন",
                        "Enable Prayer-Time Notifications",
                        "नमाज़ के समय के नोटिफ़िकेशन चालू करें"
                    ),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = tr(
                        lang,
                        "প্রতি ওয়াক্তের নামাজ শুরু হলেই আযান ও শেষ সময়সহ নোটিফিকেশন পেতে অনুমতি দিন। আপনি চাইলে যেকোনো সময় Settings থেকে প্রতিটি ওয়াক্ত আলাদাভাবে চালু বা বন্ধ করতে পারবেন।",
                        "Allow notifications so you receive prayer-time alerts with Adhan and each prayer's end time as soon as a prayer starts. You can customize or turn off any prayer anytime in Settings.",
                        "हर वक़्त की नमाज़ शुरू होते ही अज़ान और समाप्ति समय के साथ नोटिफ़िकेशन पाने के लिए अनुमति दें। आप सेटिंग्स से किसी भी नमाज़ का अलर्ट कभी भी बदल सकते हैं।"
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showFirstRunNotifDialog = false
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            firstRunNotifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    },
                    modifier = Modifier.testTag("first_run_allow_notifications_button")
                ) {
                    Text(tr(lang, "অনুমতি দিন", "Allow Notifications", "अनुमति दें"))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showFirstRunNotifDialog = false
                        notifScope.launch { prefsForNotif.markNotificationPromptShown() }
                    },
                    modifier = Modifier.testTag("first_run_skip_notifications_button")
                ) {
                    Text(tr(lang, "পরে করব", "Not Now", "बाद में"))
                }
            },
            modifier = Modifier.testTag("first_run_notification_permission_dialog")
        )
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: NoorRoute.HOME.route

    val activeTabRoute = when {
        currentRoute == ROUTE_PERMANENT_TIMETABLE ||
            currentRoute == ROUTE_MOSQUE_JAMAAT_BOARD ||
            currentRoute.startsWith("prayer_guide/") -> NoorRoute.HOME.route
        currentRoute == ROUTE_QURAN_LEARNING ||
            currentRoute == ROUTE_DAILY_INSPIRATION -> NoorRoute.QURAN.route
        currentRoute in setOf(
            ROUTE_HIJRI_CALENDAR,
            ROUTE_DUA_AZKAR,
            ROUTE_ASMAUL_HUSNA,
            ROUTE_RAMADAN_CALENDAR,
            ROUTE_ZAKAT_CALCULATOR,
            ROUTE_MOSQUE_FINDER,
            ROUTE_HAJJ_UMRAH_GUIDE,
            ROUTE_HALAL_FINDER,
            ROUTE_ISLAMIC_QUIZ,
            ROUTE_ISLAMIC_NAMES,
            ROUTE_RUQYAH,
            ROUTE_DAILY_TALIM,
            ROUTE_ISLAMIC_BOOKS
        ) -> NoorRoute.TOOLS.route
        else -> currentRoute
    }

    var settingsScrollSection by remember { mutableStateOf<String?>(null) }
    var activeVideoPreviewRequest by remember { mutableStateOf<VideoPreviewRequest?>(null) }
    val isFullScreenVideoPreview = currentRoute == ROUTE_VIDEO_PREVIEW

    val openVideoPreview: (VideoPreviewRequest) -> Unit = { req ->
        activeVideoPreviewRequest = req
        navController.navigate(ROUTE_VIDEO_PREVIEW) {
            launchSingleTop = true
        }
    }

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = if (isFullScreenVideoPreview) WindowInsets(0, 0, 0, 0) else WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useNavRail && !isFullScreenVideoPreview) {
                    NavigationBar(windowInsets = WindowInsets.navigationBars) {
                        NoorRoute.entries.forEach { tab ->
                            val selected = activeTabRoute == tab.route
                            val label = tab.label(lang)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label, maxLines = 1, softWrap = false) },
                                modifier = Modifier.testTag("nav_tab_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = if (isFullScreenVideoPreview) {
                    Modifier.fillMaxSize()
                } else {
                    Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                }
            ) {
                if (useNavRail && !isFullScreenVideoPreview) {
                    NavigationRail {
                        NoorRoute.entries.forEach { tab ->
                            val selected = activeTabRoute == tab.route
                            val label = tab.label(lang)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("nav_rail_${tab.route}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = NoorRoute.HOME.route,
                        modifier = if (isFullScreenVideoPreview) {
                            Modifier.fillMaxSize()
                        } else {
                            Modifier
                                .fillMaxSize()
                                .widthIn(max = 760.dp)
                        }
                    ) {
                        composable(NoorRoute.HOME.route) {
                            HomeDashboardScreen(
                                uiState = uiState,
                                onSelectDistrict = { district ->
                                    viewModel.selectDistrict(district) { updated ->
                                        AdhanAlarmScheduler.scheduleUpcomingAlarms(context, updated)
                                    }
                                },
                                onGpsResolved = { lat, lon, placeLabel, showToast ->
                                    viewModel.updateGpsCoordinates(lat, lon, placeLabel, showToast) { updated ->
                                        AdhanAlarmScheduler.scheduleUpcomingAlarms(context, updated)
                                    }
                                },
                                onTimezoneChanged = {
                                    viewModel.refreshForTimezoneChange { updated ->
                                        AdhanAlarmScheduler.scheduleUpcomingAlarms(context, updated)
                                    }
                                },
                                onAsrMethodChanged = { method ->
                                    viewModel.setAsrMethod(method) { updated ->
                                        AdhanAlarmScheduler.scheduleUpcomingAlarms(context, updated)
                                    }
                                },
                                onCalculationMethodChanged = { method ->
                                    viewModel.setCalculationMethod(method) { updated ->
                                        AdhanAlarmScheduler.scheduleUpcomingAlarms(context, updated)
                                    }
                                },
                                onWaqtAlertModeChanged = { waqt, mode ->
                                    viewModel.setWaqtAlertMode(waqt, mode) { updated ->
                                        AdhanAlarmScheduler.scheduleUpcomingAlarms(context, updated)
                                    }
                                },
                                onThemeModeChanged = viewModel::setThemeMode,
                                onAccentThemeChanged = viewModel::setAccentTheme,
                                onOpenHijriCalendar = {
                                    navController.navigate(ROUTE_HIJRI_CALENDAR) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenRamadanCalendar = {
                                    navController.navigate(ROUTE_RAMADAN_CALENDAR) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenDailyInspiration = {
                                    navController.navigate(ROUTE_DAILY_INSPIRATION) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenQuranTab = {
                                    navigateToTab(NoorRoute.QURAN.route)
                                },
                                onRamadanModeChanged = viewModel::setRamadanMode,
                                onShareCardDesignChanged = viewModel::setShareCardDesign,
                                onAyahPassageLengthChanged = viewModel::setAyahPassageLength,
                                onAudioPlaybackSpeedChanged = viewModel::setAudioPlaybackSpeed,
                                onOpenLocationSettings = {
                                    settingsScrollSection = com.example.ui.screens.SETTINGS_SECTION_LOCATION
                                    navigateToTab(NoorRoute.PROFILE.route)
                                },
                                onOpenVideoPreview = openVideoPreview,
                                onTogglePrayerTracked = viewModel::togglePrayerTrackedToday,
                                onUpdateJamaatTimes = { cfg ->
                                    viewModel.updateJamaatTimes(cfg) { updated ->
                                        AdhanAlarmScheduler.scheduleUpcomingAlarms(context, updated)
                                    }
                                },
                                onOpenPermanentTimetable = {
                                    navController.navigate(ROUTE_PERMANENT_TIMETABLE) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenMosqueJamaatBoard = {
                                    navController.navigate(ROUTE_MOSQUE_JAMAAT_BOARD) {
                                        launchSingleTop = true
                                    }
                                },
                                onApplyAllWaqtsAdhanVoice = { voice ->
                                    viewModel.setAllWaqtsAdhanVoice(voice) { updated ->
                                        AdhanAlarmScheduler.scheduleUpcomingAlarms(context, updated)
                                    }
                                },
                                onOpenPrayerGuide = { waqt ->
                                    navController.navigate(prayerGuideRoute(waqt)) {
                                        launchSingleTop = true
                                    }
                                },
                                onStatusMessage = viewModel::showMessage
                            )
                        }

                        composable(ROUTE_PRAYER_GUIDE) { entry ->
                            val waqtKey = entry.arguments?.getString("waqtKey") ?: com.example.data.model.WaqtType.FAJR.key
                            val waqt = com.example.data.model.WaqtType.fromKey(waqtKey)
                            com.example.ui.screens.PrayerGuideScreen(
                                waqt = waqt,
                                selectedGender = com.example.util.PrayerGuideGender.fromKey(uiState.settings.prayerGuideGender),
                                onGenderChanged = { gender ->
                                    viewModel.setPrayerGuideGender(gender.key)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ROUTE_DAILY_INSPIRATION) {
                            DailyInspirationScreen(
                                entries = uiState.recentInspirations,
                                nextSlotCountdown = uiState.nextInspirationCountdown,
                                initialShareCardDesignId = uiState.settings.shareCardDesignId,
                                initialAyahPassageLengthId = uiState.settings.ayahPassageLengthId,
                                initialAudioPlaybackSpeed = uiState.settings.audioPlaybackSpeed,
                                quranReciterId = uiState.settings.quranReciterId,
                                onShareCardDesignChanged = viewModel::setShareCardDesign,
                                onAyahPassageLengthChanged = viewModel::setAyahPassageLength,
                                onAudioPlaybackSpeedChanged = viewModel::setAudioPlaybackSpeed,
                                onOpenVideoPreview = openVideoPreview,
                                onStatusMessage = viewModel::showMessage,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(NoorRoute.QURAN.route) {
                            QuranSearchScreen(
                                uiState = uiState,
                                onSearchChanged = viewModel::updateGlobalSearch,
                                onToggleBookmark = viewModel::toggleBookmark,
                                onQuranDarkModeChanged = viewModel::setQuranDarkMode,
                                onQuranFontSizeChanged = viewModel::setQuranFontSize,
                                onPlaySurahAudio = viewModel::playSurahAudio,
                                onPlayAyahAudio = viewModel::playAyahAudio,
                                onToggleAudioPlayPause = viewModel::toggleQuranAudioPlayPause,
                                onNextAudioAyah = viewModel::nextQuranAudioAyah,
                                onPreviousAudioAyah = viewModel::previousQuranAudioAyah,
                                onStopAudio = viewModel::stopQuranAudio,
                                onAudioPlaybackSpeedChanged = viewModel::setAudioPlaybackSpeed,
                                onToggleAyahReadToday = viewModel::toggleAyahReadToday,
                                onQuranReciterChanged = viewModel::setQuranReciter,
                                onShareCardDesignChanged = viewModel::setShareCardDesign,
                                onAyahPassageLengthChanged = viewModel::setAyahPassageLength,
                                onOpenVideoPreview = openVideoPreview,
                                onOpenQuranLearning = {
                                    navController.navigate(ROUTE_QURAN_LEARNING) {
                                        launchSingleTop = true
                                    }
                                },
                                onStatusMessage = viewModel::showMessage
                            )
                        }

                        composable(NoorRoute.HADITH.route) {
                            HadithTabScreen(
                                uiState = uiState,
                                onPlayHadithAudio = viewModel::playHadithAudio,
                                onToggleHadithAudioPlayPause = viewModel::toggleHadithAudioPlayPause,
                                onStopHadithAudio = viewModel::stopHadithAudio,
                                onAudioPlaybackSpeedChanged = viewModel::setAudioPlaybackSpeed,
                                onShareCardDesignChanged = viewModel::setShareCardDesign,
                                onAyahPassageLengthChanged = viewModel::setAyahPassageLength,
                                onOpenVideoPreview = openVideoPreview,
                                onStatusMessage = viewModel::showMessage
                            )
                        }

                        composable(NoorRoute.TOOLS.route) {
                            IslamicToolsScreen(
                                uiState = uiState,
                                currentDhikr = viewModel.currentDhikr(),
                                onIncrementTasbih = viewModel::incrementTasbih,
                                onResetTasbih = viewModel::resetTasbih,
                                onSelectDhikr = viewModel::selectTasbihDhikr,
                                onSetTasbihTarget = viewModel::setTasbihTarget,
                                onOpenHijriCalendar = {
                                    navController.navigate(ROUTE_HIJRI_CALENDAR) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenDuaAzkar = {
                                    navController.navigate(ROUTE_DUA_AZKAR) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenAsmaulHusna = {
                                    navController.navigate(ROUTE_ASMAUL_HUSNA) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenRamadanCalendar = {
                                    navController.navigate(ROUTE_RAMADAN_CALENDAR) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenZakatCalculator = {
                                    navController.navigate(ROUTE_ZAKAT_CALCULATOR) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenMosqueFinder = {
                                    navController.navigate(ROUTE_MOSQUE_FINDER) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenHajjUmrahGuide = {
                                    navController.navigate(ROUTE_HAJJ_UMRAH_GUIDE) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenHalalFinder = {
                                    navController.navigate(ROUTE_HALAL_FINDER) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenIslamicQuiz = {
                                    navController.navigate(ROUTE_ISLAMIC_QUIZ) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenIslamicNames = {
                                    navController.navigate(ROUTE_ISLAMIC_NAMES) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenRuqyah = {
                                    navController.navigate(ROUTE_RUQYAH) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenDailyTalim = {
                                    navController.navigate(ROUTE_DAILY_TALIM) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenIslamicBooks = {
                                    navController.navigate(ROUTE_ISLAMIC_BOOKS) {
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }

                        composable(ROUTE_HIJRI_CALENDAR) {
                            HijriCalendarScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onHijriOffsetChanged = viewModel::setHijriDayOffset
                            )
                        }

                        composable(ROUTE_DUA_AZKAR) {
                            DuaAzkarScreen(
                                favoriteDuaIds = uiState.settings.favoriteDuaIds,
                                onToggleFavorite = viewModel::toggleFavoriteDua,
                                onStatusMessage = viewModel::showMessage,
                                onBack = { navController.popBackStack() },
                                hijriDayOffset = uiState.settings.hijriDayOffset,
                                initialShareCardDesignId = uiState.settings.shareCardDesignId,
                                initialAyahPassageLengthId = uiState.settings.ayahPassageLengthId,
                                initialAudioPlaybackSpeed = uiState.settings.audioPlaybackSpeed,
                                quranReciterId = uiState.settings.quranReciterId,
                                onShareCardDesignChanged = viewModel::setShareCardDesign,
                                onAyahPassageLengthChanged = viewModel::setAyahPassageLength,
                                onAudioPlaybackSpeedChanged = viewModel::setAudioPlaybackSpeed,
                                onOpenVideoPreview = openVideoPreview
                            )
                        }

                        composable(ROUTE_VIDEO_PREVIEW) {
                            val req = activeVideoPreviewRequest
                            if (req != null) {
                                FullScreenVideoPreviewScreen(
                                    request = req,
                                    playbackSpeed = AudioPlaybackSpeed.fromRate(uiState.settings.audioPlaybackSpeed),
                                    playbackSpeedRate = AudioPlaybackSpeed.sanitizeRate(uiState.settings.audioPlaybackSpeed),
                                    onPlaybackSpeedSelected = viewModel::setAudioPlaybackSpeed,
                                    onPlaybackSpeedRateSelected = viewModel::setAudioPlaybackSpeedRate,
                                    onStatusMessage = viewModel::showMessage,
                                    onClose = { navController.popBackStack() }
                                )
                            } else {
                                LaunchedEffect(Unit) {
                                    navController.popBackStack()
                                }
                            }
                        }

                        composable(ROUTE_ASMAUL_HUSNA) {
                            AsmaulHusnaScreen(
                                onStatusMessage = viewModel::showMessage,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ROUTE_RAMADAN_CALENDAR) {
                            RamadanCalendarScreen(
                                uiState = uiState,
                                onRamadanModeChanged = viewModel::setRamadanMode,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ROUTE_ZAKAT_CALCULATOR) {
                            ZakatCalculatorScreen(
                                uiState = uiState,
                                onSaveMetalPrices = viewModel::setMetalPrices,
                                onSaveHistory = viewModel::saveZakatCalculation,
                                onDeleteHistory = viewModel::deleteZakatCalculation,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ROUTE_MOSQUE_FINDER) {
                            MosqueFinderScreen(
                                fallbackLat = uiState.activeLatitude,
                                fallbackLon = uiState.activeLongitude,
                                fallbackLocationLabel = uiState.locationDisplayTitle,
                                onStatusMessage = viewModel::showMessage,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ROUTE_HAJJ_UMRAH_GUIDE) {
                            HajjUmrahGuideScreen(
                                completedStepIds = uiState.settings.hajjCompletedStepIds,
                                onToggleStepCompleted = viewModel::toggleHajjStepCompleted,
                                onResetChecklist = viewModel::resetHajjChecklist,
                                onStatusMessage = viewModel::showMessage,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ROUTE_HALAL_FINDER) {
                            HalalFinderScreen(
                                fallbackLat = uiState.activeLatitude,
                                fallbackLon = uiState.activeLongitude,
                                fallbackLocationLabel = uiState.locationDisplayTitle,
                                onStatusMessage = viewModel::showMessage,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ROUTE_PERMANENT_TIMETABLE) {
                            com.example.ui.screens.PermanentTimetableScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ROUTE_ISLAMIC_QUIZ) {
                            com.example.ui.screens.IslamicQuizScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ROUTE_ISLAMIC_NAMES) {
                            com.example.ui.screens.IslamicNamesScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ROUTE_RUQYAH) {
                            com.example.ui.screens.RuqyahScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ROUTE_DAILY_TALIM) {
                            com.example.ui.screens.DailyTalimScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ROUTE_QURAN_LEARNING) {
                            com.example.ui.screens.QuranLearningScreen(
                                completedLessonIds = uiState.settings.quranLearningCompletedSteps,
                                onToggleLessonCompleted = viewModel::toggleQuranLearningStep,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ROUTE_ISLAMIC_BOOKS) {
                            com.example.ui.screens.IslamicBooksScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ROUTE_MOSQUE_JAMAAT_BOARD) {
                            com.example.ui.screens.MosqueJamaatBoardScreen(
                                localBoardsJson = uiState.settings.mosqueJamaatBoardsJson,
                                defaultAreaLabel = uiState.locationDisplayTitle,
                                isGuest = isGuest,
                                currentUserId = currentUserId,
                                onApplyJamaatSchedule = { cfg ->
                                    viewModel.updateJamaatTimes(cfg) { updated ->
                                        AdhanAlarmScheduler.scheduleUpcomingAlarms(context, updated)
                                    }
                                },
                                onStatusMessage = viewModel::showMessage,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(NoorRoute.PROFILE.route) {
                            ProfileSettingsScreen(
                                uiState = uiState,
                                initialScrollSection = settingsScrollSection,
                                onConsumeScrollSection = { settingsScrollSection = null },
                                onLanguageChanged = { code ->
                                    viewModel.setLanguageCode(code) { updated ->
                                        AdhanAlarmScheduler.scheduleUpcomingAlarms(context, updated)
                                    }
                                },
                                onHijriDayOffsetChanged = viewModel::setHijriDayOffset,
                                onQuranReciterChanged = viewModel::setQuranReciter,
                                onDailyQuranGoalChanged = viewModel::setDailyQuranGoal,
                                onAyahPassageLengthChanged = viewModel::setAyahPassageLength,
                                onUseGpsChanged = { enabled ->
                                    viewModel.setUseGps(enabled) { updated ->
                                        AdhanAlarmScheduler.scheduleUpcomingAlarms(context, updated)
                                    }
                                },
                                onGpsResolved = { lat, lon, placeLabel, showToast ->
                                    viewModel.updateGpsCoordinates(lat, lon, placeLabel, showToast) { updated ->
                                        AdhanAlarmScheduler.scheduleUpcomingAlarms(context, updated)
                                    }
                                },
                                onSelectDistrict = { district ->
                                    viewModel.selectDistrict(district) { updated ->
                                        AdhanAlarmScheduler.scheduleUpcomingAlarms(context, updated)
                                    }
                                },
                                onCalculationMethodChanged = { method ->
                                    viewModel.setCalculationMethod(method) { updated ->
                                        AdhanAlarmScheduler.scheduleUpcomingAlarms(context, updated)
                                    }
                                },
                                onAsrMethodChanged = { method ->
                                    viewModel.setAsrMethod(method) { updated ->
                                        AdhanAlarmScheduler.scheduleUpcomingAlarms(context, updated)
                                    }
                                },
                                onThemeModeChanged = viewModel::setThemeMode,
                                onAccentThemeChanged = viewModel::setAccentTheme,
                                onWaqtEnabledChanged = { waqt, enabled ->
                                    viewModel.setWaqtEnabled(waqt, enabled) { updated ->
                                        AdhanAlarmScheduler.scheduleUpcomingAlarms(context, updated)
                                    }
                                },
                                onWaqtAdhanVoiceChanged = { waqt, voice ->
                                    viewModel.setWaqtAdhanVoice(waqt, voice) { updated ->
                                        AdhanAlarmScheduler.scheduleUpcomingAlarms(context, updated)
                                    }
                                },
                                onApplyAllWaqtsAdhanVoice = { voice ->
                                    viewModel.setAllWaqtsAdhanVoice(voice) { updated ->
                                        AdhanAlarmScheduler.scheduleUpcomingAlarms(context, updated)
                                    }
                                },
                                onWaqtReminderMinutesChanged = { waqt, mins ->
                                    viewModel.setWaqtReminderMinutes(waqt, mins) { updated ->
                                        AdhanAlarmScheduler.scheduleUpcomingAlarms(context, updated)
                                    }
                                },
                                onGuestGoogleSignInSuccess = onGuestGoogleSignInSuccess,
                                onSignOutClick = {
                                    onSignOutToGuest(credentialManager)
                                },
                                onStatusMessage = viewModel::showMessage
                            )
                        }
                    }
                }
            }
        }
    }
}
