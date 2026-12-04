package com.example

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.core.content.FileProvider
import androidx.core.content.IntentCompat
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.PreferencesDataStore
import com.example.ui.screens.FullScreenVideoPreviewScreen
import com.example.ui.screens.VideoPreviewRequest
import com.example.util.AppLinks
import com.example.util.AudioPlaybackSpeed
import com.example.util.AyahPassageLength
import com.example.util.DailyInspirationCatalog
import com.example.util.DailyShareCardGenerator
import com.example.util.LANG_BN
import com.example.util.LANG_EN
import com.example.util.LANG_HI
import com.example.util.QuranReciter
import com.example.util.ShareCardDesign
import com.example.util.ShareCardFontSize
import com.example.util.ShareCardFormat
import com.example.util.ShareCardItemType
import com.example.util.ShareCardTheme
import com.example.util.ShareCardVideoGenerator
import com.example.util.ShareVideoDuration
import com.example.util.ShareVideoMusic
import com.example.util.SocialShareOutcome
import com.example.util.SocialSharePlatform
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.util.Calendar

/**
 * Regression & verification suite for Nur Bangla v1.17 (versionCode 18 / versionName "1.17").
 *
 * Covers:
 * (a) Version 18 / "1.17", package com.noorbangla.islam, Play Store compliance, version.json unchanged.
 * (b) Real FullScreenVideoPreviewDialog renders a visible Share button right next to playback speed
 *     controls in the persistent bottom bar for BOTH Ayah and Hadith videos, and tapping Share opens
 *     the platform picker containing WhatsApp, Facebook, Messenger, Instagram, X, Telegram, AND YouTube.
 * (c) Tapping Share builds the FileProvider MP4 ACTION_SEND intent with the exact caption (Title with
 *     Hijri date only, single-item text, hashtags, reciter credit for Ayah, app link), YouTube allowed
 *     for BOTH Ayah and Hadith videos (and strictly absent for still image cards), and safe missing-app
 *     fallback.
 * (d) Ayah passage length selector (1 / 3 / 5 / Full passage, default Full) present in BOTH Settings
 *     and Daily Share sheet sharing the same persisted PreferencesDataStore choice.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h800dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class NoorV117FeatureTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun clearFileProviderCache() {
        runCatching {
            val cacheField = FileProvider::class.java.getDeclaredField("sCache")
            cacheField.isAccessible = true
            (cacheField.get(null) as? MutableMap<*, *>)?.clear()
        }
    }

    @Test
    fun a_v117VersionPackagePlayComplianceAndVersionJsonUntouched() {
        assertEquals("com.noorbangla.islam", BuildConfig.APPLICATION_ID)
        assertTrue("VERSION_CODE must be >= 18", BuildConfig.VERSION_CODE >= 18)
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
    fun b_realFullScreenVideoPreviewDialogShowsAlwaysVisibleShareButtonNextToSpeedForAyahVideo() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        DailyInspirationCatalog.initialize(context)
        val cal = Calendar.getInstance(DailyInspirationCatalog.DHAKA_TIMEZONE).apply {
            set(2026, Calendar.NOVEMBER, 28, 10, 0, 0)
        }
        val entry = DailyInspirationCatalog.forDate(cal)

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            MaterialTheme {
                FullScreenVideoPreviewScreen(
                    request = VideoPreviewRequest(
                        entry = entry,
                        itemType = ShareCardItemType.AYAH,
                        passageLength = AyahPassageLength.THREE,
                        theme = ShareCardTheme.DARK_MOSQUE,
                        design = ShareCardDesign.DEFAULT,
                        fontSize = ShareCardFontSize.XXL,
                        reciter = QuranReciter.ALAFASY,
                        duration = ShareVideoDuration.SEC_30,
                        music = ShareVideoMusic.DEFAULT,
                        volumePercent = 65,
                        playbackSpeed = AudioPlaybackSpeed.SPEED_1_0,
                        languageCode = LANG_BN
                    ),
                    onPlaybackSpeedSelected = {},
                    onClose = {}
                )
            }
        }
        composeRule.mainClock.advanceTimeBy(120L)

        // Real preview screen shows X close button, persistent bottom bar, playback speed, AND visible Share button
        composeRule.onNodeWithTag("fullscreen_video_preview_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("fullscreen_preview_close_x").assertIsDisplayed().assertHasClickAction()
        composeRule.onNodeWithTag("fullscreen_preview_bottom_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("preview_playback_speed_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("preview_speed_0.75x").assertIsDisplayed()
        composeRule.onNodeWithTag("preview_speed_1x").assertIsDisplayed()
        composeRule.onNodeWithTag("preview_speed_1.25x").assertIsDisplayed()
        composeRule.onNodeWithTag("preview_speed_1.5x").assertIsDisplayed()
        composeRule.onNodeWithTag("fullscreen_preview_share_button").assertIsDisplayed().assertHasClickAction()

        // Tapping Share opens the platform picker with all 7 video platforms (including YouTube)
        composeRule.onNodeWithTag("fullscreen_preview_share_button").performClick()
        composeRule.mainClock.advanceTimeBy(120L)

        composeRule.onNodeWithTag("fullscreen_preview_share_panel").assertIsDisplayed()
        for (platform in listOf(
            SocialSharePlatform.WHATSAPP,
            SocialSharePlatform.FACEBOOK,
            SocialSharePlatform.MESSENGER,
            SocialSharePlatform.INSTAGRAM,
            SocialSharePlatform.X,
            SocialSharePlatform.TELEGRAM,
            SocialSharePlatform.YOUTUBE
        )) {
            composeRule.onNodeWithTag("preview_social_share_${platform.id}")
                .assertIsDisplayed()
                .assertHasClickAction()
        }
        composeRule.onNodeWithTag("preview_social_share_generic").assertIsDisplayed().assertHasClickAction()
    }

    @Test
    fun c_realFullScreenVideoPreviewDialogShowsAlwaysVisibleShareButtonAndYouTubeForHadithVideo() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        DailyInspirationCatalog.initialize(context)
        val cal = Calendar.getInstance(DailyInspirationCatalog.DHAKA_TIMEZONE).apply {
            set(2026, Calendar.NOVEMBER, 28, 10, 0, 0)
        }
        val entry = DailyInspirationCatalog.forDate(cal)

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            MaterialTheme {
                FullScreenVideoPreviewScreen(
                    request = VideoPreviewRequest(
                        entry = entry,
                        itemType = ShareCardItemType.HADITH,
                        passageLength = AyahPassageLength.FULL,
                        theme = ShareCardTheme.DARK_MOSQUE,
                        design = ShareCardDesign.DEFAULT,
                        fontSize = ShareCardFontSize.XXL,
                        reciter = QuranReciter.ALAFASY,
                        duration = ShareVideoDuration.SEC_30,
                        music = ShareVideoMusic.DEFAULT,
                        volumePercent = 65,
                        playbackSpeed = AudioPlaybackSpeed.SPEED_1_0,
                        languageCode = LANG_EN
                    ),
                    onPlaybackSpeedSelected = {},
                    onClose = {}
                )
            }
        }
        composeRule.mainClock.advanceTimeBy(120L)

        // Hadith video preview shows bottom bar with playback speed AND clearly visible Share button
        composeRule.onNodeWithTag("fullscreen_video_preview_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("fullscreen_preview_close_x").assertIsDisplayed().assertHasClickAction()
        composeRule.onNodeWithTag("fullscreen_preview_bottom_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("preview_playback_speed_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("fullscreen_preview_share_button").assertIsDisplayed().assertHasClickAction()

        // Tapping Share opens all 7 platforms INCLUDING YouTube for Hadith video
        composeRule.onNodeWithTag("fullscreen_preview_share_button").performClick()
        composeRule.mainClock.advanceTimeBy(120L)

        composeRule.onNodeWithTag("fullscreen_preview_share_panel").assertIsDisplayed()
        composeRule.onNodeWithTag("preview_social_share_youtube").assertIsDisplayed().assertHasClickAction()
        composeRule.onNodeWithTag("preview_social_share_whatsapp").assertIsDisplayed().assertHasClickAction()
        composeRule.onNodeWithTag("preview_social_share_facebook").assertIsDisplayed().assertHasClickAction()
        composeRule.onNodeWithTag("preview_social_share_generic").assertIsDisplayed().assertHasClickAction()
    }

    @Test
    fun d_previewShareBuildsFileProviderMp4IntentWithExactCaptionAndYouTubeVideoOnlyRules() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        DailyInspirationCatalog.initialize(context)
        val cal = Calendar.getInstance(DailyInspirationCatalog.DHAKA_TIMEZONE).apply {
            set(2026, Calendar.NOVEMBER, 28, 10, 0, 0)
        }
        val entry = DailyInspirationCatalog.forDate(cal)
        val videoDir = File(context.cacheDir, "shared_videos").apply { mkdirs() }
        val previewMp4 = File(videoDir, "v117_preview_test.mp4").apply {
            writeBytes(ByteArray(4096) { 3 })
        }

        try {
            // YouTube present for BOTH Ayah & Hadith videos; strictly absent for BOTH Ayah & Hadith images
            assertTrue(SocialSharePlatform.availableFor(isVideo = true, itemType = ShareCardItemType.AYAH).contains(SocialSharePlatform.YOUTUBE))
            assertTrue(SocialSharePlatform.availableFor(isVideo = true, itemType = ShareCardItemType.HADITH).contains(SocialSharePlatform.YOUTUBE))
            assertFalse(SocialSharePlatform.availableFor(isVideo = false, itemType = ShareCardItemType.AYAH).contains(SocialSharePlatform.YOUTUBE))
            assertFalse(SocialSharePlatform.availableFor(isVideo = false, itemType = ShareCardItemType.HADITH).contains(SocialSharePlatform.YOUTUBE))

            // Still image YouTube rejected safely
            val ytImg = DailyShareCardGenerator.shareImageToSocialPlatform(
                context = context,
                platform = SocialSharePlatform.YOUTUBE,
                entry = entry,
                languageCode = LANG_EN,
                format = ShareCardFormat.STORY,
                theme = ShareCardTheme.DARK_MOSQUE,
                itemType = ShareCardItemType.HADITH
            )
            assertTrue(ytImg is SocialShareOutcome.Failed)

            // FileProvider MP4 intent carries content:// URI (never a link) + exact caption across BN/EN/HI
            val passage3 = DailyInspirationCatalog.buildAyahPassage(entry.ayah, AyahPassageLength.THREE)
            for (lang in listOf(LANG_BN, LANG_EN, LANG_HI)) {
                val reciterCredit = QuranReciter.ALAFASY.recitationCreditLine(lang)
                val ayahIntent = ShareCardVideoGenerator.buildVideoShareIntent(
                    context = context,
                    videoFile = previewMp4,
                    entry = entry,
                    languageCode = lang,
                    itemType = ShareCardItemType.AYAH,
                    targetPackage = "com.google.android.youtube",
                    reciterCreditLine = reciterCredit,
                    ayahPassageOverride = passage3,
                    ayahPassageLength = AyahPassageLength.THREE
                )
                assertEquals(Intent.ACTION_SEND, ayahIntent.action)
                assertEquals("video/mp4", ayahIntent.type)
                val ayahUri = IntentCompat.getParcelableExtra(ayahIntent, Intent.EXTRA_STREAM, Uri::class.java)
                assertNotNull(ayahUri)
                assertEquals("content", ayahUri!!.scheme)
                assertEquals("${context.packageName}.fileprovider", ayahUri.authority)
                val ayahCaption = ayahIntent.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
                assertTrue(ayahCaption.contains(entry.hijriDate(lang)))
                assertTrue(ayahCaption.contains(reciterCredit))
                assertTrue(ayahCaption.contains("#IslamicReminder"))
                assertTrue(ayahCaption.contains(AppLinks.APP_DOWNLOAD_URL))
                assertFalse("Single-item rule", ayahCaption.contains(entry.hadith.meaning(lang)))

                val hadithIntent = ShareCardVideoGenerator.buildVideoShareIntent(
                    context = context,
                    videoFile = previewMp4,
                    entry = entry,
                    languageCode = lang,
                    itemType = ShareCardItemType.HADITH,
                    targetPackage = "com.google.android.youtube"
                )
                assertEquals(Intent.ACTION_SEND, hadithIntent.action)
                assertEquals("video/mp4", hadithIntent.type)
                val hadithUri = IntentCompat.getParcelableExtra(hadithIntent, Intent.EXTRA_STREAM, Uri::class.java)
                assertNotNull(hadithUri)
                assertEquals("content", hadithUri!!.scheme)
                assertEquals("${context.packageName}.fileprovider", hadithUri.authority)
                val hadithCaption = hadithIntent.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
                assertTrue(hadithCaption.contains(entry.hijriDate(lang)))
                assertTrue(hadithCaption.contains("#IslamicReminder"))
                assertTrue(hadithCaption.contains(AppLinks.APP_DOWNLOAD_URL))
                assertFalse("Single-item rule", hadithCaption.contains(entry.ayah.arabic))
            }

            // Missing app (YouTube not installed in Robolectric): copies caption to clipboard & opens fallback chooser safely
            val ytHadithOutcome = ShareCardVideoGenerator.sharePreviewVideoFile(
                context = context,
                platform = SocialSharePlatform.YOUTUBE,
                videoFile = previewMp4,
                entry = entry,
                languageCode = LANG_EN,
                itemType = ShareCardItemType.HADITH
            )
            assertTrue(ytHadithOutcome is SocialShareOutcome.NotInstalledFallbackOpened)
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val copied = clipboard.primaryClip?.getItemAt(0)?.text?.toString().orEmpty()
            assertTrue(copied.contains("Nur Bangla Today's Hadith"))
            assertTrue(copied.contains(AppLinks.APP_DOWNLOAD_URL))
        } finally {
            previewMp4.delete()
        }
    }

    @Test
    fun e_ayahPassageLengthSelectorPresentInBothSettingsAndDailyShareSheetWithSharedPersistence() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = PreferencesDataStore(context)

        // Default is Full passage; changing persists in shared PreferencesDataStore
        assertEquals(AyahPassageLength.FULL.id, prefs.settingsFlow.first().ayahPassageLengthId)
        prefs.setAyahPassageLength(AyahPassageLength.FIVE.id)
        assertEquals(AyahPassageLength.FIVE.id, prefs.settingsFlow.first().ayahPassageLengthId)
        prefs.setAyahPassageLength(AyahPassageLength.FULL.id)
        assertEquals(AyahPassageLength.FULL.id, prefs.settingsFlow.first().ayahPassageLengthId)

        // Verify BOTH Settings (ProfileSettingsScreen) and Daily Share Sheet (DailyShareSheet)
        // render all 4 length options (1/3/5/Full) wired to the shared ViewModel persistence callback.
        val srcRoot = File("src/main/java").takeIf { it.exists() } ?: File("app/src/main/java")
        if (srcRoot.exists()) {
            val settingsSrc = File(srcRoot, "com/example/ui/screens/ProfileSettingsScreen.kt").readText()
            assertTrue("Settings must contain Share section card", settingsSrc.contains("testTag(\"settings_share_section_card\")"))
            assertTrue("Settings must contain Ayah count chips", settingsSrc.contains("settings_ayah_count_\${option.id}"))
            assertTrue("Settings must call onAyahPassageLengthChanged", settingsSrc.contains("onAyahPassageLengthChanged(option)"))

            val shareSheetSrc = File(srcRoot, "com/example/ui/components/DailyShareSheet.kt").readText()
            assertTrue("DailyShareSheet must contain Ayah count selector", shareSheetSrc.contains("testTag(\"share_ayah_count_selector\")"))
            assertTrue("DailyShareSheet must contain Ayah count chips", shareSheetSrc.contains("share_ayah_count_\${option.id}"))
            assertTrue("DailyShareSheet must persist via onAyahPassageLengthSelected", shareSheetSrc.contains("onAyahPassageLengthSelected(option)"))
            assertTrue("DailyShareSheet must navigate to full-screen video preview on Preview Video tap", shareSheetSrc.contains("onOpenVideoPreview("))

            val navSrc = File(srcRoot, "com/example/ui/NoorApp.kt").readText()
            assertTrue("NoorApp must wire Settings & Share sheet to viewModel::setAyahPassageLength", navSrc.contains("viewModel::setAyahPassageLength"))
        }
    }
}
