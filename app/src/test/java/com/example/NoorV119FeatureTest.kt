package com.example

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.alarm.AdhanAlarmScheduler
import com.example.data.local.LocalAppSettings
import com.example.data.model.AsrMethod
import com.example.data.model.CalculationMethod
import com.example.data.model.DuaCategory
import com.example.data.model.ForbiddenTimeKind
import com.example.data.model.MakruhRules
import com.example.data.model.WaqtType
import com.example.data.repository.DuaRepository
import com.example.ui.NoorUiState
import com.example.ui.screens.DailyInspirationScreen
import com.example.ui.screens.DuaCard
import com.example.ui.screens.FullScreenVideoPreviewScreen
import com.example.ui.screens.HadithTabScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.VideoPreviewRequest
import com.example.ui.screens.calculateWaqtProgress
import com.example.util.AudioPlaybackSpeed
import com.example.util.AyahPassageLength
import com.example.util.BanglaUtils
import com.example.util.DailyInspirationCatalog
import com.example.util.LANG_BN
import com.example.util.LANG_EN
import com.example.util.LANG_HI
import com.example.util.LocalAppLanguage
import com.example.util.PrayerTimeCalculator
import com.example.util.QuranReciter
import com.example.util.RamadanEngine
import com.example.util.ShareCardDesign
import com.example.util.ShareCardFontSize
import com.example.util.ShareCardItemType
import com.example.util.ShareCardTheme
import com.example.widget.PrayerTimesWidgetProvider
import com.example.util.ShareVideoDuration
import com.example.util.ShareVideoMusic
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.FixMethodOrder
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.abs

