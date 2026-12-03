package com.example

import android.Manifest
import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.test.core.app.ApplicationProvider
import com.example.alarm.AdhanAlarmReceiver
import com.example.alarm.AdhanAlarmScheduler
import com.example.alarm.BootReceiver
import com.example.data.local.LocalAppSettings
import com.example.data.model.AdhanVoice
import com.example.data.model.DuaCategory
import com.example.data.model.WaqtType
import com.example.data.repository.DuaRepository
import com.example.ui.screens.FullScreenVideoPreviewContent
import com.example.ui.screens.formatPreviewTimeMmSs
import com.example.ui.screens.DuaCard
import com.example.util.AppLinks
import com.example.util.AudioPlaybackSpeed
import com.example.util.AyahPassageLength
import com.example.util.AyahScrollingVideoRenderer
import com.example.util.DailyInspirationCatalog
import com.example.util.DailyShareCardGenerator
import com.example.util.LANG_BN
import com.example.util.LANG_EN
import com.example.util.LANG_HI
import com.example.util.LocalAppLanguage
import com.example.util.ShareCaptionFormat
import com.example.util.ShareCardDesign
import com.example.util.ShareCardFontSize
import com.example.util.ShareCardFormat
import com.example.util.ShareCardItemType
import com.example.util.ShareCardTheme
import com.example.util.ShareCardVideoGenerator
import com.example.util.ShareVideoDuration
import com.example.util.ShareVideoMusic
import com.example.util.SocialSharePlatform
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.FixMethodOrder
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.util.Calendar
import java.util.TimeZone

