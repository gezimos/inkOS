package com.github.gezimos.inkos.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.gezimos.inkos.style.Theme
import com.github.gezimos.inkos.style.scaled

@Composable
internal fun neutralLineColor(strong: Boolean = false): Color {
    val dark = Theme.colors.background.luminance() < 0.5f
    val base = if (dark) Color.White else Color.Black
    return base.copy(alpha = if (strong) 0.9f else if (dark) 0.28f else 0.2f)
}

internal fun neutralLineWidth(strong: Boolean, screenScale: Float): Dp =
    if (strong) 2.dp.scaled(screenScale) else 0.75.dp.scaled(screenScale)
