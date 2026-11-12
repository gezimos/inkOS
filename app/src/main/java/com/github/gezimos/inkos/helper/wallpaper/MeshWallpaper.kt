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

    fun render(width: Int, height: Int, bg: Int, fg: Int, seed: Int, noise: Int): Bitmap {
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
        val candidates = reference?.let { ref -> FAMILIES.filter { f -> f.any { hueDistance(it, ref) < 30f } } }?.takeIf { it.isNotEmpty() } ?: FAMILIES
        val family = candidates[rnd.nextInt(candidates.size)]
        val blobCount = 3
        val colors = Array(blobCount) { i ->
            val hue = family[i % 3] + rnd.nextFloat() * 16f - 8f
            val warm = hueDistance(hue, 35f) < 40f
            if (dark) {
                val l = 0.24f + rnd.nextFloat() * 0.10f + if (warm) 0.03f else 0f
                lch(l, 0.12f + rnd.nextFloat() * 0.04f, hue)
            } else {
                lch(0.80f + rnd.nextFloat() * 0.08f, 0.07f + rnd.nextFloat() * 0.03f, hue)
            }
        }
        val ground = base.copyOf().also { it[0] = if (dark) it[0].coerceAtMost(0.06f) else it[0].coerceAtLeast(0.96f) }

        val aspect = h.toFloat() / w
        val count = blobCount + 1
        val cx = FloatArray(count)
        val cy = FloatArray(count)
        val cosA = FloatArray(count)
        val sinA = FloatArray(count)
        val rx = FloatArray(count)
        val ry = FloatArray(count)
        val strength = FloatArray(count)
        for (i in 0 until count) {
            val shade = i == blobCount
            cx[i] = if (shade) rnd.nextFloat() else 0.05f + rnd.nextFloat() * 0.9f
            cy[i] = (if (shade) rnd.nextFloat() else 0.05f + rnd.nextFloat() * 0.9f) * aspect
            val angle = rnd.nextFloat() * PI.toFloat()
            cosA[i] = cos(angle)
            sinA[i] = sin(angle)
            if (shade) {
                rx[i] = 0.7f + rnd.nextFloat() * 0.3f
                ry[i] = rx[i] * (0.3f + rnd.nextFloat() * 0.2f)
                strength[i] = 1f
            } else {
                rx[i] = 0.95f + rnd.nextFloat() * 0.35f
                ry[i] = rx[i] * (0.40f + rnd.nextFloat() * 0.25f)
                strength[i] = 0.9f + rnd.nextFloat() * 0.1f
            }
        }

        val warpA = 0.15f + rnd.nextFloat() * 0.15f
        val warpB = 0.15f + rnd.nextFloat() * 0.15f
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
                for (i in 0 until count) {
                    val du = uw - cx[i]
                    val dv = vw - cy[i]
                    val p = (du * cosA[i] + dv * sinA[i]) / rx[i]
                    val q = (-du * sinA[i] + dv * cosA[i]) / ry[i]
                    blend(lab, if (i < blobCount) colors[i] else ground, strength[i] * exp(-1.2f * (p * p + q * q)))
                }
                val ex = kotlin.math.abs(u - 0.5f) * 2f
                val ey = kotlin.math.abs(v / aspect - 0.5f) * 2f
                val e = sqrt(sqrt(ex * ex * ex * ex + ey * ey * ey * ey))
                val fade = ((e - 0.55f) / 0.5f).coerceIn(0f, 1f)
                blend(lab, ground, fade * fade * (3f - 2f * fade) * 0.95f)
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
