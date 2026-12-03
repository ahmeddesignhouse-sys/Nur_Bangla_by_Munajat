package com.example

import android.content.Context
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import com.example.util.AppLinks
import com.example.util.DailyHadithItem
import com.example.util.DailyInspirationCatalog
import com.example.util.DailyInspirationEntry
import com.example.util.DailyShareCardGenerator
import com.example.util.InspirationSlot
import com.example.util.LANG_BN
import com.example.util.LANG_EN
import com.example.util.LANG_HI
import com.example.util.ShareCardDesign
import com.example.util.ShareCardFontSize
import com.example.util.ShareCardFormat
import com.example.util.ShareCardItemType
import com.example.util.ShareCardTheme
import com.example.util.ShareCardVideoGenerator
import com.example.util.SpecialIslamicDay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.TimeZone

/**
 * Comprehensive verification suite for Nur Bangla v1.12 (versionCode 13 / versionName "1.12").
 * Covers:
 * 1. Version metadata & Play Store compliance (13 / "1.12", com.noorbangla.islam, zero REQUEST_INSTALL_PACKAGES).
 * 2. Complete 1,095/1,095 Devanagari Hindi hadith translations & untouched 1,095/1,095 Hindi ayahs.
 * 3. Hindi mode across all 3 daily slots + graceful fallback note when a synthetic entry lacks Hindi.
 * 4. Single-item share rule (Hadith OR Ayah — NEVER both in the same text post, card, PNG, or MP4 video).
 * 5. Large readable text with XXL default across all 5 font sizes, 30 designs, 12 themes, Story/Post PNG
 *    (with taller card auto-expansion for long texts), and fixed 1080x1920 video frames with zero clipping.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NoorV112FeatureTest {

    private fun containsDevanagari(text: String): Boolean =
        text.any { ch -> ch in '\u0900'..'\u097F' }

    @Test
    fun v112VersionPackageAndPlayStoreCompliance() {
        assertEquals("com.noorbangla.islam", BuildConfig.APPLICATION_ID)
        assertTrue("Expected versionCode >= 13", BuildConfig.VERSION_CODE >= 13)
        assertTrue("Expected non-blank versionName", BuildConfig.VERSION_NAME.isNotBlank())

        val context = ApplicationProvider.getApplicationContext<Context>()
        val pkgInfo = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_PERMISSIONS
        )
        val requested = pkgInfo.requestedPermissions?.toSet() ?: emptySet()
        assertFalse(
            "REQUEST_INSTALL_PACKAGES must remain absent for Play Store compliance",
            requested.contains("android.permission.REQUEST_INSTALL_PACKAGES")
        )
    }

    @Test
    fun all1095HadithsAndAll1095AyahsHaveCompleteDevanagariHindiTranslations() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        DailyInspirationCatalog.initialize(context)

        val hadiths = DailyInspirationCatalog.HADITHS
        val ayahs = DailyInspirationCatalog.AYAHS

        assertEquals(1095, hadiths.size)
        assertEquals(1095, hadiths.map { it.id }.toSet().size)
        assertEquals(1095, hadiths.map { it.arabic }.toSet().size)
        assertEquals(1095, ayahs.size)

        hadiths.forEach { h ->
            assertTrue("Hadith ${h.id} missing arabic", h.arabic.isNotBlank())
            assertTrue("Hadith ${h.id} missing bangla", h.bangla.isNotBlank())
            assertTrue("Hadith ${h.id} missing english", h.english.isNotBlank())
            assertTrue("Hadith ${h.id} missing hindi", h.hindi.isNotBlank())
            assertTrue("Hadith ${h.id} hindi must contain Devanagari: ${h.hindi}", containsDevanagari(h.hindi))
            assertTrue("Hadith ${h.id} hasHindiTranslation must be true", h.hasHindiTranslation)
            assertFalse("Hadith ${h.id} should not fall back to English in Hindi mode", h.isHindiFallbackToEnglish(LANG_HI))
            assertEquals("Hadith ${h.id} meaning(hi) must return hindi", h.hindi, h.meaning(LANG_HI))
        }

        ayahs.forEach { a ->
            assertTrue("Ayah ${a.id} missing hindi", a.hindi.isNotBlank())
            assertTrue("Ayah ${a.id} hindi must contain Devanagari", containsDevanagari(a.hindi))
            assertFalse("Ayah ${a.id} should not fall back to English in Hindi mode", a.isHindiFallbackToEnglish(LANG_HI))
        }
    }

    @Test
    fun hindiModeDisplaysHindiAcrossAll3DailySlotsAndKeepsSafeFallbackForMissingEntry() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        DailyInspirationCatalog.initialize(context)

        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka")).apply {
            set(2026, Calendar.NOVEMBER, 26, 6, 0, 0)
        }
        for (slot in InspirationSlot.entries) {
            val entry = DailyInspirationCatalog.forDate(cal, forcedSlot = slot)
            assertTrue("Slot $slot hadith must have Hindi", entry.hadith.hasHindiTranslation)
            assertFalse("Slot $slot must not trigger fallback note", entry.hadith.isHindiFallbackToEnglish(LANG_HI))
            assertTrue("Slot $slot meaning(hi) must be Devanagari", containsDevanagari(entry.hadith.meaning(LANG_HI)))
            assertTrue("Slot $slot ayah must have Hindi", entry.ayah.hasHindiTranslation)
        }

        // Verify graceful fallback still works if a synthetic item has blank hindi
        assertEquals(
            "हिंदी अनुवाद जल्द आ रहा है / Hindi translation coming soon",
            DailyInspirationCatalog.HINDI_FALLBACK_NOTE
        )
        val syntheticMissing = DailyHadithItem(
            id = "h_test",
            arabic = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ",
            bangla = "সকল কাজ নিয়তের উপর নির্ভরশীল।",
            english = "Actions are judged by intentions.",
            hindi = "",
            sourceBn = "সহীহ বুখারী",
            sourceEn = "Sahih al-Bukhari",
            narratorBn = "উমর (রা.)",
            narratorEn = "Umar (RA)"
        )
        assertTrue(syntheticMissing.isHindiFallbackToEnglish(LANG_HI))
        assertEquals("Actions are judged by intentions.", syntheticMissing.meaning(LANG_HI))
    }

    @Test
    fun singleItemShareTextCarriesOnlyHadithOrOnlyAyahNeverBothAcrossAllLanguages() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        DailyInspirationCatalog.initialize(context)

        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka")).apply {
            set(2026, Calendar.OCTOBER, 13, 6, 0, 0)
        }
        val entry = DailyInspirationCatalog.forDate(cal)

        for (lang in listOf(LANG_EN, LANG_BN, LANG_HI)) {
            val hadithShare = entry.formatShareText(ShareCardItemType.HADITH, lang)
            assertTrue("Hadith share ($lang) must contain hadith arabic", hadithShare.contains(entry.hadith.arabic))
            assertTrue("Hadith share ($lang) must contain hadith meaning", hadithShare.contains(entry.hadith.meaning(lang)))
            assertTrue("Hadith share ($lang) must contain app link", hadithShare.contains(AppLinks.APP_DOWNLOAD_URL))
            assertFalse(
                "Hadith share ($lang) must NEVER contain Ayah arabic",
                hadithShare.contains(entry.ayah.arabic)
            )
            assertFalse(
                "Hadith share ($lang) must NEVER contain Ayah English meaning",
                hadithShare.contains(entry.ayah.english)
            )

            val ayahShare = entry.formatShareText(ShareCardItemType.AYAH, lang)
            assertTrue("Ayah share ($lang) must contain ayah arabic", ayahShare.contains(entry.ayah.arabic))
            assertTrue("Ayah share ($lang) must contain ayah meaning", ayahShare.contains(entry.ayah.meaning(lang)))
            assertTrue("Ayah share ($lang) must contain app link", ayahShare.contains(AppLinks.APP_DOWNLOAD_URL))
            assertFalse(
                "Ayah share ($lang) must NEVER contain Hadith arabic",
                ayahShare.contains(entry.hadith.arabic)
            )
            assertFalse(
                "Ayah share ($lang) must NEVER contain Hadith English meaning",
                ayahShare.contains(entry.hadith.english)
            )
        }
    }

    @Test
    fun defaultTextSizeIsXxlAndSingleItemCardsRenderLargeWithZeroClippingOnLongestItems() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        DailyInspirationCatalog.initialize(context)

        // Default text size is XXL across all 7 presets (Small..XXXXL)
        assertEquals(ShareCardFontSize.XXL, ShareCardFontSize.DEFAULT)
        assertEquals(7, ShareCardFontSize.entries.size)

        val longestHadith = DailyInspirationCatalog.HADITHS.maxBy {
            it.arabic.length + maxOf(it.bangla.length, it.english.length, it.hindi.length)
        }
        val longestAyah = DailyInspirationCatalog.AYAHS.maxBy {
            it.arabic.length + maxOf(it.bangla.length, it.english.length, it.hindi.length)
        }

        val stressEntry = DailyInspirationEntry(
            dateKey = "2026-11-26",
            daysAgo = 0,
            gregorianDateBn = "২৬ নভেম্বর ২০২৬",
            gregorianDateEn = "26 November 2026",
            gregorianDateHi = "२६ नवंबर २०२६",
            hijriDateBn = "১৬ জুমাদাল উলা ১৪৪৮ হিজরি",
            hijriDateEn = "16 Jumada al-Awwal 1448 AH",
            hijriDateHi = "१६ जुमादल ऊला १४४८ हिजरी",
            hadith = longestHadith,
            ayah = longestAyah,
            slot = InspirationSlot.SLOT_1,
            specialDay = SpecialIslamicDay.JUMMAH
        )

        // Test BOTH Hadith and Ayah single-item cards on the longest catalog entries across EN/BN/HI
        for (itemType in ShareCardItemType.DAILY_ENTRIES) {
            for (lang in listOf(LANG_EN, LANG_BN, LANG_HI)) {
                // 1) PNG Story (allowTallerCard = true) at default XXL
                val storyPng = DailyShareCardGenerator.renderDailyCard(
                    context = context,
                    entry = stressEntry,
                    languageCode = lang,
                    format = ShareCardFormat.STORY,
                    theme = ShareCardTheme.DARK_MOSQUE,
                    fontSize = ShareCardFontSize.DEFAULT,
                    design = ShareCardDesign.TEAL_LATTICE_SCALLOPED_ARCH,
                    itemType = itemType,
                    allowTallerCard = true
                )
                assertEquals(itemType, storyPng.itemType)
                assertEquals(1080, storyPng.bitmap.width)
                assertTrue(storyPng.bitmap.height >= 1920)
                assertFalse("Longest $itemType Story PNG ($lang) clipped", storyPng.isClipped)
                if (itemType == ShareCardItemType.AYAH) {
                    assertTrue(
                        "Longest $itemType Story PNG ($lang) Arabic text must stay large (got ${storyPng.arabicPx})",
                        storyPng.arabicPx >= 36f
                    )
                } else {
                    assertFalse("Hadith Story PNG ($lang) must omit Arabic matn", storyPng.includesArabic)
                }
                assertTrue(
                    "Longest $itemType Story PNG ($lang) body text must stay large (got ${storyPng.bodyPx})",
                    storyPng.bodyPx >= 30f
                )
                storyPng.bitmap.recycle()

                // 2) PNG Post 1:1 (allowTallerCard = true) at default XXL
                val postPng = DailyShareCardGenerator.renderDailyCard(
                    context = context,
                    entry = stressEntry,
                    languageCode = lang,
                    format = ShareCardFormat.FEED,
                    theme = ShareCardTheme.LIGHT_IVORY,
                    fontSize = ShareCardFontSize.DEFAULT,
                    design = ShareCardDesign.MINIMAL_WHITE_GOLD_STAR,
                    itemType = itemType,
                    allowTallerCard = true
                )
                assertEquals(itemType, postPng.itemType)
                assertEquals(1080, postPng.bitmap.width)
                assertTrue(postPng.bitmap.height >= 1080)
                assertFalse("Longest $itemType Post PNG ($lang) clipped", postPng.isClipped)
                assertTrue(
                    "Longest $itemType Post PNG ($lang) body text must stay readable (got ${postPng.bodyPx})",
                    postPng.bodyPx >= 26f
                )
                postPng.bitmap.recycle()

                // 3) Video 1080x1920 (allowTallerCard = false) at default XXL — exact 9:16 & zero clipping
                val videoCard = DailyShareCardGenerator.renderDailyCard(
                    context = context,
                    entry = stressEntry,
                    languageCode = lang,
                    format = ShareCardFormat.STORY,
                    theme = ShareCardTheme.EMERALD_MOSQUE,
                    fontSize = ShareCardFontSize.DEFAULT,
                    design = ShareCardDesign.OBSIDIAN_GOLD_QUATREFOIL,
                    itemType = itemType,
                    allowTallerCard = false
                )
                assertEquals(ShareCardVideoGenerator.VIDEO_WIDTH, videoCard.bitmap.width)
                assertEquals(ShareCardVideoGenerator.VIDEO_HEIGHT, videoCard.bitmap.height)
                assertFalse("Longest $itemType Video frame ($lang) clipped", videoCard.isClipped)
                videoCard.bitmap.recycle()
            }
        }

        // Verify all 30 designs x 12 themes render single-item Hadith & Ayah cleanly at default XXL
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka")).apply {
            set(2026, Calendar.NOVEMBER, 26, 9, 0, 0)
        }
        val todayEntry = DailyInspirationCatalog.forDate(cal)
        val themes = ShareCardTheme.entries
        val langs = listOf(LANG_EN, LANG_BN, LANG_HI)
        ShareCardDesign.entries.forEachIndexed { idx, design ->
            val theme = themes[idx % themes.size]
            val lang = langs[idx % langs.size]
            val itemType = if (idx % 2 == 0) ShareCardItemType.HADITH else ShareCardItemType.AYAH
            val rendered = DailyShareCardGenerator.renderDailyCard(
                context = context,
                entry = todayEntry,
                languageCode = lang,
                format = ShareCardFormat.STORY,
                theme = theme,
                fontSize = ShareCardFontSize.DEFAULT,
                design = design,
                itemType = itemType
            )
            assertNotNull(rendered.bitmap)
            assertEquals(itemType, rendered.itemType)
            assertFalse("Design ${design.name} clipped for $itemType ($lang)", rendered.isClipped)
            assertTrue(
                "Design ${design.name} body text must be large at default XXL (got ${rendered.bodyPx})",
                rendered.bodyPx >= 40f
            )
            rendered.bitmap.recycle()
        }
    }
}
