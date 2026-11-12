package com.github.gezimos.inkos.style

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.gezimos.inkos.data.Constants
import com.github.gezimos.inkos.data.Prefs
import com.github.gezimos.inkos.helper.system.getTrueSystemFont

@Immutable
data class ReplacementTypography(
    val header: TextStyle,
    val title: TextStyle,
    val body: TextStyle,
    val item: TextStyle,
    val button: TextStyle,
    val buttonDisabled: TextStyle,
    val description: TextStyle,
)

@Immutable
data class ReplacementColor(
    val settings: Color,
    val image: Color,
    val selector: Color,
    val border: Color,
    val horizontalPadding: Dp,
)

val LocalReplacementTypography = staticCompositionLocalOf {
    ReplacementTypography(
        header = TextStyle.Default,
        title = TextStyle.Default,
        body = TextStyle.Default,
        item = TextStyle.Default,
        button = TextStyle.Default,
        buttonDisabled = TextStyle.Default,
        description = TextStyle.Default,
    )
}
val LocalReplacementColor = staticCompositionLocalOf {
    ReplacementColor(
        settings = Color.Unspecified,
        image = Color.Unspecified,
        selector = Color.Unspecified,
        border = Color.Unspecified,
        horizontalPadding = 0.dp,
    )
}

@Composable
fun SettingsTheme(
    isDark: Boolean,
    content: @Composable () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { Prefs(context) }

    CompositionLocalProvider(LocalPrefs provides prefs) {
        InkOSTheme {
            // Fonts and sizes are plain reads, so without this they stay as they were when the
            // composition was created and a change only shows after the launcher restarts.
            var fontRevision by remember { mutableIntStateOf(0) }
            LaunchedEffect(prefs) {
                prefs.preferenceChangeFlow.collect { key ->
                    if (key.contains("font", ignoreCase = true) ||
                        key.contains("FONT") ||
                        key == "TEXT_SIZE_SETTINGS"
                    ) fontRevision++
                }
            }

            val fontFamily = remember(fontRevision) { prefs.getFontForContext("settings") }
            val customPath = remember(fontRevision) { prefs.getCustomFontPathForContext("settings") }
            val color = Theme.colors.text
            val settingsSizePref = remember(fontRevision) { prefs.settingsSize }
            val screenScale = rememberScreenScale()

            val replacementTypography = remember(fontFamily, customPath, settingsSizePref, color, screenScale) {
                fun roleFamily(role: com.github.gezimos.inkos.helper.font.FontRole) = androidx.compose.ui.text.font.FontFamily(
                    fontFamily.getFont(context, customPath, null, role) ?: getTrueSystemFont()
                )
                val fontFam = roleFamily(com.github.gezimos.inkos.helper.font.FontRole.Body)
                val titleFam = roleFamily(com.github.gezimos.inkos.helper.font.FontRole.Title)
                val emphasisFam = roleFamily(com.github.gezimos.inkos.helper.font.FontRole.Emphasis)
                val secondaryFam = roleFamily(com.github.gezimos.inkos.helper.font.FontRole.Secondary)
                val baseSizeValue = (settingsSizePref - 3).toFloat() * screenScale
                val itemSize = (baseSizeValue * 1.5f).sp
                val sectionSize = (itemSize.value * 0.8f).sp

                ReplacementTypography(
                    header = TextStyle(fontSize = sectionSize, color = color, fontFamily = titleFam),
                    title = TextStyle(fontSize = itemSize, color = color, fontFamily = emphasisFam),
                    body = TextStyle(fontSize = itemSize, color = color, fontFamily = fontFam),
                    item = TextStyle(fontSize = itemSize, color = color, fontFamily = fontFam),
                    button = TextStyle(fontSize = itemSize, color = color, fontFamily = emphasisFam),
                    buttonDisabled = TextStyle(fontSize = itemSize, color = color.copy(alpha = 0.5f), fontFamily = emphasisFam),
                    description = TextStyle(fontSize = itemSize, color = color, fontFamily = secondaryFam),
                )
            }
            val replacementColor = remember(color, screenScale) {
                ReplacementColor(
                    settings = color,
                    image = color,
                    selector = color,
                    border = color,
                    horizontalPadding = 24.dp.scaled(screenScale)
                )
            }

            CompositionLocalProvider(
                LocalReplacementTypography provides replacementTypography,
                LocalReplacementColor provides replacementColor,
            ) {
                content()
            }
        }
    }
}

object SettingsTheme {
    val typography: ReplacementTypography
        @Composable
        get() = LocalReplacementTypography.current

    val color: ReplacementColor
        @Composable
        get() = LocalReplacementColor.current
}
