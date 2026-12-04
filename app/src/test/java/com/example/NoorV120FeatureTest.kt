package com.example

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.LocalAppSettings
import com.example.data.repository.DuaRepository
import com.example.ui.NoorUiState
import com.example.ui.ROUTE_VIDEO_PREVIEW
import com.example.ui.components.DailyShareSheet
import com.example.ui.screens.DuaCard
import com.example.ui.screens.FullScreenVideoPreviewScreen
import com.example.ui.screens.HadithTabScreen
import com.example.ui.screens.VideoPreviewRequest
import com.example.util.AppLinks
import com.example.util.AudioPlaybackSpeed
import com.example.util.AyahPassageLength
import com.example.util.AyahScrollingVideoRenderer
import com.example.util.DailyInspirationCatalog
import com.example.util.DailyShareCardGenerator
import com.example.util.HadithBook
import com.example.util.LANG_BN
import com.example.util.LANG_EN
import com.example.util.LANG_HI
import com.example.util.LocalAppLanguage
import com.example.util.QuranReciter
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
import org.robolectric.annotation.Config
import java.io.File
import java.util.Calendar
import java.util.TimeZone

/**
 * Comprehensive verification & regression suite for Nur Bangla v1.20 (versionCode 21 / versionName "1.20"):
 * - Feature 1: REAL FullScreenVideoPreviewScreen (navigation screen, NO Dialog!) at phone size 1080x2400
 *   (360dp x 800dp @ xxhdpi) with Share button, playback speed, and preview-only progress bar strictly inside
 *   visible bounds; plus direct Share Video button inside DailyShareSheet next to Preview Video.
 * - Feature 2: Verified Dua benefits coverage (100/101 authentic Quran/Hadith benefits; 1 honestly empty)
 *   + strict new Dua display order: heading -> benefit -> translation -> transliteration -> Arabic -> when/how -> reference.
 * - Feature 3: Full Dua share (Text + 40-design Image Card + Scrolling Video + all platforms + YouTube on video ONLY).
 * - Feature 4: Hashtags on EVERY share (Ayah, Hadith, Dua; text, image, video; all 8 caption formats; BN/EN/HI).
 * - Feature 5: Hadith Library (হাদিস গ্রন্থাগার) with all 7 verified books (1,095 hadiths), 3-language topic search,
 *   and full reading view in selected app language ONLY.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h800dp-xxhdpi")
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class NoorV120FeatureTest {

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
    fun a_v120VersionPackageAndPlayStoreCompliance() {
        assertEquals("com.noorbangla.islam", BuildConfig.APPLICATION_ID)
        assertTrue("Expected versionCode >= 21, got ${BuildConfig.VERSION_CODE}", BuildConfig.VERSION_CODE >= 21)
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
        assertEquals("video_preview", ROUTE_VIDEO_PREVIEW)
    }

    @Test
    fun b_feature1_realFullScreenVideoPreviewScreenNoDialogAndControlsInsidePhoneBounds() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val allDuas = runBlocking { DuaRepository(context).loadAllDuas() }
        val sampleDua = allDuas.first { it.id == "morning_2" }

        // Verify dialog-based approach is COMPLETELY GONE from DailyShareSheet and FullScreenVideoPreviewScreen
        val srcRoot = File("src/main/java").takeIf { it.exists() } ?: File("app/src/main/java")
        if (srcRoot.exists()) {
            val shareSheetSrc = File(srcRoot, "com/example/ui/components/DailyShareSheet.kt").readText()
            val previewScreenSrc = File(srcRoot, "com/example/ui/screens/FullScreenVideoPreviewScreen.kt").readText()
            val navSrc = File(srcRoot, "com/example/ui/NoorApp.kt").readText()

            assertFalse(
                "FullScreenVideoPreviewDialog MUST be completely removed from DailyShareSheet.kt",
                shareSheetSrc.contains("FullScreenVideoPreviewDialog")
            )
            assertFalse(
                "DailyShareSheet.kt must NOT use androidx.compose.ui.window.Dialog",
                shareSheetSrc.contains("androidx.compose.ui.window.Dialog")
            )
            assertFalse(
                "FullScreenVideoPreviewScreen.kt must NOT use Dialog",
                previewScreenSrc.contains("androidx.compose.ui.window.Dialog")
            )
            assertTrue(
                "NoorApp.kt must register ROUTE_VIDEO_PREVIEW as a real NavHost screen",
                navSrc.contains("composable(ROUTE_VIDEO_PREVIEW)") && navSrc.contains("FullScreenVideoPreviewScreen(")
            )
        }

        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka")).apply {
            set(2026, Calendar.DECEMBER, 2, 10, 0, 0)
        }
        val entry = DailyInspirationCatalog.forDate(cal)
        val dummyBitmap = Bitmap.createBitmap(1080, 1920, Bitmap.Config.ARGB_8888)
        var activeRequest by mutableStateOf(
            VideoPreviewRequest(
                entry = entry,
                itemType = ShareCardItemType.AYAH,
                passageLength = AyahPassageLength.THREE,
                theme = ShareCardTheme.DARK_MOSQUE,
                design = ShareCardDesign.DEFAULT,
                fontSize = ShareCardFontSize.XXL,
                reciter = QuranReciter.ALAFASY,
                duration = ShareVideoDuration.SEC_30,
                music = ShareVideoMusic.NO_MUSIC,
                volumePercent = 50,
                playbackSpeed = AudioPlaybackSpeed.SPEED_1_0,
                languageCode = LANG_BN
            )
        )
        var selectedSpeed by mutableStateOf(AudioPlaybackSpeed.SPEED_1_0)

        try {
            composeRule.mainClock.autoAdvance = false
            composeRule.setContent {
                CompositionLocalProvider(LocalAppLanguage provides LANG_BN) {
                    MaterialTheme {
                        // Real phone size: 360dp x 800dp @ xxhdpi = 1080 x 2400 px
                        FullScreenVideoPreviewScreen(
                            request = activeRequest,
                            playbackSpeed = selectedSpeed,
                            onPlaybackSpeedSelected = { selectedSpeed = it },
                            onStatusMessage = {},
                            onClose = {},
                            initialBitmap = dummyBitmap
                        )
                    }
                }
            }

            val testRequests = listOf(
                activeRequest.copy(itemType = ShareCardItemType.AYAH, duaItem = null),
                activeRequest.copy(itemType = ShareCardItemType.HADITH, duaItem = null),
                activeRequest.copy(itemType = ShareCardItemType.DUA, duaItem = sampleDua)
            )

            for (req in testRequests) {
                activeRequest = req
                composeRule.mainClock.advanceTimeBy(120L)

                composeRule.onNodeWithTag("fullscreen_video_preview_screen").assertIsDisplayed()

                val requiredControls = listOf(
                    "fullscreen_preview_close_x",
                    "fullscreen_preview_bottom_bar",
                    "preview_progress_bar",
                    "preview_progress_time",
                    "preview_playback_speed_bar",
                    "preview_speed_0.75x",
                    "preview_speed_1x",
                    "preview_speed_1.25x",
                    "preview_speed_1.5x",
                    "fullscreen_preview_share_button"
                )
                requiredControls.forEach { tag ->
                    val node = composeRule.onNodeWithTag(tag, useUnmergedTree = true)
                    node.assertIsDisplayed()
                    val bounds = node.getUnclippedBoundsInRoot()
                    assertTrue(
                        "[${req.itemType}/$tag] horizontal bounds must be inside [0..360dp], got [${bounds.left}..${bounds.right}]",
                        bounds.left >= 0.dp && bounds.right <= 361.dp
                    )
                    assertTrue(
                        "[${req.itemType}/$tag] vertical bounds must be inside [0..800dp], got [${bounds.top}..${bounds.bottom}]",
                        bounds.top >= 0.dp && bounds.bottom <= 801.dp
                    )
                    assertTrue(
                        "[${req.itemType}/$tag] must have positive width & height",
                        (bounds.right - bounds.left) > 0.dp && (bounds.bottom - bounds.top) > 0.dp
                    )
                }

                // Tapping Share opens platform picker WITH YouTube for Ayah, Hadith, AND Dua videos
                composeRule.onNodeWithTag("fullscreen_preview_share_button").performClick()
                composeRule.mainClock.advanceTimeBy(120L)
                composeRule.onNodeWithTag("fullscreen_preview_share_panel").assertIsDisplayed()
                composeRule.onNodeWithTag("preview_social_share_youtube").assertIsDisplayed().assertHasClickAction()
                composeRule.onNodeWithTag("preview_social_share_whatsapp").assertIsDisplayed().assertHasClickAction()
                composeRule.onNodeWithTag("preview_social_share_facebook").assertIsDisplayed().assertHasClickAction()

                // Close picker before switching request
                composeRule.onNodeWithTag("fullscreen_preview_share_button").performClick()
                composeRule.mainClock.advanceTimeBy(120L)
            }
        } finally {
            composeRule.mainClock.autoAdvance = true
            dummyBitmap.recycle()
        }
    }

    @Test
    fun c_feature1_dailyShareSheetHasDirectShareVideoButtonNextToPreviewAndTriggersPreviewCallback() {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka")).apply {
            set(2026, Calendar.DECEMBER, 2, 10, 0, 0)
        }
        val entry = DailyInspirationCatalog.forDate(cal)
        var capturedPreviewRequest: VideoPreviewRequest? = null

        composeRule.setContent {
            CompositionLocalProvider(LocalAppLanguage provides LANG_BN) {
                MaterialTheme {
                    DailyShareSheet(
                        entry = entry,
                        languageCode = LANG_BN,
                        initialItemType = ShareCardItemType.AYAH,
                        onOpenVideoPreview = { capturedPreviewRequest = it },
                        onStatusMessage = {},
                        onDismiss = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()

        // Both Preview Video and Direct Share Video button must exist side-by-side and be clickable inside DailyShareSheet
        composeRule.onNodeWithTag("video_preview_toggle_button")
            .performScrollTo()
            .assertIsDisplayed()
            .assertHasClickAction()
        composeRule.onNodeWithTag("share_video_direct_button")
            .performScrollTo()
            .assertIsDisplayed()
            .assertHasClickAction()

        // Tapping Preview Video invokes onOpenVideoPreview navigation callback (instead of opening a Dialog)
        composeRule.onNodeWithTag("video_preview_toggle_button").performClick()
        composeRule.waitForIdle()
        assertNotNull("Preview Video must emit VideoPreviewRequest for navigation", capturedPreviewRequest)
        assertEquals(ShareCardItemType.AYAH, capturedPreviewRequest?.itemType)
    }

    @Test
    fun d_feature2_duaBenefitsCoverageAndStrictNewDisplayOrderHeadingBenefitTranslationTranslitArabic() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val allDuas = runBlocking { DuaRepository(context).loadAllDuas() }
        assertTrue("Expected >= 100 authentic duas", allDuas.size >= 100)

        val withBenefit = allDuas.filter {
            it.benefit(LANG_BN).isNotBlank() &&
                it.benefit(LANG_EN).isNotBlank() &&
                it.benefit(LANG_HI).isNotBlank()
        }
        val withoutBenefit = allDuas.filter { it.benefit(LANG_BN).isBlank() }

        // 100 of 101 duas have verified Quran/Hadith benefits; only family_4 (Tabi'i saying) is honestly empty
        assertEquals("Expected 100 duas with verified benefits", 100, withBenefit.size)
        assertEquals("Expected only 1 unverifiable dua left honestly empty", 1, withoutBenefit.size)
        assertEquals("family_4", withoutBenefit.first().id)

        // Render DuaCard and verify STRICT vertical order:
        // (1) heading -> (2) benefit (ফজিলত) -> (3) translation (অনুবাদ) -> (4) transliteration (উচ্চারণ)
        // -> (5) Arabic (আরবি) -> (6) when/how guidance -> (7) reference
        val testDuas = listOf(
            allDuas.first { it.id == "morning_2" },
            allDuas.first { it.id == "travel_1" },
            allDuas.first { it.id == "salah_6" }
        )
        var activeDua by mutableStateOf(testDuas.first())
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

        for (dua in testDuas) {
            activeDua = dua
            for (lang in listOf(LANG_BN, LANG_EN, LANG_HI)) {
                activeLang = lang
                composeRule.waitForIdle()

                val heading = composeRule.onNodeWithTag("dua_heading_${dua.id}", useUnmergedTree = true)
                    .assertIsDisplayed().getUnclippedBoundsInRoot()
                val benefit = composeRule.onNodeWithTag("dua_benefit_${dua.id}", useUnmergedTree = true)
                    .assertIsDisplayed().getUnclippedBoundsInRoot()
                val meaning = composeRule.onNodeWithTag("dua_meaning_${dua.id}", useUnmergedTree = true)
                    .assertIsDisplayed().getUnclippedBoundsInRoot()
                val translit = composeRule.onNodeWithTag("dua_transliteration_${dua.id}", useUnmergedTree = true)
                    .assertIsDisplayed().getUnclippedBoundsInRoot()
                val arabic = composeRule.onNodeWithTag("dua_arabic_${dua.id}", useUnmergedTree = true)
                    .assertIsDisplayed().getUnclippedBoundsInRoot()
                val guidance = composeRule.onNodeWithTag("dua_guidance_${dua.id}", useUnmergedTree = true)
                    .assertIsDisplayed().getUnclippedBoundsInRoot()
                val ref = composeRule.onNodeWithTag("dua_reference_${dua.id}", useUnmergedTree = true)
                    .assertIsDisplayed().getUnclippedBoundsInRoot()

                assertTrue("[${dua.id}/$lang] (1) Heading above (2) Benefit", heading.bottom <= benefit.top + 1.dp)
                assertTrue("[${dua.id}/$lang] (2) Benefit above (3) Translation", benefit.bottom <= meaning.top + 1.dp)
                assertTrue("[${dua.id}/$lang] (3) Translation above (4) Transliteration", meaning.bottom <= translit.top + 1.dp)
                assertTrue("[${dua.id}/$lang] (4) Transliteration above (5) Arabic", translit.bottom <= arabic.top + 1.dp)
                assertTrue("[${dua.id}/$lang] (5) Arabic above (6) When/How Guidance", arabic.bottom <= guidance.top + 1.dp)
                assertTrue("[${dua.id}/$lang] (6) When/How Guidance above (7) Reference", guidance.bottom <= ref.top + 1.dp)
            }
        }
    }

    @Test
    fun e_feature3_duaShareOffersTextImageCardAndScrollingVideoAcrossAllPlatforms() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val allDuas = runBlocking { DuaRepository(context).loadAllDuas() }
        val dua = allDuas.first { it.id == "morning_2" }
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka")).apply {
            set(2026, Calendar.DECEMBER, 2, 10, 0, 0)
        }
        val entry = DailyInspirationCatalog.forDate(cal)

        // 1) Dua Image Card: renders cleanly with ZERO clipping across designs and formats
        assertEquals(40, ShareCardDesign.entries.size)
        val sampleDesigns = listOf(
            ShareCardDesign.DEFAULT,
            ShareCardDesign.entries[10],
            ShareCardDesign.entries[25],
            ShareCardDesign.entries.last()
        )
        for (design in sampleDesigns) {
            for (lang in listOf(LANG_BN, LANG_EN, LANG_HI)) {
                val rendered = DailyShareCardGenerator.renderDailyCard(
                    context = context,
                    entry = entry,
                    languageCode = lang,
                    format = ShareCardFormat.STORY,
                    theme = ShareCardTheme.DARK_MOSQUE,
                    fontSize = ShareCardFontSize.DEFAULT,
                    design = design,
                    itemType = ShareCardItemType.DUA,
                    allowTallerCard = true,
                    duaItem = dua
                )
                assertEquals(ShareCardItemType.DUA, rendered.itemType)
                assertFalse("Dua image card ($design/$lang) must NOT clip", rendered.isClipped)
                assertTrue("Dua image card must include Arabic", rendered.includesArabic)
                assertEquals(1080, rendered.bitmap.width)
                assertTrue(rendered.bitmap.height >= 1920)
                rendered.bitmap.recycle()
            }
        }

        // 2) Dua Scrolling Video Renderer: draws frames cleanly across time [0..total]
        val renderer = AyahScrollingVideoRenderer.createForDua(
            context = context,
            entry = entry,
            dua = dua,
            languageCode = LANG_BN,
            theme = ShareCardTheme.DARK_MOSQUE,
            design = ShareCardDesign.DEFAULT,
            fontSize = ShareCardFontSize.XXL,
            totalDurationSeconds = 30
        )
        val frameBmp = Bitmap.createBitmap(1080, 1920, Bitmap.Config.ARGB_8888)
        try {
            val canvas = Canvas(frameBmp)
            renderer.drawFrameAt(canvas, 0L)
            renderer.drawFrameAt(canvas, 15_000L)
            renderer.drawFrameAt(canvas, 29_500L)
        } finally {
            renderer.recycle()
            frameBmp.recycle()
        }

        // 3) YouTube platform rule: available for Dua VIDEO, NEVER for Dua still image!
        val duaImagePlatforms = SocialSharePlatform.availableFor(isVideo = false, itemType = ShareCardItemType.DUA)
        val duaVideoPlatforms = SocialSharePlatform.availableFor(isVideo = true, itemType = ShareCardItemType.DUA)
        assertFalse("YouTube must NEVER be available for Dua still image", duaImagePlatforms.contains(SocialSharePlatform.YOUTUBE))
        assertTrue("YouTube MUST be available for Dua video", duaVideoPlatforms.contains(SocialSharePlatform.YOUTUBE))

        // 4) DailyShareSheet in Dua mode exposes Text + Image + Video + YouTube(video only) + Single-item badge
        composeRule.setContent {
            CompositionLocalProvider(LocalAppLanguage provides LANG_BN) {
                MaterialTheme {
                    DailyShareSheet(
                        entry = entry,
                        languageCode = LANG_BN,
                        initialItemType = ShareCardItemType.DUA,
                        duaItem = dua,
                        onOpenVideoPreview = {},
                        onStatusMessage = {},
                        onDismiss = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("share_item_dua_badge").assertExists()
        composeRule.onNodeWithTag("share_as_image_button").assertExists().assertHasClickAction()
        composeRule.onNodeWithTag("save_png_gallery_button").assertExists().assertHasClickAction()
        composeRule.onNodeWithTag("share_as_text_button").assertExists().assertHasClickAction()
        composeRule.onNodeWithTag("share_copy_full_text_button").assertExists().assertHasClickAction()
        composeRule.onNodeWithTag("share_video_section").assertExists()
        composeRule.onNodeWithTag("dua_video_music_note").assertExists()
        composeRule.onNodeWithTag("video_preview_toggle_button").assertExists().assertHasClickAction()
        composeRule.onNodeWithTag("share_video_direct_button").assertExists().assertHasClickAction()
        composeRule.onNodeWithTag("social_video_share_youtube").assertExists().assertHasClickAction()
        composeRule.onNodeWithTag("social_image_share_whatsapp").assertExists().assertHasClickAction()
        composeRule.onNodeWithTag("social_image_share_youtube").assertDoesNotExist()
    }

    @Test
    fun f_feature4_everyShareCaptionIncludesHashtagsAndObeysTitleAndSingleItemRules() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val allDuas = runBlocking { DuaRepository(context).loadAllDuas() }
        val dua = allDuas.first { it.id == "morning_2" }
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka")).apply {
            set(2026, Calendar.DECEMBER, 2, 10, 0, 0)
        }
        val entry = DailyInspirationCatalog.forDate(cal)
        val requiredDuaHashtags = listOf("#নূরবাংলা", "#NurBangla", "#দোয়া", "#Dua", "#IslamicReminder")

        for (itemType in ShareCardItemType.entries) {
            val activeDua = if (itemType == ShareCardItemType.DUA) dua else null
            for (lang in listOf(LANG_BN, LANG_EN, LANG_HI)) {
                // Title rule: app name FIRST, Hijri date ONLY, NEVER Gregorian
                val title = entry.formatShareTitle(itemType = itemType, lang = lang, duaItem = activeDua)
                when (lang) {
                    LANG_BN -> assertTrue("BN title must start with নূর বাংলা: $title", title.startsWith("নূর বাংলা"))
                    LANG_EN -> assertTrue("EN title must start with Nur Bangla: $title", title.startsWith("Nur Bangla"))
                    LANG_HI -> assertTrue("HI title must start with नूर बांग्ला: $title", title.startsWith("नूर बांग्ला"))
                }
                assertTrue("Title must include Hijri date: $title", title.contains(entry.hijriDate(lang)))
                assertFalse("Title must NEVER contain Gregorian year 2026: $title", title.contains("2026") || title.contains("২০২৬") || title.contains("२०२६"))

                if (itemType == ShareCardItemType.DUA) {
                    val expectedPrefix = when (lang) {
                        LANG_BN -> "নূর বাংলা দোয়া — ${dua.title(lang)} • ${entry.hijriDate(lang)}"
                        LANG_EN -> "Nur Bangla Dua — ${dua.title(lang)} • ${entry.hijriDate(lang)}"
                        else -> "नूर बांग्ला दुआ — ${dua.title(lang)} • ${entry.hijriDate(lang)}"
                    }
                    assertEquals(expectedPrefix, title)
                }

                // Full text share (formatShareText) MUST contain hashtags and App link
                val fullText = entry.formatShareText(itemType = itemType, lang = lang, duaItem = activeDua)
                assertTrue("[$itemType/$lang] formatShareText must include hashtags", fullText.contains("#"))
                assertTrue("[$itemType/$lang] formatShareText must include app download link", fullText.contains(AppLinks.APP_DOWNLOAD_URL))
                if (itemType == ShareCardItemType.DUA) {
                    requiredDuaHashtags.forEach { tag ->
                        assertTrue("Dua share text ($lang) missing $tag", fullText.contains(tag))
                    }
                    assertTrue("Dua share text must include category tag ${dua.category.shareHashtag}", fullText.contains(dua.category.shareHashtag))
                    // Single-item rule: Dua share must NOT leak daily Hadith or daily Ayah
                    assertFalse("Single-item rule: Dua share must NOT include Hadith", fullText.contains(entry.hadith.bangla))
                    assertFalse("Single-item rule: Dua share must NOT include Ayah", fullText.contains(entry.ayah.arabic))
                }

                // EVERY platform caption (all 8 ShareCaptionFormat entries) MUST contain hashtags
                for (platform in ShareCaptionFormat.entries) {
                    val caption = entry.formatPlatformShareText(
                        platform = platform,
                        itemType = itemType,
                        lang = lang,
                        duaItem = activeDua
                    )
                    assertTrue(
                        "[$itemType/$lang/$platform] caption MUST contain hashtags (#): $caption",
                        caption.contains("#")
                    )
                    assertTrue(
                        "[$itemType/$lang/$platform] caption MUST contain app link: $caption",
                        caption.contains(AppLinks.APP_DOWNLOAD_URL)
                    )
                    if (platform == ShareCaptionFormat.X) {
                        assertTrue(
                            "[$itemType/$lang/X] caption must fit within 280 chars, was ${caption.length}",
                            caption.length <= 280
                        )
                    } else if (itemType == ShareCardItemType.DUA) {
                        requiredDuaHashtags.forEach { tag ->
                            assertTrue("[$lang/$platform] Dua caption missing $tag", caption.contains(tag))
                        }
                    }
                }
            }
        }

        // Video share Intent for Dua carries hashtags + FileProvider Uri
        val videoDir = File(context.cacheDir, "shared_videos").apply { mkdirs() }
        val dummyMp4 = File(videoDir, "v120_dua_test.mp4").apply { writeBytes(ByteArray(2048) { 7 }) }
        try {
            val duaVideoIntent = ShareCardVideoGenerator.buildVideoShareIntent(
                context = context,
                videoFile = dummyMp4,
                entry = entry,
                languageCode = LANG_BN,
                itemType = ShareCardItemType.DUA,
                platform = SocialSharePlatform.WHATSAPP,
                duaItem = dua
            )
            assertEquals(Intent.ACTION_SEND, duaVideoIntent.action)
            val intentCaption = duaVideoIntent.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
            requiredDuaHashtags.forEach { tag ->
                assertTrue("Dua video share intent caption missing $tag", intentCaption.contains(tag))
            }
        } finally {
            dummyMp4.delete()
        }
    }

    @Test
    fun g_feature5_hadithLibraryListsAll7BooksSupports3LanguageTopicSearchAndSingleLanguageReadingView() {
        // 1) Catalog verification: exactly 7 classic books totaling 1,095 verified hadiths
        assertEquals(7, HadithBook.entries.size)
        val counts = DailyInspirationCatalog.hadithBookCounts()
        assertEquals(7, counts.size)
        assertEquals(1095, counts.values.sum())
        HadithBook.entries.forEach { book ->
            val list = DailyInspirationCatalog.hadithsForBook(book)
            assertTrue("Book ${book.id} must have hadiths", list.isNotEmpty())
        }

        // 2) Cross-catalog topic search works across Bangla, English, AND Hindi
        val bnMatches = DailyInspirationCatalog.searchAllHadiths("নামাজ")
        val enMatches = DailyInspirationCatalog.searchAllHadiths("prayer")
        val hiMatches = DailyInspirationCatalog.searchAllHadiths("नमाज़")
        assertTrue("Topic search in Bangla ('নামাজ') must return matching hadiths", bnMatches.isNotEmpty())
        assertTrue("Topic search in English ('prayer') must return matching hadiths", enMatches.isNotEmpty())
        assertTrue("Topic search in Hindi ('नमाज़') must return matching hadiths", hiMatches.isNotEmpty())

        // 3) UI test on HadithTabScreen: Library section, all 7 books, topic search, and full reading view
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka")).apply {
            set(2026, Calendar.DECEMBER, 2, 10, 0, 0)
        }
        val todayEntry = DailyInspirationCatalog.forDate(cal)
        var activeLang by mutableStateOf(LANG_BN)

        composeRule.setContent {
            CompositionLocalProvider(LocalAppLanguage provides activeLang) {
                MaterialTheme {
                    HadithTabScreen(
                        uiState = NoorUiState(
                            todayInspiration = todayEntry,
                            settings = LocalAppSettings(languageCode = activeLang)
                        ),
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

        // Scroll to Hadith Library section and verify all 7 books exist
        composeRule.onNodeWithTag("hadith_tab_list")
            .performScrollToNode(hasTestTag("hadith_library_section"))
        composeRule.onNodeWithTag("hadith_library_section").assertIsDisplayed()
        composeRule.onNodeWithTag("hadith_library_search_input").assertIsDisplayed()

        for (book in HadithBook.entries) {
            composeRule.onNodeWithTag("hadith_tab_list")
                .performScrollToNode(hasTestTag("hadith_book_card_${book.id}"))
            composeRule.onNodeWithTag("hadith_book_card_${book.id}").assertIsDisplayed()
        }

        // Scroll back to topic search input and search across all 1,095 hadiths
        composeRule.onNodeWithTag("hadith_tab_list")
            .performScrollToNode(hasTestTag("hadith_library_search_input"))
        composeRule.onNodeWithTag("hadith_library_search_input").performTextInput("prayer")
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("hadith_library_search_results").assertIsDisplayed()
        val firstMatch = enMatches.first()
        composeRule.onNodeWithTag("hadith_tab_list")
            .performScrollToNode(hasTestTag("hadith_search_result_${firstMatch.id}"))
        composeRule.onNodeWithTag("hadith_search_result_${firstMatch.id}").performClick()
        composeRule.waitForIdle()

        // Full Hadith Reading View opens with Arabic + ONLY selected app language's translation
        composeRule.onNodeWithTag("hadith_reading_view").assertIsDisplayed()
        composeRule.onNodeWithTag("hadith_reading_arabic").assertIsDisplayed()
        composeRule.onNodeWithTag("hadith_reading_meaning")
            .assertIsDisplayed()
            .assertTextContains(firstMatch.bangla, substring = true)
        // Must NOT show English translation while app language is Bangla
        if (firstMatch.english.isNotBlank() && firstMatch.english != firstMatch.bangla) {
            val bnText = composeRule.onNodeWithTag("hadith_reading_meaning").fetchSemanticsNode()
                .config.let { cfg ->
                    cfg.getOrElse(androidx.compose.ui.semantics.SemanticsProperties.Text) { emptyList() }
                        .joinToString(" ") { it.text }
                }
            assertFalse(
                "Bangla reading view MUST NOT show English translation",
                bnText.contains(firstMatch.english)
            )
        }

        // Switch app language to English -> shows English translation ONLY (no Bangla)
        activeLang = LANG_EN
        composeRule.waitForIdle()
        val enText = composeRule.onNodeWithTag("hadith_reading_meaning").fetchSemanticsNode()
            .config.let { cfg ->
                cfg.getOrElse(androidx.compose.ui.semantics.SemanticsProperties.Text) { emptyList() }
                    .joinToString(" ") { it.text }
            }
        assertTrue("English reading view must show English translation", enText.contains(firstMatch.english))
        assertFalse("English reading view MUST NOT show Bangla translation", enText.contains(firstMatch.bangla))

        // Back button returns cleanly from Reading View
        composeRule.onNodeWithTag("hadith_reading_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hadith_reading_view").assertDoesNotExist()
    }
}
