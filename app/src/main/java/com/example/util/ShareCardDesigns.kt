package com.example.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import androidx.core.graphics.ColorUtils
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 40 distinct Islamic Share Card Designs (30 classic + 10 international-standard v1.14 layouts).
 *
 * Unlike [ShareCardTheme] (12 color palettes), each [ShareCardDesign] defines a unique
 * architectural & ornamental layout: border frame, background motif, header artwork,
 * panel framing style, and ornamental divider. Every design works across:
 *   40 Designs × 12 Themes × 2 Formats (Story 9:16, Post 1:1) × 7 Font Sizes × 3 Languages (EN/BN/HI).
 */
enum class ShareCardDesign(
    val labelBn: String,
    val labelEn: String,
    val labelHi: String,
    val prefersLightSurface: Boolean = false,
    val tintOverrideBgTop: Int? = null,
    val tintOverrideBgBottom: Int? = null,
    val accentTint: Int? = null,
    val layoutStyle: ShareCardLayoutStyle = ShareCardLayoutStyle.CLASSIC_CENTERED
) {
    CLASSIC_MOSQUE_ARCH(
        labelBn = "ক্লাসিক মসজিদ খিলান",
        labelEn = "Classic Mosque Arch",
        labelHi = "क्लासिक मस्जिद मेहराब"
    ),
    GEOMETRIC_8_POINT_STAR(
        labelBn = "৮-কোণা জ্যামিতিক তারা",
        labelEn = "Geometric 8-Point Star",
        labelHi = "अष्टकोणीय ज्यामितीय तारा"
    ),
    CALLIGRAPHY_BANNER(
        labelBn = "ক্যালিগ্রাফি ব্যানার",
        labelEn = "Calligraphy Banner",
        labelHi = "सुलेख (कैलीग्राफ़ी) बैनर"
    ),
    CRESCENT_MOON_STARS(
        labelBn = "অর্ধচন্দ্র ও তারা",
        labelEn = "Crescent Moon & Stars",
        labelHi = "अर्धचंद्र और तारे"
    ),
    OTTOMAN_TRIPLE_DOME(
        labelBn = "অটোমান ত্রি-গম্বুজ",
        labelEn = "Ottoman Triple Dome",
        labelHi = "उस्मानी त्रि-गुंबद"
    ),
    MOROCCAN_TILE(
        labelBn = "মরক্কান টাইলস",
        labelEn = "Moroccan Tile",
        labelHi = "मोरक्कन टाइल"
    ),
    GOLD_ORNATE_FRAME(
        labelBn = "স্বর্ণালী অলংকৃত ফ্রেম",
        labelEn = "Gold Ornate Frame",
        labelHi = "स्वर्ण अलंकृत फ़्रेम",
        accentTint = 0xFFFFD86B.toInt()
    ),
    MINIMAL_WHITE(
        labelBn = "মিনিমাল হোয়াইট",
        labelEn = "Minimal White",
        labelHi = "मिनिमल सफ़ेद",
        prefersLightSurface = true,
        tintOverrideBgTop = 0xFFFCFCFA.toInt(),
        tintOverrideBgBottom = 0xFFF2F0EA.toInt()
    ),
    EMERALD_ARCH_WINDOW(
        labelBn = "এমেরাল্ড খিলান জানালা",
        labelEn = "Emerald Arch Window",
        labelHi = "पन्ना मेहराब झरोखा",
        accentTint = 0xFF3ED5A3.toInt()
    ),
    MIDNIGHT_LANTERN(
        labelBn = "মিডনাইট লণ্ঠন",
        labelEn = "Midnight Lantern",
        labelHi = "मध्यरात्रि लालटेन",
        accentTint = 0xFFFFD97D.toInt()
    ),
    DESERT_DUNE(
        labelBn = "মরুভূমির বালিয়াড়ি",
        labelEn = "Desert Dune",
        labelHi = "रेगिस्तानी टीले",
        accentTint = 0xFFE6B472.toInt()
    ),
    ROSE_GARDEN(
        labelBn = "গোলাপ বাগান",
        labelEn = "Rose Garden",
        labelHi = "गुलाब बाग़",
        accentTint = 0xFFF49BB4.toInt()
    ),
    BLUE_IZNIK_TILE(
        labelBn = "নীল ইজনিক টাইলস",
        labelEn = "Blue Iznik Tile",
        labelHi = "नीली इज़निक टाइल",
        accentTint = 0xFF69C5F5.toInt()
    ),
    KAABA_BLACK_GOLD(
        labelBn = "কাবা ব্ল্যাক ও গোল্ড",
        labelEn = "Kaaba Black & Gold",
        labelHi = "काबा काला व स्वर्ण",
        tintOverrideBgTop = 0xFF0B0B0D.toInt(),
        tintOverrideBgBottom = 0xFF1A1712.toInt(),
        accentTint = 0xFFF3C959.toInt()
    ),
    MADINAH_GREEN_DOME(
        labelBn = "মদিনার সবুজ গম্বুজ",
        labelEn = "Madinah Green Dome",
        labelHi = "मदीना हरा गुंबद",
        accentTint = 0xFF52D18D.toInt()
    ),
    AL_AQSA_DOME(
        labelBn = "আল-আকসা স্বর্ণ গম্বুজ",
        labelEn = "Al-Aqsa Dome",
        labelHi = "अल-अक़्सा स्वर्ण गुंबद",
        accentTint = 0xFFF5C84C.toInt()
    ),
    PRAYER_BEADS(
        labelBn = "তাসবিহ দানা",
        labelEn = "Prayer Beads",
        labelHi = "तस्बीह के दाने"
    ),
    ISLAMIC_ARCH_DOORWAY(
        labelBn = "ইসলামিক খিলান দরজা",
        labelEn = "Islamic Arch Doorway",
        labelHi = "इस्लामी मेहराब द्वार"
    ),
    STARRY_NIGHT_SKY(
        labelBn = "তারাভরা রাতের আকাশ",
        labelEn = "Starry Night Sky",
        labelHi = "तारों भरा रात्रि आकाश",
        accentTint = 0xFFEAF2FF.toInt()
    ),
    SUNSET_MINARET(
        labelBn = "সূর্যাস্তের মিনার",
        labelEn = "Sunset Minaret",
        labelHi = "सूर्यास्त मीनार",
        accentTint = 0xFFFFAE70.toInt()
    ),
    MARBLE_WHITE_GOLD(
        labelBn = "মার্বেল হোয়াইট ও গোল্ড",
        labelEn = "Marble White & Gold",
        labelHi = "संगमरमर सफ़ेद व स्वर्ण",
        prefersLightSurface = true,
        tintOverrideBgTop = 0xFFFDFBF7.toInt(),
        tintOverrideBgBottom = 0xFFEDE6DA.toInt(),
        accentTint = 0xFFB58932.toInt()
    ),
    TEAL_GEOMETRIC_LATTICE(
        labelBn = "টিল জ্যামিতিক জালি",
        labelEn = "Teal Geometric Lattice",
        labelHi = "टील ज्यामितीय जाली",
        accentTint = 0xFF5BE2D4.toInt()
    ),
    CRIMSON_VELVET(
        labelBn = "ক্রিমসন ভেলভেট",
        labelEn = "Crimson Velvet",
        labelHi = "क्रिमसन मखमल",
        accentTint = 0xFFF7BE72.toInt()
    ),
    SANDSTONE_CARVING(
        labelBn = "বেলেপাথরের কারুকাজ",
        labelEn = "Sandstone Carving",
        labelHi = "बलुआ पत्थर नक़्क़ाशी",
        prefersLightSurface = true,
        tintOverrideBgTop = 0xFFF5E9D3.toInt(),
        tintOverrideBgBottom = 0xFFE3CEA8.toInt(),
        accentTint = 0xFF8C5A2B.toInt()
    ),
    QURAN_STAND_REHAL(
        labelBn = "কুরআন রেহাল",
        labelEn = "Quran Stand (Rehal)",
        labelHi = "क़ुरआन रेहल"
    ),
    WATER_RIPPLE(
        labelBn = "জলতরঙ্গ",
        labelEn = "Water Ripple",
        labelHi = "जल तरंग",
        accentTint = 0xFF7FD8F5.toInt()
    ),
    OLIVE_BRANCH(
        labelBn = "জলপাই পাতা",
        labelEn = "Olive Branch",
        labelHi = "ज़ैतून की शाखा",
        accentTint = 0xFFA4D484.toInt()
    ),
    ROYAL_PURPLE_CARPET(
        labelBn = "রয়্যাল পার্পল জায়নামাজ",
        labelEn = "Royal Purple Carpet",
        labelHi = "शाही बैंगनी जानमाज़",
        accentTint = 0xFFE9C36B.toInt()
    ),
    DAWN_LIGHT(
        labelBn = "ফজরের আলো",
        labelEn = "Dawn Light",
        labelHi = "भोर की किरणें",
        accentTint = 0xFFFFD085.toInt()
    ),
    HERITAGE_MANUSCRIPT(
        labelBn = "ঐতিহ্যবাহী পাণ্ডুলিপি",
        labelEn = "Heritage Manuscript",
        labelHi = "विरासत पांडुलिपि",
        prefersLightSurface = true,
        tintOverrideBgTop = 0xFFF8EED7.toInt(),
        tintOverrideBgBottom = 0xFFEAD7B0.toInt(),
        accentTint = 0xFF7A4E1D.toInt()
    ),
    // === 10 NEW INTERNATIONAL-STANDARD ARCHITECTURAL DESIGNS (v1.14) ===
    EDITORIAL_GALLERY(
        labelBn = "এডিটোরিয়াল গ্যালারি",
        labelEn = "Editorial Gallery",
        labelHi = "एडिटोरियल गैलरी",
        prefersLightSurface = true,
        layoutStyle = ShareCardLayoutStyle.EDITORIAL_GALLERY
    ),
    NOCTURNE_SPLIT_RIBBON(
        labelBn = "নকটার্ন স্প্লিট রিবন",
        labelEn = "Nocturne Split Ribbon",
        labelHi = "नॉक्टर्न स्प्लिट रिबन",
        layoutStyle = ShareCardLayoutStyle.NOCTURNE_SPLIT_RIBBON
    ),
    ANDALUSIAN_MIHRAB_ARCH(
        labelBn = "আন্দালুসিয়ান মিহরাব খিলান",
        labelEn = "Andalusian Mihrab Arch",
        labelHi = "अंदलुसियाई मेहराब",
        layoutStyle = ShareCardLayoutStyle.ANDALUSIAN_MIHRAB_ARCH
    ),
    BOTANICAL_PARCHMENT(
        labelBn = "বোটানিক্যাল পার্চমেন্ট",
        labelEn = "Botanical Parchment",
        labelHi = "बोटैनिकल पर्चमेंट",
        prefersLightSurface = true,
        layoutStyle = ShareCardLayoutStyle.BOTANICAL_PARCHMENT
    ),
    MASHRABIYA_LIGHT(
        labelBn = "মাশরাবিয়া আলো",
        labelEn = "Mashrabiya Light",
        labelHi = "मशरबिया प्रकाश",
        prefersLightSurface = true,
        layoutStyle = ShareCardLayoutStyle.MASHRABIYA_LIGHT
    ),
    AURORA_GLASS(
        labelBn = "অরোরা গ্লাস",
        labelEn = "Aurora Glass",
        labelHi = "ऑरोरा ग्लास",
        layoutStyle = ShareCardLayoutStyle.AURORA_GLASS
    ),
    OTTOMAN_ILLUMINATED_FOLIO(
        labelBn = "অটোমান তাজহিব পাণ্ডুলিপি",
        labelEn = "Ottoman Illuminated Folio",
        labelHi = "उस्मानी तज़हीब फ़ोलियो",
        layoutStyle = ShareCardLayoutStyle.OTTOMAN_ILLUMINATED_FOLIO
    ),
    SUNLIT_TERRACOTTA(
        labelBn = "টেরাকোটা সূর্যোদয়",
        labelEn = "Sunlit Terracotta",
        labelHi = "टेराकोटा सूर्योदय",
        layoutStyle = ShareCardLayoutStyle.SUNLIT_TERRACOTTA
    ),
    KUFIC_MINIMALIST(
        labelBn = "কুফিক মিনিমালিস্ট",
        labelEn = "Kufic Minimalist",
        labelHi = "कूफ़िक मिनिमलिस्ट",
        layoutStyle = ShareCardLayoutStyle.KUFIC_MINIMALIST
    ),
    PEARL_CRESCENT_HORIZON(
        labelBn = "মুক্তা-চাঁদ দিগন্ত",
        labelEn = "Pearl Crescent Horizon",
        labelHi = "मोती अर्धचंद्र क्षितिज",
        prefersLightSurface = true,
        layoutStyle = ShareCardLayoutStyle.PEARL_CRESCENT_HORIZON
    );

    fun label(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> labelBn
        LANG_HI -> labelHi
        else -> labelEn
    }

    fun label(isEnglish: Boolean): String = if (isEnglish) labelEn else labelBn

    companion object {
        val DEFAULT: ShareCardDesign = CLASSIC_MOSQUE_ARCH

        fun fromId(id: String?): ShareCardDesign =
            entries.firstOrNull { it.name.equals(id, ignoreCase = true) } ?: DEFAULT
    }
}

