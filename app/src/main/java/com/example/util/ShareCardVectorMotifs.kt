package com.example.util

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.core.graphics.ColorUtils
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Reusable high-craft geometric & architectural vector primitives used across all 40
 * [ShareCardDesign] backgrounds, frames, ornaments, and miniature thumbnails (v1.15).
 */
internal object ShareCardVectorMotifs {

    fun drawEightPointStar(canvas: Canvas, cx: Float, cy: Float, radius: Float, paint: Paint) {
        val r = radius * 0.72f
        canvas.save()
        canvas.drawRect(cx - r, cy - r, cx + r, cy + r, paint)
        canvas.rotate(45f, cx, cy)
        canvas.drawRect(cx - r, cy - r, cx + r, cy + r, paint)
        canvas.restore()
    }

    fun drawSolidEightPointStar(canvas: Canvas, cx: Float, cy: Float, radius: Float, paint: Paint) {
        val r = radius * 0.72f
        canvas.save()
        canvas.drawRect(cx - r, cy - r, cx + r, cy + r, paint)
        canvas.rotate(45f, cx, cy)
        canvas.drawRect(cx - r, cy - r, cx + r, cy + r, paint)
        canvas.restore()
    }

    fun drawTwelvePointStar(canvas: Canvas, cx: Float, cy: Float, radius: Float, paint: Paint) {
        val r = radius * 0.72f
        for (deg in listOf(0f, 30f, 60f)) {
            canvas.save()
            canvas.rotate(deg, cx, cy)
            canvas.drawRect(cx - r, cy - r, cx + r, cy + r, paint)
            canvas.restore()
        }
        canvas.drawCircle(cx, cy, radius * 0.36f, paint)
    }

    fun drawQuatrefoil(canvas: Canvas, cx: Float, cy: Float, radius: Float, paint: Paint) {
        val lobeR = radius * 0.44f
        val d = radius * 0.42f
        val path = Path().apply {
            addCircle(cx, cy - d, lobeR, Path.Direction.CW)
            addCircle(cx + d, cy, lobeR, Path.Direction.CW)
            addCircle(cx, cy + d, lobeR, Path.Direction.CW)
            addCircle(cx - d, cy, lobeR, Path.Direction.CW)
        }
        canvas.drawPath(path, paint)
        canvas.drawCircle(cx, cy, radius * 0.16f, paint)
    }

    fun drawRosette(canvas: Canvas, cx: Float, cy: Float, r: Float, stroke: Paint, fill: Paint? = null) {
        for (i in 0 until 8) {
            val a = i * PI / 4.0
            val px = cx + (cos(a) * r * 0.52f).toFloat()
            val py = cy + (sin(a) * r * 0.52f).toFloat()
            if (fill != null) canvas.drawCircle(px, py, r * 0.30f, fill)
            canvas.drawCircle(px, py, r * 0.30f, stroke)
        }
        if (fill != null) canvas.drawCircle(cx, cy, r * 0.24f, fill)
        canvas.drawCircle(cx, cy, r * 0.24f, stroke)
    }