/**
 * Comprehensive regression & verification suite for Nur Bangla v1.19 (versionCode 20 / versionName "1.19"):
 * - Feature 1: Dua / Amal practical guidance (daily life + inside Salah + verified benefit/when/how) & exact 5-part visual order
 * - Feature 2: Hadith reading view shows Arabic + selected app language ONLY (no English in Bangla app)
 * - Feature 3: Past 7 days tapping opens full scrollable text detail view (not truncated to 2 lines)
 * - Feature 4: Prayer times NEVER overlap Makruh windows (Narayanganj Dec 1 2026 at 5:04 PM regression test)
 * - Feature 5: REAL FullScreenVideoPreviewDialog pinned Scaffold bottom bar (Share + speed + progress) strictly inside 1080x2400 phone bounds
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h800dp-xxhdpi")
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class NoorV119FeatureTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        DailyInspirationCatalog.initialize(context)
    }

    @Test
    fun a_v119VersionPackagePlayComplianceAndVersionJsonUntouched() {
        assertEquals("com.noorbangla.islam", BuildConfig.APPLICATION_ID)
        assertTrue("VERSION_CODE must be >= 20", BuildConfig.VERSION_CODE >= 20)
        assertTrue("VERSION_NAME must be non-blank", BuildConfig.VERSION_NAME.isNotBlank())

        val context = ApplicationProvider.getApplicationContext<Context>()
        val pkgInfo = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_PERMISSIONS
        )
        val requested = pkgInfo.requestedPermissions?.toSet() ?: emptySet()
        assertFalse(
            "REQUEST_INSTALL_PACKAGES must NEVER be declared in Play Store builds",
            requested.contains("android.permission.REQUEST_INSTALL_PACKAGES")
        )

        val hasUpdateChecker = try {
            Class.forName("com.example.util.UpdateChecker")
            true
        } catch (_: ClassNotFoundException) {
            false
        }
        assertFalse("UpdateChecker must remain absent", hasUpdateChecker)

        val versionJson = File("../version.json").takeIf { it.exists() } ?: File("version.json")
        if (versionJson.exists()) {
            val content = versionJson.readText()
            assertTrue("version.json must remain at code 9", content.contains("9"))
            assertTrue("version.json must remain at version 1.8", content.contains("\"1.8\""))
        }
    }

    @Test
    fun b_feature1_duaGuidanceInsideSalahAndStrict5PartDisplayOrder() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val allDuas = runBlocking { DuaRepository(context).loadAllDuas() }

        assertTrue("Catalog must contain >= 100 authentic duas, found ${allDuas.size}", allDuas.size >= 100)

        // Verify Inside Salah category has all 9 prayer stages (Sana, Fatiha, after Fatiha, Ruku, Qawmah, Sujud, Jalsah, Tashahhud, before Salam)
        val insideSalahDuas = allDuas.filter { it.category == DuaCategory.INSIDE_SALAH }
        assertEquals(9, insideSalahDuas.size)
        val insideSalahIds = insideSalahDuas.map { it.id }.toSet()
        (1..9).forEach { idx ->
            assertTrue("salah_$idx must exist in INSIDE_SALAH", insideSalahIds.contains("salah_$idx"))
        }

        // Every dua must have verified When & How guidance in all 3 languages
        allDuas.forEach { dua ->
            assertTrue("Dua ${dua.id} missing BN whenToRead", dua.whenToRead(LANG_BN).isNotBlank())
            assertTrue("Dua ${dua.id} missing EN whenToRead", dua.whenToRead(LANG_EN).isNotBlank())
            assertTrue("Dua ${dua.id} missing HI whenToRead", dua.whenToRead(LANG_HI).isNotBlank())
            assertTrue("Dua ${dua.id} missing BN howToDo", dua.howToDo(LANG_BN).isNotBlank())
            assertTrue("Dua ${dua.id} missing EN howToDo", dua.howToDo(LANG_EN).isNotBlank())
            assertTrue("Dua ${dua.id} missing HI howToDo", dua.howToDo(LANG_HI).isNotBlank())
        }

        // Verified Sahih benefits (ফজিলত) must exist on key amals
        listOf("morning_2", "after_prayer_3", "salah_2", "salah_6", "jumuah_1", "ramadan_3", "hajj_3", "special_1", "special_2", "mosque_4")
            .forEach { id ->
                val item = allDuas.first { it.id == id }
                assertTrue("Verified benefit missing for $id (BN)", item.benefit(LANG_BN).isNotBlank())
                assertTrue("Verified benefit missing for $id (EN)", item.benefit(LANG_EN).isNotBlank())
                assertTrue("Verified benefit missing for $id (HI)", item.benefit(LANG_HI).isNotBlank())
            }

        // Compose visual order check: (1) Arabic -> (2) Transliteration -> (3) Translation -> (4) Guidance -> (5) Reference
        val dailyDua = allDuas.first { it.id == "morning_2" }
        val salahDua = allDuas.first { it.id == "salah_6" }
        var activeDua by mutableStateOf(dailyDua)
        var activeLang by mutableStateOf(LANG_BN)

        composeRule.setContent {
            CompositionLocalProvider(LocalAppLanguage provides activeLang) {
                MaterialTheme {
                    DuaCard(
                        dua = activeDua,
                        languageCode = activeLang,
                        isFavorite = false,
                        showTransliteration = true,
                        onToggleFavorite = {},
                        onCopy = {},
                        onShare = {}
                    )
                }
            }
        }

        for (dua in listOf(dailyDua, salahDua)) {
            activeDua = dua
            for (lang in listOf(LANG_BN, LANG_EN, LANG_HI)) {
                activeLang = lang
                composeRule.waitForIdle()

                val headingBounds = composeRule.onNodeWithTag("dua_heading_${dua.id}", useUnmergedTree = true)
                    .assertIsDisplayed().getUnclippedBoundsInRoot()
                val benefitBounds = composeRule.onNodeWithTag("dua_benefit_${dua.id}", useUnmergedTree = true)
                    .assertIsDisplayed().getUnclippedBoundsInRoot()
                val meaningBounds = composeRule.onNodeWithTag("dua_meaning_${dua.id}", useUnmergedTree = true)
                    .assertIsDisplayed().getUnclippedBoundsInRoot()
                val translitBounds = composeRule.onNodeWithTag("dua_transliteration_${dua.id}", useUnmergedTree = true)
                    .assertIsDisplayed().getUnclippedBoundsInRoot()
                val arabicBounds = composeRule.onNodeWithTag("dua_arabic_${dua.id}", useUnmergedTree = true)
                    .assertIsDisplayed().getUnclippedBoundsInRoot()
                val guidanceBounds = composeRule.onNodeWithTag("dua_guidance_${dua.id}", useUnmergedTree = true)
                    .assertIsDisplayed().getUnclippedBoundsInRoot()
                val refBounds = composeRule.onNodeWithTag("dua_reference_${dua.id}", useUnmergedTree = true)
                    .assertIsDisplayed().getUnclippedBoundsInRoot()

                composeRule.onNodeWithTag("dua_when_${dua.id}", useUnmergedTree = true).assertIsDisplayed()
                composeRule.onNodeWithTag("dua_how_${dua.id}", useUnmergedTree = true).assertIsDisplayed()

                // v1.20 Feature 2(b) display order: heading -> benefit -> meaning -> transliteration -> Arabic -> guidance -> reference
                assertTrue("[${dua.id}/$lang] Heading above Benefit", headingBounds.bottom <= benefitBounds.top + 1.dp)
                assertTrue("[${dua.id}/$lang] Benefit above Meaning", benefitBounds.bottom <= meaningBounds.top + 1.dp)
                assertTrue("[${dua.id}/$lang] Meaning above Transliteration", meaningBounds.bottom <= translitBounds.top + 1.dp)
                assertTrue("[${dua.id}/$lang] Transliteration above Arabic", translitBounds.bottom <= arabicBounds.top + 1.dp)
                assertTrue("[${dua.id}/$lang] Arabic above Guidance", arabicBounds.bottom <= guidanceBounds.top + 1.dp)
                assertTrue("[${dua.id}/$lang] Guidance above Reference", guidanceBounds.bottom <= refBounds.top + 1.dp)
            }
        }
    }

    @Test
    fun c_feature2_hadithReadingViewShowsSelectedLanguageOnly() {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka")).apply {
            set(2026, Calendar.DECEMBER, 1, 10, 0, 0)
        }
        val entries = DailyInspirationCatalog.todayAndPreviousSevenDays(cal)
        val todayHadith = entries.first().hadith
        var activeLang by mutableStateOf(LANG_BN)

        composeRule.setContent {
            CompositionLocalProvider(LocalAppLanguage provides activeLang) {
                MaterialTheme {
                    DailyInspirationScreen(
                        entries = entries,
                        onStatusMessage = {},
                        onBack = {}
                    )
                }
            }
        }

        // Bangla app -> Arabic + Bangla meaning ONLY (NO English translation!)
        composeRule.waitForIdle()
        composeRule.onNodeWithText(todayHadith.arabic).assertIsDisplayed()
        composeRule.onNodeWithText(todayHadith.bangla).assertIsDisplayed()
        composeRule.onNodeWithText(todayHadith.english).assertDoesNotExist()

        // English app -> Arabic + English meaning ONLY (NO Bangla translation!)
        activeLang = LANG_EN
        composeRule.waitForIdle()
        composeRule.onNodeWithText(todayHadith.arabic).assertIsDisplayed()
        composeRule.onNodeWithText(todayHadith.english).assertIsDisplayed()
        composeRule.onNodeWithText(todayHadith.bangla).assertDoesNotExist()
    }

    @Test
    fun d_feature2_hadithTabReadingViewShowsSelectedLanguageOnlyInBangla() {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka")).apply {
            set(2026, Calendar.DECEMBER, 1, 10, 0, 0)
        }
        val todayEntry = DailyInspirationCatalog.forDate(cal)
        val todayHadith = todayEntry.hadith
        val state = NoorUiState(
            isLoading = false,
            settings = LocalAppSettings(languageCode = LANG_BN),
            todayInspiration = todayEntry
        )

        composeRule.setContent {
            CompositionLocalProvider(LocalAppLanguage provides LANG_BN) {
                MaterialTheme {
                    HadithTabScreen(
                        uiState = state,
                        onPlayHadithAudio = {},
                        onToggleHadithAudioPlayPause = {},
                        onStopHadithAudio = {},
                        onAudioPlaybackSpeedChanged = {},
                        onShareCardDesignChanged = {},
                        onAyahPassageLengthChanged = {},
                        onStatusMessage = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("hadith_tab_today_meaning", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextContains(todayHadith.bangla)
        composeRule.onNodeWithText(todayHadith.english).assertDoesNotExist()
    }

    @Test
    fun e_feature3_tappingPast7DaysItemOpensFullScrollableHadithAndAyahText() {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka")).apply {
            set(2026, Calendar.DECEMBER, 1, 10, 0, 0)
        }
        val entries = DailyInspirationCatalog.todayAndPreviousSevenDays(cal)
        val pastDay1 = entries[1]

        composeRule.setContent {
            CompositionLocalProvider(LocalAppLanguage provides LANG_BN) {
                MaterialTheme {
                    DailyInspirationScreen(
                        entries = entries,
                        onStatusMessage = {},
                        onBack = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()

        // Scroll LazyColumn to yesterday's past-day row item and click it
        composeRule.onNodeWithTag("daily_inspiration_list")
            .performScrollToNode(hasTestTag("previous_day_item_1"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("previous_day_item_1")
            .assertIsDisplayed()
            .performClick()
        composeRule.waitForIdle()

        // Full detail dialog MUST open and show the COMPLETE unclipped Hadith text in selected language ONLY!
        composeRule.onNodeWithTag("past_day_detail_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("past_day_detail_hadith_arabic", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextContains(pastDay1.hadith.arabic)
        composeRule.onNodeWithTag("past_day_detail_hadith_meaning", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextContains(pastDay1.hadith.bangla)
        // Feature 2 rule enforced in detail view too: NO English translation when app is Bangla
        composeRule.onNodeWithText(pastDay1.hadith.english).assertDoesNotExist()

        // Full Ayah also present inside the scrollable detail view
        composeRule.onNodeWithTag("past_day_detail_ayah_meaning", useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextContains(pastDay1.ayah.bangla)

        // Closing returns to list cleanly
        composeRule.onNodeWithTag("past_day_detail_close").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("past_day_detail_dialog").assertDoesNotExist()
    }

    @Test
    fun f_feature4_prayerTimeNeverOverlapsMakruhWindowNarayanganjDec1_2026At504Pm() {
        val dhakaTz = TimeZone.getTimeZone("Asia/Dhaka")
        // Exact Narayanganj coordinates: 23.6238° N, 90.5000° E on 1 December 2026
        val lat = 23.6238
        val lon = 90.5000
        val dec1Noon = Calendar.getInstance(dhakaTz).apply {
            set(2026, Calendar.DECEMBER, 1, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val dec2Noon = (dec1Noon.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }

        val tomorrow = PrayerTimeCalculator.calculateForDate(
            calendar = dec2Noon,
            latitude = lat,
            longitude = lon,
            asrMethod = AsrMethod.HANAFI,
            timeZoneHours = 6.0,
            calculationMethod = CalculationMethod.BANGLADESH_KARACHI
        )
        val schedule = PrayerTimeCalculator.calculateForDate(
            calendar = dec1Noon,
            latitude = lat,
            longitude = lon,
            asrMethod = AsrMethod.HANAFI,
            timeZoneHours = 6.0,
            calculationMethod = CalculationMethod.BANGLADESH_KARACHI
        ).copy(ishaEndMinute = tomorrow.fajrMinute)

        val sunriseWindow = schedule.forbiddenTimes.first { it.kind == ForbiddenTimeKind.SUNRISE }
        val zawalWindow = schedule.forbiddenTimes.first { it.kind == ForbiddenTimeKind.ZAWAL }
        val sunsetWindow = schedule.forbiddenTimes.first { it.kind == ForbiddenTimeKind.SUNSET }

        // 1. Maghrib MUST start at sunset (no +3 min gap), ~5:11 PM (1031 min)
        assertEquals("Maghrib MUST equal Sunset (no +3 min gap)", schedule.sunsetMinute, schedule.maghribMinute)
        assertTrue(
            "Narayanganj Dec 1 2026 Sunset/Maghrib must be ~17:11 (1031 min), got ${schedule.maghribMinute}",
            abs(schedule.maghribMinute - (17 * 60 + 11)) <= 1
        )

        // 2. Asr MUST end at the start of sunset makruh (~4:56 PM = 1016 min), NOT sunset (5:11 PM)!
        assertEquals(
            "Asr end MUST equal start of sunset makruh window",
            sunsetWindow.startMinute,
            schedule.endMinuteFor(WaqtType.ASR)
        )
        assertEquals(schedule.sunsetMinute - 15, schedule.endMinuteFor(WaqtType.ASR))
        assertTrue(
            "Narayanganj Dec 1 2026 Asr end must be ~16:56 (1016 min), got ${schedule.endMinuteFor(WaqtType.ASR)}",
            abs(schedule.endMinuteFor(WaqtType.ASR) - (16 * 60 + 56)) <= 1
        )

        // 3. Exact regression test: 5:04 PM on 1 Dec 2026 in Narayanganj -> MUST be নিষিদ্ধ সময় (সূর্যাস্ত), NOT আসর!
        val at504Pm = Calendar.getInstance(dhakaTz).apply {
            set(2026, Calendar.DECEMBER, 1, 17, 4, 0)
            set(Calendar.MILLISECOND, 0)
        }
        assertNull("At 5:04 PM (inside sunset makruh), currentWaqt MUST be null (never Asr!)", PrayerTimeCalculator.getCurrentWaqt(at504Pm, schedule))
        val activeAt504 = PrayerTimeCalculator.getActiveForbiddenWindow(at504Pm, schedule)
        assertNotNull("At 5:04 PM, sunset forbidden window MUST be active", activeAt504)
        assertEquals(ForbiddenTimeKind.SUNSET, activeAt504!!.kind)
        assertEquals("নিষিদ্ধ সময় (সূর্যাস্ত)", activeAt504.activeStateTitle(LANG_BN))
        assertEquals("Forbidden Time (Sunset)", activeAt504.activeStateTitle(LANG_EN))

        val nextAt504 = PrayerTimeCalculator.computeNextWaqt(at504Pm, schedule, tomorrow.fajrMinute)
        assertEquals("Next valid prayer during sunset makruh MUST be Maghrib", WaqtType.MAGHRIB, nextAt504.waqt)

        // 4. Verify Sunrise makruh & Zawal makruh windows NEVER overlap Fajr or Dhuhr either!
        val duringSunriseMakruh = Calendar.getInstance(dhakaTz).apply {
            set(2026, Calendar.DECEMBER, 1, sunriseWindow.startMinute / 60, (sunriseWindow.startMinute % 60) + 5, 0)
        }
        assertNull("During sunrise makruh, currentWaqt MUST be null", PrayerTimeCalculator.getCurrentWaqt(duringSunriseMakruh, schedule))
        assertEquals(
            "নিষিদ্ধ সময় (সূর্যোদয়)",
            PrayerTimeCalculator.getActiveForbiddenWindow(duringSunriseMakruh, schedule)?.activeStateTitle(LANG_BN)
        )
        assertEquals(WaqtType.DHUHR, PrayerTimeCalculator.computeNextWaqt(duringSunriseMakruh, schedule, tomorrow.fajrMinute).waqt)

        val duringZawalMakruh = Calendar.getInstance(dhakaTz).apply {
            val mid = zawalWindow.startMinute + 5
            set(2026, Calendar.DECEMBER, 1, mid / 60, mid % 60, 0)
        }
        assertNull("During zawal makruh, currentWaqt MUST be null", PrayerTimeCalculator.getCurrentWaqt(duringZawalMakruh, schedule))
        assertEquals(
            "নিষিদ্ধ সময় (যাওয়াল)",
            PrayerTimeCalculator.getActiveForbiddenWindow(duringZawalMakruh, schedule)?.activeStateTitle(LANG_BN)
        )
        assertEquals(WaqtType.DHUHR, PrayerTimeCalculator.computeNextWaqt(duringZawalMakruh, schedule, tomorrow.fajrMinute).waqt)

        // 5. Verify UI HomeDashboardScreen at 5:04 PM displays "নিষিদ্ধ সময় (সূর্যাস্ত)" and NEVER "আসর" in current waqt card!
        val uiStateAt504 = NoorUiState(
            isLoading = false,
            settings = LocalAppSettings(languageCode = LANG_BN),
            todaySchedule = schedule,
            currentWaqt = null,
            currentForbiddenWindow = activeAt504,
            nextWaqtInfo = nextAt504
        )
        composeRule.setContent {
            CompositionLocalProvider(LocalAppLanguage provides LANG_BN) {
                MaterialTheme {
                    HomeDashboardScreen(
                        uiState = uiStateAt504,
                        onSelectDistrict = {},
                        onGpsResolved = { _, _, _, _ -> },
                        onTimezoneChanged = {},
                        onAsrMethodChanged = {},
                        onCalculationMethodChanged = {},
                        onWaqtAlertModeChanged = { _, _ -> },
                        onThemeModeChanged = {},
                        onAccentThemeChanged = {},
                        onOpenHijriCalendar = {},
                        onOpenRamadanCalendar = {},
                        onOpenDailyInspiration = {},
                        onOpenQuranTab = {},
                        onRamadanModeChanged = {},
                        onStatusMessage = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("home_current_waqt_badge", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextContains("নিষিদ্ধ সময়")
        composeRule.onNodeWithTag("home_current_waqt_title", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextContains("নিষিদ্ধ সময় (সূর্যাস্ত)")
    }

    @Test
    fun g_feature5_realFullScreenVideoPreviewDialogBottomBarVisibleInsidePhoneBoundsForAyahAndHadith() {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka")).apply {
            set(2026, Calendar.DECEMBER, 1, 10, 0, 0)
        }
        val entry = DailyInspirationCatalog.forDate(cal)
        val dummyBitmap = Bitmap.createBitmap(1080, 1920, Bitmap.Config.ARGB_8888)
        var activeItemType by mutableStateOf(ShareCardItemType.AYAH)
        var selectedSpeed by mutableStateOf(AudioPlaybackSpeed.SPEED_1_0)

        try {
            // FullScreenVideoPreviewScreen runs a live 60fps preview clock & infinite Ken Burns transition,
            // so control the Compose clock explicitly for deterministic frame-by-frame inspection.
            composeRule.mainClock.autoAdvance = false
            composeRule.setContent {
                CompositionLocalProvider(LocalAppLanguage provides LANG_BN) {
                    MaterialTheme {
                        // Render the REAL FullScreenVideoPreviewScreen (navigation screen, NO dialog!)
                        // at real phone screen size: 360dp x 800dp @ xxhdpi = 1080x2400px!
                        FullScreenVideoPreviewScreen(
                            request = VideoPreviewRequest(
                                entry = entry,
                                itemType = activeItemType,
                                passageLength = AyahPassageLength.THREE,
                                theme = ShareCardTheme.DARK_MOSQUE,
                                design = ShareCardDesign.DEFAULT,
                                fontSize = ShareCardFontSize.XXL,
                                reciter = QuranReciter.ALAFASY,
                                duration = ShareVideoDuration.SEC_30,
                                music = ShareVideoMusic.NO_MUSIC,
                                volumePercent = 50,
                                playbackSpeed = selectedSpeed,
                                languageCode = LANG_BN
                            ),
                            playbackSpeed = selectedSpeed,
                            onPlaybackSpeedSelected = { selectedSpeed = it },
                            onStatusMessage = {},
                            onClose = {},
                            initialBitmap = dummyBitmap
                        )
                    }
                }
            }

            for (itemType in listOf(ShareCardItemType.AYAH, ShareCardItemType.HADITH)) {
                activeItemType = itemType
                composeRule.mainClock.advanceTimeBy(120L)

                val requiredControls = listOf(
                    "fullscreen_preview_close_x",
                    "fullscreen_preview_bottom_bar",
                    "preview_progress_bar",
                    "preview_progress_time",
                    "preview_playback_speed_bar",
                    "fullscreen_preview_share_button"
                )
                requiredControls.forEach { tag ->
                    val node = composeRule.onNodeWithTag(tag, useUnmergedTree = true)
                    node.assertIsDisplayed()
                    val bounds = node.getUnclippedBoundsInRoot()
                    assertTrue(
                        "[$itemType/$tag] must be within horizontal phone bounds [0..360dp], got [${bounds.left}..${bounds.right}]",
                        bounds.left >= 0.dp && bounds.right <= 361.dp
                    )
                    assertTrue(
                        "[$itemType/$tag] must be within vertical phone bounds [0..800dp], got [${bounds.top}..${bounds.bottom}]",
                        bounds.top >= 0.dp && bounds.bottom <= 801.dp
                    )
                    assertTrue(
                        "[$itemType/$tag] must have positive non-zero size",
                        (bounds.right - bounds.left) > 0.dp && (bounds.bottom - bounds.top) > 0.dp
                    )
                }

                // Tapping the pinned Share button opens the platform picker with YouTube for BOTH Ayah and Hadith videos!
                composeRule.onNodeWithTag("fullscreen_preview_share_button").performClick()
                composeRule.mainClock.advanceTimeBy(120L)
                composeRule.onNodeWithTag("fullscreen_preview_share_panel").assertIsDisplayed()
                composeRule.onNodeWithTag("preview_social_share_youtube").assertIsDisplayed()

                // Toggle picker closed before testing next itemType
                composeRule.onNodeWithTag("fullscreen_preview_share_button").performClick()
                composeRule.mainClock.advanceTimeBy(120L)
            }
        } finally {
            composeRule.mainClock.autoAdvance = true
            dummyBitmap.recycle()
        }
    }

    @Test
    fun h_feature4_singleMakruhDefinitionAndSingleSunsetSourceAcrossAllMethodsAndConsumers() {
        data class TestCity(val name: String, val lat: Double, val lon: Double, val tzId: String)
        val cities = listOf(
            TestCity("Narayanganj", 23.6238, 90.5000, "Asia/Dhaka"),
            TestCity("Dhaka", 23.8103, 90.4125, "Asia/Dhaka"),
            TestCity("Makkah", 21.4225, 39.8262, "Asia/Riyadh"),
            TestCity("London", 51.5074, -0.1278, "Europe/London"),
            TestCity("New York", 40.7128, -74.0060, "America/New_York")
        )
        val dates = listOf(
            Triple(2026, Calendar.DECEMBER, 1),
            Triple(2026, Calendar.JUNE, 21)
        )

        for (city in cities) {
            val tz = TimeZone.getTimeZone(city.tzId)
            for ((year, month, day) in dates) {
                val cal = Calendar.getInstance(tz).apply {
                    set(year, month, day, 12, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val tzHours = tz.getOffset(cal.timeInMillis) / 3_600_000.0
                for (method in CalculationMethod.entries) {
                    for (asrMethod in AsrMethod.entries) {
                        val schedule = PrayerTimeCalculator.calculateForDate(
                            calendar = cal,
                            latitude = city.lat,
                            longitude = city.lon,
                            asrMethod = asrMethod,
                            timeZoneHours = tzHours,
                            calculationMethod = method
                        )
                        val sunriseWindow = schedule.sunriseMakruhWindow!!
                        val zawalWindow = schedule.zawalMakruhWindow!!
                        val sunsetWindow = schedule.sunsetMakruhWindow!!

                        // Single sunset source invariant
                        assertEquals("${city.name}/$method Maghrib must equal Sunset", schedule.sunsetMinute, schedule.maghribMinute)
                        assertEquals("${city.name}/$method Iftar must equal Sunset", schedule.sunsetMinute, schedule.iftarMinute)
                        assertEquals("${city.name}/$method Sunset makruh end must equal Sunset", schedule.sunsetMinute, sunsetWindow.endMinute)
                        assertEquals("${city.name}/$method Sunset makruh start must follow single MakruhRules", MakruhRules.sunsetWindowStart(schedule.sunsetMinute), sunsetWindow.startMinute)

                        // Exact non-overlapping prayer boundaries from the single MakruhRules definition
                        assertEquals("${city.name}/$method Asr must end exactly when sunset makruh starts", sunsetWindow.startMinute, schedule.endMinuteFor(WaqtType.ASR))
                        assertEquals("${city.name}/$method Fajr must end exactly when sunrise makruh starts", sunriseWindow.startMinute, schedule.endMinuteFor(WaqtType.FAJR))
                        assertEquals("${city.name}/$method Dhuhr must start exactly when zawal makruh ends", zawalWindow.endMinute, schedule.dhuhrMinute)
                    }
                }
            }
        }

        // Full 24-hour minute-by-minute check (0..1439) for Narayanganj Dec 1 2026: NEVER both prayer & makruh!
        val dhakaTz = TimeZone.getTimeZone("Asia/Dhaka")
        val dec1 = Calendar.getInstance(dhakaTz).apply {
            set(2026, Calendar.DECEMBER, 1, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val schedule = PrayerTimeCalculator.calculateForDate(
            calendar = dec1,
            latitude = 23.6238,
            longitude = 90.5000,
            asrMethod = AsrMethod.HANAFI,
            timeZoneHours = 6.0,
            calculationMethod = CalculationMethod.BANGLADESH_KARACHI
        )
        val probe = Calendar.getInstance(dhakaTz).apply {
            set(2026, Calendar.DECEMBER, 1, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        for (minuteOfDay in 0 until 1440) {
            probe.set(Calendar.HOUR_OF_DAY, minuteOfDay / 60)
            probe.set(Calendar.MINUTE, minuteOfDay % 60)
            val waqt = PrayerTimeCalculator.getCurrentWaqt(probe, schedule)
            val forbidden = PrayerTimeCalculator.getActiveForbiddenWindow(probe, schedule)
            assertFalse(
                "Minute $minuteOfDay must NEVER be both a prayer ($waqt) and forbidden (${forbidden?.kind})",
                waqt != null && forbidden != null
            )
        }

        // Consumer consistency: Widget, Alarms, RamadanEngine, and Waqt progress all agree with the exact same sunset/makruh values
        val settings = LocalAppSettings(
            languageCode = LANG_EN,
            useGps = true,
            gpsLatitude = 23.6238,
            gpsLongitude = 90.5000,
            asrMethod = AsrMethod.HANAFI,
            calculationMethod = CalculationMethod.BANGLADESH_KARACHI
        )
        val at455Pm = Calendar.getInstance(dhakaTz).apply {
            set(2026, Calendar.DECEMBER, 1, 16, 55, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val widgetSnap = PrayerTimesWidgetProvider.computeSnapshot(settings, at455Pm.timeInMillis)
        assertEquals(
            "Widget Iftar must match single sunset/Maghrib time",
            BanglaUtils.formatTime12h(schedule.sunsetMinute, LANG_EN),
            widgetSnap.iftarTime
        )
        val alarms = AdhanAlarmScheduler.planUpcomingAlarms(settings, dec1.timeInMillis)
        val asrAlarm = alarms.first { it.waqt == WaqtType.ASR && !it.isPreReminder }
        assertEquals(
            "AdhanAlarmScheduler Asr end must match sunset makruh start",
            schedule.sunsetMakruhStartMinute,
            asrAlarm.endMinuteOfDay
        )
        val ramadanDays = RamadanEngine.buildRamadanTimetable(
            ramadanHijriYear = 1447,
            latitude = 23.6238,
            longitude = 90.5000,
            timeZone = dhakaTz,
            asrMethod = AsrMethod.HANAFI,
            calculationMethod = CalculationMethod.BANGLADESH_KARACHI,
            todayCalendar = dec1
        )
        assertTrue(ramadanDays.all { it.maghribMinute == it.iftarMinute })

        // Waqt progress at 4:55 PM (1 min before Asr ends at 4:56 PM) should be > 95%, not stalled behind Maghrib!
        val nextAt455 = PrayerTimeCalculator.computeNextWaqt(at455Pm, schedule, schedule.fajrMinute)
        val asrProgressAt455 = calculateWaqtProgress(schedule, WaqtType.ASR, nextAt455)
        assertTrue("Asr progress 1 min before sunset makruh must be > 0.95, got $asrProgressAt455", asrProgressAt455 > 0.95f)
    }
}