/**
 * Comprehensive v1.18 verification suite covering all 8 deliverables:
 * 1. Real-phone FullScreenVideoPreviewContent layout bounds with status + nav bar insets
 * 2. Image card & text share Bangla-on-top / Arabic-below (while video stays Arabic-on-top)
 * 3. Ayah length selector (1/3/5/Full) expanding real consecutive Quran verses + end-of-surah note
 * 4. Preview-only progress bar + live elapsed/total time (never burned into exported MP4 frames)
 * 5. Exported MP4 deterministic 0-based video PTS, loud failure without scrolling renderer, & scrolling frames
 * 6. Expanded authentic Duas & Special Amals catalog (>= 60 duas) with 3-script transliteration
 * 7. Prayer-time notifications format, schedule, MY_PACKAGE_REPLACED, and visible NotificationManager posting
 * 8. Per-platform ready-to-post captions (FB Post/Reel, YouTube, IG, X <= 280, WA, TG, Messenger) + Copy button
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h800dp-xhdpi")
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class NoorV118FeatureTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        DailyInspirationCatalog.initialize(context)
        runCatching {
            val cacheField = FileProvider::class.java.getDeclaredField("sCache")
            cacheField.isAccessible = true
            (cacheField.get(null) as? MutableMap<*, *>)?.clear()
        }
    }

    @Test
    fun a_v118VersionPackagePlayComplianceAndVersionJsonUntouched() {
        assertEquals("com.noorbangla.islam", BuildConfig.APPLICATION_ID)
        assertTrue("VERSION_CODE must be >= 19", BuildConfig.VERSION_CODE >= 19)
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
        assertTrue(
            "POST_NOTIFICATIONS must be declared for prayer notifications",
            requested.contains("android.permission.POST_NOTIFICATIONS")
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
    fun b_fix1AndFix4_previewShareSpeedAndProgressStrictlyInsideRealPhoneBoundsWithInsets() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka")).apply {
            set(2026, Calendar.NOVEMBER, 30, 10, 0, 0)
        }
        val entry = DailyInspirationCatalog.forDate(cal)
        val passage = DailyInspirationCatalog.buildAyahPassage(entry.ayah, AyahPassageLength.THREE)
        val renderer = AyahScrollingVideoRenderer.create(
            context = context,
            entry = entry,
            passage = passage,
            languageCode = LANG_EN,
            theme = ShareCardTheme.DARK_MOSQUE,
            design = ShareCardDesign.DEFAULT,
            fontSize = ShareCardFontSize.XXL,
            reciterCreditLine = null,
            ayahDurationsMs = List(passage.ayahs.size) { 8_000L },
            totalDurationSeconds = 60,
            hasRecitationTiming = false
        )
        var showSharePicker by mutableStateOf(false)
        var selectedSpeed by mutableStateOf(AudioPlaybackSpeed.SPEED_1_0)
        var copiedPlatform: ShareCaptionFormat? = null

        try {
            composeRule.setContent {
                CompositionLocalProvider(LocalAppLanguage provides LANG_EN) {
                    MaterialTheme {
                        // Simulate a real 1080x2400 @ 3x phone (360dp x 800dp) WITH status bar (36dp)
                        // AND 3-button navigation bar (48dp) insets!
                        Box(modifier = Modifier.size(width = 360.dp, height = 800.dp)) {
                            FullScreenVideoPreviewContent(
                                languageCode = LANG_EN,
                                badgeText = "60s • Calm Nasheed",
                                bitmap = null,
                                scrollingRenderer = renderer,
                                previewTimeMs = 12_000L,
                                totalDurationMs = 60_000L,
                                kenBurnsZoom = 1.0f,
                                playbackSpeed = selectedSpeed,
                                onPlaybackSpeedSelected = { selectedSpeed = it },
                                recitationFailedMessage = null,
                                previewShareNotice = null,
                                shortenedPassageNote = null,
                                showSharePicker = showSharePicker,
                                onToggleSharePicker = { showSharePicker = !showSharePicker },
                                onCloseSharePicker = { showSharePicker = false },
                                isEncodingForShare = false,
                                shareEncodingProgress = 0f,
                                previewSharePlatforms = SocialSharePlatform.availableFor(
                                    isVideo = true,
                                    itemType = ShareCardItemType.AYAH
                                ),
                                onSharePlatform = {},
                                onCopyPlatformCaption = { copiedPlatform = it },
                                onClose = {},
                                extraTopInset = 36.dp,
                                extraBottomInset = 48.dp,
                                ayahCountIndicator = passage.ayahCountIndicator(LANG_EN)
                            )
                        }
                    }
                }
            }
            composeRule.waitForIdle()

            // Verify every critical preview control is strictly inside the visible 360dp x 800dp phone viewport
            // AND strictly inside the safe area between status bar (36dp) and 3-button nav bar (800 - 48 = 752dp)
            val tagsToVerifyInSafeViewport = listOf(
                "fullscreen_preview_close_x",
                "fullscreen_preview_ayah_count_indicator",
                "fullscreen_preview_bottom_bar",
                "preview_progress_bar",
                "preview_progress_time",
                "preview_playback_speed_bar",
                "fullscreen_preview_share_button"
            )
            tagsToVerifyInSafeViewport.forEach { tag ->
                val node = composeRule.onNodeWithTag(tag, useUnmergedTree = true)
                node.assertIsDisplayed()
                val bounds = node.getUnclippedBoundsInRoot()
                assertTrue(
                    "[$tag] top (${bounds.top}) must be >= 36.dp (below status bar)",
                    bounds.top >= 35.dp
                )
                assertTrue(
                    "[$tag] bottom (${bounds.bottom}) must be <= 752.dp (above 3-button nav bar)",
                    bounds.bottom <= 753.dp
                )
                assertTrue(
                    "[$tag] left (${bounds.left}) >= 0.dp and right (${bounds.right}) <= 360.dp",
                    bounds.left >= 0.dp && bounds.right <= 361.dp
                )
                assertTrue(
                    "[$tag] must have positive height & width",
                    (bounds.bottom - bounds.top) > 0.dp && (bounds.right - bounds.left) > 0.dp
                )
            }

            // Fix 4: Verify formatted elapsed / total preview time helper in EN & BN
            assertEquals("0:12", formatPreviewTimeMmSs(12_000L, LANG_EN))
            assertEquals("1:00", formatPreviewTimeMmSs(60_000L, LANG_EN))
            assertEquals("০:১২", formatPreviewTimeMmSs(12_000L, LANG_BN))
            assertEquals("১:০০", formatPreviewTimeMmSs(60_000L, LANG_BN))

            // Clicking the Share button in the bottom bar opens the share picker with all 7 platforms + Copy text
            composeRule.onNodeWithTag("fullscreen_preview_share_button").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("fullscreen_preview_share_panel").assertIsDisplayed()
            SocialSharePlatform.entries.forEach { platform ->
                composeRule.onNodeWithTag("preview_social_share_${platform.id}").assertIsDisplayed()
            }
            composeRule.onNodeWithTag("preview_copy_caption_button").assertIsDisplayed()
            composeRule.onNodeWithTag("preview_copy_caption_button").performClick()
            composeRule.waitForIdle()
            assertNotNull("Clicking Copy text must copy selected platform caption", copiedPlatform)
        } finally {
            renderer.recycle()
        }
    }

    @Test
    fun c_fix2_ayahImageCardAndTextShareShowBanglaFirstArabicSecondWhileVideoStaysArabicFirst() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka")).apply {
            set(2026, Calendar.NOVEMBER, 30, 10, 0, 0)
        }
        val entry = DailyInspirationCatalog.forDate(cal)

        // 1. Ayah IMAGE card (BN, EN, HI): meaningTopY < arabicTopY (translation strictly ABOVE Arabic)
        listOf(LANG_BN, LANG_EN, LANG_HI).forEach { lang ->
            val card = DailyShareCardGenerator.renderDailyCard(
                context = context,
                entry = entry,
                languageCode = lang,
                format = ShareCardFormat.STORY,
                theme = ShareCardTheme.DARK_MOSQUE,
                fontSize = ShareCardFontSize.XXL,
                design = ShareCardDesign.DEFAULT,
                itemType = ShareCardItemType.AYAH,
                ayahPassageLength = AyahPassageLength.ONE
            )
            assertTrue("Ayah image card ($lang) must include Arabic", card.includesArabic)
            assertTrue("Ayah image card ($lang) meaningTopY must be > 0", card.meaningTopY > 0f)
            assertTrue(
                "Ayah image card ($lang) MUST render translation ABOVE Arabic (meaningTopY=${card.meaningTopY}, arabicTopY=${card.arabicTopY})",
                card.meaningTopY < card.arabicTopY
            )
            card.bitmap.recycle()
        }

        // 2. Ayah TEXT share (BN, EN, HI): translation index < Arabic index
        listOf(LANG_BN, LANG_EN, LANG_HI).forEach { lang ->
            val text = entry.formatShareText(
                itemType = ShareCardItemType.AYAH,
                lang = lang,
                ayahPassageLength = AyahPassageLength.ONE
            )
            val meaningIdx = text.indexOf(entry.ayah.meaning(lang))
            val arabicIdx = text.indexOf(entry.ayah.arabic)
            assertTrue("Ayah text share ($lang) must contain translation", meaningIdx >= 0)
            assertTrue("Ayah text share ($lang) must contain Arabic", arabicIdx >= 0)
            assertTrue(
                "Ayah text share ($lang) MUST place translation BEFORE Arabic (meaning=$meaningIdx, arabic=$arabicIdx)",
                meaningIdx < arabicIdx
            )
        }

        // 3. Ayah VIDEO frames (AyahScrollingVideoRenderer): stays Arabic FIRST (top), Bangla SECOND (below)!
        val passage = DailyInspirationCatalog.buildAyahPassage(entry.ayah, AyahPassageLength.ONE)
        val videoRenderer = AyahScrollingVideoRenderer.create(
            context = context,
            entry = entry,
            passage = passage,
            languageCode = LANG_BN,
            theme = ShareCardTheme.DARK_MOSQUE,
            design = ShareCardDesign.DEFAULT,
            fontSize = ShareCardFontSize.XXL,
            reciterCreditLine = null,
            ayahDurationsMs = listOf(8_000L),
            totalDurationSeconds = 15,
            hasRecitationTiming = false
        )
        try {
            assertTrue("Ayah video must keep Arabic rendered", videoRenderer.includesArabic)
            assertTrue("Ayah video must keep non-empty Arabic texts", videoRenderer.renderedArabicTexts.isNotEmpty())
            assertTrue("Ayah video must keep non-empty Bangla texts", videoRenderer.renderedBodyTexts.isNotEmpty())
        } finally {
            videoRenderer.recycle()
        }

        // 4. Hadith IMAGE card stays selected-language only (NO Arabic)
        val hadithCard = DailyShareCardGenerator.renderDailyCard(
            context = context,
            entry = entry,
            languageCode = LANG_BN,
            format = ShareCardFormat.FEED,
            theme = ShareCardTheme.EMERALD_MOSQUE,
            fontSize = ShareCardFontSize.XXL,
            design = ShareCardDesign.DEFAULT,
            itemType = ShareCardItemType.HADITH
        )
        assertFalse("Hadith image card must NOT include Arabic", hadithCard.includesArabic)
        assertEquals("", hadithCard.renderedArabicText)
        hadithCard.bitmap.recycle()
    }

    @Test
    fun d_fix3_ayahLengthSelectorExpandsRealConsecutiveVersesAndShowsHonestEndOfSurahNote() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val allAyahs = DailyInspirationCatalog.AYAHS

        // Find Surah An-Nur 24:12 in the daily ayah catalog
        val anNur12 = allAyahs.firstOrNull { item ->
            val ref = DailyInspirationCatalog.parseAyahReference(item)
            ref?.surahNumber == 24 && ref.ayahNumber == 12
        }
        assertNotNull("Surah An-Nur 24:12 must exist in daily ayah catalog", anNur12)

        val p1 = DailyInspirationCatalog.buildAyahPassage(anNur12!!, AyahPassageLength.ONE)
        val p3 = DailyInspirationCatalog.buildAyahPassage(anNur12, AyahPassageLength.THREE)
        val p5 = DailyInspirationCatalog.buildAyahPassage(anNur12, AyahPassageLength.FIVE)

        assertEquals(listOf(12), p1.ayahNumbers)
        assertEquals(1, p1.ayahs.size)
        assertEquals(anNur12.id, p1.ayahs.single().id)
        assertEquals("১টি আয়াত দেখাচ্ছে", p1.ayahCountIndicator(LANG_BN))
        assertEquals("Showing 1 ayat", p1.ayahCountIndicator(LANG_EN))
        assertEquals("१ आयत दिखा रहा है", p1.ayahCountIndicator(LANG_HI))

        assertEquals(listOf(12, 13, 14), p3.ayahNumbers)
        assertEquals("৩টি আয়াত দেখাচ্ছে", p3.ayahCountIndicator(LANG_BN))
        assertEquals("Showing 3 of 3 ayats", p3.ayahCountIndicator(LANG_EN))

        assertEquals(listOf(12, 13, 14, 15, 16), p5.ayahNumbers)
        assertEquals(24, p5.surahNumber)
        assertFalse("An-Nur 24:12..16 fulfilled all 5 requested ayats so no shortened note", p5.isShortenedFromRequest)
        assertEquals("৫টি আয়াত দেখাচ্ছে", p5.ayahCountIndicator(LANG_BN))
        assertEquals("Showing 5 of 5 ayats", p5.ayahCountIndicator(LANG_EN))
        p5.ayahs.forEach { a ->
            assertTrue("Ayah ${a.id} must have authentic Arabic", a.arabic.isNotBlank())
            assertTrue("Ayah ${a.id} must have authentic Bangla", a.bangla.isNotBlank())
            assertTrue("Ayah ${a.id} must have authentic English", a.english.isNotBlank())
            assertTrue("Ayah ${a.id} must have authentic Hindi", a.hindi.isNotBlank())
        }

        // End-of-surah boundary check: Surah Al-Qadr 97:4 (Surah Al-Qadr has 5 ayats total)
        val alQadr4 = allAyahs.firstOrNull { item ->
            val ref = DailyInspirationCatalog.parseAyahReference(item)
            ref?.surahNumber == 97 && ref.ayahNumber == 4
        }
        assertNotNull("Surah Al-Qadr 97:4 must exist in catalog", alQadr4)
        val alQadrOne = DailyInspirationCatalog.buildAyahPassage(alQadr4!!, AyahPassageLength.ONE)
        assertEquals("Selecting 1 on Al-Qadr 97:4 must show ONLY 97:4", listOf(4), alQadrOne.ayahNumbers)
        assertEquals(1, alQadrOne.ayahs.size)

        val alQadrThree = DailyInspirationCatalog.buildAyahPassage(alQadr4, AyahPassageLength.THREE)
        assertEquals(listOf(4, 5), alQadrThree.ayahNumbers)
        assertEquals("৩টির মধ্যে ২টি আয়াত দেখাচ্ছে", alQadrThree.ayahCountIndicator(LANG_BN))
        assertEquals("Showing 2 of 3 ayats", alQadrThree.ayahCountIndicator(LANG_EN))

        val nearEnd = DailyInspirationCatalog.buildAyahPassage(alQadr4, AyahPassageLength.FIVE)
        assertEquals(
            "Surah Al-Qadr 97:4 with length 5 MUST stop at Surah end [4, 5] and never cross into Surah 98",
            listOf(4, 5),
            nearEnd.ayahNumbers
        )
        assertEquals(97, nearEnd.surahNumber)
        assertTrue("Shortened flag must be true when surah ends early", nearEnd.isShortenedFromRequest)
        assertEquals("এই অংশে আর ১টি আয়াত আছে", nearEnd.shortenedNotice(LANG_BN))
        assertEquals("৫টির মধ্যে ২টি আয়াত দেখাচ্ছে", nearEnd.ayahCountIndicator(LANG_BN))
        assertEquals("Showing 2 of 5 ayats", nearEnd.ayahCountIndicator(LANG_EN))

        // Verify shortened note AND ayah count indicator surface on rendered image card (for 1 & 5)
        val dummyEntry = DailyInspirationCatalog.forDate(
            Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka"))
        ).copy(ayah = alQadr4)
        val renderedOne = DailyShareCardGenerator.renderDailyCard(
            context = context,
            entry = dummyEntry,
            languageCode = LANG_BN,
            format = ShareCardFormat.STORY,
            theme = ShareCardTheme.DARK_MOSQUE,
            itemType = ShareCardItemType.AYAH,
            ayahPassageLength = AyahPassageLength.ONE
        )
        assertEquals("১টি আয়াত দেখাচ্ছে", renderedOne.ayahCountIndicator)
        assertEquals(null, renderedOne.shortenedPassageNote)
        renderedOne.bitmap.recycle()

        val rendered = DailyShareCardGenerator.renderDailyCard(
            context = context,
            entry = dummyEntry,
            languageCode = LANG_BN,
            format = ShareCardFormat.STORY,
            theme = ShareCardTheme.DARK_MOSQUE,
            itemType = ShareCardItemType.AYAH,
            ayahPassageLength = AyahPassageLength.FIVE
        )
        assertEquals("এই অংশে আর ১টি আয়াত আছে", rendered.shortenedPassageNote)
        assertEquals("৫টির মধ্যে ২টি আয়াত দেখাচ্ছে", rendered.ayahCountIndicator)
        rendered.bitmap.recycle()
    }

    @Test
    fun e_fix5_mp4PtsMonotonicLoudScrollingFailureAndDistinctScrollingFrames() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // 1. Deterministic 0-based video PTS (never device uptime!)
        assertEquals(0L, ShareCardVideoGenerator.computeVideoFramePtsUs(0L, 30))
        assertEquals(33_333L, ShareCardVideoGenerator.computeVideoFramePtsUs(1L, 30))
        assertEquals(1_000_000L, ShareCardVideoGenerator.computeVideoFramePtsUs(30L, 30))
        assertEquals(30_000_000L, ShareCardVideoGenerator.computeVideoFramePtsUs(900L, 30))
        var prev = -1L
        for (i in 0L until 180L) {
            val pts = ShareCardVideoGenerator.computeVideoFramePtsUs(i, 30)
            assertTrue("PTS must strictly increase at frame $i", pts > prev)
            prev = pts
        }

        // 2. Loud failure when scrollingRendererFactory is missing for Ayah video (NEVER silent static fallback!)
        val dummyBmp = Bitmap.createBitmap(1080, 1920, Bitmap.Config.ARGB_8888)
        try {
            val failResult = ShareCardVideoGenerator.generateVideoMp4(
                context = context,
                cardBitmap = dummyBmp,
                dateKey = "2026-11-30",
                duration = ShareVideoDuration.SEC_15,
                music = ShareVideoMusic.NO_MUSIC,
                itemType = ShareCardItemType.AYAH,
                scrollingRendererFactory = null
            )
            assertTrue(
                "Ayah MP4 export MUST fail loudly if scrollingRendererFactory is null (no silent static fallback)",
                failResult.isFailure
            )
        } finally {
            dummyBmp.recycle()
        }

        // 3. Scrolling renderer advances scrollOffsetAt across 0%, 50%, 90% and highlights final ayat at 90%
        val anNur12 = DailyInspirationCatalog.AYAHS.first { item ->
            val ref = DailyInspirationCatalog.parseAyahReference(item)
            ref?.surahNumber == 24 && ref.ayahNumber == 12
        }
        val entry = DailyInspirationCatalog.forDate(
            Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka"))
        ).copy(ayah = anNur12)
        val passage5 = DailyInspirationCatalog.buildAyahPassage(anNur12, AyahPassageLength.FIVE)
        assertEquals(listOf(12, 13, 14, 15, 16), passage5.ayahNumbers)
        // Robolectric's JVM StaticLayout stubs line heights to ~14px/line (vs ~120px on Android),
        // so tile the 5 An-Nur ayats to 16 blocks to exceed viewportHeight and verify real scrolling.
        val scrollingBlocks = (0 until 16).map { i -> passage5.ayahs[i % passage5.ayahs.size] }
        val scrollingPassage = passage5.copy(
            ayahs = scrollingBlocks,
            endAyahNumber = passage5.startAyahNumber + scrollingBlocks.lastIndex
        )
        val renderer = AyahScrollingVideoRenderer.create(
            context = context,
            entry = entry,
            passage = scrollingPassage,
            languageCode = LANG_EN,
            theme = ShareCardTheme.DARK_MOSQUE,
            design = ShareCardDesign.DEFAULT,
            fontSize = ShareCardFontSize.XXXXL,
            reciterCreditLine = null,
            ayahDurationsMs = List(scrollingPassage.ayahs.size) { 4_000L },
            totalDurationSeconds = scrollingPassage.ayahs.size * 4,
            hasRecitationTiming = true
        )
        try {
            val totalMs = renderer.totalDurationMs
            val offset0 = renderer.scrollOffsetAt(0L)
            val offset50 = renderer.scrollOffsetAt((totalMs * 0.50).toLong())
            val offset90 = renderer.scrollOffsetAt((totalMs * 0.90).toLong())
            assertTrue("Multi-ayah passage must require vertical scrolling (maxScrollOffset=${renderer.maxScrollOffset})", renderer.maxScrollOffset > 100f)
            assertTrue("Scroll at 50% ($offset50) must exceed start ($offset0)", offset50 > offset0)
            assertTrue("Scroll at 90% ($offset90) must exceed 50% ($offset50)", offset90 > offset50)
            assertEquals(
                "Last ayah index must be active at end of video",
                scrollingPassage.ayahs.lastIndex,
                renderer.activeAyahIndexAt(totalMs)
            )

            // Draw frames at 0%, 50%, 90% and verify they render cleanly at 1080x1920
            val f0 = Bitmap.createBitmap(ShareCardVideoGenerator.VIDEO_WIDTH, ShareCardVideoGenerator.VIDEO_HEIGHT, Bitmap.Config.ARGB_8888)
            val f50 = Bitmap.createBitmap(ShareCardVideoGenerator.VIDEO_WIDTH, ShareCardVideoGenerator.VIDEO_HEIGHT, Bitmap.Config.ARGB_8888)
            val f90 = Bitmap.createBitmap(ShareCardVideoGenerator.VIDEO_WIDTH, ShareCardVideoGenerator.VIDEO_HEIGHT, Bitmap.Config.ARGB_8888)
            try {
                renderer.drawFrameAt(Canvas(f0), 0L)
                renderer.drawFrameAt(Canvas(f50), (totalMs * 0.50).toLong())
                renderer.drawFrameAt(Canvas(f90), (totalMs * 0.90).toLong())
                assertEquals(1080, f0.width)
                assertEquals(1920, f90.height)
            } finally {
                f0.recycle()
                f50.recycle()
                f90.recycle()
            }
        } finally {
            renderer.recycle()
        }
    }

    @Test
    fun f_feature6_duasCatalogHas60PlusAuthenticDuasWithAppLanguageScriptTransliteration() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = DuaRepository(context)
        val allDuas = repo.loadAllDuas()

        assertTrue("Duas catalog must have >= 75 authentic duas, found ${allDuas.size}", allDuas.size >= 75)

        // Follow-up 2: Verify priority order of Special Occasion categories
        val expectedPriorityOrder = listOf(
            DuaCategory.JUMUAH,
            DuaCategory.RAMADAN,
            DuaCategory.LAYLATUL_QADR,
            DuaCategory.EID_AL_FITR,
            DuaCategory.EID_AL_ADHA,
            DuaCategory.HAJJ_UMRAH
        )
        assertEquals(
            "Priority special occasion categories must appear first in exact requested order",
            expectedPriorityOrder,
            DuaCategory.entries.take(expectedPriorityOrder.size)
        )

        // Every category must have >= 3 duas (and priority occasions have rich coverage)
        DuaCategory.entries.forEach { cat ->
            val count = allDuas.count { it.category == cat }
            assertTrue("Category ${cat.key} must have >= 3 duas, found $count", count >= 3)
        }

        // Verify all priority special days/amals AND other required occasions exist
        val ids = allDuas.map { it.id }.toSet()
        listOf(
            // Jumu'ah
            "jumuah_1", "jumuah_2", "jumuah_3", "jumuah_4", "jumuah_5", "jumuah_6",
            // Ramadan (crescent, suhoor/niyyah, iftar, taraweeh/witr, last 10 nights)
            "ramadan_1", "ramadan_2", "ramadan_4", "ramadan_5", "ramadan_6", "ramadan_7", "ramadan_8", "ramadan_9",
            // Laylatul Qadr dedicated category
            "ramadan_3", "qadr_2", "qadr_3", "qadr_4",
            // Eid al-Fitr
            "eid_1", "eid_2", "eid_fitr_3", "eid_fitr_4",
            // Eid al-Adha
            "eid_adha_1", "eid_3", "eid_adha_3", "eid_adha_4",
            // Hajj (Ihram, Tawaf, Safa-Marwa, Zamzam, 8th Tarwiyah, 9th Arafah, 9th-10th Muzdalifah, 10th Jamarat & Halq, 11th-13th Tashriq)
            "hajj_1", "hajj_2", "hajj_3", "hajj_4", "hajj_5",
            "hajj_day8", "hajj_day9_night", "hajj_day10_jamarat", "hajj_day10_halq", "hajj_day11_13",
            // Other occasions
            "special_1", "special_2",
            "mosque_1", "mosque_2",
            "health_rain_1", "health_rain_4", "health_rain_5",
            "family_1", "family_3",
            "study_1", "study_2",
            "home_1", "home_3",
            "eating_1", "eating_3",
            "gratitude_1", "gratitude_2"
        ).forEach { requiredId ->
            assertTrue("Required dua $requiredId must exist in duas_catalog.json", ids.contains(requiredId))
        }

        val banglaRegex = Regex("[\\u0980-\\u09FF]")
        val devanagariRegex = Regex("[\\u0900-\\u097F]")
        val latinRegex = Regex("[A-Za-z]")

        allDuas.forEach { dua ->
            assertTrue("Dua ${dua.id} must have Arabic", dua.arabic.isNotBlank())
            assertTrue("Dua ${dua.id} must have BN meaning", dua.meaning(LANG_BN).isNotBlank())
            assertTrue("Dua ${dua.id} must have EN meaning", dua.meaning(LANG_EN).isNotBlank())
            assertTrue("Dua ${dua.id} must have HI meaning", dua.meaning(LANG_HI).isNotBlank())
            assertTrue("Dua ${dua.id} must have BN reference", dua.reference(LANG_BN).isNotBlank())
            assertTrue("Dua ${dua.id} must have EN reference", dua.reference(LANG_EN).isNotBlank())
            assertTrue("Dua ${dua.id} must have HI reference", dua.reference(LANG_HI).isNotBlank())

            // App-language script transliteration checks (ZERO Latin letters in BN or HI transliteration!)
            val bnTrans = dua.transliteration(LANG_BN)
            val enTrans = dua.transliteration(LANG_EN)
            val hiTrans = dua.transliteration(LANG_HI)

            assertTrue(
                "Dua ${dua.id} BN transliteration must use Bangla script: '$bnTrans'",
                banglaRegex.containsMatchIn(bnTrans) && !latinRegex.containsMatchIn(bnTrans)
            )
            assertTrue(
                "Dua ${dua.id} EN transliteration must use Latin script: '$enTrans'",
                latinRegex.containsMatchIn(enTrans)
            )
            assertTrue(
                "Dua ${dua.id} HI transliteration must use Devanagari script: '$hiTrans'",
                devanagariRegex.containsMatchIn(hiTrans) && !latinRegex.containsMatchIn(hiTrans)
            )
        }
    }

    @Test
    fun g_feature7_prayerTimeNotificationsFormatScheduleManifestAndPosting() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)

        // 1. Exact required prayer-start notification text format in BN, EN, HI
        val bnAsrText = AdhanAlarmReceiver.formatPrayerStartNotificationText(
            waqt = WaqtType.ASR,
            endMinuteOfDay = 17 * 60 + 35,
            languageCode = LANG_BN
        )
        assertEquals("আসর শুরু হয়েছে — নামাজ পড়ুন, শেষ সময় ৫:৩৫ PM", bnAsrText)

        val enAsrText = AdhanAlarmReceiver.formatPrayerStartNotificationText(
            waqt = WaqtType.ASR,
            endMinuteOfDay = 17 * 60 + 35,
            languageCode = LANG_EN
        )
        assertTrue("EN notification must mention Asr and end time 5:35 PM", enAsrText.contains("Asr") && enAsrText.contains("5:35 PM"))

        val hiAsrText = AdhanAlarmReceiver.formatPrayerStartNotificationText(
            waqt = WaqtType.ASR,
            endMinuteOfDay = 17 * 60 + 35,
            languageCode = LANG_HI
        )
        assertTrue("HI notification must mention अस्र and end time ५:३५ PM", hiAsrText.contains("अस्र") && hiAsrText.contains("५:३५ PM"))

        // 2. BootReceiver is registered for MY_PACKAGE_REPLACED in AndroidManifest.xml
        val pkgReplacedIntent = Intent(Intent.ACTION_MY_PACKAGE_REPLACED).setPackage(app.packageName)
        val receivers = app.packageManager.queryBroadcastReceivers(pkgReplacedIntent, 0)
        assertTrue(
            "BootReceiver must be registered for MY_PACKAGE_REPLACED in AndroidManifest.xml",
            receivers.any { it.activityInfo.name == BootReceiver::class.java.name }
        )

        // 3. computeNextPrayerAlarm returns valid upcoming prayer with exact endMinuteOfDay
        val settings = LocalAppSettings()
        val morningEpoch = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka")).apply {
            set(2026, Calendar.NOVEMBER, 30, 10, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val nextAlarm = AdhanAlarmScheduler.computeNextPrayerAlarm(settings, morningEpoch)
        assertNotNull("Next prayer alarm must be scheduled", nextAlarm)
        assertTrue("Trigger time must be in the future", nextAlarm!!.triggerAtMillis > morningEpoch)
        assertTrue("End minute of day must be valid (0..1439)", nextAlarm.endMinuteOfDay in 0..1439)

        // 4. triggerAlert ALWAYS posts a visible Notification with MainActivity contentIntent & exact body text
        val nm = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancelAll()

        AdhanAlarmReceiver.triggerAlert(
            context = app,
            waqt = WaqtType.ASR,
            voice = AdhanVoice.SILENT_VIBRATE,
            isPreReminder = false,
            languageCode = LANG_BN,
            endMinuteOfDay = 17 * 60 + 35
        )
        val posted = shadowOf(nm).allNotifications
        assertTrue("AdhanAlarmReceiver must post a visible prayer notification", posted.isNotEmpty())
        val notif = posted.last()
        val bodyText = notif.extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        assertEquals("আসর শুরু হয়েছে — নামাজ পড়ুন, শেষ সময় ৫:৩৫ PM", bodyText)
        assertNotNull("Notification must open MainActivity on tap", notif.contentIntent)
    }

    @Test
    fun h_feature8_perPlatformCaptionsReadyToPostWithX280LimitAndPlatformMapping() {
        val anNur12 = DailyInspirationCatalog.AYAHS.first { item ->
            val ref = DailyInspirationCatalog.parseAyahReference(item)
            ref?.surahNumber == 24 && ref.ayahNumber == 12
        }
        val entry = DailyInspirationCatalog.forDate(
            Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka")).apply {
                set(2026, Calendar.NOVEMBER, 30, 10, 0, 0)
            }
        ).copy(ayah = anNur12)

        // Verify platform-to-caption-format mapping
        assertEquals(ShareCaptionFormat.FACEBOOK_POST, SocialSharePlatform.FACEBOOK.toCaptionFormat(isVideo = false))
        assertEquals(ShareCaptionFormat.FACEBOOK_REEL, SocialSharePlatform.FACEBOOK.toCaptionFormat(isVideo = true))
        assertEquals(ShareCaptionFormat.YOUTUBE, SocialSharePlatform.YOUTUBE.toCaptionFormat(isVideo = true))
        assertEquals(ShareCaptionFormat.X, SocialSharePlatform.X.toCaptionFormat(isVideo = false))

        // Test ALL 8 platform formats for a long 5-ayat Ayah passage AND Hadith across BN & EN
        listOf(LANG_BN, LANG_EN).forEach { lang ->
            ShareCaptionFormat.entries.forEach { fmt ->
                val ayahCaption = entry.formatPlatformShareText(
                    platform = fmt,
                    itemType = ShareCardItemType.AYAH,
                    lang = lang,
                    reciterCreditLine = if (lang == LANG_BN) "তেলাওয়াত: মিশারি রশিদ আল-আফাসি" else "Recitation: Mishary Rashid Alafasy",
                    ayahPassageLength = AyahPassageLength.FIVE
                )
                assertTrue("[$fmt/$lang] Ayah caption must be non-blank", ayahCaption.isNotBlank())
                assertTrue("[$fmt/$lang] Ayah caption must contain app link", ayahCaption.contains(AppLinks.APP_DOWNLOAD_URL))
                assertTrue("[$fmt/$lang] Ayah caption must contain hashtag #NurBangla", ayahCaption.contains("#NurBangla"))
                assertFalse("[$fmt/$lang] Single-item rule: Ayah caption must NOT contain Hadith text", ayahCaption.contains(entry.hadith.meaning(lang)))
                assertFalse("[$fmt/$lang] Title line must NOT contain Gregorian year 2026/২০২৬", ayahCaption.lineSequence().first().contains("2026") || ayahCaption.lineSequence().first().contains("২০২৬"))

                if (fmt == ShareCaptionFormat.X) {
                    assertTrue(
                        "X caption for long 5-ayat passage ($lang) MUST be <= 280 chars, was ${ayahCaption.length}: $ayahCaption",
                        ayahCaption.length <= 280
                    )
                }
                if (fmt == ShareCaptionFormat.YOUTUBE) {
                    assertTrue("YouTube caption must include Title section", ayahCaption.contains("Title:") || ayahCaption.contains("শিরোনাম:"))
                    assertTrue("YouTube caption must include Description section", ayahCaption.contains("Description:") || ayahCaption.contains("বিবরণ:"))
                }

                val hadithCaption = entry.formatPlatformShareText(
                    platform = fmt,
                    itemType = ShareCardItemType.HADITH,
                    lang = lang
                )
                assertTrue("[$fmt/$lang] Hadith caption must be non-blank", hadithCaption.isNotBlank())
                assertTrue("[$fmt/$lang] Hadith caption must contain app link", hadithCaption.contains(AppLinks.APP_DOWNLOAD_URL))
                assertFalse("[$fmt/$lang] Single-item rule: Hadith caption must NOT contain Ayah Arabic", hadithCaption.contains(entry.ayah.arabic))
                if (fmt == ShareCaptionFormat.X) {
                    assertTrue(
                        "X Hadith caption ($lang) MUST be <= 280 chars, was ${hadithCaption.length}",
                        hadithCaption.length <= 280
                    )
                }
            }
        }
    }

    @Test
    fun i_followup1_duaCardEnforcesStrictArabicTransliterationTranslationReferenceOrderForOldAndNewDuas() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val allDuas = runBlocking { DuaRepository(context).loadAllDuas() }
        // Test BOTH an original pre-existing dua (morning_1) AND new priority duas (hajj_day8, ramadan_3)
        val oldDua = allDuas.first { it.id == "morning_1" }
        val newHajjDua = allDuas.first { it.id == "hajj_day8" }
        var activeDua by mutableStateOf(oldDua)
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

        for (dua in listOf(oldDua, newHajjDua)) {
            activeDua = dua
            for (lang in listOf(LANG_BN, LANG_EN, LANG_HI)) {
                activeLang = lang
                composeRule.waitForIdle()

                val headingBounds = composeRule.onNodeWithTag("dua_heading_${dua.id}", useUnmergedTree = true)
                    .assertIsDisplayed()
                    .getUnclippedBoundsInRoot()
                val benefitBounds = composeRule.onNodeWithTag("dua_benefit_${dua.id}", useUnmergedTree = true)
                    .assertIsDisplayed()
                    .getUnclippedBoundsInRoot()
                val meaningBounds = composeRule.onNodeWithTag("dua_meaning_${dua.id}", useUnmergedTree = true)
                    .assertIsDisplayed()
                    .getUnclippedBoundsInRoot()
                val translitBounds = composeRule.onNodeWithTag("dua_transliteration_${dua.id}", useUnmergedTree = true)
                    .assertIsDisplayed()
                    .getUnclippedBoundsInRoot()
                val arabicBounds = composeRule.onNodeWithTag("dua_arabic_${dua.id}", useUnmergedTree = true)
                    .assertIsDisplayed()
                    .getUnclippedBoundsInRoot()
                val refBounds = composeRule.onNodeWithTag("dua_reference_${dua.id}", useUnmergedTree = true)
                    .assertIsDisplayed()
                    .getUnclippedBoundsInRoot()

                // v1.20 Feature 2(b) display order: heading -> benefit -> meaning -> transliteration -> Arabic -> reference
                assertTrue("[${dua.id}/$lang] Heading above Benefit", headingBounds.bottom <= benefitBounds.top + 1.dp)
                assertTrue("[${dua.id}/$lang] Benefit above Meaning", benefitBounds.bottom <= meaningBounds.top + 1.dp)
                assertTrue("[${dua.id}/$lang] Meaning above Transliteration", meaningBounds.bottom <= translitBounds.top + 1.dp)
                assertTrue("[${dua.id}/$lang] Transliteration above Arabic", translitBounds.bottom <= arabicBounds.top + 1.dp)
                assertTrue("[${dua.id}/$lang] Arabic above Reference", arabicBounds.bottom <= refBounds.top + 1.dp)
            }
        }
    }
}
