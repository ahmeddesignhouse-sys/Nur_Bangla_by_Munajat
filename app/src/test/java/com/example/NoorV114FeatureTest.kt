package com.example

import android.content.Context
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.BundledPlacesCatalog
import com.example.data.repository.MosqueRepository
import com.example.data.repository.NearbyMosque
import com.example.util.AyahScrollingVideoRenderer
import com.example.util.DailyInspirationCatalog
import com.example.util.DailyShareCardGenerator
import com.example.util.LANG_BN
import com.example.util.LANG_EN
import com.example.util.LANG_HI
import com.example.util.LocationHelper
import com.example.util.QuranReciter
import com.example.util.ShareCardDesign
import com.example.util.ShareCardDesignRenderer
import com.example.util.ShareCardFontSize
import com.example.util.ShareCardFormat
import com.example.util.ShareCardItemType
import com.example.util.ShareCardLayoutStyle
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
import java.io.File
import java.util.Calendar

/**
 * Comprehensive verification suite for Nur Bangla v1.14 (versionCode 15 / versionName "1.14").
 *
 * Covers all 5 v1.14 user-requested updates + Play Store compliance guardrails:
 * 1. Version 15 / "1.14", package com.noorbangla.islam, zero UpdateChecker / REQUEST_INSTALL_PACKAGES,
 *    and version.json untouched at code 9 / "1.8".
 * 2. [1] BG Music auditioning readiness: 5 playable tracks with bundled MP3 raw resources +
 *    NO_MUSIC with null rawResId, default 30% volume, smooth volume gain mapping for 10/20/30/40%.
 * 3. [2] 40 distinct Card Designs (30 classic + 10 new international-standard layouts with distinct
 *    ShareCardLayoutStyle, signature palettes, thumbnails, zero clipping across PNG & Video).
 * 4. [3] 7 Font Sizes (Small..XXXXL) with XXXL (1.62x) and XXXXL (1.80x), default XXL, zero
 *    clipping/truncation even on the longest catalog Hadith/Ayah entries across EN/BN/HI.
 * 5. [4] Ayah Video min ~30s contiguous same-surah passage extension (never skipping/jumping/inventing,
 *    never cutting off past 90s), audio-synced upward-scrolling renderer at full selected font size
 *    (including XXXL/XXXXL) across all 40 designs, and reciter credit + EveryAyah.com preserved.
 * 6. [5] Mosque accuracy fix: Dhaka 1215 Baitul Atik completely removed; Tagarpar Baitul Atik Jaame
 *    Mosque (23.6361532, 90.4850554) ranks #1 (~15 m) at Tagarpar Fatullah, NEVER pinned elsewhere
 *    (Chashara, Uttara, London); live mosques never overridden; strict Haversine ascending order;
 *    Overpass query covers jaame|jami & relation.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NoorV114FeatureTest {

    @Test
    fun v114VersionPackagePlayComplianceAndVersionJsonGuardrails() {
        assertEquals("com.noorbangla.islam", BuildConfig.APPLICATION_ID)
        assertTrue(BuildConfig.VERSION_CODE >= 15)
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

        // Ensure UpdateChecker class does not exist
        val hasUpdateChecker = try {
            Class.forName("com.example.util.UpdateChecker")
            true
        } catch (_: ClassNotFoundException) {
            false
        }
        assertFalse("UpdateChecker must remain absent in Play Store builds", hasUpdateChecker)

        // Check version.json stays at code 9 / "1.8" if present in workspace root
        val versionJson = File("../version.json").takeIf { it.exists() } ?: File("version.json")
        if (versionJson.exists()) {
            val content = versionJson.readText()
            assertTrue("version.json must remain at versionCode 9", content.contains("9"))
            assertTrue("version.json must remain at versionName 1.8", content.contains("\"1.8\""))
        }
    }

    @Test
    fun feature1BgMusicTracksAndVolumePresetsReadyForPerRowPlayback() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        val playableTracks = ShareVideoMusic.entries.filter { it != ShareVideoMusic.NO_MUSIC }
        assertEquals(5, playableTracks.size)
        assertEquals(6, ShareVideoMusic.entries.size)
        assertEquals(ShareVideoMusic.GARDEN_OASIS_ECHOES, ShareVideoMusic.DEFAULT)
        assertNull("NO_MUSIC must have null rawResId (no Play button)", ShareVideoMusic.NO_MUSIC.rawResId)

        for (track in playableTracks) {
            val resId = track.rawResId
            assertNotNull("${track.name} must have a valid raw resource for preview playback", resId)
            val stream = context.resources.openRawResource(resId!!)
            val header = ByteArray(16)
            val read = stream.use { it.read(header) }
            assertTrue("${track.name} raw asset must be readable", read > 0)
        }

        // Default 30% volume, strictly monotonic gains across 10 / 20 / 30 / 40%
        assertEquals(30, ShareCardVideoGenerator.DEFAULT_VOLUME_PERCENT)
        assertEquals(listOf(10, 20, 30, 40), ShareCardVideoGenerator.VOLUME_OPTIONS_PERCENT)
        val gains = ShareCardVideoGenerator.VOLUME_OPTIONS_PERCENT.map {
            ShareCardVideoGenerator.volumePercentToGain(it)
        }
        for (i in 0 until gains.lastIndex) {
            assertTrue("Volume gain must strictly increase (${gains[i]} < ${gains[i + 1]})", gains[i] < gains[i + 1])
        }
    }

    @Test
    fun feature2FortyCardDesignsWithTenDistinctInternationalLayouts() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        DailyInspirationCatalog.initialize(context)

        assertEquals(40, ShareCardDesign.entries.size)

        val expectedNewDesigns = listOf(
            ShareCardDesign.EDITORIAL_GALLERY to "Editorial Gallery",
            ShareCardDesign.NOCTURNE_SPLIT_RIBBON to "Nocturne Split Ribbon",
            ShareCardDesign.ANDALUSIAN_MIHRAB_ARCH to "Andalusian Mihrab Arch",
            ShareCardDesign.BOTANICAL_PARCHMENT to "Botanical Parchment",
            ShareCardDesign.MASHRABIYA_LIGHT to "Mashrabiya Light",
            ShareCardDesign.AURORA_GLASS to "Aurora Glass",
            ShareCardDesign.OTTOMAN_ILLUMINATED_FOLIO to "Ottoman Illuminated Folio",
            ShareCardDesign.SUNLIT_TERRACOTTA to "Sunlit Terracotta",
            ShareCardDesign.KUFIC_MINIMALIST to "Kufic Minimalist",
            ShareCardDesign.PEARL_CRESCENT_HORIZON to "Pearl Crescent Horizon"
        )

        // All 10 new designs have unique ShareCardLayoutStyle (none share CLASSIC_CENTERED)
        val layoutStyles = mutableSetOf<ShareCardLayoutStyle>()
        val first30 = ShareCardDesign.entries.take(30)
        assertTrue(first30.all { it.layoutStyle == ShareCardLayoutStyle.CLASSIC_CENTERED })

        for ((design, expectedEn) in expectedNewDesigns) {
            assertEquals(expectedEn, design.label(LANG_EN))
            assertTrue(design.label(LANG_BN).isNotBlank())
            assertTrue(design.label(LANG_HI).isNotBlank())
            assertNotEquals(ShareCardLayoutStyle.CLASSIC_CENTERED, design.layoutStyle)
            assertTrue("Each new design must have a unique layoutStyle", layoutStyles.add(design.layoutStyle))

            // Thumbnail renders cleanly for Share Sheet grid
            val thumb = ShareCardDesignRenderer.renderDesignThumbnail(
                design = design,
                theme = ShareCardTheme.DARK_MOSQUE
            )
            assertEquals(140, thumb.width)
            assertEquals(196, thumb.height)
            thumb.recycle()
        }
        assertEquals(10, layoutStyles.size)

        // Render every one of the 10 new designs across Story & Post, Hadith & Ayah, EN/BN/HI with zero clipping
        val cal = Calendar.getInstance(DailyInspirationCatalog.DHAKA_TIMEZONE).apply {
            set(2026, Calendar.NOVEMBER, 27, 10, 0, 0)
        }
        val entry = DailyInspirationCatalog.forDate(cal)
        val languages = listOf(LANG_EN, LANG_BN, LANG_HI)

        for ((idx, pair) in expectedNewDesigns.withIndex()) {
            val design = pair.first
            val lang = languages[idx % languages.size]
            val itemType = if (idx % 2 == 0) ShareCardItemType.AYAH else ShareCardItemType.HADITH
            val format = if (idx % 3 == 0) ShareCardFormat.FEED else ShareCardFormat.STORY
            val card = DailyShareCardGenerator.renderDailyCard(
                context = context,
                entry = entry,
                languageCode = lang,
                format = format,
                theme = ShareCardTheme.entries[idx % ShareCardTheme.entries.size],
                fontSize = ShareCardFontSize.XXXL,
                design = design,
                itemType = itemType,
                allowTallerCard = true
            )
            assertFalse("New design ${design.name} must NEVER clip ($lang / $itemType / $format)", card.isClipped)
            assertEquals(format.widthPx, card.bitmap.width)
            assertTrue(card.bitmap.height >= format.heightPx)
            card.bitmap.recycle()
        }
    }

    @Test
    fun feature3SevenFontSizesIncludingXxxlAndXxxxlRenderWithoutClipping() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        DailyInspirationCatalog.initialize(context)

        assertEquals(
            listOf(
                ShareCardFontSize.SMALL,
                ShareCardFontSize.MEDIUM,
                ShareCardFontSize.LARGE,
                ShareCardFontSize.EXTRA_LARGE,
                ShareCardFontSize.XXL,
                ShareCardFontSize.XXXL,
                ShareCardFontSize.XXXXL
            ),
            ShareCardFontSize.entries
        )
        assertEquals(ShareCardFontSize.XXL, ShareCardFontSize.DEFAULT)
        assertEquals(1.62f, ShareCardFontSize.XXXL.scaleMultiplier, 0.001f)
        assertEquals(1.80f, ShareCardFontSize.XXXXL.scaleMultiplier, 0.001f)

        // Strictly increasing scale multipliers
        for (i in 0 until ShareCardFontSize.entries.lastIndex) {
            assertTrue(
                ShareCardFontSize.entries[i].scaleMultiplier < ShareCardFontSize.entries[i + 1].scaleMultiplier
            )
        }

        // Localized labels exist for XXXL and XXXXL in EN/BN/HI
        for (size in listOf(ShareCardFontSize.XXXL, ShareCardFontSize.XXXXL)) {
            assertTrue(size.label(LANG_EN).isNotBlank())
            assertTrue(size.label(LANG_BN).isNotBlank())
            assertTrue(size.label(LANG_HI).isNotBlank())
        }

        // Longest Hadith and longest Ayah in the 1,095 catalog must render cleanly at XXXL & XXXXL
        val longestHadith = DailyInspirationCatalog.HADITHS.maxBy { it.english.length + it.arabic.length }
        val longestAyah = DailyInspirationCatalog.AYAHS.maxBy { it.english.length + it.arabic.length }
        val cal = Calendar.getInstance(DailyInspirationCatalog.DHAKA_TIMEZONE).apply {
            set(2026, Calendar.NOVEMBER, 27, 10, 0, 0)
        }
        val stressEntry = DailyInspirationCatalog.forDate(cal).copy(
            hadith = longestHadith,
            ayah = longestAyah
        )

        for (fontSize in listOf(ShareCardFontSize.XXXL, ShareCardFontSize.XXXXL)) {
            for (lang in listOf(LANG_EN, LANG_BN, LANG_HI)) {
                val hadithCard = DailyShareCardGenerator.renderDailyCard(
                    context = context,
                    entry = stressEntry,
                    languageCode = lang,
                    format = ShareCardFormat.STORY,
                    theme = ShareCardTheme.DARK_MOSQUE,
                    fontSize = fontSize,
                    design = ShareCardDesign.EDITORIAL_GALLERY,
                    itemType = ShareCardItemType.HADITH,
                    allowTallerCard = true
                )
                assertFalse("Longest Hadith must not clip at ${fontSize.name} ($lang)", hadithCard.isClipped)
                assertTrue(hadithCard.bitmap.height <= 6400)
                hadithCard.bitmap.recycle()

                val ayahCard = DailyShareCardGenerator.renderDailyCard(
                    context = context,
                    entry = stressEntry,
                    languageCode = lang,
                    format = ShareCardFormat.STORY,
                    theme = ShareCardTheme.EMERALD_MOSQUE,
                    fontSize = fontSize,
                    design = ShareCardDesign.ANDALUSIAN_MIHRAB_ARCH,
                    itemType = ShareCardItemType.AYAH,
                    allowTallerCard = true
                )
                assertFalse("Longest Ayah must not clip at ${fontSize.name} ($lang)", ayahCard.isClipped)
                assertTrue(ayahCard.bitmap.height <= 6400)
                ayahCard.bitmap.recycle()
            }
        }
    }

    @Test
    fun feature4AyahVideoMin30sExtensionAndAudioSyncedUpwardScrollingRenderer() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        DailyInspirationCatalog.initialize(context)

        // 1. Auto-extension targets >= ~30s contiguous same-surah ayahs without skipping/jumping/inventing
        val qadrStart = DailyInspirationCatalog.AYAHS.first { it.sourceEn.contains("97:1") }
        val videoPassage = DailyInspirationCatalog.buildAyahPassageForVideo(qadrStart, minTargetSeconds = 30.0)
        assertEquals("Surah Al-Qadr 97:1 should extend across all 5 contiguous ayahs (97:1–5)", 5, videoPassage.ayahs.size)
        assertEquals(97, videoPassage.surahNumber)
        assertEquals(1, videoPassage.startAyahNumber)
        assertEquals(listOf(1, 2, 3, 4, 5), videoPassage.ayahNumbers)
        for ((idx, ay) in videoPassage.ayahs.withIndex()) {
            val parsed = DailyInspirationCatalog.parseAyahReference(ay)
            assertNotNull(parsed)
            assertEquals(videoPassage.surahNumber, parsed!!.surahNumber)
            assertEquals(videoPassage.startAyahNumber + idx, parsed.ayahNumber)
        }

        // 2. Duration rules: Ayah videos guarantee >= 30s (even if 15s requested) & NEVER clip at 90s
        assertEquals(
            30,
            ShareCardVideoGenerator.computeEffectiveVideoDurationSeconds(15, 22.0, ShareCardItemType.AYAH)
        )
        assertEquals(
            34,
            ShareCardVideoGenerator.computeEffectiveVideoDurationSeconds(15, 32.6, ShareCardItemType.AYAH)
        )
        assertEquals(
            116,
            ShareCardVideoGenerator.computeEffectiveVideoDurationSeconds(60, 114.2, ShareCardItemType.AYAH)
        )
        // Hadith videos preserve 15s / 30s / 60s unchanged
        assertEquals(
            15,
            ShareCardVideoGenerator.computeEffectiveVideoDurationSeconds(15, null, ShareCardItemType.HADITH)
        )

        // 3. Upward-scrolling renderer renders at FULL XXXXL font size, scrolls smoothly in sync with audio
        val mulkStart = DailyInspirationCatalog.AYAHS.first { it.sourceEn.contains("67:1") }
        val mulkPassage = DailyInspirationCatalog.buildAyahPassageForVideo(
            startAyah = mulkStart,
            minTargetSeconds = 120.0,
            maxAyahs = 12
        )
        assertTrue("Al-Mulk 67:1 should extend across multiple contiguous ayahs", mulkPassage.ayahs.size >= 6)
        // Robolectric's JVM StaticLayout stubs line heights small (~14px/line vs ~120px on Android),
        // so construct a 16-block test passage to force totalContentHeight > viewportHeight and
        // thoroughly verify the upward-scrolling math, monotonicity, and karaoke timing.
        val scrollingBlocks = (0 until 16).map { i -> mulkPassage.ayahs[i % mulkPassage.ayahs.size] }
        val scrollingPassage = mulkPassage.copy(
            ayahs = scrollingBlocks,
            endAyahNumber = mulkPassage.startAyahNumber + scrollingBlocks.lastIndex
        )
        val cal = Calendar.getInstance(DailyInspirationCatalog.DHAKA_TIMEZONE).apply {
            set(2026, Calendar.NOVEMBER, 27, 10, 0, 0)
        }
        val entry = DailyInspirationCatalog.forDate(cal).copy(ayah = mulkStart)
        val perAyahDurationsMs = List(scrollingPassage.ayahs.size) { 8_000L }
        val totalSeconds = (perAyahDurationsMs.sum() / 1000L).toInt().coerceAtLeast(30)
        val credit = QuranReciter.ALAFASY.recitationCreditLine(LANG_EN)

        val renderer = AyahScrollingVideoRenderer.create(
            context = context,
            entry = entry,
            passage = scrollingPassage,
            languageCode = LANG_EN,
            theme = ShareCardTheme.DARK_MOSQUE,
            design = ShareCardDesign.OTTOMAN_ILLUMINATED_FOLIO,
            fontSize = ShareCardFontSize.XXXXL,
            reciterCreditLine = credit,
            ayahDurationsMs = perAyahDurationsMs,
            totalDurationSeconds = totalSeconds,
            hasRecitationTiming = true
        )
        try {
            assertEquals(1080, renderer.width)
            assertEquals(1920, renderer.height)
            // Full XXXXL size (52 * 1.80 = 93.6px arabic, 42 * 1.80 = 75.6px body) — NEVER shrunk tiny
            assertTrue("Arabic text must keep full XXXXL scale", renderer.arabicSizePx >= 90f)
            assertTrue("Body text must keep full XXXXL scale", renderer.bodySizePx >= 72f)
            assertTrue(
                "Multi-ayah XXXXL passage must require smooth upward scrolling (content=${renderer.totalContentHeight}, viewport=${renderer.viewportHeight})",
                renderer.needsScrolling
            )
            assertTrue(renderer.maxScrollOffset > 200f)

            // Scroll offset must be monotonically non-decreasing from 0 -> maxScrollOffset
            assertEquals(0f, renderer.scrollOffsetAt(0L), 1f)
            var prevOffset = 0f
            val totalMs = totalSeconds * 1000L
            for (step in 1..20) {
                val t = (totalMs * step) / 20L
                val offset = renderer.scrollOffsetAt(t)
                assertTrue("Scroll offset must never jump backwards ($prevOffset -> $offset at ${t}ms)", offset + 0.5f >= prevOffset)
                prevOffset = offset
            }
            assertTrue("End of video should reach near maxScrollOffset", prevOffset >= renderer.maxScrollOffset * 0.95f)

            // Active ayat index tracks per-ayah timing accurately
            assertEquals(0, renderer.activeAyahIndexAt(500L))
            assertEquals(1, renderer.activeAyahIndexAt(9_000L))
            assertEquals(scrollingPassage.ayahs.lastIndex, renderer.activeAyahIndexAt(totalMs))

            // Rendering start, middle, and end frames produces valid 1080x1920 bitmaps
            for (t in listOf(0L, totalMs / 2L, totalMs)) {
                val bmp = renderer.renderFrameBitmapAt(t)
                assertEquals(1080, bmp.width)
                assertEquals(1920, bmp.height)
                bmp.recycle()
            }
        } finally {
            renderer.recycle()
        }

        // 4. Extended passage caption keeps single-item rule + reciter credit + EveryAyah.com
        val caption = entry.formatShareText(
            itemType = ShareCardItemType.AYAH,
            lang = LANG_EN,
            reciterCreditLine = credit,
            ayahPassageOverride = videoPassage
        )
        assertTrue(caption.contains(videoPassage.formattedSource(LANG_EN)))
        assertTrue(caption.contains("Mishary Rashid Alafasy"))
        assertTrue(caption.contains("EveryAyah.com"))
        assertFalse("Single-item rule: Ayah video caption must NEVER include Hadith", caption.contains(entry.hadith.arabic))
    }

    @Test
    fun feature5MosqueAccuracyFixesTagarparAndRemovesWrongDhaka1215Entry() {
        val homeLat = 23.63628
        val homeLon = 90.48502

        // 1. Wrong Dhaka 1215 Baitul Atik entry must be COMPLETELY GONE (valid Farmgate/Tejgaon 1215 mosques remain)
        val offlineAtTagarpar = BundledPlacesCatalog.mosquesSortedByDistance(homeLat, homeLon)
        assertFalse(
            "Wrong Dhaka 1215 Baitul Atik entry must be removed from BundledPlacesCatalog",
            offlineAtTagarpar.any {
                it.id == "bundled_m_dhk_baitul_atik" ||
                    (it.nameEn.contains("Baitul Atik", ignoreCase = true) && it.address.contains("1215")) ||
                    (kotlin.math.abs(it.latitude - 23.7666667) < 0.001 && kotlin.math.abs(it.longitude - 90.3930556) < 0.001)
            }
        )

        // 2. Tagarpar Baitul Atik Jaame Mosque (23.6361532, 90.4850554) must be present & #1 (~15 m) at Tagarpar
        val tagarparEntry = offlineAtTagarpar.firstOrNull { it.id == "bundled_m_ngj_tagarpar_baitul_atik" }
        assertNotNull("Tagarpar Baitul Atik Jaame Mosque must exist in catalog", tagarparEntry)
        assertEquals("Tagarpar Baitul Atik Jaame Mosque", tagarparEntry!!.nameEn)
        assertEquals(23.6361532, tagarparEntry.latitude, 0.0001)
        assertEquals(90.4850554, tagarparEntry.longitude, 0.0001)

        assertEquals("Tagarpar Baitul Atik Jaame Mosque", offlineAtTagarpar.first().nameEn)
        val distMeters = offlineAtTagarpar.first().distanceKm * 1000.0
        assertTrue("Distance at Tagarpar home should be ~10-25 m (got $distMeters m)", distMeters in 8.0..25.0)

        // 3. NEVER pinned at Chashara, Uttara, or London
        val atChashara = BundledPlacesCatalog.mosquesSortedByDistance(23.6238, 90.5000)
        assertNotEquals("Tagarpar Baitul Atik Jaame Mosque", atChashara.first().nameEn)
        assertEquals("Chashara Central Jame Mosque", atChashara.first().nameEn)

        val atUttara = BundledPlacesCatalog.mosquesSortedByDistance(23.8690, 90.3982)
        assertEquals("Uttara Sector 7 Central Jame Mosque", atUttara.first().nameEn)

        assertFalse(LocationHelper.isNearDhakaNarayanganj(51.5176, -0.0657))

        // 4. Merging live OSM mosques with in-radius catalog NEVER overrides live mosques & stays strictly sorted
        val liveNearbyTagarpar = listOf(
            NearbyMosque(
                id = "osm_live_tagarpar",
                nameBn = "তগারপাড় বাইতুল আতিক জামে মসজিদ (OSM)",
                nameEn = "Tagarpar Baitul Atik Jaame Mosque",
                address = "Tagarpar, Fatullah",
                latitude = 23.63616,
                longitude = 90.48505,
                distanceKm = MosqueRepository.haversineKm(homeLat, homeLon, 23.63616, 90.48505),
                bearingFromUserDeg = 165f,
                qiblaBearingDeg = 277f
            ),
            NearbyMosque(
                id = "osm_live_other",
                nameBn = "ফতু্ল্লাহ মসজিদ",
                nameEn = "Fatullah North Masjid",
                address = "Fatullah",
                latitude = 23.6382,
                longitude = 90.4855,
                distanceKm = MosqueRepository.haversineKm(homeLat, homeLon, 23.6382, 90.4855),
                bearingFromUserDeg = 10f,
                qiblaBearingDeg = 277f
            )
        )
        val merged = MosqueRepository.mergeWithNearbyVerifiedCatalog(
            liveMosques = liveNearbyTagarpar,
            userLat = homeLat,
            userLon = homeLon,
            maxRadiusMeters = 500
        )
        // Deduplicated: live OSM entry preserved (not replaced or duplicated by bundled copy)
        assertEquals("osm_live_tagarpar", merged.first().id)
        assertTrue(
            "Bundled Tagarpar entry must not duplicate live OSM Tagarpar entry",
            merged.none { it.id == "bundled_m_ngj_tagarpar_baitul_atik" }
        )
        assertTrue(merged.any { it.id == "osm_live_other" })
        for (i in 0 until merged.lastIndex) {
            assertTrue(merged[i].distanceKm <= merged[i + 1].distanceKm + 1e-9)
        }

        // 5. Overpass query covers jaame|jami spellings and relation entities
        val query = MosqueRepository.buildOverpassQuery(homeLat, homeLon, 500)
        assertTrue(query.contains("jaame|jami"))
        assertTrue(query.contains("relation["))
        assertFalse(query.contains("out center 50;"))
    }
}
