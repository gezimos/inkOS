package com.github.gezimos.inkos.ui.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp

@Composable
fun MenuDots(height: Dp, color: Color, description: String?, modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .height(height)
            .width(height * (4f / 24f))
            .then(if (description != null) Modifier.semantics { contentDescription = description } else Modifier)
    ) {
        val r = size.width / 2f
        listOf(6f, 12f, 18f).forEach { y ->
            drawCircle(color = color, radius = r, center = Offset(r, size.height * (y / 24f)))
        }
    }
}
