package com.github.gezimos.inkos.helper.wallpaper

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import androidx.core.graphics.ColorUtils
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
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
    const val ARGYLE = -41
    const val HARLEQUIN = -42
    const val TOPO = -43

    private val HARLEQUIN_ACCENTS = intArrayOf(
        0xFFB3202A.toInt(), 0xFF1F5E3B.toInt(), 0xFF233A7A.toInt(),
        0xFFC9962B.toInt(), 0xFF1F6F6B.toInt(), 0xFF7A2A68.toInt()
    )

    private val INKS = intArrayOf(
        0xFFB3202A.toInt(), 0xFF1F5E3B.toInt(), 0xFF233A7A.toInt(), 0xFFC9962B.toInt(), 0xFF1F6F6B.toInt(),
        0xFF7A2A68.toInt(), 0xFFD2643C.toInt(), 0xFF4F6D9A.toInt(), 0xFF7C8A2E.toInt(), 0xFFC2577A.toInt()
    )

    val ALL = intArrayOf(ARCS, STRIPES, POLKA, RAYS, WAVES, CHEVRON, ARGYLE, HARLEQUIN, TOPO)

    fun isPattern(id: Int): Boolean = id in TOPO..RAYS

    fun seedFor(baseSeed: Int, index: Int): Int = if (baseSeed == 0) 0 else baseSeed + index * 7919

    private class Style(
        val rnd: Random,
        val generated: Boolean,
        val colors: IntArray,
        val ground: Int,
        val accent: Int,
        val w: Int,
        val h: Int
    ) {
        val unit = minOf(w, h).toFloat()
        var fadeAngle = 0f
        fun range(min: Float, max: Float, default: Float) = if (generated) min + rnd.nextFloat() * (max - min) else default
    }

    fun render(width: Int, height: Int, bg: Int, fg: Int, id: Int, seed: Int = 0, colorful: Boolean = false): Bitmap {
        val w = width.coerceAtLeast(1)
        val h = height.coerceAtLeast(1)
        val generated = seed != 0
        val rnd = Random(if (generated) seed xor id else id * 31 + 7)
        val strength = (if (generated) 0.1f + rnd.nextFloat() * 0.1f else 0.15f) * (if (id == POLKA) 0.8f else 1f)
        val twoColor = if (generated) rnd.nextBoolean() else id == STRIPES || id == POLKA || id == RAYS
        val tint = Random(seed * 31 + id + 977)
        val first = tint.nextInt(INKS.size)
        val ink = if (colorful) INKS[first] else fg
        val ink2 = if (colorful) INKS[(first + 1 + tint.nextInt(INKS.size - 1)) % INKS.size] else fg
        val boost = if (colorful) 2.6f else 1f
        val minBlend = if (colorful) 0.2f else 0.07f
        val maxBlend = if (colorful) 0.6f else 0.2f
        val colors = if (twoColor) {
            intArrayOf(ColorUtils.blendARGB(bg, ink, strength * boost))
        } else {
            floatArrayOf(0.7f, 1f, 1.3f).mapIndexed { i, m ->
                ColorUtils.blendARGB(bg, if (i == 1) ink2 else ink, (strength * m * boost).coerceIn(minBlend, maxBlend))
            }.toIntArray()
        }
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(bg)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val s = Style(rnd, generated, colors, bg, ColorUtils.blendARGB(bg, ink2, (strength * 2.4f * boost).coerceAtMost(if (colorful) 0.8f else 0.5f)), w, h)
        when (id) {
            ARCS -> arcs(canvas, paint, s)
            STRIPES -> stripes(canvas, paint, s)
            POLKA -> polka(canvas, paint, s)
            RAYS -> rays(canvas, paint, s)
            WAVES -> waves(canvas, paint, s)
            CHEVRON -> chevron(canvas, paint, s)
            ARGYLE -> argyle(canvas, paint, s)
            HARLEQUIN -> argyle(canvas, paint, s, harlequin = true)
            TOPO -> topo(canvas, s)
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

    private fun argyle(canvas: Canvas, paint: Paint, s: Style, harlequin: Boolean = false) {
        val dw = s.unit * s.range(0.14f, 0.32f, 0.22f)
        val dh = dw * s.range(1.2f, 1.8f, 1.45f)
        val a = dw / 2f
        val b = dh / 2f
        s.fadeAngle = s.range(0f, 360f, 90f)
        val cols = (s.w / dw).toInt() + 3
        val rows = (s.h / dh).toInt() + 3
        val swap = s.generated && s.rnd.nextBoolean()
        val toneA = s.colors.first()
        val toneB = if (s.colors.size > 1) s.colors.last() else ColorUtils.blendARGB(s.ground, toneA, 0.45f)
        val accent = if (harlequin) {
            val pick = HARLEQUIN_ACCENTS[if (s.generated) s.rnd.nextInt(HARLEQUIN_ACCENTS.size) else 0]
            ColorUtils.blendARGB(s.ground, pick, 0.85f)
        } else 0
        val first = if (harlequin) accent else if (swap) toneB else toneA
        val second = if (harlequin) ColorUtils.blendARGB(s.ground, Color.BLACK, if (ColorUtils.calculateLuminance(s.ground) > 0.5) 0.12f else 0.35f) else if (swap) toneA else toneB
        val ox = if (s.generated) s.rnd.nextFloat() * dw else s.w / 2f
        val oy = if (s.generated) s.rnd.nextFloat() * dh else s.h / 2f
        val path = Path()
        for (j in -rows..rows) {
            for (i in -cols..cols) {
                val cx = ox + i * dw
                val cy = oy + j * dh
                path.reset()
                path.moveTo(cx, cy - b)
                path.lineTo(cx + a, cy)
                path.lineTo(cx, cy + b)
                path.lineTo(cx - a, cy)
                path.close()
                paint.color = if ((i + j) % 2 == 0) first else second
                canvas.drawPath(path, paint)
            }
        }
        val lineStyle = if (s.generated) s.rnd.nextInt(3) else 0
        val dash = s.unit * s.range(0.008f, 0.02f, 0.012f)
        val stroke = (s.unit * s.range(0.003f, 0.007f, 0.004f)).coerceAtLeast(1.5f)
        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = stroke
            color = if (harlequin) Color.WHITE else s.accent
            pathEffect = when (lineStyle) {
                1 -> null
                2 -> DashPathEffect(floatArrayOf(stroke, stroke * 2.5f), 0f)
                else -> DashPathEffect(floatArrayOf(dash, dash * 0.8f), 0f)
            }
        }
        val slope = dh / dw
        val span = hypot(s.w.toFloat(), s.h.toFloat())
        val reach = (span / dh).toInt() + cols + rows
        for (k in -reach..reach) {
            val c = oy + k * dh
            canvas.drawLine(ox - span, c - slope * span, ox + span, c + slope * span, line)
            canvas.drawLine(ox - span, c + slope * span, ox + span, c - slope * span, line)
        }
    }

    private class Perlin(rnd: Random) {
        private val size = 64
        private val gx = FloatArray(size * size)
        private val gy = FloatArray(size * size)

        init {
            for (i in 0 until size * size) {
                val angle = rnd.nextFloat() * 2f * PI.toFloat()
                gx[i] = cos(angle)
                gy[i] = sin(angle)
            }
        }

        private fun dot(ix: Int, iy: Int, dx: Float, dy: Float): Float {
            val i = Math.floorMod(iy, size) * size + Math.floorMod(ix, size)
            return gx[i] * dx + gy[i] * dy
        }

        private fun fadeCurve(t: Float) = t * t * t * (t * (t * 6f - 15f) + 10f)

        fun noise(x: Float, y: Float): Float {
            val ix = floor(x).toInt()
            val iy = floor(y).toInt()
            val fx = x - ix
            val fy = y - iy
            val sx = fadeCurve(fx)
            val sy = fadeCurve(fy)
            val a = dot(ix, iy, fx, fy)
            val b = dot(ix + 1, iy, fx - 1f, fy)
            val c = dot(ix, iy + 1, fx, fy - 1f)
            val d = dot(ix + 1, iy + 1, fx - 1f, fy - 1f)
            val top = a + (b - a) * sx
            val bottom = c + (d - c) * sx
            return top + (bottom - top) * sy
        }

        fun fbm(x: Float, y: Float, octaves: Int, base: Float, shift: Float): Float {
            var sum = 0f
            var amplitude = 1f
            var frequency = base
            for (o in 0 until octaves) {
                sum += amplitude * noise(x * frequency + o * 17.3f + shift, y * frequency + o * 9.1f + shift)
                amplitude *= 0.38f
                frequency *= 2f
            }
            return sum
        }
    }

    private fun topo(canvas: Canvas, s: Style) {
        val perlin = Perlin(s.rnd)
        val cell = s.unit / 240f
        val cols = (s.w / cell).toInt() + 2
        val rows = (s.h / cell).toInt() + 2
        val warp = s.range(0.2f, 0.35f, 0.3f)
        val base = s.range(1.3f, 2f, 1.6f)
        val field = FloatArray(cols * rows)
        var low = Float.MAX_VALUE
        var high = -Float.MAX_VALUE
        for (r in 0 until rows) {
            val v = r * cell / s.unit
            for (c in 0 until cols) {
                val u = c * cell / s.unit
                val wu = u + warp * perlin.fbm(u, v, 2, 1.2f, 0f)
                val wv = v + warp * perlin.fbm(u, v, 2, 1.2f, 31.7f)
                val value = perlin.fbm(wu, wv, 3, base, 13.9f)
                field[r * cols + c] = value
                if (value < low) low = value
                if (value > high) high = value
            }
        }
        val step = (high - low) / s.range(18f, 28f, 24f)
        val minor = Path()
        val major = Path()
        var k = ceil(low / step).toInt()
        while (k * step <= high) {
            val level = k * step
            val path = if (Math.floorMod(k, 5) == 0) major else minor
            for (r in 0 until rows - 1) {
                for (c in 0 until cols - 1) {
                    val v0 = field[r * cols + c]
                    val v1 = field[r * cols + c + 1]
                    val v2 = field[(r + 1) * cols + c + 1]
                    val v3 = field[(r + 1) * cols + c]
                    val index = (if (v0 > level) 1 else 0) or (if (v1 > level) 2 else 0) or
                        (if (v2 > level) 4 else 0) or (if (v3 > level) 8 else 0)
                    if (index == 0 || index == 15) continue
                    val x = c * cell
                    val y = r * cell
                    val topX = x + cell * (level - v0) / (v1 - v0)
                    val rightY = y + cell * (level - v1) / (v2 - v1)
                    val bottomX = x + cell * (level - v3) / (v2 - v3)
                    val leftY = y + cell * (level - v0) / (v3 - v0)
                    when (index) {
                        1, 14 -> path.segment(x, leftY, topX, y)
                        2, 13 -> path.segment(topX, y, x + cell, rightY)
                        3, 12 -> path.segment(x, leftY, x + cell, rightY)
                        4, 11 -> path.segment(x + cell, rightY, bottomX, y + cell)
                        6, 9 -> path.segment(topX, y, bottomX, y + cell)
                        7, 8 -> path.segment(x, leftY, bottomX, y + cell)
                        5 -> {
                            path.segment(x, leftY, topX, y)
                            path.segment(x + cell, rightY, bottomX, y + cell)
                        }
                        10 -> {
                            path.segment(topX, y, x + cell, rightY)
                            path.segment(bottomX, y + cell, x, leftY)
                        }
                    }
                }
            }
            k++
        }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        stroke.color = ColorUtils.blendARGB(s.ground, s.accent, 0.6f)
        stroke.strokeWidth = maxOf(0.6f, s.unit * 0.0011f)
        canvas.drawPath(minor, stroke)
        stroke.color = s.accent
        stroke.strokeWidth = maxOf(1f, s.unit * 0.0024f)
        canvas.drawPath(major, stroke)
        s.fadeAngle = s.range(0f, 360f, 200f)
    }

    private fun Path.segment(ax: Float, ay: Float, bx: Float, by: Float) {
        moveTo(ax, ay)
        lineTo(bx, by)
    }
}
