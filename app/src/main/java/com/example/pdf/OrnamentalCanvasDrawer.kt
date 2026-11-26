package com.example.pdf

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.cos
import kotlin.math.sin

/**
 * High-precision vector ornamental border, damask watermark background, and filigree art engine
 * for Android Canvas / PdfDocument. Uses smooth continuous scrollwork & floral arches
 * (zero plain dot-dot chains) so A4 Print Preview, Print, and PDF stay razor-sharp at any DPI.
 */
object OrnamentalCanvasDrawer {

    /**
     * Paints a rich velvet/parchment studio spotlight background overlaid with a delicate
     * translucent mandala & damask floral watermark pattern for a luxury designer look.
     */
    fun drawRoyalDamaskBackground(
        canvas: Canvas,
        width: Float,
        height: Float,
        centerColor: Int,
        edgeColor: Int,
        watermarkColor: Int,
        isMinimalWhite: Boolean = false
    ) {
        if (isMinimalWhite) {
            canvas.drawColor(Color.WHITE)
            return
        }

        // 1. Rich spotlight radial gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                width * 0.5f,
                height * 0.36f,
                maxOf(width, height) * 0.88f,
                centerColor,
                edgeColor,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width, height, bgPaint)

        // 2. Subtle atmospheric diagonal sheen
        val sheenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width, height,
                intArrayOf(
                    Color.argb(18, 255, 255, 255),
                    Color.TRANSPARENT,
                    Color.argb(26, 0, 0, 0)
                ),
                floatArrayOf(0f, 0.45f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width, height, sheenPaint)

