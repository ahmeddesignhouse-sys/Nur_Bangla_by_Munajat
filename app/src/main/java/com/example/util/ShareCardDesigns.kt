package com.example.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.RectF

/**
 * Distinct architectural frame / border geometry for each Share Card Design (v1.15).
 */
enum class ShareCardFrameShape {
    SCALLOPED_ARCH,
    POINTED_ARCH_LANTERNS,
    TOP_MOSAIC_BAND_CREAM,
    DOUBLE_LINE_MARBLE_ARCH,
    QUATREFOIL_ARCH,
    MOSQUE_SILHOUETTE_ARCH,
    WHITE_LACE_SCALLOP,
    FULL_GOLD_FILIGREE,
    LUMINOUS_OVAL_MEDALLION,
    CARVED_POINTED_DOME,
    WOVEN_CARPET_BORDER,
    HORSESHOE_MIHRAB,
    MINIMAL_HAIRLINE_STAR,
    CIRCULAR_CENTER_MEDALLION,
    FOUR_CORNER_FLOURISH,
    BEVELED_OCTAGON_TILE,
    STEPPED_VELVET_FOLIO,
    SOLID_NAVY_KEYHOLE,
    UPPER_HORIZON_DUNE_CARD,
    BOTANICAL_OVAL_WREATH,
    TWIN_PALACE_SHUTTERS,
    TRIPLE_ARCADE_COLONNADE,
    MUGHAL_LOTUS_ARCH,
    DIAMOND_HEX_MEDALLION,
    WOODEN_SCROLL_ROLLERS,
    RIGHT_RIBBON_EDITORIAL,
    ROSE_GOLD_BEVELED_PEARL,
    FLUTED_TWIN_COLUMNS,
    OPEN_WAVE_SKY,
    TOP_BOTTOM_TULIP_BANDS,
    EDITORIAL_GALLERY_MAT,
    LEFT_SPLIT_RIBBON,
    ALHAMBRA_MIHRAB_PORTAL,
    PRESSED_BOTANICAL_FRAME,
    SUNLIT_MASHRABIYA_SCREEN,
    FROSTED_AURORA_GLASS,
    OTTOMAN_TAZHIB_FOLIO,
    TERRACOTTA_SUNBURST_ARCH,
    KUFIC_STEPPED_BRACKETS,
    TWILIGHT_HORIZON_FLOAT
}

/**
 * Distinct background artwork / pattern treatment for each Share Card Design (v1.15).
 */
enum class ShareCardBgPattern {
    TEAL_GEOMETRIC_LATTICE,
    STARRY_DEEP_NAVY,
    EMERALD_MOSAIC_TOP_CREAM,
    VEINED_CARRARA_MARBLE,
    BLACK_GOLD_QUATREFOIL,
    CREAM_SOFT_FLORAL,
    MATTE_CHARCOAL_SLATE,
    PURE_WHITE_FILIGREE,
    MIDNIGHT_RADIAL_GLOW,
    SANDSTONE_STAR_WATERMARK,
    ROYAL_PURPLE_CARPET_WEAVE,
    MOROCCAN_ZELLIGE_TILE,
    PURE_MINIMAL_WHITE,
    GREEN_GOLD_EIGHT_POINT_STAR,
    SUNLIT_IVORY_PAPER,
    BLUE_IZNIK_CERAMIC_GRID,
    BURGUNDY_DAMASK_VELVET,
    ALABASTER_DIAGONAL_GRID,
    AMBER_DESERT_DUNES,
    BLUSH_ROSEWATER_PAPER,
    TURQUOISE_MASHRABIYA_MESH,
    OLIVE_CARVED_STUCCO,
    SAFFRON_MANDALA_CORNERS,
    INDIGO_DAMASCENE_DIAMOND,
    ESPRESSO_CARVED_JALI,
    WHITE_RIGHT_JADE_TRELLIS,
    AUBERGINE_RADIAL_ARABESQUE,
    COOL_LIMESTONE_RELIEF,
    OCEAN_SAPPHIRE_WAVES,
    HONEY_LINEN_TAPESTRY,
    GALLERY_WARM_STONE,
    NOCTURNE_LEFT_NAVY_SPLIT,
    ALHAMBRA_CRIMSON_PLASTER,
    CELADON_SAGE_PARCHMENT,
    WARM_OCHRE_SUNLIT_SAND,
    AURORA_TEAL_VIOLET_MESH,
    LAPIS_LAZULI_CLOUD_SCROLL,
    TERRACOTTA_SUNSET_GRADIENT,
    ARCHITECTURAL_MATTE_BLACK,
    PEARL_TWILIGHT_HORIZON
}

/**
 * Distinct ornament type and placement (always outside the text safe zone).
 */
enum class ShareCardOrnamentStyle {
    GOLD_ARCH_CREST_FINIAL,
    THREE_HANGING_LANTERNS_CRESCENT,
    BAND_HANGING_LANTERNS,
    SINGLE_APEX_ROSETTE,
    QUATREFOIL_CORNER_MEDALLIONS,
    MOSQUE_DOME_CROWN_PETALS,
    CONTINUOUS_LACE_EYELETS,
    PERIMETER_BAROQUE_SCROLLS,
    SIDE_LANTERNS_TOP_CRESCENT,
    CARVED_DOME_FINIAL,
    CARPET_TASSELS_DIAMONDS,
    ZELLIGE_SPANDREL_TILES,
    SINGLE_TOP_GOLD_STAR,
    STAR_RING_HALO,
    CORNER_FLOURISHES_ONLY,
    IZNIK_CORNER_ROSETTES,
    DAMASK_TOP_BOTTOM_CRESTS,
    SCALLOPED_ARCH_SPANDRELS,
    BOTTOM_DUNES_CRESCENT,
    BOTANICAL_GARLAND_ROSEBUDS,
    SHUTTER_LATTICE_PANELS,
    TRIPLE_ARCH_OLIVE_SPRIG,
    MUGHAL_LOTUS_PEAK,
    TOP_BOTTOM_DIAMOND_PENDANTS,
    BRONZE_SCROLL_ROLLERS,
    RIGHT_RIBBON_CRESCENT_SEAL,
    TASBIH_PEARL_CORNERS,
    FLUTED_CAPITAL_ARCHES,
    CONCENTRIC_WAVES_STARS,
    OTTOMAN_TULIP_BORDER,
    EDITORIAL_QUOTE_WATERMARK,
    LEFT_SPINE_DIAMONDS,
    ALHAMBRA_CORNER_ARABESQUE,
    CORNER_OLIVE_BRANCHES,
    UPPER_MASHRABIYA_WINDOW,
    AURORA_LIGHT_ORBS,
    SHAMSA_CROWN_MEDALLION,
    GEOMETRIC_SUNBURST_CROWN,
    KUFIC_CORNER_BRACKETS,
    DUSK_CRESCENT_SKYLINE
}

