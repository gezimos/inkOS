package com.github.gezimos.inkos.helper.wallpaper

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

object MeshWallpaper {

    const val NOISE_OFF = 0
    const val NOISE_LOW = 1

    private const val STYLES = 5
    private const val STYLE_CORNERS = 1
    private const val STYLE_BEAMS = 2
    private const val STYLE_SKY = 3
    private const val STYLE_SPOTLIGHT = 4

    private val NOISE_AMPLITUDE = intArrayOf(0, 10)

    private val srgbLut = IntArray(4096) { i ->
        val c = i / 4095.0
        val s = if (c <= 0.0031308) c * 12.92 else 1.055 * c.pow(1 / 2.4) - 0.055
        (s * 255 + 0.5).toInt().coerceIn(0, 255)
    }

    private val FAMILIES = listOf(
        floatArrayOf(300f, 280f, 262f),
        floatArrayOf(320f, 300f, 280f),
        floatArrayOf(262f, 245f, 225f),
        floatArrayOf(10f, 350f, 330f),
        floatArrayOf(55f, 40f, 25f),
        floatArrayOf(200f, 225f, 255f),
        floatArrayOf(160f, 185f, 215f),
        floatArrayOf(285f, 262f, 230f)
    )

    private val HARMONIES = listOf(
        floatArrayOf(230f, 250f, 205f),
        floatArrayOf(265f, 330f, 355f),
        floatArrayOf(270f, 295f, 315f),
        floatArrayOf(55f, 5f, 300f),
        floatArrayOf(45f, 15f, 345f),
        floatArrayOf(170f, 200f, 260f),
        floatArrayOf(330f, 350f, 290f),
        floatArrayOf(185f, 215f, 160f)
    )

    fun seeds(baseSeed: Int, count: Int): List<Int> = List(count) { baseSeed + it * 7919 }

    fun patternPalette(bg: Int, fg: Int, seed: Int): IntArray {
        val rnd = Random(seed)
        val base = FloatArray(3).also { toOklab(bg, it) }
        val text = FloatArray(3).also { toOklab(fg, it) }
        val dark = base[0] < 0.6f
        val reference = when {
            chroma(text) > 0.06f -> hueOf(text)
            chroma(base) > 0.04f -> hueOf(base)
            else -> null
        }
        val candidates = reference?.let { ref -> FAMILIES.filter { f -> f.any { hueDistance(it, ref) < 30f } } }?.takeIf { it.isNotEmpty() } ?: FAMILIES
        val family = candidates[rnd.nextInt(candidates.size)]
        val ground = base.copyOf().also { it[0] = if (dark) it[0].coerceAtMost(0.08f) else it[0].coerceAtLeast(0.96f) }
        val colors = IntArray(4)
        colors[0] = fromOklab(ground[0], ground[1], ground[2])
        for (i in 0 until 3) {
            val hue = family[i] + rnd.nextFloat() * 12f - 6f
            val lab = if (dark) lch(0.36f + rnd.nextFloat() * 0.12f, 0.12f + rnd.nextFloat() * 0.05f, hue)
            else lch(0.78f + rnd.nextFloat() * 0.08f, 0.08f + rnd.nextFloat() * 0.04f, hue)
            colors[i + 1] = fromOklab(lab[0], lab[1], lab[2])
        }
        return colors
    }

