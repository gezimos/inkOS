package com.github.gezimos.inkos.ui.home

import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.em
import java.util.WeakHashMap

internal const val TABULAR_DIGITS = "tnum"

internal object ClockDigits {
    private const val PROPORTIONAL_DIGITS = "pnum"
    private const val MEASURE_SIZE = 1000f
    private const val MIN_GAP = 0.02f
    private val spacings = WeakHashMap<Typeface, FloatArray>()
    private val defaultKey = Typeface.DEFAULT

    fun spacing(typeface: Typeface?): FloatArray? = synchronized(spacings) {
        spacings.getOrPut(typeface ?: defaultKey) { measure(typeface) }
    }.takeIf { it.isNotEmpty() }

    fun trim(typeface: Typeface?): Float = spacing(typeface)?.min() ?: 0f

    private fun measure(typeface: Typeface?): FloatArray {
        val paint = Paint().apply {
            textSize = MEASURE_SIZE
            this.typeface = typeface
            fontFeatureSettings = TABULAR_DIGITS
        }
        val widths = FloatArray(10) { paint.measureText(it.toString()) }
        val widest = widths.max()
        val uneven = widest - widths.min() >= MEASURE_SIZE * 0.005f
        val trim = excessGap(paint)
        if (!uneven && trim < 0.005f) return FloatArray(0)
        return FloatArray(10) { (if (uneven) (widest - widths[it]) / MEASURE_SIZE else 0f) - trim }
    }

    private fun excessGap(paint: Paint): Float {
        val bounds = Rect()
        var left = Float.MAX_VALUE
        var right = Float.MAX_VALUE
        fun averageGap(): Float {
            var total = 0f
            left = Float.MAX_VALUE
            right = Float.MAX_VALUE
            for (digit in 0..9) {
                val text = digit.toString()
                val advance = paint.measureText(text)
                paint.getTextBounds(text, 0, 1, bounds)
                left = minOf(left, bounds.left.toFloat())
                right = minOf(right, advance - bounds.right)
                total += advance - bounds.width()
            }
            return total / 10
        }
        paint.fontFeatureSettings = PROPORTIONAL_DIGITS
        val natural = averageGap()
        paint.fontFeatureSettings = TABULAR_DIGITS
        val excess = (averageGap() - natural) / MEASURE_SIZE
        val room = (left + right) / MEASURE_SIZE - MIN_GAP
        return minOf(excess, room).coerceAtLeast(0f)
    }

    fun tabular(text: String, spacing: FloatArray?): AnnotatedString {
        if (spacing == null || text.none { it in '0'..'9' }) return AnnotatedString(text)
        return buildAnnotatedString {
            text.forEach { c ->
                val extra = if (c in '0'..'9') spacing[c - '0'] else 0f
                if (extra != 0f) withStyle(SpanStyle(letterSpacing = extra.em)) { append(c) } else append(c)
            }
        }
    }
}

@Composable
internal fun rememberTabularClockText(text: String, typeface: Typeface?): AnnotatedString {
    val spacing = remember(typeface) { ClockDigits.spacing(typeface) }
    return remember(text, spacing) { ClockDigits.tabular(text, spacing) }
}