/**
 * Resolved visual color palette combining [ShareCardTheme] + [ShareCardDesign],
 * with guaranteed luminance contrast checking for text legibility across all 360 combinations.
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
    val isLightSurface: Boolean
)

/**
 * Dedicated vector renderer for all 30 [ShareCardDesign] layouts:
 * - Unique background pattern / atmospheric art
 * - Unique border frame / architectural outline
 * - Unique top header centerpiece motif
 * - Unique Hadith/Ayah panel framing style
 * - Fast miniature thumbnail generator for the Share Sheet 30-design grid
 */
object ShareCardDesignRenderer {

    internal fun resolvePalette(
        baseBgTop: Int,
        baseBgBottom: Int,
        basePanelFill: Int,
        basePanelStroke: Int,
        baseOrnateGold: Int,
        baseSilhouetteFill: Int,
        baseBadgeBg: Int,
        baseBadgeText: Int,
        baseTitleText: Int,
        baseArabicText: Int,
        baseBodyText: Int,
        baseSourceText: Int,
        baseDividerColor: Int,
        design: ShareCardDesign
    ): ResolvedCardPalette {
        val bgTop = if (design.tintOverrideBgTop != null) {
            ColorUtils.blendARGB(baseBgTop, design.tintOverrideBgTop, 0.82f)
        } else {
            baseBgTop
        }
        val bgBottom = if (design.tintOverrideBgBottom != null) {
            ColorUtils.blendARGB(baseBgBottom, design.tintOverrideBgBottom, 0.82f)
        } else {
            baseBgBottom
        }
        val isLight = design.prefersLightSurface || ColorUtils.calculateLuminance(bgTop) > 0.48
        val accent = if (design.accentTint != null) {
            val blended = ColorUtils.blendARGB(baseOrnateGold, design.accentTint, 0.65f)
            if (isLight && ColorUtils.calculateLuminance(blended) > 0.45) {
                ColorUtils.blendARGB(blended, Color.parseColor("#5C3D12"), 0.55f)
            } else {
                blended
            }
        } else {
            baseOrnateGold
        }

        val panelFill = if (isLight) {
            ColorUtils.blendARGB(Color.WHITE, bgTop, 0.25f)
        } else {
            ColorUtils.blendARGB(basePanelFill, bgTop, 0.35f)
        }
        val panelLum = ColorUtils.calculateLuminance(panelFill)
        val lightPanel = panelLum > 0.45

        val safeTitleText = if (lightPanel) Color.parseColor("#24170E") else Color.WHITE
        val safeArabicText = if (lightPanel) Color.parseColor("#1D120B") else Color.parseColor("#FFFDF7")
        val safeBodyText = if (lightPanel) Color.parseColor("#2B1D13") else Color.parseColor("#F5F7F6")
        val safeSourceText = if (lightPanel) Color.parseColor("#5C4128") else Color.parseColor("#D8E6DF")
        val safeBadgeBg = if (lightPanel) {
            ColorUtils.blendARGB(bgBottom, accent, 0.18f)
        } else {
            ColorUtils.blendARGB(baseBadgeBg, accent, 0.14f)
        }
        val safeBadgeText = if (ColorUtils.calculateLuminance(safeBadgeBg) > 0.42) {
            Color.parseColor("#3B230E")
        } else {
            Color.parseColor("#FFF0B8")
        }

        return ResolvedCardPalette(
            bgTop = bgTop,
            bgBottom = bgBottom,
            panelFill = panelFill,
            panelStroke = if (lightPanel) ColorUtils.setAlphaComponent(accent, 190) else basePanelStroke,
            ornateGold = accent,
            silhouetteFill = ColorUtils.setAlphaComponent(accent, if (isLight) 44 else 58),
            badgeBg = safeBadgeBg,
            badgeText = safeBadgeText,
            titleText = safeTitleText,
            arabicText = safeArabicText,
            bodyText = safeBodyText,
            sourceText = safeSourceText,
            dividerColor = ColorUtils.setAlphaComponent(accent, 165),
            isLightSurface = isLight
        )
    }