    fun render(width: Int, height: Int, bg: Int, fg: Int, seed: Int, noise: Int, colorful: Boolean = false): Bitmap {
        val w = width.coerceAtLeast(1)
        val h = height.coerceAtLeast(1)
        val step = if (w > 480) 4 else 1
        val lw = (w + step - 1) / step
        val lh = (h + step - 1) / step
        val rnd = Random(seed)

        val base = FloatArray(3).also { toOklab(bg, it) }
        val text = FloatArray(3).also { toOklab(fg, it) }
        val dark = base[0] < 0.6f
        val reference = when {
            chroma(text) > 0.06f -> hueOf(text)
            chroma(base) > 0.04f -> hueOf(base)
            else -> null
        }
        val candidates = if (colorful) HARMONIES else reference?.let { ref -> FAMILIES.filter { f -> f.any { hueDistance(it, ref) < 30f } } }?.takeIf { it.isNotEmpty() } ?: FAMILIES
        val family = candidates[rnd.nextInt(candidates.size)]
        val mono = !colorful && chroma(text) < 0.02f && chroma(base) < 0.02f
        rnd.nextFloat()
        val blobCount = 3
        val colors = Array(blobCount) { i ->
            val hue = family[i % 3] + rnd.nextFloat() * 16f - 8f
            val warm = hueDistance(hue, 35f) < 40f
            val boost = if (colorful) 0.04f else 0f
            if (dark) {
                val l = 0.24f + rnd.nextFloat() * 0.10f + (if (warm) 0.03f else 0f) + boost
                lch(l, if (mono) 0f else 0.12f + boost + rnd.nextFloat() * 0.04f, hue)
            } else {
                lch(0.78f + rnd.nextFloat() * 0.08f, if (mono) 0f else 0.07f + boost + rnd.nextFloat() * 0.03f, hue)
            }
        }
        val ground = base.copyOf().also { it[0] = if (dark) it[0].coerceAtMost(0.06f) else it[0].coerceAtLeast(0.96f) }

        val aspect = h.toFloat() / w
        val style = Math.floorMod(seed + 3, STYLES)
        val lights = ArrayList<Light>()
        var vignette = 0.95f
        var warpScale = 1f
        fun r(min: Float, max: Float) = min + rnd.nextFloat() * (max - min)
        fun hot(color: FloatArray): FloatArray {
            val c = hypot(color[1], color[2])
            val scale = if (c > 0f) ((c + if (colorful) 0.03f else 0.02f) / c) else 0f
            val l = if (dark) r(0.5f, 0.6f) else r(0.76f, 0.82f)
            return floatArrayOf(l, color[1] * scale, color[2] * scale)
        }
        when (style) {
            STYLE_CORNERS -> {
                val flip = rnd.nextBoolean()
                lights += Light(hot(colors[0]), if (flip) 1f else 0f, 0f, r(0.8f, 1.1f), r(0.7f, 0.9f), r(0f, PI.toFloat()), 1f)
                lights += Light(colors[2], if (flip) 0f else 1f, aspect, r(0.8f, 1.1f), r(0.7f, 0.9f), r(0f, PI.toFloat()), 1f)
                lights += Light(colors[1], r(0.3f, 0.7f), r(0.3f, 0.7f) * aspect, r(0.4f, 0.6f), r(0.2f, 0.3f), r(0f, PI.toFloat()), r(0.3f, 0.5f))
                vignette = 0f
                warpScale = 0.4f
            }
            STYLE_BEAMS -> {
                val angle = r(0.45f, 0.9f) * if (rnd.nextBoolean()) 1f else -1f
                for (i in 0 until 3) {
                    lights += Light(colors[i], r(-0.1f, 1.1f), r(0.2f, 0.9f) * aspect, r(1.4f, 2f), r(0.12f, 0.24f), angle + r(-0.15f, 0.15f), r(0.7f, 1f))
                }
                lights += Light(hot(colors[1]), if (rnd.nextBoolean()) 1f else 0f, aspect * r(0.8f, 1f), r(0.45f, 0.6f), r(0.3f, 0.45f), angle, 1f)
                vignette = 0f
                warpScale = 0.35f
            }
            STYLE_SKY -> {
                lights += Light(colors[2], 0.5f, -0.3f * aspect, 3f, r(0.9f, 1.2f) * aspect, 0f, 1f)
                lights += Light(colors[0], if (rnd.nextBoolean()) 1f else 0f, r(0.45f, 0.65f) * aspect, r(0.6f, 0.8f), r(0.35f, 0.5f), r(0f, 1f), r(0.7f, 0.9f))
                vignette = 0f
                warpScale = 0.35f
            }
            STYLE_SPOTLIGHT -> {
                val edge = rnd.nextInt(4)
                val t = r(0.2f, 0.8f)
                val x = when (edge) { 1 -> 1f; 3 -> 0f; else -> t }
                val y = when (edge) { 0 -> 0f; 2 -> 1f; else -> t } * aspect
                lights += Light(hot(colors[0]), x, y, r(0.9f, 1.2f), r(0.5f, 0.8f), r(0f, PI.toFloat()), 1f)
                lights += Light(colors[1], x, y, r(0.4f, 0.5f), r(0.2f, 0.3f), r(0f, PI.toFloat()), 0.6f)
                vignette = 0f
                warpScale = 0.6f
            }
            else -> {
                for (i in 0..blobCount) {
                    val shade = i == blobCount
                    val cx = if (shade) rnd.nextFloat() else 0.05f + rnd.nextFloat() * 0.9f
                    val cy = (if (shade) rnd.nextFloat() else 0.05f + rnd.nextFloat() * 0.9f) * aspect
                    val angle = rnd.nextFloat() * PI.toFloat()
                    if (shade) {
                        val rx = 0.7f + rnd.nextFloat() * 0.3f
                        lights += Light(ground, cx, cy, rx, rx * (0.3f + rnd.nextFloat() * 0.2f), angle, 1f)
                    } else {
                        val rx = 0.95f + rnd.nextFloat() * 0.35f
                        val ry = rx * (0.40f + rnd.nextFloat() * 0.25f)
                        lights += Light(colors[i], cx, cy, rx, ry, angle, 0.9f + rnd.nextFloat() * 0.1f)
                    }
                }
            }
        }

        val warpA = (0.15f + rnd.nextFloat() * 0.15f) * warpScale
        val warpB = (0.15f + rnd.nextFloat() * 0.15f) * warpScale
        val wf = FloatArray(4) { 2f + rnd.nextFloat() * 3f }
        val wp = FloatArray(4) { rnd.nextFloat() * 2f * PI.toFloat() }

        val lab = FloatArray(3)
        val pixels = IntArray(lw * lh)
        for (y in 0 until lh) {
            val v = (y + 0.5f) / lh * aspect
            for (x in 0 until lw) {
                val u = (x + 0.5f) / lw
                lab[0] = ground[0]; lab[1] = ground[1]; lab[2] = ground[2]
                val uw = u + warpA * sin(v * wf[0] + wp[0]) + warpA * 0.5f * sin((u + v) * wf[1] + wp[1])
                val vw = v + warpB * sin(u * wf[2] + wp[2]) + warpB * 0.5f * sin((u - v) * wf[3] + wp[3])
                for (light in lights) {
                    val du = uw - light.cx
                    val dv = vw - light.cy
                    val p = (du * light.cos + dv * light.sin) / light.rx
                    val q = (-du * light.sin + dv * light.cos) / light.ry
                    blend(lab, light.color, light.strength * exp(-1.2f * (p * p + q * q)))
                }
                if (vignette > 0f) {
                    val ex = kotlin.math.abs(u - 0.5f) * 2f
                    val ey = kotlin.math.abs(v / aspect - 0.5f) * 2f
                    val e = sqrt(sqrt(ex * ex * ex * ex + ey * ey * ey * ey))
                    val fade = ((e - 0.55f) / 0.5f).coerceIn(0f, 1f)
                    blend(lab, ground, fade * fade * (3f - 2f * fade) * vignette)
                }
                pixels[y * lw + x] = fromOklab(lab[0], lab[1], lab[2])
            }
        }
        val small = Bitmap.createBitmap(lw, lh, Bitmap.Config.ARGB_8888)
        small.setPixels(pixels, 0, lw, 0, 0, lw, lh)
        val bitmap = if (lw == w && lh == h) small else {
            Bitmap.createScaledBitmap(small, w, h, true).also { if (it != small) small.recycle() }
        }
        val amplitude = NOISE_AMPLITUDE[noise.coerceIn(0, NOISE_AMPLITUDE.lastIndex)]
        if (amplitude > 0) addNoise(bitmap, amplitude, seed)
        return bitmap
    }

