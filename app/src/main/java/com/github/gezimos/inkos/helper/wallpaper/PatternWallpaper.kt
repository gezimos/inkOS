package com.github.gezimos.inkos.helper.wallpaper

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import kotlin.math.PI
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

object PatternWallpaper {

    const val CONFETTI = -35
    const val STRIPES = -36
    const val TILES = -37
    const val HILLS = -38
    const val ARCS = -39
    const val POLKA = -40

    fun isPattern(id: Int): Boolean = id in POLKA..CONFETTI

    fun render(width: Int, height: Int, bg: Int, fg: Int, id: Int): Bitmap {
        val w = width.coerceAtLeast(1)
        val h = height.coerceAtLeast(1)
        val palette = MeshWallpaper.patternPalette(bg, fg, 1000 - id)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(palette[0])
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val colors = intArrayOf(palette[1], palette[2], palette[3])
        val unit = minOf(w, h).toFloat()
        val rnd = Random(id * 31 + 7)
        when (id) {
            CONFETTI -> confetti(canvas, paint, colors, w, h, unit, rnd)
            STRIPES -> stripes(canvas, paint, colors, w, h, unit)
            TILES -> tiles(canvas, paint, colors, palette[0], w, h, unit, rnd)
            HILLS -> hills(canvas, paint, colors, w, h, rnd)
            ARCS -> arcs(canvas, paint, colors, w, h, unit)
            POLKA -> polka(canvas, paint, colors, w, h, unit)
        }
        return bitmap
    }

    private fun confetti(canvas: Canvas, paint: Paint, colors: IntArray, w: Int, h: Int, unit: Float, rnd: Random) {
        val count = (w.toFloat() * h / (unit * unit) * 40).toInt()
        repeat(count) {
            paint.color = colors[rnd.nextInt(colors.size)]
            val x = rnd.nextFloat() * w
            val y = rnd.nextFloat() * h
            val size = unit * (0.018f + rnd.nextFloat() * 0.03f)
            if (rnd.nextBoolean()) {
                canvas.drawCircle(x, y, size, paint)
            } else {
                canvas.save()
                canvas.rotate(rnd.nextFloat() * 180f, x, y)
                canvas.drawRoundRect(RectF(x - size * 1.8f, y - size * 0.5f, x + size * 1.8f, y + size * 0.5f), size * 0.5f, size * 0.5f, paint)
                canvas.restore()
            }
        }
    }

    private fun stripes(canvas: Canvas, paint: Paint, colors: IntArray, w: Int, h: Int, unit: Float) {
        val band = unit * 0.07f
        val diagonal = hypot(w.toFloat(), h.toFloat())
        canvas.save()
        canvas.rotate(-30f, w / 2f, h / 2f)
        var x = w / 2f - diagonal
        var i = 0
        while (x < w / 2f + diagonal) {
            paint.color = colors[i % colors.size]
            canvas.drawRect(x, h / 2f - diagonal, x + band, h / 2f + diagonal, paint)
            x += band * 2.2f
            i++
        }
        canvas.restore()
    }

    private fun tiles(canvas: Canvas, paint: Paint, colors: IntArray, ground: Int, w: Int, h: Int, unit: Float, rnd: Random) {
        val cell = unit / 4f
        val cols = (w / cell).toInt() + 1
        val rows = (h / cell).toInt() + 1
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val left = c * cell
                val top = r * cell
                val rect = RectF(left, top, left + cell, top + cell)
                val inset = cell * 0.06f
                val inner = RectF(rect.left + inset, rect.top + inset, rect.right - inset, rect.bottom - inset)
                paint.color = colors[rnd.nextInt(colors.size)]
                when (rnd.nextInt(5)) {
                    0 -> canvas.drawCircle(inner.centerX(), inner.centerY(), inner.width() / 2f, paint)
                    1 -> {
                        val corner = rnd.nextInt(4)
                        val cx = if (corner % 2 == 0) inner.left else inner.right
                        val cy = if (corner < 2) inner.top else inner.bottom
                        canvas.save()
                        canvas.clipRect(inner)
                        canvas.drawCircle(cx, cy, inner.width(), paint)
                        canvas.restore()
                    }
                    2 -> {
                        canvas.save()
                        canvas.clipRect(inner)
                        val half = rnd.nextBoolean()
                        canvas.drawCircle(inner.centerX(), if (half) inner.bottom else inner.top, inner.width() / 2f, paint)
                        canvas.restore()
                    }
                    3 -> {
                        canvas.drawRoundRect(inner, inset, inset, paint)
                        paint.color = ground
                        canvas.drawCircle(inner.centerX(), inner.centerY(), inner.width() * 0.22f, paint)
                    }
                    else -> Unit
                }
            }
        }
    }

    private fun hills(canvas: Canvas, paint: Paint, colors: IntArray, w: Int, h: Int, rnd: Random) {
        val layers = 5
        for (i in 0 until layers) {
            val baseY = h * (0.45f + i * 0.11f)
            val amp = h * (0.03f + rnd.nextFloat() * 0.04f)
            val freq = (1.2f + rnd.nextFloat() * 1.5f) * PI.toFloat() * 2f / w
            val phase = rnd.nextFloat() * 2f * PI.toFloat()
            val path = Path()
            path.moveTo(0f, h.toFloat())
            var x = 0f
            val step = w / 60f
            while (x <= w + step) {
                path.lineTo(x, baseY + amp * sin(x * freq + phase))
                x += step
            }
            path.lineTo(w.toFloat(), h.toFloat())
            path.close()
            paint.color = colors[i % colors.size]
            canvas.drawPath(path, paint)
        }
    }

    private fun arcs(canvas: Canvas, paint: Paint, colors: IntArray, w: Int, h: Int, unit: Float) {
        val stroke = unit * 0.07f
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = stroke
        val maxR = hypot(w.toFloat(), h.toFloat())
        var r = stroke
        var i = 0
        while (r < maxR) {
            paint.color = colors[i % colors.size]
            canvas.drawCircle(0f, h.toFloat(), r, paint)
            r += stroke * 2f
            i++
        }
        paint.style = Paint.Style.FILL
    }

    private fun polka(canvas: Canvas, paint: Paint, colors: IntArray, w: Int, h: Int, unit: Float) {
        val spacing = unit * 0.12f
        val radius = spacing * 0.28f
        var row = 0
        var y = spacing / 2f
        while (y < h + spacing) {
            var x = if (row % 2 == 0) spacing / 2f else spacing
            var col = 0
            while (x < w + spacing) {
                paint.color = colors[(row + col) % colors.size]
                canvas.drawCircle(x, y, radius, paint)
                x += spacing
                col++
            }
            y += spacing * 0.87f
            row++
        }
    }
}
