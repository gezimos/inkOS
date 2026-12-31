package com.github.gezimos.inkos.helper.ui

import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Focus highlight style. Corner shape still comes from ShapeHelper / textIslandsShape.
object HighlightHelper {
    const val FILLED = 0
    const val UNDERLINE = 1
    val THICKNESS = 2.dp

    // Breathing room between the text baseline box and the line.
    val GAP = 4.dp

    fun isUnderline(highlightStyle: Int): Boolean = highlightStyle == UNDERLINE

    // Text/icon color for a highlighted element. Underline draws no fill, so nothing inverts.
    fun contentColor(
        highlightStyle: Int,
        isHighlighted: Boolean,
        normal: Color,
        inverted: Color
    ): Color = if (isHighlighted && !isUnderline(highlightStyle)) inverted else normal
}

// Draw-time highlight for drawBehind call sites. The fill uses the rect the caller passes,
// which is usually outset past the content. The underline ignores that outset and hugs the
// element's own bounds instead.
fun DrawScope.drawHighlight(
    highlightStyle: Int,
    textIslandsShape: Int,
    color: Color,
    topLeft: Offset,
    size: Size,
    density: Density,
    thickness: Dp = HighlightHelper.THICKNESS
) {
    if (HighlightHelper.isUnderline(highlightStyle)) {
        val t = with(density) { thickness.toPx() }
        val gapPx = with(density) { HighlightHelper.GAP.toPx() }
        // Width hugs the element; the line sits just below it with a small gap.
        drawRect(
            color = color,
            topLeft = Offset(0f, this.size.height + gapPx),
            size = Size(this.size.width, t)
        )
    } else {
        drawRoundRect(
            color = color,
            topLeft = topLeft,
            size = size,
            cornerRadius = ShapeHelper.getCornerRadius(
                textIslandsShape = textIslandsShape,
                height = size.height,
                density = density
            )
        )
    }
}

// Underline drawn over the element's own footprint. Pair with .background() at sites that
// keep a filled island behind the focused element.
fun Modifier.underlineHighlight(
    color: Color,
    thickness: Dp = HighlightHelper.THICKNESS
): Modifier = this.drawBehind {
    drawRect(
        color = color,
        topLeft = Offset(0f, size.height + HighlightHelper.GAP.toPx()),
        size = Size(size.width, thickness.toPx())
    )
}

// Island fill plus optional focus underline, both sharing one footprint. Pass null to skip
// either layer. Chain any .padding() after this so both layers cover it.
fun Modifier.focusIsland(
    fillColor: Color?,
    shape: Shape,
    underlineColor: Color?
): Modifier {
    val filled = if (fillColor != null) this.background(fillColor, shape) else this
    return if (underlineColor != null) filled.underlineHighlight(underlineColor) else filled
}