    private class Light(val color: FloatArray, val cx: Float, val cy: Float, val rx: Float, val ry: Float, angle: Float, val strength: Float) {
        val cos = cos(angle)
        val sin = sin(angle)
    }

    private fun blend(lab: FloatArray, color: FloatArray, alpha: Float) {
        val a = alpha.coerceIn(0f, 1f)
        lab[0] += (color[0] - lab[0]) * a
        lab[1] += (color[1] - lab[1]) * a
        lab[2] += (color[2] - lab[2]) * a
    }

    private fun lch(l: Float, c: Float, hueDeg: Float): FloatArray {
        val r = Math.toRadians(hueDeg.toDouble())
        return floatArrayOf(l, c * cos(r).toFloat(), c * sin(r).toFloat())
    }

    private fun hueDistance(a: Float, b: Float): Float {
        val d = kotlin.math.abs(a - b) % 360f
        return if (d > 180f) 360f - d else d
    }

    private fun chroma(lab: FloatArray): Float = hypot(lab[1], lab[2])

    private fun hueOf(lab: FloatArray): Float =
        ((Math.toDegrees(atan2(lab[2], lab[1]).toDouble()).toFloat()) + 360f) % 360f

    private fun toLinear(c: Int): Float {
        val s = c / 255f
        return if (s <= 0.04045f) s / 12.92f else ((s + 0.055f) / 1.055f).pow(2.4f)
    }

