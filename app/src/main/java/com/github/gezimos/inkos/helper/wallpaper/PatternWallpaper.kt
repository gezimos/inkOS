package com.github.gezimos.inkos.helper.wallpaper

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import androidx.core.graphics.ColorUtils
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

object PatternWallpaper {

    const val RAYS = -35
    const val STRIPES = -36
    const val WAVES = -37
    const val CHEVRON = -38
    const val ARCS = -39
    const val POLKA = -40

    val ALL = intArrayOf(ARCS, STRIPES, POLKA, RAYS, WAVES, CHEVRON)

    fun isPattern(id: Int): Boolean = id in POLKA..RAYS

    fun seedFor(baseSeed: Int, index: Int): Int = if (baseSeed == 0) 0 else baseSeed + index * 7919

    private class Style(
        val rnd: Random,
        val generated: Boolean,
        val colors: IntArray,
        val ground: Int,
        val w: Int,
        val h: Int
    ) {
        val unit = minOf(w, h).toFloat()
        var fadeAngle = 0f
        fun range(min: Float, max: Float, default: Float) = if (generated) min + rnd.nextFloat() * (max - min) else default
    }

    fun render(width: Int, height: Int, bg: Int, fg: Int, id: Int, seed: Int = 0): Bitmap {
        val w = width.coerceAtLeast(1)
        val h = height.coerceAtLeast(1)
        val generated = seed != 0
        val rnd = Random(if (generated) seed xor id else id * 31 + 7)
        val strength = (if (generated) 0.1f + rnd.nextFloat() * 0.1f else 0.15f) * (if (id == POLKA) 0.8f else 1f)
        val twoColor = if (generated) rnd.nextBoolean() else id == STRIPES || id == POLKA || id == RAYS
        val colors = if (twoColor) {
            intArrayOf(ColorUtils.blendARGB(bg, fg, strength))
        } else {
            floatArrayOf(0.7f, 1f, 1.3f).map { ColorUtils.blendARGB(bg, fg, (strength * it).coerceIn(0.07f, 0.2f)) }.toIntArray()
        }
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(bg)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val s = Style(rnd, generated, colors, bg, w, h)
        when (id) {
            ARCS -> arcs(canvas, paint, s)
            STRIPES -> stripes(canvas, paint, s)
            POLKA -> polka(canvas, paint, s)
            RAYS -> rays(canvas, paint, s)
            WAVES -> waves(canvas, paint, s)
            CHEVRON -> chevron(canvas, paint, s)
        }
        fade(canvas, s)
        return bitmap
    }

    private fun stripes(canvas: Canvas, paint: Paint, s: Style) {
        val band = s.unit * s.range(0.035f, 0.1f, 0.07f)
        val gap = s.range(1.6f, 2.8f, 2.2f)
        val angle = s.range(-75f, 75f, -30f)
        val diagonal = hypot(s.w.toFloat(), s.h.toFloat())
        canvas.save()
        canvas.rotate(angle, s.w / 2f, s.h / 2f)
        var x = s.w / 2f - diagonal
        var i = 0
        while (x < s.w / 2f + diagonal) {
            paint.color = s.colors[i % s.colors.size]
            canvas.drawRect(x, s.h / 2f - diagonal, x + band, s.h / 2f + diagonal, paint)
            x += band * gap
            i++
        }
        canvas.restore()
        s.fadeAngle = s.range(0f, 360f, 200f)
    }

    private fun towardCenter(s: Style, x: Float, y: Float): Float =
        atan2(s.h / 2f - y, s.w / 2f - x) * 180f / PI.toFloat()

    private fun fade(canvas: Canvas, s: Style) {
        val rad = s.fadeAngle * PI.toFloat() / 180f
        val half = hypot(s.w.toFloat(), s.h.toFloat()) / 2f
        val dx = cos(rad) * half
        val dy = sin(rad) * half
        val start = s.range(0.15f, 0.45f, 0.3f)
        val end = s.range(0.85f, 1f, 0.95f)
        val clear = Color.argb(0, Color.red(s.ground), Color.green(s.ground), Color.blue(s.ground))
        val shader = LinearGradient(
            s.w / 2f - dx, s.h / 2f - dy, s.w / 2f + dx, s.h / 2f + dy,
            intArrayOf(clear, clear, s.ground, s.ground),
            floatArrayOf(0f, start, end, 1f),
            Shader.TileMode.CLAMP
        )
        val overlay = Paint().apply { this.shader = shader }
        canvas.drawRect(0f, 0f, s.w.toFloat(), s.h.toFloat(), overlay)
    }

