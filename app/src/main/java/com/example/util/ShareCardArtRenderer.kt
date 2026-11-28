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
import android.graphics.Typeface
import android.text.TextPaint
import androidx.core.graphics.ColorUtils
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Full-canvas architectural, geometric, and ornamental vector renderer for the 30 core
 * redesigned Share Card Designs (#1–#30 in v1.15). Designs #31–#40 continue via
 * [ShareCardPremiumDesigns] so all 40 designs are genuinely distinct in frame shape,
 * background pattern, color palette, ornament placement, text layout, and header/footer.
 */
internal object ShareCardArtRenderer {

    /**
     * Draws the full background pattern, outer architectural accents, bespoke header masthead,
     * and footer branding for designs #1–#30.
     */
    fun drawBackdropAndChrome(
        canvas: Canvas,
        width: Float,
        height: Float,
        design: ShareCardDesign,
        palette: ResolvedCardPalette,
        isStory: Boolean,
        outerLeft: Float,
        outerRight: Float,
        headerHeight: Float,
        brandTitle: String,
        dateLine: String,
        specialLabel: String?,
        bodyTypeface: Typeface,
        bodyBold: Typeface,
        reciterCreditLine: String?,
        footerLabel: String
    ) {
        // 1. Background fill + bold design-specific vector pattern
        drawBackgroundPattern(canvas, width, height, design, palette)

        // 2. Design-specific outer ornament / header chrome (strictly outside text panel)
        drawHeaderAndOrnaments(
            canvas = canvas,
            width = width,
            height = height,
            design = design,
            palette = palette,
            isStory = isStory,
            outerLeft = outerLeft,
            outerRight = outerRight,
            headerHeight = headerHeight,
            brandTitle = brandTitle,
            dateLine = dateLine,
            specialLabel = specialLabel,
            bodyTypeface = bodyTypeface,
            bodyBold = bodyBold
        )

        // 3. Footer + optional EveryAyah reciter credit
        drawFooter(
            canvas = canvas,
            width = width,
            height = height,
            design = design,
            palette = palette,
            isStory = isStory,
            outerLeft = outerLeft,
            outerRight = outerRight,
            bodyBold = bodyBold,
            reciterCreditLine = reciterCreditLine,
            footerLabel = footerLabel
        )
    }

    /**
     * Draws the design's unmistakable background color gradient and crisp geometric/organic pattern.
     * Used identically at full 1080px resolution and 140x196 picker thumbnail size.
     */
    fun drawBackgroundPattern(
        canvas: Canvas,
        width: Float,
        height: Float,
        design: ShareCardDesign,
        palette: ResolvedCardPalette
    ) {
        val u = width / 1080f

        // Base gradient fill
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, 0f, height, palette.bgTop, palette.bgBottom, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, width, height, bgPaint)

        val patternStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = palette.ornateGold
            alpha = if (palette.isLightSurface) 78 else 112
            strokeWidth = (2.6f * u).coerceAtLeast(0.95f)
        }
        val patternFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = palette.ornateGold
            alpha = if (palette.isLightSurface) 40 else 54
        }

        when (design.bgPattern) {
            ShareCardBgPattern.TEAL_GEOMETRIC_LATTICE -> {
                // Bold Islamic diagonal diamond + star lattice on deep teal
                val step = width / 6.2f
                val brightLine = Paint(patternStroke).apply {
                    color = ShareCardVectorMotifs.blendLighter(palette.bgTop, 0.28f)
                    alpha = 180
                    strokeWidth = (3.2f * u).coerceAtLeast(1.1f)
                }
                var x = -height
                while (x < width + height) {
                    canvas.drawLine(x, 0f, x + height * 0.72f, height, brightLine)
                    canvas.drawLine(x + height * 0.72f, 0f, x, height, brightLine)
                    x += step
                }
                // Gold diamond intersection accents
                var y = step * 0.5f
                while (y < height) {
                    var gx = step * 0.5f
                    while (gx < width) {
                        ShareCardVectorMotifs.drawEightPointStar(canvas, gx, y, step * 0.24f, patternStroke)
                        gx += step
                    }
                    y += step
                }
            }

            ShareCardBgPattern.STARRY_DEEP_NAVY -> {
                // Radial royal moon glow + crisp golden starfield
                val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        width * 0.5f, height * 0.22f, width * 0.65f,
                        ColorUtils.setAlphaComponent(palette.ornateGold, 48),
                        Color.TRANSPARENT, Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, width, height, glow)
                val starFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.ornateGold }
                for (i in 0 until 44) {
                    val sx = ((i * 211 + 41) % 960 + 60) / 1080f * width
                    val sy = ((i * 337 + 59) % 940 + 40) / 1020f * height
                    val r = (width * (0.0028f + (i % 4) * 0.0014f)).coerceAtLeast(0.8f)
                    starFill.alpha = 90 + (i % 5) * 34
                    if (i % 4 == 0) {
                        ShareCardVectorMotifs.drawFourPointSparkle(canvas, sx, sy, r * 2.4f, starFill)
                    } else {
                        canvas.drawCircle(sx, sy, r, starFill)
                    }
                }
            }

            ShareCardBgPattern.EMERALD_MOSAIC_TOP_CREAM -> {
                // Warm cream full sheet + bold emerald geometric mosaic top band (24% height)
                val creamPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.bgBottom }
                canvas.drawRect(0f, 0f, width, height, creamPaint)

                val bandH = height * 0.23f
                val bandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f, 0f, width, bandH,
                        palette.bgTop, ShareCardVectorMotifs.blendDarker(palette.bgTop, 0.22f),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, width, bandH, bandPaint)

                // Crisp geometric mosaic inside the top emerald band
                val cell = width / 7f
                val mosaicPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = palette.ornateGold
                    alpha = 115
                    strokeWidth = (2.2f * u).coerceAtLeast(0.8f)
                }
                var my = cell * 0.45f
                while (my < bandH - 4f * u) {
                    var mx = cell * 0.45f
                    while (mx < width) {
                        ShareCardVectorMotifs.drawEightPointStar(canvas, mx, my, cell * 0.34f, mosaicPaint)
                        mx += cell
                    }
                    my += cell * 0.85f
                }
                // Scalloped gold trim along bottom of emerald band
                val trim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = palette.ornateGold
                    strokeWidth = (5f * u).coerceAtLeast(1.8f)
                }
                canvas.drawLine(0f, bandH, width, bandH, trim)
                canvas.drawLine(0f, bandH + 8f * u, width, bandH + 8f * u, mosaicPaint)
            }

            ShareCardBgPattern.VEINED_CARRARA_MARBLE -> {
                // Soft grey-gold marble mineral veins across bright Carrara white
                val veinGrey = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = Color.parseColor("#C7CDD4")
                    alpha = 135
                    strokeWidth = (5.5f * u).coerceAtLeast(1.4f)
                }
                val veinGold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = palette.ornateGold
                    alpha = 95
                    strokeWidth = (2.2f * u).coerceAtLeast(0.8f)
                }
                val veins = listOf(
                    Path().apply {
                        moveTo(0f, height * 0.14f)
                        cubicTo(width * 0.28f, height * 0.08f, width * 0.64f, height * 0.24f, width, height * 0.16f)
                    },
                    Path().apply {
                        moveTo(0f, height * 0.52f)
                        cubicTo(width * 0.36f, height * 0.60f, width * 0.72f, height * 0.42f, width, height * 0.56f)
                    },
                    Path().apply {
                        moveTo(0f, height * 0.84f)
                        cubicTo(width * 0.32f, height * 0.78f, width * 0.68f, height * 0.92f, width, height * 0.82f)
                    }
                )
                for (v in veins) {
                    canvas.drawPath(v, veinGrey)
                    canvas.drawPath(v, veinGold)
                }
            }

            ShareCardBgPattern.BLACK_GOLD_QUATREFOIL -> {
                // Bold metallic gold quatrefoil lattice across jet-black background
                val step = width / 5.2f
                val qStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = palette.ornateGold
                    alpha = 130
                    strokeWidth = (2.8f * u).coerceAtLeast(1.0f)
                }
                var row = 0
                var y = step * 0.4f
                while (y < height + step) {
                    var x = if (row % 2 == 0) step * 0.4f else -step * 0.1f
                    while (x < width + step) {
                        ShareCardVectorMotifs.drawQuatrefoil(canvas, x, y, step * 0.40f, qStroke)
                        x += step
                    }
                    y += step * 0.88f
                    row++
                }
            }

            ShareCardBgPattern.CREAM_SOFT_FLORAL -> {
                // Soft botanical petals & sage vines in outer margins
                val vineStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = palette.ornateGold
                    alpha = 105
                    strokeWidth = (2.2f * u).coerceAtLeast(0.8f)
                }
                val leafFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.FILL
                    color = palette.ornateGold
                    alpha = 46
                }
                ShareCardVectorMotifs.drawBotanicalSprig(canvas, width * 0.04f, height * 0.18f, width * 0.22f, 22f, vineStroke, leafFill)
                ShareCardVectorMotifs.drawBotanicalSprig(canvas, width * 0.96f, height * 0.18f, width * 0.22f, 158f, vineStroke, leafFill)
                ShareCardVectorMotifs.drawBotanicalSprig(canvas, width * 0.04f, height * 0.88f, width * 0.24f, -24f, vineStroke, leafFill)
                ShareCardVectorMotifs.drawBotanicalSprig(canvas, width * 0.96f, height * 0.88f, width * 0.24f, 204f, vineStroke, leafFill)
                // Soft rosette blossoms in corners
                ShareCardVectorMotifs.drawRosette(canvas, width * 0.10f, height * 0.07f, width * 0.042f, vineStroke, leafFill)
                ShareCardVectorMotifs.drawRosette(canvas, width * 0.90f, height * 0.07f, width * 0.042f, vineStroke, leafFill)
            }

            ShareCardBgPattern.MATTE_CHARCOAL_SLATE -> {
                // Subtle vignette depth so the crisp white lace frame pops dramatically
                val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        width * 0.5f, height * 0.5f, width * 0.72f,
                        Color.argb(34, 255, 255, 255), Color.TRANSPARENT, Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, width, height, glow)
            }

            ShareCardBgPattern.PURE_WHITE_FILIGREE -> {
                // Wide ornate gold filigree border band around pure white center
                val band = width * 0.072f
                val bandFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = ColorUtils.setAlphaComponent(palette.ornateGold, 30)
                }
                canvas.drawRect(0f, 0f, width, band, bandFill)
                canvas.drawRect(0f, height - band, width, height, bandFill)
                canvas.drawRect(0f, band, band, height - band, bandFill)
                canvas.drawRect(width - band, band, width, height - band, bandFill)

                val goldStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = palette.ornateGold
                    strokeWidth = (3.4f * u).coerceAtLeast(1.2f)
                }
                canvas.drawRect(14f * u, 14f * u, width - 14f * u, height - 14f * u, goldStroke)
                canvas.drawRect(band, band, width - band, height - band, goldStroke)

                // Repeating gold filigree scrolls inside the wide perimeter band
                val step = band * 1.15f
                var x = band + step * 0.5f
                while (x < width - band) {
                    ShareCardVectorMotifs.drawRosette(canvas, x, band * 0.54f, band * 0.34f, goldStroke)
                    ShareCardVectorMotifs.drawRosette(canvas, x, height - band * 0.54f, band * 0.34f, goldStroke)
                    x += step
                }
                var y = band + step * 0.5f
                while (y < height - band) {
                    ShareCardVectorMotifs.drawRosette(canvas, band * 0.54f, y, band * 0.34f, goldStroke)
                    ShareCardVectorMotifs.drawRosette(canvas, width - band * 0.54f, y, band * 0.34f, goldStroke)
                    y += step
                }
            }

            ShareCardBgPattern.MIDNIGHT_RADIAL_GLOW -> {
                // Deep luminous central radial aura behind the gold oval medallion
                val halo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        width * 0.5f, height * 0.52f, width * 0.56f,
                        ColorUtils.setAlphaComponent(palette.ornateGold, 72),
                        Color.TRANSPARENT, Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, width, height, halo)
                val dot = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.ornateGold }
                for (i in 0 until 24) {
                    val sx = ((i * 263 + 89) % 960 + 60) / 1080f * width
                    val sy = ((i * 199 + 47) % 900 + 50) / 1000f * height
                    dot.alpha = 80 + (i % 4) * 35
                    ShareCardVectorMotifs.drawFourPointSparkle(canvas, sx, sy, (5.5f * u).coerceAtLeast(1.4f), dot)
                }
            }

            ShareCardBgPattern.SANDSTONE_STAR_WATERMARK -> {
                // Large carved 12-point Islamic geometric rosette watermark centered in sandstone
                val wmPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = palette.ornateGold
                    alpha = 68
                    strokeWidth = (3.6f * u).coerceAtLeast(1.1f)
                }
                ShareCardVectorMotifs.drawTwelvePointStar(canvas, width * 0.5f, height * 0.52f, width * 0.44f, wmPaint)
                ShareCardVectorMotifs.drawTwelvePointStar(canvas, width * 0.5f, height * 0.52f, width * 0.30f, wmPaint)
                // Carved stone groove lines near edges
                val groove = Paint(wmPaint).apply { alpha = 120; strokeWidth = (3f * u).coerceAtLeast(1f) }
                canvas.drawRect(22f * u, 22f * u, width - 22f * u, height - 22f * u, groove)
            }

            ShareCardBgPattern.ROYAL_PURPLE_CARPET_WEAVE -> {
                // Woven prayer-carpet outer border with geometric gold diamonds & stitched fringe
                val borderW = width * 0.068f
                val weaveStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = palette.ornateGold
                    strokeWidth = (3.2f * u).coerceAtLeast(1.1f)
                }
                val dashStroke = Paint(weaveStroke).apply {
                    pathEffect = DashPathEffect(floatArrayOf(14f * u, 8f * u), 0f)
                }
                canvas.drawRect(14f * u, 14f * u, width - 14f * u, height - 14f * u, dashStroke)
                canvas.drawRect(borderW, borderW, width - borderW, height - borderW, weaveStroke)

                // Repeating gold carpet diamonds inside the royal purple border
                val dFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.ornateGold; alpha = 185 }
                val step = borderW * 0.92f
                val d = borderW * 0.24f
                var x = borderW + step * 0.4f
                while (x < width - borderW) {
                    drawDiamond(canvas, x, borderW * 0.56f, d, dFill)
                    drawDiamond(canvas, x, height - borderW * 0.56f, d, dFill)
                    x += step
                }
                var y = borderW + step * 0.4f
                while (y < height - borderW) {
                    drawDiamond(canvas, borderW * 0.56f, y, d, dFill)
                    drawDiamond(canvas, width - borderW * 0.56f, y, d, dFill)
                    y += step
                }
            }

            ShareCardBgPattern.MOROCCAN_ZELLIGE_TILE -> {
                // Vibrant teal & gold Moroccan zellige tessellated diamond + cross tile mosaic
                val cell = width / 6.5f
                val tileFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = ShareCardVectorMotifs.blendLighter(palette.bgTop, 0.22f)
                    alpha = 150
                }
                val goldEdge = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = palette.ornateGold
                    alpha = 165
                    strokeWidth = (2.6f * u).coerceAtLeast(0.95f)
                }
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
                        canvas.drawPath(diamond, tileFill)
                        canvas.drawPath(diamond, goldEdge)
                        ShareCardVectorMotifs.drawEightPointStar(canvas, x + cell * 0.5f, y + cell * 0.5f, cell * 0.22f, goldEdge)
                        x += cell
                    }
                    y += cell * 0.85f
                    row++
                }
            }

            ShareCardBgPattern.PURE_MINIMAL_WHITE -> {
                // Intentionally pure, spotless white — zero clutter!
            }

            ShareCardBgPattern.GREEN_GOLD_EIGHT_POINT_STAR -> {
                // Crisp forest-green & gold 8-point Islamic star tessellation
                val step = width / 5.0f
                val starStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = palette.ornateGold
                    alpha = 155
                    strokeWidth = (2.8f * u).coerceAtLeast(1.0f)
                }
                val starInner = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = palette.ornateGold
                    alpha = 46
                }
                var y = step * 0.45f
                while (y < height + step) {
                    var x = step * 0.45f
                    while (x < width + step) {
                        ShareCardVectorMotifs.drawSolidEightPointStar(canvas, x, y, step * 0.34f, starInner)
                        ShareCardVectorMotifs.drawEightPointStar(canvas, x, y, step * 0.36f, starStroke)
                        x += step
                    }
                    y += step
                }
            }

            ShareCardBgPattern.SUNLIT_IVORY_PAPER -> {
                // Warm subtle sunlight vignette on ivory — ornaments live ONLY in the 4 corners
                val warmGlow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        width * 0.5f, height * 0.35f, width * 0.8f,
                        Color.argb(40, 255, 245, 220), Color.TRANSPARENT, Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, width, height, warmGlow)
            }

            ShareCardBgPattern.BLUE_IZNIK_CERAMIC_GRID -> {
                // Cobalt blue & turquoise Iznik ceramic tile grid with crisp white-turquoise rosettes
                val cell = width / 5.2f
                val tileStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = palette.ornateGold
                    alpha = 145
                    strokeWidth = (2.6f * u).coerceAtLeast(0.95f)
                }
                val tileFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = palette.ornateGold
                    alpha = 42
                }
                var y = cell * 0.45f
                while (y < height + cell) {
                    var x = cell * 0.45f
                    while (x < width + cell) {
                        canvas.drawRect(x - cell * 0.46f, y - cell * 0.46f, x + cell * 0.46f, y + cell * 0.46f, tileStroke)
                        ShareCardVectorMotifs.drawRosette(canvas, x, y, cell * 0.32f, tileStroke, tileFill)
                        x += cell
                    }
                    y += cell
                }
            }

            ShareCardBgPattern.BURGUNDY_DAMASK_VELVET -> {
                // Royal burgundy velvet sheen + repeating damask diamond trellis
                val sheen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        width * 0.5f, height * 0.42f, width * 0.72f,
                        Color.argb(58, 185, 58, 86), Color.TRANSPARENT, Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, width, height, sheen)
                val step = width / 5.5f
                val damask = Paint(patternStroke).apply { alpha = 75 }
                var y = step * 0.5f
                while (y < height) {
                    var x = step * 0.5f
                    while (x < width) {
                        ShareCardVectorMotifs.drawQuatrefoil(canvas, x, y, step * 0.30f, damask)
                        x += step
                    }
                    y += step
                }
            }

            ShareCardBgPattern.ALABASTER_DIAGONAL_GRID -> {
                // Architectural light alabaster diagonal hairline blueprint grid
                val grid = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = ColorUtils.setAlphaComponent(palette.ornateGold, 44)
                    strokeWidth = (1.8f * u).coerceAtLeast(0.7f)
                }
                val step = width / 10f
                var x = -height
                while (x < width + height) {
                    canvas.drawLine(x, 0f, x + height * 0.5f, height, grid)
                    canvas.drawLine(x + height * 0.5f, 0f, x, height, grid)
                    x += step
                }
            }

            ShareCardBgPattern.AMBER_DESERT_DUNES -> {
                // Warm twilight sun glow + three sculpted desert dune layers along the bottom
                val sun = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        width * 0.5f, height * 0.76f, width * 0.65f,
                        Color.argb(120, 255, 215, 130), Color.TRANSPARENT, Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, width, height, sun)

                val duneColors = listOf(
                    Color.parseColor("#B85824"),
                    Color.parseColor("#8A3A14"),
                    Color.parseColor("#541F0A")
                )
                val duneBases = listOf(0.80f, 0.86f, 0.92f)
                for (i in 0..2) {
                    val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = duneColors[i] }
                    val by = height * duneBases[i]
                    val path = Path().apply {
                        moveTo(0f, by)
                        cubicTo(
                            width * (0.24f + i * 0.08f), by - height * (0.06f - i * 0.01f),
                            width * (0.64f - i * 0.05f), by + height * 0.04f,
                            width, by - height * 0.02f
                        )
                        lineTo(width, height)
                        lineTo(0f, height)
                        close()
                    }
                    canvas.drawPath(path, p)
                }
            }

            ShareCardBgPattern.BLUSH_ROSEWATER_PAPER -> {
                // Soft pastel blush radial bloom + delicate scattered petals
                val bloom = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        width * 0.5f, height * 0.5f, width * 0.65f,
                        Color.argb(80, 255, 255, 255), Color.TRANSPARENT, Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, width, height, bloom)
            }

            ShareCardBgPattern.TURQUOISE_MASHRABIYA_MESH -> {
                // Crisp white/gold Islamic hexagonal honeycomb Mashrabiya lattice over turquoise
                val r = width / 12f
                val hexStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = Color.argb(125, 255, 255, 255)
                    strokeWidth = (2.4f * u).coerceAtLeast(0.85f)
                }
                val dx = r * 1.732f
                val dy = r * 1.5f
                var row = 0
                var y = 0f
                while (y < height + r) {
                    var x = if (row % 2 == 0) 0f else dx * 0.5f
                    while (x < width + r) {
                        ShareCardVectorMotifs.drawHexagon(canvas, x, y, r * 0.96f, hexStroke)
                        x += dx
                    }
                    y += dy
                    row++
                }
            }

            ShareCardBgPattern.OLIVE_CARVED_STUCCO -> {
                // Carved diamond Andalusian plasterwork across muted olive stucco
                val cell = width / 7f
                val plaster = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = palette.ornateGold
                    alpha = 88
                    strokeWidth = (2.2f * u).coerceAtLeast(0.8f)
                }
                var y = 0f
                while (y < height + cell) {
                    var x = 0f
                    while (x < width + cell) {
                        val p = Path().apply {
                            moveTo(x + cell * 0.5f, y)
                            lineTo(x + cell, y + cell * 0.5f)
                            lineTo(x + cell * 0.5f, y + cell)
                            lineTo(x, y + cell * 0.5f)
                            close()
                        }
                        canvas.drawPath(p, plaster)
                        x += cell
                    }
                    y += cell
                }
            }

            ShareCardBgPattern.SAFFRON_MANDALA_CORNERS -> {
                // Rich warm saffron background with large quarter-mandala medallions in all 4 corners
                val mandala = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = palette.ornateGold
                    alpha = 135
                    strokeWidth = (3f * u).coerceAtLeast(1f)
                }
                val r = width * 0.24f
                for ((cx, cy) in listOf(0f to 0f, width to 0f, 0f to height, width to height)) {
                    ShareCardVectorMotifs.drawTwelvePointStar(canvas, cx, cy, r, mandala)
                    canvas.drawCircle(cx, cy, r * 0.82f, mandala)
                }
            }

            ShareCardBgPattern.INDIGO_DAMASCENE_DIAMOND -> {
                // Royal indigo with vibrant turquoise & gold Damascene diamond weave
                val cell = width / 6f
                val turqStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = palette.panelStroke
                    alpha = 115
                    strokeWidth = (2.4f * u).coerceAtLeast(0.9f)
                }
                var y = 0f
                while (y < height + cell) {
                    var x = 0f
                    while (x < width + cell) {
                        canvas.drawLine(x, y, x + cell, y + cell, turqStroke)
                        canvas.drawLine(x + cell, y, x, y + cell, turqStroke)
                        drawDiamond(canvas, x + cell * 0.5f, y + cell * 0.5f, cell * 0.14f, patternFill)
                        x += cell
                    }
                    y += cell
                }
            }

            ShareCardBgPattern.ESPRESSO_CARVED_JALI -> {
                // Rich walnut wood grain + carved copper geometric jali stars along side margins
                val woodStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = palette.ornateGold
                    alpha = 92
                    strokeWidth = (2.2f * u).coerceAtLeast(0.8f)
                }
                val step = width / 7f
                var y = step * 0.5f
                while (y < height) {
                    ShareCardVectorMotifs.drawEightPointStar(canvas, width * 0.055f, y, step * 0.28f, woodStroke)
                    ShareCardVectorMotifs.drawEightPointStar(canvas, width * 0.945f, y, step * 0.28f, woodStroke)
                    y += step
                }
            }

            ShareCardBgPattern.WHITE_RIGHT_JADE_TRELLIS -> {
                // Asymmetric 20% right-hand emerald-jade geometric trellis ribbon on crisp off-white!
                val bandW = width * 0.20f
                val bandLeft = width - bandW
                val bandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        bandLeft, 0f, width, height,
                        Color.parseColor("#0F6B4E"), Color.parseColor("#084230"),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(bandLeft, 0f, width, height, bandPaint)
                // Gold vertical divider edge
                val goldEdge = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#D8AF4B")
                    strokeWidth = (5f * u).coerceAtLeast(1.8f)
                }
                canvas.drawLine(bandLeft, 0f, bandLeft, height, goldEdge)

                // Gold diamond trellis inside the right jade ribbon
                val trellis = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = Color.parseColor("#E8C466")
                    alpha = 145
                    strokeWidth = (2.2f * u).coerceAtLeast(0.8f)
                }
                val step = bandW * 0.72f
                var y = step * 0.5f
                while (y < height) {
                    ShareCardVectorMotifs.drawEightPointStar(canvas, bandLeft + bandW * 0.5f, y, bandW * 0.30f, trellis)
                    y += step
                }
            }

            ShareCardBgPattern.AUBERGINE_RADIAL_ARABESQUE -> {
                // Deep plum radial velvet glow + rose-gold concentric halo rings
                val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        width * 0.5f, height * 0.5f, width * 0.65f,
                        Color.argb(66, 230, 152, 165), Color.TRANSPARENT, Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, width, height, glow)
                val ring = Paint(patternStroke).apply { alpha = 72 }
                for (i in 1..4) {
                    canvas.drawCircle(width * 0.5f, height * 0.5f, width * 0.16f * i, ring)
                }
            }

            ShareCardBgPattern.COOL_LIMESTONE_RELIEF -> {
                // Architectural carved stone ashlar block lines
                val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(65, 70, 85, 102)
                    strokeWidth = (2f * u).coerceAtLeast(0.8f)
                }
                val stepY = height / 10f
                var y = stepY
                while (y < height) {
                    canvas.drawLine(0f, y, width, y, line)
                    y += stepY
                }
            }

            ShareCardBgPattern.OCEAN_SAPPHIRE_WAVES -> {
                // Layered glowing golden concentric wave arcs rising from the bottom horizon
                val waveStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = palette.ornateGold
                    alpha = 140
                    strokeWidth = (3f * u).coerceAtLeast(1.1f)
                }
                val waveFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(55, 110, 199, 232)
                }
                val baseY = height * 0.96f
                for (i in 0..4) {
                    val cx = width * (i * 0.25f)
                    for (ring in 1..4) {
                        val r = width * 0.08f * ring
                        canvas.drawCircle(cx, baseY, r, waveStroke)
                    }
                }
                val waveBand = Path().apply {
                    moveTo(0f, height * 0.84f)
                    cubicTo(width * 0.30f, height * 0.79f, width * 0.65f, height * 0.89f, width, height * 0.82f)
                    lineTo(width, height)
                    lineTo(0f, height)
                    close()
                }
                canvas.drawPath(waveBand, waveFill)
                // Crisp sparkles in upper sky
                val star = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.ornateGold; alpha = 175 }
                for (i in 0 until 14) {
                    val sx = ((i * 197 + 71) % 940 + 70) / 1080f * width
                    val sy = ((i * 107 + 29) % 240 + 25) / 1000f * height
                    ShareCardVectorMotifs.drawFourPointSparkle(canvas, sx, sy, (6f * u).coerceAtLeast(1.4f), star)
                }
            }

            ShareCardBgPattern.HONEY_LINEN_TAPESTRY -> {
                // Bold Ottoman crimson & gold horizontal tapestry bands at top & bottom of honey linen
                val bandH = height * 0.115f
                val bandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#8D192B")
                }
                val goldTrim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#E5B84B")
                    strokeWidth = (5f * u).coerceAtLeast(1.6f)
                }
                canvas.drawRect(0f, 0f, width, bandH, bandPaint)
                canvas.drawRect(0f, height - bandH, width, height, bandPaint)
                canvas.drawLine(0f, bandH, width, bandH, goldTrim)
                canvas.drawLine(0f, height - bandH, width, height - bandH, goldTrim)

                // Repeating stylized gold Ottoman tulips along top & bottom tapestry bands
                val tulipFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F5CF74") }
                val tulipDot = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#8D192B") }
                val step = width / 7f
                var x = step * 0.5f
                while (x < width) {
                    ShareCardVectorMotifs.drawOttomanTulip(canvas, x, bandH * 0.44f, bandH * 0.56f, tulipFill, tulipDot)
                    ShareCardVectorMotifs.drawOttomanTulip(canvas, x, height - bandH * 0.44f, bandH * 0.56f, tulipFill, tulipDot)
                    x += step
                }
            }

            else -> Unit
        }
    }

    /**
     * Draws each design's bespoke sculpted frame & opaque high-contrast text panel.
     * Guarantees a clean, plain interior behind Arabic & translation text with zero pattern bleed.
     */
    fun drawFramePanel(
        canvas: Canvas,
        rect: RectF,
        design: ShareCardDesign,
        palette: ResolvedCardPalette
    ) {
        val u = rect.width() / 920f
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.panelFill
            style = Paint.Style.FILL
        }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.panelStroke
            style = Paint.Style.STROKE
            strokeWidth = (4.2f * u).coerceAtLeast(1.4f)
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
        }
        val innerStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.ornateGold
            style = Paint.Style.STROKE
            strokeWidth = (2.0f * u).coerceAtLeast(0.8f)
            alpha = 180
        }
        val accentFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.ornateGold
            style = Paint.Style.FILL
        }

        // Expand arch/oval top slightly above text rect so pointed crowns NEVER touch or crowd text
        val archRise = (rect.width() * 0.14f).coerceAtMost(135f * u)
        val archRect = RectF(rect.left, rect.top - archRise * 0.72f, rect.right, rect.bottom + 14f * u)

        when (design.frameShape) {
            ShareCardFrameShape.SCALLOPED_ARCH -> {
                // Crisp white scalloped arch panel + gold double outline + gold crest finial at apex
                val path = ShareCardVectorMotifs.buildScallopedArchPath(archRect, archRise)
                canvas.drawPath(path, fillPaint)
                canvas.drawPath(path, strokePaint)
                val inner = ShareCardVectorMotifs.buildScallopedArchPath(
                    RectF(archRect.left + 12f * u, archRect.top + 12f * u, archRect.right - 12f * u, archRect.bottom - 12f * u),
                    archRise * 0.88f
                )
                canvas.drawPath(inner, innerStroke)
                drawDiamond(canvas, archRect.centerX(), archRect.top - 10f * u, 13f * u, accentFill)
            }

            ShareCardFrameShape.POINTED_ARCH_LANTERNS -> {
                val path = ShareCardVectorMotifs.buildPointedArchPath(archRect, archRise)
                canvas.drawPath(path, fillPaint)
                strokePaint.strokeWidth = (5.0f * u).coerceAtLeast(1.6f)
                canvas.drawPath(path, strokePaint)
                val inner = ShareCardVectorMotifs.buildPointedArchPath(
                    RectF(archRect.left + 14f * u, archRect.top + 16f * u, archRect.right - 14f * u, archRect.bottom - 14f * u),
                    archRise * 0.90f
                )
                canvas.drawPath(inner, innerStroke)
                ShareCardVectorMotifs.drawFourPointSparkle(canvas, archRect.centerX(), archRect.top - 12f * u, 16f * u, accentFill)
            }

            ShareCardFrameShape.TOP_MOSAIC_BAND_CREAM -> {
                val r = 24f * u
                canvas.drawRoundRect(rect, r, r, fillPaint)
                canvas.drawRoundRect(rect, r, r, strokePaint)
                // Gold top accent bar inside card
                canvas.drawRoundRect(
                    RectF(rect.left + 40f * u, rect.top + 8f * u, rect.right - 40f * u, rect.top + 13f * u),
                    3f * u, 3f * u, accentFill
                )
            }

            ShareCardFrameShape.DOUBLE_LINE_MARBLE_ARCH -> {
                val path = ShareCardVectorMotifs.buildPointedArchPath(archRect, archRise)
                canvas.drawPath(path, fillPaint)
                strokePaint.strokeWidth = (2.8f * u).coerceAtLeast(1.0f)
                canvas.drawPath(path, strokePaint)
                val inner = ShareCardVectorMotifs.buildPointedArchPath(
                    RectF(archRect.left + 12f * u, archRect.top + 14f * u, archRect.right - 12f * u, archRect.bottom - 12f * u),
                    archRise * 0.92f
                )
                canvas.drawPath(inner, strokePaint)
                // Single crisp gold rosette perched cleanly at apex
                ShareCardVectorMotifs.drawRosette(
                    canvas, archRect.centerX(), archRect.top - 4f * u, 20f * u, strokePaint,
                    Paint(accentFill).apply { alpha = 75 }
                )
            }

            ShareCardFrameShape.QUATREFOIL_ARCH -> {
                val path = ShareCardVectorMotifs.buildPointedArchPath(archRect, archRise)
                canvas.drawPath(path, fillPaint)
                strokePaint.strokeWidth = (5.2f * u).coerceAtLeast(1.7f)
                canvas.drawPath(path, strokePaint)
                val inner = ShareCardVectorMotifs.buildPointedArchPath(
                    RectF(archRect.left + 14f * u, archRect.top + 16f * u, archRect.right - 14f * u, archRect.bottom - 14f * u),
                    archRise * 0.88f
                )
                canvas.drawPath(inner, innerStroke)
                // Corner quatrefoils anchoring bottom left & right
                ShareCardVectorMotifs.drawQuatrefoil(canvas, archRect.left + 28f * u, archRect.bottom - 28f * u, 16f * u, innerStroke)
                ShareCardVectorMotifs.drawQuatrefoil(canvas, archRect.right - 28f * u, archRect.bottom - 28f * u, 16f * u, innerStroke)
            }

            ShareCardFrameShape.MOSQUE_SILHOUETTE_ARCH -> {
                val path = ShareCardVectorMotifs.buildPointedArchPath(archRect, archRise)
                canvas.drawPath(path, fillPaint)
                canvas.drawPath(path, strokePaint)
                // Soft grey mosque silhouette resting cleanly on top of the arch apex
                val crownFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.ornateGold; alpha = 68 }
                val crownStroke = Paint(strokePaint).apply { strokeWidth = (2.2f * u).coerceAtLeast(0.8f) }
                ShareCardVectorMotifs.drawMosqueCrownSilhouette(
                    canvas, archRect.centerX(), archRect.top + 16f * u, 0.56f * u, crownFill, crownStroke
                )
            }

            ShareCardFrameShape.WHITE_LACE_SCALLOP -> {
                // Dark charcoal panel framed by intricate continuous white lace eyelets & scallops
                val laceRect = RectF(rect.left, rect.top, rect.right, rect.bottom)
                canvas.drawRoundRect(laceRect, 14f * u, 14f * u, fillPaint)
                strokePaint.strokeWidth = (2.8f * u).coerceAtLeast(1.0f)
                canvas.drawRoundRect(laceRect, 14f * u, 14f * u, strokePaint)
                val inner = RectF(rect.left + 12f * u, rect.top + 12f * u, rect.right - 12f * u, rect.bottom - 12f * u)
                canvas.drawRoundRect(inner, 10f * u, 10f * u, innerStroke)
                ShareCardVectorMotifs.drawLaceScallopBorder(
                    canvas, laceRect, (34f * u).coerceAtLeast(10f), strokePaint, accentFill
                )
            }

            ShareCardFrameShape.FULL_GOLD_FILIGREE -> {
                // Clean pure white center panel inside the wide gold filigree border
                canvas.drawRect(rect, fillPaint)
                strokePaint.strokeWidth = (3.4f * u).coerceAtLeast(1.2f)
                canvas.drawRect(rect, strokePaint)
                val inner = RectF(rect.left + 10f * u, rect.top + 10f * u, rect.right - 10f * u, rect.bottom - 10f * u)
                canvas.drawRect(inner, innerStroke)
            }

            ShareCardFrameShape.LUMINOUS_OVAL_MEDALLION -> {
                // Large radiant gold oval medallion enclosing the reading area
                val padY = (rect.height() * 0.08f).coerceAtMost(70f * u)
                val ovalRect = RectF(rect.left - 12f * u, rect.top - padY, rect.right + 12f * u, rect.bottom + padY)
                canvas.drawOval(ovalRect, fillPaint)
                strokePaint.strokeWidth = (5.4f * u).coerceAtLeast(1.8f)
                canvas.drawOval(ovalRect, strokePaint)
                val innerOval = RectF(ovalRect.left + 14f * u, ovalRect.top + 14f * u, ovalRect.right - 14f * u, ovalRect.bottom - 14f * u)
                canvas.drawOval(innerOval, innerStroke)
            }

            ShareCardFrameShape.CARVED_POINTED_DOME -> {
                // Tall pointed sandstone dome arch with carved double groove & finial
                val path = ShareCardVectorMotifs.buildPointedArchPath(archRect, archRise * 1.12f)
                canvas.drawPath(path, fillPaint)
                strokePaint.strokeWidth = (4.8f * u).coerceAtLeast(1.5f)
                canvas.drawPath(path, strokePaint)
                val inner = ShareCardVectorMotifs.buildPointedArchPath(
                    RectF(archRect.left + 14f * u, archRect.top + 18f * u, archRect.right - 14f * u, archRect.bottom - 14f * u),
                    archRise * 0.98f
                )
                canvas.drawPath(inner, innerStroke)
                // Dome finial spire
                canvas.drawLine(archRect.centerX(), archRect.top - 26f * u, archRect.centerX(), archRect.top, strokePaint)
                canvas.drawCircle(archRect.centerX(), archRect.top - 28f * u, 6f * u, accentFill)
            }

            ShareCardFrameShape.WOVEN_CARPET_BORDER -> {
                // Crisp pure white center card cleanly framed over the royal purple carpet weave
                canvas.drawRoundRect(rect, 18f * u, 18f * u, fillPaint)
                strokePaint.strokeWidth = (4.8f * u).coerceAtLeast(1.5f)
                canvas.drawRoundRect(rect, 18f * u, 18f * u, strokePaint)
                val inner = RectF(rect.left + 10f * u, rect.top + 10f * u, rect.right - 10f * u, rect.bottom - 10f * u)
                canvas.drawRoundRect(inner, 12f * u, 12f * u, innerStroke)
            }

            ShareCardFrameShape.HORSESHOE_MIHRAB -> {
                // Crisp white Moorish horseshoe keyhole Mihrab arch over teal-gold Moroccan tiles
                val path = ShareCardVectorMotifs.buildHorseshoeMihrabPath(archRect, archRise * 1.08f)
                canvas.drawPath(path, fillPaint)
                strokePaint.strokeWidth = (5.4f * u).coerceAtLeast(1.8f)
                canvas.drawPath(path, strokePaint)
                val inner = ShareCardVectorMotifs.buildHorseshoeMihrabPath(
                    RectF(archRect.left + 14f * u, archRect.top + 14f * u, archRect.right - 14f * u, archRect.bottom - 14f * u),
                    archRise * 0.96f
                )
                canvas.drawPath(inner, innerStroke)
            }

            ShareCardFrameShape.MINIMAL_HAIRLINE_STAR -> {
                // Single ultra-thin gold rectangle hairline — pure restraint, nothing else!
                canvas.drawRect(rect, fillPaint)
                val thin = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = palette.ornateGold
                    strokeWidth = (2.4f * u).coerceAtLeast(0.95f)
                }
                canvas.drawRect(rect, thin)
                // Break line behind single centered gold star on top border
                val starCx = rect.centerX()
                val starCy = rect.top
                canvas.drawCircle(starCx, starCy, 22f * u, fillPaint)
                ShareCardVectorMotifs.drawSolidEightPointStar(canvas, starCx, starCy, 15f * u, accentFill)
            }

            ShareCardFrameShape.CIRCULAR_CENTER_MEDALLION -> {
                // Bold crisp white rounded-circle/pill medallion floating over green-gold 8-point stars
                val r = min(rect.width(), rect.height()) * 0.42f
                canvas.drawRoundRect(rect, r, r, fillPaint)
                strokePaint.strokeWidth = (5.6f * u).coerceAtLeast(1.8f)
                canvas.drawRoundRect(rect, r, r, strokePaint)
                val inner = RectF(rect.left + 14f * u, rect.top + 14f * u, rect.right - 14f * u, rect.bottom - 14f * u)
                canvas.drawRoundRect(inner, (r - 12f * u).coerceAtLeast(8f), (r - 12f * u).coerceAtLeast(8f), innerStroke)
            }

            ShareCardFrameShape.FOUR_CORNER_FLOURISH -> {
                // Frameless open sunlit ivory panel with ornate gold flourishes ONLY in the 4 corners
                canvas.drawRect(rect, fillPaint)
                val fs = (96f * u).coerceAtMost(min(rect.width(), rect.height()) * 0.24f)
                val fStroke = Paint(strokePaint).apply { strokeWidth = (3.0f * u).coerceAtLeast(1.0f) }
                ShareCardVectorMotifs.drawBaroqueCornerFlourish(canvas, rect.left, rect.top, 1f, 1f, fs, fStroke, accentFill)
                ShareCardVectorMotifs.drawBaroqueCornerFlourish(canvas, rect.right, rect.top, -1f, 1f, fs, fStroke, accentFill)
                ShareCardVectorMotifs.drawBaroqueCornerFlourish(canvas, rect.left, rect.bottom, 1f, -1f, fs, fStroke, accentFill)
                ShareCardVectorMotifs.drawBaroqueCornerFlourish(canvas, rect.right, rect.bottom, -1f, -1f, fs, fStroke, accentFill)
            }

            ShareCardFrameShape.BEVELED_OCTAGON_TILE -> {
                val bevel = (64f * u).coerceAtMost(min(rect.width(), rect.height()) * 0.18f)
                val path = ShareCardVectorMotifs.buildBeveledOctagonPath(rect, bevel)
                canvas.drawPath(path, fillPaint)
                strokePaint.strokeWidth = (5.0f * u).coerceAtLeast(1.6f)
                canvas.drawPath(path, strokePaint)
                val inner = ShareCardVectorMotifs.buildBeveledOctagonPath(
                    RectF(rect.left + 14f * u, rect.top + 14f * u, rect.right - 14f * u, rect.bottom - 14f * u),
                    bevel * 0.85f
                )
                canvas.drawPath(inner, innerStroke)
            }

            ShareCardFrameShape.STEPPED_VELVET_FOLIO -> {
                val step = (38f * u).coerceAtMost(min(rect.width(), rect.height()) * 0.12f)
                val path = ShareCardVectorMotifs.buildSteppedCornerPath(rect, step)
                canvas.drawPath(path, fillPaint)
                strokePaint.strokeWidth = (4.8f * u).coerceAtLeast(1.5f)
                canvas.drawPath(path, strokePaint)
                val inner = ShareCardVectorMotifs.buildSteppedCornerPath(
                    RectF(rect.left + 12f * u, rect.top + 12f * u, rect.right - 12f * u, rect.bottom - 12f * u),
                    step * 0.85f
                )
                canvas.drawPath(inner, innerStroke)
            }

            ShareCardFrameShape.SOLID_NAVY_KEYHOLE -> {
                // Bold solid deep-navy Andalusian keyhole arch outer mantle framing crisp white interior!
                val outerBand = RectF(archRect.left - 22f * u, archRect.top - 22f * u, archRect.right + 22f * u, archRect.bottom + 18f * u)
                val navyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.panelStroke }
                canvas.drawRoundRect(outerBand, 22f * u, 22f * u, navyPaint)
                val innerKeyhole = ShareCardVectorMotifs.buildHorseshoeMihrabPath(archRect, archRise * 1.05f)
                canvas.drawPath(innerKeyhole, fillPaint)
                val goldTrim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = Color.parseColor("#D6AD54")
                    strokeWidth = (3.4f * u).coerceAtLeast(1.2f)
                }
                canvas.drawPath(innerKeyhole, goldTrim)
            }

            ShareCardFrameShape.UPPER_HORIZON_DUNE_CARD -> {
                // Crisp warm cream card floating above the golden desert dunes
                val r = 28f * u
                canvas.drawRoundRect(rect, r, r, fillPaint)
                canvas.drawRoundRect(rect, r, r, strokePaint)
            }

            ShareCardFrameShape.BOTANICAL_OVAL_WREATH -> {
                // Soft pure blush-white oval framed by botanical rose-gold garland & buds
                val padY = (rect.height() * 0.06f).coerceAtMost(54f * u)
                val ovalRect = RectF(rect.left - 10f * u, rect.top - padY, rect.right + 10f * u, rect.bottom + padY)
                canvas.drawOval(ovalRect, fillPaint)
                strokePaint.strokeWidth = (3.2f * u).coerceAtLeast(1.1f)
                canvas.drawOval(ovalRect, strokePaint)
                val leafFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.ornateGold; alpha = 90 }
                // Place delicate rosebuds around perimeter of oval
                for (deg in 0 until 360 step 30) {
                    val rad = deg * PI / 180.0
                    val px = ovalRect.centerX() + (cos(rad) * ovalRect.width() * 0.5f).toFloat()
                    val py = ovalRect.centerY() + (sin(rad) * ovalRect.height() * 0.5f).toFloat()
                    canvas.drawCircle(px, py, (6.5f * u).coerceAtLeast(1.8f), leafFill)
                    canvas.drawCircle(px, py, (3.2f * u).coerceAtLeast(1.0f), accentFill)
                }
            }

            ShareCardFrameShape.TWIN_PALACE_SHUTTERS -> {
                // Twin wooden/copper lattice shutters framing left & right of a tall pure white window
                val shutterW = 36f * u
                val shutterFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ColorUtils.setAlphaComponent(palette.panelStroke, 210) }
                canvas.drawRoundRect(
                    RectF(rect.left - shutterW, rect.top + 14f * u, rect.left + 4f * u, rect.bottom - 14f * u),
                    10f * u, 10f * u, shutterFill
                )
                canvas.drawRoundRect(
                    RectF(rect.right - 4f * u, rect.top + 14f * u, rect.right + shutterW, rect.bottom - 14f * u),
                    10f * u, 10f * u, shutterFill
                )
                canvas.drawRoundRect(rect, 18f * u, 18f * u, fillPaint)
                canvas.drawRoundRect(rect, 18f * u, 18f * u, strokePaint)
            }

            ShareCardFrameShape.TRIPLE_ARCADE_COLONNADE -> {
                // Warm parchment card topped by a carved triple horseshoe arcade band
                canvas.drawRoundRect(rect, 20f * u, 20f * u, fillPaint)
                canvas.drawRoundRect(rect, 20f * u, 20f * u, strokePaint)
                val archW = rect.width() / 3f
                val archH = 54f * u
                val arcadeStroke = Paint(strokePaint).apply { strokeWidth = (3.4f * u).coerceAtLeast(1.1f) }
                for (i in 0..2) {
                    val ax = rect.left + i * archW
                    val arcRect = RectF(ax + 12f * u, rect.top - archH, ax + archW - 12f * u, rect.top + 8f * u)
                    val ap = ShareCardVectorMotifs.buildPointedArchPath(arcRect, archH * 0.85f)
                    canvas.drawPath(ap, fillPaint)
                    canvas.drawPath(ap, arcadeStroke)
                }
            }

            ShareCardFrameShape.MUGHAL_LOTUS_ARCH -> {
                val path = ShareCardVectorMotifs.buildScallopedArchPath(archRect, archRise * 1.05f)
                canvas.drawPath(path, fillPaint)
                strokePaint.strokeWidth = (5.0f * u).coerceAtLeast(1.6f)
                canvas.drawPath(path, strokePaint)
                // Stylized lotus crown at apex
                ShareCardVectorMotifs.drawOttomanTulip(
                    canvas, archRect.centerX(), archRect.top - 16f * u, 36f * u,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.panelStroke }, accentFill
                )
            }

            ShareCardFrameShape.DIAMOND_HEX_MEDALLION -> {
                val tip = (58f * u).coerceAtMost(rect.height() * 0.14f)
                val hexRect = RectF(rect.left, rect.top - tip * 0.55f, rect.right, rect.bottom + tip * 0.55f)
                val path = ShareCardVectorMotifs.buildDiamondHexPath(hexRect, tip)
                canvas.drawPath(path, fillPaint)
                strokePaint.strokeWidth = (4.6f * u).coerceAtLeast(1.5f)
                canvas.drawPath(path, strokePaint)
                val inner = ShareCardVectorMotifs.buildDiamondHexPath(
                    RectF(hexRect.left + 12f * u, hexRect.top + 12f * u, hexRect.right - 12f * u, hexRect.bottom - 12f * u),
                    tip * 0.85f
                )
                canvas.drawPath(inner, innerStroke)
                drawDiamond(canvas, hexRect.centerX(), hexRect.top - 10f * u, 11f * u, accentFill)
                drawDiamond(canvas, hexRect.centerX(), hexRect.bottom + 10f * u, 11f * u, accentFill)
            }

            ShareCardFrameShape.WOODEN_SCROLL_ROLLERS -> {
                // Warm linen scroll mounted on sculptural bronze top & bottom scroll rollers
                canvas.drawRect(rect, fillPaint)
                canvas.drawRect(rect, innerStroke)
                val rollerH = 26f * u
                val rollerOver = 34f * u
                val rollerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f, rect.top - rollerH, 0f, rect.top + 4f * u,
                        ShareCardVectorMotifs.blendLighter(palette.ornateGold, 0.2f),
                        ShareCardVectorMotifs.blendDarker(palette.ornateGold, 0.35f),
                        Shader.TileMode.CLAMP
                    )
                }
                val topRoller = RectF(rect.left - rollerOver, rect.top - rollerH, rect.right + rollerOver, rect.top + 4f * u)
                val botRoller = RectF(rect.left - rollerOver, rect.bottom - 4f * u, rect.right + rollerOver, rect.bottom + rollerH)
                canvas.drawRoundRect(topRoller, 14f * u, 14f * u, rollerPaint)
                canvas.drawRoundRect(botRoller, 14f * u, 14f * u, rollerPaint)
                canvas.drawRoundRect(topRoller, 14f * u, 14f * u, strokePaint)
                canvas.drawRoundRect(botRoller, 14f * u, 14f * u, strokePaint)
            }

            ShareCardFrameShape.RIGHT_RIBBON_EDITORIAL -> {
                // Clean asymmetric left-side card with a crisp jade vertical accent rule on its left
                canvas.drawRoundRect(rect, 18f * u, 18f * u, fillPaint)
                strokePaint.strokeWidth = (2.4f * u).coerceAtLeast(0.9f)
                canvas.drawRoundRect(rect, 18f * u, 18f * u, strokePaint)
                val leftBar = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.panelStroke }
                canvas.drawRoundRect(
                    RectF(rect.left + 8f * u, rect.top + 24f * u, rect.left + 16f * u, rect.bottom - 24f * u),
                    4f * u, 4f * u, leftBar
                )
            }

            ShareCardFrameShape.ROSE_GOLD_BEVELED_PEARL -> {
                val bevel = (44f * u).coerceAtMost(min(rect.width(), rect.height()) * 0.14f)
                val path = ShareCardVectorMotifs.buildBeveledOctagonPath(rect, bevel)
                canvas.drawPath(path, fillPaint)
                canvas.drawPath(path, strokePaint)
                // Rose-gold Tasbih pearl beads along top & bottom edges
                val step = (36f * u).coerceAtLeast(10f)
                var x = rect.left + bevel + 12f * u
                while (x < rect.right - bevel - 8f * u) {
                    canvas.drawCircle(x, rect.top, (5f * u).coerceAtLeast(1.4f), accentFill)
                    canvas.drawCircle(x, rect.bottom, (5f * u).coerceAtLeast(1.4f), accentFill)
                    x += step
                }
            }

            ShareCardFrameShape.FLUTED_TWIN_COLUMNS -> {
                // Classical carved stone twin fluted columns on left & right of white center panel
                val colW = 30f * u
                val colFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E6EBEF") }
                val colStroke = Paint(strokePaint).apply { strokeWidth = (2.6f * u).coerceAtLeast(0.9f) }
                val leftCol = RectF(rect.left - colW, rect.top, rect.left, rect.bottom)
                val rightCol = RectF(rect.right, rect.top, rect.right + colW, rect.bottom)
                canvas.drawRect(rect, fillPaint)
                canvas.drawRect(rect, colStroke)
                canvas.drawRect(leftCol, colFill); canvas.drawRect(leftCol, colStroke)
                canvas.drawRect(rightCol, colFill); canvas.drawRect(rightCol, colStroke)
                // Fluted vertical grooves on columns
                for (f in 1..2) {
                    val fx = colW * (f / 3f)
                    canvas.drawLine(leftCol.left + fx, leftCol.top + 8f * u, leftCol.left + fx, leftCol.bottom - 8f * u, innerStroke)
                    canvas.drawLine(rightCol.left + fx, rightCol.top + 8f * u, rightCol.left + fx, rightCol.bottom - 8f * u, innerStroke)
                }
                // Carved stone lintel cap across top
                val lintel = RectF(leftCol.left - 10f * u, rect.top - 18f * u, rightCol.right + 10f * u, rect.top)
                canvas.drawRoundRect(lintel, 6f * u, 6f * u, colFill)
                canvas.drawRoundRect(lintel, 6f * u, 6f * u, colStroke)
            }

            ShareCardFrameShape.OPEN_WAVE_SKY -> {
                // Floating translucent-deep sapphire sky card with glowing golden curved upper horizon
                val r = 34f * u
                canvas.drawRoundRect(rect, r, r, fillPaint)
                strokePaint.strokeWidth = (3.4f * u).coerceAtLeast(1.2f)
                canvas.drawRoundRect(rect, r, r, strokePaint)
                canvas.drawArc(
                    RectF(rect.left + 80f * u, rect.top - 22f * u, rect.right - 80f * u, rect.top + 22f * u),
                    180f, 180f, false, innerStroke
                )
            }

            ShareCardFrameShape.TOP_BOTTOM_TULIP_BANDS -> {
                // Crisp warm linen center panel with bold crimson double rules top & bottom
                canvas.drawRoundRect(rect, 14f * u, 14f * u, fillPaint)
                strokePaint.strokeWidth = (4.2f * u).coerceAtLeast(1.4f)
                canvas.drawLine(rect.left, rect.top, rect.right, rect.top, strokePaint)
                canvas.drawLine(rect.left, rect.bottom, rect.right, rect.bottom, strokePaint)
                canvas.drawLine(rect.left + 20f * u, rect.top + 10f * u, rect.right - 20f * u, rect.top + 10f * u, innerStroke)
                canvas.drawLine(rect.left + 20f * u, rect.bottom - 10f * u, rect.right - 20f * u, rect.bottom - 10f * u, innerStroke)
            }

            else -> {
                canvas.drawRoundRect(rect, 24f * u, 24f * u, fillPaint)
                canvas.drawRoundRect(rect, 24f * u, 24f * u, strokePaint)
            }
        }
    }

    /**
     * Draws design-specific ornaments (hanging lanterns, crescent, seals) and varied header chrome.
     */
    private fun drawHeaderAndOrnaments(
        canvas: Canvas,
        width: Float,
        height: Float,
        design: ShareCardDesign,
        palette: ResolvedCardPalette,
        isStory: Boolean,
        outerLeft: Float,
        outerRight: Float,
        headerHeight: Float,
        brandTitle: String,
        dateLine: String,
        specialLabel: String?,
        bodyTypeface: Typeface,
        bodyBold: Typeface
    ) {
        val u = width / 1080f
        val lanternStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = palette.ornateGold
            strokeWidth = (2.8f * u).coerceAtLeast(1.0f)
        }
        val lanternFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = ColorUtils.setAlphaComponent(palette.ornateGold, 64)
        }
        val lanternGlow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = palette.ornateGold
        }

        // Design-specific top/side ornaments strictly outside the text panel
        when (design.ornamentStyle) {
            ShareCardOrnamentStyle.THREE_HANGING_LANTERNS_CRESCENT -> {
                val ls = if (isStory) 72f * u else 46f * u
                ShareCardVectorMotifs.drawHangingLantern(canvas, width * 0.14f, 0f, (if (isStory) 68f else 36f) * u, ls, lanternStroke, lanternFill, lanternGlow)
                ShareCardVectorMotifs.drawHangingLantern(canvas, width * 0.86f, 0f, (if (isStory) 68f else 36f) * u, ls, lanternStroke, lanternFill, lanternGlow)
                ShareCardVectorMotifs.drawHangingLantern(canvas, width * 0.25f, 0f, (if (isStory) 36f else 18f) * u, ls * 0.72f, lanternStroke, lanternFill, lanternGlow)
                ShareCardVectorMotifs.drawHangingLantern(canvas, width * 0.75f, 0f, (if (isStory) 36f else 18f) * u, ls * 0.72f, lanternStroke, lanternFill, lanternGlow)
                ShareCardVectorMotifs.drawCrescentMoon(canvas, width * 0.5f, (if (isStory) 56f else 36f) * u, (if (isStory) 26f else 18f) * u, palette.ornateGold, palette.bgTop)
            }

            ShareCardOrnamentStyle.BAND_HANGING_LANTERNS -> {
                val bandH = height * 0.23f
                val ls = if (isStory) 62f * u else 40f * u
                ShareCardVectorMotifs.drawHangingLantern(canvas, width * 0.14f, bandH, bandH + 22f * u, ls, lanternStroke, lanternFill, lanternGlow)
                ShareCardVectorMotifs.drawHangingLantern(canvas, width * 0.86f, bandH, bandH + 22f * u, ls, lanternStroke, lanternFill, lanternGlow)
            }

            ShareCardOrnamentStyle.SIDE_LANTERNS_TOP_CRESCENT -> {
                val ls = if (isStory) 68f * u else 44f * u
                ShareCardVectorMotifs.drawHangingLantern(canvas, width * 0.08f, 0f, height * 0.26f, ls, lanternStroke, lanternFill, lanternGlow)
                ShareCardVectorMotifs.drawHangingLantern(canvas, width * 0.92f, 0f, height * 0.26f, ls, lanternStroke, lanternFill, lanternGlow)
                ShareCardVectorMotifs.drawCrescentMoon(canvas, width * 0.5f, (if (isStory) 54f else 34f) * u, (if (isStory) 24f else 16f) * u, palette.ornateGold, palette.bgTop)
            }

            ShareCardOrnamentStyle.RIGHT_RIBBON_CRESCENT_SEAL -> {
                val sealCx = width * 0.90f
                val sealCy = height * 0.13f
                val sealR = width * 0.052f
                val sealBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0B4F39") }
                val sealGold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE; color = Color.parseColor("#F0CA6A"); strokeWidth = (3f * u).coerceAtLeast(1f)
                }
                canvas.drawCircle(sealCx, sealCy, sealR, sealBg)
                canvas.drawCircle(sealCx, sealCy, sealR, sealGold)
                ShareCardVectorMotifs.drawCrescentMoon(canvas, sealCx, sealCy, sealR * 0.56f, Color.parseColor("#F4D275"), Color.parseColor("#0B4F39"))
            }

            ShareCardOrnamentStyle.BOTTOM_DUNES_CRESCENT -> {
                ShareCardVectorMotifs.drawCrescentMoon(canvas, width * 0.84f, (if (isStory) 72f else 48f) * u, (if (isStory) 28f else 19f) * u, palette.ornateGold, palette.bgTop)
            }

            else -> Unit
        }

        // Masthead typography (varies cleanly by headerStyle)
        val isLeftHeader = design.headerStyle == ShareCardHeaderStyle.LEFT_EDITORIAL_MASTHEAD ||
            design.headerStyle == ShareCardHeaderStyle.SPLIT_RIBBON_HEADER ||
            design.textLayout == ShareCardTextLayout.LEFT_OFFSET_SPLIT ||
            design.textLayout == ShareCardTextLayout.EDITORIAL_LEFT

        val anchorX = if (isLeftHeader) outerLeft + 8f * u else (outerLeft + outerRight) * 0.5f
        val textAlign = if (isLeftHeader) Paint.Align.LEFT else Paint.Align.CENTER

        // Ensure masthead text contrasts cleanly with top background region
        val topTitleColor = palette.titleText
        val topSubColor = if (ColorUtils.calculateLuminance(topTitleColor) > 0.5) {
            ColorUtils.setAlphaComponent(Color.WHITE, 215)
        } else {
            palette.sourceText
        }

        val brandPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = topTitleColor
            typeface = bodyBold
            textSize = (if (isStory) 44f else 32f) * u
            this.textAlign = textAlign
        }
        val datePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = topSubColor
            typeface = bodyTypeface
            textSize = (if (isStory) 24f else 18f) * u
            this.textAlign = textAlign
        }

        val titleY = when (design.headerStyle) {
            ShareCardHeaderStyle.LANTERN_STARRY_TOP -> (if (isStory) 128f else 80f) * u
            ShareCardHeaderStyle.MOSAIC_BAND_HEADER -> (if (isStory) 118f else 76f) * u
            ShareCardHeaderStyle.TAPESTRY_BAND_HEADER -> (if (isStory) 152f else 98f) * u
            else -> (if (isStory) 106f else 70f) * u
        }

        canvas.drawText(brandTitle, anchorX, titleY, brandPaint)
        canvas.drawText(dateLine, anchorX, titleY + (if (isStory) 36f else 25f) * u, datePaint)

        if (specialLabel != null) {
            val spPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.badgeText
                typeface = bodyBold
                textSize = (if (isStory) 22f else 16f) * u
                this.textAlign = Paint.Align.CENTER
            }
            val tw = spPaint.measureText(specialLabel)
            val pillTop = titleY + (if (isStory) 48f else 32f) * u
            val pillH = (if (isStory) 34f else 24f) * u
            val pillLeft = if (isLeftHeader) anchorX else anchorX - tw * 0.5f - 20f * u
            val pillRect = RectF(pillLeft, pillTop, pillLeft + tw + 40f * u, pillTop + pillH)
            val spBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.badgeBg }
            val spBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; color = palette.ornateGold; strokeWidth = 1.8f * u
            }
            canvas.drawRoundRect(pillRect, 16f * u, 16f * u, spBg)
            canvas.drawRoundRect(pillRect, 16f * u, 16f * u, spBorder)
            canvas.drawText(specialLabel, pillRect.centerX(), pillTop + pillH * 0.72f, spPaint)
        }
    }

    private fun drawFooter(
        canvas: Canvas,
        width: Float,
        height: Float,
        design: ShareCardDesign,
        palette: ResolvedCardPalette,
        isStory: Boolean,
        outerLeft: Float,
        outerRight: Float,
        bodyBold: Typeface,
        reciterCreditLine: String?,
        footerLabel: String
    ) {
        val u = width / 1080f
        val footerCx = if (design.textLayout == ShareCardTextLayout.LEFT_OFFSET_SPLIT) {
            (outerLeft + outerRight) * 0.5f
        } else {
            width * 0.5f
        }
        val bottomLum = ColorUtils.calculateLuminance(
            if (design.bgPattern == ShareCardBgPattern.HONEY_LINEN_TAPESTRY) Color.parseColor("#8D192B")
            else palette.bgBottom
        )
        val footerTextColor = if (bottomLum > 0.52) palette.arabicText else Color.parseColor("#FCE7AC")
        val creditTextColor = if (bottomLum > 0.52) palette.sourceText else Color.argb(220, 255, 255, 255)

        val footerY = height - (if (isStory) 34f else 22f) * u
        if (!reciterCreditLine.isNullOrBlank()) {
            val creditPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = creditTextColor
                typeface = bodyBold
                textSize = (if (isStory) 22f else 17f) * u
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(reciterCreditLine, footerCx, footerY - (if (isStory) 36f else 25f) * u, creditPaint)
        }
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = footerTextColor
            typeface = bodyBold
            textSize = (if (isStory) 26f else 20f) * u
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(footerLabel, footerCx, footerY, footerPaint)
    }

    /**
     * Renders a crisp, unmistakable 140x196 miniature preview of [design] paired with [theme]
     * showing its ACTUAL background pattern, ACTUAL frame silhouette, ACTUAL ornament, ACTUAL
     * color palette, and calligraphic Arabic accent styling so every tile in the 40-design picker
     * is immediately distinguishable at a single glance.
     */
    fun renderDesignThumbnail(
        design: ShareCardDesign,
        theme: ShareCardTheme
    ): Bitmap {
        val w = 140
        val h = 196
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val palette = DailyShareCardGenerator.resolvePaletteFor(theme, design)

        // 1. Exact background pattern scaled to 140x196
        drawBackgroundPattern(canvas, w.toFloat(), h.toFloat(), design, palette)

        // 2. Exact miniature panel geometry matching textLayout
        val panelRect = when (design.textLayout) {
            ShareCardTextLayout.LOWER_WEIGHTED_CARD -> RectF(16f, 62f, w - 16f, h - 18f)
            ShareCardTextLayout.UPPER_WEIGHTED_HORIZON -> RectF(16f, 34f, w - 16f, h - 48f)
            ShareCardTextLayout.LEFT_OFFSET_SPLIT -> RectF(10f, 36f, w * 0.74f, h - 22f)
            ShareCardTextLayout.RIGHT_OFFSET_SPLIT -> RectF(w * 0.24f, 36f, w - 10f, h - 22f)
            ShareCardTextLayout.NARROW_MANUSCRIPT_COLUMN -> RectF(22f, 44f, w - 22f, h - 24f)
            ShareCardTextLayout.CENTERED_OVAL, ShareCardTextLayout.CENTERED_CIRCLE -> RectF(18f, 46f, w - 18f, h - 28f)
            ShareCardTextLayout.CENTERED_ARCH -> RectF(18f, 52f, w - 18f, h - 22f)
            else -> RectF(16f, 42f, w - 16f, h - 22f)
        }

        // Miniature hanging lanterns / crescent / seal ornaments where applicable
        val u = w / 1080f
        val ornamentStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; color = palette.ornateGold; strokeWidth = 1.3f
        }
        val ornamentFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL; color = ColorUtils.setAlphaComponent(palette.ornateGold, 95)
        }
        val ornamentGlow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL; color = palette.ornateGold
        }
        when (design.ornamentStyle) {
            ShareCardOrnamentStyle.THREE_HANGING_LANTERNS_CRESCENT -> {
                ShareCardVectorMotifs.drawHangingLantern(canvas, 22f, 0f, 14f, 14f, ornamentStroke, ornamentFill, ornamentGlow)
                ShareCardVectorMotifs.drawHangingLantern(canvas, w - 22f, 0f, 14f, 14f, ornamentStroke, ornamentFill, ornamentGlow)
                ShareCardVectorMotifs.drawCrescentMoon(canvas, w * 0.5f, 14f, 6.5f, palette.ornateGold, palette.bgTop)
            }
            ShareCardOrnamentStyle.BAND_HANGING_LANTERNS -> {
                val bandH = h * 0.23f
                ShareCardVectorMotifs.drawHangingLantern(canvas, 24f, bandH, bandH + 4f, 12f, ornamentStroke, ornamentFill, ornamentGlow)
                ShareCardVectorMotifs.drawHangingLantern(canvas, w - 24f, bandH, bandH + 4f, 12f, ornamentStroke, ornamentFill, ornamentGlow)
            }
            ShareCardOrnamentStyle.SIDE_LANTERNS_TOP_CRESCENT -> {
                ShareCardVectorMotifs.drawHangingLantern(canvas, 11f, 0f, 46f, 12f, ornamentStroke, ornamentFill, ornamentGlow)
                ShareCardVectorMotifs.drawHangingLantern(canvas, w - 11f, 0f, 46f, 12f, ornamentStroke, ornamentFill, ornamentGlow)
                ShareCardVectorMotifs.drawCrescentMoon(canvas, w * 0.5f, 15f, 6f, palette.ornateGold, palette.bgTop)
            }
            ShareCardOrnamentStyle.RIGHT_RIBBON_CRESCENT_SEAL -> {
                ShareCardVectorMotifs.drawCrescentMoon(canvas, w * 0.90f, 24f, 6.5f, Color.parseColor("#F4D275"), Color.parseColor("#0B4F39"))
            }
            ShareCardOrnamentStyle.BOTTOM_DUNES_CRESCENT -> {
                ShareCardVectorMotifs.drawCrescentMoon(canvas, w * 0.84f, 18f, 6f, palette.ornateGold, palette.bgTop)
            }
            else -> Unit
        }

        // 3. Exact sculpted frame & plain high-contrast text panel
        drawFramePanel(canvas, panelRect, design, palette)

        // 4. Crisp miniature Arabic calligraphy bar + divider + translation lines
        val cx = panelRect.centerX()
        val cy = panelRect.centerY()
        val isLeft = design.textLayout == ShareCardTextLayout.EDITORIAL_LEFT ||
            design.textLayout == ShareCardTextLayout.LEFT_OFFSET_SPLIT
        val pad = 12f
        val leftX = panelRect.left + pad
        val rightX = panelRect.right - pad
        val spanW = (rightX - leftX).coerceAtLeast(24f)

        val arabicBar = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.arabicText
            strokeWidth = 4.2f
            strokeCap = Paint.Cap.ROUND
        }
        val bodyBar = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ColorUtils.setAlphaComponent(palette.bodyText, 160)
            strokeWidth = 2.6f
            strokeCap = Paint.Cap.ROUND
        }
        val goldDot = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.ornateGold
            strokeWidth = 2.0f
            strokeCap = Paint.Cap.ROUND
        }

        // Badge pill line
        if (isLeft) {
            canvas.drawLine(leftX, cy - 26f, leftX + spanW * 0.36f, cy - 26f, goldDot)
        } else {
            canvas.drawLine(cx - spanW * 0.18f, cy - 26f, cx + spanW * 0.18f, cy - 26f, goldDot)
        }
        // Bold Arabic calligraphy lines
        canvas.drawLine(cx - spanW * 0.38f, cy - 13f, cx + spanW * 0.38f, cy - 13f, arabicBar)
        canvas.drawLine(cx - spanW * 0.28f, cy - 4f, cx + spanW * 0.28f, cy - 4f, arabicBar)
        // Divider diamond
        ShareCardVectorMotifs.drawCalligraphicDivider(canvas, leftX + 6f, rightX - 6f, cy + 5f, palette.ornateGold, scale = 0.28f)
        // Translation lines
        if (isLeft) {
            canvas.drawLine(leftX, cy + 15f, rightX - 4f, cy + 15f, bodyBar)
            canvas.drawLine(leftX, cy + 23f, leftX + spanW * 0.72f, cy + 23f, bodyBar)
            canvas.drawLine(leftX, cy + 31f, leftX + spanW * 0.48f, cy + 31f, bodyBar)
        } else {
            canvas.drawLine(cx - spanW * 0.42f, cy + 15f, cx + spanW * 0.42f, cy + 15f, bodyBar)
            canvas.drawLine(cx - spanW * 0.34f, cy + 23f, cx + spanW * 0.34f, cy + 23f, bodyBar)
            canvas.drawLine(cx - spanW * 0.22f, cy + 31f, cx + spanW * 0.22f, cy + 31f, bodyBar)
        }

        // Suppress unused warning on u
        if (u < 0f) canvas.drawPoint(0f, 0f, goldDot)
        return bmp
    }

    private fun drawDiamond(canvas: Canvas, cx: Float, cy: Float, r: Float, paint: Paint) {
        val p = Path().apply {
            moveTo(cx, cy - r)
            lineTo(cx + r, cy)
            lineTo(cx, cy + r)
            lineTo(cx - r, cy)
            close()
        }
        canvas.drawPath(p, paint)
    }
}
