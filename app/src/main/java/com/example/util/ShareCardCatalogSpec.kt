package com.example.util

import android.graphics.Color
import android.text.Layout
import androidx.core.graphics.ColorUtils

/**
 * Curated signature color palettes, Theme-to-Design color harmonization, and per-design
 * architectural layout metrics for all 40 distinct [ShareCardDesign]s (v1.15).
 *
 * Design Philosophy:
 * - On the default theme ([ShareCardTheme.DARK_MOSQUE]), every design displays its full,
 *   unmistakable signature color identity so all 40 tiles in the Design Picker look
 *   radically distinct at a glance.
 * - When the user selects any of the other 11 [ShareCardTheme]s, the theme smoothly tints
 *   the design's background & accent hues while keeping the design's architectural frame,
 *   pattern, light/dark panel contrast, and calligraphic Arabic legibility intact.
 */
internal object ShareCardCatalogSpec {

    private data class RawDesignPalette(
        val bgTop: Int,
        val bgBottom: Int,
        val panelFill: Int,
        val panelStroke: Int,
        val accent: Int,
        val badgeBg: Int,
        val badgeText: Int,
        val headerText: Int,
        val arabicInk: Int,
        val bodyText: Int,
        val sourceText: Int,
        val divider: Int,
        val isLightBg: Boolean,
        val isLightPanel: Boolean
    )

    private fun hex(s: String): Int = Color.parseColor(s)

