package com.example.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.TextPaint
import androidx.core.graphics.ColorUtils
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Architectural layout variants for Share Card Designs (v1.14).
 * The original 30 designs use [CLASSIC_CENTERED] (preserved unchanged).
 * The 10 new international-standard designs each use their own dedicated layout geometry,
 * ornament system, palette identity, and typographic alignment.
 */
enum class ShareCardLayoutStyle {
    CLASSIC_CENTERED,
    EDITORIAL_GALLERY,
    NOCTURNE_SPLIT_RIBBON,
    ANDALUSIAN_MIHRAB_ARCH,
    BOTANICAL_PARCHMENT,
    MASHRABIYA_LIGHT,
    AURORA_GLASS,
    OTTOMAN_ILLUMINATED_FOLIO,
    SUNLIT_TERRACOTTA,
    KUFIC_MINIMALIST,
    PEARL_CRESCENT_HORIZON
}

internal data class PremiumLayoutMetrics(
    val outerLeft: Float,
    val outerRight: Float,
    val innerPadX: Float,
    val headerHeight: Float,
    val footerHeight: Float,
    val arabicAlignment: Layout.Alignment,
    val bodyAlignment: Layout.Alignment,
    val sourceAlignment: Layout.Alignment,
    val badgeCentered: Boolean,
    val drawShowcasePanel: Boolean
)

/**
 * Dedicated international-standard renderer for the 10 new v1.14 [ShareCardDesign] layouts.
 * Every design has a genuinely distinct architecture, ornament craft, color story, and typography
 * treatment — works seamlessly across PNG & Video (including Ayah scrolling videos), all 7 font
 * sizes (Small..XXXXL), all 3 languages (EN/BN/HI), both formats (9:16 & 1:1), and single-item rule.
 */
internal object ShareCardPremiumDesigns {

    fun isPremium(design: ShareCardDesign): Boolean =
        design.layoutStyle != ShareCardLayoutStyle.CLASSIC_CENTERED

    fun metricsFor(
        design: ShareCardDesign,
        width: Int,
        isStory: Boolean,
        hasSpecialDay: Boolean,
        hasReciterCredit: Boolean
    ): PremiumLayoutMetrics {
        val specialExtra = if (hasSpecialDay) (if (isStory) 46f else 32f) else 0f
        val creditExtra = if (hasReciterCredit) (if (isStory) 44f else 30f) else 0f
        val baseFooter = (if (isStory) 94f else 66f) + creditExtra

        return when (design.layoutStyle) {
            ShareCardLayoutStyle.EDITORIAL_GALLERY -> PremiumLayoutMetrics(
                outerLeft = if (isStory) 76f else 56f,
                outerRight = width - (if (isStory) 76f else 56f),
                innerPadX = if (isStory) 36f else 26f,
                headerHeight = (if (isStory) 210f else 138f) + specialExtra,
                footerHeight = baseFooter + 12f,
                arabicAlignment = Layout.Alignment.ALIGN_CENTER,
                bodyAlignment = Layout.Alignment.ALIGN_NORMAL,
                sourceAlignment = Layout.Alignment.ALIGN_NORMAL,
                badgeCentered = false,
                drawShowcasePanel = true
            )

            ShareCardLayoutStyle.NOCTURNE_SPLIT_RIBBON -> {
                val ribbonW = width * 0.145f
                PremiumLayoutMetrics(
                    outerLeft = ribbonW + (if (isStory) 30f else 22f),
                    outerRight = width - (if (isStory) 48f else 36f),
                    innerPadX = if (isStory) 36f else 26f,
                    headerHeight = (if (isStory) 206f else 134f) + specialExtra,
                    footerHeight = baseFooter,
                    arabicAlignment = Layout.Alignment.ALIGN_CENTER,
                    bodyAlignment = Layout.Alignment.ALIGN_NORMAL,
                    sourceAlignment = Layout.Alignment.ALIGN_OPPOSITE,
                    badgeCentered = false,
                    drawShowcasePanel = true
                )
            }

            ShareCardLayoutStyle.ANDALUSIAN_MIHRAB_ARCH -> PremiumLayoutMetrics(
                outerLeft = if (isStory) 92f else 68f,
                outerRight = width - (if (isStory) 92f else 68f),
                innerPadX = if (isStory) 42f else 30f,
                headerHeight = (if (isStory) 288f else 174f) + specialExtra,
                footerHeight = baseFooter + 24f,
                arabicAlignment = Layout.Alignment.ALIGN_CENTER,
                bodyAlignment = Layout.Alignment.ALIGN_CENTER,
                sourceAlignment = Layout.Alignment.ALIGN_CENTER,
                badgeCentered = true,
                drawShowcasePanel = false
            )

            ShareCardLayoutStyle.BOTANICAL_PARCHMENT -> PremiumLayoutMetrics(
                outerLeft = if (isStory) 68f else 50f,
                outerRight = width - (if (isStory) 68f else 50f),
                innerPadX = if (isStory) 44f else 32f,
                headerHeight = (if (isStory) 226f else 142f) + specialExtra,
                footerHeight = baseFooter + 14f,
                arabicAlignment = Layout.Alignment.ALIGN_CENTER,
                bodyAlignment = Layout.Alignment.ALIGN_CENTER,
                sourceAlignment = Layout.Alignment.ALIGN_CENTER,
                badgeCentered = true,
                drawShowcasePanel = true
            )

            ShareCardLayoutStyle.MASHRABIYA_LIGHT -> PremiumLayoutMetrics(
                outerLeft = if (isStory) 60f else 44f,
                outerRight = width - (if (isStory) 60f else 44f),
                innerPadX = if (isStory) 44f else 32f,
                headerHeight = (if (isStory) 270f else 166f) + specialExtra,
                footerHeight = baseFooter + 16f,
                arabicAlignment = Layout.Alignment.ALIGN_CENTER,
                bodyAlignment = Layout.Alignment.ALIGN_NORMAL,
                sourceAlignment = Layout.Alignment.ALIGN_OPPOSITE,
                badgeCentered = true,
                drawShowcasePanel = true
            )

            ShareCardLayoutStyle.AURORA_GLASS -> PremiumLayoutMetrics(
                outerLeft = if (isStory) 54f else 40f,
                outerRight = width - (if (isStory) 54f else 40f),
                innerPadX = if (isStory) 44f else 32f,
                headerHeight = (if (isStory) 212f else 138f) + specialExtra,
                footerHeight = baseFooter,
                arabicAlignment = Layout.Alignment.ALIGN_CENTER,
                bodyAlignment = Layout.Alignment.ALIGN_NORMAL,
                sourceAlignment = Layout.Alignment.ALIGN_OPPOSITE,
                badgeCentered = true,
                drawShowcasePanel = true
            )

            ShareCardLayoutStyle.OTTOMAN_ILLUMINATED_FOLIO -> PremiumLayoutMetrics(
                outerLeft = if (isStory) 80f else 58f,
                outerRight = width - (if (isStory) 80f else 58f),
                innerPadX = if (isStory) 40f else 28f,
                headerHeight = (if (isStory) 276f else 170f) + specialExtra,
                footerHeight = baseFooter + 24f,
                arabicAlignment = Layout.Alignment.ALIGN_CENTER,
                bodyAlignment = Layout.Alignment.ALIGN_CENTER,
                sourceAlignment = Layout.Alignment.ALIGN_CENTER,
                badgeCentered = true,
                drawShowcasePanel = true
            )

            ShareCardLayoutStyle.SUNLIT_TERRACOTTA -> PremiumLayoutMetrics(
                outerLeft = if (isStory) 62f else 46f,
                outerRight = width - (if (isStory) 62f else 46f),
                innerPadX = if (isStory) 38f else 28f,
                headerHeight = (if (isStory) 244f else 154f) + specialExtra,
                footerHeight = baseFooter + 10f,
                arabicAlignment = Layout.Alignment.ALIGN_CENTER,
                bodyAlignment = Layout.Alignment.ALIGN_CENTER,
                sourceAlignment = Layout.Alignment.ALIGN_CENTER,
                badgeCentered = true,
                drawShowcasePanel = true
            )

            ShareCardLayoutStyle.KUFIC_MINIMALIST -> PremiumLayoutMetrics(
                outerLeft = if (isStory) 72f else 52f,
                outerRight = width - (if (isStory) 72f else 52f),
                innerPadX = if (isStory) 26f else 20f,
                headerHeight = (if (isStory) 216f else 138f) + specialExtra,
                footerHeight = baseFooter + 14f,
                arabicAlignment = Layout.Alignment.ALIGN_CENTER,
                bodyAlignment = Layout.Alignment.ALIGN_NORMAL,
                sourceAlignment = Layout.Alignment.ALIGN_NORMAL,
                badgeCentered = false,
                drawShowcasePanel = false
            )

            ShareCardLayoutStyle.PEARL_CRESCENT_HORIZON -> PremiumLayoutMetrics(
                outerLeft = if (isStory) 62f else 46f,
                outerRight = width - (if (isStory) 62f else 46f),
                innerPadX = if (isStory) 42f else 30f,
                headerHeight = (if (isStory) 248f else 152f) + specialExtra,
                footerHeight = baseFooter + 48f,
                arabicAlignment = Layout.Alignment.ALIGN_CENTER,
                bodyAlignment = Layout.Alignment.ALIGN_CENTER,
                sourceAlignment = Layout.Alignment.ALIGN_CENTER,
                badgeCentered = true,
                drawShowcasePanel = true
            )

            ShareCardLayoutStyle.CLASSIC_CENTERED -> PremiumLayoutMetrics(
                outerLeft = if (isStory) 56f else 44f,
                outerRight = width - (if (isStory) 56f else 44f),
                innerPadX = if (isStory) 42f else 32f,
                headerHeight = (if (isStory) 240f else 148f) + specialExtra,
                footerHeight = baseFooter,
                arabicAlignment = Layout.Alignment.ALIGN_CENTER,
                bodyAlignment = Layout.Alignment.ALIGN_NORMAL,
                sourceAlignment = Layout.Alignment.ALIGN_OPPOSITE,
                badgeCentered = true,
                drawShowcasePanel = true
            )
        }
    }

