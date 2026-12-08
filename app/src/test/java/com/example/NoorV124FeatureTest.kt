package com.example

import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.ui.screens.HadithBookReaderScreen
import com.example.util.AudioPlaybackSpeed
import com.example.util.DailyHadithItem
import com.example.util.DailyInspirationCatalog
import com.example.util.HadithAudioController
import com.example.util.HadithAudioFetchResult
import com.example.util.HadithAudioRepository
import com.example.util.HadithAudioState
import com.example.util.HadithBook
import com.example.util.LANG_BN
import com.example.util.LANG_EN
import com.example.util.LANG_HI
import com.example.util.LocalAppLanguage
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
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowMediaPlayer
import org.robolectric.shadows.util.DataSource
import java.io.File
import java.net.HttpURLConnection

/**
 * Comprehensive verification suite for Nur Bangla v1.24 (versionCode 25):
 * Book Reader Bangla narration audio — enabled ONLY for Sahih al-Bukhari in v1.24,
 * reusing existing HadithAudioRepository + HadithAudioController + HadithAudioPlayerBar.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h800dp-xxhdpi")
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class NoorV124FeatureTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val appContext: Context
        get() = ApplicationProvider.getApplicationContext()

    private fun findProjectRoot(): File =
        generateSequence(File(System.getProperty("user.dir") ?: ".")) { it.parentFile }
            .firstOrNull { File(it, "app/src/main/java/com/example/ui/screens/HadithBookReaderScreen.kt").exists() }
            ?: File(".")

    private fun containsArabicScript(text: String): Boolean =
        text.any { ch ->
            val code = ch.code
            (code in 0x0600..0x06FF) || (code in 0x0750..0x077F) || (code in 0xFB50..0xFDFF) || (code in 0xFE70..0xFEFF)
        }

    private fun assertNoArabicCharactersInTree(rootInteraction: SemanticsNodeInteraction, label: String) {
        fun walk(node: SemanticsNode) {
            val texts = buildList {
                node.config.getOrElseNullable(SemanticsProperties.Text) { null }?.forEach { add(it.text) }
                node.config.getOrElseNullable(SemanticsProperties.ContentDescription) { null }?.forEach { add(it) }
            }
            texts.forEach { t ->
                assertFalse("Unexpected Arabic script in Book Reader ($label): $t", containsArabicScript(t))
            }
            node.children.forEach { walk(it) }
        }
        walk(rootInteraction.fetchSemanticsNode())
    }

    private fun fakeOpusPayload(seed: Int): ByteArray =
        ByteArray(512) { idx -> ((idx + seed) % 251).toByte() }

    private fun awaitCondition(timeoutMs: Long = 3_000L, predicate: () -> Boolean) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
            if (predicate()) return
            Thread.sleep(25L)
        }
        Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
    }

    @Test
    fun a_v124VersionPackageMetadataPlayStoreAndBukhariOnlyFlag() {
        assertEquals("com.noorbangla.islam", BuildConfig.APPLICATION_ID)
        assertTrue(BuildConfig.VERSION_CODE >= 25)
        assertTrue(BuildConfig.VERSION_NAME.isNotBlank())

        val root = findProjectRoot()
        val metadataJson = File(root, "metadata.json").readText()
        assertTrue("metadata.json must reflect Nur Bangla", metadataJson.contains("নূর বাংলা"))

        // Standing rule: version.json stays untouched at code 9 / 1.8
        val versionJson = File(root, "version.json")
        if (versionJson.exists()) {
            val vText = versionJson.readText()
            assertFalse("version.json must not be bumped to 1.24", vText.contains("\"1.24\""))
        }

        // Play Store compliance: zero broad storage permissions
        val pkgInfo = appContext.packageManager.getPackageInfo(
            appContext.packageName,
            PackageManager.GET_PERMISSIONS
        )
        val perms = pkgInfo.requestedPermissions?.toSet().orEmpty()
        assertFalse(perms.contains("android.permission.READ_EXTERNAL_STORAGE"))
        assertFalse(perms.contains("android.permission.READ_MEDIA_IMAGES"))
        assertFalse(perms.contains("android.permission.READ_MEDIA_VIDEO"))

        // Standing rule: zero TTS engine, API key, or network TTS call in Hadith Book Reader / Audio
        val readerSrc = File(root, "app/src/main/java/com/example/ui/screens/HadithBookReaderScreen.kt").readText()
        val audioSrc = File(root, "app/src/main/java/com/example/util/HadithAudioManager.kt").readText()
        val vmSrc = File(root, "app/src/main/java/com/example/ui/NoorViewModel.kt").readText()
        assertFalse("Book Reader must not use TextToSpeech", readerSrc.contains("android.speech.tts"))
        assertFalse("HadithAudioManager must not use TextToSpeech", audioSrc.contains("android.speech.tts"))

        // Mutual exclusion check between Quran audio and Hadith audio in ViewModel
        assertTrue(vmSrc.contains("quranAudioController.stop()"))
        assertTrue(vmSrc.contains("hadithAudioController.stop()"))

        // One-line-per-book toggle: ONLY Sahih al-Bukhari enabled in v1.24; all other 6 books disabled
        assertTrue("Bukhari must have Book Reader audio enabled", HadithBook.BUKHARI.bookReaderAudioEnabled)
        val otherBooks = HadithBook.entries.filter { it != HadithBook.BUKHARI }
        assertEquals(6, otherBooks.size)
        otherBooks.forEach { book ->
            assertFalse(
                "${book.titleEn} must NOT have Book Reader audio enabled in v1.24",
                book.bookReaderAudioEnabled
            )
        }

        // Verify Bukhari catalog URLs match hadith-audio-v1 / hadith-audio-v2 convention
        val bukhariHadiths = DailyInspirationCatalog.hadithsForBook(HadithBook.BUKHARI)
        assertTrue("Bukhari must have hadiths in catalog", bukhariHadiths.size >= 100)
        val sample = bukhariHadiths.first()
        assertEquals(
            "https://github.com/ahmeddesignhouse-sys/nur-bangla-updates/releases/download/hadith-audio-v1/${sample.id.lowercase()}.opus",
            HadithAudioRepository.buildHadithAudioUrl(sample.id)
        )
        assertEquals(
            "https://github.com/ahmeddesignhouse-sys/nur-bangla-updates/releases/download/hadith-audio-v2/${sample.id.lowercase()}.opus",
            HadithAudioRepository.buildHadithAudioUrl(
                sample.id,
                HadithAudioRepository.FALLBACK_HADITH_AUDIO_BASE_URL
            )
        )
    }

    @Test
    fun b_bukhariBookReaderShowsBanglaAudioPlayButtonOnEveryRowAndNoArabic() {
        val bukhariHadiths = DailyInspirationCatalog.hadithsForBook(HadithBook.BUKHARI)
        val first = bukhariHadiths.first()
        val middle = bukhariHadiths[bukhariHadiths.size / 2]
        val last = bukhariHadiths.last()

        var activeLang by mutableStateOf(LANG_BN)
        var audioState by mutableStateOf(HadithAudioState())
        val clickedItems = mutableListOf<DailyHadithItem>()
        var toggledPlayPauseCount = 0
        var selectedSpeed: AudioPlaybackSpeed = AudioPlaybackSpeed.SPEED_1_0
        var stoppedCount = 0

        composeRule.setContent {
            CompositionLocalProvider(LocalAppLanguage provides activeLang) {
                MaterialTheme {
                    HadithBookReaderScreen(
                        book = HadithBook.BUKHARI,
                        languageCode = activeLang,
                        fontSizeSp = 20,
                        audioState = audioState,
                        onPlayHadithAudio = { item ->
                            clickedItems.add(item)
                            audioState = if (audioState.activeHadithId == item.id && audioState.isPlaying) {
                                audioState.copy(isPlaying = false)
                            } else {
                                HadithAudioState(
                                    activeHadithId = item.id,
                                    activeHadithSourceBn = item.sourceBn,
                                    activeHadithSourceEn = item.sourceEn,
                                    activeHadithSourceHi = item.sourceHi,
                                    isPlaying = true,
                                    playbackSpeed = selectedSpeed
                                )
                            }
                        },
                        onToggleHadithAudioPlayPause = {
                            toggledPlayPauseCount++
                            audioState = audioState.copy(isPlaying = !audioState.isPlaying)
                        },
                        onAudioPlaybackSpeedChanged = { speed ->
                            selectedSpeed = speed
                            audioState = audioState.copy(playbackSpeed = speed)
                        },
                        onStopHadithAudio = {
                            stoppedCount++
                            audioState = HadithAudioState(playbackSpeed = selectedSpeed)
                        },
                        onBack = {},
                        enableFullBukhariCatalog = false
                    )
                }
            }
        }

        // Verify first, middle, and last Bukhari hadiths all show a clickable "বাংলা অডিও" Play button
        listOf(first, middle, last).forEach { hadith ->
            composeRule.onNodeWithTag("hadith_book_reader_list")
                .performScrollToNode(hasTestTag("book_reader_item_${hadith.id}"))
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("book_reader_play_${hadith.id}")
                .assertIsDisplayed()
                .assertHasClickAction()
                .assertTextContains("বাংলা অডিও", substring = true)
        }

        // Scroll back to first hadith and verify Play -> Active Player Bar -> Speed -> Pause -> Close
        composeRule.onNodeWithTag("hadith_book_reader_list")
            .performScrollToNode(hasTestTag("book_reader_item_${first.id}"))
        composeRule.waitForIdle()

        // No player bar before playback starts
        composeRule.onNodeWithTag("hadith_audio_player_bar").assertDoesNotExist()

        // Tap Play on first hadith
        composeRule.onNodeWithTag("book_reader_play_${first.id}").performClick()
        composeRule.waitForIdle()
        assertEquals(first.id, clickedItems.last().id)
        composeRule.onNodeWithTag("hadith_audio_player_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("book_reader_play_${first.id}")
            .assertTextContains("বাংলা অডিও", substring = true)

        // Verify all 4 speed controls (0.75x / 1x / 1.25x / 1.5x) appear and work
        AudioPlaybackSpeed.entries.forEach { speed ->
            composeRule.onNodeWithTag("hadith_player_speed_${speed.label}")
                .assertIsDisplayed()
                .performClick()
            composeRule.waitForIdle()
            assertEquals(speed, selectedSpeed)
        }

        // Pause via player bar button
        composeRule.onNodeWithTag("hadith_player_play_pause_button").performClick()
        composeRule.waitForIdle()
        assertEquals(1, toggledPlayPauseCount)
        assertFalse(audioState.isPlaying)

        // Close player bar
        composeRule.onNodeWithTag("hadith_player_close_button").performClick()
        composeRule.waitForIdle()
        assertEquals(1, stoppedCount)
        composeRule.onNodeWithTag("hadith_audio_player_bar").assertDoesNotExist()

        // Verify translation-only and ZERO Arabic matn rendering across Bangla, English, and Hindi
        val second = bukhariHadiths[1]
        for (lang in listOf(LANG_BN, LANG_EN, LANG_HI)) {
            activeLang = lang
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("book_reader_translation_${first.id}")
                .assertIsDisplayed()
                .assertTextContains(first.meaning(lang).take(24), substring = true)
            assertEquals(
                "Arabic matn of first hadith must NEVER appear in Bukhari Book Reader ($lang)",
                0,
                composeRule.onAllNodesWithText(first.arabic, substring = true).fetchSemanticsNodes().size
            )
            assertEquals(
                "Arabic matn of second hadith must NEVER appear in Bukhari Book Reader ($lang)",
                0,
                composeRule.onAllNodesWithText(second.arabic, substring = true).fetchSemanticsNodes().size
            )
        }
        val readerSource = File(findProjectRoot(), "app/src/main/java/com/example/ui/screens/HadithBookReaderScreen.kt").readText()
        assertFalse("HadithBookReaderScreen must never render item.arabic", readerSource.contains("item.arabic"))
    }

    @Test
    fun c_otherSixBooksHaveZeroPlayButtonsAndNoAudioBarInBookReader() {
        val otherBooks = listOf(
            HadithBook.MUSLIM,
            HadithBook.ABU_DAWUD,
            HadithBook.TIRMIDHI,
            HadithBook.NASAI,
            HadithBook.IBN_MAJAH,
            HadithBook.MUWATTA
        )
        var currentBook by mutableStateOf(otherBooks.first())

        // Simulate an active audioState to verify other 6 books NEVER show audio bar or play pills
        val activeBukhari = DailyInspirationCatalog.hadithsForBook(HadithBook.BUKHARI).first()
        val simulatedActiveState = HadithAudioState(
            activeHadithId = activeBukhari.id,
            activeHadithSourceBn = activeBukhari.sourceBn,
            isPlaying = true
        )

        composeRule.setContent {
            CompositionLocalProvider(LocalAppLanguage provides LANG_BN) {
                MaterialTheme {
                    HadithBookReaderScreen(
                        book = currentBook,
                        languageCode = LANG_BN,
                        fontSizeSp = 20,
                        audioState = simulatedActiveState,
                        onBack = {}
                    )
                }
            }
        }

        otherBooks.forEach { book ->
            currentBook = book
            composeRule.waitForIdle()

            val first = DailyInspirationCatalog.hadithsForBook(book).first()
            composeRule.onNodeWithTag("book_reader_item_${first.id}").assertIsDisplayed()
            composeRule.onNodeWithTag("book_reader_play_${first.id}").assertDoesNotExist()
            composeRule.onNodeWithTag("hadith_audio_player_bar").assertDoesNotExist()
            assertEquals(
                "${book.titleEn} must NOT display any 'বাংলা অডিও' button in Book Reader",
                0,
                composeRule.onAllNodesWithText("বাংলা অডিও", substring = true).fetchSemanticsNodes().size
            )
        }
    }

    @Test
    fun d_bukhariAudioDownloadCacheFallbackPlayPauseSwitchSpeedAndOfflineReuse() {
        val bukhariHadiths = DailyInspirationCatalog.hadithsForBook(HadithBook.BUKHARI)
        val first = bukhariHadiths[0]
        val second = bukhariHadiths[1]

        // Clean cache directory before test
        val cacheDir = File(appContext.cacheDir, "hadith_audio")
        if (cacheDir.exists()) cacheDir.deleteRecursively()

        val firstFile = HadithAudioRepository.cacheFileFor(appContext, first.id)
        val secondFile = HadithAudioRepository.cacheFileFor(appContext, second.id)
        ShadowMediaPlayer.addMediaInfo(
            DataSource.toDataSource(firstFile.absolutePath),
            ShadowMediaPlayer.MediaInfo(4000, 0)
        )
        ShadowMediaPlayer.addMediaInfo(
            DataSource.toDataSource(secondFile.absolutePath),
            ShadowMediaPlayer.MediaInfo(5000, 0)
        )

        val requestedUrls = mutableListOf<String>()
        val controller = HadithAudioController(
            context = appContext,
            networkFetcher = { url ->
                requestedUrls.add(url)
                when {
                    // First hadith succeeds directly on hadith-audio-v1
                    url.endsWith("/hadith-audio-v1/${first.id.lowercase()}.opus") ->
                        HttpURLConnection.HTTP_OK to fakeOpusPayload(11)
                    // Second hadith 404s on v1 and succeeds on hadith-audio-v2 fallback
                    url.endsWith("/hadith-audio-v1/${second.id.lowercase()}.opus") ->
                        HttpURLConnection.HTTP_NOT_FOUND to null
                    url.endsWith("/hadith-audio-v2/${second.id.lowercase()}.opus") ->
                        HttpURLConnection.HTTP_OK to fakeOpusPayload(22)
                    else -> HttpURLConnection.HTTP_NOT_FOUND to null
                }
            }
        )

        try {
            // 1. Tap Play on first Bukhari hadith -> downloads, caches, and plays
            controller.playHadith(first, LANG_BN)
            awaitCondition { controller.state.value.isPlaying && controller.state.value.activeHadithId == first.id }

            assertTrue("First hadith should be playing", controller.state.value.isPlaying)
            assertFalse("First play should come from network download", controller.state.value.isFromCache)
            assertTrue("First hadith should now be cached on disk", HadithAudioRepository.isCached(appContext, first.id))
            assertEquals(1, requestedUrls.size)
            assertTrue(requestedUrls.first().contains("hadith-audio-v1/${first.id.lowercase()}.opus"))

            // 2. Pause and resume via tapping Play again on the same hadith
            controller.playHadith(first, LANG_BN)
            assertFalse("Second tap on active hadith must pause", controller.state.value.isPlaying)
            controller.playHadith(first, LANG_BN)
            assertTrue("Third tap on active hadith must resume", controller.state.value.isPlaying)

            // 3. Apply all speed options (0.75x / 1x / 1.25x / 1.5x)
            AudioPlaybackSpeed.entries.forEach { speed ->
                controller.setPlaybackSpeed(speed)
                assertEquals(speed, controller.state.value.playbackSpeed)
            }

            // 4. Tap Play on second Bukhari hadith -> stops first, retries v1->v2 on 404, caches & plays second
            controller.playHadith(second, LANG_BN)
            awaitCondition { controller.state.value.isPlaying && controller.state.value.activeHadithId == second.id }

            assertEquals(second.id, controller.state.value.activeHadithId)
            assertTrue("Second hadith should now be playing", controller.state.value.isPlaying)
            assertTrue("Second hadith should be cached on disk", HadithAudioRepository.isCached(appContext, second.id))
            assertEquals(3, requestedUrls.size) // 1 for first + 2 for second (v1 404 + v2 200)
            assertTrue(requestedUrls[1].contains("hadith-audio-v1/${second.id.lowercase()}.opus"))
            assertTrue(requestedUrls[2].contains("hadith-audio-v2/${second.id.lowercase()}.opus"))

            // 5. Stop and replay first hadith -> plays OFFLINE from cache with ZERO network calls
            val callsBeforeOfflineReplay = requestedUrls.size
            controller.stop()
            assertFalse(controller.state.value.isActive)

            controller.playHadith(first, LANG_BN)
            awaitCondition { controller.state.value.isPlaying && controller.state.value.activeHadithId == first.id }

            assertTrue("Cached hadith must play offline", controller.state.value.isPlaying)
            assertTrue("Cached hadith must report isFromCache = true", controller.state.value.isFromCache)
            assertEquals(
                "Offline replay of cached audio must make ZERO network requests",
                callsBeforeOfflineReplay,
                requestedUrls.size
            )

            // 6. Also verify direct repository fetch returns cached file with zero network calls
            var extraNetworkCalls = 0
            val repoResult = runBlocking {
                HadithAudioRepository.fetchOrGetCachedHadithAudio(
                    context = appContext,
                    hadithId = second.id,
                    languageCode = LANG_BN,
                    networkFetcher = {
                        extraNetworkCalls++
                        HttpURLConnection.HTTP_INTERNAL_ERROR to null
                    }
                )
            }
            assertTrue(repoResult is HadithAudioFetchResult.Success)
            assertTrue((repoResult as HadithAudioFetchResult.Success).fromCache)
            assertEquals(0, extraNetworkCalls)
        } finally {
            controller.release()
        }
    }
}