    private fun toOklab(color: Int, out: FloatArray) {
        val r = toLinear(Color.red(color))
        val g = toLinear(Color.green(color))
        val b = toLinear(Color.blue(color))
        val l = cbrt(0.4122214708f * r + 0.5363325363f * g + 0.0514459929f * b)
        val m = cbrt(0.2119034982f * r + 0.6806995451f * g + 0.1073969566f * b)
        val s = cbrt(0.0883024619f * r + 0.2817188376f * g + 0.6299787005f * b)
        out[0] = 0.2104542553f * l + 0.7936177850f * m - 0.0040720468f * s
        out[1] = 1.9779984951f * l - 2.4285922050f * m + 0.4505937099f * s
        out[2] = 0.0259040371f * l + 0.7827717662f * m - 0.8086757660f * s
    }

    private fun fromOklab(lv: Float, av: Float, bv: Float): Int {
        val l = (lv + 0.3963377774f * av + 0.2158037573f * bv).let { it * it * it }
        val m = (lv - 0.1055613458f * av - 0.0638541728f * bv).let { it * it * it }
        val s = (lv - 0.0894841775f * av - 1.2914855480f * bv).let { it * it * it }
        val r = 4.0767416621f * l - 3.3077115913f * m + 0.2309699292f * s
        val g = -1.2684380046f * l + 2.6097574011f * m - 0.3413193965f * s
        val b = -0.0041960863f * l - 0.7034186147f * m + 1.7076127010f * s
        return (0xFF shl 24) or (encode(r) shl 16) or (encode(g) shl 8) or encode(b)
    }

    private fun encode(linear: Float): Int = srgbLut[(linear.coerceIn(0f, 1f) * 4095f).toInt()]

    private fun addNoise(bitmap: Bitmap, amplitude: Int, seed: Int) {
        val w = bitmap.width
        val h = bitmap.height
        val pixels = IntArray(w * h)
        bitmap.getPixels(pixels, 0, w, 0, 0, w, h)
        var state = seed * 0x9E3779B9.toInt() or 1
        val range = amplitude * 2 + 1
        for (i in pixels.indices) {
            state = state xor (state shl 13)
            state = state xor (state ushr 17)
            state = state xor (state shl 5)
            val n = ((state ushr 1) % range) - amplitude
            val p = pixels[i]
            val r = (((p shr 16) and 0xFF) + n).coerceIn(0, 255)
            val g = (((p shr 8) and 0xFF) + n).coerceIn(0, 255)
            val b = ((p and 0xFF) + n).coerceIn(0, 255)
            pixels[i] = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
        }
        bitmap.setPixels(pixels, 0, w, 0, 0, w, h)
    }
}