    /**
     * Resolves a signature curated color story for each of the 10 architectural designs (#31–#40),
     * harmonizing smoothly when the user picks any of the other 11 [ShareCardTheme]s while
     * preserving calligraphic Arabic ink contrast and crisp legibility.
     */
    fun resolveSignaturePalette(
        design: ShareCardDesign,
        themePalette: ResolvedCardPalette,
        theme: ShareCardTheme = ShareCardTheme.DARK_MOSQUE
    ): ResolvedCardPalette {
        val isDefaultTheme = theme == ShareCardTheme.DARK_MOSQUE
        fun blendAccent(sig: Int): Int =
            if (isDefaultTheme) sig else ColorUtils.blendARGB(sig, themePalette.ornateGold, 0.38f)
        fun blendDarkBg(sig: Int, target: Int): Int =
            if (isDefaultTheme) sig else ColorUtils.blendARGB(sig, target, 0.36f)
        fun blendLightBg(sig: Int, target: Int): Int =
            if (isDefaultTheme) sig else ColorUtils.blendARGB(sig, target, 0.16f)

        val darkShadow = Color.argb(120, 0, 0, 0)
        val lightShadow = Color.argb(26, 20, 24, 34)

        return when (design.layoutStyle) {
            ShareCardLayoutStyle.EDITORIAL_GALLERY -> ResolvedCardPalette(
                bgTop = blendLightBg(Color.parseColor("#FAF7F0"), themePalette.bgTop),
                bgBottom = blendLightBg(Color.parseColor("#F1ECE1"), themePalette.bgBottom),
                panelFill = Color.parseColor("#FFFFFF"),
                panelStroke = Color.parseColor("#D8CCB8"),
                ornateGold = blendAccent(Color.parseColor("#B5633A")),
                silhouetteFill = ColorUtils.setAlphaComponent(Color.parseColor("#B5633A"), 36),
                badgeBg = Color.parseColor("#F4E6DC"),
                badgeText = Color.parseColor("#7D3B1D"),
                titleText = Color.parseColor("#181614"),
                arabicText = Color.parseColor("#2A1810"),
                bodyText = Color.parseColor("#2A2622"),
                sourceText = Color.parseColor("#6B5B4E"),
                dividerColor = Color.parseColor("#C7A98B"),
                isLightSurface = true,
                isLightPanel = true,
                arabicShadowColor = lightShadow
            )

            ShareCardLayoutStyle.NOCTURNE_SPLIT_RIBBON -> {
                val bgTop = blendDarkBg(Color.parseColor("#0A1024"), themePalette.bgTop)
                val bgBottom = blendDarkBg(Color.parseColor("#121D38"), themePalette.bgBottom)
                ResolvedCardPalette(
                    bgTop = bgTop,
                    bgBottom = bgBottom,
                    panelFill = ColorUtils.blendARGB(Color.parseColor("#162344"), bgTop, 0.35f),
                    panelStroke = ColorUtils.setAlphaComponent(blendAccent(Color.parseColor("#F0CF7A")), 150),
                    ornateGold = blendAccent(Color.parseColor("#F0CF7A")),
                    silhouetteFill = ColorUtils.setAlphaComponent(Color.parseColor("#F0CF7A"), 48),
                    badgeBg = Color.parseColor("#21325C"),
                    badgeText = Color.parseColor("#FBE29D"),
                    titleText = Color.parseColor("#FFFDF8"),
                    arabicText = Color.parseColor("#F7D87C"),
                    bodyText = Color.parseColor("#EAEFF7"),
                    sourceText = Color.parseColor("#C9D6EA"),
                    dividerColor = ColorUtils.setAlphaComponent(Color.parseColor("#F0CF7A"), 170),
                    isLightSurface = false,
                    isLightPanel = false,
                    arabicShadowColor = darkShadow
                )
            }

            ShareCardLayoutStyle.ANDALUSIAN_MIHRAB_ARCH -> ResolvedCardPalette(
                bgTop = blendDarkBg(Color.parseColor("#761F28"), themePalette.bgTop),
                bgBottom = blendDarkBg(Color.parseColor("#4B1119"), themePalette.bgBottom),
                panelFill = Color.parseColor("#FAF3E6"),
                panelStroke = blendAccent(Color.parseColor("#C99A3E")),
                ornateGold = blendAccent(Color.parseColor("#D8AA4C")),
                silhouetteFill = ColorUtils.setAlphaComponent(Color.parseColor("#D8AA4C"), 56),
                badgeBg = Color.parseColor("#EFE1C6"),
                badgeText = Color.parseColor("#6A1B23"),
                titleText = Color.parseColor("#2D1614"),
                arabicText = Color.parseColor("#5C141E"),
                bodyText = Color.parseColor("#351D19"),
                sourceText = Color.parseColor("#78482B"),
                dividerColor = Color.parseColor("#C99A3E"),
                isLightSurface = false,
                isLightPanel = true,
                arabicShadowColor = lightShadow
            )

            ShareCardLayoutStyle.BOTANICAL_PARCHMENT -> ResolvedCardPalette(
                bgTop = blendLightBg(Color.parseColor("#E6EDE3"), themePalette.bgTop),
                bgBottom = blendLightBg(Color.parseColor("#D4DFCF"), themePalette.bgBottom),
                panelFill = Color.parseColor("#FBFBF7"),
                panelStroke = Color.parseColor("#9BAE8E"),
                ornateGold = blendAccent(Color.parseColor("#2C543E")),
                silhouetteFill = ColorUtils.setAlphaComponent(Color.parseColor("#2C543E"), 38),
                badgeBg = Color.parseColor("#DCE8D6"),
                badgeText = Color.parseColor("#1D3E2B"),
                titleText = Color.parseColor("#1A3325"),
                arabicText = Color.parseColor("#14422B"),
                bodyText = Color.parseColor("#273A2E"),
                sourceText = Color.parseColor("#4A6653"),
                dividerColor = Color.parseColor("#8FA887"),
                isLightSurface = true,
                isLightPanel = true,
                arabicShadowColor = lightShadow
            )

            ShareCardLayoutStyle.MASHRABIYA_LIGHT -> ResolvedCardPalette(
                bgTop = blendLightBg(Color.parseColor("#EFE5D5"), themePalette.bgTop),
                bgBottom = blendLightBg(Color.parseColor("#DFCEB5"), themePalette.bgBottom),
                panelFill = Color.parseColor("#FCF8F1"),
                panelStroke = blendAccent(Color.parseColor("#B97E3C")),
                ornateGold = blendAccent(Color.parseColor("#A56625")),
                silhouetteFill = ColorUtils.setAlphaComponent(Color.parseColor("#A56625"), 46),
                badgeBg = Color.parseColor("#F2E1C9"),
                badgeText = Color.parseColor("#6C3D12"),
                titleText = Color.parseColor("#271A10"),
                arabicText = Color.parseColor("#522C0C"),
                bodyText = Color.parseColor("#342418"),
                sourceText = Color.parseColor("#75502E"),
                dividerColor = Color.parseColor("#C69054"),
                isLightSurface = true,
                isLightPanel = true,
                arabicShadowColor = lightShadow
            )

            ShareCardLayoutStyle.AURORA_GLASS -> {
                val bgTop = blendDarkBg(Color.parseColor("#06232C"), themePalette.bgTop)
                val bgBottom = blendDarkBg(Color.parseColor("#131A3C"), themePalette.bgBottom)
                ResolvedCardPalette(
                    bgTop = bgTop,
                    bgBottom = bgBottom,
                    panelFill = Color.argb(175, 14, 34, 52),
                    panelStroke = Color.argb(150, 134, 240, 221),
                    ornateGold = blendAccent(Color.parseColor("#7CEBD4")),
                    silhouetteFill = ColorUtils.setAlphaComponent(Color.parseColor("#7CEBD4"), 52),
                    badgeBg = Color.argb(180, 12, 58, 72),
                    badgeText = Color.parseColor("#CCFBF1"),
                    titleText = Color.WHITE,
                    arabicText = Color.parseColor("#D8FFF6"),
                    bodyText = Color.parseColor("#ECFDF8"),
                    sourceText = Color.parseColor("#A7EFE1"),
                    dividerColor = ColorUtils.setAlphaComponent(Color.parseColor("#7CEBD4"), 160),
                    isLightSurface = false,
                    isLightPanel = false,
                    arabicShadowColor = darkShadow
                )
            }

            ShareCardLayoutStyle.OTTOMAN_ILLUMINATED_FOLIO -> ResolvedCardPalette(
                bgTop = blendDarkBg(Color.parseColor("#10295B"), themePalette.bgTop),
                bgBottom = blendDarkBg(Color.parseColor("#0A1B3F"), themePalette.bgBottom),
                panelFill = Color.parseColor("#FDF7EA"),
                panelStroke = blendAccent(Color.parseColor("#D4A137")),
                ornateGold = blendAccent(Color.parseColor("#E3B44B")),
                silhouetteFill = ColorUtils.setAlphaComponent(Color.parseColor("#E3B44B"), 58),
                badgeBg = Color.parseColor("#163570"),
                badgeText = Color.parseColor("#FCE39C"),
                titleText = Color.parseColor("#17233A"),
                arabicText = Color.parseColor("#10295B"),
                bodyText = Color.parseColor("#232C3D"),
                sourceText = Color.parseColor("#6D4E16"),
                dividerColor = Color.parseColor("#D4A137"),
                isLightSurface = false,
                isLightPanel = true,
                arabicShadowColor = lightShadow
            )

            ShareCardLayoutStyle.SUNLIT_TERRACOTTA -> {
                val bgTop = blendDarkBg(Color.parseColor("#B54B34"), themePalette.bgTop)
                val bgBottom = blendDarkBg(Color.parseColor("#2B1312"), themePalette.bgBottom)
                ResolvedCardPalette(
                    bgTop = bgTop,
                    bgBottom = bgBottom,
                    panelFill = Color.argb(208, 43, 18, 17),
                    panelStroke = ColorUtils.setAlphaComponent(blendAccent(Color.parseColor("#F5C384")), 180),
                    ornateGold = blendAccent(Color.parseColor("#F5C384")),
                    silhouetteFill = ColorUtils.setAlphaComponent(Color.parseColor("#F5C384"), 56),
                    badgeBg = Color.parseColor("#6B281B"),
                    badgeText = Color.parseColor("#FFE4B8"),
                    titleText = Color.parseColor("#FFF9F0"),
                    arabicText = Color.parseColor("#F9D496"),
                    bodyText = Color.parseColor("#FBEFE3"),
                    sourceText = Color.parseColor("#F0C596"),
                    dividerColor = ColorUtils.setAlphaComponent(Color.parseColor("#F5C384"), 175),
                    isLightSurface = false,
                    isLightPanel = false,
                    arabicShadowColor = darkShadow
                )
            }

            ShareCardLayoutStyle.KUFIC_MINIMALIST -> ResolvedCardPalette(
                bgTop = blendDarkBg(Color.parseColor("#13161A"), themePalette.bgTop),
                bgBottom = blendDarkBg(Color.parseColor("#0D0F12"), themePalette.bgBottom),
                panelFill = Color.TRANSPARENT,
                panelStroke = blendAccent(Color.parseColor("#DE9B78")),
                ornateGold = blendAccent(Color.parseColor("#DE9B78")),
                silhouetteFill = ColorUtils.setAlphaComponent(Color.parseColor("#DE9B78"), 42),
                badgeBg = Color.parseColor("#22272E"),
                badgeText = Color.parseColor("#F0B89A"),
                titleText = Color.parseColor("#F8F6F2"),
                arabicText = Color.parseColor("#F2B996"),
                bodyText = Color.parseColor("#E6E3DC"),
                sourceText = Color.parseColor("#DF9B78"),
                dividerColor = Color.parseColor("#DE9B78"),
                isLightSurface = false,
                isLightPanel = false,
                arabicShadowColor = darkShadow
            )

            ShareCardLayoutStyle.PEARL_CRESCENT_HORIZON -> ResolvedCardPalette(
                bgTop = blendDarkBg(Color.parseColor("#1A2B4C"), themePalette.bgTop),
                bgBottom = blendLightBg(Color.parseColor("#D9E4F0"), themePalette.bgBottom),
                panelFill = Color.argb(246, 252, 253, 255),
                panelStroke = blendAccent(Color.parseColor("#B58972")),
                ornateGold = blendAccent(Color.parseColor("#C78B6E")),
                silhouetteFill = ColorUtils.setAlphaComponent(Color.parseColor("#1A2B4C"), 46),
                badgeBg = Color.parseColor("#E8EFF7"),
                badgeText = Color.parseColor("#1C3159"),
                titleText = Color.parseColor("#15233E"),
                arabicText = Color.parseColor("#13274D"),
                bodyText = Color.parseColor("#23334F"),
                sourceText = Color.parseColor("#6D4A3A"),
                dividerColor = Color.parseColor("#C78B6E"),
                isLightSurface = true,
                isLightPanel = true,
                arabicShadowColor = lightShadow
            )

            ShareCardLayoutStyle.CLASSIC_CENTERED -> themePalette
        }
    }

