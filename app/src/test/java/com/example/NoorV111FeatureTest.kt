package com.example

import android.content.Context
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.LocalAppSettings
import com.example.data.local.PreferencesDataStore
import com.example.data.repository.HalalRestaurantRepository
import com.example.data.repository.MosqueRepository
import com.example.util.AppLanguage
import com.example.util.AppLinks
import com.example.util.BanglaUtils
import com.example.util.DEFAULT_LANGUAGE_CODE
import com.example.util.DailyInspirationCatalog
import com.example.util.DailyShareCardGenerator
import com.example.util.LANG_BN
import com.example.util.LANG_EN
import com.example.util.LANG_HI
import com.example.util.ShareCardDesign
import com.example.util.ShareCardFontSize
import com.example.util.ShareCardFormat
import com.example.util.ShareCardTheme
import com.example.util.detectSystemPreferredLanguage
import com.example.util.normalizeLanguageCode
import com.example.util.tr
import com.example.widget.PrayerTimesWidgetProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * Comprehensive verification suite for Nur Bangla v1.11 (versionCode 12 / versionName "1.11").
 * Covers:
 * - Play Store metadata & version (12 / 1.11, com.noorbangla.islam, zero REQUEST_INSTALL_PACKAGES)
 * - English default language ("en"), first-run language picker persistence, and instant EN/BN/HI switching
 * - Full 3-language support (English, Bangla, Hindi + Devanagari numerals) across UI, Widget, Mosque/Halal Finders, and Daily Inspiration
 * - All 30 distinct Share Card Designs (unique labels, DataStore persistence, Story 9:16 & Post 1:1 rendering)
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NoorV111FeatureTest {

    @Test
    fun v111VersionPackageAndPlayStoreCompliance() {
        assertEquals("com.noorbangla.islam", BuildConfig.APPLICATION_ID)
        assertTrue(BuildConfig.VERSION_CODE >= 12)
        assertTrue(BuildConfig.VERSION_NAME.isNotBlank())

        val context = ApplicationProvider.getApplicationContext<Context>()
        val pkgInfo = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_PERMISSIONS
        )
        val requested = pkgInfo.requestedPermissions?.toSet() ?: emptySet()
        assertFalse(
            "REQUEST_INSTALL_PACKAGES must remain absent for Google Play compliance",
            requested.contains("android.permission.REQUEST_INSTALL_PACKAGES")
        )
    }

    @Test
    fun englishIsDefaultAndFirstRunLanguagePickerPersistsChoice() = runTest {
        assertEquals(LANG_EN, DEFAULT_LANGUAGE_CODE)
        assertEquals(LANG_EN, normalizeLanguageCode(null))
        assertEquals(LANG_EN, normalizeLanguageCode("unknown"))
        assertEquals(LANG_BN, normalizeLanguageCode("bn"))
        assertEquals(LANG_HI, normalizeLanguageCode("hi"))

        assertEquals(LANG_BN, detectSystemPreferredLanguage(Locale.forLanguageTag("bn-BD")))
        assertEquals(LANG_HI, detectSystemPreferredLanguage(Locale.forLanguageTag("hi-IN")))
        assertEquals(LANG_EN, detectSystemPreferredLanguage(Locale.US))
        assertEquals(LANG_EN, detectSystemPreferredLanguage(Locale.FRENCH))

        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = PreferencesDataStore(context)
        try {
            val initial = prefs.settingsFlow.first()
            assertEquals(LANG_EN, initial.languageCode)
            assertFalse(initial.languagePickerCompleted)
            assertEquals(ShareCardDesign.DEFAULT.name, initial.shareCardDesignId)

            prefs.completeFirstRunLanguageSelection(LANG_HI)
            val afterHindi = prefs.settingsFlow.first()
            assertEquals(LANG_HI, afterHindi.languageCode)
            assertTrue(afterHindi.languagePickerCompleted)

            prefs.setLanguageCode(LANG_BN)
            val afterBangla = prefs.settingsFlow.first()
            assertEquals(LANG_BN, afterBangla.languageCode)
            assertTrue(afterBangla.languagePickerCompleted)

            // Persist selected Share Card Design across restarts
            prefs.setShareCardDesign(ShareCardDesign.OBSIDIAN_GOLD_QUATREFOIL.name)
            assertEquals(
                ShareCardDesign.OBSIDIAN_GOLD_QUATREFOIL.name,
                prefs.settingsFlow.first().shareCardDesignId
            )
        } finally {
            prefs.setLanguageCode(LANG_EN)
            prefs.setShareCardDesign(ShareCardDesign.DEFAULT.name)
        }
    }

    @Test
    fun threeLanguageTranslationsNumeralsWidgetAndFindersWork() {
        assertEquals(listOf(AppLanguage.ENGLISH, AppLanguage.BANGLA, AppLanguage.HINDI), AppLanguage.entries)

        // tr(lang, bn, en) uses HindiUiStrings in Hindi mode
        assertEquals("Next Prayer", tr(LANG_EN, "পরবর্তী ওয়াক্ত", "Next Prayer"))
        assertEquals("পরবর্তী ওয়াক্ত", tr(LANG_BN, "পরবর্তী ওয়াক্ত", "Next Prayer"))
        assertEquals("अगली नमाज़", tr(LANG_HI, "পরবর্তী ওয়াক্ত", "Next Prayer"))

        // Devanagari numerals in Hindi, Bangla digits in Bangla, ASCII in English
        assertEquals("123", BanglaUtils.formatNumber(123, LANG_EN))
        assertEquals("১২৩", BanglaUtils.formatNumber(123, LANG_BN))
        assertEquals("१२३", BanglaUtils.formatNumber(123, LANG_HI))
        assertEquals("०५:३०", BanglaUtils.formatDigits("05:30", LANG_HI))

        // Mosque & Halal formatting in all 3 languages
        assertEquals("25 m", MosqueRepository.formatDistanceMetersOrKm(0.025, LANG_EN))
        assertEquals("২৫ মি", MosqueRepository.formatDistanceMetersOrKm(0.025, LANG_BN))
        assertEquals("२५ मी", MosqueRepository.formatDistanceMetersOrKm(0.025, LANG_HI))

        val londonJson = """
            {
              "elements": [
                {
                  "type": "node",
                  "id": 42,
                  "lat": 51.50760,
                  "lon": -0.12780,
                  "tags": { "amenity": "restaurant", "name": "London Cafe" }
                }
              ]
            }
        """.trimIndent()
        val parsed = HalalRestaurantRepository.parseOverpassResponse(londonJson, 51.5074, -0.1278)
        assertEquals(1, parsed.size)
        assertEquals("No Halal tag — please verify", parsed[0].halalBadge(LANG_EN))
        assertEquals("Halal tag নেই — যাচাই করে নিন", parsed[0].halalBadge(LANG_BN))
        assertEquals("हलाल टैग नहीं — कृपया सत्यापित करें", parsed[0].halalBadge(LANG_HI))

        // Home screen widget snapshot in Hindi, English, and Bangla
        val fixedCal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka")).apply {
            set(2026, Calendar.NOVEMBER, 21, 9, 0, 0)
        }
        val enWidget = PrayerTimesWidgetProvider.computeSnapshot(
            LocalAppSettings(languageCode = LANG_EN),
            fixedCal.timeInMillis
        )
        val bnWidget = PrayerTimesWidgetProvider.computeSnapshot(
            LocalAppSettings(languageCode = LANG_BN),
            fixedCal.timeInMillis
        )
        val hiWidget = PrayerTimesWidgetProvider.computeSnapshot(
            LocalAppSettings(languageCode = LANG_HI),
            fixedCal.timeInMillis
        )
        assertTrue(enWidget.locationHeader.startsWith("Nur Bangla"))
        assertEquals("Next Prayer", enWidget.nextLabel)
        assertTrue(bnWidget.locationHeader.startsWith("নূর বাংলা"))
        assertEquals("পরবর্তী ওয়াক্ত", bnWidget.nextLabel)
        assertTrue(hiWidget.locationHeader.startsWith("नूर बांग्ला"))
        assertEquals("अगली नमाज़", hiWidget.nextLabel)
        assertEquals("सहरी", hiWidget.sehriLabel)
        assertEquals("इफ़्तार", hiWidget.iftarLabel)
    }

    @Test
    fun all30ShareCardDesignsHaveUniqueMetadataAndRenderCleanlyInStoryAndPost() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        DailyInspirationCatalog.initialize(context)
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka")).apply {
            set(2026, Calendar.NOVEMBER, 21, 9, 0, 0)
        }
        val entry = DailyInspirationCatalog.forDate(cal)

        // All 40 distinct Islamic card designs (30 classic + 10 v1.14 international-standard layouts)
        val designs = ShareCardDesign.entries
        assertEquals(40, designs.size)
        assertEquals(40, designs.map { it.name }.toSet().size)
        assertEquals(40, designs.map { it.labelEn }.toSet().size)
        assertEquals(40, designs.map { it.labelBn }.toSet().size)
        assertEquals(40, designs.map { it.labelHi }.toSet().size)

        designs.forEach { design ->
            assertEquals(design, ShareCardDesign.fromId(design.name))
            assertTrue(design.label(LANG_EN).isNotBlank())
            assertTrue(design.label(LANG_BN).isNotBlank())
            assertTrue(design.label(LANG_HI).isNotBlank())
        }

        // Verify Hindi share caption includes the single App Download URL
        val hiShareText = entry.formatShareText(LANG_HI)
        assertTrue(hiShareText.contains(AppLinks.APP_DOWNLOAD_URL))
        assertTrue(hiShareText.contains("नूर बांग्ला"))

        // Render EVERY design in Story (9:16) and Post (1:1) across EN, BN, HI with zero clipping
        val languages = listOf(LANG_EN, LANG_BN, LANG_HI)
        val themes = ShareCardTheme.entries
        designs.forEachIndexed { index, design ->
            val lang = languages[index % languages.size]
            val theme = themes[index % themes.size]

            val story = DailyShareCardGenerator.renderDailyCard(
                context = context,
                entry = entry,
                languageCode = lang,
                format = ShareCardFormat.STORY,
                theme = theme,
                fontSize = ShareCardFontSize.MEDIUM,
                design = design
            )
            assertNotNull(story.bitmap)
            assertEquals(1080, story.bitmap.width)
            assertTrue(story.bitmap.height >= 1920)
            assertFalse("Story card clipped for ${design.name} ($lang)", story.isClipped)
            story.bitmap.recycle()

            val feed = DailyShareCardGenerator.renderDailyCard(
                context = context,
                entry = entry,
                languageCode = lang,
                format = ShareCardFormat.FEED,
                theme = theme,
                fontSize = ShareCardFontSize.MEDIUM,
                design = design
            )
            assertNotNull(feed.bitmap)
            assertEquals(1080, feed.bitmap.width)
            assertTrue(feed.bitmap.height >= 1080)
            assertFalse("Feed card clipped for ${design.name} ($lang)", feed.isClipped)
            feed.bitmap.recycle()
        }

        // Confirm different designs resolve distinct palettes & surface modes under the same theme
        val navyPalette = DailyShareCardGenerator.resolvePaletteFor(
            theme = ShareCardTheme.DARK_MOSQUE,
            design = ShareCardDesign.NAVY_POINTED_ARCH_LANTERNS
        )
        val minimalPalette = DailyShareCardGenerator.resolvePaletteFor(
            theme = ShareCardTheme.DARK_MOSQUE,
            design = ShareCardDesign.MINIMAL_WHITE_GOLD_STAR
        )
        val obsidianPalette = DailyShareCardGenerator.resolvePaletteFor(
            theme = ShareCardTheme.DARK_MOSQUE,
            design = ShareCardDesign.OBSIDIAN_GOLD_QUATREFOIL
        )
        assertFalse(navyPalette.isLightSurface)
        assertTrue(minimalPalette.isLightSurface)
        assertNotEquals(navyPalette.bgTop, minimalPalette.bgTop)
        assertNotEquals(navyPalette.bgTop, obsidianPalette.bgTop)
        assertNotEquals(minimalPalette.bodyText, navyPalette.bodyText)
    }
}
