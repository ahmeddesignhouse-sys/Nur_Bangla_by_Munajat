package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.graphics.ColorUtils
import com.example.data.model.DuaItem
import kotlin.math.max
import kotlin.math.min

/**
 * Audio-synchronized upward-scrolling verse renderer for Ayah videos (v1.14).
 *
 * Key guarantees:
 * - Works across ALL 40 [ShareCardDesign]s (30 classic + 10 international-standard layouts),
 *   ALL 12 [ShareCardTheme]s, ALL 7 [ShareCardFontSize]s (Small..XXXXL), and ALL 3 languages (EN/BN/HI).
 * - Renders Arabic + translation at the user's FULL selected font size — NEVER shrinks text tiny
 *   on long passages or XXXL/XXXXL sizes. When content exceeds the 1080x1920 reading window,
 *   text scrolls upward smoothly in sync with the real EveryAyah recitation audio.
 * - Highlights the currently recited ayat gently (karaoke-style) while keeping surrounding text
 *   crisp and easy to read.
 * - Used identically by both hardware MP4 encoding ([ShareCardVideoGenerator.generateVideoMp4])
 *   and live in-app preview ([FullScreenVideoPreviewDialog]).
 */
class AyahScrollingVideoRenderer private constructor(
    val width: Int,
    val height: Int,
    val passage: DailyAyahPassage,
    val totalDurationMs: Long,
    val hasRecitationTiming: Boolean,
    val arabicSizePx: Float,
    val bodySizePx: Float,
    private val chromeBitmap: Bitmap,
    private val panelColorForFade: Int,
    private val palette: ResolvedCardPalette,
    private val viewportRect: RectF,
    private val contentLeftX: Float,
    private val contentRightX: Float,
    private val verseBlocks: List<VerseBlock>,
    private val sourceLayout: StaticLayout,
    private val sourceTopY: Float,
    val totalContentHeight: Float
) {

    data class VerseBlock(
        val index: Int,
        val ayahNumber: Int,
        val arabicLayout: StaticLayout?,
        val meaningLayout: StaticLayout,
        val arabicTopY: Float,
        val meaningTopY: Float,
        val blockTopY: Float,
        val blockBottomY: Float,
        val startMs: Long,
        val endMs: Long
    )

    val includesArabic: Boolean
        get() = verseBlocks.any { it.arabicLayout != null }

    val renderedBodyTexts: List<String>
        get() = verseBlocks.map { it.meaningLayout.text.toString() }

    val renderedArabicTexts: List<String>
        get() = verseBlocks.mapNotNull { it.arabicLayout?.text?.toString() }

    val viewportHeight: Float
        get() = viewportRect.height()

    val needsScrolling: Boolean
        get() = totalContentHeight > viewportHeight + 4f

    val maxScrollOffset: Float
        get() = (totalContentHeight - viewportHeight).coerceAtLeast(0f)

    private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val highlightFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = ColorUtils.setAlphaComponent(palette.ornateGold, if (palette.isLightSurface) 34 else 38)
    }
    private val highlightBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.4f
        color = ColorUtils.setAlphaComponent(palette.ornateGold, if (palette.isLightSurface) 145 else 165)
    }
    private val highlightBarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = palette.ornateGold
    }
    private val verseSeparatorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.6f
        color = ColorUtils.setAlphaComponent(palette.dividerColor, 115)
    }

    /**
     * Returns the 0-based index of the ayat currently being recited at [timeMs].
     */
    fun activeAyahIndexAt(timeMs: Long): Int {
        if (verseBlocks.isEmpty()) return -1
        val clamped = timeMs.coerceAtLeast(0L)
        for (block in verseBlocks) {
            if (clamped < block.endMs) return block.index
        }
        return verseBlocks.lastIndex
    }

    /**
     * Computes a smooth, monotonically non-decreasing upward scroll offset (in px) synchronized
     * with the active EveryAyah recitation verse and intra-verse reading progression at [timeMs].
     */
    fun scrollOffsetAt(timeMs: Long): Float {
        if (!needsScrolling || verseBlocks.isEmpty()) return 0f
        val maxScroll = maxScrollOffset
        val clamped = timeMs.coerceIn(0L, totalDurationMs.coerceAtLeast(1L))

        val activeIdx = activeAyahIndexAt(clamped).coerceIn(0, verseBlocks.lastIndex)
        val block = verseBlocks[activeIdx]
        val blockDur = (block.endMs - block.startMs).coerceAtLeast(1L)
        val p = ((clamped - block.startMs).toFloat() / blockDur.toFloat()).coerceIn(0f, 1f)

        // Anchor each verse comfortably inside the reading viewport so the active verse is always
        // fully visible without abrupt jumps.
        val blockStartScroll = anchorScrollForBlockStart(block, maxScroll)
        val blockEndScroll = max(blockStartScroll, anchorScrollForBlockEnd(block, maxScroll))

        val nextStartScroll = if (activeIdx < verseBlocks.lastIndex) {
            max(blockEndScroll, anchorScrollForBlockStart(verseBlocks[activeIdx + 1], maxScroll))
        } else {
            maxScroll
        }

        // Smooth glide across the current verse (first 84% of verse duration), then gentle
        // smoothstep handoff into the next verse during the final 16%.
        val rawScroll = if (p <= 0.84f) {
            val localT = smoothstep(p / 0.84f)
            lerp(blockStartScroll, blockEndScroll, localT)
        } else {
            val handoffT = smoothstep((p - 0.84f) / 0.16f)
            lerp(blockEndScroll, nextStartScroll, handoffT)
        }

        // Blend gently with overall linear progress floor only after recitation completes
        val postRecitationEndMs = verseBlocks.last().endMs
        val finalScroll = if (clamped >= postRecitationEndMs && totalDurationMs > postRecitationEndMs) {
            val tailT = smoothstep(
                ((clamped - postRecitationEndMs).toFloat() / (totalDurationMs - postRecitationEndMs).toFloat())
                    .coerceIn(0f, 1f)
            )
            lerp(rawScroll, maxScroll, tailT)
        } else {
            rawScroll
        }
        return finalScroll.coerceIn(0f, maxScroll)
    }

    private fun anchorScrollForBlockStart(block: VerseBlock, maxScroll: Float): Float {
        if (block.index == 0) return 0f
        return (block.blockTopY - viewportHeight * 0.12f).coerceIn(0f, maxScroll)
    }

    private fun anchorScrollForBlockEnd(block: VerseBlock, maxScroll: Float): Float {
        val bottomAnchor = block.blockBottomY - viewportHeight * 0.84f
        val startAnchor = anchorScrollForBlockStart(block, maxScroll)
        return max(startAnchor, bottomAnchor).coerceIn(0f, maxScroll)
    }

    /**
     * Draws a complete 1080x1920 video frame at [timeMs] onto [canvas].
     */
    fun drawFrameAt(canvas: Canvas, timeMs: Long) {
        // 1. Pre-rendered design backdrop, masthead, panel, badge, Surah subtitle, reciter credit & footer
        canvas.drawBitmap(chromeBitmap, 0f, 0f, bitmapPaint)

        val scrollY = scrollOffsetAt(timeMs)
        val activeIdx = if (hasRecitationTiming) activeAyahIndexAt(timeMs) else -1

        // Vertical centering when all text fits comfortably without scrolling
        val verticalBaseOffset = if (needsScrolling) {
            viewportRect.top - scrollY
        } else {
            val slack = (viewportHeight - totalContentHeight).coerceAtLeast(0f)
            viewportRect.top + slack * 0.44f
        }

        // 2. Clipped scrollable verse area
        canvas.save()
        canvas.clipRect(viewportRect)

        for (block in verseBlocks) {
            val screenTop = verticalBaseOffset + block.blockTopY
            val screenBottom = verticalBaseOffset + block.blockBottomY
            if (screenBottom < viewportRect.top - 40f || screenTop > viewportRect.bottom + 40f) {
                continue
            }

            // Gentle karaoke highlight behind the currently recited ayat
            if (block.index == activeIdx) {
                val hlRect = RectF(
                    contentLeftX - 18f,
                    screenTop - 10f,
                    contentRightX + 18f,
                    screenBottom + 10f
                )
                canvas.drawRoundRect(hlRect, 20f, 20f, highlightFillPaint)
                canvas.drawRoundRect(hlRect, 20f, 20f, highlightBorderPaint)
                // Crisp vertical gold recitation bar on the leading edge
                canvas.drawRoundRect(
                    RectF(hlRect.left + 4f, hlRect.top + 14f, hlRect.left + 11f, hlRect.bottom - 14f),
                    4f, 4f,
                    highlightBarPaint
                )
            }

            // Arabic ayat text (Ayah videos only; Hadith scrolling videos render selected-language text only)
            block.arabicLayout?.let { arabicLayout ->
                canvas.save()
                canvas.translate(contentLeftX, verticalBaseOffset + block.arabicTopY)
                arabicLayout.draw(canvas)
                canvas.restore()
            }

            // Translation text in active language
            canvas.save()
            canvas.translate(contentLeftX, verticalBaseOffset + block.meaningTopY)
            block.meaningLayout.draw(canvas)
            canvas.restore()

            // Delicate separator between consecutive verses
            if (block.index < verseBlocks.lastIndex) {
                val sepY = screenBottom + 18f
                canvas.drawLine(
                    contentLeftX + 60f,
                    sepY,
                    contentRightX - 60f,
                    sepY,
                    verseSeparatorPaint
                )
            }
        }

        // Source citation at the end of the passage
        val srcScreenY = verticalBaseOffset + sourceTopY
        if (srcScreenY + sourceLayout.height >= viewportRect.top - 20f && srcScreenY <= viewportRect.bottom + 20f) {
            canvas.save()
            canvas.translate(contentLeftX, srcScreenY)
            sourceLayout.draw(canvas)
            canvas.restore()
        }

        // 3. Soft edge-fade gradients inside viewport when scrolling so lines glide in/out seamlessly
        if (needsScrolling) {
            val fadeH = min(56f, viewportHeight * 0.08f)
            if (scrollY > 4f) {
                val topFade = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f, viewportRect.top, 0f, viewportRect.top + fadeH,
                        ColorUtils.setAlphaComponent(panelColorForFade, 235),
                        ColorUtils.setAlphaComponent(panelColorForFade, 0),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(viewportRect.left, viewportRect.top, viewportRect.right, viewportRect.top + fadeH, topFade)
            }
            if (scrollY < maxScrollOffset - 4f) {
                val botFade = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f, viewportRect.bottom - fadeH, 0f, viewportRect.bottom,
                        ColorUtils.setAlphaComponent(panelColorForFade, 0),
                        ColorUtils.setAlphaComponent(panelColorForFade, 235),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(viewportRect.left, viewportRect.bottom - fadeH, viewportRect.right, viewportRect.bottom, botFade)
            }
        }

        canvas.restore()
    }

    /**
     * Convenience helper that renders a single snapshot bitmap at [timeMs] (useful for tests & preview).
     */
    fun renderFrameBitmapAt(timeMs: Long): Bitmap {
        val out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        drawFrameAt(Canvas(out), timeMs)
        return out
    }

    fun recycle() {
        if (!chromeBitmap.isRecycled) {
            chromeBitmap.recycle()
        }
    }

    companion object {
        private const val INTER_AYAH_GAP_MS = 260L

        private fun smoothstep(t: Float): Float {
            val x = t.coerceIn(0f, 1f)
            return x * x * (3f - 2f * x)
        }

        private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

        /**
         * Builds an [AyahScrollingVideoRenderer] for a 1080x1920 vertical Ayah video using the
         * exact selected [design], [theme], [fontSize], [languageCode], extended [passage],
         * and per-ayat [ayahDurationsMs] (from real EveryAyah audio when available, or estimated
         * proportionally when offline).
         */
        fun create(
            context: Context,
            entry: DailyInspirationEntry,
            passage: DailyAyahPassage,
            languageCode: String,
            theme: ShareCardTheme,
            design: ShareCardDesign,
            fontSize: ShareCardFontSize,
            reciterCreditLine: String?,
            ayahDurationsMs: List<Long>,
            totalDurationSeconds: Int,
            hasRecitationTiming: Boolean
        ): AyahScrollingVideoRenderer {
            val lang = normalizeLanguageCode(languageCode)
            val width = ShareCardVideoGenerator.VIDEO_WIDTH
            val height = ShareCardVideoGenerator.VIDEO_HEIGHT
            val isStory = true
            val palette = DailyShareCardGenerator.resolvePaletteFor(theme, design)
            val typefaces = DailyShareCardGenerator.loadTypefaces(context, lang)
            val isPremium = ShareCardPremiumDesigns.isPremium(design)
            val specialLabel = entry.specialDayLabel(lang)
            val hasReciterCredit = !reciterCreditLine.isNullOrBlank()

            val metrics = ShareCardCatalogSpec.metricsForDesign(
                design = design,
                width = width,
                isStory = isStory,
                hasSpecialDay = specialLabel != null,
                hasReciterCredit = hasReciterCredit
            )
            val outerPadTop = 0f
            val outerPadBottom = 0f
            val outerLeft = metrics.outerLeft
            val outerRight = metrics.outerRight
            val innerPad = metrics.innerPadX
            val headerHeight = metrics.headerHeight
            val footerHeight = metrics.footerHeight

            val panelTop = outerPadTop + headerHeight + 10f
            val panelBottom = height - outerPadBottom - footerHeight - 10f
            val panelRect = RectF(outerLeft, panelTop, outerRight, panelBottom)
            val panelCenterX = (outerLeft + outerRight) * 0.5f

            val contentLeftX = outerLeft + innerPad
            val contentRightX = outerRight - innerPad
            val contentWidth = (contentRightX - contentLeftX).toInt().coerceAtLeast(300)

            // Pre-render the static design chrome (backdrop, masthead, showcase panel, badge, Surah range, footer)
            val chromeBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val chromeCanvas = Canvas(chromeBitmap)

            val brandTitle = when (lang) {
                LANG_BN -> "নূর বাংলা"
                LANG_HI -> "नूर बांग्ला"
                else -> "Nur Bangla"
            }
            val dateLine = "${entry.gregorianDate(lang)}  •  ${entry.hijriDate(lang)}"
            val footerLabel = when (lang) {
                LANG_BN -> "নূর বাংলা • ডাউনলোড করুন"
                LANG_HI -> "नूर बांग्ला • डाउनलोड करें"
                else -> "Nur Bangla • Download"
            }

            DailyShareCardGenerator.drawCardBackdropHeaderAndFooter(
                canvas = chromeCanvas,
                width = width.toFloat(),
                height = height.toFloat(),
                design = design,
                palette = palette,
                isStory = isStory,
                outerPadTop = outerPadTop,
                outerPadBottom = outerPadBottom,
                outerLeft = outerLeft,
                outerRight = outerRight,
                headerHeight = headerHeight,
                brandTitle = brandTitle,
                dateLine = dateLine,
                specialLabel = specialLabel,
                bodyTypeface = typefaces.body,
                bodyBold = typefaces.bodyBold,
                reciterCreditLine = reciterCreditLine,
                footerLabel = footerLabel
            )

            if (isPremium) {
                if (metrics.drawShowcasePanel) {
                    ShareCardPremiumDesigns.drawPremiumPanel(chromeCanvas, panelRect, design, palette)
                }
            } else {
                ShareCardDesignRenderer.drawDesignPanel(chromeCanvas, panelRect, design, palette)
            }

            // Fixed top header inside panel: Daily Ayah badge + Surah/Ayah range reference
            val badgeText = when (lang) {
                LANG_BN -> "আজকের আয়াত"
                LANG_HI -> "आज की आयत"
                else -> "DAILY AYAH"
            }
            val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.badgeText
                typeface = typefaces.bodyBold
                textSize = 28f
            }
            val badgeLayout = DailyShareCardGenerator.buildStaticLayout(
                badgeText, badgePaint, contentWidth, Layout.Alignment.ALIGN_NORMAL, 1.0f
            )
            val badgeFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.badgeBg
                style = Paint.Style.FILL
            }
            var chromeY = panelTop + 32f
            if (metrics.badgeCentered) {
                DailyShareCardGenerator.drawCenteredBadgePill(
                    chromeCanvas, panelCenterX, chromeY, badgeLayout, badgeFillPaint, palette.ornateGold
                )
            } else {
                DailyShareCardGenerator.drawLeftAlignedBadgePill(
                    chromeCanvas, contentLeftX, chromeY, badgeLayout, badgeFillPaint, palette.ornateGold
                )
            }
            chromeY += badgeLayout.height + 16f + 16f

            val surahTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.sourceText
                typeface = typefaces.bodyBold
                textSize = 26f
            }
            val surahSubtitleText = "${passage.formattedSource(lang)}  •  ${passage.ayahCountIndicator(lang)}"
            val surahSubtitleLayout = DailyShareCardGenerator.buildStaticLayout(
                surahSubtitleText,
                surahTitlePaint,
                contentWidth,
                if (metrics.badgeCentered) Layout.Alignment.ALIGN_CENTER else Layout.Alignment.ALIGN_NORMAL,
                1.10f
            )
            chromeCanvas.save()
            chromeCanvas.translate(contentLeftX, chromeY)
            surahSubtitleLayout.draw(chromeCanvas)
            chromeCanvas.restore()
            chromeY += surahSubtitleLayout.height + 16f

            if (isPremium) {
                ShareCardPremiumDesigns.drawPremiumDivider(
                    chromeCanvas, contentLeftX, contentRightX, chromeY, design, palette
                )
            } else {
                DailyShareCardGenerator.drawOrnamentalDivider(
                    chromeCanvas, contentLeftX + 60f, contentRightX - 60f, chromeY, palette.ornateGold
                )
            }
            chromeY += 20f

            val viewportRect = RectF(
                outerLeft + 16f,
                chromeY,
                outerRight - 16f,
                panelBottom - 26f
            )

            // FULL user-selected font size (NEVER shrunk tiny — even for XXXL / XXXXL!)
            val userMul = fontSize.scaleMultiplier
            val arabicSizePx = (52f * userMul).coerceAtLeast(38f)
            val bodySizePx = (42f * userMul).coerceAtLeast(30f)
            val sourceSizePx = (28f * userMul).coerceIn(24f, 40f)

            val arabicPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.arabicText
                typeface = android.graphics.Typeface.create(typefaces.arabic, android.graphics.Typeface.BOLD)
                textSize = arabicSizePx
                isSubpixelText = true
                setShadowLayer(2.2f, 0f, 1.4f, palette.arabicShadowColor)
            }
            val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.bodyText
                typeface = typefaces.body
                textSize = bodySizePx
            }
            val sourcePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.sourceText
                typeface = typefaces.bodyBold
                textSize = sourceSizePx
            }

            // Compute exact per-ayah timing windows [startMs, endMs]
            val totalDurationMs = totalDurationSeconds.coerceAtLeast(2) * 1000L
            val resolvedDurationsMs: List<Long> = if (ayahDurationsMs.size == passage.ayahs.size && ayahDurationsMs.all { it > 0L }) {
                ayahDurationsMs
            } else {
                val weights = passage.ayahs.map { DailyInspirationCatalog.estimateAyahRecitationSeconds(it).coerceAtLeast(1.0) }
                val sumW = weights.sum().coerceAtLeast(1.0)
                val usableMs = (totalDurationMs - 600L).coerceAtLeast(1_500L)
                weights.map { w -> ((w / sumW) * usableMs).toLong().coerceAtLeast(1200L) }
            }

            val blocks = ArrayList<VerseBlock>(passage.ayahs.size)
            var cursorY = 16f
            var timeCursorMs = 0L

            for ((idx, item) in passage.ayahs.withIndex()) {
                val ayahNum = if (passage.startAyahNumber > 0) passage.startAyahNumber + idx else idx + 1
                val arabicLine = if (passage.ayahs.size > 1) {
                    "${item.arabic.trim()} ﴿${DailyAyahPassage.toArabicIndicNumber(ayahNum)}﴾"
                } else {
                    item.arabic.trim()
                }
                val meaningLine = if (passage.ayahs.size > 1) {
                    "(${BanglaUtils.formatNumber(ayahNum, lang)}) ${item.meaning(lang).trim()}"
                } else {
                    item.meaning(lang).trim()
                }

                val arLayout = DailyShareCardGenerator.buildStaticLayout(
                    arabicLine, arabicPaint, contentWidth, metrics.arabicAlignment, 1.30f
                )
                val bodyLayout = DailyShareCardGenerator.buildStaticLayout(
                    meaningLine, bodyPaint, contentWidth, metrics.bodyAlignment, 1.24f
                )

                val blockTop = cursorY
                val arabicTop = blockTop
                val meaningTop = arabicTop + arLayout.height + 22f
                val blockBottom = meaningTop + bodyLayout.height

                val durMs = resolvedDurationsMs.getOrElse(idx) { 4_000L }
                val startMs = timeCursorMs
                val endMs = startMs + durMs
                timeCursorMs = endMs + if (idx < passage.ayahs.lastIndex) INTER_AYAH_GAP_MS else 0L

                blocks.add(
                    VerseBlock(
                        index = idx,
                        ayahNumber = ayahNum,
                        arabicLayout = arLayout,
                        meaningLayout = bodyLayout,
                        arabicTopY = arabicTop,
                        meaningTopY = meaningTop,
                        blockTopY = blockTop,
                        blockBottomY = blockBottom,
                        startMs = startMs,
                        endMs = endMs
                    )
                )
                cursorY = blockBottom + 42f
            }

            val fallbackNote = if (passage.isHindiFallbackToEnglish(lang)) {
                "  •  ${DailyInspirationCatalog.HINDI_FALLBACK_NOTE}"
            } else {
                ""
            }
            val sourceText = "— ${passage.formattedSource(lang)}$fallbackNote"
            val sourceLayout = DailyShareCardGenerator.buildStaticLayout(
                sourceText, sourcePaint, contentWidth, metrics.sourceAlignment, 1.12f
            )
            val sourceTopY = cursorY + 4f
            val totalContentHeight = sourceTopY + sourceLayout.height + 24f

            // Choose clean edge-fade base color matching panel interior (opaque)
            val panelColorForFade = if (Color.alpha(palette.panelFill) >= 210) {
                ColorUtils.setAlphaComponent(palette.panelFill, 255)
            } else {
                ColorUtils.setAlphaComponent(palette.bgBottom, 255)
            }

            return AyahScrollingVideoRenderer(
                width = width,
                height = height,
                passage = passage,
                totalDurationMs = totalDurationMs,
                hasRecitationTiming = hasRecitationTiming,
                arabicSizePx = arabicSizePx,
                bodySizePx = bodySizePx,
                chromeBitmap = chromeBitmap,
                panelColorForFade = panelColorForFade,
                palette = palette,
                viewportRect = viewportRect,
                contentLeftX = contentLeftX,
                contentRightX = contentRightX,
                verseBlocks = blocks,
                sourceLayout = sourceLayout,
                sourceTopY = sourceTopY,
                totalContentHeight = totalContentHeight
            )
        }

        /**
         * Reuses the scrolling card video pipeline for Hadith videos when Bangla narration audio
         * (`.opus`) is available (v1.16). Renders the Hadith Arabic + translation + source at full
         * readability across all 40 designs, 12 themes, and 7 font sizes, scrolling smoothly in
         * sync with the narration duration.
         */
        fun createForHadith(
            context: Context,
            entry: DailyInspirationEntry,
            languageCode: String,
            theme: ShareCardTheme,
            fontSize: ShareCardFontSize = ShareCardFontSize.DEFAULT,
            design: ShareCardDesign = ShareCardDesign.DEFAULT,
            totalDurationSeconds: Int,
            narrationDurationMs: Long? = null
        ): AyahScrollingVideoRenderer {
            val lang = normalizeLanguageCode(languageCode)
            val width = ShareCardVideoGenerator.VIDEO_WIDTH
            val height = ShareCardVideoGenerator.VIDEO_HEIGHT
            val palette = DailyShareCardGenerator.resolvePaletteFor(theme, design)
            val typefaces = DailyShareCardGenerator.loadTypefaces(context, lang)
            val specialLabel = entry.specialDayLabel(lang)

            val metrics = ShareCardCatalogSpec.metricsForDesign(
                design = design,
                width = width,
                isStory = true,
                hasSpecialDay = specialLabel != null,
                hasReciterCredit = false
            )
            val outerLeft = metrics.outerLeft
            val outerRight = metrics.outerRight
            val innerPad = metrics.innerPadX
            val headerHeight = metrics.headerHeight
            val footerHeight = metrics.footerHeight

            val brandTitle = when (lang) {
                LANG_BN -> "নূর বাংলা"
                LANG_HI -> "नूर बांग्ला"
                else -> "Nur Bangla"
            }
            val dateLine = "${entry.gregorianDate(lang)}  •  ${entry.hijriDate(lang)}"
            val footerLabel = when (lang) {
                LANG_BN -> "নূর বাংলা • ডাউনলোড করুন"
                LANG_HI -> "नूर बांग्ला • डाउनलोड करें"
                else -> "Nur Bangla • Download"
            }

            val chromeBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val chromeCanvas = Canvas(chromeBitmap)
            DailyShareCardGenerator.drawCardBackdropHeaderAndFooter(
                canvas = chromeCanvas,
                width = width.toFloat(),
                height = height.toFloat(),
                design = design,
                palette = palette,
                isStory = true,
                outerPadTop = 0f,
                outerPadBottom = 0f,
                outerLeft = outerLeft,
                outerRight = outerRight,
                headerHeight = headerHeight,
                brandTitle = brandTitle,
                dateLine = dateLine,
                specialLabel = specialLabel,
                bodyTypeface = typefaces.body,
                bodyBold = typefaces.bodyBold,
                reciterCreditLine = null,
                footerLabel = footerLabel
            )

            val panelTop = headerHeight + 10f
            val panelBottom = height - footerHeight - 10f
            val panelRect = RectF(outerLeft, panelTop, outerRight, panelBottom)
            if (ShareCardPremiumDesigns.isPremium(design)) {
                if (metrics.drawShowcasePanel) {
                    ShareCardPremiumDesigns.drawPremiumPanel(chromeCanvas, panelRect, design, palette)
                }
            } else {
                ShareCardDesignRenderer.drawDesignPanel(chromeCanvas, panelRect, design, palette)
            }

            val itemHeader = when (lang) {
                LANG_BN -> "আজকের হাদিস"
                LANG_HI -> "आज की हदीस"
                else -> "HADITH OF THE DAY"
            }
            val badgeTextSize = (28f * fontSize.scaleMultiplier).coerceIn(26f, 38f)
            val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.badgeText
                typeface = typefaces.bodyBold
                textSize = badgeTextSize
                textAlign = Paint.Align.CENTER
            }
            val badgeWidth = (badgePaint.measureText(itemHeader) + 64f).coerceAtMost(panelRect.width() - 48f)
            val badgeHeight = badgeTextSize * 1.92f
            val badgeTop = panelRect.top + 32f
            val badgeRect = RectF(
                panelRect.centerX() - badgeWidth / 2f,
                badgeTop,
                panelRect.centerX() + badgeWidth / 2f,
                badgeTop + badgeHeight
            )
            chromeCanvas.drawRoundRect(
                badgeRect,
                badgeHeight / 2f,
                badgeHeight / 2f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.badgeBg }
            )
            chromeCanvas.drawRoundRect(
                badgeRect,
                badgeHeight / 2f,
                badgeHeight / 2f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 2f
                    color = ColorUtils.setAlphaComponent(palette.ornateGold, 165)
                }
            )
            chromeCanvas.drawText(
                itemHeader,
                badgeRect.centerX(),
                badgeRect.centerY() - (badgePaint.descent() + badgePaint.ascent()) / 2f,
                badgePaint
            )

            val viewportTop = badgeRect.bottom + 24f
            val viewportBottom = panelRect.bottom - 28f
            val viewportRect = RectF(panelRect.left + 12f, viewportTop, panelRect.right - 12f, viewportBottom)
            val contentLeftX = panelRect.left + innerPad
            val contentRightX = panelRect.right - innerPad
            val contentWidth = (contentRightX - contentLeftX).toInt().coerceAtLeast(300)

            val userMul = fontSize.scaleMultiplier
            // v1.16: Hadith video scrolling text shows ONLY the selected-language text (NO Arabic matn).
            val arabicSizePx = 0f
            val bodySizePx = (44f * userMul).coerceIn(34f, 74f)
            val sourceSizePx = (28f * userMul).coerceIn(24f, 40f)

            val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.bodyText
                typeface = typefaces.body
                textSize = bodySizePx
            }
            val sourcePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.sourceText
                typeface = typefaces.bodyBold
                textSize = sourceSizePx
            }

            val totalDurationMs = totalDurationSeconds.coerceAtLeast(2) * 1000L
            val blockEndMs = (narrationDurationMs ?: totalDurationMs).coerceIn(1_500L, totalDurationMs)

            val bodyLayout = DailyShareCardGenerator.buildStaticLayout(
                entry.hadith.meaning(lang).trim(), bodyPaint, contentWidth, metrics.bodyAlignment, 1.24f
            )
            val blockTop = 16f
            val meaningTop = blockTop
            val blockBottom = meaningTop + bodyLayout.height

            val blocks = listOf(
                VerseBlock(
                    index = 0,
                    ayahNumber = 1,
                    arabicLayout = null,
                    meaningLayout = bodyLayout,
                    arabicTopY = blockTop,
                    meaningTopY = meaningTop,
                    blockTopY = blockTop,
                    blockBottomY = blockBottom,
                    startMs = 0L,
                    endMs = blockEndMs
                )
            )

            val fallbackNote = if (entry.hadith.isHindiFallbackToEnglish(lang)) {
                "  •  ${DailyInspirationCatalog.HINDI_FALLBACK_NOTE}"
            } else {
                ""
            }
            val sourceText = "— ${entry.hadith.source(lang)}$fallbackNote"
            val sourceLayout = DailyShareCardGenerator.buildStaticLayout(
                sourceText, sourcePaint, contentWidth, metrics.sourceAlignment, 1.12f
            )
            val sourceTopY = blockBottom + 36f
            val totalContentHeight = sourceTopY + sourceLayout.height + 24f

            val panelColorForFade = if (Color.alpha(palette.panelFill) >= 210) {
                ColorUtils.setAlphaComponent(palette.panelFill, 255)
            } else {
                ColorUtils.setAlphaComponent(palette.bgBottom, 255)
            }

            val placeholderPassage = DailyAyahPassage(
                ayahs = emptyList(),
                surahNumber = 0,
                startAyahNumber = 0,
                endAyahNumber = 0,
                surahNameBn = entry.hadith.sourceBn,
                surahNameEn = entry.hadith.sourceEn,
                surahNameHi = entry.hadith.source(LANG_HI)
            )

            return AyahScrollingVideoRenderer(
                width = width,
                height = height,
                passage = placeholderPassage,
                totalDurationMs = totalDurationMs,
                hasRecitationTiming = narrationDurationMs != null && narrationDurationMs > 0L,
                arabicSizePx = arabicSizePx,
                bodySizePx = bodySizePx,
                chromeBitmap = chromeBitmap,
                panelColorForFade = panelColorForFade,
                palette = palette,
                viewportRect = viewportRect,
                contentLeftX = contentLeftX,
                contentRightX = contentRightX,
                verseBlocks = blocks,
                sourceLayout = sourceLayout,
                sourceTopY = sourceTopY,
                totalContentHeight = totalContentHeight
            )
        }

        /**
         * Creates an upward-scrolling 1080x1920 video renderer for a single Dua & Azkar entry
         * (v1.20 Feature 3), strictly following the v1.20 order:
         * Heading (badge) -> Benefit (ফজিলত) -> Translation -> Transliteration -> Arabic -> When/How -> Reference.
         */
        fun createForDua(
            context: Context,
            entry: DailyInspirationEntry,
            dua: DuaItem,
            languageCode: String,
            theme: ShareCardTheme,
            design: ShareCardDesign,
            fontSize: ShareCardFontSize,
            totalDurationSeconds: Int,
            narrationDurationMs: Long? = null
        ): AyahScrollingVideoRenderer {
            val lang = normalizeLanguageCode(languageCode)
            val width = ShareCardVideoGenerator.VIDEO_WIDTH
            val height = ShareCardVideoGenerator.VIDEO_HEIGHT
            val palette = DailyShareCardGenerator.resolvePaletteFor(theme, design)
            val typefaces = DailyShareCardGenerator.loadTypefaces(context, lang)

            val metrics = ShareCardCatalogSpec.metricsForDesign(
                design = design,
                width = width,
                isStory = true,
                hasSpecialDay = false,
                hasReciterCredit = false
            )
            val outerLeft = metrics.outerLeft
            val outerRight = metrics.outerRight
            val innerPad = metrics.innerPadX
            val headerHeight = metrics.headerHeight
            val footerHeight = metrics.footerHeight

            val brandTitle = when (lang) {
                LANG_BN -> "নূর বাংলা"
                LANG_HI -> "नूर बांग्ला"
                else -> "Nur Bangla"
            }
            val dateLine = "${entry.gregorianDate(lang)}  •  ${entry.hijriDate(lang)}"
            val footerLabel = when (lang) {
                LANG_BN -> "নূর বাংলা • ডাউনলোড করুন"
                LANG_HI -> "नूर बांग्ला • डाउनलोड करें"
                else -> "Nur Bangla • Download"
            }

            val chromeBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val chromeCanvas = Canvas(chromeBitmap)
            DailyShareCardGenerator.drawCardBackdropHeaderAndFooter(
                canvas = chromeCanvas,
                width = width.toFloat(),
                height = height.toFloat(),
                design = design,
                palette = palette,
                isStory = true,
                outerPadTop = 0f,
                outerPadBottom = 0f,
                outerLeft = outerLeft,
                outerRight = outerRight,
                headerHeight = headerHeight,
                brandTitle = brandTitle,
                dateLine = dateLine,
                specialLabel = dua.category.title(lang),
                bodyTypeface = typefaces.body,
                bodyBold = typefaces.bodyBold,
                reciterCreditLine = null,
                footerLabel = footerLabel
            )

            val panelTop = headerHeight + 10f
            val panelBottom = height - footerHeight - 10f
            val panelRect = RectF(outerLeft, panelTop, outerRight, panelBottom)
            if (ShareCardPremiumDesigns.isPremium(design)) {
                if (metrics.drawShowcasePanel) {
                    ShareCardPremiumDesigns.drawPremiumPanel(chromeCanvas, panelRect, design, palette)
                }
            } else {
                ShareCardDesignRenderer.drawDesignPanel(chromeCanvas, panelRect, design, palette)
            }

            val itemHeader = dua.title(lang).ifBlank {
                tr(lang, "মাসনুন দোয়া", "Authentic Dua", "मसनून दुआ")
            }
            val badgeTextSize = (26f * fontSize.scaleMultiplier).coerceIn(22f, 34f)
            val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.badgeText
                typeface = typefaces.bodyBold
                textSize = badgeTextSize
            }
            val maxBadgeContentWidth = (panelRect.width() - 96f).toInt().coerceAtLeast(240)
            val badgeLayout = DailyShareCardGenerator.buildStaticLayout(
                itemHeader, badgePaint, maxBadgeContentWidth, Layout.Alignment.ALIGN_CENTER, 1.12f
            )
            val badgeWidth = (0 until badgeLayout.lineCount)
                .maxOfOrNull { badgeLayout.getLineWidth(it) }
                ?.plus(52f)
                ?.coerceIn(220f, panelRect.width() - 48f)
                ?: (panelRect.width() - 64f)
            val badgeHeight = badgeLayout.height + 26f
            val badgeTop = panelRect.top + 28f
            val badgeRect = RectF(
                panelRect.centerX() - badgeWidth / 2f,
                badgeTop,
                panelRect.centerX() + badgeWidth / 2f,
                badgeTop + badgeHeight
            )
            chromeCanvas.drawRoundRect(
                badgeRect,
                22f,
                22f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.badgeBg }
            )
            chromeCanvas.drawRoundRect(
                badgeRect,
                22f,
                22f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 2f
                    color = ColorUtils.setAlphaComponent(palette.ornateGold, 165)
                }
            )
            chromeCanvas.save()
            chromeCanvas.translate(panelRect.centerX() - maxBadgeContentWidth / 2f, badgeTop + 13f)
            badgeLayout.draw(chromeCanvas)
            chromeCanvas.restore()

            val viewportTop = badgeRect.bottom + 22f
            val viewportBottom = panelRect.bottom - 26f
            val viewportRect = RectF(panelRect.left + 12f, viewportTop, panelRect.right - 12f, viewportBottom)
            val contentLeftX = panelRect.left + innerPad
            val contentRightX = panelRect.right - innerPad
            val contentWidth = (contentRightX - contentLeftX).toInt().coerceAtLeast(300)

            val userMul = fontSize.scaleMultiplier
            val arabicSizePx = (48f * userMul).coerceIn(36f, 76f)
            val bodySizePx = (38f * userMul).coerceIn(30f, 64f)
            val sourceSizePx = (26f * userMul).coerceIn(22f, 38f)

            val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.bodyText
                typeface = typefaces.body
                textSize = bodySizePx
            }
            val arabicPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.arabicText
                typeface = Typeface.create(typefaces.arabic, Typeface.BOLD)
                textSize = arabicSizePx
                isSubpixelText = true
                setShadowLayer(2.2f, 0f, 1.4f, palette.arabicShadowColor)
            }
            val sourcePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.sourceText
                typeface = typefaces.bodyBold
                textSize = sourceSizePx
            }

            // v1.20 Dua order: Benefit -> Translation -> Transliteration -> Arabic -> When/How -> Reference
            val bodyText = buildString {
                val benefitText = dua.benefit(lang)
                if (benefitText.isNotBlank()) {
                    appendLine("${tr(lang, "ফজিলত", "Benefit", "फ़ज़ीलत")}: $benefitText")
                    appendLine()
                }
                appendLine(dua.meaning(lang))
                val translit = dua.transliteration(lang)
                if (translit.isNotBlank()) {
                    appendLine()
                    append("${tr(lang, "উচ্চারণ", "Transliteration", "उच्चारण")}: $translit")
                }
            }.trim()

            val bodyLayout = DailyShareCardGenerator.buildStaticLayout(
                bodyText, bodyPaint, contentWidth, metrics.bodyAlignment, 1.22f
            )
            val arabicLayout = if (dua.arabic.isNotBlank()) {
                DailyShareCardGenerator.buildStaticLayout(
                    dua.arabic.trim(), arabicPaint, contentWidth, metrics.arabicAlignment, 1.32f
                )
            } else {
                null
            }

            val totalDurationMs = totalDurationSeconds.coerceAtLeast(2) * 1000L
            val blockEndMs = (narrationDurationMs ?: totalDurationMs).coerceIn(1_500L, totalDurationMs)
            val blockTop = 16f
            val meaningTop = blockTop
            val arabicTop = meaningTop + bodyLayout.height + 32f
            val blockBottom = if (arabicLayout != null) {
                arabicTop + arabicLayout.height
            } else {
                meaningTop + bodyLayout.height
            }

            val blocks = listOf(
                VerseBlock(
                    index = 0,
                    ayahNumber = 1,
                    arabicLayout = arabicLayout,
                    meaningLayout = bodyLayout,
                    arabicTopY = arabicTop,
                    meaningTopY = meaningTop,
                    blockTopY = blockTop,
                    blockBottomY = blockBottom,
                    startMs = 0L,
                    endMs = blockEndMs
                )
            )

            val sourceText = buildString {
                val whenText = dua.whenToRead(lang)
                val howText = dua.howToDo(lang)
                if (whenText.isNotBlank()) {
                    appendLine("${tr(lang, "কখন পড়বেন", "When", "कब पढ़ें")}: $whenText")
                }
                if (howText.isNotBlank()) {
                    appendLine("${tr(lang, "কীভাবে আমল করবেন", "How", "कैसे अमल करें")}: $howText")
                }
                val ref = dua.reference(lang)
                if (ref.isNotBlank()) {
                    append("— $ref")
                }
            }.trim()
            val sourceLayout = DailyShareCardGenerator.buildStaticLayout(
                sourceText, sourcePaint, contentWidth, metrics.sourceAlignment, 1.14f
            )
            val sourceTopY = blockBottom + 32f
            val totalContentHeight = sourceTopY + sourceLayout.height + 24f

            val panelColorForFade = if (Color.alpha(palette.panelFill) >= 210) {
                ColorUtils.setAlphaComponent(palette.panelFill, 255)
            } else {
                ColorUtils.setAlphaComponent(palette.bgBottom, 255)
            }

            val placeholderPassage = DailyAyahPassage(
                ayahs = emptyList(),
                surahNumber = 0,
                startAyahNumber = 0,
                endAyahNumber = 0,
                surahNameBn = dua.titleBn,
                surahNameEn = dua.titleEn,
                surahNameHi = dua.title(LANG_HI)
            )

            return AyahScrollingVideoRenderer(
                width = width,
                height = height,
                passage = placeholderPassage,
                totalDurationMs = totalDurationMs,
                hasRecitationTiming = narrationDurationMs != null && narrationDurationMs > 0L,
                arabicSizePx = if (arabicLayout != null) arabicSizePx else 0f,
                bodySizePx = bodySizePx,
                chromeBitmap = chromeBitmap,
                panelColorForFade = panelColorForFade,
                palette = palette,
                viewportRect = viewportRect,
                contentLeftX = contentLeftX,
                contentRightX = contentRightX,
                verseBlocks = blocks,
                sourceLayout = sourceLayout,
                sourceTopY = sourceTopY,
                totalContentHeight = totalContentHeight
            )
        }
    }
}