    /**
     * Draws the bespoke full-canvas backdrop, architectural ornaments, header masthead,
     * and footer branding for the 10 new designs.
     */
    fun drawPremiumBackdropAndChrome(
        canvas: Canvas,
        width: Float,
        height: Float,
        design: ShareCardDesign,
        palette: ResolvedCardPalette,
        isStory: Boolean,
        brandTitle: String,
        dateLine: String,
        specialLabel: String?,
        bodyTypeface: Typeface,
        bodyBold: Typeface,
        reciterCreditLine: String?,
        footerLabel: String
    ) {
        // 1. Design-specific backdrop & architectural structure
        drawPremiumBackdropOnly(canvas, width, height, design, palette)

        // 2. Design-specific header masthead
        drawPremiumHeader(
            canvas = canvas,
            width = width,
            design = design,
            palette = palette,
            isStory = isStory,
            brandTitle = brandTitle,
            dateLine = dateLine,
            specialLabel = specialLabel,
            bodyTypeface = bodyTypeface,
            bodyBold = bodyBold
        )

        // 3. Footer + optional EveryAyah reciter credit
        drawPremiumFooter(
            canvas = canvas,
            width = width,
            height = height,
            design = design,
            palette = palette,
            isStory = isStory,
            bodyBold = bodyBold,
            reciterCreditLine = reciterCreditLine,
            footerLabel = footerLabel
        )
    }