/**
 * Distinct text block geometry & alignment inside the plain high-contrast panel.
 */
enum class ShareCardTextLayout {
    CENTERED_ARCH,
    LOWER_WEIGHTED_CARD,
    CENTERED_SYMMETRIC,
    CENTERED_OVAL,
    CENTERED_CIRCLE,
    EDITORIAL_LEFT,
    RIGHT_OFFSET_SPLIT,
    LEFT_OFFSET_SPLIT,
    UPPER_WEIGHTED_HORIZON,
    NARROW_MANUSCRIPT_COLUMN,
    CLASSIC_RIGHT_SOURCE
}

/**
 * Distinct header & footer chrome styling.
 */
enum class ShareCardHeaderStyle {
    CREST_COMPACT,
    LANTERN_STARRY_TOP,
    MOSAIC_BAND_HEADER,
    MINIMAL_HAIRLINE_HEADER,
    LEFT_EDITORIAL_MASTHEAD,
    SPLIT_RIBBON_HEADER,
    ARCH_APEX_HEADER,
    TAPESTRY_BAND_HEADER,
    KUFIC_SWISS_HEADER,
    HORIZON_SKY_HEADER
}

/**
 * 40 visibly distinct Islamic Share Card Designs (v1.15).
 *
 * Every single design has its own unique combination of:
 * (a) frame/border shape, (b) background pattern, (c) curated color palette (which also harmonizes
 * smoothly with all 12 [ShareCardTheme]s), (d) ornament type/placement, (e) text layout, and
 * (f) header/footer treatment — guaranteeing zero near-duplicates and instant thumbnail recognition.
 *
 * Note: Reference images inspired frame geometry, borders, ornaments, palettes, and Arabic
 * calligraphy styling ONLY. Card text is ALWAYS exclusively the day's real Hadith OR Ayah passage.
 */
