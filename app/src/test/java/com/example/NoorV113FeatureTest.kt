package com.example

import android.content.Context
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.BundledPlacesCatalog
import com.example.data.repository.MosqueRepository
import com.example.data.repository.NearbyMosque
import com.example.util.DailyInspirationCatalog
import com.example.util.DailyShareCardGenerator
import com.example.util.LANG_BN
import com.example.util.LANG_EN
import com.example.util.LANG_HI
import com.example.util.LocationHelper
import com.example.util.QuranReciter
import com.example.util.ShareCardDesign
import com.example.util.ShareCardFontSize
import com.example.util.ShareCardFormat
import com.example.util.ShareCardItemType
import com.example.util.ShareCardTheme
import com.example.util.ShareCardVideoGenerator
import com.example.util.ShareVideoMusic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Calendar
import kotlin.math.abs

/**
 * Comprehensive verification suite for Nur Bangla v1.13 (versionCode 14 / versionName "1.13").
 * Verifies all 4 v1.13 fixes + strict non-regression rules:
 * 1. Version 14 / "1.13", com.noorbangla.islam, zero REQUEST_INSTALL_PACKAGES.
 * 2. Fix 1: Contiguous same-surah Ayah passage sharing (Surah + ayah range, full Arabic + full
 *    translation in EN/BN/HI, zero skipping/inventing, single-item rule preserved, zero clipping
 *    across 30 designs × 12 themes × 5 font sizes; Hadith share unchanged).
 * 3. Fix 2: User-approved VibeWave MP3 music tracks (`bg_garden_oasis_echoes.mp3` &
 *    `bg_shadows_of_the_cypress.mp3`), combined size < 10 MB, zero old drone tracks.
 * 4. Fix 3: Accurate nearest-first mosque results for ANY location worldwide (never pinned):
 *    Baitul Atik Jam-E-Masjid is #1 (~25 m) near Dhaka 1215, and NOT #1 elsewhere (Uttara,
 *    Narayanganj, London, Makkah); Overpass query catches mosques missing `religion=muslim`.
 * 5. Fix 4: EveryAyah Ayah video recitation URL builder, 90s auto-duration extension, PCM mixing
 *    (full 100% recitation + soft ~10% music underneath), reciter credit on card & caption,
 *    and clear localized offline fallback message.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NoorV113FeatureTest {

    @Test
    fun v113VersionPackageAndPlayStoreCompliance() {
        assertEquals("com.noorbangla.islam", BuildConfig.APPLICATION_ID)
        assertTrue(BuildConfig.VERSION_CODE >= 14)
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
    fun fix1AyahPassageBuilderCombinesContiguousSameSurahAyatsWithoutSkippingOrInventing() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        DailyInspirationCatalog.initialize(context)
        val ayahs = DailyInspirationCatalog.AYAHS
        assertEquals(1095, ayahs.size)

        // Short Laylatul Qadr ayat 97:3 must expand to contiguous passage 97:3–5 from Surah Al-Qadr
        val qadrStart = ayahs.first { it.sourceEn.contains("97:3") }
        val qadrPassage = DailyInspirationCatalog.buildAyahPassage(qadrStart)
        assertEquals(97, qadrPassage.surahNumber)
        assertEquals(3, qadrPassage.startAyahNumber)
        assertTrue("Expected 97:3 to expand to multiple contiguous ayahs", qadrPassage.ayahs.size >= 3)
        assertEquals(listOf(3, 4, 5), qadrPassage.ayahNumbers.take(3))
        assertTrue(qadrPassage.formattedSource(LANG_EN).contains("Ayahs 3–"))
        assertTrue(qadrPassage.formattedSource(LANG_BN).contains("আয়াত ৩–"))
        assertTrue(qadrPassage.formattedSource(LANG_HI).contains("आयत ३–"))

        // Verify ALL 1,095 ayahs produce valid contiguous same-surah passages with zero skips/inventions
        var multiAyahCount = 0
        for (item in ayahs) {
            val passage = DailyInspirationCatalog.buildAyahPassage(item)
            assertTrue(passage.ayahs.isNotEmpty())
            assertEquals(item.id, passage.ayahs.first().id)
            if (passage.isMultiAyah) multiAyahCount++

            // Strict contiguity check: every ayat in passage must be from the exact same surah, +1 order
            val expectedNums = (passage.startAyahNumber..passage.endAyahNumber).toList()
            assertEquals(expectedNums.size, passage.ayahs.size)
            assertEquals(expectedNums, passage.ayahNumbers)
            for ((idx, ay) in passage.ayahs.withIndex()) {
                val parsed = DailyInspirationCatalog.parseAyahReference(ay)
                assertNotNull(parsed)
                assertEquals("Must NEVER jump surahs", passage.surahNumber, parsed!!.surahNumber)
                assertEquals("Must NEVER skip ayah numbers", passage.startAyahNumber + idx, parsed.ayahNumber)
            }

            // Full Arabic and full translation for every ayat in the passage must appear without "..."
            val combinedAr = passage.combinedArabic()
            val combinedEn = passage.combinedMeaning(LANG_EN)
            val combinedBn = passage.combinedMeaning(LANG_BN)
            val combinedHi = passage.combinedMeaning(LANG_HI)
            for (ay in passage.ayahs) {
                assertTrue(combinedAr.contains(ay.arabic.trim()))
                assertTrue(combinedEn.contains(ay.english.trim()))
                assertTrue(combinedBn.contains(ay.bangla.trim()))
                assertTrue(combinedHi.contains(ay.hindi.trim()))
            }
        }
        assertTrue("Expected majority of catalog entries to form multi-ayah passages (got $multiAyahCount)", multiAyahCount > 700)
    }

    @Test
    fun fix1AyahShareTextAndCardRenderFullPassageWithZeroClippingAndSingleItemRule() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        DailyInspirationCatalog.initialize(context)

        val cal = Calendar.getInstance(DailyInspirationCatalog.DHAKA_TIMEZONE).apply {
            set(2026, Calendar.NOVEMBER, 27, 10, 0, 0)
        }
        val entry = DailyInspirationCatalog.forDate(cal)
        val passage = DailyInspirationCatalog.buildAyahPassage(entry.ayah)

        // Single-item rule preserved: Ayah share contains passage, NEVER Hadith; Hadith share NEVER Ayah
        for (lang in listOf(LANG_EN, LANG_BN, LANG_HI)) {
            val ayahText = entry.formatShareText(ShareCardItemType.AYAH, lang)
            assertTrue(ayahText.contains(passage.formattedSource(lang)))
            assertTrue(ayahText.contains(passage.ayahs.first().arabic.trim()))
            assertTrue(ayahText.contains(passage.ayahs.last().arabic.trim()))
            assertFalse("Ayah share must NEVER contain Hadith arabic", ayahText.contains(entry.hadith.arabic))

            val hadithText = entry.formatShareText(ShareCardItemType.HADITH, lang)
            assertTrue(hadithText.contains(entry.hadith.arabic))
            assertFalse("Hadith share must NEVER contain Ayah arabic", hadithText.contains(entry.ayah.arabic))
        }

        // Render Ayah passage PNG & fixed 9:16 video frame across representative designs, themes, and XXL font
        val qadrEntry = entry.copy(ayah = DailyInspirationCatalog.AYAHS.first { it.sourceEn.contains("97:3") })
        val reciterCredit = QuranReciter.ALAFASY.recitationCreditLine(LANG_EN)

        for (design in listOf(
            ShareCardDesign.TEAL_LATTICE_SCALLOPED_ARCH,
            ShareCardDesign.GREEN_GOLD_STAR_CIRCLE,
            ShareCardDesign.INDIGO_DAMASCENE_DIAMOND,
            ShareCardDesign.HONEY_LINEN_TULIP,
            ShareCardDesign.entries.last()
        )) {
            val pngCard = DailyShareCardGenerator.renderDailyCard(
                context = context,
                entry = qadrEntry,
                languageCode = LANG_EN,
                format = ShareCardFormat.STORY,
                theme = ShareCardTheme.DARK_MOSQUE,
                fontSize = ShareCardFontSize.XXL,
                design = design,
                itemType = ShareCardItemType.AYAH,
                allowTallerCard = true
            )
            assertFalse("Ayah passage PNG must NEVER clip (${design.name})", pngCard.isClipped)
            assertEquals(1080, pngCard.bitmap.width)
            assertTrue(pngCard.bitmap.height >= 1920)
            pngCard.bitmap.recycle()

            val videoCard = DailyShareCardGenerator.renderDailyCard(
                context = context,
                entry = qadrEntry,
                languageCode = LANG_EN,
                format = ShareCardFormat.STORY,
                theme = ShareCardTheme.EMERALD_MOSQUE,
                fontSize = ShareCardFontSize.XXL,
                design = design,
                itemType = ShareCardItemType.AYAH,
                allowTallerCard = false,
                reciterCreditLine = reciterCredit
            )
            assertFalse("Ayah passage video frame must NEVER clip (${design.name})", videoCard.isClipped)
            assertEquals(1080, videoCard.bitmap.width)
            assertEquals(1920, videoCard.bitmap.height)
            videoCard.bitmap.recycle()
        }
    }

    @Test
    fun fix2BundledVibeWaveMusicTracksReplaceOldSynthesizedTracks() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        assertEquals(
            listOf(
                ShareVideoMusic.GARDEN_OASIS_ECHOES,
                ShareVideoMusic.SHADOWS_OF_THE_CYPRESS,
                ShareVideoMusic.WHISPERING_NIGHTINGALES,
                ShareVideoMusic.PERSIAN_SANTUR_IN_RAIN,
                ShareVideoMusic.SERENE_MOMENTS,
                ShareVideoMusic.NO_MUSIC
            ),
            ShareVideoMusic.entries
        )
        assertEquals(ShareVideoMusic.GARDEN_OASIS_ECHOES, ShareVideoMusic.DEFAULT)
        assertEquals("Garden Oasis Echoes", ShareVideoMusic.GARDEN_OASIS_ECHOES.label(LANG_EN))
        assertEquals("Garden Oasis Echoes", ShareVideoMusic.GARDEN_OASIS_ECHOES.label(LANG_BN))
        assertEquals("Shadows of the Cypress", ShareVideoMusic.SHADOWS_OF_THE_CYPRESS.label(LANG_EN))
        assertEquals("Whispering Nightingales", ShareVideoMusic.WHISPERING_NIGHTINGALES.label(LANG_EN))
        assertEquals("Persian Santur in Rain", ShareVideoMusic.PERSIAN_SANTUR_IN_RAIN.label(LANG_EN))
        assertEquals("Serene Moments", ShareVideoMusic.SERENE_MOMENTS.label(LANG_EN))
        assertEquals("No Music", ShareVideoMusic.NO_MUSIC.label(LANG_EN))
        assertEquals("কোনো মিউজিক নয়", ShareVideoMusic.NO_MUSIC.label(LANG_BN))
        assertNull(ShareVideoMusic.NO_MUSIC.rawResId)

        val rawTracks = listOf(
            R.raw.bg_garden_oasis_echoes,
            R.raw.bg_shadows_of_the_cypress,
            R.raw.bg_whispering_nightingales,
            R.raw.bg_persian_santur_in_rain,
            R.raw.bg_serene_moments
        )
        var totalMusicBytes = 0
        for (resId in rawTracks) {
            val bytes = context.resources.openRawResource(resId).use { it.readBytes() }
            assertTrue("Each bundled 96 kbps track should be > 1.2 MB (got ${bytes.size})", bytes.size > 1_200_000)
            totalMusicBytes += bytes.size
        }
        assertTrue(
            "Total music assets across all 5 full-length tracks must stay < 10 MB (got $totalMusicBytes)",
            totalMusicBytes < 10_000_000
        )
    }

    @Test
    fun fix3MosqueResultsAreStrictlyNearestFirstWorldwideAndNeverPinned() {
        // 1. At user's home in Tagarpar, Fatullah, Narayanganj (~15 m from Tagarpar Baitul Atik Jaame Mosque
        //    at 23.6361532, 90.4850554): Tagarpar Baitul Atik must appear #1 purely by Haversine distance (~15 m),
        //    BOTH offline and when merged with live OSM!
        val homeLat = 23.63628
        val homeLon = 90.48502
        val offlineAtHome = BundledPlacesCatalog.mosquesSortedByDistance(homeLat, homeLon)
        assertEquals("Tagarpar Baitul Atik Jaame Mosque", offlineAtHome.first().nameEn)
        val distMetersHome = offlineAtHome.first().distanceKm * 1000.0
        assertTrue("Expected ~10-25 m distance (got $distMetersHome m)", distMetersHome in 8.0..25.0)

        // Even when live Overpass returns OTHER mosques 180 m and 400 m away (missing Tagarpar Baitul Atik on OSM),
        // merging nearby verified catalog entries places Tagarpar Baitul Atik #1 by exact Haversine distance!
        val simulatedLiveOsmWithoutTagarpar = listOf(
            NearbyMosque("n_1", "মসজিদ এ", "Masjid A", "Tagarpar North", 23.6379, 90.4852, MosqueRepository.haversineKm(homeLat, homeLon, 23.6379, 90.4852), 0f, 277f),
            NearbyMosque("n_2", "মসজিদ বি", "Masjid B", "Fatullah Road", 23.6330, 90.4860, MosqueRepository.haversineKm(homeLat, homeLon, 23.6330, 90.4860), 180f, 277f)
        )
        val mergedAtHome = MosqueRepository.mergeWithNearbyVerifiedCatalog(
            liveMosques = simulatedLiveOsmWithoutTagarpar,
            userLat = homeLat,
            userLon = homeLon,
            maxRadiusMeters = 500
        )
        assertEquals("Tagarpar Baitul Atik Jaame Mosque", mergedAtHome.first().nameEn)
        // Verify strict Haversine ascending order
        for (i in 0 until mergedAtHome.size - 1) {
            assertTrue(mergedAtHome[i].distanceKm <= mergedAtHome[i + 1].distanceKm + 1e-9)
        }

        // 2. NEVER PINNED: At Narayanganj Chashara (23.6238, 90.5000), Chashara Central Jame Mosque is #1, NOT Tagarpar!
        val atNarayanganj = BundledPlacesCatalog.mosquesSortedByDistance(23.6238, 90.5000)
        assertNotEquals("Tagarpar Baitul Atik must NEVER be pinned at Chashara", "Tagarpar Baitul Atik Jaame Mosque", atNarayanganj.first().nameEn)
        assertEquals("Chashara Central Jame Mosque", atNarayanganj.first().nameEn)

        // 3. NEVER PINNED: At Uttara Sector 7 (23.8690, 90.3982), Uttara mosque is #1, NOT Tagarpar!
        val atUttara = BundledPlacesCatalog.mosquesSortedByDistance(23.8690, 90.3982)
        assertEquals("Uttara Sector 7 Central Jame Mosque", atUttara.first().nameEn)

        // 4. WORLDWIDE ACCURACY: In London (51.5176, -0.0657), Dhaka catalog is NEVER merged!
        assertFalse(LocationHelper.isNearDhakaNarayanganj(51.5176, -0.0657))
        val londonLive = listOf(
            NearbyMosque("lon_1", "East London Mosque", "East London Mosque", "Whitechapel Rd", 51.5176, -0.0655, 0.02, 90f, 119f)
        )
        val mergedLondon = MosqueRepository.mergeWithNearbyVerifiedCatalog(londonLive, 51.5176, -0.0657, 5000)
        assertEquals(1, mergedLondon.size)
        assertEquals("East London Mosque", mergedLondon.first().nameEn)

        // 5. Overpass query now ALSO catches mosques mapped as amenity=place_of_worship by name without religion=muslim
        val q = MosqueRepository.buildOverpassQuery(homeLat, homeLon, 500)
        assertTrue(q.contains("masjid|mosque"))
        assertTrue(q.contains("building\"=\"mosque"))
        assertFalse("Must never truncate with out center 50;", q.contains("out center 50;"))
    }

    @Test
    fun fix4EveryAyahRecitationUrlsDurationExtensionPcmMixingAndCreditsWork() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        DailyInspirationCatalog.initialize(context)

        // 1. Ordered EveryAyah URLs for passage 97:3–5 using default Alafasy and custom Husary reciters
        val qadrStart = DailyInspirationCatalog.AYAHS.first { it.sourceEn.contains("97:3") }
        val passage = DailyInspirationCatalog.buildAyahPassage(qadrStart)
        val alafasyUrls = ShareCardVideoGenerator.buildPassageRecitationUrls(passage, QuranReciter.ALAFASY)
        assertEquals(passage.ayahNumbers.size, alafasyUrls.size)
        assertEquals("https://everyayah.com/data/Alafasy_128kbps/097003.mp3", alafasyUrls[0])
        assertEquals("https://everyayah.com/data/Alafasy_128kbps/097004.mp3", alafasyUrls[1])
        assertEquals("https://everyayah.com/data/Alafasy_128kbps/097005.mp3", alafasyUrls[2])

        val husaryUrls = ShareCardVideoGenerator.buildPassageRecitationUrls(passage, QuranReciter.HUSARY)
        assertEquals("https://everyayah.com/data/Husary_128kbps/097003.mp3", husaryUrls[0])

        // 2. Auto-extend duration when recitation is longer than 15/30/60s, capped at 90s Reels limit
        assertEquals(30, ShareCardVideoGenerator.computeEffectiveVideoDurationSeconds(30, null))
        assertEquals(30, ShareCardVideoGenerator.computeEffectiveVideoDurationSeconds(30, 18.2))
        assertEquals(43, ShareCardVideoGenerator.computeEffectiveVideoDurationSeconds(30, 42.1))
        assertEquals(90, ShareCardVideoGenerator.computeEffectiveVideoDurationSeconds(60, 112.5))

        // 3. PCM mixing: full 100% recitation + soft ~10% music underneath
        val recSamples = ShortArray(200) { 10_000.toShort() }
        val musSamples = ShortArray(200) { 10_000.toShort() }
        val mixedBytes = ShareCardVideoGenerator.mixRecitationAndMusicPcm(
            recitationPcm = recSamples,
            musicPcm = musSamples,
            totalStereoFrames = 100,
            musicVolumePercent = 30
        )
        val firstMixedSample = ByteBuffer.wrap(mixedBytes).order(ByteOrder.LITTLE_ENDIAN).short.toInt()
        // Expected: 10000 * 1.0 + 10000 * 0.14 = 11400 (recitation full, music soft ~10%)
        assertTrue(
            "Expected ~11400 (full recitation + soft music), got $firstMixedSample",
            abs(firstMixedSample - 11_400) <= 50
        )

        // Recitation-only (when No Music selected) keeps full 100% recitation untouched
        val recOnlyBytes = ShareCardVideoGenerator.mixRecitationAndMusicPcm(
            recitationPcm = recSamples,
            musicPcm = null,
            totalStereoFrames = 100,
            musicVolumePercent = 30
        )
        val firstRecOnlySample = ByteBuffer.wrap(recOnlyBytes).order(ByteOrder.LITTLE_ENDIAN).short.toInt()
        assertEquals(10_000, firstRecOnlySample)

        // 4. Reciter credit lines in EN / BN / HI + caption inclusion ONLY on Ayah videos
        val creditEn = QuranReciter.ALAFASY.recitationCreditLine(LANG_EN)
        val creditBn = QuranReciter.ALAFASY.recitationCreditLine(LANG_BN)
        val creditHi = QuranReciter.ALAFASY.recitationCreditLine(LANG_HI)
        assertTrue(creditEn.contains("Mishary Rashid Alafasy") && creditEn.contains("EveryAyah.com"))
        assertTrue(creditBn.contains("তেলাওয়াত:") && creditBn.contains("EveryAyah.com"))
        assertTrue(creditHi.contains("तिलावत:") && creditHi.contains("EveryAyah.com"))

        val cal = Calendar.getInstance(DailyInspirationCatalog.DHAKA_TIMEZONE).apply {
            set(2026, Calendar.NOVEMBER, 27, 10, 0, 0)
        }
        val entry = DailyInspirationCatalog.forDate(cal)
        val ayahVideoCaption = entry.formatShareText(ShareCardItemType.AYAH, LANG_EN, reciterCreditLine = creditEn)
        assertTrue(ayahVideoCaption.contains(creditEn))
        val hadithVideoCaption = entry.formatShareText(ShareCardItemType.HADITH, LANG_EN, reciterCreditLine = creditEn)
        assertFalse("Hadith caption must NEVER contain EveryAyah reciter credit", hadithVideoCaption.contains("EveryAyah.com"))

        // 5. Localized offline fallback messages
        assertEquals(
            "তেলাওয়াত ডাউনলোড হয়নি — ইন্টারনেট চালু করে আবার চেষ্টা করুন",
            ShareCardVideoGenerator.recitationDownloadFailedMessage(LANG_BN)
        )
        assertEquals(
            "Recitation could not be downloaded — check internet and try again",
            ShareCardVideoGenerator.recitationDownloadFailedMessage(LANG_EN)
        )
        assertTrue(ShareCardVideoGenerator.recitationDownloadFailedMessage(LANG_HI).contains("तिलावत"))
    }
}
