package com.github.gezimos.inkos.ui.compose

import android.graphics.Paint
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
    private const val MEASURE_SIZE = 100f
    private val paddings = WeakHashMap<Typeface, FloatArray>()
    private val defaultKey = Typeface.DEFAULT

    fun padding(typeface: Typeface?): FloatArray? = synchronized(paddings) {
        paddings.getOrPut(typeface ?: defaultKey) { measure(typeface) }
    }.takeIf { it.isNotEmpty() }

    private fun measure(typeface: Typeface?): FloatArray {
        val paint = Paint().apply {
            textSize = MEASURE_SIZE
            this.typeface = typeface
            fontFeatureSettings = TABULAR_DIGITS
        }
        val widths = FloatArray(10) { paint.measureText(it.toString()) }
        val widest = widths.max()
        if (widest - widths.min() < 0.5f) return FloatArray(0)
        return FloatArray(10) { (widest - widths[it]) / MEASURE_SIZE }
    }

    fun tabular(text: String, padding: FloatArray?): AnnotatedString {
        if (padding == null || text.none { it in '0'..'9' }) return AnnotatedString(text)
        return buildAnnotatedString {
            text.forEach { c ->
                val extra = if (c in '0'..'9') padding[c - '0'] else 0f
                if (extra > 0f) withStyle(SpanStyle(letterSpacing = extra.em)) { append(c) } else append(c)
            }
        }
    }
}

@Composable
internal fun rememberTabularClockText(text: String, typeface: Typeface?): AnnotatedString {
    val padding = remember(typeface) { ClockDigits.padding(typeface) }
    return remember(text, padding) { ClockDigits.tabular(text, padding) }
}