enum class ShareCardDesign(
    val labelBn: String,
    val labelEn: String,
    val labelHi: String,
    val frameShape: ShareCardFrameShape,
    val bgPattern: ShareCardBgPattern,
    val ornamentStyle: ShareCardOrnamentStyle,
    val textLayout: ShareCardTextLayout,
    val headerStyle: ShareCardHeaderStyle,
    val paletteKey: String,
    val isLightPanel: Boolean,
    val layoutStyle: ShareCardLayoutStyle = ShareCardLayoutStyle.CLASSIC_CENTERED
) {
    // === 1–15: Signature Reference-Inspired Distinct Designs (First Visible in Picker!) ===
    TEAL_LATTICE_SCALLOPED_ARCH(
        labelBn = "টিল জালি ও খিলান",
        labelEn = "Teal Lattice Arch",
        labelHi = "टील जाली मेहराब",
        frameShape = ShareCardFrameShape.SCALLOPED_ARCH,
        bgPattern = ShareCardBgPattern.TEAL_GEOMETRIC_LATTICE,
        ornamentStyle = ShareCardOrnamentStyle.GOLD_ARCH_CREST_FINIAL,
        textLayout = ShareCardTextLayout.CENTERED_ARCH,
        headerStyle = ShareCardHeaderStyle.ARCH_APEX_HEADER,
        paletteKey = "teal_lattice_white_arch",
        isLightPanel = true
    ),
    NAVY_POINTED_ARCH_LANTERNS(
        labelBn = "নেভি খিলান ও লণ্ঠন",
        labelEn = "Navy Arch & Lanterns",
        labelHi = "नेवी मेहराब व लालटेन",
        frameShape = ShareCardFrameShape.POINTED_ARCH_LANTERNS,
        bgPattern = ShareCardBgPattern.STARRY_DEEP_NAVY,
        ornamentStyle = ShareCardOrnamentStyle.THREE_HANGING_LANTERNS_CRESCENT,
        textLayout = ShareCardTextLayout.CENTERED_ARCH,
        headerStyle = ShareCardHeaderStyle.LANTERN_STARRY_TOP,
        paletteKey = "navy_gold_lanterns",
        isLightPanel = false
    ),
    EMERALD_BAND_CREAM_CENTER(
        labelBn = "এমেরাল্ড ব্যান্ড ও ক্রিম",
        labelEn = "Emerald Band & Cream",
        labelHi = "पन्ना बैंड व क्रीम",
        frameShape = ShareCardFrameShape.TOP_MOSAIC_BAND_CREAM,
        bgPattern = ShareCardBgPattern.EMERALD_MOSAIC_TOP_CREAM,
        ornamentStyle = ShareCardOrnamentStyle.BAND_HANGING_LANTERNS,
        textLayout = ShareCardTextLayout.LOWER_WEIGHTED_CARD,
        headerStyle = ShareCardHeaderStyle.MOSAIC_BAND_HEADER,
        paletteKey = "emerald_band_cream",
        isLightPanel = true
    ),
    WHITE_MARBLE_GOLD_ARCH(
        labelBn = "সাদা মার্বেল স্বর্ণ খিলান",
        labelEn = "White Marble Arch",
        labelHi = "सफ़ेद संगमरमर मेहराब",
        frameShape = ShareCardFrameShape.DOUBLE_LINE_MARBLE_ARCH,
        bgPattern = ShareCardBgPattern.VEINED_CARRARA_MARBLE,
        ornamentStyle = ShareCardOrnamentStyle.SINGLE_APEX_ROSETTE,
        textLayout = ShareCardTextLayout.CENTERED_SYMMETRIC,
        headerStyle = ShareCardHeaderStyle.MINIMAL_HAIRLINE_HEADER,
        paletteKey = "white_marble_gold_navy",
        isLightPanel = true
    ),
    OBSIDIAN_GOLD_QUATREFOIL(
        labelBn = "ব্ল্যাক গোল্ড কোয়াট্রেফয়েল",
        labelEn = "Obsidian Gold Lattice",
        labelHi = "काला स्वर्ण क्वाट्रेफ़ॉइल",
        frameShape = ShareCardFrameShape.QUATREFOIL_ARCH,
        bgPattern = ShareCardBgPattern.BLACK_GOLD_QUATREFOIL,
        ornamentStyle = ShareCardOrnamentStyle.QUATREFOIL_CORNER_MEDALLIONS,
        textLayout = ShareCardTextLayout.CENTERED_ARCH,
        headerStyle = ShareCardHeaderStyle.CREST_COMPACT,
        paletteKey = "obsidian_black_gold",
        isLightPanel = false
    ),
    CREAM_MOSQUE_FLORAL(
        labelBn = "ক্রিম মসজিদ ও ফুল",
        labelEn = "Cream Mosque & Floral",
        labelHi = "क्रीम मस्जिद व पुष्प",
        frameShape = ShareCardFrameShape.MOSQUE_SILHOUETTE_ARCH,
        bgPattern = ShareCardBgPattern.CREAM_SOFT_FLORAL,
        ornamentStyle = ShareCardOrnamentStyle.MOSQUE_DOME_CROWN_PETALS,
        textLayout = ShareCardTextLayout.CENTERED_SYMMETRIC,
        headerStyle = ShareCardHeaderStyle.ARCH_APEX_HEADER,
        paletteKey = "cream_grey_floral",
        isLightPanel = true
    ),
    CHARCOAL_WHITE_LACE(
        labelBn = "চারকোল ও সাদা লেস",
        labelEn = "Charcoal White Lace",
        labelHi = "चारकोल सफ़ेद लेस",
        frameShape = ShareCardFrameShape.WHITE_LACE_SCALLOP,
        bgPattern = ShareCardBgPattern.MATTE_CHARCOAL_SLATE,
        ornamentStyle = ShareCardOrnamentStyle.CONTINUOUS_LACE_EYELETS,
        textLayout = ShareCardTextLayout.CENTERED_SYMMETRIC,
        headerStyle = ShareCardHeaderStyle.CREST_COMPACT,
        paletteKey = "charcoal_white_lace",
        isLightPanel = false
    ),
    WHITE_GOLD_FILIGREE(
        labelBn = "স্বর্ণালী ফিলিগ্রি বর্ডার",
        labelEn = "White Gold Filigree",
        labelHi = "श्वेत स्वर्ण फ़िलिग्री",
        frameShape = ShareCardFrameShape.FULL_GOLD_FILIGREE,
        bgPattern = ShareCardBgPattern.PURE_WHITE_FILIGREE,
        ornamentStyle = ShareCardOrnamentStyle.PERIMETER_BAROQUE_SCROLLS,
        textLayout = ShareCardTextLayout.CLASSIC_RIGHT_SOURCE,
        headerStyle = ShareCardHeaderStyle.CREST_COMPACT,
        paletteKey = "white_gold_filigree",
        isLightPanel = true
    ),
    MIDNIGHT_GOLD_OVAL(
        labelBn = "মিডনাইট গোল্ড ওভাল",
        labelEn = "Midnight Gold Oval",
        labelHi = "मध्यरात्रि स्वर्ण अंडाकार",
        frameShape = ShareCardFrameShape.LUMINOUS_OVAL_MEDALLION,
        bgPattern = ShareCardBgPattern.MIDNIGHT_RADIAL_GLOW,
        ornamentStyle = ShareCardOrnamentStyle.SIDE_LANTERNS_TOP_CRESCENT,
        textLayout = ShareCardTextLayout.CENTERED_OVAL,
        headerStyle = ShareCardHeaderStyle.LANTERN_STARRY_TOP,
        paletteKey = "midnight_gold_oval",
        isLightPanel = false
    ),
    SANDSTONE_POINTED_DOME(
        labelBn = "বেলেপাথর গম্বুজ খিলান",
        labelEn = "Sandstone Pointed Dome",
        labelHi = "बलुआ पत्थर गुंबद",
        frameShape = ShareCardFrameShape.CARVED_POINTED_DOME,
        bgPattern = ShareCardBgPattern.SANDSTONE_STAR_WATERMARK,
        ornamentStyle = ShareCardOrnamentStyle.CARVED_DOME_FINIAL,
        textLayout = ShareCardTextLayout.CENTERED_ARCH,
        headerStyle = ShareCardHeaderStyle.ARCH_APEX_HEADER,
        paletteKey = "sandstone_bronze_dome",
        isLightPanel = true
    ),
    ROYAL_PURPLE_CARPET(
        labelBn = "রয়্যাল পার্পল জায়নামাজ",
        labelEn = "Royal Purple Carpet",
        labelHi = "शाही बैंगनी जानमाज़",
        frameShape = ShareCardFrameShape.WOVEN_CARPET_BORDER,
        bgPattern = ShareCardBgPattern.ROYAL_PURPLE_CARPET_WEAVE,
        ornamentStyle = ShareCardOrnamentStyle.CARPET_TASSELS_DIAMONDS,
        textLayout = ShareCardTextLayout.CLASSIC_RIGHT_SOURCE,
        headerStyle = ShareCardHeaderStyle.TAPESTRY_BAND_HEADER,
        paletteKey = "royal_purple_white_card",
        isLightPanel = true
    ),
    MOROCCAN_TILE_MIHRAB(
        labelBn = "মরক্কান টাইলস মিহরাব",
        labelEn = "Moroccan Tile Mihrab",
        labelHi = "मोरक्कन टाइल मेहराब",
        frameShape = ShareCardFrameShape.HORSESHOE_MIHRAB,
        bgPattern = ShareCardBgPattern.MOROCCAN_ZELLIGE_TILE,
        ornamentStyle = ShareCardOrnamentStyle.ZELLIGE_SPANDREL_TILES,
        textLayout = ShareCardTextLayout.CENTERED_ARCH,
        headerStyle = ShareCardHeaderStyle.ARCH_APEX_HEADER,
        paletteKey = "moroccan_teal_gold_white",
        isLightPanel = true
    ),
    MINIMAL_WHITE_GOLD_STAR(
        labelBn = "মিনিমাল হোয়াইট ও তারা",
        labelEn = "Minimal White & Star",
        labelHi = "मिनिमल सफ़ेद व तारा",
        frameShape = ShareCardFrameShape.MINIMAL_HAIRLINE_STAR,
        bgPattern = ShareCardBgPattern.PURE_MINIMAL_WHITE,
        ornamentStyle = ShareCardOrnamentStyle.SINGLE_TOP_GOLD_STAR,
        textLayout = ShareCardTextLayout.EDITORIAL_LEFT,
        headerStyle = ShareCardHeaderStyle.MINIMAL_HAIRLINE_HEADER,
        paletteKey = "minimal_white_gold_star",
        isLightPanel = true
    ),
    GREEN_GOLD_STAR_CIRCLE(
        labelBn = "সবুজ তারা ও সাদা বৃত্ত",
        labelEn = "Green Star Circle",
        labelHi = "हरा तारा श्वेत वृत्त",
        frameShape = ShareCardFrameShape.CIRCULAR_CENTER_MEDALLION,
        bgPattern = ShareCardBgPattern.GREEN_GOLD_EIGHT_POINT_STAR,
        ornamentStyle = ShareCardOrnamentStyle.STAR_RING_HALO,
        textLayout = ShareCardTextLayout.CENTERED_CIRCLE,
        headerStyle = ShareCardHeaderStyle.CREST_COMPACT,
        paletteKey = "forest_green_gold_circle",
        isLightPanel = true
    ),
    IVORY_GOLD_CORNER_FLOURISH(
        labelBn = "আইভরি কর্নার কারুকাজ",
        labelEn = "Ivory Corner Flourish",
        labelHi = "आइवरी कोना अलंकरण",
        frameShape = ShareCardFrameShape.FOUR_CORNER_FLOURISH,
        bgPattern = ShareCardBgPattern.SUNLIT_IVORY_PAPER,
        ornamentStyle = ShareCardOrnamentStyle.CORNER_FLOURISHES_ONLY,
        textLayout = ShareCardTextLayout.CENTERED_SYMMETRIC,
        headerStyle = ShareCardHeaderStyle.MINIMAL_HAIRLINE_HEADER,
        paletteKey = "ivory_corner_gold",
        isLightPanel = true
    ),

    // === 16–30: Replaced Duplicates — Distinct Architectural, Tile & Cultural Designs ===
    BLUE_IZNIK_OCTAGON(
        labelBn = "নীল ইজনিক অষ্টভুজ",
        labelEn = "Blue Iznik Octagon",
        labelHi = "नीली इज़निक अष्टभुज",
        frameShape = ShareCardFrameShape.BEVELED_OCTAGON_TILE,
        bgPattern = ShareCardBgPattern.BLUE_IZNIK_CERAMIC_GRID,
        ornamentStyle = ShareCardOrnamentStyle.IZNIK_CORNER_ROSETTES,
        textLayout = ShareCardTextLayout.CENTERED_SYMMETRIC,
        headerStyle = ShareCardHeaderStyle.CREST_COMPACT,
        paletteKey = "cobalt_iznik_white",
        isLightPanel = true
    ),
    BURGUNDY_VELVET_BROCADE(
        labelBn = "বার্গান্ডি ভেলভেট ব্রোকেড",
        labelEn = "Burgundy Velvet Brocade",
        labelHi = "बरगंडी मखमल ब्रोकेड",
        frameShape = ShareCardFrameShape.STEPPED_VELVET_FOLIO,
        bgPattern = ShareCardBgPattern.BURGUNDY_DAMASK_VELVET,
        ornamentStyle = ShareCardOrnamentStyle.DAMASK_TOP_BOTTOM_CRESTS,
        textLayout = ShareCardTextLayout.NARROW_MANUSCRIPT_COLUMN,
        headerStyle = ShareCardHeaderStyle.TAPESTRY_BAND_HEADER,
        paletteKey = "burgundy_velvet_cream",
        isLightPanel = true
    ),
    ALABASTER_NAVY_KEYHOLE(
        labelBn = "অ্যালাবাস্টার নেভি কি-হোল",
        labelEn = "Alabaster Navy Keyhole",
        labelHi = "अलाबस्टर नेवी मेहराब",
        frameShape = ShareCardFrameShape.SOLID_NAVY_KEYHOLE,
        bgPattern = ShareCardBgPattern.ALABASTER_DIAGONAL_GRID,
        ornamentStyle = ShareCardOrnamentStyle.SCALLOPED_ARCH_SPANDRELS,
        textLayout = ShareCardTextLayout.CENTERED_ARCH,
        headerStyle = ShareCardHeaderStyle.ARCH_APEX_HEADER,
        paletteKey = "alabaster_navy_keyhole",
        isLightPanel = true
    ),
    DESERT_DUNE_SILHOUETTE(
        labelBn = "মরুভূমির গোধূলি দিগন্ত",
        labelEn = "Desert Dune Horizon",
        labelHi = "रेगिस्तानी टीले क्षितिज",
        frameShape = ShareCardFrameShape.UPPER_HORIZON_DUNE_CARD,
        bgPattern = ShareCardBgPattern.AMBER_DESERT_DUNES,
        ornamentStyle = ShareCardOrnamentStyle.BOTTOM_DUNES_CRESCENT,
        textLayout = ShareCardTextLayout.UPPER_WEIGHTED_HORIZON,
        headerStyle = ShareCardHeaderStyle.HORIZON_SKY_HEADER,
        paletteKey = "amber_desert_cream",
        isLightPanel = true
    ),
    ROSEWATER_BOTANICAL_WREATH(
        labelBn = "গোলাপজল পুষ্পমাল্য",
        labelEn = "Rosewater Wreath",
        labelHi = "गुलाबजल पुष्पमाला",
        frameShape = ShareCardFrameShape.BOTANICAL_OVAL_WREATH,
        bgPattern = ShareCardBgPattern.BLUSH_ROSEWATER_PAPER,
        ornamentStyle = ShareCardOrnamentStyle.BOTANICAL_GARLAND_ROSEBUDS,
        textLayout = ShareCardTextLayout.CENTERED_OVAL,
        headerStyle = ShareCardHeaderStyle.MINIMAL_HAIRLINE_HEADER,
        paletteKey = "rosewater_blush_plum",
        isLightPanel = true
    ),
    TURQUOISE_MASHRABIYA_WINDOW(
        labelBn = "ফিরোজা মাশরাবিয়া জানালা",
        labelEn = "Turquoise Mashrabiya",
        labelHi = "फ़िरोज़ी मशरबिया झरोखा",
        frameShape = ShareCardFrameShape.TWIN_PALACE_SHUTTERS,
        bgPattern = ShareCardBgPattern.TURQUOISE_MASHRABIYA_MESH,
        ornamentStyle = ShareCardOrnamentStyle.SHUTTER_LATTICE_PANELS,
        textLayout = ShareCardTextLayout.NARROW_MANUSCRIPT_COLUMN,
        headerStyle = ShareCardHeaderStyle.CREST_COMPACT,
        paletteKey = "turquoise_white_shutter",
        isLightPanel = true
    ),
    OLIVE_ANDALUSIAN_PLASTER(
        labelBn = "জলপাই আন্দালুসিয়ান আর্কেড",
        labelEn = "Olive Andalusian Arcade",
        labelHi = "ज़ैतून अंदलुसियाई मेहराब",
        frameShape = ShareCardFrameShape.TRIPLE_ARCADE_COLONNADE,
        bgPattern = ShareCardBgPattern.OLIVE_CARVED_STUCCO,
        ornamentStyle = ShareCardOrnamentStyle.TRIPLE_ARCH_OLIVE_SPRIG,
        textLayout = ShareCardTextLayout.LOWER_WEIGHTED_CARD,
        headerStyle = ShareCardHeaderStyle.MOSAIC_BAND_HEADER,
        paletteKey = "olive_stucco_parchment",
        isLightPanel = true
    ),
    SAFFRON_MUGHAL_LOTUS(
        labelBn = "জাফরান মুঘল পদ্ম খিলান",
        labelEn = "Saffron Mughal Lotus",
        labelHi = "केसरिया मुग़ल कमल मेहराब",
        frameShape = ShareCardFrameShape.MUGHAL_LOTUS_ARCH,
        bgPattern = ShareCardBgPattern.SAFFRON_MANDALA_CORNERS,
        ornamentStyle = ShareCardOrnamentStyle.MUGHAL_LOTUS_PEAK,
        textLayout = ShareCardTextLayout.CENTERED_ARCH,
        headerStyle = ShareCardHeaderStyle.ARCH_APEX_HEADER,
        paletteKey = "saffron_mughal_cream",
        isLightPanel = true
    ),
    INDIGO_DAMASCENE_DIAMOND(
        labelBn = "ইন্ডিগো দামেস্ক ডায়মন্ড",
        labelEn = "Indigo Damascene",
        labelHi = "इंडिगो दमिश्क़ हीरा",
        frameShape = ShareCardFrameShape.DIAMOND_HEX_MEDALLION,
        bgPattern = ShareCardBgPattern.INDIGO_DAMASCENE_DIAMOND,
        ornamentStyle = ShareCardOrnamentStyle.TOP_BOTTOM_DIAMOND_PENDANTS,
        textLayout = ShareCardTextLayout.CENTERED_SYMMETRIC,
        headerStyle = ShareCardHeaderStyle.CREST_COMPACT,
        paletteKey = "indigo_turquoise_gold",
        isLightPanel = false
    ),
    ESPRESSO_CARVED_JALI(
        labelBn = "এস্প্রেসো খোদাই স্ক্রল",
        labelEn = "Espresso Carved Scroll",
        labelHi = "एस्प्रेसो नक़्क़ाशी स्क्रॉल",
        frameShape = ShareCardFrameShape.WOODEN_SCROLL_ROLLERS,
        bgPattern = ShareCardBgPattern.ESPRESSO_CARVED_JALI,
        ornamentStyle = ShareCardOrnamentStyle.BRONZE_SCROLL_ROLLERS,
        textLayout = ShareCardTextLayout.NARROW_MANUSCRIPT_COLUMN,
        headerStyle = ShareCardHeaderStyle.TAPESTRY_BAND_HEADER,
        paletteKey = "espresso_walnut_linen",
        isLightPanel = true
    ),
    JADE_TRELLIS_RIBBON(
        labelBn = "জেড রিবন এডিটোরিয়াল",
        labelEn = "Jade Trellis Ribbon",
        labelHi = "जेड रिबन एडिटोरियल",
        frameShape = ShareCardFrameShape.RIGHT_RIBBON_EDITORIAL,
        bgPattern = ShareCardBgPattern.WHITE_RIGHT_JADE_TRELLIS,
        ornamentStyle = ShareCardOrnamentStyle.RIGHT_RIBBON_CRESCENT_SEAL,
        textLayout = ShareCardTextLayout.LEFT_OFFSET_SPLIT,
        headerStyle = ShareCardHeaderStyle.SPLIT_RIBBON_HEADER,
        paletteKey = "jade_right_ribbon_white",
        isLightPanel = true
    ),
    PLUM_ROSE_GOLD_ARABESQUE(
        labelBn = "প্লাম রোজ-গোল্ড তাসবিহ",
        labelEn = "Plum Rose-Gold Pearl",
        labelHi = "प्लम रोज़-गोल्ड मोती",
        frameShape = ShareCardFrameShape.ROSE_GOLD_BEVELED_PEARL,
        bgPattern = ShareCardBgPattern.AUBERGINE_RADIAL_ARABESQUE,
        ornamentStyle = ShareCardOrnamentStyle.TASBIH_PEARL_CORNERS,
        textLayout = ShareCardTextLayout.CLASSIC_RIGHT_SOURCE,
        headerStyle = ShareCardHeaderStyle.CREST_COMPACT,
        paletteKey = "plum_rose_gold",
        isLightPanel = false
    ),
    SILVER_ALABASTER_RELIEF(
        labelBn = "সিলভার স্টোন প্যাভিলিয়ন",
        labelEn = "Silver Stone Pavilion",
        labelHi = "सिल्वर पाषाण मंडप",
        frameShape = ShareCardFrameShape.FLUTED_TWIN_COLUMNS,
        bgPattern = ShareCardBgPattern.COOL_LIMESTONE_RELIEF,
        ornamentStyle = ShareCardOrnamentStyle.FLUTED_CAPITAL_ARCHES,
        textLayout = ShareCardTextLayout.NARROW_MANUSCRIPT_COLUMN,
        headerStyle = ShareCardHeaderStyle.MINIMAL_HAIRLINE_HEADER,
        paletteKey = "silver_limestone_navy",
        isLightPanel = true
    ),
    OCEAN_SAPPHIRE_WAVES(
        labelBn = "সাফায়ার সোনালি ঢেউ",
        labelEn = "Ocean Sapphire Waves",
        labelHi = "नीलम स्वर्ण तरंग",
        frameShape = ShareCardFrameShape.OPEN_WAVE_SKY,
        bgPattern = ShareCardBgPattern.OCEAN_SAPPHIRE_WAVES,
        ornamentStyle = ShareCardOrnamentStyle.CONCENTRIC_WAVES_STARS,
        textLayout = ShareCardTextLayout.UPPER_WEIGHTED_HORIZON,
        headerStyle = ShareCardHeaderStyle.HORIZON_SKY_HEADER,
        paletteKey = "ocean_sapphire_gold",
        isLightPanel = false
    ),
    HONEY_LINEN_TULIP(
        labelBn = "অটোমান টিউলিপ ট্যাপেস্ট্রি",
        labelEn = "Honey Linen Tulip",
        labelHi = "हनी लिनन ट्यूलिप",
        frameShape = ShareCardFrameShape.TOP_BOTTOM_TULIP_BANDS,
        bgPattern = ShareCardBgPattern.HONEY_LINEN_TAPESTRY,
        ornamentStyle = ShareCardOrnamentStyle.OTTOMAN_TULIP_BORDER,
        textLayout = ShareCardTextLayout.CENTERED_SYMMETRIC,
        headerStyle = ShareCardHeaderStyle.TAPESTRY_BAND_HEADER,
        paletteKey = "honey_linen_crimson",
        isLightPanel = true
    ),

    // === 31–40: International-Standard Architectural Layouts (Preserved & Sharpened from v1.14) ===
    EDITORIAL_GALLERY(
        labelBn = "এডিটোরিয়াল গ্যালারি",
        labelEn = "Editorial Gallery",
        labelHi = "एडिटोरियल गैलरी",
        frameShape = ShareCardFrameShape.EDITORIAL_GALLERY_MAT,
        bgPattern = ShareCardBgPattern.GALLERY_WARM_STONE,
        ornamentStyle = ShareCardOrnamentStyle.EDITORIAL_QUOTE_WATERMARK,
        textLayout = ShareCardTextLayout.EDITORIAL_LEFT,
        headerStyle = ShareCardHeaderStyle.LEFT_EDITORIAL_MASTHEAD,
        paletteKey = "editorial_gallery_terracotta",
        isLightPanel = true,
        layoutStyle = ShareCardLayoutStyle.EDITORIAL_GALLERY
    ),
    NOCTURNE_SPLIT_RIBBON(
        labelBn = "নকটার্ন স্প্লিট রিবন",
        labelEn = "Nocturne Split Ribbon",
        labelHi = "नॉक्टर्न स्प्लिट रिबन",
        frameShape = ShareCardFrameShape.LEFT_SPLIT_RIBBON,
        bgPattern = ShareCardBgPattern.NOCTURNE_LEFT_NAVY_SPLIT,
        ornamentStyle = ShareCardOrnamentStyle.LEFT_SPINE_DIAMONDS,
        textLayout = ShareCardTextLayout.RIGHT_OFFSET_SPLIT,
        headerStyle = ShareCardHeaderStyle.SPLIT_RIBBON_HEADER,
        paletteKey = "nocturne_split_navy_gold",
        isLightPanel = false,
        layoutStyle = ShareCardLayoutStyle.NOCTURNE_SPLIT_RIBBON
    ),
    ANDALUSIAN_MIHRAB_ARCH(
        labelBn = "আন্দালুসিয়ান মিহরাব খিলান",
        labelEn = "Andalusian Mihrab Arch",
        labelHi = "अंदलुसियाई मेहराब",
        frameShape = ShareCardFrameShape.ALHAMBRA_MIHRAB_PORTAL,
        bgPattern = ShareCardBgPattern.ALHAMBRA_CRIMSON_PLASTER,
        ornamentStyle = ShareCardOrnamentStyle.ALHAMBRA_CORNER_ARABESQUE,
        textLayout = ShareCardTextLayout.CENTERED_ARCH,
        headerStyle = ShareCardHeaderStyle.ARCH_APEX_HEADER,
        paletteKey = "alhambra_crimson_cream",
        isLightPanel = true,
        layoutStyle = ShareCardLayoutStyle.ANDALUSIAN_MIHRAB_ARCH
    ),
    BOTANICAL_PARCHMENT(
        labelBn = "বোটানিক্যাল পার্চমেন্ট",
        labelEn = "Botanical Parchment",
        labelHi = "बोटैनिकल पर्चमेंट",
        frameShape = ShareCardFrameShape.PRESSED_BOTANICAL_FRAME,
        bgPattern = ShareCardBgPattern.CELADON_SAGE_PARCHMENT,
        ornamentStyle = ShareCardOrnamentStyle.CORNER_OLIVE_BRANCHES,
        textLayout = ShareCardTextLayout.CENTERED_SYMMETRIC,
        headerStyle = ShareCardHeaderStyle.MINIMAL_HAIRLINE_HEADER,
        paletteKey = "botanical_sage_forest",
        isLightPanel = true,
        layoutStyle = ShareCardLayoutStyle.BOTANICAL_PARCHMENT
    ),
    MASHRABIYA_LIGHT(
        labelBn = "মাশরাবিয়া আলো",
        labelEn = "Mashrabiya Light",
        labelHi = "मशरबिया प्रकाश",
        frameShape = ShareCardFrameShape.SUNLIT_MASHRABIYA_SCREEN,
        bgPattern = ShareCardBgPattern.WARM_OCHRE_SUNLIT_SAND,
        ornamentStyle = ShareCardOrnamentStyle.UPPER_MASHRABIYA_WINDOW,
        textLayout = ShareCardTextLayout.LOWER_WEIGHTED_CARD,
        headerStyle = ShareCardHeaderStyle.MOSAIC_BAND_HEADER,
        paletteKey = "mashrabiya_amber_sand",
        isLightPanel = true,
        layoutStyle = ShareCardLayoutStyle.MASHRABIYA_LIGHT
    ),
    AURORA_GLASS(
        labelBn = "অরোরা গ্লাস",
        labelEn = "Aurora Glass",
        labelHi = "ऑरोरा ग्लास",
        frameShape = ShareCardFrameShape.FROSTED_AURORA_GLASS,
        bgPattern = ShareCardBgPattern.AURORA_TEAL_VIOLET_MESH,
        ornamentStyle = ShareCardOrnamentStyle.AURORA_LIGHT_ORBS,
        textLayout = ShareCardTextLayout.CLASSIC_RIGHT_SOURCE,
        headerStyle = ShareCardHeaderStyle.CREST_COMPACT,
        paletteKey = "aurora_teal_mint_glass",
        isLightPanel = false,
        layoutStyle = ShareCardLayoutStyle.AURORA_GLASS
    ),
    OTTOMAN_ILLUMINATED_FOLIO(
        labelBn = "অটোমান তাজহিব পাণ্ডুলিপি",
        labelEn = "Ottoman Illuminated Folio",
        labelHi = "उस्मानी तज़हीब फ़ोलियो",
        frameShape = ShareCardFrameShape.OTTOMAN_TAZHIB_FOLIO,
        bgPattern = ShareCardBgPattern.LAPIS_LAZULI_CLOUD_SCROLL,
        ornamentStyle = ShareCardOrnamentStyle.SHAMSA_CROWN_MEDALLION,
        textLayout = ShareCardTextLayout.NARROW_MANUSCRIPT_COLUMN,
        headerStyle = ShareCardHeaderStyle.TAPESTRY_BAND_HEADER,
        paletteKey = "ottoman_lapis_gold_folio",
        isLightPanel = true,
        layoutStyle = ShareCardLayoutStyle.OTTOMAN_ILLUMINATED_FOLIO
    ),
    SUNLIT_TERRACOTTA(
        labelBn = "টেরাকোটা সূর্যোদয়",
        labelEn = "Sunlit Terracotta",
        labelHi = "टेराकोटा सूर्योदय",
        frameShape = ShareCardFrameShape.TERRACOTTA_SUNBURST_ARCH,
        bgPattern = ShareCardBgPattern.TERRACOTTA_SUNSET_GRADIENT,
        ornamentStyle = ShareCardOrnamentStyle.GEOMETRIC_SUNBURST_CROWN,
        textLayout = ShareCardTextLayout.CENTERED_SYMMETRIC,
        headerStyle = ShareCardHeaderStyle.HORIZON_SKY_HEADER,
        paletteKey = "sunlit_terracotta_espresso",
        isLightPanel = false,
        layoutStyle = ShareCardLayoutStyle.SUNLIT_TERRACOTTA
    ),
    KUFIC_MINIMALIST(
        labelBn = "কুফিক মিনিমালিস্ট",
        labelEn = "Kufic Minimalist",
        labelHi = "कूफ़िक मिनिमलिस्ट",
        frameShape = ShareCardFrameShape.KUFIC_STEPPED_BRACKETS,
        bgPattern = ShareCardBgPattern.ARCHITECTURAL_MATTE_BLACK,
        ornamentStyle = ShareCardOrnamentStyle.KUFIC_CORNER_BRACKETS,
        textLayout = ShareCardTextLayout.EDITORIAL_LEFT,
        headerStyle = ShareCardHeaderStyle.KUFIC_SWISS_HEADER,
        paletteKey = "kufic_matte_black_copper",
        isLightPanel = false,
        layoutStyle = ShareCardLayoutStyle.KUFIC_MINIMALIST
    ),
    PEARL_CRESCENT_HORIZON(
        labelBn = "মুক্তা-চাঁদ দিগন্ত",
        labelEn = "Pearl Crescent Horizon",
        labelHi = "मोती अर्धचंद्र क्षितिज",
        frameShape = ShareCardFrameShape.TWILIGHT_HORIZON_FLOAT,
        bgPattern = ShareCardBgPattern.PEARL_TWILIGHT_HORIZON,
        ornamentStyle = ShareCardOrnamentStyle.DUSK_CRESCENT_SKYLINE,
        textLayout = ShareCardTextLayout.CENTERED_SYMMETRIC,
        headerStyle = ShareCardHeaderStyle.HORIZON_SKY_HEADER,
        paletteKey = "pearl_twilight_navy",
        isLightPanel = true,
        layoutStyle = ShareCardLayoutStyle.PEARL_CRESCENT_HORIZON
    );

    fun label(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> labelBn
        LANG_HI -> labelHi
        else -> labelEn
    }

    fun label(isEnglish: Boolean): String = if (isEnglish) labelEn else labelBn

    companion object {
        val DEFAULT: ShareCardDesign = TEAL_LATTICE_SCALLOPED_ARCH

        private val LEGACY_ID_MAP: Map<String, ShareCardDesign> = mapOf(
            "CLASSIC_MOSQUE_ARCH" to CREAM_MOSQUE_FLORAL,
            "GEOMETRIC_8_POINT_STAR" to GREEN_GOLD_STAR_CIRCLE,
            "CALLIGRAPHY_BANNER" to INDIGO_DAMASCENE_DIAMOND,
            "CRESCENT_MOON_STARS" to MIDNIGHT_GOLD_OVAL,
            "OTTOMAN_TRIPLE_DOME" to HONEY_LINEN_TULIP,
            "MOROCCAN_TILE" to MOROCCAN_TILE_MIHRAB,
            "GOLD_ORNATE_FRAME" to WHITE_GOLD_FILIGREE,
            "MINIMAL_WHITE" to MINIMAL_WHITE_GOLD_STAR,
            "EMERALD_ARCH_WINDOW" to EMERALD_BAND_CREAM_CENTER,
            "MIDNIGHT_LANTERN" to NAVY_POINTED_ARCH_LANTERNS,
            "DESERT_DUNE" to DESERT_DUNE_SILHOUETTE,
            "ROSE_GARDEN" to ROSEWATER_BOTANICAL_WREATH,
            "BLUE_IZNIK_TILE" to BLUE_IZNIK_OCTAGON,
            "KAABA_BLACK_GOLD" to OBSIDIAN_GOLD_QUATREFOIL,
            "MADINAH_GREEN_DOME" to JADE_TRELLIS_RIBBON,
            "AL_AQSA_DOME" to SILVER_ALABASTER_RELIEF,
            "PRAYER_BEADS" to PLUM_ROSE_GOLD_ARABESQUE,
            "ISLAMIC_ARCH_DOORWAY" to ALABASTER_NAVY_KEYHOLE,
            "STARRY_NIGHT_SKY" to CHARCOAL_WHITE_LACE,
            "SUNSET_MINARET" to SAFFRON_MUGHAL_LOTUS,
            "MARBLE_WHITE_GOLD" to WHITE_MARBLE_GOLD_ARCH,
            "TEAL_GEOMETRIC_LATTICE" to TEAL_LATTICE_SCALLOPED_ARCH,
            "CRIMSON_VELVET" to BURGUNDY_VELVET_BROCADE,
            "SANDSTONE_CARVING" to SANDSTONE_POINTED_DOME,
            "QURAN_STAND_REHAL" to ESPRESSO_CARVED_JALI,
            "WATER_RIPPLE" to TURQUOISE_MASHRABIYA_WINDOW,
            "OLIVE_BRANCH" to OLIVE_ANDALUSIAN_PLASTER,
            "DAWN_LIGHT" to OCEAN_SAPPHIRE_WAVES,
            "HERITAGE_MANUSCRIPT" to IVORY_GOLD_CORNER_FLOURISH
        )

        fun fromId(id: String?): ShareCardDesign {
            if (id.isNullOrBlank()) return DEFAULT
            entries.firstOrNull { it.name.equals(id, ignoreCase = true) }?.let { return it }
            LEGACY_ID_MAP[id.uppercase()]?.let { return it }
            return DEFAULT
        }
    }
}

