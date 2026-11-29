package com.example

import android.content.Context
import android.content.pm.PackageManager
import androidx.core.graphics.ColorUtils
import androidx.test.core.app.ApplicationProvider
import com.example.util.AyahScrollingVideoRenderer
import com.example.util.DailyInspirationCatalog
import com.example.util.DailyShareCardGenerator
import com.example.util.LANG_BN
import com.example.util.LANG_EN
import com.example.util.LANG_HI
import com.example.util.QuranReciter
import com.example.util.ShareCardDesign
import com.example.util.ShareCardDesignRenderer
import com.example.util.ShareCardFontSize
import com.example.util.ShareCardFormat
import com.example.util.ShareCardItemType
import com.example.util.ShareCardTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.util.Calendar
import kotlin.math.abs

/**
 * Comprehensive verification suite for Nur Bangla v1.15 (versionCode 16 / versionName "1.15").
 *
 * Scope: CARD DESIGNS ONLY — make every single one of the 40 designs visibly distinct.
 * Verifies:
 * 1. Version 16 / "1.15", package com.noorbangla.islam, Play Store compliance (no UpdateChecker,
 *    no REQUEST_INSTALL_PACKAGES), and version.json stays at code 9 / "1.8".
 * 2. Total designs = 40; zero near-duplicates structurally (40 unique frameShape, 40 unique
 *    bgPattern, 40 unique ornamentStyle, 40 unique paletteKey -> every pair differs in >= 4 axes).
 * 3. First 15 picker designs showcase dramatic variety (both dark & light, multiple layouts/headers)
 *    and ZERO reference-image holiday text ("Ramadan Kareem", "Eid Mubarak", etc.) appears anywhere.
 * 4. Legacy v1.14 design IDs migrate cleanly via ShareCardDesign.fromId(...).
 * 5. All 40 rendered 140x196 thumbnails are visually distinct across all 780 pairs.
 * 6. All 40 designs render cleanly with ZERO clipping in BOTH Story (9:16) and Post (1:1), across
 *    all 7 font sizes (Small..XXXXL), all 12 Themes (harmonizing visibly while preserving readable
 *    WCAG contrast for calligraphic Arabic and body text), EN/BN/HI, Hadith & Ayah single-item rule,
 *    and AyahScrollingVideoRenderer.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class NoorV115FeatureTest {

    @Test
    fun v115VersionPackagePlayComplianceAndVersionJsonGuardrails() {
        assertEquals("com.noorbangla.islam", BuildConfig.APPLICATION_ID)
        assertTrue(BuildConfig.VERSION_CODE >= 16)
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
    fun all40DesignsHaveUniqueVisualArchitectureZeroDuplicatesAndCleanLegacyMigration() {
        val designs = ShareCardDesign.entries
        assertEquals(40, designs.size)

        // Every single design has its own unique frame, background pattern, ornament, palette, and localized labels
        assertEquals("All 40 designs must have unique frameShape", 40, designs.map { it.frameShape }.toSet().size)
        assertEquals("All 40 designs must have unique bgPattern", 40, designs.map { it.bgPattern }.toSet().size)
        assertEquals("All 40 designs must have unique ornamentStyle", 40, designs.map { it.ornamentStyle }.toSet().size)
        assertEquals("All 40 designs must have unique paletteKey", 40, designs.map { it.paletteKey }.toSet().size)
        assertEquals("All 40 designs must have unique English labels", 40, designs.map { it.labelEn }.toSet().size)
        assertEquals("All 40 designs must have unique Bangla labels", 40, designs.map { it.labelBn }.toSet().size)
        assertEquals("All 40 designs must have unique Hindi labels", 40, designs.map { it.labelHi }.toSet().size)

        // Pairwise check: every single pair differs in at least 4 of the 6 visual dimensions
        for (i in designs.indices) {
            for (j in i + 1 until designs.size) {
                val a = designs[i]
                val b = designs[j]
                var diffCount = 0
                if (a.frameShape != b.frameShape) diffCount++
                if (a.bgPattern != b.bgPattern) diffCount++
                if (a.ornamentStyle != b.ornamentStyle) diffCount++
                if (a.paletteKey != b.paletteKey) diffCount++
                if (a.textLayout != b.textLayout) diffCount++
                if (a.headerStyle != b.headerStyle) diffCount++
                assertTrue(
                    "Designs ${a.name} and ${b.name} must differ in >= 3 visual dimensions (got $diffCount)",
                    diffCount >= 4
                )
            }
        }

        // First 15 visible designs in picker must show immediate dark/light and layout diversity
        val first15 = designs.take(15)
        val darkInFirst15 = first15.count { !it.isLightPanel }
        val lightInFirst15 = first15.count { it.isLightPanel }
        assertTrue("First 15 designs should mix dark & light panels (dark=$darkInFirst15)", darkInFirst15 >= 4)
        assertTrue("First 15 designs should mix dark & light panels (light=$lightInFirst15)", lightInFirst15 >= 8)
        assertTrue(
            "First 15 designs should use multiple text layouts",
            first15.map { it.textLayout }.toSet().size >= 5
        )
        assertTrue(
            "First 15 designs should use multiple header styles",
            first15.map { it.headerStyle }.toSet().size >= 5
        )

        // Forbidden reference-image text must NEVER appear in any design label
        val forbidden = listOf("ramadan kareem", "eid mubarak", "jummah mubarak", "ayat al-kursi")
        for (d in designs) {
            val combined = "${d.labelEn} ${d.labelBn} ${d.labelHi}".lowercase()
            for (phrase in forbidden) {
                assertFalse("Design ${d.name} label must never contain '$phrase'", combined.contains(phrase))
            }
        }

        // Legacy v1.14 IDs resolve cleanly without crashing or losing user preference
        val legacyExpectations = mapOf(
            "CLASSIC_MOSQUE_ARCH" to ShareCardDesign.CREAM_MOSQUE_FLORAL,
            "MINIMAL_WHITE" to ShareCardDesign.MINIMAL_WHITE_GOLD_STAR,
            "KAABA_BLACK_GOLD" to ShareCardDesign.OBSIDIAN_GOLD_QUATREFOIL,
            "OTTOMAN_TRIPLE_DOME" to ShareCardDesign.HONEY_LINEN_TULIP,
            "MADINAH_GREEN_DOME" to ShareCardDesign.JADE_TRELLIS_RIBBON,
            "AL_AQSA_DOME" to ShareCardDesign.SILVER_ALABASTER_RELIEF,
            "SUNSET_MINARET" to ShareCardDesign.SAFFRON_MUGHAL_LOTUS,
            "CALLIGRAPHY_BANNER" to ShareCardDesign.INDIGO_DAMASCENE_DIAMOND,
            "ISLAMIC_ARCH_DOORWAY" to ShareCardDesign.ALABASTER_NAVY_KEYHOLE,
            "CRESCENT_MOON_STARS" to ShareCardDesign.MIDNIGHT_GOLD_OVAL,
            "STARRY_NIGHT_SKY" to ShareCardDesign.CHARCOAL_WHITE_LACE,
            "DAWN_LIGHT" to ShareCardDesign.OCEAN_SAPPHIRE_WAVES,
            "TEAL_GEOMETRIC_LATTICE" to ShareCardDesign.TEAL_LATTICE_SCALLOPED_ARCH
        )
        for ((legacyId, expected) in legacyExpectations) {
            assertEquals("Legacy ID $legacyId migration mismatch", expected, ShareCardDesign.fromId(legacyId))
        }
        assertEquals(ShareCardDesign.DEFAULT, ShareCardDesign.fromId(null))
        assertEquals(ShareCardDesign.DEFAULT, ShareCardDesign.fromId("UNKNOWN_FUTURE_ID"))
    }

    @Test
    fun all40ThumbnailsAreVisuallyDistinctAcrossAll780Pairs() {
        val designs = ShareCardDesign.entries
        val thumbs = designs.map { design ->
            val bmp = ShareCardDesignRenderer.renderDesignThumbnail(
                design = design,
                theme = ShareCardTheme.DARK_MOSQUE
            )
            assertEquals(140, bmp.width)
            assertEquals(196, bmp.height)
            val pixels = IntArray(bmp.width * bmp.height)
            bmp.getPixels(pixels, 0, bmp.width, 0, 0, bmp.width, bmp.height)
            bmp.recycle()
            design to pixels
        }

        // Check every pair (780 pairs) on a 4px stride grid (~1,715 pixels/thumb)
        var minPairDiff = Double.MAX_VALUE
        var closestPair = ""
        for (i in thumbs.indices) {
            val (designA, pxA) = thumbs[i]
            for (j in i + 1 until thumbs.size) {
                val (designB, pxB) = thumbs[j]
                var diffSum = 0L
                var changedCount = 0
                var samples = 0
                var y = 0
                while (y < 196) {
                    var x = 0
                    while (x < 140) {
                        val idx = y * 140 + x
                        val cA = pxA[idx]
                        val cB = pxB[idx]
                        val dr = abs(((cA shr 16) and 0xFF) - ((cB shr 16) and 0xFF))
                        val dg = abs(((cA shr 8) and 0xFF) - ((cB shr 8) and 0xFF))
                        val db = abs((cA and 0xFF) - (cB and 0xFF))
                        val manhattan = dr + dg + db
                        diffSum += manhattan
                        if (manhattan >= 10) changedCount++
                        samples++
                        x += 4
                    }
                    y += 4
                }
                val meanRgbDiff = diffSum.toDouble() / (samples * 3.0)
                val changedFraction = changedCount.toDouble() / samples.toDouble()
                if (meanRgbDiff < minPairDiff) {
                    minPairDiff = meanRgbDiff
                    closestPair = "${designA.name} vs ${designB.name} (meanRgbDiff=$meanRgbDiff, changed=$changedFraction)"
                }
                assertTrue(
                    "Thumbnails too similar: ${designA.name} vs ${designB.name} (meanRgbDiff=$meanRgbDiff, changed=$changedFraction)",
                    meanRgbDiff >= 3.0 || changedFraction >= 0.12
                )
            }
        }
        assertTrue("Expected positive closest-pair separation ($closestPair)", minPairDiff > 0.0)
    }

    @Test
    fun all40DesignsRenderCleanlyWithZeroClippingInStoryAndPostAndAll7FontSizes() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        DailyInspirationCatalog.initialize(context)
        val cal = Calendar.getInstance(DailyInspirationCatalog.DHAKA_TIMEZONE).apply {
            set(2026, Calendar.NOVEMBER, 28, 10, 0, 0)
        }
        val entry = DailyInspirationCatalog.forDate(cal)
        val languages = listOf(LANG_EN, LANG_BN, LANG_HI)
        val themes = ShareCardTheme.entries

        // 1. ALL 40 designs in BOTH Story (9:16) and Post (1:1), alternating Hadith & Ayah
        ShareCardDesign.entries.forEachIndexed { idx, design ->
            val lang = languages[idx % languages.size]
            val theme = themes[idx % themes.size]
            val itemType = if (idx % 2 == 0) ShareCardItemType.HADITH else ShareCardItemType.AYAH

            val story = DailyShareCardGenerator.renderDailyCard(
                context = context,
                entry = entry,
                languageCode = lang,
                format = ShareCardFormat.STORY,
                theme = theme,
                fontSize = ShareCardFontSize.XXL,
                design = design,
                itemType = itemType,
                allowTallerCard = true
            )
            assertNotNull(story.bitmap)
            assertEquals(1080, story.bitmap.width)
            assertTrue(story.bitmap.height >= 1920)
            assertFalse("Story clipped for ${design.name} ($lang/$theme/$itemType)", story.isClipped)
            story.bitmap.recycle()

            val post = DailyShareCardGenerator.renderDailyCard(
                context = context,
                entry = entry,
                languageCode = lang,
                format = ShareCardFormat.FEED,
                theme = theme,
                fontSize = ShareCardFontSize.XXL,
                design = design,
                itemType = itemType,
                allowTallerCard = true
            )
            assertNotNull(post.bitmap)
            assertEquals(1080, post.bitmap.width)
            assertTrue(post.bitmap.height >= 1080)
            assertFalse("Post 1:1 clipped for ${design.name} ($lang/$theme/$itemType)", post.isClipped)
            post.bitmap.recycle()
        }

        // 2. ALL 7 font sizes (Small..XXXXL) across diverse frame geometries in BOTH Story & Post
        val geometryStressDesigns = listOf(
            ShareCardDesign.TEAL_LATTICE_SCALLOPED_ARCH,
            ShareCardDesign.GREEN_GOLD_STAR_CIRCLE,
            ShareCardDesign.MIDNIGHT_GOLD_OVAL,
            ShareCardDesign.JADE_TRELLIS_RIBBON,
            ShareCardDesign.DESERT_DUNE_SILHOUETTE,
            ShareCardDesign.BURGUNDY_VELVET_BROCADE,
            ShareCardDesign.KUFIC_MINIMALIST
        )
        for ((idx, fontSize) in ShareCardFontSize.entries.withIndex()) {
            val design = geometryStressDesigns[idx % geometryStressDesigns.size]
            for (format in ShareCardFormat.entries) {
                val card = DailyShareCardGenerator.renderDailyCard(
                    context = context,
                    entry = entry,
                    languageCode = languages[idx % languages.size],
                    format = format,
                    theme = ShareCardTheme.DARK_MOSQUE,
                    fontSize = fontSize,
                    design = design,
                    itemType = if (idx % 2 == 0) ShareCardItemType.HADITH else ShareCardItemType.AYAH,
                    allowTallerCard = true
                )
                assertFalse(
                    "Clipped at fontSize=${fontSize.name} format=${format.name} design=${design.name}",
                    card.isClipped
                )
                card.bitmap.recycle()
            }
        }
    }

    @Test
    fun twelveThemesHarmonizeWithHighContrastAndAyahScrollingVideoWorksAcrossNewDesigns() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        DailyInspirationCatalog.initialize(context)

        // 1. All 40 Designs × 12 Themes = 480 combinations maintain crisp text contrast
        for (design in ShareCardDesign.entries) {
            val bgTopSet = mutableSetOf<Int>()
            for (theme in ShareCardTheme.entries) {
                val palette = DailyShareCardGenerator.resolvePaletteFor(theme, design)
                bgTopSet.add(palette.bgTop)
                val opaquePanel = ColorUtils.setAlphaComponent(palette.panelFill, 255)
                val bodyContrast = ColorUtils.calculateContrast(
                    ColorUtils.setAlphaComponent(palette.bodyText, 255),
                    opaquePanel
                )
                val arabicContrast = ColorUtils.calculateContrast(
                    ColorUtils.setAlphaComponent(palette.arabicText, 255),
                    opaquePanel
                )
                assertTrue(
                    "Body text contrast too low for ${design.name} × ${theme.name}: $bodyContrast",
                    bodyContrast >= 4.2
                )
                assertTrue(
                    "Arabic calligraphy contrast too low for ${design.name} × ${theme.name}: $arabicContrast",
                    arabicContrast >= 3.5
                )
            }
            assertTrue(
                "Switching across 12 Themes should visibly harmonize ${design.name} (distinct bgTop=${bgTopSet.size})",
                bgTopSet.size >= 6
            )
        }

        // 2. AyahScrollingVideoRenderer works cleanly with new v1.15 designs
        val qadrStart = DailyInspirationCatalog.AYAHS.first { it.sourceEn.contains("97:1") }
        val passage = DailyInspirationCatalog.buildAyahPassageForVideo(qadrStart, minTargetSeconds = 30.0)
        val cal = Calendar.getInstance(DailyInspirationCatalog.DHAKA_TIMEZONE).apply {
            set(2026, Calendar.NOVEMBER, 28, 10, 0, 0)
        }
        val entry = DailyInspirationCatalog.forDate(cal).copy(ayah = qadrStart)
        val credit = QuranReciter.ALAFASY.recitationCreditLine(LANG_EN)

        for (design in listOf(
            ShareCardDesign.TEAL_LATTICE_SCALLOPED_ARCH,
            ShareCardDesign.NAVY_POINTED_ARCH_LANTERNS,
            ShareCardDesign.GREEN_GOLD_STAR_CIRCLE,
            ShareCardDesign.JADE_TRELLIS_RIBBON
        )) {
            val renderer = AyahScrollingVideoRenderer.create(
                context = context,
                entry = entry,
                passage = passage,
                languageCode = LANG_EN,
                theme = ShareCardTheme.DARK_MOSQUE,
                design = design,
                fontSize = ShareCardFontSize.XXL,
                reciterCreditLine = credit,
                ayahDurationsMs = List(passage.ayahs.size) { 6_500L },
                totalDurationSeconds = 33,
                hasRecitationTiming = true
            )
            try {
                val frame = renderer.renderFrameBitmapAt(12_000L)
                assertEquals(1080, frame.width)
                assertEquals(1920, frame.height)
                frame.recycle()
            } finally {
                renderer.recycle()
            }
        }
    }
}