    private fun signatureSpecFor(design: ShareCardDesign): RawDesignPalette = when (design) {
        // 1. Teal geometric lattice + crisp white scalloped arch + gold ornament + deep teal calligraphy
        ShareCardDesign.TEAL_LATTICE_SCALLOPED_ARCH -> RawDesignPalette(
            bgTop = hex("#0B5B63"), bgBottom = hex("#063A42"),
            panelFill = hex("#FFFFFF"), panelStroke = hex("#D4A94A"),
            accent = hex("#E0B85A"), badgeBg = hex("#E7F4F5"), badgeText = hex("#0A4E56"),
            headerText = hex("#FFFDF7"), arabicInk = hex("#0B5563"),
            bodyText = hex("#1E2E30"), sourceText = hex("#587073"),
            divider = hex("#D4A94A"), isLightBg = false, isLightPanel = true
        )

        // 2. Deep navy starry night + gold pointed-arch frame + hanging gold lanterns + luminous gold Arabic
        ShareCardDesign.NAVY_POINTED_ARCH_LANTERNS -> RawDesignPalette(
            bgTop = hex("#0A1736"), bgBottom = hex("#132854"),
            panelFill = hex("#0F2046"), panelStroke = hex("#E7BE5E"),
            accent = hex("#F2CA6B"), badgeBg = hex("#1B3368"), badgeText = hex("#FCE49E"),
            headerText = hex("#F7D98B"), arabicInk = hex("#F7D47A"),
            bodyText = hex("#F1F5FB"), sourceText = hex("#C2D2EA"),
            divider = hex("#E7BE5E"), isLightBg = false, isLightPanel = false
        )

        // 3. Emerald geometric mosaic top band + warm cream lower center + hanging gold lanterns
        ShareCardDesign.EMERALD_BAND_CREAM_CENTER -> RawDesignPalette(
            bgTop = hex("#0D5A3F"), bgBottom = hex("#FBF5E8"),
            panelFill = hex("#FFFDF7"), panelStroke = hex("#C89B3C"),
            accent = hex("#D9AD4B"), badgeBg = hex("#E5F2EC"), badgeText = hex("#0B4F37"),
            headerText = hex("#FCE7AC"), arabicInk = hex("#0D4F37"),
            bodyText = hex("#1F2B24"), sourceText = hex("#4E6B5B"),
            divider = hex("#C89B3C"), isLightBg = true, isLightPanel = true
        )

        // 4. White Carrara marble + thin gold double-line arch + single gold rosette + deep navy Arabic
        ShareCardDesign.WHITE_MARBLE_GOLD_ARCH -> RawDesignPalette(
            bgTop = hex("#FAFAFA"), bgBottom = hex("#ECEEF0"),
            panelFill = hex("#FFFFFF"), panelStroke = hex("#C69D48"),
            accent = hex("#C69D48"), badgeBg = hex("#F4EFE3"), badgeText = hex("#70541B"),
            headerText = hex("#1B2D4F"), arabicInk = hex("#15294E"),
            bodyText = hex("#262D38"), sourceText = hex("#5B6472"),
            divider = hex("#C69D48"), isLightBg = true, isLightPanel = true
        )

        // 5. Jet black + bold gold quatrefoil lattice + gold arch frame + champagne gold Arabic
        ShareCardDesign.OBSIDIAN_GOLD_QUATREFOIL -> RawDesignPalette(
            bgTop = hex("#0A0A0C"), bgBottom = hex("#151310"),
            panelFill = hex("#11100E"), panelStroke = hex("#E3B94F"),
            accent = hex("#F0C85E"), badgeBg = hex("#241F14"), badgeText = hex("#FBE08C"),
            headerText = hex("#F0C85E"), arabicInk = hex("#F5D16E"),
            bodyText = hex("#F6F3EC"), sourceText = hex("#D5C7A3"),
            divider = hex("#D9AE43"), isLightBg = false, isLightPanel = false
        )

        // 6. Warm cream + soft grey mosque-silhouette arch + delicate floral pattern + charcoal Arabic
        ShareCardDesign.CREAM_MOSQUE_FLORAL -> RawDesignPalette(
            bgTop = hex("#F9F3E7"), bgBottom = hex("#EFE5D3"),
            panelFill = hex("#FFFDF9"), panelStroke = hex("#9AA39C"),
            accent = hex("#7E8C82"), badgeBg = hex("#ECE8DF"), badgeText = hex("#3F4A42"),
            headerText = hex("#455248"), arabicInk = hex("#2D3A34"),
            bodyText = hex("#323834"), sourceText = hex("#6A746C"),
            divider = hex("#A9B0A6"), isLightBg = true, isLightPanel = true
        )

        // 7. Dark charcoal matte slate + intricate white lace ornamental frame + pearl white Arabic
        ShareCardDesign.CHARCOAL_WHITE_LACE -> RawDesignPalette(
            bgTop = hex("#22252A"), bgBottom = hex("#16181C"),
            panelFill = hex("#1D2026"), panelStroke = hex("#F3F4F6"),
            accent = hex("#E5E7EB"), badgeBg = hex("#30353E"), badgeText = hex("#FFFFFF"),
            headerText = hex("#FFFFFF"), arabicInk = hex("#FFFFFF"),
            bodyText = hex("#ECEEF2"), sourceText = hex("#C2C7D0"),
            divider = hex("#D1D5DB"), isLightBg = false, isLightPanel = false
        )

        // 8. Pure white + full baroque gold ornate filigree border + clean white center + bronze-gold Arabic
        ShareCardDesign.WHITE_GOLD_FILIGREE -> RawDesignPalette(
            bgTop = hex("#FFFFFF"), bgBottom = hex("#F8F4EC"),
            panelFill = hex("#FFFFFF"), panelStroke = hex("#C6932E"),
            accent = hex("#C6932E"), badgeBg = hex("#FBF2DC"), badgeText = hex("#7C5510"),
            headerText = hex("#8C6214"), arabicInk = hex("#7A5210"),
            bodyText = hex("#2A2318"), sourceText = hex("#786548"),
            divider = hex("#C6932E"), isLightBg = true, isLightPanel = true
        )

        // 9. Midnight blue + large luminous gold oval frame + twin side lanterns + warm gold Arabic
        ShareCardDesign.MIDNIGHT_GOLD_OVAL -> RawDesignPalette(
            bgTop = hex("#0C1A3D"), bgBottom = hex("#070F26"),
            panelFill = hex("#10214D"), panelStroke = hex("#EFC968"),
            accent = hex("#F4D275"), badgeBg = hex("#1A316B"), badgeText = hex("#FFE8A3"),
            headerText = hex("#F4D275"), arabicInk = hex("#F8D878"),
            bodyText = hex("#EFF4FC"), sourceText = hex("#BFD0EB"),
            divider = hex("#EFC968"), isLightBg = false, isLightPanel = false
        )

        // 10. Warm sandstone beige + carved pointed dome arch + subtle geometric star watermark
        ShareCardDesign.SANDSTONE_POINTED_DOME -> RawDesignPalette(
            bgTop = hex("#EFE1C8"), bgBottom = hex("#DEC7A2"),
            panelFill = hex("#FBF4E7"), panelStroke = hex("#9E6F3A"),
            accent = hex("#94622D"), badgeBg = hex("#EBD9BC"), badgeText = hex("#5E3A14"),
            headerText = hex("#613C16"), arabicInk = hex("#5A3411"),
            bodyText = hex("#302113"), sourceText = hex("#76583A"),
            divider = hex("#B3824A"), isLightBg = true, isLightPanel = true
        )

        // 11. Royal purple carpet pattern border + crisp white center card + royal plum Arabic
        ShareCardDesign.ROYAL_PURPLE_CARPET -> RawDesignPalette(
            bgTop = hex("#42155A"), bgBottom = hex("#2A0C3B"),
            panelFill = hex("#FFFFFF"), panelStroke = hex("#D8AD4C"),
            accent = hex("#E8C268"), badgeBg = hex("#F3E8F9"), badgeText = hex("#4A1666"),
            headerText = hex("#F8DF9D"), arabicInk = hex("#45155E"),
            bodyText = hex("#251A2C"), sourceText = hex("#6B4E7A"),
            divider = hex("#C99B3E"), isLightBg = false, isLightPanel = true
        )

        // 12. Teal-and-gold Moroccan zellige tile pattern + crisp white horseshoe Mihrab arch
        ShareCardDesign.MOROCCAN_TILE_MIHRAB -> RawDesignPalette(
            bgTop = hex("#0F6C70"), bgBottom = hex("#094B50"),
            panelFill = hex("#FFFDF9"), panelStroke = hex("#D8A63C"),
            accent = hex("#EAB94B"), badgeBg = hex("#E4F4F4"), badgeText = hex("#0C5559"),
            headerText = hex("#FCE39C"), arabicInk = hex("#0B5459"),
            bodyText = hex("#1B2D2E"), sourceText = hex("#4E6F72"),
            divider = hex("#D8A63C"), isLightBg = false, isLightPanel = true
        )

        // 13. Minimal pure white + one thin gold line frame + small gold star ornament — nothing else
        ShareCardDesign.MINIMAL_WHITE_GOLD_STAR -> RawDesignPalette(
            bgTop = hex("#FFFFFF"), bgBottom = hex("#FCFCFA"),
            panelFill = hex("#FFFFFF"), panelStroke = hex("#C7A355"),
            accent = hex("#C7A355"), badgeBg = hex("#F7F4EC"), badgeText = hex("#6B531E"),
            headerText = hex("#1E2430"), arabicInk = hex("#18253E"),
            bodyText = hex("#252930"), sourceText = hex("#676E7A"),
            divider = hex("#D8C18B"), isLightBg = true, isLightPanel = true
        )

        // 14. Forest green & gold 8-point star pattern + crisp white circular center medallion
        ShareCardDesign.GREEN_GOLD_STAR_CIRCLE -> RawDesignPalette(
            bgTop = hex("#0F5736"), bgBottom = hex("#093922"),
            panelFill = hex("#FFFFFF"), panelStroke = hex("#D7AD4B"),
            accent = hex("#E7C05E"), badgeBg = hex("#E6F4EC"), badgeText = hex("#0E4E30"),
            headerText = hex("#FCE39D"), arabicInk = hex("#0D4E2F"),
            bodyText = hex("#1B2B22"), sourceText = hex("#4B6B58"),
            divider = hex("#D7AD4B"), isLightBg = false, isLightPanel = true
        )

        // 15. Warm sunlit ivory + ornate gold corner-flourish frame (ornaments ONLY in 4 corners)
        ShareCardDesign.IVORY_GOLD_CORNER_FLOURISH -> RawDesignPalette(
            bgTop = hex("#FDF8EC"), bgBottom = hex("#F5EBD6"),
            panelFill = hex("#FFFDF7"), panelStroke = hex("#B98B33"),
            accent = hex("#B98B33"), badgeBg = hex("#F3E8CE"), badgeText = hex("#6B4B12"),
            headerText = hex("#4D3510"), arabicInk = hex("#23324D"),
            bodyText = hex("#2E261B"), sourceText = hex("#7A6444"),
            divider = hex("#C79B42"), isLightBg = true, isLightPanel = true
        )

        // 16. Cobalt & turquoise Blue Iznik ceramic tile + white beveled octagon center
        ShareCardDesign.BLUE_IZNIK_OCTAGON -> RawDesignPalette(
            bgTop = hex("#144991"), bgBottom = hex("#0D326B"),
            panelFill = hex("#FFFFFF"), panelStroke = hex("#26A5B8"),
            accent = hex("#3CC6D8"), badgeBg = hex("#E6F3FA"), badgeText = hex("#103E7D"),
            headerText = hex("#E4F7FA"), arabicInk = hex("#123F82"),
            bodyText = hex("#1D283A"), sourceText = hex("#4E678A"),
            divider = hex("#26A5B8"), isLightBg = false, isLightPanel = true
        )

        // 17. Deep burgundy damask velvet + warm cream stepped manuscript folio
        ShareCardDesign.BURGUNDY_VELVET_BROCADE -> RawDesignPalette(
            bgTop = hex("#5E1124"), bgBottom = hex("#380814"),
            panelFill = hex("#FCF6EA"), panelStroke = hex("#CFA144"),
            accent = hex("#E2B657"), badgeBg = hex("#F3E3E6"), badgeText = hex("#5C1124"),
            headerText = hex("#FBE09C"), arabicInk = hex("#5A1023"),
            bodyText = hex("#2D181D"), sourceText = hex("#7A4954"),
            divider = hex("#CFA144"), isLightBg = false, isLightPanel = true
        )

        // 18. Cool alabaster white + bold deep-navy solid keyhole arch
        ShareCardDesign.ALABASTER_NAVY_KEYHOLE -> RawDesignPalette(
            bgTop = hex("#EEF2F7"), bgBottom = hex("#DCE4EE"),
            panelFill = hex("#FFFFFF"), panelStroke = hex("#162B54"),
            accent = hex("#162B54"), badgeBg = hex("#E5ECF6"), badgeText = hex("#13264A"),
            headerText = hex("#13264A"), arabicInk = hex("#142A54"),
            bodyText = hex("#202938"), sourceText = hex("#546278"),
            divider = hex("#C69A42"), isLightBg = true, isLightPanel = true
        )

        // 19. Warm amber sunset + layered golden desert dunes at bottom + frosted cream upper card
        ShareCardDesign.DESERT_DUNE_SILHOUETTE -> RawDesignPalette(
            bgTop = hex("#C76B32"), bgBottom = hex("#7A3516"),
            panelFill = hex("#FFF8ED"), panelStroke = hex("#D48A42"),
            accent = hex("#F4B668"), badgeBg = hex("#FAE9D4"), badgeText = hex("#853E14"),
            headerText = hex("#FFF3DF"), arabicInk = hex("#7E3612"),
            bodyText = hex("#322015"), sourceText = hex("#82593B"),
            divider = hex("#D48A42"), isLightBg = false, isLightPanel = true
        )

        // 20. Soft blush rosewater paper + elliptical rose-gold botanical wreath + deep plum Arabic
        ShareCardDesign.ROSEWATER_BOTANICAL_WREATH -> RawDesignPalette(
            bgTop = hex("#FBEFF1"), bgBottom = hex("#F2DCE1"),
            panelFill = hex("#FFFDFD"), panelStroke = hex("#B97482"),
            accent = hex("#B36A79"), badgeBg = hex("#F6E3E7"), badgeText = hex("#6F2D3D"),
            headerText = hex("#6B2A3A"), arabicInk = hex("#5E2232"),
            bodyText = hex("#332126"), sourceText = hex("#805862"),
            divider = hex("#C88A97"), isLightBg = true, isLightPanel = true
        )

        // 21. Seafoam turquoise Mashrabiya lattice + twin arched white palace shutters
        ShareCardDesign.TURQUOISE_MASHRABIYA_WINDOW -> RawDesignPalette(
            bgTop = hex("#1CA39C"), bgBottom = hex("#107370"),
            panelFill = hex("#FFFFFF"), panelStroke = hex("#C98E4B"),
            accent = hex("#E5B672"), badgeBg = hex("#E4F7F6"), badgeText = hex("#0E625E"),
            headerText = hex("#FFFDF7"), arabicInk = hex("#0C5E5B"),
            bodyText = hex("#1C2D2C"), sourceText = hex("#4E7370"),
            divider = hex("#C98E4B"), isLightBg = false, isLightPanel = true
        )

        // 22. Muted olive-sage stucco + triple horseshoe arcade header + warm parchment card
        ShareCardDesign.OLIVE_ANDALUSIAN_PLASTER -> RawDesignPalette(
            bgTop = hex("#556B45"), bgBottom = hex("#384A2C"),
            panelFill = hex("#FAF7EE"), panelStroke = hex("#B8984C"),
            accent = hex("#D8BA6A"), badgeBg = hex("#E9EFE3"), badgeText = hex("#384B2B"),
            headerText = hex("#F7ECC8"), arabicInk = hex("#334726"),
            bodyText = hex("#262E22"), sourceText = hex("#5D6B52"),
            divider = hex("#B8984C"), isLightBg = false, isLightPanel = true
        )

        // 23. Warm saffron-ochre + cusped Mughal lotus arch + cream panel + deep mahogany Arabic
        ShareCardDesign.SAFFRON_MUGHAL_LOTUS -> RawDesignPalette(
            bgTop = hex("#D4891C"), bgBottom = hex("#9E5B0E"),
            panelFill = hex("#FFFBF2"), panelStroke = hex("#8C3B14"),
            accent = hex("#F7D47A"), badgeBg = hex("#FCEFD6"), badgeText = hex("#7E3610"),
            headerText = hex("#FFF7E4"), arabicInk = hex("#6F2D0E"),
            bodyText = hex("#2F1E12"), sourceText = hex("#7A5233"),
            divider = hex("#C27C28"), isLightBg = false, isLightPanel = true
        )

        // 24. Royal indigo + turquoise Damascene diamond weave + elongated hexagonal gold frame
        ShareCardDesign.INDIGO_DAMASCENE_DIAMOND -> RawDesignPalette(
            bgTop = hex("#1B2163"), bgBottom = hex("#0F1340"),
            panelFill = hex("#14194F"), panelStroke = hex("#4AD1CE"),
            accent = hex("#F2C966"), badgeBg = hex("#232C7A"), badgeText = hex("#8CF0ED"),
            headerText = hex("#F7D884"), arabicInk = hex("#F7D87C"),
            bodyText = hex("#F0F4FF"), sourceText = hex("#A9DCE2"),
            divider = hex("#4AD1CE"), isLightBg = false, isLightPanel = false
        )

        // 25. Deep espresso walnut carved jali wood + warm linen scroll with bronze rollers
        ShareCardDesign.ESPRESSO_CARVED_JALI -> RawDesignPalette(
            bgTop = hex("#3B2314"), bgBottom = hex("#21120A"),
            panelFill = hex("#F8F1E3"), panelStroke = hex("#B07A42"),
            accent = hex("#D49B5C"), badgeBg = hex("#EFE3CC"), badgeText = hex("#4B2B16"),
            headerText = hex("#F3D5A8"), arabicInk = hex("#422311"),
            bodyText = hex("#2C1E14"), sourceText = hex("#74553E"),
            divider = hex("#B07A42"), isLightBg = false, isLightPanel = true
        )

        // 26. Crisp off-white canvas + asymmetric 22% right-side emerald-jade trellis ribbon
        ShareCardDesign.JADE_TRELLIS_RIBBON -> RawDesignPalette(
            bgTop = hex("#FAFBF9"), bgBottom = hex("#EFF4F0"),
            panelFill = hex("#FFFFFF"), panelStroke = hex("#136F52"),
            accent = hex("#136F52"), badgeBg = hex("#E4F4EE"), badgeText = hex("#0E543E"),
            headerText = hex("#0D523C"), arabicInk = hex("#0D523C"),
            bodyText = hex("#1E2924"), sourceText = hex("#536E62"),
            divider = hex("#C9A044"), isLightBg = true, isLightPanel = true
        )

        // 27. Deep aubergine plum + rose-gold beveled frame + tasbih pearl corner beads
        ShareCardDesign.PLUM_ROSE_GOLD_ARABESQUE -> RawDesignPalette(
            bgTop = hex("#36122E"), bgBottom = hex("#1E091A"),
            panelFill = hex("#2B0E25"), panelStroke = hex("#E6A89E"),
            accent = hex("#F0B8AE"), badgeBg = hex("#4A1B3F"), badgeText = hex("#FCD7CE"),
            headerText = hex("#F7C7BE"), arabicInk = hex("#F9CFC4"),
            bodyText = hex("#FBF2F4"), sourceText = hex("#DFB6BD"),
            divider = hex("#E6A89E"), isLightBg = false, isLightPanel = false
        )

        // 28. Cool limestone silver-grey architectural relief + fluted twin stone columns + white panel
        ShareCardDesign.SILVER_ALABASTER_RELIEF -> RawDesignPalette(
            bgTop = hex("#D5DBE1"), bgBottom = hex("#B9C2CC"),
            panelFill = hex("#FFFFFF"), panelStroke = hex("#5A6878"),
            accent = hex("#465566"), badgeBg = hex("#E8EDF2"), badgeText = hex("#2C3B4D"),
            headerText = hex("#243344"), arabicInk = hex("#1F334D"),
            bodyText = hex("#242C36"), sourceText = hex("#5A6776"),
            divider = hex("#7E8D9E"), isLightBg = true, isLightPanel = true
        )

        // 29. Deep ocean sapphire + golden concentric wave arcs + starry twilight open flow
        ShareCardDesign.OCEAN_SAPPHIRE_WAVES -> RawDesignPalette(
            bgTop = hex("#08294D"), bgBottom = hex("#0D4C7A"),
            panelFill = hex("#0B3763"), panelStroke = hex("#6EC7E8"),
            accent = hex("#F4D47A"), badgeBg = hex("#124D82"), badgeText = hex("#D8F3FF"),
            headerText = hex("#F7DC8C"), arabicInk = hex("#F9DF8E"),
            bodyText = hex("#F0F8FF"), sourceText = hex("#B4DBF0"),
            divider = hex("#6EC7E8"), isLightBg = false, isLightPanel = false
        )

        // 30. Warm honey-linen paper + top & bottom Ottoman crimson & gold tulip tapestry bands
        ShareCardDesign.HONEY_LINEN_TULIP -> RawDesignPalette(
            bgTop = hex("#F7ECD7"), bgBottom = hex("#EDE0C4"),
            panelFill = hex("#FFFDF7"), panelStroke = hex("#A32234"),
            accent = hex("#A32234"), badgeBg = hex("#F8E4E7"), badgeText = hex("#7F1726"),
            headerText = hex("#FCE39C"), arabicInk = hex("#841828"),
            bodyText = hex("#2B211A"), sourceText = hex("#7A5344"),
            divider = hex("#C89B3C"), isLightBg = true, isLightPanel = true
        )

        // 31–40 handled by ShareCardPremiumDesigns.resolveSignaturePalette
        else -> RawDesignPalette(
            bgTop = hex("#0B3D32"), bgBottom = hex("#072922"),
            panelFill = hex("#0E4A3D"), panelStroke = hex("#E2B954"),
            accent = hex("#E2B954"), badgeBg = hex("#135849"), badgeText = hex("#FCE39C"),
            headerText = hex("#FFFFFF"), arabicInk = hex("#F5D378"),
            bodyText = hex("#F5F8F6"), sourceText = hex("#C6DBD1"),
            divider = hex("#E2B954"), isLightBg = false, isLightPanel = false
        )
    }

