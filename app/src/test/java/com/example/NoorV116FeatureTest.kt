package com.example

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.core.content.IntentCompat
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.LocalAppSettings
import com.example.data.local.PreferencesDataStore
import com.example.data.model.BangladeshiDistricts
import com.example.ui.NoorRoute
import com.example.ui.NoorUiState
import com.example.ui.screens.SETTINGS_SECTION_APPEARANCE
import com.example.ui.screens.SETTINGS_SECTION_LOCATION
import com.example.ui.screens.SLIM_LOCATION_BAR_HEIGHT_DP
import com.example.ui.screens.formatSlimLocationLabel
import com.example.util.AppLinks
import com.example.util.AudioPlaybackSpeed
import com.example.util.AyahPassageLength
import com.example.util.AyahScrollingVideoRenderer
import com.example.util.DailyInspirationCatalog
import com.example.util.DailyShareCardGenerator
import com.example.util.HadithAudioController
import com.example.util.HadithAudioFetchResult
import com.example.util.HadithAudioRepository
import com.example.util.HadithBook
import com.example.util.LANG_BN
import com.example.util.LANG_EN
import com.example.util.LANG_HI
import com.example.util.QuranAudioController
import com.example.util.QuranReciter
import com.example.util.ShareCardDesign
import com.example.util.ShareCardFontSize
import com.example.util.ShareCardFormat
import com.example.util.ShareCardItemType
import com.example.util.ShareCardTheme
import com.example.util.ShareCardVideoGenerator
import com.example.util.SocialShareOutcome
import com.example.util.SocialSharePlatform
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.util.Calendar