        // 3. Soft translucent lotus mandala watermark in page center + corner halos
        val wmStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = watermarkColor
            style = Paint.Style.STROKE
            strokeWidth = 1.1f
            alpha = 20
        }
        val wmFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = watermarkColor
            style = Paint.Style.FILL
            alpha = 11
        }
        drawMandalaWatermark(canvas, width * 0.5f, height * 0.54f, 178f, wmStroke, wmFill)
        drawMandalaWatermark(canvas, width * 0.16f, height * 0.18f, 68f, wmStroke, wmFill)
        drawMandalaWatermark(canvas, width * 0.84f, height * 0.82f, 76f, wmStroke, wmFill)
    }

    /**
     * Subtle geometric corner & watermark texture for Resume/CV A4 sheets so Resume backgrounds
     * also feel designer-crafted while remaining 100% clean and legible.
     */
    fun drawSubtleResumeAccentTexture(
        canvas: Canvas,
        width: Float,
        height: Float,
        accentColor: Int,
        startX: Float = 0f
    ) {
        val softPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
            alpha = 18
        }
        // Subtle geometric arcs in bottom-right corner
        val cx = width - 16f
        val cy = height - 16f
        for (i in 1..4) {
            val r = 36f * i
            if (cx - r > startX) {
                canvas.drawCircle(cx, cy, r, softPaint)
            }
        }
    }

    private fun drawMandalaWatermark(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        strokePaint: Paint,
        fillPaint: Paint
    ) {
        canvas.save()
        canvas.translate(cx, cy)
        canvas.drawCircle(0f, 0f, radius, strokePaint)
        canvas.drawCircle(0f, 0f, radius * 0.72f, strokePaint)
        canvas.drawCircle(0f, 0f, radius * 0.36f, fillPaint)

        val petals = 12
        for (i in 0 until petals) {
            val angleDeg = i * (360f / petals)
            canvas.save()
            canvas.rotate(angleDeg)
            val petal = Path().apply {
                moveTo(0f, -radius * 0.32f)
                cubicTo(radius * 0.18f, -radius * 0.58f, radius * 0.14f, -radius * 0.88f, 0f, -radius * 0.98f)
                cubicTo(-radius * 0.14f, -radius * 0.88f, -radius * 0.18f, -radius * 0.58f, 0f, -radius * 0.32f)
                close()
            }
            canvas.drawPath(petal, strokePaint)
            if (i % 2 == 0) canvas.drawPath(petal, fillPaint)
            canvas.restore()
        }
        canvas.restore()
    }

    /**
     * Draws an ornate royal wedding frame inspired by traditional Indian gold-foil & filigree cards:
     * - Clean double framing border (NO plain dot-dot lines!)
     * - Continuous baroque vine garlands along edges on colored royal cards
     * - Intricate mirrored floral filigree scroll flourishes in all 4 corners
     */
    fun drawOrnateWeddingFrame(
        canvas: Canvas,
        pageW: Float,
        pageH: Float,
        primaryOrnamentColor: Int,
        secondaryLineColor: Int,
        isMinimalWhiteStyle: Boolean = false
    ) {
        val outerM = if (isMinimalWhiteStyle) 18f else 16f
        val innerM = if (isMinimalWhiteStyle) 24f else 26f

        val outerStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryOrnamentColor
            style = Paint.Style.STROKE
            strokeWidth = if (isMinimalWhiteStyle) 1.7f else 2.2f
        }
        val innerStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondaryLineColor
            style = Paint.Style.STROKE
            strokeWidth = 0.95f
        }

        // Crisp double border lines
        canvas.drawRect(outerM, outerM, pageW - outerM, pageH - outerM, outerStroke)
        canvas.drawRect(innerM, innerM, pageW - innerM, pageH - innerM, innerStroke)

        // Continuous scalloped floral scroll garland between outer & inner border on royal colored cards
        if (!isMinimalWhiteStyle) {
            val garlandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = primaryOrnamentColor
                style = Paint.Style.STROKE
                strokeWidth = 1.15f
                alpha = 215
            }
            val midYTop = (outerM + innerM) / 2f
            val midYBot = pageH - midYTop
            val step = 18f

            // Top & bottom continuous scallop wave garland
            val topWave = Path()
            val botWave = Path()
            var x = 82f
            topWave.moveTo(x, midYTop)
            botWave.moveTo(x, midYBot)
            while (x + step <= pageW - 82f) {
                topWave.quadTo(x + step * 0.25f, outerM + 1.8f, x + step * 0.5f, midYTop)
                topWave.quadTo(x + step * 0.75f, innerM - 1.8f, x + step, midYTop)

                botWave.quadTo(x + step * 0.25f, pageH - outerM - 1.8f, x + step * 0.5f, midYBot)
                botWave.quadTo(x + step * 0.75f, pageH - innerM + 1.8f, x + step, midYBot)
                x += step
            }
            canvas.drawPath(topWave, garlandPaint)
            canvas.drawPath(botWave, garlandPaint)

            // Left & right continuous scallop wave garland
            val midXLeft = (outerM + innerM) / 2f
            val midXRight = pageW - midXLeft
            val leftWave = Path()
            val rightWave = Path()
            var y = 82f
            leftWave.moveTo(midXLeft, y)
            rightWave.moveTo(midXRight, y)
            while (y + step <= pageH - 82f) {
                leftWave.quadTo(outerM + 1.8f, y + step * 0.25f, midXLeft, y + step * 0.5f)
                leftWave.quadTo(innerM - 1.8f, y + step * 0.75f, midXLeft, y + step)

                rightWave.quadTo(pageW - outerM - 1.8f, y + step * 0.25f, midXRight, y + step * 0.5f)
                rightWave.quadTo(pageW - innerM + 1.8f, y + step * 0.75f, midXRight, y + step)
                y += step
            }
            canvas.drawPath(leftWave, garlandPaint)
            canvas.drawPath(rightWave, garlandPaint)
        }

        // Mirrored baroque floral filigree flourishes in all 4 corners
        drawCornerFiligree(canvas, innerM + 1.5f, innerM + 1.5f, 1f, 1f, primaryOrnamentColor, secondaryLineColor)
        drawCornerFiligree(canvas, pageW - innerM - 1.5f, innerM + 1.5f, -1f, 1f, primaryOrnamentColor, secondaryLineColor)
        drawCornerFiligree(canvas, innerM + 1.5f, pageH - innerM - 1.5f, 1f, -1f, primaryOrnamentColor, secondaryLineColor)
        drawCornerFiligree(canvas, pageW - innerM - 1.5f, pageH - innerM - 1.5f, -1f, -1f, primaryOrnamentColor, secondaryLineColor)
    }

    private fun drawCornerFiligree(
        canvas: Canvas,
        ox: Float,
        oy: Float,
        sx: Float,
        sy: Float,
        primaryColor: Int,
        accentColor: Int
    ) {
        canvas.save()
        canvas.translate(ox, oy)
        canvas.scale(sx, sy)

        val strokeMain = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryColor
            style = Paint.Style.STROKE
            strokeWidth = 1.75f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val strokeFine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            style = Paint.Style.STROKE
            strokeWidth = 1.05f
            strokeCap = Paint.Cap.ROUND
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryColor
            style = Paint.Style.FILL
        }

        // Corner floral paisley medallion
        val cornerLeaf = Path().apply {
            moveTo(2f, 2f)
            cubicTo(16f, 2f, 22f, 8f, 24f, 24f)
            cubicTo(8f, 22f, 2f, 16f, 2f, 2f)
            close()
        }
        canvas.drawPath(cornerLeaf, fillPaint)

        // Inner petal accent
        val innerPetal = Path().apply {
            moveTo(6f, 6f)
            cubicTo(13f, 6f, 16f, 9f, 17f, 17f)
            cubicTo(9f, 16f, 6f, 13f, 6f, 6f)
            close()
        }
        canvas.drawPath(innerPetal, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(95, 255, 255, 255)
            style = Paint.Style.STROKE
            strokeWidth = 1f
        })

        // Sweeping horizontal floral scrollwork
        val hScroll = Path().apply {
            moveTo(20f, 6f)
            cubicTo(36f, 1f, 46f, 17f, 62f, 11f)
            cubicTo(72f, 7f, 74f, 1f, 65f, 1f)
            cubicTo(59f, 1f, 58f, 7f, 64f, 8f)
        }
        canvas.drawPath(hScroll, strokeMain)

        val hTendril = Path().apply {
            moveTo(26f, 15f)
            cubicTo(38f, 19f, 48f, 23f, 57f, 16f)
            cubicTo(50f, 27f, 34f, 26f, 23f, 19f)
        }
        canvas.drawPath(hTendril, strokeFine)
        drawPetal(canvas, 41f, 7f, 7f, 3f, -15f, fillPaint)
        drawPetal(canvas, 78f, 6f, 6f, 2.4f, 0f, fillPaint)
        canvas.drawLine(85f, 6f, 116f, 6f, strokeFine)
        drawPetal(canvas, 119f, 6f, 3.5f, 1.8f, 0f, fillPaint)

        // Sweeping vertical floral scrollwork
        val vScroll = Path().apply {
            moveTo(6f, 20f)
            cubicTo(1f, 36f, 17f, 46f, 11f, 62f)
            cubicTo(7f, 72f, 1f, 74f, 1f, 65f)
            cubicTo(1f, 59f, 7f, 58f, 8f, 64f)
        }
        canvas.drawPath(vScroll, strokeMain)

        val vTendril = Path().apply {
            moveTo(15f, 26f)
            cubicTo(19f, 38f, 23f, 48f, 16f, 57f)
            cubicTo(27f, 50f, 26f, 34f, 19f, 23f)
        }
        canvas.drawPath(vTendril, strokeFine)
        drawPetal(canvas, 7f, 41f, 3f, 7f, 15f, fillPaint)
        drawPetal(canvas, 6f, 78f, 2.4f, 6f, 0f, fillPaint)
        canvas.drawLine(6f, 85f, 6f, 116f, strokeFine)
        drawPetal(canvas, 6f, 119f, 1.8f, 3.5f, 0f, fillPaint)

        // Diagonal inner curl
        val diagScroll = Path().apply {
            moveTo(22f, 22f)
            cubicTo(31f, 24f, 35f, 33f, 30f, 38f)
            cubicTo(26f, 42f, 20f, 38f, 24f, 32f)
        }
        canvas.drawPath(diagScroll, strokeFine)

        canvas.restore()
    }

    private fun drawPetal(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        rx: Float,
        ry: Float,
        angleDeg: Float,
        paint: Paint
    ) {
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(angleDeg)
        canvas.drawOval(RectF(-rx, -ry, rx, ry), paint)
        canvas.restore()
    }

    /**
     * Draws an ornamental centered horizontal divider with a sharp floral diamond centerpiece (no dots).
     */
    fun drawOrnamentalDivider(
        canvas: Canvas,
        startX: Float,
        endX: Float,
        y: Float,
        color: Int
    ) {
        val midX = (startX + endX) / 2f
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            strokeWidth = 1.15f
            alpha = 215
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.FILL
        }

        canvas.drawLine(startX, y, midX - 18f, y, linePaint)
        canvas.drawLine(midX + 18f, y, endX, y, linePaint)

        // Center lotus diamond
        val diamond = Path().apply {
            moveTo(midX, y - 4.5f)
            lineTo(midX + 7f, y)
            lineTo(midX, y + 4.5f)
            lineTo(midX - 7f, y)
            close()
        }
        canvas.drawPath(diamond, fillPaint)
        drawPetal(canvas, midX - 13f, y, 4.2f, 1.8f, 0f, fillPaint)
        drawPetal(canvas, midX + 13f, y, 4.2f, 1.8f, 0f, fillPaint)
    }

    /**
     * Draws a crisp double-matted luxury photo frame with soft drop shadow.
     */
    fun drawFramedPhotoContainer(
        canvas: Canvas,
        rect: RectF,
        outerBorderColor: Int,
        matColor: Int,
        cornerRadius: Float = 4f
    ) {
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(72, 0, 0, 0)
            style = Paint.Style.FILL
        }
        val shadowRect = RectF(rect.left + 3.5f, rect.top + 4f, rect.right + 3.5f, rect.bottom + 4f)
        canvas.drawRoundRect(shadowRect, cornerRadius, cornerRadius, shadowPaint)

        val matPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = matColor
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(rect, cornerRadius, cornerRadius, matPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = outerBorderColor
            style = Paint.Style.STROKE
            strokeWidth = 2.2f
        }
        canvas.drawRoundRect(rect, cornerRadius, cornerRadius, borderPaint)

        val innerBorderRect = RectF(rect.left + 3.5f, rect.top + 3.5f, rect.right - 3.5f, rect.bottom - 3.5f)
        val innerBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = outerBorderColor
            style = Paint.Style.STROKE
            strokeWidth = 0.85f
        }
        canvas.drawRoundRect(innerBorderRect, (cornerRadius - 1.5f).coerceAtLeast(1f), (cornerRadius - 1.5f).coerceAtLeast(1f), innerBorderPaint)
    }
}