    /**
     * Resolves the final high-contrast [ResolvedCardPalette] for any of the 40 designs × 12 themes.
     * - On default theme [ShareCardTheme.DARK_MOSQUE], preserves 100% pure signature palette so all
     *   40 designs look dramatically different right out of the box.
     * - On any of the other 11 themes, smoothly harmonizes the theme's background and accent colors
     *   with the design while preserving light/dark panel contrast and calligraphic readability.
     */
    fun resolvePalette(
        design: ShareCardDesign,
        theme: ShareCardTheme,
        themeBgTop: Int,
        themeBgBottom: Int,
        themeOrnateGold: Int
    ): ResolvedCardPalette {
        val raw = signatureSpecFor(design)
        val isDefaultTheme = theme == ShareCardTheme.DARK_MOSQUE

        // Smooth theme harmonization when user explicitly chooses one of the other 11 themes
        val bgBlend = when {
            isDefaultTheme -> 0f
            raw.isLightBg -> 0.18f
            else -> 0.44f
        }
        val accentBlend = if (isDefaultTheme) 0f else 0.42f

        val bgTop = if (bgBlend > 0f) ColorUtils.blendARGB(raw.bgTop, themeBgTop, bgBlend) else raw.bgTop
        val bgBottom = if (bgBlend > 0f) ColorUtils.blendARGB(raw.bgBottom, themeBgBottom, bgBlend) else raw.bgBottom
        var accent = if (accentBlend > 0f) ColorUtils.blendARGB(raw.accent, themeOrnateGold, accentBlend) else raw.accent

        // Ensure accent stays crisp on light surfaces
        if (raw.isLightPanel && ColorUtils.calculateLuminance(accent) > 0.56) {
            accent = ColorUtils.blendARGB(accent, hex("#593B0E"), 0.45f)
        }

        val panelFill = when {
            isDefaultTheme -> raw.panelFill
            raw.isLightPanel -> ColorUtils.blendARGB(raw.panelFill, Color.WHITE, 0.25f)
            else -> ColorUtils.blendARGB(raw.panelFill, bgTop, 0.42f)
        }
        val panelStroke = if (accentBlend > 0f) {
            ColorUtils.blendARGB(raw.panelStroke, accent, 0.55f)
        } else {
            raw.panelStroke
        }
        val badgeBg = if (isDefaultTheme) {
            raw.badgeBg
        } else if (raw.isLightPanel) {
            ColorUtils.blendARGB(raw.badgeBg, accent, 0.12f)
        } else {
            ColorUtils.blendARGB(panelFill, accent, 0.22f)
        }

        // Strict WCAG readability guard on Arabic ink, body text, badge text, and source text
        val panelIsLight = ColorUtils.calculateLuminance(panelFill) > 0.45
        val arabicInk = if (panelIsLight) {
            if (ColorUtils.calculateLuminance(raw.arabicInk) > 0.22) hex("#15294E") else raw.arabicInk
        } else {
            if (ColorUtils.calculateLuminance(raw.arabicInk) < 0.45) hex("#F7D87C") else raw.arabicInk
        }
        val bodyText = if (panelIsLight) {
            if (ColorUtils.calculateLuminance(raw.bodyText) > 0.16) hex("#1F2429") else raw.bodyText
        } else {
            if (ColorUtils.calculateLuminance(raw.bodyText) < 0.65) hex("#F4F6F9") else raw.bodyText
        }
        val sourceText = if (panelIsLight) raw.sourceText else raw.sourceText
        val badgeText = if (ColorUtils.calculateLuminance(badgeBg) > 0.42) {
            if (ColorUtils.calculateLuminance(raw.badgeText) > 0.22) hex("#2D2114") else raw.badgeText
        } else {
            if (ColorUtils.calculateLuminance(raw.badgeText) < 0.55) hex("#FCE6A2") else raw.badgeText
        }
        val arabicShadow = if (panelIsLight) {
            Color.argb(26, 20, 24, 34)
        } else {
            Color.argb(120, 0, 0, 0)
        }

        return ResolvedCardPalette(
            bgTop = bgTop,
            bgBottom = bgBottom,
            panelFill = panelFill,
            panelStroke = panelStroke,
            ornateGold = accent,
            silhouetteFill = ColorUtils.setAlphaComponent(accent, if (raw.isLightBg) 42 else 56),
            badgeBg = badgeBg,
            badgeText = badgeText,
            titleText = raw.headerText,
            arabicText = arabicInk,
            bodyText = bodyText,
            sourceText = sourceText,
            dividerColor = if (accentBlend > 0f) ColorUtils.blendARGB(raw.divider, accent, 0.45f) else raw.divider,
            isLightSurface = raw.isLightBg,
            isLightPanel = panelIsLight,
            arabicShadowColor = arabicShadow
        )
    }

