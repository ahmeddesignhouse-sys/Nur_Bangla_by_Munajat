package com.example

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.PreferencesDataStore
import com.example.data.model.WaqtType
import com.example.ui.NoorUiState
import com.example.ui.screens.HomeDashboardScreen
import com.example.util.DailyInspirationCatalog
import com.example.util.LocalAppLanguage
import com.example.util.PrayerTimeCalculator
import com.example.util.PrayerTrackerEngine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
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

/**
 * Comprehensive verification suite for Nur Bangla v1.22 (versionCode 23).
 * Covers all 15 requested v1.22 features plus version, Play Store compliance, and FOLLOW-UP 3 tab rules.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h800dp-xxhdpi")
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class NoorV122FeatureTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val appContext: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun a_v122VersionPackageAndPlayStoreCompliance() {
        assertEquals("com.noorbangla.islam", BuildConfig.APPLICATION_ID)
        assertTrue("Expected versionCode >= 23, got ${BuildConfig.VERSION_CODE}", BuildConfig.VERSION_CODE >= 23)
        assertTrue(BuildConfig.VERSION_NAME.isNotBlank())

        // Play Store compliance: no broad storage permissions
        val pm = appContext.packageManager
        val pkgInfo = pm.getPackageInfo(
            appContext.packageName,
            android.content.pm.PackageManager.GET_PERMISSIONS
        )
        val perms = pkgInfo.requestedPermissions?.toSet().orEmpty()
        assertFalse(perms.contains("android.permission.READ_EXTERNAL_STORAGE"))
        assertFalse(perms.contains("android.permission.READ_MEDIA_IMAGES"))
        assertFalse(perms.contains("android.permission.READ_MEDIA_VIDEO"))
    }

    @Test
    fun f01_prayerTrackerTogglesPersistsAndComputesWeeklyAndStreak() = runBlocking {
        val tz = TimeZone.getTimeZone("Asia/Dhaka")
        val today = Calendar.getInstance(tz).apply {
            set(2026, Calendar.APRIL, 10, 14, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val yesterday = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
        val twoDaysAgo = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -2) }

        val todayKey = PrayerTrackerEngine.dateKeyFor(today)
        val yKey = PrayerTrackerEngine.dateKeyFor(yesterday)
        val d2Key = PrayerTrackerEngine.dateKeyFor(twoDaysAgo)

        // Build 2-day completed streak prior to today + 3 prayers today
        var json = "{}"
        for (waqt in WaqtType.entries) {
            json = PrayerTrackerEngine.toggleWaqt(json, d2Key, waqt).first
            json = PrayerTrackerEngine.toggleWaqt(json, yKey, waqt).first
        }
        json = PrayerTrackerEngine.toggleWaqt(json, todayKey, WaqtType.FAJR).first
        json = PrayerTrackerEngine.toggleWaqt(json, todayKey, WaqtType.DHUHR).first
        json = PrayerTrackerEngine.toggleWaqt(json, todayKey, WaqtType.ASR).first

        val midDaySummary = PrayerTrackerEngine.computeSummary(json, today)
        assertEquals(3, midDaySummary.todayPrayedCount)
        assertEquals(7, midDaySummary.weeklyDays.size)
        assertEquals(2, midDaySummary.currentStreakDays)

        // Complete Maghrib + Isha today -> streak increments to 3
        json = PrayerTrackerEngine.toggleWaqt(json, todayKey, WaqtType.MAGHRIB).first
        json = PrayerTrackerEngine.toggleWaqt(json, todayKey, WaqtType.ISHA).first
        val completedSummary = PrayerTrackerEngine.computeSummary(json, today)
        assertEquals(5, completedSummary.todayPrayedCount)
        assertEquals(3, completedSummary.currentStreakDays)

        // Verify DataStore persistence
        val prefs = PreferencesDataStore(appContext)
        val checked = prefs.togglePrayerTracked(todayKey, WaqtType.FAJR)
        assertTrue(checked)
        val stored = prefs.settingsFlow.first().prayerTrackerHistoryJson
        assertTrue(PrayerTrackerEngine.parseHistory(stored)[todayKey]?.contains(WaqtType.FAJR) == true)
    }

    @Test
    fun f02_jamaatReminderFiresFiveMinBeforeAndSkipsUnknownWaqtsSilently() {
        val tz = TimeZone.getTimeZone("Asia/Dhaka")
        // Only Fajr (05:15 = 315) and Dhuhr (13:30 = 810) are known; Asr/Maghrib/Isha unknown!
        val config = com.example.util.JamaatTimesConfig(
            mosqueName = "Central Mosque",
            timesByWaqtMinute = mapOf(
                WaqtType.FAJR to 315,
                WaqtType.DHUHR to 810
            )
        )
        // At 13:25 (805), Dhuhr Jamaat is 5 minutes away
        val at1325 = Calendar.getInstance(tz).apply {
            set(2026, Calendar.APRIL, 10, 13, 25, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val active = com.example.util.JamaatReminderEngine.findActiveReminder(at1325, config)
        assertTrue(active != null)
        assertEquals(WaqtType.DHUHR, active?.waqt)
        assertEquals(5, active?.minutesRemaining)

        val bnAnnouncement = com.example.util.JamaatReminderEngine.formatAnnouncement(
            waqt = WaqtType.DHUHR,
            jamaatMinuteOfDay = 810,
            mosqueName = "Central Mosque",
            languageCode = "bn"
        )
        assertTrue(bnAnnouncement.startsWith("যোহর জামাত ৫ মিনিট পর —"))

        // Plan alarms: ONLY 2 alarms (Fajr & Dhuhr); Asr/Maghrib/Isha skipped silently!
        val planned = com.example.util.JamaatReminderEngine.planAlarms(config, at1325)
        assertEquals(2, planned.size)
        assertEquals(setOf(WaqtType.FAJR, WaqtType.DHUHR), planned.map { it.waqt }.toSet())

        // Empty config -> zero alarms, zero active reminders (silent skip)
        val emptyConfig = com.example.util.JamaatTimesConfig()
        assertTrue(com.example.util.JamaatReminderEngine.planAlarms(emptyConfig, at1325).isEmpty())
        assertTrue(com.example.util.JamaatReminderEngine.findActiveReminder(at1325, emptyConfig) == null)
    }

    @Test
    fun f03_azanVoiceChoiceOffersAllBundledRecordingsWithZeroDownloads() = runBlocking {
        val bundled = com.example.data.model.AdhanVoice.bundledRecordings()
        assertEquals(4, bundled.size)
        val rawIds = bundled.map { com.example.alarm.AdhanPlaybackService.rawResIdForVoice(it) }.toSet()
        // Every bundled voice maps to a distinct real res/raw/ resource ID
        assertEquals(4, rawIds.size)
        assertTrue(rawIds.contains(R.raw.adhan_makkah))
        assertTrue(rawIds.contains(R.raw.adhan_madinah))
        assertTrue(rawIds.contains(R.raw.adhan_alaqsa))
        assertTrue(rawIds.contains(R.raw.adhan_tone))

        // Global selection applies cleanly to all 5 waqts via DataStore
        val prefs = PreferencesDataStore(appContext)
        prefs.setAllWaqtsAdhanVoice(com.example.data.model.AdhanVoice.ADHAN_TONE)
        val cfg = prefs.settingsFlow.first().alertConfig
        WaqtType.entries.forEach { w ->
            assertEquals(com.example.data.model.AdhanVoice.ADHAN_TONE, cfg.settingFor(w).voice)
        }
    }

    @Test
    fun f04_twelveMonthPermanentTimetableComputesAllMonthsWithCalculator() {
        val tz = TimeZone.getTimeZone("Asia/Dhaka")
        val year = com.example.util.AnnualPrayerTimetableEngine.computeFullYear(
            year = 2026,
            latitude = 23.8103,
            longitude = 90.4125,
            asrMethod = com.example.data.model.AsrMethod.HANAFI,
            calculationMethod = com.example.data.model.CalculationMethod.BANGLADESH_KARACHI,
            timeZone = tz,
            languageCode = "bn"
        )
        assertEquals(12, year.size)
        val totalDays = year.sumOf { it.days.size }
        assertEquals(365, totalDays)
        year.forEach { month ->
            assertTrue(month.days.size in 28..31)
            month.days.forEach { row ->
                val s = row.schedule
                assertTrue(s.sehriEndMinute <= s.fajrMinute)
                assertTrue(s.fajrMinute < s.sunriseMinute)
                assertTrue(s.sunriseMinute < s.dhuhrMinute)
                assertTrue(s.dhuhrMinute < s.asrMinute)
                assertTrue(s.asrMinute < s.maghribMinute)
                assertEquals(s.maghribMinute, s.iftarMinute)
                assertTrue(s.maghribMinute < s.ishaMinute)
            }
        }
    }

    @Test
    fun f05_islamicQuizHasAtLeast50VerifiedQuestionsWithSourcesAcrossAllCategories() {
        val all = com.example.util.IslamicQuizRepository.loadQuestions(appContext)
        assertTrue("Expected >= 50 verified quiz questions, found ${all.size}", all.size >= 50)
        val categoriesPresent = all.map { it.category }.toSet()
        assertTrue(categoriesPresent.contains(com.example.util.QuizCategory.QURAN))
        assertTrue(categoriesPresent.contains(com.example.util.QuizCategory.HADITH))
        assertTrue(categoriesPresent.contains(com.example.util.QuizCategory.SEERAH))
        assertTrue(categoriesPresent.contains(com.example.util.QuizCategory.FIQH))
        assertTrue(categoriesPresent.contains(com.example.util.QuizCategory.DAILY_LIFE))
        all.forEach { q ->
            assertTrue("Question ${q.id} must have 4 BN options", q.optionsBn.size == 4)
            assertTrue("Question ${q.id} must have 4 EN options", q.optionsEn.size == 4)
            assertTrue("Question ${q.id} correctIndex out of range", q.correctIndex in 0..3)
            assertTrue("Question ${q.id} missing verified BN source", q.sourceBn.isNotBlank())
            assertTrue("Question ${q.id} missing verified EN source", q.sourceEn.isNotBlank())
            assertTrue(q.correctAnswerText("bn").isNotBlank())
        }
    }

    @Test
    fun f06_islamicNamesHas180Boys170GirlsWithVerifiedMeaningsAndSearch() {
        val all = com.example.util.IslamicNamesRepository.loadAll(appContext)
        val boys = all.filter { it.gender == com.example.util.BabyNameGender.BOY }
        val girls = all.filter { it.gender == com.example.util.BabyNameGender.GIRL }
        assertEquals(180, boys.size)
        assertEquals(170, girls.size)
        assertEquals(350, all.map { it.id }.toSet().size)
        all.forEach { n ->
            assertTrue("${n.id} missing Arabic", n.arabic.isNotBlank())
            assertTrue("${n.id} missing BN name", n.nameBn.isNotBlank())
            assertTrue("${n.id} missing EN name", n.nameEn.isNotBlank())
            assertTrue("${n.id} missing BN meaning", n.meaningBn.isNotBlank())
            assertTrue("${n.id} missing EN meaning", n.meaningEn.isNotBlank())
        }
        val found = com.example.util.IslamicNamesRepository.search(all, com.example.util.BabyNameGender.GIRL, "Maryam")
        assertTrue(found.any { it.nameEn == "Maryam" })
    }

    @Test
    fun f07_ruqyahShariahContainsOnlyVerifiedItemsWithGuidanceAndSources() {
        val items = com.example.util.RuqyahRepository.loadAll(appContext)
        assertTrue("Expected at least 10 verified Ruqyah items, found ${items.size}", items.size >= 10)
        items.forEach { r ->
            assertTrue("${r.id} missing Arabic", r.arabic.isNotBlank())
            assertTrue("${r.id} missing BN benefit", r.benefitBn.isNotBlank())
            assertTrue("${r.id} missing when guidance", r.whenBn.isNotBlank() && r.whenEn.isNotBlank())
            assertTrue("${r.id} missing how guidance", r.howBn.isNotBlank() && r.howEn.isNotBlank())
            assertTrue("${r.id} missing translation", r.translationBn.isNotBlank() && r.translationEn.isNotBlank())
            assertTrue("${r.id} missing verified source", r.sourceBn.isNotBlank() && r.sourceEn.isNotBlank())
        }
    }

    @Test
    fun f08_dailyTalimRotatesDeterministicallyByDateWithVerifiedReferences() {
        val all = com.example.util.DailyTalimRepository.loadAll(appContext)
        assertTrue("Expected >= 28 daily Talim lessons", all.size >= 28)
        val cats = all.map { it.category }.toSet()
        assertTrue(cats.contains(com.example.util.TalimCategory.AQEEDAH))
        assertTrue(cats.contains(com.example.util.TalimCategory.IBADAH))
        assertTrue(cats.contains(com.example.util.TalimCategory.AKHLAQ))
        assertTrue(cats.contains(com.example.util.TalimCategory.ADAB))
        all.forEach { l ->
            assertTrue(l.quranRefBn.isNotBlank() && l.quranRefEn.isNotBlank())
            assertTrue(l.hadithRefBn.isNotBlank() && l.hadithRefEn.isNotBlank())
            assertTrue(l.practiceBn.isNotBlank() && l.practiceEn.isNotBlank())
        }
        val tz = TimeZone.getTimeZone("Asia/Dhaka")
        val day1 = Calendar.getInstance(tz).apply { set(2026, Calendar.APRIL, 10) }
        val day2 = Calendar.getInstance(tz).apply { set(2026, Calendar.APRIL, 11) }
        val lesson1 = com.example.util.DailyTalimRepository.lessonForDate(all, day1)
        val lesson1Again = com.example.util.DailyTalimRepository.lessonForDate(all, day1)
        val lesson2 = com.example.util.DailyTalimRepository.lessonForDate(all, day2)
        assertEquals(lesson1.id, lesson1Again.id)
        assertFalse(lesson1.id == lesson2.id)
    }

    @Test
    fun f09_quranLearningProvidesStructuredNooraniLessonsAndTracksProgress() = runBlocking {
        val lessons = com.example.util.QuranLearningRepository.loadLessons(appContext)
        assertTrue("Expected at least 10 structured Noorani lessons", lessons.size >= 10)
        // First lesson covers all 29 Arabic letters
        val hurufLesson = lessons.first { it.id == "l01_huruf" }
        assertEquals(29, hurufLesson.items.size)
        lessons.forEach { l ->
            assertTrue(l.titleBn.isNotBlank() && l.titleEn.isNotBlank())
            assertTrue(l.items.isNotEmpty())
            l.items.forEach { item ->
                assertTrue(item.arabic.isNotBlank())
                assertTrue(item.translitBn.isNotBlank() && item.translitEn.isNotBlank())
            }
        }
        // Verify DataStore progress tracking
        val prefs = PreferencesDataStore(appContext)
        prefs.toggleQuranLearningStep("l01_huruf")
        assertTrue(prefs.settingsFlow.first().quranLearningCompletedSteps.contains("l01_huruf"))
    }

    @Test
    fun f10_twoNewHomeScreenWidgetsRegisteredAndRenderData() {
        val pm = appContext.packageManager
        val pkgInfo = pm.getPackageInfo(
            appContext.packageName,
            android.content.pm.PackageManager.GET_RECEIVERS
        )
        val receivers = pkgInfo.receivers?.map { it.name }.orEmpty()
        assertTrue(receivers.any { it.endsWith("PrayerTimesWidgetProvider") })
        assertTrue(receivers.any { it.endsWith("CompactPrayerCountdownWidgetProvider") })
        assertTrue(receivers.any { it.endsWith("DailyInspirationWidgetProvider") })

        val settings = com.example.data.local.LocalAppSettings(languageCode = "bn")
        val prayerSnapshot = com.example.widget.PrayerTimesWidgetProvider.computeSnapshot(settings)
        val compactViews = com.example.widget.CompactPrayerCountdownWidgetProvider.buildRemoteViews(
            appContext,
            prayerSnapshot
        )
        assertEquals(R.layout.widget_compact_prayer, compactViews.layoutId)

        val dailySnapshot = com.example.widget.DailyInspirationWidgetProvider.computeSnapshot(
            appContext,
            settings
        )
        assertTrue(dailySnapshot.header.isNotBlank())
        assertTrue(dailySnapshot.bodyText.isNotBlank())
        assertTrue(dailySnapshot.sourceText.isNotBlank())
        assertTrue(dailySnapshot.hijriDate.isNotBlank())
        val dailyViews = com.example.widget.DailyInspirationWidgetProvider.buildRemoteViews(
            appContext,
            dailySnapshot
        )
        assertEquals(R.layout.widget_daily_inspiration, dailyViews.layoutId)
    }

    @Test
    fun f11_full114SurahQuranCatalogAndLookup() = runBlocking {
        val repo = com.example.data.repository.QuranRepository(appContext)
        val surahs = repo.loadSurahs()
        assertEquals(114, surahs.size)
        val totalAyahs = surahs.sumOf { it.ayahs.size }
        assertEquals(6236, totalAyahs)
        // Verify first (Al-Fatihah), middle (Yaseen 36), and last (An-Nas 114)
        assertEquals(7, surahs.first { it.number == 1 }.ayahs.size)
        assertEquals(286, surahs.first { it.number == 2 }.ayahs.size)
        assertEquals(83, surahs.first { it.number == 36 }.ayahs.size)
        assertEquals(6, surahs.first { it.number == 114 }.ayahs.size)
        // Every ayah has Arabic, Bangla, and English text
        surahs.forEach { s ->
            assertTrue(s.nameBangla.isNotBlank() && s.nameEnglish.isNotBlank())
            s.ayahs.forEach { a ->
                assertTrue(a.arabic.isNotBlank())
                assertTrue(a.bangla.isNotBlank())
                assertTrue(a.english.isNotBlank())
            }
        }
        val hits = repo.searchVerses("Yaseen")
        assertTrue(hits.any { it.surah.number == 36 })
    }

    @Test
    fun f12_hafeziQuranViewMaps30JuzAndPageNavigation() = runBlocking {
        val repo = com.example.data.repository.QuranRepository(appContext)
        val surahs = repo.loadSurahs()
        val pages = com.example.data.repository.HafeziMushafIndex.availablePageNumbers(surahs)
        assertEquals(604, pages.size)

        val p1 = com.example.data.repository.HafeziMushafIndex.buildPage(surahs, 1)
        assertEquals(1, p1.juzNumber)
        assertTrue(p1.entries.any { it.surah.number == 1 && it.ayah.number == 1 })

        val p604 = com.example.data.repository.HafeziMushafIndex.buildPage(surahs, 604)
        assertEquals(30, p604.juzNumber)
        assertTrue(p604.entries.any { it.surah.number == 114 })

        // Every Juz 1..30 resolves to a valid starting page in 1..604 in non-decreasing order
        var prevStart = 0
        for (juz in 1..30) {
            val startPage = com.example.data.repository.HafeziMushafIndex.firstPageOfJuz(surahs, juz)
            assertTrue("Juz $juz startPage $startPage should be >= $prevStart", startPage >= prevStart)
            assertTrue(startPage in 1..604)
            prevStart = startPage
        }
    }

    @Test
    fun f13_sixQuranRecitersConfiguredWithValidAudioUrls() {
        val reciters = com.example.util.QuranReciter.entries
        assertEquals(6, reciters.size)
        assertEquals(6, reciters.map { it.id }.toSet().size)
        assertEquals(6, reciters.map { it.everyAyahFolder }.toSet().size)
        reciters.forEach { r ->
            val url = com.example.util.QuranReciter.buildAyahUrl(r, 1, 1)
            assertTrue(url.startsWith("https://everyayah.com/data/"))
            assertTrue(url.endsWith("/001001.mp3"))
            assertTrue(r.displayName("bn").isNotBlank())
            assertTrue(r.displayName("en").isNotBlank())
        }
    }

    @Test
    fun f14_offlineBookLibraryLoadsVerifiedClassicalBooksAndChapters() {
        val books = com.example.util.IslamicBookLibraryRepository.loadBooks(appContext)
        assertTrue("Expected at least 5 classical offline books", books.size >= 5)
        books.forEach { b ->
            assertTrue(b.titleBn.isNotBlank() && b.titleEn.isNotBlank())
            assertTrue(b.authorBn.isNotBlank() && b.authorEn.isNotBlank())
            assertTrue(b.chapters.size >= 3)
            b.chapters.forEach { ch ->
                assertTrue(ch.titleBn.isNotBlank() && ch.titleEn.isNotBlank())
                assertTrue(ch.bodyBn.isNotBlank() && ch.bodyEn.isNotBlank())
                assertTrue("${ch.id} missing verified source", ch.sourceBn.isNotBlank() && ch.sourceEn.isNotBlank())
            }
        }
    }

    @Test
    fun f15_liveMosqueJamaatBoardAppliesScheduleToJamaatReminders() = runBlocking {
        // Starts cleanly empty — never hardcodes fake mosques
        assertTrue(com.example.util.MosqueJamaatBoardCodec.parseLocalBoards("[]").isEmpty())

        val entry = com.example.util.MosqueJamaatBoardEntry(
            id = "board_test_01",
            mosqueName = "Neighborhood Jame Masjid",
            areaLabel = "Dhaka",
            fajrMinute = 5 * 60 + 15,
            dhuhrMinute = 13 * 60 + 30,
            asrMinute = null, // unset waqt must be omitted/silently skipped
            maghribMinute = 18 * 60 + 25,
            ishaMinute = 20 * 60 + 0,
            jumuahMinute = 13 * 60 + 15,
            note = "Khutbah starts at 12:45"
        )

        val (updatedJson, list) = com.example.util.MosqueJamaatBoardCodec.upsertLocalBoard("[]", entry)
        assertEquals(1, list.size)
        val parsed = com.example.util.MosqueJamaatBoardCodec.parseLocalBoards(updatedJson)
        assertEquals(1, parsed.size)
        assertEquals("Neighborhood Jame Masjid", parsed.first().mosqueName)
        assertEquals(null, parsed.first().asrMinute)

        // Persist in DataStore
        val prefs = PreferencesDataStore(appContext)
        prefs.setMosqueJamaatBoardsJson(updatedJson)
        assertEquals(1, com.example.util.MosqueJamaatBoardCodec.parseLocalBoards(prefs.settingsFlow.first().mosqueJamaatBoardsJson).size)

        // Apply directly to Feature 2's JamaatTimesConfig
        val jamaatConfig = entry.toJamaatTimesConfig()
        assertEquals("Neighborhood Jame Masjid", jamaatConfig.mosqueName)
        assertEquals(4, jamaatConfig.timesByWaqtMinute.size)
        assertEquals(5 * 60 + 15, jamaatConfig.timesByWaqtMinute[WaqtType.FAJR])
        assertFalse(jamaatConfig.timesByWaqtMinute.containsKey(WaqtType.ASR))
    }

    @Test
    fun f16_followup3_tabReorganizationEachTabHoldsOnlyItsOwnTopic() {
        val tz = TimeZone.getTimeZone("Asia/Dhaka")
        val now = Calendar.getInstance(tz).apply {
            set(2026, Calendar.APRIL, 10, 12, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val schedule = PrayerTimeCalculator.calculateForDate(
            calendar = now,
            latitude = 23.8103,
            longitude = 90.4125,
            asrMethod = com.example.data.model.AsrMethod.HANAFI,
            timeZoneHours = 6.0,
            calculationMethod = com.example.data.model.CalculationMethod.BANGLADESH_KARACHI
        )
        val todayInspiration = DailyInspirationCatalog.forDate(now, hijriDayOffset = 0)
        val sampleUiState = NoorUiState(
            isLoading = false,
            todaySchedule = schedule,
            todayInspiration = todayInspiration,
            recentInspirations = listOf(todayInspiration),
            dailyQuranReadCount = 4
        )

        // 1. Verify Prayer tab (HomeDashboardScreen) has ONLY timetable/prayer features (NO Daily Hadith/Ayah, NO Daily Quran Goal)
        var mosqueBoardOpened = false
        var selectedGlobalVoice: com.example.data.model.AdhanVoice? = null
        composeRule.setContent {
            CompositionLocalProvider(LocalAppLanguage provides "bn") {
                MaterialTheme {
                    HomeDashboardScreen(
                        uiState = sampleUiState,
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
                        onRamadanModeChanged = {},
                        onOpenMosqueJamaatBoard = { mosqueBoardOpened = true },
                        onApplyAllWaqtsAdhanVoice = { selectedGlobalVoice = it },
                        onStatusMessage = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_daily_inspiration_card").assertDoesNotExist()
        composeRule.onNodeWithTag("home_daily_quran_goal_card").assertDoesNotExist()
        composeRule.onNodeWithTag("home_prayer_tracker_card").assertExists()

        // Verify Prayer tab source & chip wiring for Jamaat Times, 12-Month Timetable, Live Mosque Jamaat Board, and Azan Voice Choice
        val projectRoot = generateSequence(File(System.getProperty("user.dir") ?: ".")) { it.parentFile }
            .firstOrNull { File(it, "app/src/main/java/com/example/ui/screens/HomeDashboardScreen.kt").exists() }
            ?: File(".")
        val homeSrc = File(projectRoot, "app/src/main/java/com/example/ui/screens/HomeDashboardScreen.kt").readText()
        assertFalse("Prayer tab must NOT contain Daily Hadith & Ayah card", homeSrc.contains("home_daily_inspiration_card"))
        assertFalse("Prayer tab must NOT contain Daily Quran Goal card", homeSrc.contains("home_daily_quran_goal_card"))
        assertTrue(homeSrc.contains("home_prayer_tracker_card"))
        assertTrue(homeSrc.contains("home_jamaat_times_chip"))
        assertTrue(homeSrc.contains("home_permanent_timetable_chip"))
        assertTrue(homeSrc.contains("home_mosque_jamaat_board_chip"))
        assertTrue(homeSrc.contains("home_azan_voice_chip"))
        assertTrue(homeSrc.contains("home_azan_voice_sheet"))
        assertFalse(mosqueBoardOpened) // untouched until clicked
        assertEquals(null, selectedGlobalVoice)

        // 2. Verify Tools tab (IslamicToolsScreen) holds ONLY Tools features (NO timetable, NO Quran learning, NO Jamaat Board)
        val toolsSrc = File(projectRoot, "app/src/main/java/com/example/ui/screens/IslamicToolsScreen.kt").readText()
        assertTrue(toolsSrc.contains("tools_open_islamic_quiz"))
        assertTrue(toolsSrc.contains("tools_open_islamic_names"))
        assertTrue(toolsSrc.contains("tools_open_ruqyah"))
        assertTrue(toolsSrc.contains("tools_open_daily_talim"))
        assertTrue(toolsSrc.contains("tools_open_islamic_books"))
        assertFalse("12-Month Timetable must not be duplicated in Tools tab", toolsSrc.contains("tools_open_permanent_timetable"))
        assertFalse("Quran Learning must be in Quran tab, not Tools tab", toolsSrc.contains("tools_open_quran_learning"))
        assertFalse("Live Mosque Jamaat Board must be in Prayer tab, not Tools tab", toolsSrc.contains("tools_open_mosque_jamaat_board"))

        // 3. Verify Settings tab does NOT duplicate the global Azan voice selector moved to Prayer tab
        val settingsSrc = File(projectRoot, "app/src/main/java/com/example/ui/screens/ProfileSettingsScreen.kt").readText()
        assertFalse("Global Azan voice selector must not be duplicated in Settings tab", settingsSrc.contains("settings_global_azan_choice_card"))

        // 4. Verify Quran tab source holds Daily Ayah, Daily Quran Goal, Hafezi View, 6 Reciters, and Quran Learning
        val quranSrc = File(projectRoot, "app/src/main/java/com/example/ui/screens/QuranSearchScreen.kt").readText()
        assertTrue(quranSrc.contains("quran_todays_ayah_card"))
        assertTrue(quranSrc.contains("quran_share_ayah_button"))
        assertTrue(quranSrc.contains("quran_daily_goal_card"))
        assertTrue(quranSrc.contains("quran_open_hafezi_view"))
        assertTrue(quranSrc.contains("quran_open_learning_chip"))
        assertTrue(quranSrc.contains("quran_reciter_selector_row"))

        // 5. Verify Hadith tab keeps Today's Hadith at top (and does NOT mix Prayer timetable or Tools books)
        val hadithSrc = File(projectRoot, "app/src/main/java/com/example/ui/screens/HadithTabScreen.kt").readText()
        assertTrue(hadithSrc.contains("hadith_tab_todays_card"))
    }
}