    /**
     * Draws the full background + design-specific backdrop texture + border frame.
     */
    internal fun drawDesignBackdropAndFrame(
        canvas: Canvas,
        width: Float,
        height: Float,
        design: ShareCardDesign,
        palette: ResolvedCardPalette
    ) {
        // 1. Base vertical gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, height,
                palette.bgTop, palette.bgBottom,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width, height, bgPaint)

        // 2. Design-specific atmospheric / geometric backdrop motif
        val motifStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = palette.ornateGold
            alpha = if (palette.isLightSurface) 34 else 38
            strokeWidth = (width * 0.0022f).coerceAtLeast(1.2f)
        }
        val motifFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = palette.ornateGold
            alpha = if (palette.isLightSurface) 22 else 28
        }

        when (design) {
            ShareCardDesign.GEOMETRIC_8_POINT_STAR -> {
                val step = width / 4.2f
                var y = step * 0.5f
                while (y < height) {
                    var x = step * 0.5f
                    while (x < width) {
                        drawEightPointStar(canvas, x, y, step * 0.34f, motifStroke)
                        x += step
                    }
                    y += step
                }
            }
            ShareCardDesign.MOROCCAN_TILE -> {
                val cell = width / 6f
                var row = 0
                var y = 0f
                while (y < height + cell) {
                    var x = if (row % 2 == 0) 0f else -cell * 0.5f
                    while (x < width + cell) {
                        val diamond = Path().apply {
                            moveTo(x + cell * 0.5f, y)
                            lineTo(x + cell, y + cell * 0.5f)
                            lineTo(x + cell * 0.5f, y + cell)
                            lineTo(x, y + cell * 0.5f)
                            close()
                        }
                        canvas.drawPath(diamond, motifStroke)
                        canvas.drawCircle(x + cell * 0.5f, y + cell * 0.5f, cell * 0.14f, motifStroke)
                        x += cell
                    }
                    y += cell * 0.85f
                    row++
                }
            }
            ShareCardDesign.BLUE_IZNIK_TILE -> {
                val cell = width / 5f
                var y = cell * 0.4f
                while (y < height) {
                    var x = cell * 0.4f
                    while (x < width) {
                        drawIznikRosette(canvas, x, y, cell * 0.28f, motifStroke)
                        x += cell
                    }
                    y += cell
                }
            }
            ShareCardDesign.TEAL_GEOMETRIC_LATTICE -> {
                val spacing = width / 8f
                var x = -height
                while (x < width + height) {
                    canvas.drawLine(x, 0f, x + height * 0.65f, height, motifStroke)
                    canvas.drawLine(x + height * 0.65f, 0f, x, height, motifStroke)
                    x += spacing
                }
            }
            ShareCardDesign.STARRY_NIGHT_SKY, ShareCardDesign.CRESCENT_MOON_STARS -> {
                val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.FILL
                    color = palette.ornateGold
                }
                for (i in 0 until 42) {
                    val sx = ((i * 197 + 53) % 940 + 40) / 1020f * width
                    val sy = ((i * 313 + 71) % 920 + 40) / 1020f * height
                    val r = (width * (0.0022f + (i % 4) * 0.0012f))
                    starPaint.alpha = 55 + (i % 5) * 32
                    if (i % 5 == 0) {
                        drawFourPointSparkle(canvas, sx, sy, r * 2.2f, starPaint)
                    } else {
                        canvas.drawCircle(sx, sy, r, starPaint)
                    }
                }
            }
            ShareCardDesign.DESERT_DUNE -> {
                val dune1 = Path().apply {
                    moveTo(0f, height * 0.86f)
                    cubicTo(width * 0.28f, height * 0.78f, width * 0.62f, height * 0.90f, width, height * 0.82f)
                    lineTo(width, height)
                    lineTo(0f, height)
                    close()
                }
                val dune2 = Path().apply {
                    moveTo(0f, height * 0.92f)
                    cubicTo(width * 0.35f, height * 0.86f, width * 0.70f, height * 0.96f, width, height * 0.89f)
                    lineTo(width, height)
                    lineTo(0f, height)
                    close()
                }
                canvas.drawPath(dune1, motifFill)
                motifFill.alpha = (motifFill.alpha + 18).coerceAtMost(90)
                canvas.drawPath(dune2, motifFill)
            }
            ShareCardDesign.WATER_RIPPLE -> {
                val cx = width * 0.5f
                val cy = height * 0.52f
                for (i in 1..7) {
                    canvas.drawCircle(cx, cy, width * 0.11f * i, motifStroke)
                }
            }
            ShareCardDesign.DAWN_LIGHT -> {
                val sunCx = width * 0.5f
                val sunCy = height * 0.14f
                val radial = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        sunCx, sunCy, width * 0.75f,
                        ColorUtils.setAlphaComponent(palette.ornateGold, 66),
                        Color.TRANSPARENT,
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, width, height * 0.65f, radial)
                for (deg in 15..165 step 15) {
                    val rad = deg * PI / 180.0
                    canvas.drawLine(
                        sunCx,
                        sunCy,
                        sunCx + (cos(rad) * width * 0.85f).toFloat(),
                        sunCy + (sin(rad) * height * 0.45f).toFloat(),
                        motifStroke
                    )
                }
            }
            ShareCardDesign.MARBLE_WHITE_GOLD -> {
                val veinPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = palette.ornateGold
                    alpha = 42
                    strokeWidth = (width * 0.003f).coerceAtLeast(1.5f)
                }
                val vein1 = Path().apply {
                    moveTo(0f, height * 0.22f)
                    cubicTo(width * 0.3f, height * 0.15f, width * 0.6f, height * 0.34f, width, height * 0.24f)
                }
                val vein2 = Path().apply {
                    moveTo(0f, height * 0.74f)
                    cubicTo(width * 0.4f, height * 0.80f, width * 0.7f, height * 0.65f, width, height * 0.77f)
                }
                canvas.drawPath(vein1, veinPaint)
                canvas.drawPath(vein2, veinPaint)
            }
            ShareCardDesign.KAABA_BLACK_GOLD -> {
                // Kiswah golden calligraphy band near top & bottom
                val bandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.FILL
                    color = palette.ornateGold
                    alpha = 46
                }
                val bandH = height * 0.018f
                canvas.drawRect(width * 0.04f, height * 0.165f, width * 0.96f, height * 0.165f + bandH, bandPaint)
                canvas.drawRect(width * 0.04f, height * 0.915f, width * 0.96f, height * 0.915f + bandH * 0.7f, bandPaint)
            }
            ShareCardDesign.ROSE_GARDEN -> {
                drawCornerRoseVine(canvas, width * 0.08f, height * 0.07f, width * 0.05f, motifStroke)
                drawCornerRoseVine(canvas, width * 0.92f, height * 0.07f, width * 0.05f, motifStroke)
                drawCornerRoseVine(canvas, width * 0.08f, height * 0.93f, width * 0.05f, motifStroke)
                drawCornerRoseVine(canvas, width * 0.92f, height * 0.93f, width * 0.05f, motifStroke)
            }
            ShareCardDesign.OLIVE_BRANCH -> {
                drawOliveSprig(canvas, width * 0.11f, height * 0.08f, width * 0.11f, false, motifStroke)
                drawOliveSprig(canvas, width * 0.89f, height * 0.08f, width * 0.11f, true, motifStroke)
                drawOliveSprig(canvas, width * 0.11f, height * 0.92f, width * 0.11f, false, motifStroke)
                drawOliveSprig(canvas, width * 0.89f, height * 0.92f, width * 0.11f, true, motifStroke)
            }
            ShareCardDesign.CRIMSON_VELVET -> {
                val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        width * 0.5f, height * 0.45f, width * 0.7f,
                        ColorUtils.setAlphaComponent(palette.ornateGold, 28),
                        Color.TRANSPARENT,
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, width, height, glow)
            }
            ShareCardDesign.ROYAL_PURPLE_CARPET -> {
                // Prayer rug inner mihrab silhouette
                val mihrab = Path().apply {
                    moveTo(width * 0.10f, height * 0.93f)
                    lineTo(width * 0.10f, height * 0.16f)
                    quadTo(width * 0.14f, height * 0.08f, width * 0.50f, height * 0.045f)
                    quadTo(width * 0.86f, height * 0.08f, width * 0.90f, height * 0.16f)
                    lineTo(width * 0.90f, height * 0.93f)
                    close()
                }
                canvas.drawPath(mihrab, motifStroke)
            }
            ShareCardDesign.SANDSTONE_CARVING -> {
                // Carved relief inner grooves
                val inset = width * 0.06f
                canvas.drawRect(inset, inset, width - inset, height - inset, motifStroke)
                canvas.drawRect(inset * 1.35f, inset * 1.35f, width - inset * 1.35f, height - inset * 1.35f, motifStroke)
            }
            ShareCardDesign.HERITAGE_MANUSCRIPT -> {
                // Aged parchment vignette + subtle ruled margins
                val marginPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = palette.ornateGold
                    alpha = 65
                    strokeWidth = (width * 0.002f).coerceAtLeast(1f)
                }
                canvas.drawLine(width * 0.07f, height * 0.04f, width * 0.07f, height * 0.96f, marginPaint)
                canvas.drawLine(width * 0.93f, height * 0.04f, width * 0.93f, height * 0.96f, marginPaint)
            }
            else -> {
                // Subtle radial sanctuary highlight
                val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        width * 0.5f, height * 0.20f, width * 0.65f,
                        ColorUtils.setAlphaComponent(palette.ornateGold, if (palette.isLightSurface) 22 else 30),
                        Color.TRANSPARENT,
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, width, height * 0.6f, glow)
            }
        }

        // 3. Design-specific outer frame
        drawDesignBorderFrame(canvas, width, height, design, palette.ornateGold)
    }

    private fun drawDesignBorderFrame(
        canvas: Canvas,
        width: Float,
        height: Float,
        design: ShareCardDesign,
        goldColor: Int
    ) {
        val u = width / 1080f
        val outerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (4.5f * u).coerceAtLeast(1.4f)
            color = goldColor
        }
        val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (2.0f * u).coerceAtLeast(0.8f)
            color = goldColor
            alpha = 185
        }
        val cornerFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = goldColor
        }

        when (design) {
            ShareCardDesign.MINIMAL_WHITE -> {
                val thin = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = (2.2f * u).coerceAtLeast(1f)
                    color = goldColor
                    alpha = 150
                }
                canvas.drawRoundRect(
                    RectF(28f * u, 28f * u, width - 28f * u, height - 28f * u),
                    24f * u, 24f * u, thin
                )
            }
            ShareCardDesign.EMERALD_ARCH_WINDOW, ShareCardDesign.ISLAMIC_ARCH_DOORWAY -> {
                val archPath = Path().apply {
                    val m = 26f * u
                    moveTo(m, height - m)
                    lineTo(m, height * 0.14f)
                    quadTo(m, height * 0.055f, width * 0.5f, 22f * u)
                    quadTo(width - m, height * 0.055f, width - m, height * 0.14f)
                    lineTo(width - m, height - m)
                    close()
                }
                canvas.drawPath(archPath, outerPaint)
                val innerArch = Path().apply {
                    val m = 40f * u
                    moveTo(m, height - m)
                    lineTo(m, height * 0.15f)
                    quadTo(m, height * 0.07f, width * 0.5f, 38f * u)
                    quadTo(width - m, height * 0.07f, width - m, height * 0.15f)
                    lineTo(width - m, height - m)
                    close()
                }
                canvas.drawPath(innerArch, innerPaint)
            }
            ShareCardDesign.GOLD_ORNATE_FRAME, ShareCardDesign.HERITAGE_MANUSCRIPT -> {
                // Triple ornate baroque Islamic frame with corner medallions
                canvas.drawRoundRect(RectF(20f * u, 20f * u, width - 20f * u, height - 20f * u), 30f * u, 30f * u, outerPaint)
                canvas.drawRoundRect(RectF(32f * u, 32f * u, width - 32f * u, height - 32f * u), 22f * u, 22f * u, innerPaint)
                canvas.drawRoundRect(RectF(42f * u, 42f * u, width - 42f * u, height - 42f * u), 16f * u, 16f * u, innerPaint)
                val corners = listOf(
                    52f * u to 52f * u,
                    width - 52f * u to 52f * u,
                    52f * u to height - 52f * u,
                    width - 52f * u to height - 52f * u
                )
                for ((cx, cy) in corners) {
                    drawEightPointStar(canvas, cx, cy, 16f * u, outerPaint)
                }
            }
            ShareCardDesign.PRAYER_BEADS -> {
                // Perimeter lined with subtle Tasbih beads
                canvas.drawRoundRect(RectF(28f * u, 28f * u, width - 28f * u, height - 28f * u), 32f * u, 32f * u, innerPaint)
                val beadStep = 36f * u
                var x = 60f * u
                while (x < width - 56f * u) {
                    canvas.drawCircle(x, 28f * u, 4.5f * u, cornerFill)
                    canvas.drawCircle(x, height - 28f * u, 4.5f * u, cornerFill)
                    x += beadStep
                }
                var y = 64f * u
                while (y < height - 60f * u) {
                    canvas.drawCircle(28f * u, y, 4.5f * u, cornerFill)
                    canvas.drawCircle(width - 28f * u, y, 4.5f * u, cornerFill)
                    y += beadStep
                }
            }
            ShareCardDesign.ROYAL_PURPLE_CARPET -> {
                // Dotted stitched carpet fringe border
                val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = (3.5f * u).coerceAtLeast(1.2f)
                    color = goldColor
                    pathEffect = DashPathEffect(floatArrayOf(14f * u, 8f * u), 0f)
                }
                canvas.drawRect(22f * u, 22f * u, width - 22f * u, height - 22f * u, outerPaint)
                canvas.drawRect(36f * u, 36f * u, width - 36f * u, height - 36f * u, dashPaint)
            }
            else -> {
                // Classic double rounded Islamic frame with corner diamonds
                canvas.drawRoundRect(RectF(24f * u, 24f * u, width - 24f * u, height - 24f * u), 34f * u, 34f * u, outerPaint)
                canvas.drawRoundRect(RectF(36f * u, 36f * u, width - 36f * u, height - 36f * u), 26f * u, 26f * u, innerPaint)
                val corners = listOf(
                    50f * u to 50f * u,
                    width - 50f * u to 50f * u,
                    50f * u to height - 50f * u,
                    width - 50f * u to height - 50f * u
                )
                for ((cx, cy) in corners) {
                    val d = 10f * u
                    val diamond = Path().apply {
                        moveTo(cx, cy - d)
                        lineTo(cx + d, cy)
                        lineTo(cx, cy + d)
                        lineTo(cx - d, cy)
                        close()
                    }
                    canvas.drawPath(diamond, cornerFill)
                }
            }
        }
    }

    /**
     * Draws the unique architectural / symbolic top header centerpiece for each of the 30 designs.
     */
    internal fun drawDesignHeaderMotif(
        canvas: Canvas,
        design: ShareCardDesign,
        centerX: Float,
        baseY: Float,
        scale: Float,
        palette: ResolvedCardPalette
    ) {
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = palette.silhouetteFill
        }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (2.6f * scale).coerceAtLeast(1.0f)
            color = palette.ornateGold
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val solidAccent = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = palette.ornateGold
        }
        val s = scale

        when (design) {
            ShareCardDesign.CLASSIC_MOSQUE_ARCH -> drawClassicGrandMosque(canvas, centerX, baseY, s, fillPaint, strokePaint)
            ShareCardDesign.OTTOMAN_TRIPLE_DOME -> drawOttomanTripleDome(canvas, centerX, baseY, s, fillPaint, strokePaint)
            ShareCardDesign.MADINAH_GREEN_DOME -> drawMadinahDome(canvas, centerX, baseY, s, fillPaint, strokePaint)
            ShareCardDesign.AL_AQSA_DOME -> drawAlAqsaDome(canvas, centerX, baseY, s, fillPaint, strokePaint)
            ShareCardDesign.KAABA_BLACK_GOLD -> drawKaabaEmblem(canvas, centerX, baseY, s, fillPaint, strokePaint, solidAccent)
            ShareCardDesign.GEOMETRIC_8_POINT_STAR,
            ShareCardDesign.TEAL_GEOMETRIC_LATTICE -> {
                drawEightPointStar(canvas, centerX, baseY - 56f * s, 46f * s, strokePaint)
                drawEightPointStar(canvas, centerX, baseY - 56f * s, 24f * s, fillPaint)
                canvas.drawLine(centerX - 150f * s, baseY - 56f * s, centerX - 60f * s, baseY - 56f * s, strokePaint)
                canvas.drawLine(centerX + 60f * s, baseY - 56f * s, centerX + 150f * s, baseY - 56f * s, strokePaint)
            }
            ShareCardDesign.CALLIGRAPHY_BANNER -> {
                val ribbon = RectF(centerX - 165f * s, baseY - 78f * s, centerX + 165f * s, baseY - 22f * s)
                canvas.drawRoundRect(ribbon, 28f * s, 28f * s, fillPaint)
                canvas.drawRoundRect(ribbon, 28f * s, 28f * s, strokePaint)
                drawEightPointStar(canvas, centerX - 132f * s, baseY - 50f * s, 14f * s, strokePaint)
                drawEightPointStar(canvas, centerX + 132f * s, baseY - 50f * s, 14f * s, strokePaint)
                drawCrescent(canvas, centerX, baseY - 50f * s, 18f * s, strokePaint, solidAccent)
            }
            ShareCardDesign.CRESCENT_MOON_STARS,
            ShareCardDesign.STARRY_NIGHT_SKY -> {
                drawCrescent(canvas, centerX, baseY - 58f * s, 36f * s, strokePaint, solidAccent)
                drawFourPointSparkle(canvas, centerX + 46f * s, baseY - 78f * s, 13f * s, solidAccent)
                drawFourPointSparkle(canvas, centerX - 68f * s, baseY - 64f * s, 9f * s, solidAccent)
                drawFourPointSparkle(canvas, centerX + 86f * s, baseY - 46f * s, 8f * s, solidAccent)
            }
            ShareCardDesign.MIDNIGHT_LANTERN -> {
                drawLantern(canvas, centerX, baseY - 12f * s, s, fillPaint, strokePaint, solidAccent)
                drawLantern(canvas, centerX - 120f * s, baseY - 24f * s, s * 0.65f, fillPaint, strokePaint, solidAccent)
                drawLantern(canvas, centerX + 120f * s, baseY - 24f * s, s * 0.65f, fillPaint, strokePaint, solidAccent)
            }
            ShareCardDesign.QURAN_STAND_REHAL -> {
                drawRehalStand(canvas, centerX, baseY - 10f * s, s, fillPaint, strokePaint)
            }
            ShareCardDesign.PRAYER_BEADS -> {
                val arc = RectF(centerX - 100f * s, baseY - 96f * s, centerX + 100f * s, baseY - 10f * s)
                canvas.drawArc(arc, 15f, 150f, false, strokePaint)
                for (deg in 20..160 step 20) {
                    val rad = deg * PI / 180.0
                    val bx = centerX + (cos(rad) * 100f * s).toFloat()
                    val by = (baseY - 53f * s) + (sin(rad) * 43f * s).toFloat()
                    canvas.drawCircle(bx, by, 7.5f * s, solidAccent)
                }
                canvas.drawLine(centerX, baseY - 10f * s, centerX, baseY + 4f * s, strokePaint)
            }
            ShareCardDesign.SUNSET_MINARET -> {
                // Rising/setting sun behind twin minarets
                val sunRect = RectF(centerX - 64f * s, baseY - 94f * s, centerX + 64f * s, baseY + 34f * s)
                canvas.drawArc(sunRect, 180f, 180f, true, fillPaint)
                canvas.drawArc(sunRect, 180f, 180f, false, strokePaint)
                drawMinaret(canvas, centerX - 108f * s, baseY, s, fillPaint, strokePaint)
                drawMinaret(canvas, centerX + 108f * s, baseY, s, fillPaint, strokePaint)
                canvas.drawLine(centerX - 155f * s, baseY, centerX + 155f * s, baseY, strokePaint)
            }
            ShareCardDesign.DESERT_DUNE -> {
                val dPath = Path().apply {
                    moveTo(centerX - 165f * s, baseY)
                    cubicTo(centerX - 95f * s, baseY - 46f * s, centerX - 15f * s, baseY - 12f * s, centerX + 165f * s, baseY)
                }
                canvas.drawPath(dPath, fillPaint)
                canvas.drawPath(dPath, strokePaint)
                drawCrescent(canvas, centerX + 58f * s, baseY - 68f * s, 22f * s, strokePaint, solidAccent)
            }
            ShareCardDesign.ROSE_GARDEN -> {
                drawRoseEmblem(canvas, centerX, baseY - 52f * s, 32f * s, fillPaint, strokePaint)
                canvas.drawLine(centerX - 140f * s, baseY - 52f * s, centerX - 46f * s, baseY - 52f * s, strokePaint)
                canvas.drawLine(centerX + 46f * s, baseY - 52f * s, centerX + 140f * s, baseY - 52f * s, strokePaint)
            }
            ShareCardDesign.OLIVE_BRANCH -> {
                drawOliveSprig(canvas, centerX - 12f * s, baseY - 42f * s, 110f * s, true, strokePaint)
                drawOliveSprig(canvas, centerX + 12f * s, baseY - 42f * s, 110f * s, false, strokePaint)
                canvas.drawCircle(centerX, baseY - 52f * s, 8f * s, solidAccent)
            }
            ShareCardDesign.WATER_RIPPLE -> {
                for (i in 1..3) {
                    val rx = 44f * i * s
                    val ry = 14f * i * s
                    canvas.drawOval(RectF(centerX - rx, baseY - 48f * s - ry, centerX + rx, baseY - 48f * s + ry), strokePaint)
                }
                canvas.drawCircle(centerX, baseY - 48f * s, 7f * s, solidAccent)
            }
            ShareCardDesign.MINIMAL_WHITE, ShareCardDesign.MARBLE_WHITE_GOLD -> {
                // Clean architectural hairline with central crescent emblem
                canvas.drawLine(centerX - 150f * s, baseY - 46f * s, centerX - 38f * s, baseY - 46f * s, strokePaint)
                canvas.drawLine(centerX + 38f * s, baseY - 46f * s, centerX + 150f * s, baseY - 46f * s, strokePaint)
                canvas.drawCircle(centerX, baseY - 46f * s, 26f * s, fillPaint)
                canvas.drawCircle(centerX, baseY - 46f * s, 26f * s, strokePaint)
                drawCrescent(canvas, centerX, baseY - 46f * s, 14f * s, strokePaint, solidAccent)
            }
            ShareCardDesign.EMERALD_ARCH_WINDOW, ShareCardDesign.ISLAMIC_ARCH_DOORWAY -> {
                val arch = Path().apply {
                    moveTo(centerX - 66f * s, baseY)
                    lineTo(centerX - 66f * s, baseY - 56f * s)
                    quadTo(centerX - 66f * s, baseY - 96f * s, centerX, baseY - 108f * s)
                    quadTo(centerX + 66f * s, baseY - 96f * s, centerX + 66f * s, baseY - 56f * s)
                    lineTo(centerX + 66f * s, baseY)
                    close()
                }
                canvas.drawPath(arch, fillPaint)
                canvas.drawPath(arch, strokePaint)
                drawEightPointStar(canvas, centerX, baseY - 52f * s, 22f * s, strokePaint)
            }
            ShareCardDesign.DAWN_LIGHT -> {
                val horizonY = baseY - 12f * s
                canvas.drawLine(centerX - 165f * s, horizonY, centerX + 165f * s, horizonY, strokePaint)
                val sunRect = RectF(centerX - 46f * s, horizonY - 46f * s, centerX + 46f * s, horizonY + 46f * s)
                canvas.drawArc(sunRect, 180f, 180f, true, fillPaint)
                canvas.drawArc(sunRect, 180f, 180f, false, strokePaint)
                for (deg in 200..340 step 20) {
                    val rad = deg * PI / 180.0
                    canvas.drawLine(
                        centerX + (cos(rad) * 56f * s).toFloat(),
                        horizonY + (sin(rad) * 56f * s).toFloat(),
                        centerX + (cos(rad) * 84f * s).toFloat(),
                        horizonY + (sin(rad) * 84f * s).toFloat(),
                        strokePaint
                    )
                }
            }
            else -> {
                // MOROCCAN_TILE, GOLD_ORNATE_FRAME, BLUE_IZNIK_TILE, CRIMSON_VELVET,
                // SANDSTONE_CARVING, ROYAL_PURPLE_CARPET, HERITAGE_MANUSCRIPT
                drawAndalusianPavilion(canvas, centerX, baseY, s, fillPaint, strokePaint)
            }
        }
    }

    /**
     * Draws a Hadith or Ayah content panel with design-specific corner styling and accents.
     */
    internal fun drawDesignPanel(
        canvas: Canvas,
        rect: RectF,
        design: ShareCardDesign,
        palette: ResolvedCardPalette
    ) {
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.panelFill
            style = Paint.Style.FILL
        }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.panelStroke
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.ornateGold
            style = Paint.Style.FILL
        }

        when (design) {
            ShareCardDesign.MINIMAL_WHITE, ShareCardDesign.MARBLE_WHITE_GOLD -> {
                canvas.drawRoundRect(rect, 18f, 18f, fillPaint)
                strokePaint.strokeWidth = 2f
                canvas.drawRoundRect(rect, 18f, 18f, strokePaint)
                // Clean left gold bar accent
                canvas.drawRoundRect(
                    RectF(rect.left + 10f, rect.top + 20f, rect.left + 16f, rect.bottom - 20f),
                    3f, 3f, accentPaint
                )
            }
            ShareCardDesign.GOLD_ORNATE_FRAME, ShareCardDesign.HERITAGE_MANUSCRIPT, ShareCardDesign.KAABA_BLACK_GOLD -> {
                canvas.drawRoundRect(rect, 14f, 14f, fillPaint)
                canvas.drawRoundRect(rect, 14f, 14f, strokePaint)
                val inner = RectF(rect.left + 8f, rect.top + 8f, rect.right - 8f, rect.bottom - 8f)
                strokePaint.strokeWidth = 1.4f
                strokePaint.alpha = 150
                canvas.drawRoundRect(inner, 10f, 10f, strokePaint)
            }
            ShareCardDesign.SANDSTONE_CARVING, ShareCardDesign.ROYAL_PURPLE_CARPET -> {
                canvas.drawRect(rect, fillPaint)
                canvas.drawRect(rect, strokePaint)
                val notch = 12f
                val cornerStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = palette.ornateGold
                    style = Paint.Style.STROKE
                    strokeWidth = 3f
                }
                canvas.drawLine(rect.left, rect.top + notch, rect.left + notch, rect.top, cornerStroke)
                canvas.drawLine(rect.right - notch, rect.top, rect.right, rect.top + notch, cornerStroke)
                canvas.drawLine(rect.left, rect.bottom - notch, rect.left + notch, rect.bottom, cornerStroke)
                canvas.drawLine(rect.right - notch, rect.bottom, rect.right, rect.bottom - notch, cornerStroke)
            }
            else -> {
                canvas.drawRoundRect(rect, 28f, 28f, fillPaint)
                canvas.drawRoundRect(rect, 28f, 28f, strokePaint)
            }
        }
    }

    /**
     * Generates a crisp, lightweight miniature thumbnail (140x196) of a [ShareCardDesign]
     * paired with the active [ShareCardTheme] for the Share Sheet 30-design scrollable grid picker.
     */
    fun renderDesignThumbnail(
        design: ShareCardDesign,
        theme: ShareCardTheme
    ): Bitmap {
        if (ShareCardPremiumDesigns.isPremium(design)) {
            return ShareCardPremiumDesigns.renderPremiumThumbnail(design, theme)
        }
        val w = 140
        val h = 196
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val palette = DailyShareCardGenerator.resolvePaletteFor(theme, design)

        drawDesignBackdropAndFrame(canvas, w.toFloat(), h.toFloat(), design, palette)
        drawDesignHeaderMotif(
            canvas = canvas,
            design = design,
            centerX = w / 2f,
            baseY = 48f,
            scale = 0.24f,
            palette = palette
        )

        // Two miniature panel placeholders so users immediately see the card layout structure
        val p1 = RectF(16f, 64f, w - 16f, 118f)
        val p2 = RectF(16f, 128f, w - 16f, 174f)
        drawDesignPanel(canvas, p1, design, palette)
        drawDesignPanel(canvas, p2, design, palette)

        // Simulated crisp Arabic + translation text lines inside mini panels
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ColorUtils.setAlphaComponent(palette.bodyText, 140)
            strokeWidth = 3f
            strokeCap = Paint.Cap.ROUND
        }
        val accentLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.ornateGold
            strokeWidth = 3.5f
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawLine(26f, 76f, 62f, 76f, accentLine)
        canvas.drawLine(26f, 89f, w - 26f, 89f, linePaint)
        canvas.drawLine(34f, 100f, w - 34f, 100f, linePaint)

        canvas.drawLine(26f, 140f, 58f, 140f, accentLine)
        canvas.drawLine(26f, 153f, w - 26f, 153f, linePaint)
        canvas.drawLine(36f, 163f, w - 36f, 163f, linePaint)

        return bitmap
    }

    // === Vector Motif Helpers ===

    private fun drawEightPointStar(canvas: Canvas, cx: Float, cy: Float, radius: Float, paint: Paint) {
        val r = radius * 0.72f
        canvas.save()
        canvas.drawRect(cx - r, cy - r, cx + r, cy + r, paint)
        canvas.rotate(45f, cx, cy)
        canvas.drawRect(cx - r, cy - r, cx + r, cy + r, paint)
        canvas.restore()
    }

    private fun drawIznikRosette(canvas: Canvas, cx: Float, cy: Float, r: Float, paint: Paint) {
        for (i in 0 until 8) {
            val angle = i * PI / 4.0
            val px = cx + (cos(angle) * r * 0.55f).toFloat()
            val py = cy + (sin(angle) * r * 0.55f).toFloat()
            canvas.drawCircle(px, py, r * 0.34f, paint)
        }
    }

    private fun drawFourPointSparkle(canvas: Canvas, cx: Float, cy: Float, r: Float, paint: Paint) {
        val p = Path().apply {
            moveTo(cx, cy - r)
            quadTo(cx, cy, cx + r, cy)
            quadTo(cx, cy, cx, cy + r)
            quadTo(cx, cy, cx - r, cy)
            quadTo(cx, cy, cx, cy - r)
            close()
        }
        canvas.drawPath(p, paint)
    }

    private fun drawCrescent(canvas: Canvas, cx: Float, cy: Float, r: Float, stroke: Paint, fill: Paint) {
        val rect = RectF(cx - r, cy - r, cx + r, cy + r)
        canvas.drawArc(rect, 35f, 250f, false, stroke)
        val inner = RectF(cx - r * 0.65f, cy - r * 0.65f, cx + r * 0.65f, cy + r * 0.65f)
        canvas.drawArc(inner, 45f, 230f, false, stroke)
        canvas.drawCircle(cx + r * 0.36f, cy - r * 0.16f, (r * 0.14f).coerceAtLeast(1.5f), fill)
    }

    private fun drawLantern(
        canvas: Canvas,
        cx: Float,
        bottomY: Float,
        s: Float,
        fill: Paint,
        stroke: Paint,
        solidAccent: Paint
    ) {
        canvas.drawLine(cx, bottomY - 96f * s, cx, bottomY - 78f * s, stroke)
        val body = Path().apply {
            moveTo(cx - 18f * s, bottomY - 72f * s)
            lineTo(cx + 18f * s, bottomY - 72f * s)
            lineTo(cx + 26f * s, bottomY - 38f * s)
            lineTo(cx + 14f * s, bottomY - 12f * s)
            lineTo(cx - 14f * s, bottomY - 12f * s)
            lineTo(cx - 26f * s, bottomY - 38f * s)
            close()
        }
        canvas.drawPath(body, fill)
        canvas.drawPath(body, stroke)
        canvas.drawCircle(cx, bottomY - 44f * s, 6f * s, solidAccent)
    }

    private fun drawRehalStand(
        canvas: Canvas,
        cx: Float,
        bottomY: Float,
        s: Float,
        fill: Paint,
        stroke: Paint
    ) {
        // Open Quran book on wooden Rehal stand
        val leftBook = Path().apply {
            moveTo(cx, bottomY - 42f * s)
            lineTo(cx - 68f * s, bottomY - 68f * s)
            lineTo(cx - 56f * s, bottomY - 40f * s)
            lineTo(cx, bottomY - 22f * s)
            close()
        }
        val rightBook = Path().apply {
            moveTo(cx, bottomY - 42f * s)
            lineTo(cx + 68f * s, bottomY - 68f * s)
            lineTo(cx + 56f * s, bottomY - 40f * s)
            lineTo(cx, bottomY - 22f * s)
            close()
        }
        canvas.drawPath(leftBook, fill)
        canvas.drawPath(rightBook, fill)
        canvas.drawPath(leftBook, stroke)
        canvas.drawPath(rightBook, stroke)
        // Crossed Rehal legs
        canvas.drawLine(cx - 52f * s, bottomY - 40f * s, cx + 38f * s, bottomY, stroke)
        canvas.drawLine(cx + 52f * s, bottomY - 40f * s, cx - 38f * s, bottomY, stroke)
    }

    private fun drawKaabaEmblem(
        canvas: Canvas,
        cx: Float,
        baseY: Float,
        s: Float,
        fill: Paint,
        stroke: Paint,
        solidAccent: Paint
    ) {
        val left = cx - 44f * s
        val top = baseY - 86f * s
        val right = cx + 44f * s
        val rect = RectF(left, top, right, baseY)
        canvas.drawRect(rect, fill)
        canvas.drawRect(rect, stroke)
        // Iconic golden Hizam band
        canvas.drawRect(left, top + 20f * s, right, top + 30f * s, solidAccent)
        // Golden Kaaba Door
        canvas.drawRect(cx + 10f * s, baseY - 38f * s, cx + 28f * s, baseY - 8f * s, stroke)
    }

    private fun drawMinaret(
        canvas: Canvas,
        cx: Float,
        baseY: Float,
        s: Float,
        fill: Paint,
        stroke: Paint
    ) {
        val p = Path().apply {
            moveTo(cx - 10f * s, baseY)
            lineTo(cx - 10f * s, baseY - 76f * s)
            lineTo(cx, baseY - 102f * s)
            lineTo(cx + 10f * s, baseY - 76f * s)
            lineTo(cx + 10f * s, baseY)
            close()
        }
        canvas.drawPath(p, fill)
        canvas.drawPath(p, stroke)
        canvas.drawLine(cx - 14f * s, baseY - 56f * s, cx + 14f * s, baseY - 56f * s, stroke)
    }

    private fun drawCornerRoseVine(canvas: Canvas, cx: Float, cy: Float, r: Float, paint: Paint) {
        for (i in 0 until 6) {
            val a = i * PI / 3.0
            canvas.drawCircle(cx + (cos(a) * r * 0.45f).toFloat(), cy + (sin(a) * r * 0.45f).toFloat(), r * 0.35f, paint)
        }
        canvas.drawCircle(cx, cy, r * 0.22f, paint)
    }

    private fun drawRoseEmblem(canvas: Canvas, cx: Float, cy: Float, r: Float, fill: Paint, stroke: Paint) {
        for (i in 0 until 8) {
            val a = i * PI / 4.0
            val px = cx + (cos(a) * r * 0.45f).toFloat()
            val py = cy + (sin(a) * r * 0.45f).toFloat()
            canvas.drawCircle(px, py, r * 0.38f, fill)
            canvas.drawCircle(px, py, r * 0.38f, stroke)
        }
        canvas.drawCircle(cx, cy, r * 0.24f, stroke)
    }

    private fun drawOliveSprig(
        canvas: Canvas,
        startX: Float,
        startY: Float,
        length: Float,
        mirrorLeft: Boolean,
        paint: Paint
    ) {
        val dir = if (mirrorLeft) -1f else 1f
        val endX = startX + dir * length
        val ctrlY = startY - length * 0.18f
        val stem = Path().apply {
            moveTo(startX, startY)
            quadTo(startX + dir * length * 0.5f, ctrlY, endX, startY - length * 0.08f)
        }
        canvas.drawPath(stem, paint)
        for (i in 1..4) {
            val t = i / 5f
            val lx = startX + dir * length * t
            val ly = startY - length * 0.10f * t
            val leaf = RectF(lx - length * 0.08f, ly - length * 0.16f, lx + length * 0.08f, ly)
            canvas.drawOval(leaf, paint)
        }
    }

    private fun drawClassicGrandMosque(
        canvas: Canvas,
        centerX: Float,
        baseY: Float,
        s: Float,
        fillPaint: Paint,
        strokePaint: Paint
    ) {
        val path = Path().apply {
            moveTo(centerX - 180f * s, baseY)
            lineTo(centerX - 180f * s, baseY - 22f * s)
            lineTo(centerX - 160f * s, baseY - 22f * s)
            lineTo(centerX - 160f * s, baseY - 82f * s)
            lineTo(centerX - 152f * s, baseY - 102f * s)
            lineTo(centerX - 144f * s, baseY - 82f * s)
            lineTo(centerX - 144f * s, baseY - 26f * s)
            lineTo(centerX - 118f * s, baseY - 26f * s)
            quadTo(centerX - 92f * s, baseY - 68f * s, centerX - 66f * s, baseY - 26f * s)
            cubicTo(centerX - 58f * s, baseY - 78f * s, centerX - 20f * s, baseY - 94f * s, centerX, baseY - 114f * s)
            cubicTo(centerX + 20f * s, baseY - 94f * s, centerX + 58f * s, baseY - 78f * s, centerX + 66f * s, baseY - 26f * s)
            quadTo(centerX + 92f * s, baseY - 68f * s, centerX + 118f * s, baseY - 26f * s)
            lineTo(centerX + 144f * s, baseY - 26f * s)
            lineTo(centerX + 144f * s, baseY - 82f * s)
            lineTo(centerX + 152f * s, baseY - 102f * s)
            lineTo(centerX + 160f * s, baseY - 82f * s)
            lineTo(centerX + 160f * s, baseY - 22f * s)
            lineTo(centerX + 180f * s, baseY - 22f * s)
            lineTo(centerX + 180f * s, baseY)
            close()
        }
        canvas.drawPath(path, fillPaint)
        canvas.drawPath(path, strokePaint)
    }

    private fun drawOttomanTripleDome(
        canvas: Canvas,
        centerX: Float,
        baseY: Float,
        s: Float,
        fillPaint: Paint,
        strokePaint: Paint
    ) {
        val path = Path().apply {
            moveTo(centerX - 196f * s, baseY)
            lineTo(centerX - 196f * s, baseY - 18f * s)
            lineTo(centerX - 178f * s, baseY - 18f * s)
            lineTo(centerX - 178f * s, baseY - 94f * s)
            lineTo(centerX - 172f * s, baseY - 122f * s)
            lineTo(centerX - 166f * s, baseY - 94f * s)
            lineTo(centerX - 166f * s, baseY - 28f * s)
            quadTo(centerX - 115f * s, baseY - 76f * s, centerX - 68f * s, baseY - 46f * s)
            cubicTo(centerX - 52f * s, baseY - 104f * s, centerX + 52f * s, baseY - 104f * s, centerX + 68f * s, baseY - 46f * s)
            quadTo(centerX + 115f * s, baseY - 76f * s, centerX + 166f * s, baseY - 28f * s)
            lineTo(centerX + 166f * s, baseY - 94f * s)
            lineTo(centerX + 172f * s, baseY - 122f * s)
            lineTo(centerX + 178f * s, baseY - 94f * s)
            lineTo(centerX + 178f * s, baseY - 18f * s)
            lineTo(centerX + 196f * s, baseY - 18f * s)
            lineTo(centerX + 196f * s, baseY)
            close()
        }
        canvas.drawPath(path, fillPaint)
        canvas.drawPath(path, strokePaint)
    }

    private fun drawMadinahDome(
        canvas: Canvas,
        centerX: Float,
        baseY: Float,
        s: Float,
        fillPaint: Paint,
        strokePaint: Paint
    ) {
        val path = Path().apply {
            moveTo(centerX - 176f * s, baseY)
            lineTo(centerX - 176f * s, baseY - 32f * s)
            lineTo(centerX - 66f * s, baseY - 32f * s)
            cubicTo(centerX - 62f * s, baseY - 82f * s, centerX - 24f * s, baseY - 108f * s, centerX, baseY - 118f * s)
            cubicTo(centerX + 24f * s, baseY - 108f * s, centerX + 62f * s, baseY - 82f * s, centerX + 66f * s, baseY - 32f * s)
            lineTo(centerX + 176f * s, baseY - 32f * s)
            lineTo(centerX + 176f * s, baseY)
            close()
        }
        canvas.drawPath(path, fillPaint)
        canvas.drawPath(path, strokePaint)
        drawMinaret(canvas, centerX - 148f * s, baseY - 30f * s, s * 0.85f, fillPaint, strokePaint)
        drawMinaret(canvas, centerX + 148f * s, baseY - 30f * s, s * 0.85f, fillPaint, strokePaint)
    }

    private fun drawAlAqsaDome(
        canvas: Canvas,
        centerX: Float,
        baseY: Float,
        s: Float,
        fillPaint: Paint,
        strokePaint: Paint
    ) {
        // Octagonal drum + golden Dome of the Rock silhouette
        val path = Path().apply {
            moveTo(centerX - 135f * s, baseY)
            lineTo(centerX - 135f * s, baseY - 40f * s)
            lineTo(centerX - 62f * s, baseY - 40f * s)
            lineTo(centerX - 58f * s, baseY - 62f * s)
            cubicTo(centerX - 54f * s, baseY - 112f * s, centerX + 54f * s, baseY - 112f * s, centerX + 58f * s, baseY - 62f * s)
            lineTo(centerX + 62f * s, baseY - 40f * s)
            lineTo(centerX + 135f * s, baseY - 40f * s)
            lineTo(centerX + 135f * s, baseY)
            close()
        }
        canvas.drawPath(path, fillPaint)
        canvas.drawPath(path, strokePaint)
        for (offset in listOf(-95f, -55f, 55f, 95f)) {
            canvas.drawRect(centerX + offset * s - 8f * s, baseY - 28f * s, centerX + offset * s + 8f * s, baseY - 6f * s, strokePaint)
        }
    }

    private fun drawAndalusianPavilion(
        canvas: Canvas,
        centerX: Float,
        baseY: Float,
        s: Float,
        fillPaint: Paint,
        strokePaint: Paint
    ) {
        val path = Path().apply {
            moveTo(centerX - 170f * s, baseY)
            lineTo(centerX - 170f * s, baseY - 36f * s)
            quadTo(centerX - 128f * s, baseY - 64f * s, centerX - 86f * s, baseY - 36f * s)
            lineTo(centerX - 58f * s, baseY - 36f * s)
            quadTo(centerX - 42f * s, baseY - 96f * s, centerX, baseY - 110f * s)
            quadTo(centerX + 42f * s, baseY - 96f * s, centerX + 58f * s, baseY - 36f * s)
            lineTo(centerX + 86f * s, baseY - 36f * s)
            quadTo(centerX + 128f * s, baseY - 64f * s, centerX + 170f * s, baseY - 36f * s)
            lineTo(centerX + 170f * s, baseY)
            close()
        }
        canvas.drawPath(path, fillPaint)
        canvas.drawPath(path, strokePaint)
    }
}