    private fun drawPremiumBackdropOnly(
        canvas: Canvas,
        width: Float,
        height: Float,
        design: ShareCardDesign,
        palette: ResolvedCardPalette
    ) {
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, 0f, height, palette.bgTop, palette.bgBottom, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, width, height, bgPaint)

        when (design.layoutStyle) {
            ShareCardLayoutStyle.EDITORIAL_GALLERY -> {
                // Crisp outer gallery passe-partout frame + corner registration hairlines
                val inset = width * 0.036f
                val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = palette.ornateGold
                    alpha = 155
                    strokeWidth = (width * 0.0024f).coerceAtLeast(1.4f)
                }
                canvas.drawRect(inset, inset, width - inset, height - inset, stroke)
                // Giant refined editorial quotation watermark top-right
                val markPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = ColorUtils.setAlphaComponent(palette.ornateGold, 30)
                    typeface = Typeface.SERIF
                    textSize = width * 0.30f
                }
                canvas.drawText("“", width * 0.72f, height * 0.24f, markPaint)
            }

            ShareCardLayoutStyle.NOCTURNE_SPLIT_RIBBON -> {
                // Bold deep structural vertical ribbon on the left with geometric spine
                val ribbonW = width * 0.145f
                val ribbonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f, 0f, 0f, height,
                        Color.parseColor("#060A18"),
                        Color.parseColor("#18274E"),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, ribbonW, height, ribbonPaint)

                // Golden vertical separator line + repeating diamond spine beads
                val goldLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = palette.ornateGold
                    strokeWidth = (width * 0.0032f).coerceAtLeast(1.8f)
                }
                canvas.drawLine(ribbonW, 0f, ribbonW, height, goldLine)

                val spineX = ribbonW * 0.5f
                val faintSpine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = ColorUtils.setAlphaComponent(palette.ornateGold, 90)
                    strokeWidth = (width * 0.0018f).coerceAtLeast(1f)
                }
                canvas.drawLine(spineX, height * 0.08f, spineX, height * 0.92f, faintSpine)

                val diamondFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = palette.ornateGold
                    style = Paint.Style.FILL
                }
                val step = height / 9f
                var dy = step
                while (dy < height - step * 0.5f) {
                    drawDiamond(canvas, spineX, dy, width * 0.014f, diamondFill)
                    dy += step
                }
                // Subtle golden radial glow behind upper right
                val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        width * 0.85f, height * 0.12f, width * 0.55f,
                        ColorUtils.setAlphaComponent(palette.ornateGold, 36),
                        Color.TRANSPARENT,
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(ribbonW, 0f, width, height * 0.55f, glow)
            }

            ShareCardLayoutStyle.ANDALUSIAN_MIHRAB_ARCH -> {
                // Full-card Cordoba/Alhambra horseshoe Mihrab archway enclosing the ivory reading sanctuary
                val padX = width * 0.055f
                val padTop = height * 0.045f
                val padBot = height * 0.045f
                val archStartY = height * 0.24f

                // Outer golden scalloped arch halo
                val outerArch = buildHorseshoeArchPath(
                    left = padX - width * 0.012f,
                    top = padTop - width * 0.012f,
                    right = width - padX + width * 0.012f,
                    bottom = height - padBot + width * 0.012f,
                    springY = archStartY
                )
                val goldStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = palette.ornateGold
                    strokeWidth = (width * 0.007f).coerceAtLeast(2.4f)
                }
                canvas.drawPath(outerArch, goldStroke)

                // Alternating Cordoba voussoir bands at top arch corners
                val bandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = ColorUtils.setAlphaComponent(palette.ornateGold, 75)
                    strokeWidth = (width * 0.0026f).coerceAtLeast(1.2f)
                }
                val cx = width * 0.5f
                for (deg in 195..345 step 15) {
                    val rad = deg * PI / 180.0
                    canvas.drawLine(
                        cx + (cos(rad) * width * 0.34f).toFloat(),
                        archStartY + (sin(rad) * height * 0.16f).toFloat(),
                        cx + (cos(rad) * width * 0.48f).toFloat(),
                        archStartY + (sin(rad) * height * 0.22f).toFloat(),
                        bandPaint
                    )
                }

                // Warm ivory sanctuary interior
                val innerArch = buildHorseshoeArchPath(
                    left = padX,
                    top = padTop,
                    right = width - padX,
                    bottom = height - padBot,
                    springY = archStartY
                )
                val archFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.FILL
                    color = palette.panelFill
                }
                canvas.drawPath(innerArch, archFill)

                val innerTrim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = palette.panelStroke
                    strokeWidth = (width * 0.003f).coerceAtLeast(1.4f)
                }
                canvas.drawPath(innerArch, innerTrim)
            }

            ShareCardLayoutStyle.BOTANICAL_PARCHMENT -> {
                // Soft paper grain circles + sweeping olive & palm botanical fronds top-right & bottom-left
                val frondPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.FILL
                    color = ColorUtils.setAlphaComponent(palette.ornateGold, 44)
                }
                val stemPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = ColorUtils.setAlphaComponent(palette.ornateGold, 95)
                    strokeWidth = (width * 0.0035f).coerceAtLeast(1.5f)
                    strokeCap = Paint.Cap.ROUND
                }
                // Top-right cascading botanical branch
                drawBotanicalCornerBranch(canvas, width, 0f, -1f, 1f, width * 0.34f, stemPaint, frondPaint)
                // Bottom-left upward botanical branch
                drawBotanicalCornerBranch(canvas, 0f, height, 1f, -1f, width * 0.34f, stemPaint, frondPaint)
            }

            ShareCardLayoutStyle.MASHRABIYA_LIGHT -> {
                // Pierced architectural Mashrabiya lattice band across top + warm diagonal sun shafts
                val bandH = height * 0.155f
                val bandBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#2E2016")
                }
                canvas.drawRect(0f, 0f, width, bandH, bandBg)

                val latticePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = ColorUtils.setAlphaComponent(Color.parseColor("#E3B474"), 150)
                    strokeWidth = (width * 0.0024f).coerceAtLeast(1.2f)
                }
                val cell = (width / 9f).coerceAtLeast(16f)
                var y = cell * 0.5f
                while (y < bandH) {
                    var x = cell * 0.5f
                    while (x < width) {
                        drawOctagram(canvas, x, y, cell * 0.38f, latticePaint)
                        x += cell
                    }
                    y += cell
                }
                // Diagonal sunlight shafts streaming down across the limestone wall
                val beamPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f, bandH, width * 0.5f, height * 0.72f,
                        Color.argb(62, 255, 246, 224),
                        Color.TRANSPARENT,
                        Shader.TileMode.CLAMP
                    )
                }
                for (i in 0 until 3) {
                    val bx = width * (0.08f + i * 0.28f)
                    val beam = Path().apply {
                        moveTo(bx, bandH)
                        lineTo(bx + width * 0.14f, bandH)
                        lineTo(bx + width * 0.38f, height * 0.75f)
                        lineTo(bx + width * 0.18f, height * 0.75f)
                        close()
                    }
                    canvas.drawPath(beam, beamPaint)
                }
                // Warm architectural plinth along bottom
                val plinthPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#2E2016")
                }
                canvas.drawRect(0f, height - (height * 0.048f), width, height, plinthPaint)
            }

            ShareCardLayoutStyle.AURORA_GLASS -> {
                // Multi-layered glowing aurora mesh orbs (teal, sapphire, emerald, soft gold)
                val orbs = listOf(
                    Triple(width * 0.16f, height * 0.16f, Color.argb(128, 34, 211, 180)),
                    Triple(width * 0.86f, height * 0.28f, Color.argb(112, 99, 102, 241)),
                    Triple(width * 0.22f, height * 0.78f, Color.argb(105, 16, 185, 129)),
                    Triple(width * 0.82f, height * 0.86f, Color.argb(92, 245, 196, 110))
                )
                for ((ox, oy, col) in orbs) {
                    val orbPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        shader = RadialGradient(
                            ox, oy, width * 0.58f,
                            col, Color.TRANSPARENT,
                            Shader.TileMode.CLAMP
                        )
                    }
                    canvas.drawCircle(ox, oy, width * 0.58f, orbPaint)
                }
            }

            ShareCardLayoutStyle.OTTOMAN_ILLUMINATED_FOLIO -> {
                // Topkapi Lapis & Gold manuscript margins + top golden Shamsa sunburst medallion
                val outerM = width * 0.036f
                val innerM = width * 0.052f
                val goldOuter = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = palette.ornateGold
                    strokeWidth = (width * 0.0046f).coerceAtLeast(2f)
                }
                val goldInner = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = ColorUtils.setAlphaComponent(palette.ornateGold, 165)
                    strokeWidth = (width * 0.002f).coerceAtLeast(1f)
                }
                canvas.drawRect(outerM, outerM, width - outerM, height - outerM, goldOuter)
                canvas.drawRect(innerM, innerM, width - innerM, height - innerM, goldInner)

                // Golden Shamsa medallion centered at top
                val cx = width * 0.5f
                val cy = height * 0.095f
                val r = (width * 0.072f).coerceAtMost(height * 0.068f)
                val shamsaFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = ColorUtils.setAlphaComponent(palette.ornateGold, 60)
                    style = Paint.Style.FILL
                }
                val petalStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = palette.ornateGold
                    style = Paint.Style.STROKE
                    strokeWidth = (width * 0.0024f).coerceAtLeast(1.1f)
                }
                canvas.drawCircle(cx, cy, r, shamsaFill)
                canvas.drawCircle(cx, cy, r, petalStroke)
                for (i in 0 until 12) {
                    val a = i * PI / 6.0
                    val px = cx + (cos(a) * r * 1.16f).toFloat()
                    val py = cy + (sin(a) * r * 1.16f).toFloat()
                    canvas.drawCircle(px, py, r * 0.22f, petalStroke)
                }
                // Side marginal lotus finials
                drawDiamond(canvas, width * 0.044f, height * 0.5f, width * 0.016f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.ornateGold })
                drawDiamond(canvas, width * 0.956f, height * 0.5f, width * 0.016f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.ornateGold })
            }

            ShareCardLayoutStyle.SUNLIT_TERRACOTTA -> {
                // Massive modern graphic sunrise horizon arc splitting warm terracotta from deep umber
                val sunCx = width * 0.5f
                val sunCy = height * 0.30f
                val sunGlow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        sunCx, sunCy, width * 0.72f,
                        Color.argb(135, 245, 185, 114),
                        Color.TRANSPARENT,
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawCircle(sunCx, sunCy, width * 0.72f, sunGlow)

                // Deep architectural curved dune-arch lower base
                val lowerArc = Path().apply {
                    moveTo(0f, height * 0.58f)
                    quadTo(width * 0.5f, height * 0.44f, width, height * 0.58f)
                    lineTo(width, height)
                    lineTo(0f, height)
                    close()
                }
                val baseFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#2B1312")
                    style = Paint.Style.FILL
                }
                canvas.drawPath(lowerArc, baseFill)

                val arcHighlight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = ColorUtils.setAlphaComponent(palette.ornateGold, 165)
                    strokeWidth = (width * 0.003f).coerceAtLeast(1.5f)
                }
                val rim = Path().apply {
                    moveTo(0f, height * 0.58f)
                    quadTo(width * 0.5f, height * 0.44f, width, height * 0.58f)
                }
                canvas.drawPath(rim, arcHighlight)
            }

            ShareCardLayoutStyle.KUFIC_MINIMALIST -> {
                // Scandinavian-Islamic minimalism: architectural square-Kufic corner brackets, pure negative space
                val m = width * 0.052f
                val arm = width * 0.085f
                val step = width * 0.022f
                val kPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = palette.ornateGold
                    strokeWidth = (width * 0.0038f).coerceAtLeast(1.8f)
                    strokeCap = Paint.Cap.SQUARE
                }
                drawKuficCorner(canvas, m, m, 1f, 1f, arm, step, kPaint)
                drawKuficCorner(canvas, width - m, m, -1f, 1f, arm, step, kPaint)
                drawKuficCorner(canvas, m, height - m, 1f, -1f, arm, step, kPaint)
                drawKuficCorner(canvas, width - m, height - m, -1f, -1f, arm, step, kPaint)
            }

            ShareCardLayoutStyle.PEARL_CRESCENT_HORIZON -> {
                // Dawn sky wash + suspended crescent mobile at top + serene layered horizon hills/domes at base
                val starsPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(135, 255, 250, 240)
                    style = Paint.Style.FILL
                }
                for (i in 0 until 20) {
                    val sx = ((i * 173 + 67) % 900 + 50) / 1000f * width
                    val sy = ((i * 97 + 29) % 240 + 25) / 1000f * height
                    canvas.drawCircle(sx, sy, (width * (0.0018f + (i % 3) * 0.001f)), starsPaint)
                }
                // Delicate hanging gold thread + crescent moon
                val cx = width * 0.5f
                val threadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#F5DFC6")
                    strokeWidth = (width * 0.0022f).coerceAtLeast(1f)
                }
                canvas.drawLine(cx, 0f, cx, height * 0.055f, threadPaint)
                val moonR = (width * 0.028f).coerceAtLeast(4f)
                val moonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = Color.parseColor("#F5DFC6")
                    strokeWidth = (width * 0.004f).coerceAtLeast(1.4f)
                }
                canvas.drawArc(
                    RectF(cx - moonR, height * 0.055f, cx + moonR, height * 0.055f + moonR * 2f),
                    30f, 255f, false, moonPaint
                )

                // Soft layered misty horizon waves + subtle mosque skyline at bottom
                val wave1 = Path().apply {
                    moveTo(0f, height * 0.90f)
                    cubicTo(width * 0.30f, height * 0.85f, width * 0.68f, height * 0.94f, width, height * 0.88f)
                    lineTo(width, height)
                    lineTo(0f, height)
                    close()
                }
                val wave2 = Path().apply {
                    moveTo(0f, height * 0.94f)
                    cubicTo(width * 0.36f, height * 0.90f, width * 0.72f, height * 0.97f, width, height * 0.92f)
                    lineTo(width, height)
                    lineTo(0f, height)
                    close()
                }
                canvas.drawPath(wave1, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(65, 26, 43, 76) })
                canvas.drawPath(wave2, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(120, 26, 43, 76) })
            }

            ShareCardLayoutStyle.CLASSIC_CENTERED -> Unit
        }
    }

    private fun drawPremiumHeader(
        canvas: Canvas,
        width: Float,
        design: ShareCardDesign,
        palette: ResolvedCardPalette,
        isStory: Boolean,
        brandTitle: String,
        dateLine: String,
        specialLabel: String?,
        bodyTypeface: Typeface,
        bodyBold: Typeface
    ) {
        val headerTextColor = when (design.layoutStyle) {
            ShareCardLayoutStyle.PEARL_CRESCENT_HORIZON -> Color.parseColor("#FFF8F0")
            ShareCardLayoutStyle.MASHRABIYA_LIGHT -> Color.parseColor("#FFF4E2")
            ShareCardLayoutStyle.OTTOMAN_ILLUMINATED_FOLIO -> Color.parseColor("#FCE39C")
            ShareCardLayoutStyle.ANDALUSIAN_MIHRAB_ARCH -> Color.parseColor("#6A1B23")
            else -> palette.ornateGold
        }
        val subTextColor = when (design.layoutStyle) {
            ShareCardLayoutStyle.PEARL_CRESCENT_HORIZON -> Color.parseColor("#DCE6F2")
            ShareCardLayoutStyle.MASHRABIYA_LIGHT -> Color.parseColor("#EED6B5")
            ShareCardLayoutStyle.OTTOMAN_ILLUMINATED_FOLIO -> Color.parseColor("#D9E2F5")
            ShareCardLayoutStyle.ANDALUSIAN_MIHRAB_ARCH -> Color.parseColor("#78482B")
            else -> palette.sourceText
        }

        val brandPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = headerTextColor
            typeface = bodyBold
            textSize = if (isStory) 44f else 32f
            textAlign = Paint.Align.CENTER
        }
        val datePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = subTextColor
            typeface = bodyTypeface
            textSize = if (isStory) 24f else 18f
            textAlign = Paint.Align.CENTER
        }

        when (design.layoutStyle) {
            ShareCardLayoutStyle.EDITORIAL_GALLERY -> {
                val left = if (isStory) 76f else 56f
                val right = width - left
                val topY = if (isStory) 118f else 82f
                brandPaint.textAlign = Paint.Align.LEFT
                datePaint.textAlign = Paint.Align.RIGHT
                canvas.drawText(brandTitle, left, topY, brandPaint)
                canvas.drawText(dateLine, right, topY - 4f, datePaint)
                val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = palette.ornateGold
                    strokeWidth = 2.6f
                }
                canvas.drawLine(left, topY + 24f, right, topY + 24f, rulePaint)
                if (specialLabel != null) {
                    drawHeaderSpecialPill(canvas, width * 0.5f, topY + 38f, specialLabel, isStory, bodyBold, palette)
                }
            }

            ShareCardLayoutStyle.NOCTURNE_SPLIT_RIBBON -> {
                val left = width * 0.145f + (if (isStory) 34f else 24f)
                val topY = if (isStory) 118f else 82f
                brandPaint.textAlign = Paint.Align.LEFT
                datePaint.textAlign = Paint.Align.LEFT
                canvas.drawText(brandTitle, left, topY, brandPaint)
                canvas.drawText(dateLine, left, topY + (if (isStory) 36f else 26f), datePaint)
                if (specialLabel != null) {
                    drawHeaderSpecialPill(canvas, (left + width - 48f) * 0.5f, topY + (if (isStory) 50f else 34f), specialLabel, isStory, bodyBold, palette)
                }
            }

            ShareCardLayoutStyle.KUFIC_MINIMALIST -> {
                val left = if (isStory) 76f else 56f
                val topY = if (isStory) 126f else 86f
                brandPaint.textAlign = Paint.Align.LEFT
                datePaint.textAlign = Paint.Align.LEFT
                canvas.drawText(brandTitle, left, topY, brandPaint)
                canvas.drawText(dateLine, left, topY + (if (isStory) 36f else 26f), datePaint)
                val accentBar = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = palette.ornateGold
                    strokeWidth = 3f
                }
                canvas.drawLine(left, topY + (if (isStory) 56f else 40f), left + 120f, topY + (if (isStory) 56f else 40f), accentBar)
                if (specialLabel != null) {
                    drawHeaderSpecialPill(canvas, width * 0.5f, topY + (if (isStory) 66f else 46f), specialLabel, isStory, bodyBold, palette)
                }
            }

            ShareCardLayoutStyle.ANDALUSIAN_MIHRAB_ARCH -> {
                val titleY = if (isStory) 186f else 118f
                canvas.drawText(brandTitle, width * 0.5f, titleY, brandPaint)
                canvas.drawText(dateLine, width * 0.5f, titleY + (if (isStory) 38f else 26f), datePaint)
                if (specialLabel != null) {
                    drawHeaderSpecialPill(canvas, width * 0.5f, titleY + (if (isStory) 52f else 36f), specialLabel, isStory, bodyBold, palette)
                }
            }

            ShareCardLayoutStyle.OTTOMAN_ILLUMINATED_FOLIO -> {
                val titleY = if (isStory) 198f else 124f
                canvas.drawText(brandTitle, width * 0.5f, titleY, brandPaint)
                canvas.drawText(dateLine, width * 0.5f, titleY + (if (isStory) 36f else 24f), datePaint)
                if (specialLabel != null) {
                    drawHeaderSpecialPill(canvas, width * 0.5f, titleY + (if (isStory) 48f else 32f), specialLabel, isStory, bodyBold, palette)
                }
            }

            ShareCardLayoutStyle.MASHRABIYA_LIGHT -> {
                val titleY = if (isStory) 142f else 86f
                canvas.drawText(brandTitle, width * 0.5f, titleY, brandPaint)
                canvas.drawText(dateLine, width * 0.5f, titleY + (if (isStory) 38f else 26f), datePaint)
                if (specialLabel != null) {
                    drawHeaderSpecialPill(canvas, width * 0.5f, titleY + (if (isStory) 62f else 42f), specialLabel, isStory, bodyBold, palette)
                }
            }

            else -> {
                val titleY = if (isStory) 144f else 90f
                canvas.drawText(brandTitle, width * 0.5f, titleY, brandPaint)
                canvas.drawText(dateLine, width * 0.5f, titleY + (if (isStory) 38f else 26f), datePaint)
                if (specialLabel != null) {
                    drawHeaderSpecialPill(canvas, width * 0.5f, titleY + (if (isStory) 52f else 34f), specialLabel, isStory, bodyBold, palette)
                }
            }
        }
    }

    private fun drawHeaderSpecialPill(
        canvas: Canvas,
        centerX: Float,
        pillTop: Float,
        label: String,
        isStory: Boolean,
        bodyBold: Typeface,
        palette: ResolvedCardPalette
    ) {
        val spPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.badgeText
            typeface = bodyBold
            textSize = if (isStory) 22f else 17f
            textAlign = Paint.Align.CENTER
        }
        val tw = spPaint.measureText(label)
        val pillH = if (isStory) 34f else 26f
        val rect = RectF(centerX - tw * 0.5f - 22f, pillTop, centerX + tw * 0.5f + 22f, pillTop + pillH)
        canvas.drawRoundRect(rect, 17f, 17f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.badgeBg })
        canvas.drawRoundRect(
            rect, 17f, 17f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.ornateGold
                style = Paint.Style.STROKE
                strokeWidth = 1.6f
            }
        )
        canvas.drawText(label, centerX, pillTop + pillH * 0.72f, spPaint)
    }

    private fun drawPremiumFooter(
        canvas: Canvas,
        width: Float,
        height: Float,
        design: ShareCardDesign,
        palette: ResolvedCardPalette,
        isStory: Boolean,
        bodyBold: Typeface,
        reciterCreditLine: String?,
        footerLabel: String
    ) {
        val footerColor = when (design.layoutStyle) {
            ShareCardLayoutStyle.MASHRABIYA_LIGHT -> Color.parseColor("#F5DFC2")
            ShareCardLayoutStyle.PEARL_CRESCENT_HORIZON -> Color.parseColor("#FFF8F0")
            ShareCardLayoutStyle.ANDALUSIAN_MIHRAB_ARCH -> Color.parseColor("#6A1B23")
            else -> palette.ornateGold
        }
        val creditColor = when (design.layoutStyle) {
            ShareCardLayoutStyle.MASHRABIYA_LIGHT -> Color.parseColor("#5C3D1E")
            ShareCardLayoutStyle.PEARL_CRESCENT_HORIZON -> Color.parseColor("#1D3257")
            ShareCardLayoutStyle.ANDALUSIAN_MIHRAB_ARCH -> Color.parseColor("#78482B")
            else -> palette.sourceText
        }

        val centerX = if (design.layoutStyle == ShareCardLayoutStyle.NOCTURNE_SPLIT_RIBBON) {
            (width * 0.145f + width) * 0.5f
        } else {
            width * 0.5f
        }
        val footerY = when (design.layoutStyle) {
            ShareCardLayoutStyle.MASHRABIYA_LIGHT -> height - (height * 0.016f)
            ShareCardLayoutStyle.PEARL_CRESCENT_HORIZON -> height - (if (isStory) 28f else 18f)
            ShareCardLayoutStyle.ANDALUSIAN_MIHRAB_ARCH -> height - (height * 0.068f)
            else -> height - (if (isStory) 42f else 28f)
        }

        if (!reciterCreditLine.isNullOrBlank()) {
            val creditPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = creditColor
                typeface = bodyBold
                textSize = if (isStory) 22f else 17f
                textAlign = Paint.Align.CENTER
            }
            val creditY = when (design.layoutStyle) {
                ShareCardLayoutStyle.MASHRABIYA_LIGHT -> height - (height * 0.064f)
                ShareCardLayoutStyle.PEARL_CRESCENT_HORIZON -> height - (if (isStory) 88f else 60f)
                else -> footerY - (if (isStory) 38f else 26f)
            }
            canvas.drawText(reciterCreditLine, centerX, creditY, creditPaint)
        }

        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = footerColor
            typeface = bodyBold
            textSize = if (isStory) 26f else 20f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(footerLabel, centerX, footerY, footerPaint)
    }

    /**
     * Draws each of the 10 new designs' distinct content showcase container.
     */
    fun drawPremiumPanel(
        canvas: Canvas,
        rect: RectF,
        design: ShareCardDesign,
        palette: ResolvedCardPalette
    ) {
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.panelFill
            style = Paint.Style.FILL
        }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.panelStroke
            style = Paint.Style.STROKE
            strokeWidth = 2.6f
        }

        when (design.layoutStyle) {
            ShareCardLayoutStyle.EDITORIAL_GALLERY -> {
                // Crisp paper sheet with subtle offset terracotta left spine
                canvas.drawRect(rect, fill)
                stroke.strokeWidth = 1.8f
                canvas.drawRect(rect, stroke)
                val spine = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.ornateGold }
                canvas.drawRect(rect.left, rect.top, rect.left + 8f, rect.bottom, spine)
            }

            ShareCardLayoutStyle.NOCTURNE_SPLIT_RIBBON -> {
                // Sleek asymmetric dark slate card with glowing top champagne accent strip
                canvas.drawRoundRect(rect, 22f, 22f, fill)
                canvas.drawRoundRect(rect, 22f, 22f, stroke)
                val topBar = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.ornateGold }
                canvas.drawRoundRect(
                    RectF(rect.left + 26f, rect.top, rect.left + 160f, rect.top + 6f),
                    3f, 3f, topBar
                )
            }

            ShareCardLayoutStyle.BOTANICAL_PARCHMENT -> {
                // Soft lifted botanical deckle card with double delicate sage hairline
                val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(26, 26, 51, 37)
                    style = Paint.Style.FILL
                }
                canvas.drawRoundRect(RectF(rect.left + 8f, rect.top + 10f, rect.right + 8f, rect.bottom + 10f), 26f, 26f, shadow)
                canvas.drawRoundRect(rect, 26f, 26f, fill)
                stroke.strokeWidth = 2f
                canvas.drawRoundRect(rect, 26f, 26f, stroke)
                val inner = RectF(rect.left + 12f, rect.top + 12f, rect.right - 12f, rect.bottom - 12f)
                stroke.strokeWidth = 1.2f
                stroke.alpha = 110
                canvas.drawRoundRect(inner, 18f, 18f, stroke)
            }

            ShareCardLayoutStyle.MASHRABIYA_LIGHT -> {
                // Recessed warm alabaster tablet with bronze architectural corner brackets
                canvas.drawRoundRect(rect, 16f, 16f, fill)
                stroke.strokeWidth = 2.4f
                canvas.drawRoundRect(rect, 16f, 16f, stroke)
                val bar = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.ornateGold }
                canvas.drawRect(rect.left + 28f, rect.top, rect.right - 28f, rect.top + 7f, bar)
                canvas.drawRect(rect.left + 28f, rect.bottom - 7f, rect.right - 28f, rect.bottom, bar)
            }

            ShareCardLayoutStyle.AURORA_GLASS -> {
                // Frosted glassmorphic card with specular luminous top-left rim gradient
                canvas.drawRoundRect(rect, 34f, 34f, fill)
                val specular = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 2.6f
                    shader = LinearGradient(
                        rect.left, rect.top, rect.right, rect.bottom,
                        Color.argb(200, 195, 255, 245),
                        Color.argb(60, 124, 235, 212),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRoundRect(rect, 34f, 34f, specular)
            }

            ShareCardLayoutStyle.OTTOMAN_ILLUMINATED_FOLIO -> {
                // Illuminated parchment reading folio framed in 24K gold double rulings
                canvas.drawRoundRect(rect, 12f, 12f, fill)
                stroke.strokeWidth = 3.4f
                canvas.drawRoundRect(rect, 12f, 12f, stroke)
                val inner = RectF(rect.left + 10f, rect.top + 10f, rect.right - 10f, rect.bottom - 10f)
                stroke.strokeWidth = 1.5f
                canvas.drawRoundRect(inner, 8f, 8f, stroke)
            }

            ShareCardLayoutStyle.SUNLIT_TERRACOTTA -> {
                // Warm translucent umber poster card with crisp ochre rim
                canvas.drawRoundRect(rect, 30f, 30f, fill)
                stroke.strokeWidth = 2.2f
                canvas.drawRoundRect(rect, 30f, 30f, stroke)
            }

            ShareCardLayoutStyle.PEARL_CRESCENT_HORIZON -> {
                // Floating pearl-white arched window card with soft rose-gold trim
                val archPath = Path().apply {
                    val archH = min(74f, rect.height() * 0.14f)
                    moveTo(rect.left, rect.bottom)
                    lineTo(rect.left, rect.top + archH)
                    quadTo(rect.left, rect.top, rect.centerX(), rect.top)
                    quadTo(rect.right, rect.top, rect.right, rect.top + archH)
                    lineTo(rect.right, rect.bottom)
                    close()
                }
                canvas.drawPath(archPath, fill)
                stroke.strokeWidth = 2.4f
                canvas.drawPath(archPath, stroke)
            }

            ShareCardLayoutStyle.ANDALUSIAN_MIHRAB_ARCH,
            ShareCardLayoutStyle.KUFIC_MINIMALIST,
            ShareCardLayoutStyle.CLASSIC_CENTERED -> Unit
        }
    }

    /**
     * Draws a design-specific Arabic-to-Translation divider rule.
     */
    fun drawPremiumDivider(
        canvas: Canvas,
        startX: Float,
        endX: Float,
        y: Float,
        design: ShareCardDesign,
        palette: ResolvedCardPalette
    ) {
        val midX = (startX + endX) * 0.5f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.dividerColor
            strokeWidth = 2.2f
            style = Paint.Style.STROKE
        }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.ornateGold
            style = Paint.Style.FILL
        }

        when (design.layoutStyle) {
            ShareCardLayoutStyle.EDITORIAL_GALLERY,
            ShareCardLayoutStyle.KUFIC_MINIMALIST -> {
                // Crisp modern asymmetric hairline
                paint.strokeWidth = 2.6f
                canvas.drawLine(startX, y, startX + (endX - startX) * 0.36f, y, paint)
                canvas.drawCircle(startX + (endX - startX) * 0.36f + 12f, y, 4.5f, fill)
            }

            ShareCardLayoutStyle.AURORA_GLASS -> {
                // Luminous tapered gradient hairline
                paint.strokeWidth = 2.4f
                paint.shader = LinearGradient(
                    startX, y, endX, y,
                    intArrayOf(Color.TRANSPARENT, palette.ornateGold, Color.TRANSPARENT),
                    floatArrayOf(0f, 0.5f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawLine(startX, y, endX, y, paint)
            }

            ShareCardLayoutStyle.BOTANICAL_PARCHMENT -> {
                // Three organic botanical dots flanked by slender stems
                canvas.drawLine(startX + 40f, y, midX - 28f, y, paint)
                canvas.drawLine(midX + 28f, y, endX - 40f, y, paint)
                canvas.drawCircle(midX - 14f, y, 3.5f, fill)
                canvas.drawCircle(midX, y, 5.5f, fill)
                canvas.drawCircle(midX + 14f, y, 3.5f, fill)
            }

            else -> {
                canvas.drawLine(startX + 30f, y, midX - 18f, y, paint)
                canvas.drawLine(midX + 18f, y, endX - 30f, y, paint)
                drawDiamond(canvas, midX, y, 8f, fill)
            }
        }
    }

    /**
     * Generates a distinctive 140x196 visual miniature thumbnail showing the actual architectural
     * layout of each of the 10 new designs in the 40-design picker grid.
     */
    fun renderPremiumThumbnail(
        design: ShareCardDesign,
        theme: ShareCardTheme
    ): Bitmap {
        val w = 140
        val h = 196
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val palette = DailyShareCardGenerator.resolvePaletteFor(theme, design)

        drawPremiumBackdropOnly(canvas, w.toFloat(), h.toFloat(), design, palette)

        val panelRect = when (design.layoutStyle) {
            ShareCardLayoutStyle.NOCTURNE_SPLIT_RIBBON -> RectF(28f, 38f, w - 10f, h - 22f)
            ShareCardLayoutStyle.ANDALUSIAN_MIHRAB_ARCH -> RectF(22f, 52f, w - 22f, h - 26f)
            ShareCardLayoutStyle.MASHRABIYA_LIGHT -> RectF(14f, 42f, w - 14f, h - 22f)
            ShareCardLayoutStyle.OTTOMAN_ILLUMINATED_FOLIO -> RectF(18f, 44f, w - 18f, h - 22f)
            ShareCardLayoutStyle.PEARL_CRESCENT_HORIZON -> RectF(16f, 42f, w - 16f, h - 30f)
            else -> RectF(16f, 40f, w - 16f, h - 22f)
        }
        if (design.layoutStyle != ShareCardLayoutStyle.ANDALUSIAN_MIHRAB_ARCH &&
            design.layoutStyle != ShareCardLayoutStyle.KUFIC_MINIMALIST
        ) {
            drawPremiumPanel(canvas, panelRect, design, palette)
        }

        val accentLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.ornateGold
            strokeWidth = 3.5f
            strokeCap = Paint.Cap.ROUND
        }
        val textLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ColorUtils.setAlphaComponent(palette.bodyText, 165)
            strokeWidth = 3f
            strokeCap = Paint.Cap.ROUND
        }
        val l = panelRect.left + 12f
        val r = panelRect.right - 12f
        val cx = panelRect.centerX()

        canvas.drawLine(l, panelRect.top + 18f, l + (r - l) * 0.45f, panelRect.top + 18f, accentLine)
        canvas.drawLine(cx - (r - l) * 0.36f, panelRect.top + 38f, cx + (r - l) * 0.36f, panelRect.top + 38f, textLine)
        canvas.drawLine(cx - (r - l) * 0.28f, panelRect.top + 50f, cx + (r - l) * 0.28f, panelRect.top + 50f, textLine)
        drawPremiumDivider(canvas, l, r, panelRect.top + 66f, design, palette)
        canvas.drawLine(l, panelRect.top + 82f, r, panelRect.top + 82f, textLine)
        canvas.drawLine(l, panelRect.top + 94f, r - 10f, panelRect.top + 94f, textLine)
        canvas.drawLine(l, panelRect.top + 106f, l + (r - l) * 0.55f, panelRect.top + 106f, textLine)

        return bitmap
    }

    // === Vector Geometry Helpers ===

    private fun drawDiamond(canvas: Canvas, cx: Float, cy: Float, r: Float, paint: Paint) {
        val p = Path().apply {
            moveTo(cx, cy - r)
            lineTo(cx + r * 0.85f, cy)
            lineTo(cx, cy + r)
            lineTo(cx - r * 0.85f, cy)
            close()
        }
        canvas.drawPath(p, paint)
    }

    private fun drawOctagram(canvas: Canvas, cx: Float, cy: Float, r: Float, paint: Paint) {
        val s = r * 0.72f
        canvas.save()
        canvas.drawRect(cx - s, cy - s, cx + s, cy + s, paint)
        canvas.rotate(45f, cx, cy)
        canvas.drawRect(cx - s, cy - s, cx + s, cy + s, paint)
        canvas.restore()
    }

    private fun buildHorseshoeArchPath(
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        springY: Float
    ): Path {
        val cx = (left + right) * 0.5f
        return Path().apply {
            moveTo(left, bottom)
            lineTo(left, springY)
            cubicTo(left, top + (springY - top) * 0.32f, cx - (right - left) * 0.22f, top + (springY - top) * 0.08f, cx, top)
            cubicTo(cx + (right - left) * 0.22f, top + (springY - top) * 0.08f, right, top + (springY - top) * 0.32f, right, springY)
            lineTo(right, bottom)
            close()
        }
    }

    private fun drawBotanicalCornerBranch(
        canvas: Canvas,
        originX: Float,
        originY: Float,
        dirX: Float,
        dirY: Float,
        length: Float,
        stemPaint: Paint,
        leafPaint: Paint
    ) {
        val endX = originX + dirX * length
        val endY = originY + dirY * length * 0.82f
        val ctrlX = originX + dirX * length * 0.45f
        val ctrlY = originY + dirY * length * 0.52f
        val stem = Path().apply {
            moveTo(originX, originY)
            quadTo(ctrlX, ctrlY, endX, endY)
        }
        canvas.drawPath(stem, stemPaint)
        for (i in 1..6) {
            val t = i / 7f
            val lx = originX + dirX * length * t
            val ly = originY + dirY * length * 0.82f * t
            val leafR = length * (0.09f - t * 0.03f)
            canvas.save()
            canvas.translate(lx, ly)
            canvas.rotate(if (i % 2 == 0) 35f * dirX else -35f * dirX)
            canvas.drawOval(RectF(-leafR * 0.45f, -leafR, leafR * 0.45f, leafR), leafPaint)
            canvas.restore()
        }
    }

    private fun drawKuficCorner(
        canvas: Canvas,
        x: Float,
        y: Float,
        dx: Float,
        dy: Float,
        arm: Float,
        step: Float,
        paint: Paint
    ) {
        val p = Path().apply {
            moveTo(x + dx * arm, y)
            lineTo(x, y)
            lineTo(x, y + dy * arm)
            moveTo(x + dx * (arm * 0.65f), y + dy * step)
            lineTo(x + dx * step, y + dy * step)
            lineTo(x + dx * step, y + dy * (arm * 0.65f))
        }
        canvas.drawPath(p, paint)
    }
}