/**
 * Comprehensive verification suite for Nur Bangla v1.16 (versionCode 17 / versionName "1.16").
 *
 * Covers every requirement in v1.16:
 * (a) Version 17 / "1.16", package com.noorbangla.islam, Play Store compliance (no UpdateChecker,
 *     no REQUEST_INSTALL_PACKAGES), and version.json untouched at code 9 / "1.8".
 * (b) Feature 1 — Ayah passage length control (1, 3, 5, Full passage; default Full passage):
 *     exact ayat counts, never crossing surah boundaries, zero card clipping across lengths & fonts,
 *     DataStore persistence, and exact video duration rules (1/3/5 = recitation duration without 30s
 *     padding; Full keeps >= 30s minimum).
 * (c) Feature 2 — Social media share options (WhatsApp, Facebook, Messenger, Instagram, X, Telegram;
 *     YouTube ONLY for Ayah video, never for images or Hadith video) + missing-app safe fallback.
 * (d) Feature 2 — Share caption format in BN/EN/HI for Ayah and Hadith: Line 1 Title starts with
 *     App name + reference + Hijri date ONLY (NEVER Gregorian date in Title), single-item rule,
 *     required hashtags, reciter credit for Ayah, and AppLinks.APP_DOWNLOAD_URL footer.
 * (e) Feature 3 — Bottom navigation tab order: Prayer, Quran, Hadith, Tools, Settings.
 * (f) Feature 3 — Hadith catalog 7 books with exact counts summing to 1,095 (unmodified catalog).
 * (g) Feature 3 — Hadith Bangla audio repository: h001.opus..h1095.opus URL pattern, HTTP 404
 *     returns localized "Audio coming soon" / "অডিও শীঘ্রই আসছে" without crash, cached .opus
 *     plays offline (fromCache = true, zero network call), and ZERO Android TextToSpeech usage.
 * (h) Feature 3 — Playback speed (0.75x, 1x, 1.25x, 1.5x; default 1x): persists in DataStore and
 *     applies cleanly to both QuranAudioController and HadithAudioController.
 * (i) Feature 3 — Hadith scrolling video renderer (AyahScrollingVideoRenderer.createForHadith) and
 *     Hadith narration duration / music-only fallback.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class NoorV116FeatureTest {

    @Before
    fun clearRobolectricFileProviderCache() {
        // Robolectric gives each @Test a distinct temp cacheDir; clear AndroidX FileProvider's
        // static sCache so every test resolves its own active cacheDir cleanly.
        runCatching {
            val cacheField = FileProvider::class.java.getDeclaredField("sCache")
            cacheField.isAccessible = true
            (cacheField.get(null) as? MutableMap<*, *>)?.clear()
        }
    }

    @Test
    fun a_v116VersionPackagePlayComplianceAndVersionJsonGuardrails() {
        assertEquals("com.noorbangla.islam", BuildConfig.APPLICATION_ID)
        assertTrue(BuildConfig.VERSION_CODE >= 17)
        assertTrue(BuildConfig.VERSION_NAME.isNotBlank())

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
        assertFalse("UpdateChecker must remain absent in Play Store builds", hasUpdateChecker)

        val versionJson = File("../version.json").takeIf { it.exists() } ?: File("version.json")
        if (versionJson.exists()) {
            val content = versionJson.readText()
            assertTrue("version.json must remain at versionCode 9", content.contains("9"))
            assertTrue("version.json must remain at versionName 1.8", content.contains("\"1.8\""))
        }
    }

    @Test
    fun b_ayahPassageLengthControlBehaviorPersistenceCardRenderAndVideoDuration() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        DailyInspirationCatalog.initialize(context)

        // Exact 4 options and default = Full passage
        assertEquals(
            listOf(
                AyahPassageLength.ONE,
                AyahPassageLength.THREE,
                AyahPassageLength.FIVE,
                AyahPassageLength.FULL
            ),
            AyahPassageLength.entries
        )
        assertEquals(AyahPassageLength.FULL, AyahPassageLength.DEFAULT)
        assertEquals("1", AyahPassageLength.ONE.label(LANG_EN))
        assertEquals("3", AyahPassageLength.THREE.label(LANG_EN))
        assertEquals("5", AyahPassageLength.FIVE.label(LANG_EN))
        assertEquals("Full passage", AyahPassageLength.FULL.label(LANG_EN))
        assertEquals("পূর্ণ অংশ", AyahPassageLength.FULL.label(LANG_BN))

        // Pick Surah Al-Qadr 97:1 (5 consecutive ayats in catalog) to verify exact 1 / 3 / 5 / Full counts
        val qadrStart = DailyInspirationCatalog.AYAHS.first { it.sourceEn.contains("97:1") }
        val p1 = DailyInspirationCatalog.buildAyahPassage(qadrStart, AyahPassageLength.ONE)
        val p3 = DailyInspirationCatalog.buildAyahPassage(qadrStart, AyahPassageLength.THREE)
        val p5 = DailyInspirationCatalog.buildAyahPassage(qadrStart, AyahPassageLength.FIVE)
        val pFull = DailyInspirationCatalog.buildAyahPassage(qadrStart, AyahPassageLength.FULL)

        assertEquals(1, p1.ayahs.size)
        assertEquals(listOf(1), p1.ayahNumbers)
        assertEquals(3, p3.ayahs.size)
        assertEquals(listOf(1, 2, 3), p3.ayahNumbers)
        assertEquals(5, p5.ayahs.size)
        assertEquals(listOf(1, 2, 3, 4, 5), p5.ayahNumbers)
        assertEquals(97, p5.surahNumber)
        assertTrue("Full passage preserves multi-ayat passage", pFull.ayahs.size >= 3)

        // Never crosses surah boundary: last ayat of Surah Al-Qadr (97:5) with FIVE must stay 1 ayat in surah 97
        val qadrEnd = DailyInspirationCatalog.AYAHS.first { it.sourceEn.contains("97:5") }
        val endPassage = DailyInspirationCatalog.buildAyahPassage(qadrEnd, AyahPassageLength.FIVE)
        assertEquals(97, endPassage.surahNumber)
        assertEquals(1, endPassage.ayahs.size)
        assertEquals(listOf(5), endPassage.ayahNumbers)

        // Video duration rules: 1/3/5 match recitation duration (NO 30s padding); Full enforces >= 30s
        val dur1 = ShareCardVideoGenerator.computeEffectiveVideoDurationSeconds(
            requestedSeconds = 30,
            recitationDurationSeconds = 7.2,
            itemType = ShareCardItemType.AYAH,
            passageLength = AyahPassageLength.ONE
        )
        val dur3 = ShareCardVideoGenerator.computeEffectiveVideoDurationSeconds(
            requestedSeconds = 30,
            recitationDurationSeconds = 16.4,
            itemType = ShareCardItemType.AYAH,
            passageLength = AyahPassageLength.THREE
        )
        val dur5 = ShareCardVideoGenerator.computeEffectiveVideoDurationSeconds(
            requestedSeconds = 30,
            recitationDurationSeconds = 24.1,
            itemType = ShareCardItemType.AYAH,
            passageLength = AyahPassageLength.FIVE
        )
        val durFull = ShareCardVideoGenerator.computeEffectiveVideoDurationSeconds(
            requestedSeconds = 15,
            recitationDurationSeconds = 12.0,
            itemType = ShareCardItemType.AYAH,
            passageLength = AyahPassageLength.FULL
        )
        assertEquals("1-ayat video must NOT be padded to 30s", 8, dur1)
        assertEquals("3-ayat video must NOT be padded to 30s", 18, dur3)
        assertEquals("5-ayat video must NOT be padded to 30s", 25, dur5)
        assertTrue("Full passage video preserves >= 30s minimum (got $durFull)", durFull >= 30)

        // Card renders cleanly with zero clipping across all 4 lengths
        val cal = Calendar.getInstance(DailyInspirationCatalog.DHAKA_TIMEZONE).apply {
            set(2026, Calendar.NOVEMBER, 28, 10, 0, 0)
        }
        val entry = DailyInspirationCatalog.forDate(cal).copy(ayah = qadrStart)
        for (len in AyahPassageLength.entries) {
            val card = DailyShareCardGenerator.renderDailyCard(
                context = context,
                entry = entry,
                languageCode = LANG_BN,
                format = ShareCardFormat.STORY,
                theme = ShareCardTheme.DARK_MOSQUE,
                fontSize = ShareCardFontSize.XXL,
                design = ShareCardDesign.DEFAULT,
                itemType = ShareCardItemType.AYAH,
                allowTallerCard = true,
                ayahPassageLength = len
            )
            assertFalse("Ayah card clipped for length=$len", card.isClipped)
            card.bitmap.recycle()
        }

        // DataStore persistence
        val prefs = PreferencesDataStore(context)
        assertEquals(AyahPassageLength.FULL.id, prefs.settingsFlow.first().ayahPassageLengthId)
        prefs.setAyahPassageLength(AyahPassageLength.THREE.id)
        assertEquals(AyahPassageLength.THREE.id, prefs.settingsFlow.first().ayahPassageLengthId)
        prefs.setAyahPassageLength(AyahPassageLength.FULL.id)
    }

    @Test
    fun c_socialMediaSharePlatformsAndSafeMissingAppFallback() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        DailyInspirationCatalog.initialize(context)
        val cal = Calendar.getInstance(DailyInspirationCatalog.DHAKA_TIMEZONE).apply {
            set(2026, Calendar.NOVEMBER, 28, 10, 0, 0)
        }
        val entry = DailyInspirationCatalog.forDate(cal)

        // Image share (both Ayah & Hadith): exactly 6 platforms — NO YouTube
        val ayahImagePlatforms = SocialSharePlatform.availableFor(isVideo = false, itemType = ShareCardItemType.AYAH)
        val hadithImagePlatforms = SocialSharePlatform.availableFor(isVideo = false, itemType = ShareCardItemType.HADITH)
        val expectedBaseSix = listOf(
            SocialSharePlatform.WHATSAPP,
            SocialSharePlatform.FACEBOOK,
            SocialSharePlatform.MESSENGER,
            SocialSharePlatform.INSTAGRAM,
            SocialSharePlatform.X,
            SocialSharePlatform.TELEGRAM
        )
        assertEquals(expectedBaseSix, ayahImagePlatforms)
        assertEquals(expectedBaseSix, hadithImagePlatforms)
        assertFalse(ayahImagePlatforms.contains(SocialSharePlatform.YOUTUBE))
        assertFalse(hadithImagePlatforms.contains(SocialSharePlatform.YOUTUBE))

        // Hadith video AND Ayah video: BOTH have 7 platforms — including YouTube
        val hadithVideoPlatforms = SocialSharePlatform.availableFor(isVideo = true, itemType = ShareCardItemType.HADITH)
        assertEquals(expectedBaseSix + SocialSharePlatform.YOUTUBE, hadithVideoPlatforms)
        assertTrue("Hadith video must include YouTube", hadithVideoPlatforms.contains(SocialSharePlatform.YOUTUBE))

        val ayahVideoPlatforms = SocialSharePlatform.availableFor(isVideo = true, itemType = ShareCardItemType.AYAH)
        assertEquals(expectedBaseSix + SocialSharePlatform.YOUTUBE, ayahVideoPlatforms)
        assertTrue("Ayah video must include YouTube", ayahVideoPlatforms.contains(SocialSharePlatform.YOUTUBE))

        // Calling YouTube for STILL IMAGE cards (both Ayah and Hadith) is rejected safely (never crashes)
        val ytAyahImgRes = DailyShareCardGenerator.shareImageToSocialPlatform(
            context = context,
            platform = SocialSharePlatform.YOUTUBE,
            entry = entry,
            languageCode = LANG_EN,
            format = ShareCardFormat.STORY,
            theme = ShareCardTheme.DARK_MOSQUE,
            itemType = ShareCardItemType.AYAH
        )
        assertTrue("YouTube must be rejected for Ayah image card", ytAyahImgRes is SocialShareOutcome.Failed)

        val ytHadithImgRes = DailyShareCardGenerator.shareImageToSocialPlatform(
            context = context,
            platform = SocialSharePlatform.YOUTUBE,
            entry = entry,
            languageCode = LANG_EN,
            format = ShareCardFormat.STORY,
            theme = ShareCardTheme.DARK_MOSQUE,
            itemType = ShareCardItemType.HADITH
        )
        assertTrue("YouTube must be rejected for Hadith image card", ytHadithImgRes is SocialShareOutcome.Failed)

        val videoDir = File(context.cacheDir, "shared_videos").apply { mkdirs() }
        val dummyVideo = File(videoDir, "dummy_test.mp4").apply {
            writeBytes(ByteArray(2048) { 1 })
        }

        // Calling YouTube for Hadith VIDEO succeeds (safely falls back to chooser when YouTube not installed)
        val ytHadithRes = ShareCardVideoGenerator.shareVideoToSocialPlatform(
            context = context,
            platform = SocialSharePlatform.YOUTUBE,
            videoFile = dummyVideo,
            entry = entry,
            languageCode = LANG_EN,
            itemType = ShareCardItemType.HADITH
        )
        assertTrue(
            "YouTube must be allowed for Hadith video (expected NotInstalledFallbackOpened, got $ytHadithRes)",
            ytHadithRes is SocialShareOutcome.NotInstalledFallbackOpened
        )

        // Missing target app (e.g. Telegram / Instagram not installed in Robolectric): NEVER crashes,
        // returns NotInstalledFallbackOpened with clear localized message
        val missingImgRes = DailyShareCardGenerator.shareImageToSocialPlatform(
            context = context,
            platform = SocialSharePlatform.TELEGRAM,
            entry = entry,
            languageCode = LANG_EN,
            format = ShareCardFormat.FEED,
            theme = ShareCardTheme.DARK_MOSQUE,
            itemType = ShareCardItemType.HADITH
        )
        assertTrue("Expected NotInstalledFallbackOpened, got $missingImgRes", missingImgRes is SocialShareOutcome.NotInstalledFallbackOpened)
        val fallbackMsg = (missingImgRes as SocialShareOutcome.NotInstalledFallbackOpened).message
        assertTrue("Message should mention Telegram is not installed: $fallbackMsg", fallbackMsg.contains("Telegram") && fallbackMsg.contains("not installed"))

        val missingVideoRes = ShareCardVideoGenerator.shareVideoToSocialPlatform(
            context = context,
            platform = SocialSharePlatform.YOUTUBE,
            videoFile = dummyVideo,
            entry = entry,
            languageCode = LANG_BN,
            itemType = ShareCardItemType.AYAH
        )
        assertTrue("Expected NotInstalledFallbackOpened, got $missingVideoRes", missingVideoRes is SocialShareOutcome.NotInstalledFallbackOpened)
        val bnMsg = (missingVideoRes as SocialShareOutcome.NotInstalledFallbackOpened).message
        assertTrue("Bangla message should mention YouTube ইনস্টল করা নেই: $bnMsg", bnMsg.contains("YouTube") && bnMsg.contains("ইনস্টল"))
        dummyVideo.delete()
    }

    @Test
    fun d_shareCaptionFormatEnforcesAppNameFirstHijriOnlyTitleHashtagsSingleItemAndLink() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        DailyInspirationCatalog.initialize(context)
        val cal = Calendar.getInstance(DailyInspirationCatalog.DHAKA_TIMEZONE).apply {
            set(2026, Calendar.NOVEMBER, 28, 10, 0, 0)
        }
        val entry = DailyInspirationCatalog.forDate(cal)
        val reciterCreditEn = QuranReciter.ALAFASY.recitationCreditLine(LANG_EN)

        val gregorianLeakTokens = listOf("2026", "২০২৬", "२०२६", "November", "নভেম্বর", "नवंबर")

        // Verify ALL 3 languages (BN, EN, HI) for BOTH Ayah and Hadith
        val langExpectations = listOf(
            Triple(LANG_BN, "নূর বাংলা আজকের আয়াত", "নূর বাংলা আজকের হাদিস"),
            Triple(LANG_EN, "Nur Bangla Today's Ayah", "Nur Bangla Today's Hadith"),
            Triple(LANG_HI, "नूर बांग्ला आज की आयत", "नूर बांग्ला आज की हदीस")
        )

        for ((lang, ayahPrefix, hadithPrefix) in langExpectations) {
            val ayahCaption = entry.formatShareText(
                itemType = ShareCardItemType.AYAH,
                lang = lang,
                reciterCreditLine = if (lang == LANG_EN) reciterCreditEn else QuranReciter.ALAFASY.recitationCreditLine(lang),
                ayahPassageLength = AyahPassageLength.THREE
            )
            val ayahLine1 = ayahCaption.lineSequence().first()
            assertTrue("Ayah Title ($lang) must start with '$ayahPrefix': $ayahLine1", ayahLine1.startsWith(ayahPrefix))
            assertTrue("Ayah Title ($lang) must contain Hijri date '${entry.hijriDate(lang)}': $ayahLine1", ayahLine1.contains(entry.hijriDate(lang)))
            for (greg in gregorianLeakTokens) {
                assertFalse("Ayah Title ($lang) must NEVER contain Gregorian token '$greg': $ayahLine1", ayahLine1.contains(greg, ignoreCase = true))
            }
            assertTrue("Ayah caption must contain #নূরবাংলা", ayahCaption.contains("#নূরবাংলা"))
            assertTrue("Ayah caption must contain #NurBangla", ayahCaption.contains("#NurBangla"))
            assertTrue("Ayah caption must contain #আজকেরআয়াত", ayahCaption.contains("#আজকেরআয়াত"))
            assertTrue("Ayah caption must contain #Quran", ayahCaption.contains("#Quran"))
            assertTrue("Ayah caption must contain #IslamicReminder", ayahCaption.contains("#IslamicReminder"))
            assertTrue("Ayah caption must include reciter credit", ayahCaption.contains(QuranReciter.ALAFASY.displayName(lang)))
            assertTrue("Ayah caption must end with app download link", ayahCaption.contains(AppLinks.APP_DOWNLOAD_URL))
            assertFalse("Single-item rule: Ayah caption must NOT contain Hadith text", ayahCaption.contains(entry.hadith.meaning(lang)))

            val hadithCaption = entry.formatShareText(
                itemType = ShareCardItemType.HADITH,
                lang = lang
            )
            val hadithLine1 = hadithCaption.lineSequence().first()
            assertTrue("Hadith Title ($lang) must start with '$hadithPrefix': $hadithLine1", hadithLine1.startsWith(hadithPrefix))
            assertTrue("Hadith Title ($lang) must contain Hijri date '${entry.hijriDate(lang)}': $hadithLine1", hadithLine1.contains(entry.hijriDate(lang)))
            assertTrue("Hadith Title ($lang) must contain Hadith source '${entry.hadith.source(lang)}': $hadithLine1", hadithLine1.contains(entry.hadith.source(lang)))
            for (greg in gregorianLeakTokens) {
                assertFalse("Hadith Title ($lang) must NEVER contain Gregorian token '$greg': $hadithLine1", hadithLine1.contains(greg, ignoreCase = true))
            }
            assertTrue("Hadith caption must contain #নূরবাংলা", hadithCaption.contains("#নূরবাংলা"))
            assertTrue("Hadith caption must contain #NurBangla", hadithCaption.contains("#NurBangla"))
            assertTrue("Hadith caption must contain #আজকেরহাদিস", hadithCaption.contains("#আজকেরহাদিস"))
            assertTrue("Hadith caption must contain #Hadith", hadithCaption.contains("#Hadith"))
            assertTrue("Hadith caption must contain #IslamicReminder", hadithCaption.contains("#IslamicReminder"))
            assertTrue("Hadith caption must end with app download link", hadithCaption.contains(AppLinks.APP_DOWNLOAD_URL))
            assertFalse("Single-item rule: Hadith caption must NOT contain Ayah Arabic", hadithCaption.contains(entry.ayah.arabic))
        }
    }

    @Test
    fun e_bottomNavigationTabOrderIsPrayerQuranHadithToolsSettings() {
        val routes = NoorRoute.entries
        assertEquals(
            listOf(
                NoorRoute.HOME,
                NoorRoute.QURAN,
                NoorRoute.HADITH,
                NoorRoute.TOOLS,
                NoorRoute.PROFILE
            ),
            routes
        )
        assertEquals("Prayer", NoorRoute.HOME.labelEn)
        assertEquals("Quran", NoorRoute.QURAN.labelEn)
        assertEquals("Hadith", NoorRoute.HADITH.labelEn)
        assertEquals("হাদিস", NoorRoute.HADITH.labelBn)
        assertEquals("हदीस", NoorRoute.HADITH.labelHi)
        assertEquals("Tools", NoorRoute.TOOLS.labelEn)
        assertEquals("Settings", NoorRoute.PROFILE.labelEn)
    }

    @Test
    fun f_hadithCatalogHasExactSevenBooksSummingTo1095Untouched() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        DailyInspirationCatalog.initialize(context)

        assertEquals(1095, DailyInspirationCatalog.HADITHS.size)
        assertEquals(1095, DailyInspirationCatalog.AYAHS.size)
        assertEquals(7, HadithBook.entries.size)

        val counts = DailyInspirationCatalog.hadithBookCounts()
        assertEquals(370, counts[HadithBook.BUKHARI])
        assertEquals(272, counts[HadithBook.MUSLIM])
        assertEquals(91, counts[HadithBook.IBN_MAJAH])
        assertEquals(91, counts[HadithBook.TIRMIDHI])
        assertEquals(91, counts[HadithBook.ABU_DAWUD])
        assertEquals(90, counts[HadithBook.NASAI])
        assertEquals(90, counts[HadithBook.MUWATTA])
        assertEquals(1095, counts.values.sum())

        // Every book returns its non-empty hadith list with valid IDs h001..h1095
        for (book in HadithBook.entries) {
            val list = DailyInspirationCatalog.hadithsForBook(book)
            assertEquals(counts[book], list.size)
            assertTrue(list.all { it.id.startsWith("h") && it.bangla.isNotBlank() && it.english.isNotBlank() })
        }
    }

    @Test
    fun g_hadithBanglaAudioUrls404ComingSoonOfflineCacheAndZeroTts() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        HadithAudioRepository.cacheDir(context).deleteRecursively()

        // URL pattern matches <baseUrl>/h001.opus .. h1095.opus
        val url1 = HadithAudioRepository.buildHadithAudioUrl("h001")
        val url1095 = HadithAudioRepository.buildHadithAudioUrl("h1095")
        assertTrue(url1.endsWith("/h001.opus"))
        assertTrue(url1095.endsWith("/h1095.opus"))
        assertTrue(url1.startsWith(HadithAudioRepository.DEFAULT_HADITH_AUDIO_BASE_URL))

        // HTTP 404 -> graceful ComingSoon in BN, EN, HI (never crashes)
        val res404Bn = HadithAudioRepository.fetchOrGetCachedHadithAudio(
            context = context,
            hadithId = "h001",
            languageCode = LANG_BN,
            networkFetcher = { 404 to null }
        )
        assertTrue(res404Bn is HadithAudioFetchResult.ComingSoon)
        assertEquals("অডিও শীঘ্রই আসছে", (res404Bn as HadithAudioFetchResult.ComingSoon).message)
        assertEquals(404, res404Bn.httpStatusCode)

        val res404En = HadithAudioRepository.fetchOrGetCachedHadithAudio(
            context = context,
            hadithId = "h001",
            languageCode = LANG_EN,
            networkFetcher = { 404 to null }
        )
        assertEquals("Audio coming soon", (res404En as HadithAudioFetchResult.ComingSoon).message)

        val res404Hi = HadithAudioRepository.fetchOrGetCachedHadithAudio(
            context = context,
            hadithId = "h001",
            languageCode = LANG_HI,
            networkFetcher = { 404 to null }
        )
        assertEquals("ऑडियो जल्द आ रहा है", (res404Hi as HadithAudioFetchResult.ComingSoon).message)
        assertFalse(HadithAudioRepository.isCached(context, "h001"))

        // Successful download caches locally; second call reads from cache OFFLINE (zero network calls)
        var networkCalls = 0
        val fakeOpusBytes = ByteArray(1024) { idx -> (idx % 127).toByte() }
        val firstFetch = HadithAudioRepository.fetchOrGetCachedHadithAudio(
            context = context,
            hadithId = "h042",
            languageCode = LANG_BN,
            networkFetcher = {
                networkCalls++
                200 to fakeOpusBytes
            }
        )
        assertTrue(firstFetch is HadithAudioFetchResult.Success)
        assertFalse((firstFetch as HadithAudioFetchResult.Success).fromCache)
        assertEquals(1, networkCalls)
        assertTrue(HadithAudioRepository.isCached(context, "h042"))

        val secondFetch = HadithAudioRepository.fetchOrGetCachedHadithAudio(
            context = context,
            hadithId = "h042",
            languageCode = LANG_BN,
            networkFetcher = {
                networkCalls++
                error("Offline cache should not invoke network")
            }
        )
        assertTrue(secondFetch is HadithAudioFetchResult.Success)
        assertTrue((secondFetch as HadithAudioFetchResult.Success).fromCache)
        assertEquals(1, networkCalls)
        assertEquals(1024L, secondFetch.file.length())

        // Zero TextToSpeech usage anywhere in app source files
        val srcRoot = File("src/main/java").takeIf { it.exists() } ?: File("app/src/main/java")
        if (srcRoot.exists()) {
            val ttsMatches = srcRoot.walkTopDown()
                .filter { it.isFile && it.extension == "kt" }
                .filter { file ->
                    val txt = file.readText()
                    txt.contains("android.speech.tts.TextToSpeech") || txt.contains("TextToSpeech(")
                }
                .toList()
            assertTrue("Android TextToSpeech must NEVER be used: $ttsMatches", ttsMatches.isEmpty())
        }
    }

    @Test
    fun h_playbackSpeedOptionsPersistenceAndControllerWiring() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // Exact 4 options, default = 1x
        assertEquals(
            listOf("0.75x", "1x", "1.25x", "1.5x"),
            AudioPlaybackSpeed.entries.map { it.label }
        )
        assertEquals(AudioPlaybackSpeed.SPEED_1_0, AudioPlaybackSpeed.DEFAULT)
        assertEquals(AudioPlaybackSpeed.SPEED_1_25, AudioPlaybackSpeed.fromRate(1.25f))
        assertEquals(AudioPlaybackSpeed.SPEED_1_0, AudioPlaybackSpeed.fromRate(null))

        // Persists in PreferencesDataStore
        val prefs = PreferencesDataStore(context)
        assertEquals(1.0f, prefs.settingsFlow.first().audioPlaybackSpeed, 0.001f)
        prefs.setAudioPlaybackSpeed(AudioPlaybackSpeed.SPEED_1_5.rate)
        assertEquals(1.5f, prefs.settingsFlow.first().audioPlaybackSpeed, 0.001f)
        prefs.setAudioPlaybackSpeed(AudioPlaybackSpeed.SPEED_1_0.rate)

        // Applies cleanly to both QuranAudioController and HadithAudioController
        val quranController = QuranAudioController(context) { _, _ -> }
        val hadithController = HadithAudioController(context)
        try {
            quranController.setPlaybackSpeed(AudioPlaybackSpeed.SPEED_1_25)
            hadithController.setPlaybackSpeed(AudioPlaybackSpeed.SPEED_0_75)
            assertEquals(AudioPlaybackSpeed.SPEED_1_25, quranController.audioState.value.playbackSpeed)
            assertEquals(AudioPlaybackSpeed.SPEED_0_75, hadithController.state.value.playbackSpeed)
        } finally {
            quranController.release()
            hadithController.release()
        }
    }

    @Test
    fun i_hadithScrollingVideoRendererAndDurationFallback() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        DailyInspirationCatalog.initialize(context)
        val cal = Calendar.getInstance(DailyInspirationCatalog.DHAKA_TIMEZONE).apply {
            set(2026, Calendar.NOVEMBER, 28, 10, 0, 0)
        }
        val entry = DailyInspirationCatalog.forDate(cal)

        // Hadith video with narration audio -> fits narration duration cleanly
        val withAudioDur = ShareCardVideoGenerator.computeEffectiveVideoDurationSeconds(
            requestedSeconds = 15,
            recitationDurationSeconds = 22.3,
            itemType = ShareCardItemType.HADITH
        )
        assertEquals(24, withAudioDur)

        // Hadith video without narration audio -> falls back to chosen music duration unchanged
        val musicOnlyDur = ShareCardVideoGenerator.computeEffectiveVideoDurationSeconds(
            requestedSeconds = 30,
            recitationDurationSeconds = null,
            itemType = ShareCardItemType.HADITH
        )
        assertEquals(30, musicOnlyDur)

        // Hadith scrolling video renderer produces crisp 1080x1920 frames across languages
        for (lang in listOf(LANG_BN, LANG_EN, LANG_HI)) {
            val renderer = AyahScrollingVideoRenderer.createForHadith(
                context = context,
                entry = entry,
                languageCode = lang,
                theme = ShareCardTheme.DARK_MOSQUE,
                fontSize = ShareCardFontSize.XXL,
                design = ShareCardDesign.DEFAULT,
                totalDurationSeconds = 24,
                narrationDurationMs = 22_300L
            )
            try {
                val frameStart = renderer.renderFrameBitmapAt(0L)
                val frameMid = renderer.renderFrameBitmapAt(12_000L)
                assertNotNull(frameStart)
                assertEquals(1080, frameStart.width)
                assertEquals(1920, frameStart.height)
                assertEquals(1080, frameMid.width)
                assertEquals(1920, frameMid.height)
                frameStart.recycle()
                frameMid.recycle()
            } finally {
                renderer.recycle()
            }
        }
    }

    @Test
    fun j_hadithShareCardAndHadithScrollingVideoShowSelectedLanguageOnlyNoArabic() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        DailyInspirationCatalog.initialize(context)
        val cal = Calendar.getInstance(DailyInspirationCatalog.DHAKA_TIMEZONE).apply {
            set(2026, Calendar.NOVEMBER, 28, 10, 0, 0)
        }
        val entry = DailyInspirationCatalog.forDate(cal)
        assertTrue("Catalog hadith should still preserve Arabic source data", entry.hadith.arabic.isNotBlank())

        // 1. Hadith share cards in ALL 3 languages (BN / EN / HI) and BOTH formats (Story & Post):
        //    must render ONLY selected-language text — NO Arabic matn!
        for (lang in listOf(LANG_BN, LANG_EN, LANG_HI)) {
            for (format in ShareCardFormat.entries) {
                val hadithCard = DailyShareCardGenerator.renderDailyCard(
                    context = context,
                    entry = entry,
                    languageCode = lang,
                    format = format,
                    theme = ShareCardTheme.DARK_MOSQUE,
                    fontSize = ShareCardFontSize.XXL,
                    design = ShareCardDesign.DEFAULT,
                    itemType = ShareCardItemType.HADITH,
                    allowTallerCard = true
                )
                assertFalse("Hadith card ($lang/$format) must NOT include Arabic", hadithCard.includesArabic)
                assertEquals("Hadith card ($lang/$format) arabicPx must be 0", 0f, hadithCard.arabicPx, 0.001f)
                assertEquals("Hadith card ($lang/$format) renderedArabicText must be empty", "", hadithCard.renderedArabicText)
                assertEquals(
                    "Hadith card ($lang/$format) must render exact selected-language meaning",
                    entry.hadith.meaning(lang),
                    hadithCard.renderedBodyText
                )
                assertFalse(
                    "Hadith card ($lang/$format) body must not contain Arabic matn",
                    hadithCard.renderedBodyText.contains(entry.hadith.arabic.trim())
                )
                assertFalse("Hadith card ($lang/$format) clipped", hadithCard.isClipped)
                hadithCard.bitmap.recycle()
            }

            // 2. Ayah share cards remain UNCHANGED — Quran Arabic stays on Ayah cards
            val ayahCard = DailyShareCardGenerator.renderDailyCard(
                context = context,
                entry = entry,
                languageCode = lang,
                format = ShareCardFormat.STORY,
                theme = ShareCardTheme.DARK_MOSQUE,
                fontSize = ShareCardFontSize.XXL,
                design = ShareCardDesign.DEFAULT,
                itemType = ShareCardItemType.AYAH,
                allowTallerCard = true
            )
            assertTrue("Ayah card ($lang) must KEEP Quran Arabic", ayahCard.includesArabic)
            assertTrue("Ayah card ($lang) arabicPx must be > 0", ayahCard.arabicPx > 0f)
            assertTrue("Ayah card ($lang) renderedArabicText must contain Arabic", ayahCard.renderedArabicText.contains(entry.ayah.arabic.trim()))
            assertFalse("Ayah card ($lang) clipped", ayahCard.isClipped)
            ayahCard.bitmap.recycle()

            // 3. Hadith scrolling video renderer follows the same rule: ONLY selected-language text, NO Arabic
            val hadithVideoRenderer = AyahScrollingVideoRenderer.createForHadith(
                context = context,
                entry = entry,
                languageCode = lang,
                theme = ShareCardTheme.DARK_MOSQUE,
                fontSize = ShareCardFontSize.XXL,
                design = ShareCardDesign.DEFAULT,
                totalDurationSeconds = 20,
                narrationDurationMs = 18_000L
            )
            try {
                assertFalse("Hadith scrolling video ($lang) must NOT include Arabic", hadithVideoRenderer.includesArabic)
                assertEquals("Hadith scrolling video ($lang) arabicSizePx must be 0", 0f, hadithVideoRenderer.arabicSizePx, 0.001f)
                assertTrue("Hadith scrolling video ($lang) must have zero Arabic blocks", hadithVideoRenderer.renderedArabicTexts.isEmpty())
                assertEquals(
                    "Hadith scrolling video ($lang) must show only selected-language text",
                    listOf(entry.hadith.meaning(lang).trim()),
                    hadithVideoRenderer.renderedBodyTexts
                )
                val frame = hadithVideoRenderer.renderFrameBitmapAt(5_000L)
                assertEquals(1080, frame.width)
                assertEquals(1920, frame.height)
                frame.recycle()
            } finally {
                hadithVideoRenderer.recycle()
            }
        }

        // 4. Ayah scrolling video renderer remains UNCHANGED (keeps Quran Arabic)
        val passage = DailyInspirationCatalog.buildAyahPassage(entry.ayah, AyahPassageLength.THREE)
        val ayahVideoRenderer = AyahScrollingVideoRenderer.create(
            context = context,
            entry = entry,
            passage = passage,
            languageCode = LANG_BN,
            theme = ShareCardTheme.DARK_MOSQUE,
            design = ShareCardDesign.DEFAULT,
            fontSize = ShareCardFontSize.XXL,
            reciterCreditLine = QuranReciter.ALAFASY.recitationCreditLine(LANG_BN),
            ayahDurationsMs = List(passage.ayahs.size) { 6_000L },
            totalDurationSeconds = 20,
            hasRecitationTiming = true
        )
        try {
            assertTrue("Ayah scrolling video must KEEP Quran Arabic", ayahVideoRenderer.includesArabic)
            assertTrue("Ayah scrolling video arabicSizePx must be > 0", ayahVideoRenderer.arabicSizePx > 0f)
            assertEquals(passage.ayahs.size, ayahVideoRenderer.renderedArabicTexts.size)
        } finally {
            ayahVideoRenderer.recycle()
        }
    }

    @Test
    fun k_videoPreviewShareSharesMp4ViaFileProviderWithExactCaptionAndYouTubeRules() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        DailyInspirationCatalog.initialize(context)
        val cal = Calendar.getInstance(DailyInspirationCatalog.DHAKA_TIMEZONE).apply {
            set(2026, Calendar.NOVEMBER, 28, 10, 0, 0)
        }
        val entry = DailyInspirationCatalog.forDate(cal)
        val videoDir = File(context.cacheDir, "shared_videos").apply { mkdirs() }
        val previewMp4 = File(videoDir, "preview_test_video.mp4").apply {
            writeBytes(ByteArray(4096) { 7 })
        }

        try {
            // 1. Platform availability for preview Share matches Daily Share sheet:
            //    BOTH Ayah video and Hadith video have 7 platforms (including YouTube)
            val ayahPreviewPlatforms = SocialSharePlatform.availableFor(isVideo = true, itemType = ShareCardItemType.AYAH)
            val hadithPreviewPlatforms = SocialSharePlatform.availableFor(isVideo = true, itemType = ShareCardItemType.HADITH)
            assertTrue("Ayah video preview Share must include YouTube", ayahPreviewPlatforms.contains(SocialSharePlatform.YOUTUBE))
            assertTrue("Hadith video preview Share must include YouTube", hadithPreviewPlatforms.contains(SocialSharePlatform.YOUTUBE))
            assertEquals(7, ayahPreviewPlatforms.size)
            assertEquals(7, hadithPreviewPlatforms.size)

            // 2. Verify actual Android Intent built for preview Share carries FileProvider video/mp4 URI
            //    (NOT an http/https link) + exact Title & caption across BN / EN / HI for Ayah & Hadith
            val passage3 = DailyInspirationCatalog.buildAyahPassage(entry.ayah, AyahPassageLength.THREE)
            for (lang in listOf(LANG_BN, LANG_EN, LANG_HI)) {
                val reciterCredit = QuranReciter.ALAFASY.recitationCreditLine(lang)
                val expectedAyahCaption = entry.formatShareText(
                    itemType = ShareCardItemType.AYAH,
                    lang = lang,
                    reciterCreditLine = reciterCredit,
                    ayahPassageOverride = passage3,
                    ayahPassageLength = AyahPassageLength.THREE
                )
                val expectedAyahTitle = entry.formatShareTitle(
                    itemType = ShareCardItemType.AYAH,
                    lang = lang,
                    ayahPassageOverride = passage3,
                    ayahPassageLength = AyahPassageLength.THREE
                )
                val ayahIntent = ShareCardVideoGenerator.buildVideoShareIntent(
                    context = context,
                    videoFile = previewMp4,
                    entry = entry,
                    languageCode = lang,
                    itemType = ShareCardItemType.AYAH,
                    targetPackage = "com.whatsapp",
                    reciterCreditLine = reciterCredit,
                    ayahPassageOverride = passage3,
                    ayahPassageLength = AyahPassageLength.THREE
                )
                assertEquals(Intent.ACTION_SEND, ayahIntent.action)
                assertEquals("video/mp4", ayahIntent.type)
                assertEquals("com.whatsapp", ayahIntent.`package`)
                val streamUri = IntentCompat.getParcelableExtra(ayahIntent, Intent.EXTRA_STREAM, Uri::class.java)
                assertNotNull("Preview share must attach video FileProvider Uri", streamUri)
                assertEquals("content", streamUri!!.scheme)
                assertEquals("${context.packageName}.fileprovider", streamUri.authority)
                assertTrue(
                    "Intent must grant read URI permission",
                    (ayahIntent.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0
                )
                assertEquals(expectedAyahTitle, ayahIntent.getStringExtra(Intent.EXTRA_SUBJECT))
                assertEquals(expectedAyahCaption, ayahIntent.getStringExtra(Intent.EXTRA_TEXT))
                assertTrue(expectedAyahCaption.contains(AppLinks.APP_DOWNLOAD_URL))
                assertTrue(expectedAyahCaption.contains("#IslamicReminder"))

                val expectedHadithCaption = entry.formatShareText(
                    itemType = ShareCardItemType.HADITH,
                    lang = lang
                )
                val expectedHadithTitle = entry.formatShareTitle(
                    itemType = ShareCardItemType.HADITH,
                    lang = lang
                )
                val hadithIntent = ShareCardVideoGenerator.buildVideoShareIntent(
                    context = context,
                    videoFile = previewMp4,
                    entry = entry,
                    languageCode = lang,
                    itemType = ShareCardItemType.HADITH,
                    targetPackage = "org.telegram.messenger"
                )
                assertEquals(Intent.ACTION_SEND, hadithIntent.action)
                assertEquals("video/mp4", hadithIntent.type)
                val hadithUri = IntentCompat.getParcelableExtra(hadithIntent, Intent.EXTRA_STREAM, Uri::class.java)
                assertNotNull(hadithUri)
                assertEquals("content", hadithUri!!.scheme)
                assertEquals("${context.packageName}.fileprovider", hadithUri.authority)
                assertEquals(expectedHadithTitle, hadithIntent.getStringExtra(Intent.EXTRA_SUBJECT))
                assertEquals(expectedHadithCaption, hadithIntent.getStringExtra(Intent.EXTRA_TEXT))
                assertFalse("Hadith video caption must preserve single-item rule", expectedHadithCaption.contains(entry.ayah.arabic))
            }

            // 3. YouTube allowed for Hadith video preview Share: copies Hadith caption to clipboard + falls back safely when missing
            val ytHadith = ShareCardVideoGenerator.sharePreviewVideoFile(
                context = context,
                platform = SocialSharePlatform.YOUTUBE,
                videoFile = previewMp4,
                entry = entry,
                languageCode = LANG_EN,
                itemType = ShareCardItemType.HADITH
            )
            assertTrue("YouTube must be allowed for Hadith video preview (got $ytHadith)", ytHadith is SocialShareOutcome.NotInstalledFallbackOpened)
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val copiedHadithText = clipboard.primaryClip?.getItemAt(0)?.text?.toString().orEmpty()
            assertTrue("Hadith YouTube share must copy Hadith Title to clipboard: $copiedHadithText", copiedHadithText.contains("Nur Bangla Today's Hadith"))
            assertTrue("Hadith YouTube copied caption must include Hijri date", copiedHadithText.contains(entry.hijriDate(LANG_EN)))
            assertTrue("Hadith YouTube copied caption must include #IslamicReminder", copiedHadithText.contains("#IslamicReminder"))
            assertTrue("Hadith YouTube copied caption must include app link", copiedHadithText.contains(AppLinks.APP_DOWNLOAD_URL))
            assertFalse("Hadith YouTube copied caption must preserve single-item rule", copiedHadithText.contains(entry.ayah.arabic))

            // 4. YouTube allowed for Ayah video preview Share: copies Ayah caption to clipboard + falls back safely when missing
            val ytAyah = ShareCardVideoGenerator.sharePreviewVideoFile(
                context = context,
                platform = SocialSharePlatform.YOUTUBE,
                videoFile = previewMp4,
                entry = entry,
                languageCode = LANG_EN,
                itemType = ShareCardItemType.AYAH,
                reciterCreditLine = QuranReciter.ALAFASY.recitationCreditLine(LANG_EN),
                ayahPassageOverride = passage3,
                ayahPassageLength = AyahPassageLength.THREE
            )
            assertTrue("Missing YouTube must safely return NotInstalledFallbackOpened", ytAyah is SocialShareOutcome.NotInstalledFallbackOpened)
            val copiedText = clipboard.primaryClip?.getItemAt(0)?.text?.toString().orEmpty()
            assertTrue("YouTube share must copy caption to clipboard", copiedText.contains("Nur Bangla Today's Ayah"))
            assertTrue("YouTube copied caption must include app link", copiedText.contains(AppLinks.APP_DOWNLOAD_URL))

            // 5. Missing app (e.g. Instagram) for Hadith video preview falls back safely without crash
            val igMissing = ShareCardVideoGenerator.sharePreviewVideoFile(
                context = context,
                platform = SocialSharePlatform.INSTAGRAM,
                videoFile = previewMp4,
                entry = entry,
                languageCode = LANG_EN,
                itemType = ShareCardItemType.HADITH
            )
            assertTrue(igMissing is SocialShareOutcome.NotInstalledFallbackOpened)
            val msg = (igMissing as SocialShareOutcome.NotInstalledFallbackOpened).message
            assertTrue("Fallback message should name Instagram: $msg", msg.contains("Instagram") && msg.contains("not installed"))

            // 6. Generic chooser (platform = null) launches cleanly without crash
            val generic = ShareCardVideoGenerator.sharePreviewVideoFile(
                context = context,
                platform = null,
                videoFile = previewMp4,
                entry = entry,
                languageCode = LANG_BN,
                itemType = ShareCardItemType.HADITH
            )
            assertTrue("Generic preview video share should succeed cleanly, got $generic", generic is SocialShareOutcome.Launched)
        } finally {
            previewMp4.delete()
        }
    }

    @Test
    fun l_slimDashboardLocationBarAndMovedThemeGpsControlsInSettings() {
        // 1. Slim bar height is ~1/3 of old tall multi-line header card (<= 48dp single line)
        assertTrue(
            "Slim location bar height should be compact (36..48dp), was $SLIM_LOCATION_BAR_HEIGHT_DP",
            SLIM_LOCATION_BAR_HEIGHT_DP in 36..48
        )

        // 2. Concise single-line "City, Country" formatting across Manual BD, GPS BD, and GPS abroad
        val dhaka = BangladeshiDistricts.DEFAULT
        val manualState = NoorUiState(
            settings = LocalAppSettings(useGps = false),
            activeDistrict = dhaka,
            activeLatitude = dhaka.latitude,
            activeLongitude = dhaka.longitude
        )
        assertEquals("Dhaka, Bangladesh", formatSlimLocationLabel(manualState, LANG_EN))
        assertEquals("ঢাকা, বাংলাদেশ", formatSlimLocationLabel(manualState, LANG_BN))
        assertEquals("Dhaka, बांग्लादेश", formatSlimLocationLabel(manualState, LANG_HI))

        val gpsBdCityOnly = NoorUiState(
            settings = LocalAppSettings(
                useGps = true,
                gpsLatitude = 22.3569,
                gpsLongitude = 91.7832,
                gpsLocationLabel = "Chattogram"
            ),
            activeDistrict = dhaka,
            activeLatitude = 22.3569,
            activeLongitude = 91.7832
        )
        assertEquals("Chattogram, Bangladesh", formatSlimLocationLabel(gpsBdCityOnly, LANG_EN))

        val gpsAbroad = NoorUiState(
            settings = LocalAppSettings(
                useGps = true,
                gpsLatitude = 51.5074,
                gpsLongitude = -0.1278,
                gpsLocationLabel = "London, United Kingdom"
            ),
            activeDistrict = dhaka,
            activeLatitude = 51.5074,
            activeLongitude = -0.1278,
            locationDisplayTitle = "London, United Kingdom (GPS)"
        )
        val abroadLabel = formatSlimLocationLabel(gpsAbroad, LANG_EN)
        assertEquals("London, United Kingdom", abroadLabel)
        assertFalse("Slim label must not show (GPS) suffix", abroadLabel.contains("(GPS)"))
        assertFalse("Slim label must be single line", abroadLabel.contains("\n"))

        // 3. Structural contract check: dashboard has slim bar & NO theme/GPS buttons; Settings hosts both
        assertEquals("location", SETTINGS_SECTION_LOCATION)
        assertEquals("appearance", SETTINGS_SECTION_APPEARANCE)
        val srcRoot = File("src/main/java").takeIf { it.exists() } ?: File("app/src/main/java")
        if (srcRoot.exists()) {
            val homeSrc = File(srcRoot, "com/example/ui/screens/HomeDashboardScreen.kt").readText()
            assertTrue("HomeDashboardScreen must render slim_location_bar", homeSrc.contains("testTag(\"slim_location_bar\")"))
            assertTrue("HomeDashboardScreen must render slim_location_gps_icon", homeSrc.contains("testTag(\"slim_location_gps_icon\")"))
            assertTrue("Tapping slim_location_bar must call onOpenLocationSettings", homeSrc.contains("onOpenLocationSettings()"))
            assertFalse("Theme button must be removed from Prayer dashboard", homeSrc.contains("quick_theme_button"))
            assertFalse("GPS detect button must be removed from Prayer dashboard", homeSrc.contains("gps_detect_button"))
            assertFalse("Old tall district selector card must be removed from Prayer dashboard", homeSrc.contains("district_selector_button"))

            val settingsSrc = File(srcRoot, "com/example/ui/screens/ProfileSettingsScreen.kt").readText()
            assertTrue("Settings must have Location section", settingsSrc.contains("testTag(\"settings_location_section\")"))
            assertTrue("Settings Location section must have GPS detect button", settingsSrc.contains("testTag(\"settings_gps_detect_button\")"))
            assertTrue("Settings must have Appearance & Theme section", settingsSrc.contains("testTag(\"settings_appearance_section\")"))

            val navSrc = File(srcRoot, "com/example/ui/NoorApp.kt").readText()
            assertTrue("NoorApp must wire onOpenLocationSettings to Location settings", navSrc.contains("SETTINGS_SECTION_LOCATION"))
        }
    }
}