/**
 * Resolved visual color palette combining [ShareCardDesign] + [ShareCardTheme],
 * with guaranteed luminance contrast checking for Arabic calligraphy, translation, and chrome
 * across all 480 (40 Designs × 12 Themes) combinations.
 */
internal data class ResolvedCardPalette(
    val bgTop: Int,
    val bgBottom: Int,
    val panelFill: Int,
    val panelStroke: Int,
    val ornateGold: Int,
    val silhouetteFill: Int,
    val badgeBg: Int,
    val badgeText: Int,
    val titleText: Int,
    val arabicText: Int,
    val bodyText: Int,
    val sourceText: Int,
    val dividerColor: Int,
    val isLightSurface: Boolean,
    val isLightPanel: Boolean = isLightSurface,
    val arabicShadowColor: Int = 0x33000000
)

/**
 * Public facade for rendering any of the 40 distinct [ShareCardDesign] thumbnails and panels.
 * Delegates all 40 designs cleanly to [ShareCardCatalogSpec] and [ShareCardArtRenderer].
 */
object ShareCardDesignRenderer {

    internal fun drawDesignPanel(
        canvas: Canvas,
        rect: RectF,
        design: ShareCardDesign,
        palette: ResolvedCardPalette
    ) {
        ShareCardArtRenderer.drawFramePanel(canvas, rect, design, palette)
    }

    /**
     * Generates a crisp, instantly recognizable miniature thumbnail (140x196) showing the exact
     * frame shape, background pattern, ornament, signature palette, and layout of [design]
     * harmonized with the selected [theme].
     */
    fun renderDesignThumbnail(
        design: ShareCardDesign,
        theme: ShareCardTheme
    ): Bitmap {
        if (ShareCardPremiumDesigns.isPremium(design)) {
            return ShareCardPremiumDesigns.renderPremiumThumbnail(design, theme)
        }
        return ShareCardArtRenderer.renderDesignThumbnail(design, theme)
    }
}
