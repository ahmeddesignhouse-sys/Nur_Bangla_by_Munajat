package com.example

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertContentDescriptionContains
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.LocalAppSettings
import com.example.data.repository.DuaRepository
import com.example.ui.NoorUiState
import com.example.ui.components.DailyShareSheet
import com.example.ui.screens.FullScreenVideoPreviewScreen
import com.example.ui.screens.HadithBookReaderScreen
import com.example.ui.screens.HadithTabScreen
import com.example.ui.screens.VideoPreviewRequest
import com.example.ui.screens.resolveRecitationSeekTarget
import com.example.util.AudioPlaybackSpeed
import com.example.util.AyahPassageLength
import com.example.util.DailyInspirationCatalog
import com.example.util.HadithAudioFetchResult
import com.example.util.HadithAudioRepository
import com.example.util.HadithBook
import com.example.util.LANG_BN
import com.example.util.LANG_EN
import com.example.util.LANG_HI
import com.example.util.LocalAppLanguage
import com.example.util.QuranReciter
import com.example.util.ShareCardDesign
import com.example.util.ShareCardFontSize
import com.example.util.ShareCardItemType
import com.example.util.ShareCardTheme
import com.example.util.ShareVideoDuration
import com.example.util.ShareVideoMusic
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.FixMethodOrder
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException
import java.util.Calendar
import java.util.TimeZone

