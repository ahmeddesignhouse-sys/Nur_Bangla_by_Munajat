package com.example

import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.Ayah
import com.example.data.model.Surah
import com.example.ui.NoorUiState
import com.example.ui.components.DailyShareSheet
import com.example.ui.screens.FullScreenVideoPreviewScreen
import com.example.ui.screens.HadithBookReaderScreen
import com.example.ui.screens.QuranSearchScreen
import com.example.ui.screens.VideoPreviewRequest
import com.example.ui.screens.buildReaderAyahPassage
import com.example.ui.screens.buildReaderShareEntry
import com.example.ui.screens.buildReaderSurahPassage
import com.example.util.AudioPlaybackSpeed
import com.example.util.AyahPassageLength
import com.example.util.BukhariCatalogDownloadPayload
import com.example.util.BukhariFullCatalogRepository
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
import com.example.util.QuranReciter
import com.example.util.ShareCardDesign
import com.example.util.ShareCardFontSize
import com.example.util.ShareCardItemType
import com.example.util.ShareCardTheme
import com.example.util.ShareCardVideoGenerator
import com.example.util.ShareVideoDuration
import com.example.util.ShareVideoMusic
import com.example.util.SocialSharePlatform
import com.example.util.VideoDurationLimitExceededException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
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
import java.io.ByteArrayInputStream
import java.io.File
import java.net.HttpURLConnection
import java.util.Calendar