    /**
     * Resolves architectural layout bounds and text alignment for ALL 40 designs, ensuring
     * generous breathing room for arches, ovals, circles, split ribbons, top bands, and
     * horizon art so ornaments NEVER touch or crowd text.
     */
    fun metricsForDesign(
        design: ShareCardDesign,
        width: Int,
        isStory: Boolean,
        hasSpecialDay: Boolean,
        hasReciterCredit: Boolean
    ): PremiumLayoutMetrics {
        if (ShareCardPremiumDesigns.isPremium(design)) {
            return ShareCardPremiumDesigns.metricsFor(
                design = design,
                width = width,
                isStory = isStory,
                hasSpecialDay = hasSpecialDay,
                hasReciterCredit = hasReciterCredit
            )
        }

        val specialExtra = if (hasSpecialDay) (if (isStory) 46f else 32f) else 0f
        val creditExtra = if (hasReciterCredit) (if (isStory) 44f else 30f) else 0f
        val baseFooter = (if (isStory) 96f else 68f) + creditExtra

        return when (design.textLayout) {
            ShareCardTextLayout.CENTERED_ARCH -> PremiumLayoutMetrics(
                outerLeft = if (isStory) 88f else 66f,
                outerRight = width - (if (isStory) 88f else 66f),
                innerPadX = if (isStory) 44f else 32f,
                headerHeight = (if (isStory) 272f else 166f) + specialExtra,
                footerHeight = baseFooter + 18f,
                arabicAlignment = Layout.Alignment.ALIGN_CENTER,
                bodyAlignment = Layout.Alignment.ALIGN_CENTER,
                sourceAlignment = Layout.Alignment.ALIGN_CENTER,
                badgeCentered = true,
                drawShowcasePanel = true
            )

            ShareCardTextLayout.LOWER_WEIGHTED_CARD -> PremiumLayoutMetrics(
                outerLeft = if (isStory) 66f else 48f,
                outerRight = width - (if (isStory) 66f else 48f),
                innerPadX = if (isStory) 42f else 30f,
                headerHeight = (if (isStory) 316f else 196f) + specialExtra,
                footerHeight = baseFooter + 10f,
                arabicAlignment = Layout.Alignment.ALIGN_CENTER,
                bodyAlignment = Layout.Alignment.ALIGN_CENTER,
                sourceAlignment = Layout.Alignment.ALIGN_CENTER,
                badgeCentered = true,
                drawShowcasePanel = true
            )

            ShareCardTextLayout.CENTERED_OVAL -> PremiumLayoutMetrics(
                outerLeft = if (isStory) 94f else 72f,
                outerRight = width - (if (isStory) 94f else 72f),
                innerPadX = if (isStory) 48f else 36f,
                headerHeight = (if (isStory) 246f else 154f) + specialExtra,
                footerHeight = baseFooter + 24f,
                arabicAlignment = Layout.Alignment.ALIGN_CENTER,
                bodyAlignment = Layout.Alignment.ALIGN_CENTER,
                sourceAlignment = Layout.Alignment.ALIGN_CENTER,
                badgeCentered = true,
                drawShowcasePanel = true
            )

            ShareCardTextLayout.CENTERED_CIRCLE -> PremiumLayoutMetrics(
                outerLeft = if (isStory) 92f else 70f,
                outerRight = width - (if (isStory) 92f else 70f),
                innerPadX = if (isStory) 46f else 34f,
                headerHeight = (if (isStory) 252f else 156f) + specialExtra,
                footerHeight = baseFooter + 24f,
                arabicAlignment = Layout.Alignment.ALIGN_CENTER,
                bodyAlignment = Layout.Alignment.ALIGN_CENTER,
                sourceAlignment = Layout.Alignment.ALIGN_CENTER,
                badgeCentered = true,
                drawShowcasePanel = true
            )

            ShareCardTextLayout.EDITORIAL_LEFT -> PremiumLayoutMetrics(
                outerLeft = if (isStory) 74f else 54f,
                outerRight = width - (if (isStory) 74f else 54f),
                innerPadX = if (isStory) 40f else 28f,
                headerHeight = (if (isStory) 216f else 140f) + specialExtra,
                footerHeight = baseFooter + 10f,
                arabicAlignment = Layout.Alignment.ALIGN_CENTER,
                bodyAlignment = Layout.Alignment.ALIGN_NORMAL,
                sourceAlignment = Layout.Alignment.ALIGN_NORMAL,
                badgeCentered = false,
                drawShowcasePanel = true
            )

            ShareCardTextLayout.LEFT_OFFSET_SPLIT -> {
                val rightBandW = width * 0.20f
                PremiumLayoutMetrics(
                    outerLeft = if (isStory) 48f else 36f,
                    outerRight = width - rightBandW - (if (isStory) 26f else 20f),
                    innerPadX = if (isStory) 34f else 24f,
                    headerHeight = (if (isStory) 212f else 138f) + specialExtra,
                    footerHeight = baseFooter + 10f,
                    arabicAlignment = Layout.Alignment.ALIGN_CENTER,
                    bodyAlignment = Layout.Alignment.ALIGN_NORMAL,
                    sourceAlignment = Layout.Alignment.ALIGN_NORMAL,
                    badgeCentered = false,
                    drawShowcasePanel = true
                )
            }

            ShareCardTextLayout.RIGHT_OFFSET_SPLIT -> {
                val leftBandW = width * 0.16f
                PremiumLayoutMetrics(
                    outerLeft = leftBandW + (if (isStory) 28f else 20f),
                    outerRight = width - (if (isStory) 48f else 36f),
                    innerPadX = if (isStory) 36f else 26f,
                    headerHeight = (if (isStory) 212f else 138f) + specialExtra,
                    footerHeight = baseFooter,
                    arabicAlignment = Layout.Alignment.ALIGN_CENTER,
                    bodyAlignment = Layout.Alignment.ALIGN_NORMAL,
                    sourceAlignment = Layout.Alignment.ALIGN_OPPOSITE,
                    badgeCentered = false,
                    drawShowcasePanel = true
                )
            }

            ShareCardTextLayout.UPPER_WEIGHTED_HORIZON -> PremiumLayoutMetrics(
                outerLeft = if (isStory) 66f else 48f,
                outerRight = width - (if (isStory) 66f else 48f),
                innerPadX = if (isStory) 42f else 30f,
                headerHeight = (if (isStory) 210f else 136f) + specialExtra,
                footerHeight = baseFooter + (if (isStory) 118f else 72f),
                arabicAlignment = Layout.Alignment.ALIGN_CENTER,
                bodyAlignment = Layout.Alignment.ALIGN_CENTER,
                sourceAlignment = Layout.Alignment.ALIGN_CENTER,
                badgeCentered = true,
                drawShowcasePanel = true
            )

            ShareCardTextLayout.NARROW_MANUSCRIPT_COLUMN -> PremiumLayoutMetrics(
                outerLeft = if (isStory) 106f else 78f,
                outerRight = width - (if (isStory) 106f else 78f),
                innerPadX = if (isStory) 38f else 28f,
                headerHeight = (if (isStory) 254f else 160f) + specialExtra,
                footerHeight = baseFooter + 28f,
                arabicAlignment = Layout.Alignment.ALIGN_CENTER,
                bodyAlignment = Layout.Alignment.ALIGN_CENTER,
                sourceAlignment = Layout.Alignment.ALIGN_CENTER,
                badgeCentered = true,
                drawShowcasePanel = true
            )

            ShareCardTextLayout.CLASSIC_RIGHT_SOURCE -> PremiumLayoutMetrics(
                outerLeft = if (isStory) 76f else 56f,
                outerRight = width - (if (isStory) 76f else 56f),
                innerPadX = if (isStory) 40f else 28f,
                headerHeight = (if (isStory) 232f else 148f) + specialExtra,
                footerHeight = baseFooter + 18f,
                arabicAlignment = Layout.Alignment.ALIGN_CENTER,
                bodyAlignment = Layout.Alignment.ALIGN_NORMAL,
                sourceAlignment = Layout.Alignment.ALIGN_OPPOSITE,
                badgeCentered = true,
                drawShowcasePanel = true
            )

            ShareCardTextLayout.CENTERED_SYMMETRIC -> PremiumLayoutMetrics(
                outerLeft = if (isStory) 72f else 54f,
                outerRight = width - (if (isStory) 72f else 54f),
                innerPadX = if (isStory) 42f else 30f,
                headerHeight = (if (isStory) 238f else 150f) + specialExtra,
                footerHeight = baseFooter + 16f,
                arabicAlignment = Layout.Alignment.ALIGN_CENTER,
                bodyAlignment = Layout.Alignment.ALIGN_CENTER,
                sourceAlignment = Layout.Alignment.ALIGN_CENTER,
                badgeCentered = true,
                drawShowcasePanel = true
            )
        }
    }
}
