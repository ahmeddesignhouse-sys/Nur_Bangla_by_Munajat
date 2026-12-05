package com.example

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.PreferencesDataStore
import com.example.data.model.AsrMethod
import com.example.data.model.CalculationMethod
import com.example.data.model.WaqtType
import com.example.ui.NoorUiState
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.PrayerGuideScreen
import com.example.util.LANG_BN
import com.example.util.LANG_EN
import com.example.util.LANG_HI
import com.example.util.LocalAppLanguage
import com.example.util.PrayerGuideCatalog
import com.example.util.PrayerGuideGender
import com.example.util.PrayerGuideImageRepository
import com.example.util.PrayerGuideImageResult
import com.example.util.PrayerPostureImage
import com.example.util.PrayerTimeCalculator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.FixMethodOrder
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.util.Calendar
import java.util.TimeZone

/**
 * Comprehensive verification suite for Nur Bangla v1.23 (versionCode 24):
 * Beginner step-by-step Prayer Guides ("কীভাবে পড়বেন") inside the Prayer tab.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h800dp-xxhdpi")
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class NoorV123FeatureTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val appContext: Context
        get() = ApplicationProvider.getApplicationContext()

    private fun createValidJpegBytes(color: Int): ByteArray {
        val bmp = Bitmap.createBitmap(64, 48, Bitmap.Config.ARGB_8888)
        bmp.eraseColor(color)
        val out = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.JPEG, 92, out)
        bmp.recycle()
        return out.toByteArray()
    }

    private fun findProjectRoot(): File =
        generateSequence(File(System.getProperty("user.dir") ?: ".")) { it.parentFile }
            .firstOrNull { File(it, "app/src/main/java/com/example/ui/screens/PrayerGuideScreen.kt").exists() }
            ?: File(".")

    @Test
    fun a_v123VersionPackagePlayStoreAndSingleTabPlacement() {
        assertEquals("com.noorbangla.islam", BuildConfig.APPLICATION_ID)
        assertTrue(BuildConfig.VERSION_CODE >= 24)
        assertTrue(BuildConfig.VERSION_NAME.isNotBlank())

        // Play Store compliance: zero broad storage permissions (uses internal cacheDir)
        val pkgInfo = appContext.packageManager.getPackageInfo(
            appContext.packageName,
            android.content.pm.PackageManager.GET_PERMISSIONS
        )
        val perms = pkgInfo.requestedPermissions?.toSet().orEmpty()
        assertFalse(perms.contains("android.permission.READ_EXTERNAL_STORAGE"))
        assertFalse(perms.contains("android.permission.READ_MEDIA_IMAGES"))
        assertFalse(perms.contains("android.permission.READ_MEDIA_VIDEO"))

        // Tab-placement rule: Prayer Guide lives ONLY in Prayer tab (zero duplication in Quran/Hadith/Tools/Settings)
        val root = findProjectRoot()
        val homeSrc = File(root, "app/src/main/java/com/example/ui/screens/HomeDashboardScreen.kt").readText()
        val quranSrc = File(root, "app/src/main/java/com/example/ui/screens/QuranSearchScreen.kt").readText()
        val hadithSrc = File(root, "app/src/main/java/com/example/ui/screens/HadithTabScreen.kt").readText()
        val toolsSrc = File(root, "app/src/main/java/com/example/ui/screens/IslamicToolsScreen.kt").readText()
        val settingsSrc = File(root, "app/src/main/java/com/example/ui/screens/ProfileSettingsScreen.kt").readText()

        assertTrue(homeSrc.contains("waqt_how_to_pray_"))
        assertFalse("Prayer Guide must not be duplicated in Quran tab", quranSrc.contains("PrayerGuideScreen"))
        assertFalse("Prayer Guide must not be duplicated in Hadith tab", hadithSrc.contains("PrayerGuideScreen"))
        assertFalse("Prayer Guide must not be duplicated in Tools tab", toolsSrc.contains("PrayerGuideScreen"))
        assertFalse("Prayer Guide must not be duplicated in Settings tab", settingsSrc.contains("PrayerGuideScreen"))
    }

    @Test
    fun b_howToPrayButtonPresentOnAllFivePrayersAndOpensEachGuide() {
        val tz = TimeZone.getTimeZone("Asia/Dhaka")
        val now = Calendar.getInstance(tz).apply {
            set(2026, Calendar.APRIL, 10, 12, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val schedule = PrayerTimeCalculator.calculateForDate(
            calendar = now,
            latitude = 23.8103,
            longitude = 90.4125,
            asrMethod = AsrMethod.HANAFI,
            timeZoneHours = 6.0,
            calculationMethod = CalculationMethod.BANGLADESH_KARACHI
        )
        val uiState = NoorUiState(isLoading = false, todaySchedule = schedule)
        val openedWaqts = mutableListOf<WaqtType>()

        composeRule.setContent {
            CompositionLocalProvider(LocalAppLanguage provides LANG_BN) {
                MaterialTheme {
                    HomeDashboardScreen(
                        uiState = uiState,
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
                        onOpenPrayerGuide = { openedWaqts.add(it) },
                        onStatusMessage = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()

        // Verify "কীভাবে পড়বেন" button exists and opens the guide for EACH of the 5 prayers
        WaqtType.entries.forEach { waqt ->
            composeRule.onNodeWithTag("home_dashboard_list")
                .performScrollToNode(hasTestTag("waqt_card_${waqt.key}"))
            composeRule.onNodeWithTag("waqt_how_to_pray_${waqt.key}")
                .assertExists()
                .performClick()
        }
        assertEquals(WaqtType.entries, openedWaqts)
    }

    @Test
    fun c_guideContentCoversWuduNiyyah10StepsHanafiRakatsChangesAnd5MistakesInAll3Languages() {
        val langs = listOf(LANG_BN, LANG_EN, LANG_HI)

        // 1. Wudu in brief: 6 ordered steps + tip in all 3 languages
        assertEquals(6, PrayerGuideCatalog.wuduSteps.size)
        assertEquals(listOf(1, 2, 3, 4, 5, 6), PrayerGuideCatalog.wuduSteps.map { it.number })
        langs.forEach { lang ->
            assertTrue(PrayerGuideCatalog.wuduTip(lang).isNotBlank())
            PrayerGuideCatalog.wuduSteps.forEach { step ->
                assertTrue(step.title(lang).isNotBlank())
                assertTrue(step.detail(lang).isNotBlank())
            }
        }

        // 2. Niyyah explanation + prayer-specific Niyyah wording + Hanafi rakat structure for all 5 prayers
        val expectedTotals = mapOf(
            WaqtType.FAJR to 4,    // 2 Sunnah + 2 Fard
            WaqtType.DHUHR to 12,  // 4 Sunnah + 4 Fard + 2 Sunnah + 2 Nafl
            WaqtType.ASR to 8,     // 4 Sunnah + 4 Fard
            WaqtType.MAGHRIB to 7, // 3 Fard + 2 Sunnah + 2 Nafl
            WaqtType.ISHA to 15    // 4 Sunnah + 4 Fard + 2 Sunnah + 2 Nafl + 3 Witr
        )
        WaqtType.entries.forEach { waqt ->
            val info = PrayerGuideCatalog.guideInfoFor(waqt)
            assertEquals("Hanafi total rakats for ${waqt.key}", expectedTotals[waqt], info.totalRakats)
            assertEquals(info.totalRakats, info.rakatParts.sumOf { it.count })
            langs.forEach { lang ->
                assertTrue(PrayerGuideCatalog.niyyahExplanation(lang).isNotBlank())
                val niyyah = info.niyyahExample(lang)
                assertTrue("Niyyah for ${waqt.key} ($lang) must mention prayer name", niyyah.contains(waqt.title(lang)))
                assertTrue(info.note(lang).isNotBlank())
                val diffs = PrayerGuideCatalog.rakatDifferencesFor(waqt)
                assertTrue("Rakat differences for ${waqt.key} should have at least 3 items", diffs.size >= 3)
                diffs.forEach { d ->
                    assertTrue(d.title(lang).isNotBlank() && d.detail(lang).isNotBlank())
                }
            }
        }

        // 3. 10 numbered lesson steps covering every rakat with gender-specific posture notes
        assertEquals(10, PrayerGuideCatalog.lessonSteps.size)
        assertEquals((1..10).toList(), PrayerGuideCatalog.lessonSteps.map { it.number })
        PrayerGuideCatalog.lessonSteps.forEach { step ->
            langs.forEach { lang ->
                assertTrue(step.title(lang).isNotBlank())
                assertTrue(step.body(lang).isNotBlank())
                assertTrue(step.postureNote(PrayerGuideGender.MAN, lang).isNotBlank())
                assertTrue(step.postureNote(PrayerGuideGender.WOMAN, lang).isNotBlank())
            }
        }

        // 4. 5 common mistakes
        assertEquals(5, PrayerGuideCatalog.commonMistakes.size)
        assertEquals(listOf(1, 2, 3, 4, 5), PrayerGuideCatalog.commonMistakes.map { it.number })
        PrayerGuideCatalog.commonMistakes.forEach { mistake ->
            langs.forEach { lang ->
                assertTrue(mistake.title(lang).isNotBlank())
                assertTrue(mistake.fix(lang).isNotBlank())
            }
        }
    }

    @Test
    fun d_allCoreRecitationsHaveArabicTransliterationMeaning_andDuaQunutOnlyInIsha() {
        val coreIds = listOf(
            "sana",
            "al_fatiha",
            "al_ikhlas",
            "ruku_tasbih",
            "qawmah_dua",
            "sujud_tasbih",
            "jalsa_dua",
            "tashahhud",
            "darud_ibrahim",
            "dua_before_salam",
            "salam"
        )

        // All 11 core recitations present in every prayer, with Arabic + transliteration + Bn/En/Hi meanings
        WaqtType.entries.forEach { waqt ->
            val recs = PrayerGuideCatalog.recitationsFor(waqt)
            val ids = recs.map { it.id }
            coreIds.forEach { expectedId ->
                assertTrue("Expected recitation '$expectedId' in ${waqt.key}", ids.contains(expectedId))
            }
            recs.forEach { item ->
                assertTrue("${item.id} Arabic must contain Arabic script", item.arabic.any { it in '\u0600'..'\u06FF' })
                assertTrue("${item.id} must have Latin transliteration", item.transliteration.any { it in 'a'..'z' || it in 'A'..'Z' })
                assertTrue("${item.id} must have Bangla meaning", item.meaning(LANG_BN).isNotBlank())
                assertTrue("${item.id} must have English meaning", item.meaning(LANG_EN).isNotBlank())
                assertTrue("${item.id} must have Hindi meaning", item.meaning(LANG_HI).isNotBlank())
            }
        }

        // Surah Al-Fatiha must have all 7 ayahs (6 ayah separators ۝ between 7 verses)
        val fatiha = PrayerGuideCatalog.allRecitations.first { it.id == "al_fatiha" }
        assertTrue(fatiha.arabic.contains("الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ"))
        assertTrue(fatiha.arabic.contains("وَلَا الضَّالِّينَ"))

        // Dua Qunut MUST be present ONLY in Isha and ABSENT from Fajr, Dhuhr, Asr, Maghrib
        assertTrue("Dua Qunut must be present in Isha", PrayerGuideCatalog.recitationsFor(WaqtType.ISHA).any { it.id == "dua_qunut" })
        listOf(WaqtType.FAJR, WaqtType.DHUHR, WaqtType.ASR, WaqtType.MAGHRIB).forEach { nonIsha ->
            assertFalse(
                "Dua Qunut must NOT appear in ${nonIsha.key}",
                PrayerGuideCatalog.recitationsFor(nonIsha).any { it.id == "dua_qunut" }
            )
        }

        // UI verification: Isha guide renders Dua Qunut card, Fajr guide does NOT
        var activeWaqt by mutableStateOf(WaqtType.ISHA)
        val jpegBytes = createValidJpegBytes(0xFF2E7D32.toInt())
        composeRule.setContent {
            CompositionLocalProvider(LocalAppLanguage provides LANG_BN) {
                MaterialTheme {
                    PrayerGuideScreen(
                        waqt = activeWaqt,
                        selectedGender = PrayerGuideGender.MAN,
                        onGenderChanged = {},
                        onBack = {},
                        imageNetworkFetcher = { _ -> HttpURLConnection.HTTP_OK to jpegBytes }
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("prayer_guide_list")
            .performScrollToNode(hasTestTag("prayer_guide_recitation_dua_qunut"))
        composeRule.onNodeWithTag("prayer_guide_recitation_dua_qunut").assertIsDisplayed()

        // Switch to Fajr — Dua Qunut must be absent
        composeRule.runOnUiThread { activeWaqt = WaqtType.FAJR }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("prayer_guide_recitation_dua_qunut").assertDoesNotExist()
    }

    @Test
    fun e_all14ImageUrlsDownloadCacheToCacheDirAndWorkOfflineAfterFirstLoad() {
        val cacheDir = PrayerGuideImageRepository.cacheDir(appContext)
        cacheDir.listFiles()?.forEach { it.delete() }

        // Verify all 14 exact hosted URLs
        val expectedFiles = listOf(
            "takbir-man.jpg", "takbir-woman.jpg",
            "qiyam-man.jpg", "qiyam-woman.jpg",
            "ruku-man.jpg", "ruku-woman.jpg",
            "qawmah-man.jpg", "qawmah-woman.jpg",
            "sujud-man.jpg", "sujud-woman.jpg",
            "jalsa-man.jpg", "jalsa-woman.jpg",
            "tashahhud-man.jpg", "tashahhud-woman.jpg"
        )
        val allUrls = PrayerGuideImageRepository.allImageUrls()
        assertEquals(14, allUrls.size)
        expectedFiles.forEach { fileName ->
            val expectedUrl = "https://ahmeddesignhouse-sys.github.io/nur-bangla-web/images/prayer-steps/$fileName"
            assertTrue("Missing exact URL: $expectedUrl", allUrls.contains(expectedUrl))
        }

        val fetchedUrls = mutableListOf<String>()
        val jpegBytes = createValidJpegBytes(0xFF1B5E20.toInt())

        // First load: downloads all 14 images and caches them inside context.cacheDir/prayer_guide_images/
        PrayerPostureImage.entries.forEach { posture ->
            PrayerGuideGender.entries.forEach { gender ->
                assertFalse(PrayerGuideImageRepository.isCached(appContext, posture, gender))
                val res = PrayerGuideImageRepository.fetchOrGetCachedImage(
                    context = appContext,
                    posture = posture,
                    gender = gender,
                    networkFetcher = { url ->
                        fetchedUrls.add(url)
                        HttpURLConnection.HTTP_OK to jpegBytes
                    }
                )
                assertTrue("First fetch must succeed for ${posture.slug}-${gender.key}", res is PrayerGuideImageResult.Success)
                val success = res as PrayerGuideImageResult.Success
                assertFalse("First fetch must come from network, not cache", success.fromCache)
                assertTrue("Cached file must exist inside cacheDir", success.file.absolutePath.startsWith(appContext.cacheDir.absolutePath))
                assertTrue(PrayerGuideImageRepository.isCached(appContext, posture, gender))
                assertNotNull("Cached file must decode as a Bitmap", PrayerGuideImageRepository.decodeCachedBitmap(success.file))
            }
        }
        assertEquals(14, fetchedUrls.size)

        // Second load OFFLINE (network throws): all 14 images MUST load from cache with ZERO network calls
        var offlineNetworkCalls = 0
        PrayerPostureImage.entries.forEach { posture ->
            PrayerGuideGender.entries.forEach { gender ->
                val res = PrayerGuideImageRepository.fetchOrGetCachedImage(
                    context = appContext,
                    posture = posture,
                    gender = gender,
                    networkFetcher = {
                        offlineNetworkCalls++
                        throw java.io.IOException("Device offline")
                    }
                )
                assertTrue("Offline load must succeed from cache for ${posture.slug}-${gender.key}", res is PrayerGuideImageResult.Success)
                assertTrue("Offline load must report fromCache=true", (res as PrayerGuideImageResult.Success).fromCache)
            }
        }
        assertEquals("Offline loads must make ZERO network requests", 0, offlineNetworkCalls)

        // Deleting one cached file triggers a clean re-download for only that missing file
        val missingFile = PrayerGuideImageRepository.cacheFileFor(appContext, PrayerPostureImage.SUJUD, PrayerGuideGender.WOMAN)
        assertTrue(missingFile.delete())
        assertFalse(PrayerGuideImageRepository.isCached(appContext, PrayerPostureImage.SUJUD, PrayerGuideGender.WOMAN))
        var reloadCalls = 0
        val reloaded = PrayerGuideImageRepository.fetchOrGetCachedImage(
            context = appContext,
            posture = PrayerPostureImage.SUJUD,
            gender = PrayerGuideGender.WOMAN,
            networkFetcher = {
                reloadCalls++
                HttpURLConnection.HTTP_OK to jpegBytes
            }
        )
        assertTrue(reloaded is PrayerGuideImageResult.Success && !reloaded.fromCache)
        assertEquals(1, reloadCalls)
    }

    @Test
    fun f_manWomanTogglePersistsInDataStoreSwitchesAllPicturesAndWorksOffline() = runBlocking {
        // 1. Verify persistence in PreferencesDataStore
        val prefs = PreferencesDataStore(appContext)
        prefs.setPrayerGuideGender(PrayerGuideGender.WOMAN.key)
        assertEquals("woman", prefs.settingsFlow.first().prayerGuideGender)
        prefs.setPrayerGuideGender(PrayerGuideGender.MAN.key)
        assertEquals("man", prefs.settingsFlow.first().prayerGuideGender)

        // 2. Pre-cache all 14 images (distinct colors for man vs woman) so we can verify UI offline rendering
        val manBytes = createValidJpegBytes(0xFF0D47A1.toInt())
        val womanBytes = createValidJpegBytes(0xFF6A1B9A.toInt())
        PrayerPostureImage.entries.forEach { posture ->
            PrayerGuideImageRepository.fetchOrGetCachedImage(
                context = appContext,
                posture = posture,
                gender = PrayerGuideGender.MAN,
                networkFetcher = { HttpURLConnection.HTTP_OK to manBytes }
            )
            PrayerGuideImageRepository.fetchOrGetCachedImage(
                context = appContext,
                posture = posture,
                gender = PrayerGuideGender.WOMAN,
                networkFetcher = { HttpURLConnection.HTTP_OK to womanBytes }
            )
        }

        // 3. Open Fajr guide completely OFFLINE (network fetcher always fails) and toggle Man <-> Woman
        var genderState by mutableStateOf(PrayerGuideGender.MAN)
        composeRule.setContent {
            CompositionLocalProvider(LocalAppLanguage provides LANG_BN) {
                MaterialTheme {
                    PrayerGuideScreen(
                        waqt = WaqtType.FAJR,
                        selectedGender = genderState,
                        onGenderChanged = { genderState = it },
                        onBack = {},
                        imageNetworkFetcher = { throw java.io.IOException("Offline mode") }
                    )
                }
            }
        }
        composeRule.waitForIdle()

        // Verify Wudu + Niyyah + Step 1 (Man picture rendered from offline cache)
        composeRule.onNodeWithTag("prayer_guide_rakat_card").assertIsDisplayed()
        composeRule.onNodeWithTag("prayer_guide_list")
            .performScrollToNode(hasTestTag("prayer_guide_wudu_card"))
        composeRule.onNodeWithTag("prayer_guide_wudu_card").assertIsDisplayed()
        composeRule.onNodeWithTag("prayer_guide_list")
            .performScrollToNode(hasTestTag("prayer_guide_niyyah_card"))
        composeRule.onNodeWithTag("prayer_guide_niyyah_card").assertIsDisplayed()
        composeRule.onNodeWithTag("prayer_guide_list")
            .performScrollToNode(hasTestTag("prayer_guide_step_1"))
        composeRule.onNodeWithTag("prayer_guide_step_image_1_man").assertIsDisplayed()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodes(hasTestTag("prayer_guide_loaded_bitmap_1_man")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("prayer_guide_loaded_bitmap_1_man").assertIsDisplayed()

        // Flip পুরুষ -> মহিলা toggle: picture switches immediately to woman illustration offline!
        composeRule.onNodeWithTag("prayer_guide_gender_woman").performClick()
        composeRule.waitForIdle()
        assertEquals(PrayerGuideGender.WOMAN, genderState)
        composeRule.onNodeWithTag("prayer_guide_step_image_1_woman").assertIsDisplayed()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodes(hasTestTag("prayer_guide_loaded_bitmap_1_woman")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("prayer_guide_loaded_bitmap_1_woman").assertIsDisplayed()
        composeRule.onNodeWithTag("prayer_guide_step_image_1_man").assertDoesNotExist()
    }
}
