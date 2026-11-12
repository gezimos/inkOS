package com.github.gezimos.inkos.ui.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import com.github.gezimos.inkos.data.Constants
import com.github.gezimos.inkos.helper.font.FontRole

@Composable
fun rememberRoleFontFamily(font: Constants.FontFamily, customPath: String?, weight: Int?, role: FontRole): FontFamily {
    val context = LocalContext.current
    return remember(font, customPath, weight, role) {
        font.getFont(context, customPath, weight, role)?.let { FontFamily(it) } ?: FontFamily.Default
    }
}