/**
 * Comprehensive verification suite for Nur Bangla v1.25 (versionCode 26):
 * 1. Preview playback speed + custom speed input applied to exported MP4 (audio + scrolling text).
 * 2. Share a Surah or individual ayah directly from the Quran reader via DailyShareSheet.
 * 3. Strict 60-second maximum video export limit with upfront notice and fail-fast guard.
 * 4. Full Sahih al-Bukhari (7,563 hadiths) download-on-demand + offline cache, 8-release audio URLs,
 *    34 no-Bangla entries ("text নেই" with no Play button), intro headings, and Hindi->English fallback.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h800dp-xxhdpi")
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class NoorV125FeatureTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val appContext: Context
        get() = ApplicationProvider.getApplicationContext()

    private fun findProjectRoot(): File =
        generateSequence(File(System.getProperty("user.dir") ?: ".")) { it.parentFile }
            .firstOrNull { File(it, "app/src/main/java/com/example/util/BukhariFullCatalogRepository.kt").exists() }
            ?: File(".")

    private fun sampleSurah(ayahCount: Int = 4): Surah {
        val ayahs = (1..ayahCount).map { num ->
            Ayah(
                number = num,
                arabic = "قُلْ هُوَ اللَّهُ أَحَدٌ ﴿$num﴾ اللَّهُ الصَّمَدُ لَمْ يَلِدْ وَلَمْ يُولَدْ",
                bangla = "বলুন, তিনি আল্লাহ, এক ও অদ্বিতীয় (আয়াত $num)।",
                english = "Say, He is Allah, the One and Only (Ayah $num).",
                juz = 30,
                page = 604
            )
        }
        return Surah(
            number = 112,
            nameArabic = "الإخلاص",
            nameBangla = "আল-ইখলাস",
            nameEnglish = "Al-Ikhlas",
            revelationTypeBn = "মাক্কী",
            revelationTypeEn = "Meccan",
            totalAyahs = ayahCount,
            ayahs = ayahs
        )
    }

    private fun longSurahFor60sTest(ayahCount: Int = 18): Surah {
        val ayahs = (1..ayahCount).map { num ->
            Ayah(
                number = num,
                arabic = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ لَهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ($num)",
                bangla = "আল্লাহ, তিনি ব্যতীত কোনো সত্য উপাস্য নেই। তিনি চিরঞ্জীব ও সবকিছুর ধারক (আয়াত $num)।",
                english = "Allah - there is no deity except Him, the Ever-Living, the Sustainer of all existence (Ayah $num).",
                juz = 3,
                page = 42
            )
        }
        return Surah(
            number = 2,
            nameArabic = "البقرة",
            nameBangla = "আল-বাকারা",
            nameEnglish = "Al-Baqarah",
            revelationTypeBn = "মাদানী",
            revelationTypeEn = "Medinan",
            totalAyahs = ayahCount,
            ayahs = ayahs
        )
    }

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
    fun a_v125VersionMetadataComplianceAndDownloadOnDemandOnly() {
        assertEquals("com.noorbangla.islam", BuildConfig.APPLICATION_ID)
        assertEquals(26, BuildConfig.VERSION_CODE)
        assertEquals("1.25", BuildConfig.VERSION_NAME)

        val root = findProjectRoot()
        val metadataJson = File(root, "metadata.json").readText()
        assertTrue("metadata.json must reflect নূর বাংলা V1.25", metadataJson.contains("নূর বাংলা V1.25"))

        val versionJson = File(root, "version.json")
        if (versionJson.exists()) {
            val vText = versionJson.readText()
            assertFalse("version.json must NOT be bumped to 1.25", vText.contains("\"1.25\""))
        }

        // Full Bukhari catalog must NEVER be bundled inside APK assets
        assertFalse(
            "bukhari_catalog.json must be download-on-demand, never bundled in APK assets",
            File(root, "app/src/main/assets/bukhari_catalog.json").exists()
        )

        // Play Store compliance: no broad storage permissions
        val pkgInfo = appContext.packageManager.getPackageInfo(
            appContext.packageName,
            PackageManager.GET_PERMISSIONS
        )
        val perms = pkgInfo.requestedPermissions?.toSet().orEmpty()
        assertFalse(perms.contains("android.permission.READ_EXTERNAL_STORAGE"))
        assertFalse(perms.contains("android.permission.READ_MEDIA_IMAGES"))
        assertFalse(perms.contains("android.permission.READ_MEDIA_VIDEO"))

        // Zero TTS and zero copyright-avoidance framing
        val checkedFiles = listOf(
            "app/src/main/java/com/example/ui/screens/FullScreenVideoPreviewScreen.kt",
            "app/src/main/java/com/example/ui/components/DailyShareSheet.kt",
            "app/src/main/java/com/example/util/ShareCardVideoGenerator.kt",
            "app/src/main/java/com/example/util/BukhariFullCatalogRepository.kt",
            "app/src/main/java/com/example/ui/screens/HadithBookReaderScreen.kt"
        )
        checkedFiles.forEach { rel ->
            val src = File(root, rel).readText()
            assertFalse("$rel must never use android.speech.tts", src.contains("android.speech.tts"))
            assertFalse("$rel must never present speed as copyright avoidance", src.contains("copyright", ignoreCase = true))
        }
    }

    @Test
    fun b_previewCustomSpeedAndExportAudioTextTimeScaling() {
        // Custom speed parsing (ASCII, Bangla digits, suffix x, bounds)
        assertEquals(0.95f, AudioPlaybackSpeed.parseCustomSpeed("0.95")!!, 0.001f)
        assertEquals(0.95f, AudioPlaybackSpeed.parseCustomSpeed("0.95x")!!, 0.001f)
        assertEquals(0.95f, AudioPlaybackSpeed.parseCustomSpeed("০.৯৫")!!, 0.001f)
        assertEquals(1.25f, AudioPlaybackSpeed.parseCustomSpeed("1.25X")!!, 0.001f)
        assertNull(AudioPlaybackSpeed.parseCustomSpeed("0.20"))
        assertNull(AudioPlaybackSpeed.parseCustomSpeed("3.50"))
        assertNull(AudioPlaybackSpeed.parseCustomSpeed("abc"))
        assertEquals("0.95x", AudioPlaybackSpeed.formatSpeedLabel(0.95f))
        assertEquals("1.25x", AudioPlaybackSpeed.formatSpeedLabel(1.25f))
        assertEquals("1x", AudioPlaybackSpeed.formatSpeedLabel(1.0f))

        // Scrolling text per-ayah duration scaling
        val rawDurations = listOf(10_000L, 20_000L)
        val scaledFast = ShareCardVideoGenerator.computeSpeedScaledAyahDurationsMs(rawDurations, 1.25f)
        assertEquals(listOf(8_000L, 16_000L), scaledFast)
        val scaledSlow = ShareCardVideoGenerator.computeSpeedScaledAyahDurationsMs(rawDurations, 0.95f)
        assertEquals(10_526L, scaledSlow[0])
        assertEquals(21_053L, scaledSlow[1])

        // WSOLA stereo PCM audio time-scaling (1 second @ 44.1kHz stereo = 88,200 shorts)
        val oneSecFrames = ShareCardVideoGenerator.TARGET_SAMPLE_RATE
        val pcm = ShortArray(oneSecFrames * ShareCardVideoGenerator.TARGET_CHANNELS) { idx ->
            (kotlin.math.sin(idx * 0.05) * 12_000.0).toInt().toShort()
        }
        val pcmFast = ShareCardVideoGenerator.timeScaleStereoPcm(pcm, 1.25f)
        val expectedFastSamples = (oneSecFrames / 1.25).toInt() * 2
        assertTrue(
            "1.25x PCM length should be ~80% of 1x (got ${pcmFast.size}, expected ~$expectedFastSamples)",
            kotlin.math.abs(pcmFast.size - expectedFastSamples) <= 4
        )
        val pcmCustom = ShareCardVideoGenerator.timeScaleStereoPcm(pcm, 0.95f)
        val expectedCustomSamples = (oneSecFrames / 0.95).toInt() * 2
        assertTrue(
            "0.95x PCM length should be ~105.3% of 1x (got ${pcmCustom.size}, expected ~$expectedCustomSamples)",
            kotlin.math.abs(pcmCustom.size - expectedCustomSamples) <= 4
        )
        assertEquals(pcm.size, ShareCardVideoGenerator.timeScaleStereoPcm(pcm, 1.0f).size)

        // Speed tag invalidates cached MP4 filename across speeds
        val fn1x = ShareCardVideoGenerator.buildVideoOutputFilename(
            dateKey = "2026-04-01",
            itemType = ShareCardItemType.AYAH,
            durationSeconds = 30,
            music = ShareVideoMusic.DEFAULT,
            volumePercent = 30,
            hasRecitation = true,
            playbackSpeedRate = 1.0f
        )
        val fn095 = ShareCardVideoGenerator.buildVideoOutputFilename(
            dateKey = "2026-04-01",
            itemType = ShareCardItemType.AYAH,
            durationSeconds = 30,
            music = ShareVideoMusic.DEFAULT,
            volumePercent = 30,
            hasRecitation = true,
            playbackSpeedRate = 0.95f
        )
        val fn125 = ShareCardVideoGenerator.buildVideoOutputFilename(
            dateKey = "2026-04-01",
            itemType = ShareCardItemType.AYAH,
            durationSeconds = 30,
            music = ShareVideoMusic.DEFAULT,
            volumePercent = 30,
            hasRecitation = true,
            playbackSpeedRate = 1.25f
        )
        assertTrue(fn1x.contains("_spd100"))
        assertTrue(fn095.contains("_spd95"))
        assertTrue(fn125.contains("_spd125"))
        assertNotEquals(fn1x, fn095)
        assertNotEquals(fn1x, fn125)

        // Compose UI test: custom speed input inside FullScreenVideoPreviewScreen
        val entry = DailyInspirationCatalog.forDate(Calendar.getInstance())
        var capturedRate = 1.0f
        val previewBitmap = android.graphics.Bitmap.createBitmap(16, 16, android.graphics.Bitmap.Config.ARGB_8888)
        composeRule.mainClock.autoAdvance = false
        try {
            composeRule.setContent {
                CompositionLocalProvider(LocalAppLanguage provides LANG_BN) {
                    MaterialTheme {
                        FullScreenVideoPreviewScreen(
                            request = VideoPreviewRequest(
                                entry = entry,
                                itemType = ShareCardItemType.HADITH,
                                duration = ShareVideoDuration.SEC_30,
                                music = ShareVideoMusic.NO_MUSIC,
                                playbackSpeed = AudioPlaybackSpeed.SPEED_1_0,
                                playbackSpeedRate = 1.0f,
                                languageCode = LANG_BN
                            ),
                            onPlaybackSpeedRateSelected = { capturedRate = it },
                            onStatusMessage = {},
                            onClose = {},
                            initialBitmap = previewBitmap
                        )
                    }
                }
            }
            composeRule.mainClock.advanceTimeBy(100L)
            composeRule.onNodeWithTag("preview_speed_custom_chip").assertIsDisplayed().performClick()
            composeRule.mainClock.advanceTimeBy(100L)
            composeRule.onNodeWithTag("preview_custom_speed_panel").assertIsDisplayed()
            composeRule.onNodeWithTag("preview_custom_speed_input").performTextInput("0.95")
            composeRule.mainClock.advanceTimeBy(50L)
            composeRule.onNodeWithTag("preview_custom_speed_apply").performClick()
            composeRule.mainClock.advanceTimeBy(100L)

            assertEquals(0.95f, capturedRate, 0.001f)
            composeRule.onNodeWithTag("preview_speed_custom_chip").assertTextContains("0.95x", substring = true)
        } finally {
            composeRule.mainClock.autoAdvance = true
            previewBitmap.recycle()
        }
    }

    @Test
    fun c_quranReaderSingleAyahAndWholeSurahShareViaDailyShareSheet() {
        val surah = sampleSurah(ayahCount = 4)
        val dailyEntry = DailyInspirationCatalog.forDate(Calendar.getInstance())

        // Verify pure helper output obeys single-item + Hijri title + YouTube-video-only rules
        val singleAyahPassage = buildReaderAyahPassage(surah, surah.ayahs[1])
        assertEquals(1, singleAyahPassage.ayahs.size)
        assertEquals(112, singleAyahPassage.surahNumber)
        assertEquals(2, singleAyahPassage.startAyahNumber)
        assertEquals(2, singleAyahPassage.endAyahNumber)
        val singleEntry = buildReaderShareEntry(singleAyahPassage, baseEntry = dailyEntry)
        val titleBn = singleEntry.formatShareTitle(
            itemType = ShareCardItemType.AYAH,
            lang = LANG_BN,
            ayahPassageOverride = singleAyahPassage
        )
        assertTrue("Title must start with app name", titleBn.startsWith("নূর বাংলা আজকের আয়াত — কুরআন"))
        assertTrue("Title must include Surah name & Ayah 2", titleBn.contains("আল-ইখলাস") && titleBn.contains("২"))
        assertTrue("Title must include Hijri date", titleBn.contains(dailyEntry.hijriDateBn))
        val shareText = singleEntry.formatShareText(
            itemType = ShareCardItemType.AYAH,
            lang = LANG_BN,
            ayahPassageOverride = singleAyahPassage
        )
        assertTrue("Caption must include selected ayah translation", shareText.contains("আয়াত 2"))
        assertFalse("Caption must NOT mix another ayah from Surah", shareText.contains("আয়াত 3"))
        assertFalse("Still image share must NEVER show YouTube", SocialSharePlatform.availableFor(isVideo = false, itemType = ShareCardItemType.AYAH).contains(SocialSharePlatform.YOUTUBE))
        assertTrue("Video share must include YouTube", SocialSharePlatform.availableFor(isVideo = true, itemType = ShareCardItemType.AYAH).contains(SocialSharePlatform.YOUTUBE))

        // Compose UI test: open Surah in QuranSearchScreen -> per-ayah share & whole-Surah share
        val uiState = NoorUiState(
            surahs = listOf(surah),
            todayInspiration = dailyEntry
        )
        composeRule.setContent {
            CompositionLocalProvider(LocalAppLanguage provides LANG_BN) {
                MaterialTheme {
                    QuranSearchScreen(
                        uiState = uiState,
                        onSearchChanged = {},
                        onToggleBookmark = { _, _, _, _ -> },
                        onQuranDarkModeChanged = {},
                        onQuranFontSizeChanged = {},
                        onPlaySurahAudio = {},
                        onPlayAyahAudio = { _, _ -> },
                        onToggleAudioPlayPause = {},
                        onNextAudioAyah = {},
                        onPreviousAudioAyah = {},
                        onStopAudio = {},
                        onToggleAyahReadToday = { _, _ -> }
                    )
                }
            }
        }
        composeRule.waitForIdle()

        // Open Surah Al-Ikhlas reader
        composeRule.onNodeWithTag("surah_card_112").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Whole-Surah share button in reader header + per-ayah share button on Ayah 1
        composeRule.onNodeWithTag("reader_share_surah_button").assertIsDisplayed().assertHasClickAction()
        composeRule.onNodeWithTag("ayah_share_112_1").assertIsDisplayed().assertHasClickAction()

        // 1. Tap single-ayah Share on Ayah 1 -> DailyShareSheet opens locked to ONLY that 1 ayah
        composeRule.onNodeWithTag("ayah_share_112_1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("share_item_reader_ayah_badge").assertIsDisplayed()
        composeRule.onNodeWithText("আল-ইখলাস ১", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("১টি আয়াত", substring = true).assertIsDisplayed()
        composeRule.onNodeWithTag("share_item_type_selector").assertDoesNotExist()
        composeRule.onNodeWithTag("reader_surah_range_selector").assertDoesNotExist()

        // Re-verify whole-Surah passage builder for range selection
        val fullSurahPassage = buildReaderSurahPassage(surah)
        assertEquals(4, fullSurahPassage.ayahs.size)
        assertEquals(1, fullSurahPassage.startAyahNumber)
        assertEquals(4, fullSurahPassage.endAyahNumber)
        val rangePassage = buildReaderSurahPassage(surah, startAyah = 1, endAyah = 3)
        assertEquals(3, rangePassage.ayahs.size)
        assertEquals(3, rangePassage.endAyahNumber)
    }

    @Test
    fun d_sixtySecondMaximumVideoLimitUpfrontNoticeAndFailFast() {
        val shortSurah = sampleSurah(ayahCount = 1)
        val longSurah = longSurahFor60sTest(ayahCount = 18)
        val shortPassage = buildReaderSurahPassage(shortSurah)
        val longPassage = buildReaderSurahPassage(longSurah)

        // 1. Pure upfront evaluation check
        val shortCheck = ShareCardVideoGenerator.evaluateExportVideoDuration(
            requestedSeconds = 30,
            itemType = ShareCardItemType.AYAH,
            playbackSpeedRate = 1.0f,
            passage = shortPassage,
            passageLength = AyahPassageLength.ONE
        )
        assertFalse("Single short ayah must fit inside 60s", shortCheck.exceedsLimit)
        assertTrue(shortCheck.estimatedSeconds <= 60)

        val longCheck = ShareCardVideoGenerator.evaluateExportVideoDuration(
            requestedSeconds = 60,
            itemType = ShareCardItemType.AYAH,
            playbackSpeedRate = 1.0f,
            passage = longPassage,
            passageLength = AyahPassageLength.ONE
        )
        assertTrue("18-ayah passage must exceed 60s limit upfront", longCheck.exceedsLimit)
        assertTrue("Estimated seconds must be > 60 (got ${longCheck.estimatedSeconds})", longCheck.estimatedSeconds > 60)

        // 60s music video slowed to 0.75x -> 80s > 60s -> fail-fast BEFORE MediaCodec
        val slow60Check = ShareCardVideoGenerator.evaluateExportVideoDuration(
            requestedSeconds = 60,
            itemType = ShareCardItemType.HADITH,
            playbackSpeedRate = 0.75f
        )
        assertTrue("60s slowed to 0.75x (80s) must exceed 60s limit", slow60Check.exceedsLimit)

        val bmp = android.graphics.Bitmap.createBitmap(16, 16, android.graphics.Bitmap.Config.ARGB_8888)
        val mp4Res = ShareCardVideoGenerator.generateVideoMp4(
            context = appContext,
            cardBitmap = bmp,
            dateKey = "2026-04-01",
            duration = ShareVideoDuration.SEC_60,
            music = ShareVideoMusic.NO_MUSIC,
            volumePercent = 30,
            itemType = ShareCardItemType.HADITH,
            playbackSpeedRate = 0.75f
        )
        assertTrue("generateVideoMp4 must fail fast when > 60s", mp4Res.isFailure)
        assertTrue(
            "Failure exception must be VideoDurationLimitExceededException",
            mp4Res.exceptionOrNull() is VideoDurationLimitExceededException
        )

        // 2. Compose UI upfront notice inside DailyShareSheet
        val entry = buildReaderShareEntry(longPassage)
        var statusMsg: String? = null
        composeRule.setContent {
            CompositionLocalProvider(LocalAppLanguage provides LANG_BN) {
                MaterialTheme {
                    DailyShareSheet(
                        entry = entry,
                        languageCode = LANG_BN,
                        initialItemType = ShareCardItemType.AYAH,
                        fixedAyahPassage = longPassage,
                        readerSurah = longSurah,
                        onStatusMessage = { statusMsg = it },
                        onDismiss = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("video_duration_limit_notice")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("১ মিনিটের", substring = true).assertIsDisplayed()

        composeRule.onNodeWithTag("share_video_direct_button")
            .performScrollTo()
            .performClick()
        composeRule.waitForIdle()
        assertTrue(
            "Clicking Share Video over 60s must immediately notify user without rendering",
            statusMsg?.contains("৬০ সেকেন্ড") == true || statusMsg?.contains("১ মিনিট") == true
        )
    }

    @Test
    fun d2_previewScreenShowsUpfront60sLimitNoticeForOver60sPassage() {
        val longSurah = longSurahFor60sTest(ayahCount = 18)
        val longPassage = buildReaderSurahPassage(longSurah)
        val entry = buildReaderShareEntry(longPassage)

        val previewBitmap = android.graphics.Bitmap.createBitmap(16, 16, android.graphics.Bitmap.Config.ARGB_8888)
        composeRule.mainClock.autoAdvance = false
        try {
            composeRule.setContent {
                CompositionLocalProvider(LocalAppLanguage provides LANG_BN) {
                    MaterialTheme {
                        FullScreenVideoPreviewScreen(
                            request = VideoPreviewRequest(
                                entry = entry,
                                itemType = ShareCardItemType.AYAH,
                                fixedAyahPassage = longPassage,
                                duration = ShareVideoDuration.SEC_60,
                                music = ShareVideoMusic.NO_MUSIC,
                                playbackSpeedRate = 1.0f,
                                languageCode = LANG_BN
                            ),
                            onStatusMessage = {},
                            onClose = {},
                            initialBitmap = previewBitmap
                        )
                    }
                }
            }
            composeRule.mainClock.advanceTimeBy(120L)
            composeRule.onNodeWithTag("preview_duration_limit_notice").assertIsDisplayed()
            composeRule.onNodeWithText("৬০ সেকেন্ড", substring = true).assertIsDisplayed()
        } finally {
            composeRule.mainClock.autoAdvance = true
            previewBitmap.recycle()
        }
    }

    @Test
    fun e_fullBukhari7563CatalogDownloadCacheOfflineAnd8ReleaseAudioUrls() = runBlocking {
        // 1. Verify exact 8-release URL mapping across the full 1..7563 range
        val expectedSpotChecks = listOf(
            1 to "https://github.com/ahmeddesignhouse-sys/nur-bangla-updates/releases/download/hadith-audio-bukhari-1/bukhari-1.opus",
            945 to "https://github.com/ahmeddesignhouse-sys/nur-bangla-updates/releases/download/hadith-audio-bukhari-1/bukhari-945.opus",
            946 to "https://github.com/ahmeddesignhouse-sys/nur-bangla-updates/releases/download/hadith-audio-bukhari-2/bukhari-946.opus",
            1000 to "https://github.com/ahmeddesignhouse-sys/nur-bangla-updates/releases/download/hadith-audio-bukhari-2/bukhari-1000.opus",
            2000 to "https://github.com/ahmeddesignhouse-sys/nur-bangla-updates/releases/download/hadith-audio-bukhari-3/bukhari-2000.opus",
            3000 to "https://github.com/ahmeddesignhouse-sys/nur-bangla-updates/releases/download/hadith-audio-bukhari-4/bukhari-3000.opus",
            4000 to "https://github.com/ahmeddesignhouse-sys/nur-bangla-updates/releases/download/hadith-audio-bukhari-5/bukhari-4000.opus",
            5000 to "https://github.com/ahmeddesignhouse-sys/nur-bangla-updates/releases/download/hadith-audio-bukhari-6/bukhari-5000.opus",
            6000 to "https://github.com/ahmeddesignhouse-sys/nur-bangla-updates/releases/download/hadith-audio-bukhari-7/bukhari-6000.opus",
            7000 to "https://github.com/ahmeddesignhouse-sys/nur-bangla-updates/releases/download/hadith-audio-bukhari-8/bukhari-7000.opus",
            7563 to "https://github.com/ahmeddesignhouse-sys/nur-bangla-updates/releases/download/hadith-audio-bukhari-8/bukhari-7563.opus"
        )
        expectedSpotChecks.forEach { (num, expectedUrl) ->
            assertEquals(expectedUrl, HadithAudioRepository.buildBukhariAudioUrl(num))
            assertEquals(expectedUrl, HadithAudioRepository.buildHadithAudioUrl("bukhari-$num"))
        }

        // 2. Verify exact 34 no-Bangla numbers
        assertEquals(34, HadithAudioRepository.BUKHARI_NO_BANGLA_NUMBERS.size)
        listOf(183, 221, 875, 1246, 1956, 3955, 5710, 6074, 7050).forEach { n ->
            assertTrue("Number $n must be in BUKHARI_NO_BANGLA_NUMBERS", HadithAudioRepository.isBukhariNoBanglaNumber(n))
        }
        assertFalse(HadithAudioRepository.isBukhariNoBanglaNumber(1))
        assertFalse(HadithAudioRepository.isBukhariNoBanglaNumber(7563))

        // 3. Build a full 7,563-entry JSON payload and test download ONCE -> cache -> offline reload
        val jsonBytes = buildString(1_800_000) {
            append('[')
            for (n in 1..7563) {
                if (n > 1) append(',')
                val isNoBn = n in HadithAudioRepository.BUKHARI_NO_BANGLA_NUMBERS
                val bnVal = if (isNoBn) "" else "বুখারী হাদিস নম্বর $n এর বাংলা অনুবাদ।"
                val hiVal = if (n % 2 == 0) "" else "बुखारी हदीस $n का हिंदी अनुवाद।"
                val introVal = if (n == 1) "ওহীর সূচনা অধ্যায়" else ""
                append("{\"number\":$n,\"bangla\":\"$bnVal\",\"english\":\"Bukhari hadith $n English text.\",\"hindi\":\"$hiVal\",\"arabic\":\"إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ\",\"intro\":\"$introVal\"}")
            }
            append(']')
        }.toByteArray(Charsets.UTF_8)

        // Clean cache before test
        BukhariFullCatalogRepository.clearMemoryCache()
        BukhariFullCatalogRepository.cacheFile(appContext).delete()
        assertFalse(BukhariFullCatalogRepository.isCached(appContext))

        try {
            var downloadCalls = 0
            var requestedUrl: String? = null
            val firstLoad = BukhariFullCatalogRepository.loadOrDownloadFullBukhari(
                context = appContext,
                networkFetcher = { url ->
                    downloadCalls += 1
                    requestedUrl = url
                    BukhariCatalogDownloadPayload(
                        inputStream = ByteArrayInputStream(jsonBytes),
                        contentLengthBytes = jsonBytes.size.toLong()
                    )
                }
            )
            assertTrue("First load must succeed", firstLoad.isSuccess)
            assertEquals(BukhariFullCatalogRepository.BUKHARI_CATALOG_URL, requestedUrl)
            assertEquals(1, downloadCalls)
            assertTrue("Catalog must be cached on disk after download", BukhariFullCatalogRepository.isCached(appContext))

            val loadedItems = firstLoad.getOrThrow()
            assertEquals(7563, loadedItems.size)
            assertEquals("bukhari-1", loadedItems.first().id)
            assertEquals("bukhari-7563", loadedItems.last().id)
            assertEquals("ওহীর সূচনা অধ্যায়", loadedItems.first().intro(LANG_BN))
            assertEquals("", loadedItems[1].intro(LANG_BN))
            // Hindi fallback to English on even entries
            assertEquals("Bukhari hadith 2 English text.", loadedItems[1].meaning(LANG_HI))
            assertEquals("बुखारी हदीस 1 का हिंदी अनुवाद।", loadedItems[0].meaning(LANG_HI))
            // All 34 no-Bangla numbers show "text নেই" and have canPlayBookReaderAudio == false
            HadithAudioRepository.BUKHARI_NO_BANGLA_NUMBERS.forEach { noBnNum ->
                val item = loadedItems[noBnNum - 1]
                assertEquals(noBnNum, item.bukhariNumber)
                assertEquals("text নেই", item.meaning(LANG_BN))
                assertFalse("No-Bangla hadith #$noBnNum must NOT allow audio playback", item.canPlayBookReaderAudio)
            }

            // Clear memory cache and re-load OFFLINE (networkFetcher returns null -> must use disk cache!)
            BukhariFullCatalogRepository.clearMemoryCache()
            val offlineLoad = BukhariFullCatalogRepository.loadOrDownloadFullBukhari(
                context = appContext,
                networkFetcher = {
                    downloadCalls += 1
                    null
                }
            )
            assertTrue("Offline reload from disk cache must succeed", offlineLoad.isSuccess)
            assertEquals("Must NOT make any network call when cached", 1, downloadCalls)
            assertEquals(7563, offlineLoad.getOrThrow().size)

            // 4. Verify bukhari-1000 audio downloads from hadith-audio-bukhari-2, caches, and plays;
            //    and no-Bangla bukhari-183 never hits network.
            val audioCacheDir = File(appContext.cacheDir, "hadith_audio")
            if (audioCacheDir.exists()) audioCacheDir.deleteRecursively()

            val bukhari1000File = HadithAudioRepository.cacheFileFor(appContext, "bukhari-1000")
            ShadowMediaPlayer.addMediaInfo(
                DataSource.toDataSource(bukhari1000File.absolutePath),
                ShadowMediaPlayer.MediaInfo(4000, 0)
            )
            val audioUrls = mutableListOf<String>()
            val controller = HadithAudioController(
                context = appContext,
                networkFetcher = { url ->
                    audioUrls.add(url)
                    HttpURLConnection.HTTP_OK to ByteArray(512) { idx -> (idx % 200).toByte() }
                }
            )
            try {
                // No-Bangla #183 must return ComingSoon with ZERO network requests
                val noBnRes = HadithAudioRepository.fetchOrGetCachedHadithAudio(
                    context = appContext,
                    hadithId = "bukhari-183",
                    languageCode = LANG_BN,
                    networkFetcher = { url ->
                        audioUrls.add(url)
                        HttpURLConnection.HTTP_OK to ByteArray(512)
                    }
                )
                assertTrue(noBnRes is HadithAudioFetchResult.ComingSoon)
                assertTrue("No-Bangla #183 must not make any audio network request", audioUrls.isEmpty())

                // Play bukhari-1000 via HadithAudioController
                controller.playHadith(loadedItems[999], LANG_BN)
                awaitCondition { controller.state.value.isPlaying && controller.state.value.activeHadithId == "bukhari-1000" }
                assertTrue(controller.state.value.isPlaying)
                assertEquals(1, audioUrls.size)
                assertEquals(
                    "https://github.com/ahmeddesignhouse-sys/nur-bangla-updates/releases/download/hadith-audio-bukhari-2/bukhari-1000.opus",
                    audioUrls.first()
                )
                assertTrue(HadithAudioRepository.isCached(appContext, "bukhari-1000"))
            } finally {
                controller.release()
            }
        } finally {
            BukhariFullCatalogRepository.clearMemoryCache()
            BukhariFullCatalogRepository.cacheFile(appContext).delete()
        }
    }

    @Test
    fun f_bukhariBookReaderUiIntroNoBanglaHindiFallbackAndOtherBooksTextOnly() {
        val sampleItems = listOf(
            DailyHadithItem(
                id = "bukhari-1",
                arabic = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ",
                bangla = "সকল কাজ নিয়তের উপর নির্ভরশীল।",
                english = "Actions are judged by intentions.",
                hindi = "सभी कार्य नीयत पर निर्भर करते हैं।",
                sourceBn = "সহিহ বুখারী ১",
                sourceEn = "Sahih al-Bukhari 1",
                sourceHi = "सहीह अल-बुख़ारी १",
                narratorBn = "উমর (রা.)",
                narratorEn = "Umar (RA)",
                introBn = "ওহীর সূচনা অধ্যায়",
                introEn = "Book of Revelation",
                bukhariNumber = 1,
                hasAudio = true
            ),
            DailyHadithItem(
                id = "bukhari-2",
                arabic = "كَيْفَ يَأْتِيكَ الْوَحْيُ",
                bangla = "কিভাবে আপনার কাছে ওহী আসে?",
                english = "How does the Divine Inspiration come to you?",
                hindi = "",
                sourceBn = "সহিহ বুখারী ২",
                sourceEn = "Sahih al-Bukhari 2",
                sourceHi = "सहीह अल-बुख़ारी २",
                narratorBn = "আয়েশা (রা.)",
                narratorEn = "Aisha (RA)",
                introBn = "",
                introEn = "",
                bukhariNumber = 2,
                hasAudio = true
            ),
            DailyHadithItem(
                id = "bukhari-183",
                arabic = "حديث رقم ١٨٣",
                bangla = "",
                english = "Bukhari 183 English fallback text.",
                hindi = "",
                sourceBn = "সহিহ বুখারী ১৮৩",
                sourceEn = "Sahih al-Bukhari 183",
                sourceHi = "सहीह अल-बुख़ारी १८३",
                narratorBn = "",
                narratorEn = "",
                bukhariNumber = 183,
                hasAudio = false
            )
        )

        var activeBook by mutableStateOf(HadithBook.BUKHARI)
        var activeLang by mutableStateOf(LANG_BN)
        composeRule.setContent {
            CompositionLocalProvider(LocalAppLanguage provides activeLang) {
                MaterialTheme {
                    HadithBookReaderScreen(
                        book = activeBook,
                        languageCode = activeLang,
                        fontSizeSp = 20,
                        audioState = HadithAudioState(),
                        onBack = {},
                        bukhariCatalogLoader = { _, onProg ->
                            onProg(1f)
                            Result.success(sampleItems)
                        }
                    )
                }
            }
        }
        composeRule.waitForIdle()

        // #1: shows intro heading, Bangla text, and Play button
        composeRule.onNodeWithTag("book_reader_intro_bukhari-1")
            .assertIsDisplayed()
            .assertTextContains("ওহীর সূচনা অধ্যায়", substring = true)
        composeRule.onNodeWithTag("book_reader_translation_bukhari-1")
            .assertIsDisplayed()
            .assertTextContains("সকল কাজ নিয়তের উপর নির্ভরশীল", substring = true)
        composeRule.onNodeWithTag("book_reader_play_bukhari-1").assertIsDisplayed().assertHasClickAction()

        // #2: has NO intro heading, HAS Play button
        composeRule.onNodeWithTag("hadith_book_reader_list")
            .performScrollToNode(hasTestTag("book_reader_item_bukhari-2"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("book_reader_intro_bukhari-2").assertDoesNotExist()
        composeRule.onNodeWithTag("book_reader_play_bukhari-2").assertIsDisplayed()

        // #183 (no-Bangla): shows "text নেই" and NO Play button
        composeRule.onNodeWithTag("hadith_book_reader_list")
            .performScrollToNode(hasTestTag("book_reader_item_bukhari-183"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("book_reader_translation_bukhari-183")
            .assertIsDisplayed()
            .assertTextContains("text নেই", substring = true)
        composeRule.onNodeWithTag("book_reader_play_bukhari-183").assertDoesNotExist()

        // Switch to Hindi -> #2 falls back to English (never blank!), zero Arabic anywhere
        activeLang = LANG_HI
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hadith_book_reader_list")
            .performScrollToNode(hasTestTag("book_reader_item_bukhari-2"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("book_reader_translation_bukhari-2")
            .assertIsDisplayed()
            .assertTextContains("How does the Divine Inspiration come to you?", substring = true)
        assertEquals(
            "Book Reader must NEVER render Arabic matn",
            0,
            composeRule.onAllNodesWithText("إِنَّمَا الأَعْمَالُ", substring = true).fetchSemanticsNodes().size
        )

        // Confirm other 6 books remain text-only (no Play button)
        val muslimFirst = DailyInspirationCatalog.hadithsForBook(HadithBook.MUSLIM).first()
        activeLang = LANG_BN
        activeBook = HadithBook.MUSLIM
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("book_reader_item_${muslimFirst.id}").assertIsDisplayed()
        composeRule.onNodeWithTag("book_reader_play_${muslimFirst.id}").assertDoesNotExist()
    }
}
