package com.github.gezimos.inkos.helper.font

import android.content.Context
import android.graphics.Typeface
import android.util.LruCache
import com.github.gezimos.inkos.data.Constants
import java.io.File
import java.io.InputStream
import java.nio.ByteBuffer
import java.util.concurrent.ConcurrentHashMap

enum class FontRole(val weightOffset: Int) { Title(300), Emphasis(200), Body(0), Secondary(-100) }

object VariableFonts {

    const val DEFAULT_WEIGHT = 400

    private val ASSETS = mapOf(
        Constants.FontFamily.Archivo to "fonts/archivo.ttf",
        Constants.FontFamily.PublicSans to "fonts/publicsans.ttf",
        Constants.FontFamily.ZalandoExp to "fonts/zalandosansexpanded.ttf",
        Constants.FontFamily.Vollkorn to "fonts/vollkorn.ttf",
        Constants.FontFamily.Manrope to "fonts/manrope.ttf",
        Constants.FontFamily.SpaceGrotesk to "fonts/spacegrotesk.ttf",
        Constants.FontFamily.Oswald to "fonts/oswald.ttf"
    )

    fun defaultWeight(font: Constants.FontFamily): Int = when (font) {
        Constants.FontFamily.PublicSans, Constants.FontFamily.Manrope -> 500
        else -> DEFAULT_WEIGHT
    }

    private val weightAxes = ConcurrentHashMap<String, IntArray>()
    private val typefaces = LruCache<String, Typeface>(24)

    fun weightRange(context: Context, font: Constants.FontFamily, customPath: String?): IntRange? {
        val key = sourceKey(font, customPath) ?: return null
        val axis = weightAxes.getOrPut(key) { readWeightAxis(context, font, customPath) ?: IntArray(0) }
        return if (axis.size == 2) axis[0]..axis[1] else null
    }

    fun typeface(context: Context, font: Constants.FontFamily, customPath: String?, weight: Int): Typeface? {
        val range = weightRange(context, font, customPath) ?: return null
        val clamped = weight.coerceIn(range)
        val key = "${sourceKey(font, customPath)}|$clamped"
        typefaces.get(key)?.let { return it }
        val asset = ASSETS[font]
        val builder = when {
            asset != null -> Typeface.Builder(context.assets, asset)
            font == Constants.FontFamily.Custom -> Typeface.Builder(File(customPath ?: return null))
            else -> return null
        }
        val built = try {
            builder.setFontVariationSettings("'wght' $clamped").build()
        } catch (_: Exception) {
            null
        }
        built?.let { typefaces.put(key, it) }
        return built
    }

    private fun sourceKey(font: Constants.FontFamily, customPath: String?): String? = when (font) {
        in ASSETS -> ASSETS[font]
        Constants.FontFamily.Custom -> customPath?.takeIf { it.isNotBlank() && File(it).exists() }?.let { "file:$it" }
        else -> null
    }

    private fun readWeightAxis(context: Context, font: Constants.FontFamily, customPath: String?): IntArray? = try {
        val stream: InputStream = when (font) {
            in ASSETS -> context.assets.open(ASSETS.getValue(font))
            Constants.FontFamily.Custom -> File(customPath ?: return null).inputStream()
            else -> return null
        }
        stream.use { parseWeightAxis(ByteBuffer.wrap(it.readBytes())) }
    } catch (_: Exception) {
        null
    }

    private fun parseWeightAxis(data: ByteBuffer): IntArray? {
        val tableCount = data.getShort(4).toInt() and 0xFFFF
        for (i in 0 until tableCount) {
            val record = 12 + i * 16
            if (tagAt(data, record) != "fvar") continue
            val fvar = data.getInt(record + 8)
            val axesOffset = data.getShort(fvar + 4).toInt() and 0xFFFF
            val axisCount = data.getShort(fvar + 8).toInt() and 0xFFFF
            val axisSize = data.getShort(fvar + 10).toInt() and 0xFFFF
            for (a in 0 until axisCount) {
                val axis = fvar + axesOffset + a * axisSize
                if (tagAt(data, axis) != "wght") continue
                val min = data.getInt(axis + 4) shr 16
                val max = data.getInt(axis + 12) shr 16
                return if (max > min) intArrayOf(min, max) else null
            }
            return null
        }
        return null
    }

    private fun tagAt(data: ByteBuffer, offset: Int): String =
        String(ByteArray(4) { data.get(offset + it) }, Charsets.ISO_8859_1)
}