    fun drawFourPointSparkle(canvas: Canvas, cx: Float, cy: Float, r: Float, paint: Paint) {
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

    fun drawCrescentMoon(canvas: Canvas, cx: Float, cy: Float, r: Float, fillColor: Int, bgCutColor: Int) {
        val moonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = fillColor
        }
        val cutPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = bgCutColor
        }
        canvas.drawCircle(cx, cy, r, moonPaint)
        canvas.drawCircle(cx + r * 0.36f, cy - r * 0.14f, r * 0.80f, cutPaint)
    }

    fun drawCrescentOutline(canvas: Canvas, cx: Float, cy: Float, r: Float, stroke: Paint, fill: Paint) {
        val rect = RectF(cx - r, cy - r, cx + r, cy + r)
        canvas.drawArc(rect, 35f, 250f, false, stroke)
        val inner = RectF(cx - r * 0.66f, cy - r * 0.66f, cx + r * 0.66f, cy + r * 0.66f)
        canvas.drawArc(inner, 45f, 230f, false, stroke)
        drawFourPointSparkle(canvas, cx + r * 0.42f, cy - r * 0.16f, (r * 0.24f).coerceAtLeast(2f), fill)
    }

    fun drawHangingLantern(
        canvas: Canvas,
        cx: Float,
        chainTopY: Float,
        lanternTopY: Float,
        size: Float,
        stroke: Paint,
        fill: Paint,
        glowPaint: Paint
    ) {
        canvas.drawLine(cx, chainTopY, cx, lanternTopY, stroke)
        // Top cap dome
        val capPath = Path().apply {
            moveTo(cx - size * 0.26f, lanternTopY + size * 0.22f)
            quadTo(cx, lanternTopY - size * 0.04f, cx + size * 0.26f, lanternTopY + size * 0.22f)
            close()
        }
        canvas.drawPath(capPath, fill)
        canvas.drawPath(capPath, stroke)

        // Hexagonal lantern body
        val body = Path().apply {
            moveTo(cx - size * 0.26f, lanternTopY + size * 0.22f)
            lineTo(cx + size * 0.26f, lanternTopY + size * 0.22f)
            lineTo(cx + size * 0.36f, lanternTopY + size * 0.62f)
            lineTo(cx + size * 0.18f, lanternTopY + size * 0.94f)
            lineTo(cx - size * 0.18f, lanternTopY + size * 0.94f)
            lineTo(cx - size * 0.36f, lanternTopY + size * 0.62f)
            close()
        }
        canvas.drawPath(body, fill)
        canvas.drawPath(body, stroke)
        // Warm inner flame glow
        canvas.drawCircle(cx, lanternTopY + size * 0.56f, size * 0.14f, glowPaint)
        // Bottom finial drop
        canvas.drawLine(cx, lanternTopY + size * 0.94f, cx, lanternTopY + size * 1.12f, stroke)
        canvas.drawCircle(cx, lanternTopY + size * 1.14f, (size * 0.06f).coerceAtLeast(1.4f), glowPaint)
    }

    /**
     * Builds a pointed Mughal/Islamic ogee arch path enclosing [rect], with arch rise [archRise].
     */
    fun buildPointedArchPath(rect: RectF, archRise: Float): Path {
        val cx = rect.centerX()
        val shoulderY = (rect.top + archRise).coerceAtMost(rect.bottom - 20f)
        return Path().apply {
            moveTo(rect.left, rect.bottom)
            lineTo(rect.left, shoulderY)
            cubicTo(
                rect.left, shoulderY - archRise * 0.55f,
                cx - rect.width() * 0.20f, rect.top + archRise * 0.20f,
                cx, rect.top
            )
            cubicTo(
                cx + rect.width() * 0.20f, rect.top + archRise * 0.20f,
                rect.right, shoulderY - archRise * 0.55f,
                rect.right, shoulderY
            )
            lineTo(rect.right, rect.bottom)
            close()
        }
    }

    /**
     * Builds a scalloped/cusped Islamic arch path (inspired by Ramadan arch greeting frames).
     */
    fun buildScallopedArchPath(rect: RectF, archRise: Float): Path {
        val cx = rect.centerX()
        val shoulderY = (rect.top + archRise).coerceAtMost(rect.bottom - 20f)
        val w = rect.width()
        return Path().apply {
            moveTo(rect.left, rect.bottom)
            lineTo(rect.left, shoulderY)
            // Left 3 cusps ascending to apex
            quadTo(rect.left - w * 0.02f, shoulderY - archRise * 0.16f, rect.left + w * 0.09f, shoulderY - archRise * 0.28f)
            quadTo(rect.left + w * 0.06f, shoulderY - archRise * 0.48f, rect.left + w * 0.21f, shoulderY - archRise * 0.58f)
            quadTo(rect.left + w * 0.24f, shoulderY - archRise * 0.80f, rect.left + w * 0.37f, shoulderY - archRise * 0.84f)
            quadTo(cx - w * 0.06f, rect.top + archRise * 0.04f, cx, rect.top)
            // Right 3 cusps descending symmetrically
            quadTo(cx + w * 0.06f, rect.top + archRise * 0.04f, rect.right - w * 0.37f, shoulderY - archRise * 0.84f)
            quadTo(rect.right - w * 0.24f, shoulderY - archRise * 0.80f, rect.right - w * 0.21f, shoulderY - archRise * 0.58f)
            quadTo(rect.right - w * 0.06f, shoulderY - archRise * 0.48f, rect.right - w * 0.09f, shoulderY - archRise * 0.28f)
            quadTo(rect.right + w * 0.02f, shoulderY - archRise * 0.16f, rect.right, shoulderY)
            lineTo(rect.right, rect.bottom)
            close()
        }
    }

    /**
     * Builds a Moorish / Moroccan horseshoe keyhole Mihrab arch enclosing [rect].
     */
    fun buildHorseshoeMihrabPath(rect: RectF, archRise: Float): Path {
        val cx = rect.centerX()
        val w = rect.width()
        val neckY = (rect.top + archRise).coerceAtMost(rect.bottom - 24f)
        val pinch = w * 0.045f
        return Path().apply {
            moveTo(rect.left + pinch, rect.bottom)
            lineTo(rect.left + pinch, neckY)
            // Bulge outward then curve cleanly to pointed top
            cubicTo(
                rect.left - w * 0.05f, neckY - archRise * 0.32f,
                rect.left + w * 0.04f, rect.top + archRise * 0.14f,
                cx, rect.top
            )
            cubicTo(
                rect.right - w * 0.04f, rect.top + archRise * 0.14f,
                rect.right + w * 0.05f, neckY - archRise * 0.32f,
                rect.right - pinch, neckY
            )
            lineTo(rect.right - pinch, rect.bottom)
            close()
        }
    }

    /**
     * Builds an octagonal beveled panel path enclosing [rect].
     */
    fun buildBeveledOctagonPath(rect: RectF, bevel: Float): Path {
        val b = bevel.coerceAtMost(min(rect.width(), rect.height()) * 0.24f)
        return Path().apply {
            moveTo(rect.left + b, rect.top)
            lineTo(rect.right - b, rect.top)
            lineTo(rect.right, rect.top + b)
            lineTo(rect.right, rect.bottom - b)
            lineTo(rect.right - b, rect.bottom)
            lineTo(rect.left + b, rect.bottom)
            lineTo(rect.left, rect.bottom - b)
            lineTo(rect.left, rect.top + b)
            close()
        }
    }

    /**
     * Builds a stepped-corner luxury folio path enclosing [rect].
     */
    fun buildSteppedCornerPath(rect: RectF, step: Float): Path {
        val s = step.coerceAtMost(min(rect.width(), rect.height()) * 0.14f)
        return Path().apply {
            moveTo(rect.left + s, rect.top)
            lineTo(rect.right - s, rect.top)
            lineTo(rect.right - s, rect.top + s)
            lineTo(rect.right, rect.top + s)
            lineTo(rect.right, rect.bottom - s)
            lineTo(rect.right - s, rect.bottom - s)
            lineTo(rect.right - s, rect.bottom)
            lineTo(rect.left + s, rect.bottom)
            lineTo(rect.left + s, rect.bottom - s)
            lineTo(rect.left, rect.bottom - s)
            lineTo(rect.left, rect.top + s)
            lineTo(rect.left + s, rect.top + s)
            close()
        }
    }

    /**
     * Builds an elongated diamond-tipped hexagonal medallion enclosing [rect].
     */
    fun buildDiamondHexPath(rect: RectF, tipH: Float): Path {
        val cx = rect.centerX()
        val th = tipH.coerceAtMost(rect.height() * 0.14f)
        return Path().apply {
            moveTo(cx, rect.top)
            lineTo(rect.right, rect.top + th)
            lineTo(rect.right, rect.bottom - th)
            lineTo(cx, rect.bottom)
            lineTo(rect.left, rect.bottom - th)
            lineTo(rect.left, rect.top + th)
            close()
        }
    }

    /**
     * Draws baroque corner flourish scrollwork strictly anchored to a corner.
     */
    fun drawBaroqueCornerFlourish(
        canvas: Canvas,
        cornerX: Float,
        cornerY: Float,
        dirX: Float,
        dirY: Float,
        size: Float,
        stroke: Paint,
        fill: Paint
    ) {
        val p1 = Path().apply {
            moveTo(cornerX, cornerY)
            lineTo(cornerX + dirX * size, cornerY)
            quadTo(
                cornerX + dirX * size * 0.72f, cornerY + dirY * size * 0.24f,
                cornerX + dirX * size * 0.42f, cornerY + dirY * size * 0.16f
            )
            quadTo(
                cornerX + dirX * size * 0.18f, cornerY + dirY * size * 0.18f,
                cornerX + dirX * size * 0.16f, cornerY + dirY * size * 0.42f
            )
            quadTo(
                cornerX + dirX * size * 0.24f, cornerY + dirY * size * 0.72f,
                cornerX, cornerY + dirY * size
            )
            close()
        }
        canvas.drawPath(p1, stroke)
        // Outer graceful curling tendrils
        val curlX = Path().apply {
            moveTo(cornerX + dirX * size * 0.12f, cornerY + dirY * size * 0.12f)
            cubicTo(
                cornerX + dirX * size * 0.55f, cornerY + dirY * size * 0.08f,
                cornerX + dirX * size * 0.92f, cornerY + dirY * size * 0.34f,
                cornerX + dirX * size * 0.78f, cornerY + dirY * size * 0.54f
            )
        }
        val curlY = Path().apply {
            moveTo(cornerX + dirX * size * 0.12f, cornerY + dirY * size * 0.12f)
            cubicTo(
                cornerX + dirX * size * 0.08f, cornerY + dirY * size * 0.55f,
                cornerX + dirX * size * 0.34f, cornerY + dirY * size * 0.92f,
                cornerX + dirX * size * 0.54f, cornerY + dirY * size * 0.78f
            )
        }
        canvas.drawPath(curlX, stroke)
        canvas.drawPath(curlY, stroke)
        canvas.drawCircle(cornerX + dirX * size * 0.22f, cornerY + dirY * size * 0.22f, (size * 0.07f).coerceAtLeast(1.8f), fill)
        canvas.drawCircle(cornerX + dirX * size * 0.78f, cornerY + dirY * size * 0.54f, (size * 0.045f).coerceAtLeast(1.2f), fill)
        canvas.drawCircle(cornerX + dirX * size * 0.54f, cornerY + dirY * size * 0.78f, (size * 0.045f).coerceAtLeast(1.2f), fill)
    }

    /**
     * Draws an Ottoman stylized tulip blossom centered at (cx, cy).
     */
    fun drawOttomanTulip(canvas: Canvas, cx: Float, cy: Float, h: Float, fill: Paint, accent: Paint) {
        val w = h * 0.52f
        val cup = Path().apply {
            moveTo(cx, cy + h * 0.42f)
            cubicTo(cx - w, cy + h * 0.24f, cx - w * 0.95f, cy - h * 0.28f, cx - w * 0.45f, cy - h * 0.46f)
            quadTo(cx - w * 0.15f, cy - h * 0.12f, cx, cy - h * 0.54f)
            quadTo(cx + w * 0.15f, cy - h * 0.12f, cx + w * 0.45f, cy - h * 0.46f)
            cubicTo(cx + w * 0.95f, cy - h * 0.28f, cx + w, cy + h * 0.24f, cx, cy + h * 0.42f)
            close()
        }
        canvas.drawPath(cup, fill)
        canvas.drawCircle(cx, cy - h * 0.12f, (h * 0.09f).coerceAtLeast(1.2f), accent)
    }

    /**
     * Draws a soft mosque dome & twin minaret silhouette crown centered at (cx, baseY).
     */
    fun drawMosqueCrownSilhouette(canvas: Canvas, cx: Float, baseY: Float, s: Float, fill: Paint, stroke: Paint) {
        val p = Path().apply {
            moveTo(cx - 172f * s, baseY)
            lineTo(cx - 172f * s, baseY - 22f * s)
            lineTo(cx - 150f * s, baseY - 22f * s)
            lineTo(cx - 150f * s, baseY - 82f * s)
            lineTo(cx - 142f * s, baseY - 104f * s)
            lineTo(cx - 134f * s, baseY - 82f * s)
            lineTo(cx - 134f * s, baseY - 28f * s)
            lineTo(cx - 108f * s, baseY - 28f * s)
            quadTo(cx - 84f * s, baseY - 64f * s, cx - 60f * s, baseY - 28f * s)
            cubicTo(cx - 52f * s, baseY - 82f * s, cx - 18f * s, baseY - 98f * s, cx, baseY - 118f * s)
            cubicTo(cx + 18f * s, baseY - 98f * s, cx + 52f * s, baseY - 82f * s, cx + 60f * s, baseY - 28f * s)
            quadTo(cx + 84f * s, baseY - 64f * s, cx + 108f * s, baseY - 28f * s)
            lineTo(cx + 134f * s, baseY - 28f * s)
            lineTo(cx + 134f * s, baseY - 82f * s)
            lineTo(cx + 142f * s, baseY - 104f * s)
            lineTo(cx + 150f * s, baseY - 82f * s)
            lineTo(cx + 150f * s, baseY - 22f * s)
            lineTo(cx + 172f * s, baseY - 22f * s)
            lineTo(cx + 172f * s, baseY)
            close()
        }
        canvas.drawPath(p, fill)
        canvas.drawPath(p, stroke)
    }

    /**
     * Draws a scalloped continuous lace eyelet border along [rect].
     */
    fun drawLaceScallopBorder(canvas: Canvas, rect: RectF, scallopStep: Float, stroke: Paint, dotFill: Paint) {
        val r = scallopStep * 0.48f
        // Top & bottom edges
        var x = rect.left + r
        while (x <= rect.right - r * 0.6f) {
            canvas.drawArc(RectF(x - r, rect.top - r, x + r, rect.top + r), 180f, 180f, false, stroke)
            canvas.drawCircle(x, rect.top - r * 0.35f, (r * 0.16f).coerceAtLeast(1f), dotFill)
            canvas.drawArc(RectF(x - r, rect.bottom - r, x + r, rect.bottom + r), 0f, 180f, false, stroke)
            canvas.drawCircle(x, rect.bottom + r * 0.35f, (r * 0.16f).coerceAtLeast(1f), dotFill)
            x += scallopStep
        }
        // Left & right edges
        var y = rect.top + r
        while (y <= rect.bottom - r * 0.6f) {
            canvas.drawArc(RectF(rect.left - r, y - r, rect.left + r, y + r), 90f, 180f, false, stroke)
            canvas.drawCircle(rect.left - r * 0.35f, y, (r * 0.16f).coerceAtLeast(1f), dotFill)
            canvas.drawArc(RectF(rect.right - r, y - r, rect.right + r, y + r), 270f, 180f, false, stroke)
            canvas.drawCircle(rect.right + r * 0.35f, y, (r * 0.16f).coerceAtLeast(1f), dotFill)
            y += scallopStep
        }
    }

    /**
     * Draws an olive/botanical floral sprig.
     */
    fun drawBotanicalSprig(
        canvas: Canvas,
        startX: Float,
        startY: Float,
        length: Float,
        angleDeg: Float,
        stroke: Paint,
        leafFill: Paint
    ) {
        canvas.save()
        canvas.translate(startX, startY)
        canvas.rotate(angleDeg)
        val stem = Path().apply {
            moveTo(0f, 0f)
            quadTo(length * 0.5f, -length * 0.14f, length, 0f)
        }
        canvas.drawPath(stem, stroke)
        for (i in 1..4) {
            val t = i / 5f
            val lx = length * t
            val ly = -length * 0.08f * sin(t * PI).toFloat()
            val lw = length * 0.11f
            val lh = length * 0.055f
            canvas.save()
            canvas.translate(lx, ly)
            canvas.rotate(-32f)
            canvas.drawOval(RectF(0f, -lh, lw, lh), leafFill)
            canvas.drawOval(RectF(0f, -lh, lw, lh), stroke)
            canvas.restore()

            canvas.save()
            canvas.translate(lx, ly)
            canvas.rotate(32f)
            canvas.drawOval(RectF(0f, -lh, lw, lh), leafFill)
            canvas.drawOval(RectF(0f, -lh, lw, lh), stroke)
            canvas.restore()
        }
        canvas.restore()
    }

    /**
     * Draws a scalloped diamond calligraphic divider between Arabic and translation.
     */
    fun drawCalligraphicDivider(canvas: Canvas, startX: Float, endX: Float, y: Float, color: Int, scale: Float = 1f) {
        val midX = (startX + endX) * 0.5f
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = ColorUtils.setAlphaComponent(color, 185)
            strokeWidth = (2.2f * scale).coerceAtLeast(1.1f)
            strokeCap = Paint.Cap.ROUND
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.FILL
        }
        val gap = 28f * scale
        if (midX - gap > startX) {
            canvas.drawLine(startX, y, midX - gap, y, linePaint)
            canvas.drawLine(midX + gap, y, endX, y, linePaint)
        }
        // Central gold calligraphic diamond + twin flanking beads
        val d = 9f * scale
        val diamond = Path().apply {
            moveTo(midX, y - d)
            lineTo(midX + d * 1.25f, y)
            lineTo(midX, y + d)
            lineTo(midX - d * 1.25f, y)
            close()
        }
        canvas.drawPath(diamond, fillPaint)
        canvas.drawCircle(midX - gap * 0.72f, y, (3.2f * scale).coerceAtLeast(1.2f), fillPaint)
        canvas.drawCircle(midX + gap * 0.72f, y, (3.2f * scale).coerceAtLeast(1.2f), fillPaint)
    }

    fun drawHexagon(canvas: Canvas, cx: Float, cy: Float, r: Float, paint: Paint) {
        val p = Path()
        for (i in 0 until 6) {
            val a = (i * 60.0 - 30.0) * PI / 180.0
            val px = cx + (cos(a) * r).toFloat()
            val py = cy + (sin(a) * r).toFloat()
            if (i == 0) p.moveTo(px, py) else p.lineTo(px, py)
        }
        p.close()
        canvas.drawPath(p, paint)
    }

    fun blendLighter(color: Int, ratio: Float = 0.2f): Int = ColorUtils.blendARGB(color, Color.WHITE, ratio)
    fun blendDarker(color: Int, ratio: Float = 0.2f): Int = ColorUtils.blendARGB(color, Color.BLACK, ratio)
}