    private fun arcs(canvas: Canvas, paint: Paint, s: Style) {
        val stroke = s.unit * s.range(0.035f, 0.09f, 0.07f)
        val gap = s.range(1.6f, 2.6f, 2f)
        val corner = if (s.generated) s.rnd.nextInt(4) else 2
        val cx = if (corner == 1 || corner == 3) s.w.toFloat() else 0f
        val cy = if (corner >= 2) s.h.toFloat() else 0f
        s.fadeAngle = towardCenter(s, cx, cy)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = stroke
        val maxR = hypot(s.w.toFloat(), s.h.toFloat())
        var r = stroke
        var i = 0
        while (r < maxR) {
            paint.color = s.colors[i % s.colors.size]
            canvas.drawCircle(cx, cy, r, paint)
            r += stroke * gap
            i++
        }
        paint.style = Paint.Style.FILL
    }

    private fun polka(canvas: Canvas, paint: Paint, s: Style) {
        val spacing = s.unit * s.range(0.07f, 0.14f, 0.1f)
        val radius = spacing * s.range(0.1f, 0.2f, 0.16f)
        s.fadeAngle = s.range(0f, 360f, 135f)
        var row = 0
        var y = spacing / 2f
        while (y < s.h + spacing) {
            var x = if (row % 2 == 0) spacing / 2f else spacing
            var col = 0
            while (x < s.w + spacing) {
                paint.color = s.colors[(row + col) % s.colors.size]
                canvas.drawCircle(x, y, radius, paint)
                x += spacing
                col++
            }
            y += spacing * 0.87f
            row++
        }
    }

    private fun rays(canvas: Canvas, paint: Paint, s: Style) {
        val count = if (s.generated) 12 + s.rnd.nextInt(20) else 20
        val side = if (s.generated) s.rnd.nextInt(4) else 3
        val t = s.range(0.1f, 0.9f, 0.5f)
        val cx = when (side) { 0 -> s.w * t; 1 -> s.w.toFloat(); 2 -> s.w * t; else -> 0f }
        val cy = when (side) { 0 -> 0f; 1 -> s.h * t; 2 -> s.h.toFloat(); else -> s.h * t }
        val reach = hypot(s.w.toFloat(), s.h.toFloat()) * 1.2f
        s.fadeAngle = towardCenter(s, cx, cy)
        val step = (2 * PI / (count * 2)).toFloat()
        for (i in 0 until count) {
            val a0 = i * 2 * step
            val a1 = a0 + step
            val path = Path().apply {
                moveTo(cx, cy)
                lineTo(cx + cos(a0) * reach, cy + sin(a0) * reach)
                lineTo(cx + cos(a1) * reach, cy + sin(a1) * reach)
                close()
            }
            paint.color = s.colors[i % s.colors.size]
            canvas.drawPath(path, paint)
        }
    }

    private fun waves(canvas: Canvas, paint: Paint, s: Style) {
        val stroke = s.unit * s.range(0.02f, 0.05f, 0.03f)
        val spacing = stroke * s.range(2.5f, 4f, 3f)
        val amp = s.unit * s.range(0.015f, 0.05f, 0.03f)
        val wavelength = s.unit * s.range(0.2f, 0.45f, 0.3f)
        val angle = s.range(-20f, 20f, 0f)
        s.fadeAngle = s.range(0f, 360f, 270f)
        val diagonal = hypot(s.w.toFloat(), s.h.toFloat())
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = stroke
        paint.strokeCap = Paint.Cap.ROUND
        canvas.save()
        canvas.rotate(angle, s.w / 2f, s.h / 2f)
        var y = s.h / 2f - diagonal
        var i = 0
        val stepX = wavelength / 24f
        while (y < s.h / 2f + diagonal) {
            val path = Path()
            var x = s.w / 2f - diagonal
            path.moveTo(x, y + amp * sin(2f * PI.toFloat() * x / wavelength))
            while (x < s.w / 2f + diagonal) {
                x += stepX
                path.lineTo(x, y + amp * sin(2f * PI.toFloat() * x / wavelength))
            }
            paint.color = s.colors[i % s.colors.size]
            canvas.drawPath(path, paint)
            y += spacing
            i++
        }
        canvas.restore()
        paint.style = Paint.Style.FILL
    }

    private fun chevron(canvas: Canvas, paint: Paint, s: Style) {
        val band = s.unit * s.range(0.04f, 0.09f, 0.06f)
        val gap = s.range(1.8f, 2.6f, 2.2f)
        val zig = s.unit * s.range(0.08f, 0.2f, 0.12f)
        val height = zig * s.range(0.4f, 0.9f, 0.6f)
        s.fadeAngle = s.range(0f, 360f, 45f)
        var y = -height
        var i = 0
        while (y < s.h + height + band) {
            val points = mutableListOf<Pair<Float, Float>>()
            var x = -zig
            var up = false
            while (x < s.w + zig) {
                points += x to (if (up) y - height else y)
                x += zig / 2f
                up = !up
            }
            val path = Path()
            path.moveTo(points[0].first, points[0].second)
            points.forEach { (px, py) -> path.lineTo(px, py) }
            points.asReversed().forEach { (px, py) -> path.lineTo(px, py + band) }
            path.close()
            paint.color = s.colors[i % s.colors.size]
            canvas.drawPath(path, paint)
            y += band * gap
            i++
        }
    }
}