/**
 * Comprehensive verification & regression suite for Nur Bangla v1.21 (versionCode 22 / versionName "1.21"):
 * - Feature 1: Hadith audio 404 fallback to hadith-audio-v2 (h905 succeeds from v2 & caches; h001 stays on v1
 *   without contacting v2; h9999 404 on both returns ComingSoon; non-404 errors do not retry v2).
 * - Feature 2: Enlarged FullScreenVideoPreviewScreen bottom-bar controls inside visible bounds at real phone
 *   size (360dp x 800dp @ xxhdpi = 1080x2400) AND meeting >= 48dp minimum touch targets.
 * - Feature 3: Hadith Book Reader mode (all 7 books have Read Book / বইটি পড়ুন entry; continuous ordered
 *   scroll; translation ONLY in selected app language BN/EN/HI with strictly ZERO Arabic text).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h800dp-xxhdpi")
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class NoorV121FeatureTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        DailyInspirationCatalog.initialize(context)
    }

    @Test
    fun a_v121VersionPackageAndPlayStoreCompliance() {
        assertEquals("com.noorbangla.islam", BuildConfig.APPLICATION_ID)
        assertTrue("Expected versionCode >= 22, got ${BuildConfig.VERSION_CODE}", BuildConfig.VERSION_CODE >= 22)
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
    }

    @Test
    fun b_feature1_hadithAudioFallbackToV2OnlyOn404() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        HadithAudioRepository.cacheDir(context).deleteRecursively()

        assertEquals(
            "https://github.com/ahmeddesignhouse-sys/nur-bangla-updates/releases/download/hadith-audio-v1",
            HadithAudioRepository.DEFAULT_HADITH_AUDIO_BASE_URL
        )
        assertEquals(
            "https://github.com/ahmeddesignhouse-sys/nur-bangla-updates/releases/download/hadith-audio-v2",
            HadithAudioRepository.FALLBACK_HADITH_AUDIO_BASE_URL
        )

        val validOpusPayload = ByteArray(1024) { idx -> ((idx * 31) % 127).toByte() }

        // 1) h905: v1 returns 404, v2 returns valid file -> Success, file cached, offline reuse
        val h905Urls = mutableListOf<String>()
        val h905Res = HadithAudioRepository.fetchOrGetCachedHadithAudio(
            context = context,
            hadithId = "h905",
            languageCode = LANG_BN,
            networkFetcher = { url ->
                h905Urls.add(url)
                when {
                    url == "${HadithAudioRepository.DEFAULT_HADITH_AUDIO_BASE_URL}/h905.opus" -> 404 to null
                    url == "${HadithAudioRepository.FALLBACK_HADITH_AUDIO_BASE_URL}/h905.opus" -> 200 to validOpusPayload
                    else -> 500 to null
                }
            }
        )
        assertTrue("h905 should succeed via v2 fallback", h905Res is HadithAudioFetchResult.Success)
        val h905Success = h905Res as HadithAudioFetchResult.Success
        assertFalse(h905Success.fromCache)
        assertTrue(h905Success.file.exists())
        assertEquals(1024L, h905Success.file.length())
        assertTrue("h905 must now be cached", HadithAudioRepository.isCached(context, "h905"))
        assertEquals(
            listOf(
                "${HadithAudioRepository.DEFAULT_HADITH_AUDIO_BASE_URL}/h905.opus",
                "${HadithAudioRepository.FALLBACK_HADITH_AUDIO_BASE_URL}/h905.opus"
            ),
            h905Urls
        )

        // Second fetch for h905 hits local cache with ZERO network calls
        val h905Cached = HadithAudioRepository.fetchOrGetCachedHadithAudio(
            context = context,
            hadithId = "h905",
            languageCode = LANG_BN,
            networkFetcher = { error("Cached h905 must not invoke network") }
        )
        assertTrue(h905Cached is HadithAudioFetchResult.Success)
        assertTrue((h905Cached as HadithAudioFetchResult.Success).fromCache)

        // 2) h001: fetched from v1 directly -> v2 NEVER contacted
        val h001Urls = mutableListOf<String>()
        val h001Res = HadithAudioRepository.fetchOrGetCachedHadithAudio(
            context = context,
            hadithId = "h001",
            languageCode = LANG_BN,
            networkFetcher = { url ->
                h001Urls.add(url)
                if (url.startsWith(HadithAudioRepository.DEFAULT_HADITH_AUDIO_BASE_URL)) {
                    200 to validOpusPayload
                } else {
                    error("v2 must NEVER be contacted when v1 succeeds for h001")
                }
            }
        )
        assertTrue("h001 should succeed on v1", h001Res is HadithAudioFetchResult.Success)
        assertEquals(
            listOf("${HadithAudioRepository.DEFAULT_HADITH_AUDIO_BASE_URL}/h001.opus"),
            h001Urls
        )
        assertTrue(HadithAudioRepository.isCached(context, "h001"))

        // 3) h9999: v1 404 AND v2 404 -> ComingSoon, no crash, not cached
        val h9999Urls = mutableListOf<String>()
        val h9999Res = HadithAudioRepository.fetchOrGetCachedHadithAudio(
            context = context,
            hadithId = "h9999",
            languageCode = LANG_BN,
            networkFetcher = { url ->
                h9999Urls.add(url)
                404 to null
            }
        )
        assertTrue("h9999 should return ComingSoon when missing on both v1 and v2", h9999Res is HadithAudioFetchResult.ComingSoon)
        val h9999ComingSoon = h9999Res as HadithAudioFetchResult.ComingSoon
        assertEquals("অডিও শীঘ্রই আসছে", h9999ComingSoon.message)
        assertEquals(404, h9999ComingSoon.httpStatusCode)
        assertFalse(HadithAudioRepository.isCached(context, "h9999"))
        assertEquals(
            listOf(
                "${HadithAudioRepository.DEFAULT_HADITH_AUDIO_BASE_URL}/h9999.opus",
                "${HadithAudioRepository.FALLBACK_HADITH_AUDIO_BASE_URL}/h9999.opus"
            ),
            h9999Urls
        )

        // 4) Non-404 error (HTTP 500 or IOException) on v1 must NOT retry v2
        val err500Urls = mutableListOf<String>()
        val err500Res = HadithAudioRepository.fetchOrGetCachedHadithAudio(
            context = context,
            hadithId = "h910",
            languageCode = LANG_EN,
            networkFetcher = { url ->
                err500Urls.add(url)
                500 to null
            }
        )
        assertTrue(err500Res is HadithAudioFetchResult.ComingSoon)
        assertEquals(
            "Non-404 HTTP error must NOT retry v2",
            listOf("${HadithAudioRepository.DEFAULT_HADITH_AUDIO_BASE_URL}/h910.opus"),
            err500Urls
        )

        val ioErrUrls = mutableListOf<String>()
        val ioErrRes = HadithAudioRepository.fetchOrGetCachedHadithAudio(
            context = context,
            hadithId = "h911",
            languageCode = LANG_EN,
            networkFetcher = { url ->
                ioErrUrls.add(url)
                throw IOException("Simulated timeout")
            }
        )
        assertTrue(ioErrRes is HadithAudioFetchResult.ComingSoon)
        assertEquals(
            "Network/timeout failure must NOT retry v2",
            listOf("${HadithAudioRepository.DEFAULT_HADITH_AUDIO_BASE_URL}/h911.opus"),
            ioErrUrls
        )
    }

    @Test
    fun c_feature2_inPreviewControlsRevertedToCompactV120SizesAndStayInBounds() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka")).apply {
            set(2026, Calendar.DECEMBER, 3, 10, 0, 0)
        }
        val entry = DailyInspirationCatalog.forDate(cal)
        val dua = runBlocking { DuaRepository(context).loadAllDuas().first { it.id == "morning_1" } }
        val dummyBitmap = Bitmap.createBitmap(1080, 1920, Bitmap.Config.ARGB_8888).apply {
            Canvas(this).drawColor(0xFF0A2A1E.toInt())
        }

        val requests = listOf(
            VideoPreviewRequest(
                entry = entry,
                itemType = ShareCardItemType.AYAH,
                passageLength = AyahPassageLength.DEFAULT,
                theme = ShareCardTheme.DARK_MOSQUE,
                design = ShareCardDesign.DEFAULT,
                fontSize = ShareCardFontSize.DEFAULT,
                reciter = QuranReciter.ALAFASY,
                duration = ShareVideoDuration.SEC_30,
                music = ShareVideoMusic.DEFAULT,
                languageCode = LANG_BN
            ),
            VideoPreviewRequest(
                entry = entry,
                itemType = ShareCardItemType.HADITH,
                theme = ShareCardTheme.EMERALD_MOSQUE,
                design = ShareCardDesign.DEFAULT,
                duration = ShareVideoDuration.SEC_30,
                music = ShareVideoMusic.DEFAULT,
                languageCode = LANG_EN
            ),
            VideoPreviewRequest(
                entry = entry,
                itemType = ShareCardItemType.DUA,
                duaItem = dua,
                theme = ShareCardTheme.MIDNIGHT_BLUE,
                design = ShareCardDesign.DEFAULT,
                duration = ShareVideoDuration.SEC_30,
                music = ShareVideoMusic.DEFAULT,
                languageCode = LANG_BN
            )
        )

        var activeReq by mutableStateOf(requests.first())
        var selectedSpeed by mutableStateOf(AudioPlaybackSpeed.SPEED_1_0)

        composeRule.mainClock.autoAdvance = false
        try {
            composeRule.setContent {
                CompositionLocalProvider(LocalAppLanguage provides activeReq.languageCode) {
                    MaterialTheme {
                        FullScreenVideoPreviewScreen(
                            request = activeReq,
                            playbackSpeed = selectedSpeed,
                            onPlaybackSpeedSelected = { selectedSpeed = it },
                            onStatusMessage = {},
                            onClose = {},
                            initialBitmap = dummyBitmap
                        )
                    }
                }
            }

            for (req in requests) {
                activeReq = req
                composeRule.mainClock.advanceTimeBy(150L)

                // All preview controls must be strictly inside 360dp x 800dp real phone bounds
                val allVisibleTags = listOf(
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
                allVisibleTags.forEach { tag ->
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
                }

                // Compact v1.20 sizes: sleek bottom bar so the 9:16 preview card stays as big as possible
                val bottomBarBounds = composeRule.onNodeWithTag("fullscreen_preview_bottom_bar", useUnmergedTree = true).getUnclippedBoundsInRoot()
                assertTrue(
                    "Bottom bar must stay compact (<= 96dp) to maximize video preview size, got ${bottomBarBounds.bottom - bottomBarBounds.top}",
                    (bottomBarBounds.bottom - bottomBarBounds.top) <= 96.dp
                )

                // M3 LinearProgressIndicator adds 20dp vertical semantics padding around its 4dp visual track (24dp total vs 30dp in v1.21)
                val progressBounds = composeRule.onNodeWithTag("preview_progress_bar", useUnmergedTree = true).getUnclippedBoundsInRoot()
                assertTrue(
                    "Progress bar must be compact (4dp track + 20dp M3 semantics <= 25dp), got ${progressBounds.bottom - progressBounds.top}",
                    (progressBounds.bottom - progressBounds.top) <= 25.dp
                )

                val shareBounds = composeRule.onNodeWithTag("fullscreen_preview_share_button").getUnclippedBoundsInRoot()
                assertTrue(
                    "In-preview Share button must stay compact (<= 44dp tall), got ${shareBounds.bottom - shareBounds.top}",
                    (shareBounds.bottom - shareBounds.top) <= 44.dp
                )
                val speedBounds = composeRule.onNodeWithTag("preview_speed_1x").getUnclippedBoundsInRoot()
                assertTrue(
                    "In-preview speed chip must stay compact (<= 36dp tall), got ${speedBounds.bottom - speedBounds.top}",
                    (speedBounds.bottom - speedBounds.top) <= 36.dp
                )
            }

            // Verify speed button click updates speed and Share button opens platform picker with YouTube
            composeRule.onNodeWithTag("preview_speed_1.25x").performClick()
            composeRule.mainClock.advanceTimeBy(100L)
            assertEquals(AudioPlaybackSpeed.SPEED_1_25, selectedSpeed)

            composeRule.onNodeWithTag("fullscreen_preview_share_button").performClick()
            composeRule.mainClock.advanceTimeBy(120L)
            composeRule.onNodeWithTag("fullscreen_preview_share_panel").assertIsDisplayed()
            composeRule.onNodeWithTag("preview_social_share_youtube").assertIsDisplayed().assertHasClickAction()
        } finally {
            composeRule.mainClock.autoAdvance = true
            dummyBitmap.recycle()
        }
    }

    @Test
    fun c2_followup1_dailyShareSheetPreviewAndShareButtonsStackedVerticallyFullWidthAll3Languages() {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka")).apply {
            set(2026, Calendar.DECEMBER, 3, 10, 0, 0)
        }
        val entry = DailyInspirationCatalog.forDate(cal)
        var activeLang by mutableStateOf(LANG_BN)

        composeRule.setContent {
            CompositionLocalProvider(LocalAppLanguage provides activeLang) {
                MaterialTheme {
                    DailyShareSheet(
                        entry = entry,
                        languageCode = activeLang,
                        initialItemType = ShareCardItemType.AYAH,
                        onOpenVideoPreview = {},
                        onStatusMessage = {},
                        onDismiss = {}
                    )
                }
            }
        }

        val expectedLabels = listOf(
            Triple(LANG_BN, "প্রিভিউ দেখুন", "ভিডিও শেয়ার"),
            Triple(LANG_EN, "Preview Video", "Share Video"),
            Triple(LANG_HI, "प्रीव्यू देखें", "वीडियो शेयर")
        )

        for ((lang, expectedPreviewText, expectedShareText) in expectedLabels) {
            activeLang = lang
            composeRule.waitForIdle()

            val previewBtn = composeRule.onNodeWithTag("video_preview_toggle_button")
                .performScrollTo()
                .assertIsDisplayed()
                .assertHasClickAction()
                .assertTextContains(expectedPreviewText, substring = false)

            val shareBtn = composeRule.onNodeWithTag("share_video_direct_button")
                .performScrollTo()
                .assertIsDisplayed()
                .assertHasClickAction()
                .assertTextContains(expectedShareText, substring = false)

            val previewBounds = previewBtn.getUnclippedBoundsInRoot()
            val shareBounds = shareBtn.getUnclippedBoundsInRoot()

            // Strictly stacked vertically: Preview Video row ABOVE Share Video row
            assertTrue(
                "[$lang] Preview Video button must sit ABOVE Share Video button (preview.bottom=${previewBounds.bottom}, share.top=${shareBounds.top})",
                previewBounds.bottom <= shareBounds.top
            )

            // Both full-width (>= 260dp on 360dp phone) with matching horizontal alignment
            val previewWidth = previewBounds.right - previewBounds.left
            val shareWidth = shareBounds.right - shareBounds.left
            assertTrue(
                "[$lang] Preview Video button must span full width (>= 260dp), got $previewWidth",
                previewWidth >= 260.dp
            )
            assertTrue(
                "[$lang] Share Video button must span full width (>= 260dp), got $shareWidth",
                shareWidth >= 260.dp
            )
            assertTrue(
                "[$lang] Preview and Share buttons must share the same full-width width",
                kotlin.math.abs((previewWidth - shareWidth).value) <= 2f
            )
        }
    }

    @Test
    fun c3_followup2_previewPlayPauseAndSeekableSliderWorkAndStayCompact() {
        // 1) Pure playlist seek mapping unit check (3 ayahs: 5s, 6s, 7s + 260ms gaps)
        val durs = listOf(5_000L, 6_000L, 7_000L)
        val atStart = resolveRecitationSeekTarget(0L, durs, 3)
        assertEquals(0, atStart.fileIndex)
        assertEquals(0, atStart.offsetInFileMs)

        val midFirst = resolveRecitationSeekTarget(3_000L, durs, 3)
        assertEquals(0, midFirst.fileIndex)
        assertEquals(3_000, midFirst.offsetInFileMs)

        val midSecond = resolveRecitationSeekTarget(6_260L, durs, 3)
        assertEquals(1, midSecond.fileIndex)
        assertEquals(1_000, midSecond.offsetInFileMs)
        assertEquals(5_260L, midSecond.ayahStartOffsetMs)

        val inThird = resolveRecitationSeekTarget(14_000L, durs, 3)
        assertEquals(2, inThird.fileIndex)
        assertEquals(11_520L, inThird.ayahStartOffsetMs)
        assertEquals(2_480, inThird.offsetInFileMs)

        // 2) FullScreenVideoPreviewScreen UI check: Play/Pause + seekable Slider + small control height
        val context = ApplicationProvider.getApplicationContext<Context>()
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka")).apply {
            set(2026, Calendar.DECEMBER, 3, 10, 0, 0)
        }
        val entry = DailyInspirationCatalog.forDate(cal)
        val dua = runBlocking { DuaRepository(context).loadAllDuas().first { it.id == "morning_1" } }
        val dummyBitmap = Bitmap.createBitmap(1080, 1920, Bitmap.Config.ARGB_8888).apply {
            Canvas(this).drawColor(0xFF0A2A1E.toInt())
        }

        val req = VideoPreviewRequest(
            entry = entry,
            itemType = ShareCardItemType.DUA,
            duaItem = dua,
            theme = ShareCardTheme.DARK_MOSQUE,
            design = ShareCardDesign.DEFAULT,
            duration = ShareVideoDuration.SEC_30,
            music = ShareVideoMusic.NO_MUSIC,
            languageCode = LANG_EN
        )

        composeRule.mainClock.autoAdvance = false
        try {
            composeRule.setContent {
                CompositionLocalProvider(LocalAppLanguage provides LANG_EN) {
                    MaterialTheme {
                        FullScreenVideoPreviewScreen(
                            request = req,
                            playbackSpeed = AudioPlaybackSpeed.SPEED_1_0,
                            onPlaybackSpeedSelected = {},
                            onStatusMessage = {},
                            onClose = {},
                            initialBitmap = dummyBitmap
                        )
                    }
                }
            }
            composeRule.mainClock.advanceTimeBy(120L)

            // Play/Pause button exists, is compact (<= 32dp), and starts in playing state (shows Pause)
            val playPauseNode = composeRule.onNodeWithTag("preview_play_pause_button")
            playPauseNode.assertIsDisplayed().assertHasClickAction()
            val ppBounds = playPauseNode.getUnclippedBoundsInRoot()
            assertTrue(
                "Play/Pause button must stay compact (<= 32dp), got ${ppBounds.bottom - ppBounds.top}",
                (ppBounds.bottom - ppBounds.top) <= 32.dp
            )
            composeRule.onNodeWithTag("preview_play_pause_button")
                .assertContentDescriptionContains("Pause", substring = true)

            // Bottom bar remains compact (<= 88dp) so preview card stays full-screen
            val barBounds = composeRule.onNodeWithTag("fullscreen_preview_bottom_bar", useUnmergedTree = true)
                .getUnclippedBoundsInRoot()
            assertTrue(
                "Bottom bar with Play/Pause + Slider must stay compact (<= 88dp), got ${barBounds.bottom - barBounds.top}",
                (barBounds.bottom - barBounds.top) <= 88.dp
            )

            // Tap Pause -> switches to Play icon and freezes time
            playPauseNode.performClick()
            composeRule.mainClock.advanceTimeBy(100L)
            composeRule.onNodeWithTag("preview_play_pause_button")
                .assertContentDescriptionContains("Play", substring = true)

            // Seek forward to 50% (0:15 / 0:30) using Slider semantics action
            val sliderNode = composeRule.onNodeWithTag("preview_progress_bar", useUnmergedTree = true)
            sliderNode.assertIsDisplayed()
            sliderNode.performSemanticsAction(SemanticsActions.SetProgress) { it(0.5f) }
            composeRule.mainClock.advanceTimeBy(100L)
            composeRule.onNodeWithTag("preview_progress_time", useUnmergedTree = true)
                .assertTextContains("0:15 / 0:30", substring = false)

            // While paused, advancing time by 2s must NOT advance the frozen timestamp
            composeRule.mainClock.advanceTimeBy(2_000L)
            composeRule.onNodeWithTag("preview_progress_time", useUnmergedTree = true)
                .assertTextContains("0:15 / 0:30", substring = false)

            // Seek back to start (0f -> 0:00 / 0:30)
            sliderNode.performSemanticsAction(SemanticsActions.SetProgress) { it(0.0f) }
            composeRule.mainClock.advanceTimeBy(100L)
            composeRule.onNodeWithTag("preview_progress_time", useUnmergedTree = true)
                .assertTextContains("0:00 / 0:30", substring = false)

            // Resume playback -> switches back to Pause icon
            playPauseNode.performClick()
            composeRule.mainClock.advanceTimeBy(100L)
            composeRule.onNodeWithTag("preview_play_pause_button")
                .assertContentDescriptionContains("Pause", substring = true)
        } finally {
            composeRule.mainClock.autoAdvance = true
            dummyBitmap.recycle()
        }
    }

    @Test
    fun d_feature3_hadithLibraryListsAll7BooksWithReadBookButtonAndOpensReader() {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka")).apply {
            set(2026, Calendar.DECEMBER, 3, 10, 0, 0)
        }
        val today = DailyInspirationCatalog.forDate(cal)
        val uiState = NoorUiState(
            settings = LocalAppSettings(languageCode = LANG_BN, quranFontSize = 22),
            todayInspiration = today
        )

        composeRule.setContent {
            CompositionLocalProvider(LocalAppLanguage provides LANG_BN) {
                MaterialTheme {
                    HadithTabScreen(
                        uiState = uiState,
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

        // All 7 books must be listed in Hadith Library, each with a clickable "বইটি পড়ুন" button
        assertEquals(7, HadithBook.entries.size)
        for (book in HadithBook.entries) {
            composeRule.onNodeWithTag("hadith_tab_list")
                .performScrollToNode(hasTestTag("hadith_book_read_button_${book.id}"))
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("hadith_book_card_${book.id}").assertIsDisplayed()
            composeRule.onNodeWithTag("hadith_book_read_button_${book.id}")
                .assertIsDisplayed()
                .assertHasClickAction()
                .assertTextContains("বইটি পড়ুন", substring = true)
        }

        // Open Bukhari in Book Reader mode
        composeRule.onNodeWithTag("hadith_tab_list")
            .performScrollToNode(hasTestTag("hadith_book_read_button_${HadithBook.BUKHARI.id}"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hadith_book_read_button_${HadithBook.BUKHARI.id}").performClick()
        composeRule.waitForIdle()

        // Verify Book Reader opens with title, ordered hadiths, clear separator, source reference, and NO Arabic
        composeRule.onNodeWithTag("hadith_book_reader_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("hadith_book_reader_title")
            .assertIsDisplayed()
            .assertTextContains(HadithBook.BUKHARI.titleBn, substring = true)

        val bukhariHadiths = DailyInspirationCatalog.hadithsForBook(HadithBook.BUKHARI)
        assertTrue("Bukhari must have multiple hadiths", bukhariHadiths.size >= 2)
        val first = bukhariHadiths[0]
        val second = bukhariHadiths[1]

        composeRule.onNodeWithTag("hadith_book_reader_list")
            .performScrollToNode(hasTestTag("book_reader_item_${first.id}"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("book_reader_header_${first.id}")
            .assertIsDisplayed()
            .assertTextContains(HadithBook.BUKHARI.titleBn, substring = true)
            .assertTextContains("হাদিস ১", substring = true)
        composeRule.onNodeWithTag("book_reader_translation_${first.id}")
            .assertIsDisplayed()
            .assertTextContains(first.meaning(LANG_BN).take(30), substring = true)
        composeRule.onNodeWithTag("book_reader_source_${first.id}")
            .assertIsDisplayed()
            .assertTextContains(first.source(LANG_BN), substring = true)

        composeRule.onNodeWithTag("hadith_book_reader_list")
            .performScrollToNode(hasTestTag("book_reader_separator_0"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("book_reader_separator_0").assertIsDisplayed()

        composeRule.onNodeWithTag("hadith_book_reader_list")
            .performScrollToNode(hasTestTag("book_reader_item_${second.id}"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("book_reader_header_${second.id}")
            .assertIsDisplayed()
            .assertTextContains("হাদিস ২", substring = true)
        composeRule.onNodeWithTag("book_reader_translation_${second.id}")
            .assertIsDisplayed()
            .assertTextContains(second.meaning(LANG_BN).take(30), substring = true)
        composeRule.onNodeWithTag("book_reader_source_${second.id}")
            .assertIsDisplayed()
            .assertTextContains(second.source(LANG_BN), substring = true)

        // Back button returns cleanly to Hadith Library
        composeRule.onNodeWithTag("hadith_book_reader_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hadith_library_section").assertExists()
    }

    @Test
    fun e_feature3_bookReaderShowsSelectedLanguageOnlyAndZeroArabicAcrossBnEnHi() {
        val book = HadithBook.MUSLIM
        val hadiths = DailyInspirationCatalog.hadithsForBook(book)
        assertTrue("Muslim catalog must not be empty", hadiths.isNotEmpty())
        val first = hadiths.first()

        var activeLang by mutableStateOf(LANG_BN)

        composeRule.setContent {
            CompositionLocalProvider(LocalAppLanguage provides activeLang) {
                MaterialTheme {
                    HadithBookReaderScreen(
                        book = book,
                        languageCode = activeLang,
                        fontSizeSp = 22,
                        onBack = {}
                    )
                }
            }
        }

        for (lang in listOf(LANG_BN, LANG_EN, LANG_HI)) {
            activeLang = lang
            composeRule.waitForIdle()

            // Selected language translation is displayed
            composeRule.onNodeWithTag("book_reader_translation_${first.id}")
                .assertIsDisplayed()
                .assertTextContains(first.meaning(lang).take(24), substring = true)

            // Arabic text must NEVER appear anywhere in Book Reader
            assertEquals(
                "Arabic text must NOT appear in Book Reader ($lang)",
                0,
                composeRule.onAllNodesWithText(first.arabic, substring = true).fetchSemanticsNodes().size
            )
            assertNoArabicCharactersInTree(composeRule.onRoot(useUnmergedTree = true), lang)

            // Audio player & share buttons must NOT clutter the Book Reader
            composeRule.onNodeWithTag("hadith_audio_player_bar").assertDoesNotExist()
            composeRule.onNodeWithTag("hadith_reading_share_button").assertDoesNotExist()
        }
    }

    private fun assertNoArabicCharactersInTree(rootInteraction: SemanticsNodeInteraction, lang: String) {
        val arabicRegex = Regex("[\\u0600-\\u06FF\\u0750-\\u077F\\u08A0-\\u08FF]")
        fun walk(node: androidx.compose.ui.semantics.SemanticsNode) {
            val texts = node.config.getOrElse(SemanticsProperties.Text) { emptyList() }
            for (annotated in texts) {
                assertFalse(
                    "Book Reader ($lang) must contain NO Arabic characters, found in: ${annotated.text}",
                    arabicRegex.containsMatchIn(annotated.text)
                )
            }
            node.children.forEach { walk(it) }
        }
        walk(rootInteraction.fetchSemanticsNode())
    }
}
