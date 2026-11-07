package com.github.gezimos.inkos.ui.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.github.gezimos.inkos.R
import com.github.gezimos.inkos.data.HomeLayout
import com.github.gezimos.inkos.style.SettingsTheme
import com.github.gezimos.inkos.style.Theme

@Composable
fun HomeLayoutSheet(
    selected: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        SheetTitle(stringResource(R.string.home_layout))
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val gap = previewGap()
            val cardSize = (maxWidth - gap * 2) / 3
            val contentScale = (cardSize / 160.dp).coerceIn(0.5f, 1f)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(gap)
            ) {
                HomeLayout.ORDER.chunked(3).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(gap)
                    ) {
                        row.forEach { layout ->
                            PreviewCard(
                                label = stringResource(HomeLayout.nameRes(layout)),
                                selected = layout == selected,
                                height = cardSize,
                                contentPadding = previewCardPadding() * contentScale,
                                onClick = {
                                    onSelect(layout)
                                    onDismiss()
                                },
                                modifier = Modifier.width(cardSize)
                            ) {
                                MiniHomeLayout(layout, contentScale)
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun MiniHomeLayout(layout: Int, scale: Float) {
    val ink = Theme.colors.text
    val base = SettingsTheme.typography.item
    Column(modifier = Modifier.fillMaxSize()) {
        @Composable
        fun clock() {
            Text(text = "10:42", style = base, fontSize = (20 * scale).sp, lineHeight = (20 * scale).sp, fontWeight = FontWeight.Bold, color = ink, maxLines = 1)
            Text(text = "Sat 7 Nov", style = base, fontSize = (9 * scale).sp, lineHeight = (11 * scale).sp, color = ink, maxLines = 1)
            Spacer(modifier = Modifier.height(8.dp * scale))
        }
        @Composable
        fun apps() {
            listOf("Phone", "Messages", "Camera", "Music").forEach { name ->
                Text(text = name, style = base, fontSize = (11 * scale).sp, lineHeight = (14 * scale).sp, color = ink, maxLines = 1)
            }
            Spacer(modifier = Modifier.height(8.dp * scale))
        }
        @Composable
        fun widget() {
            Text(text = stringResource(R.string.home_layout_widget), style = base, fontSize = (9 * scale).sp, lineHeight = (11 * scale).sp, color = ink, maxLines = 1)
        }
        when (layout) {
            HomeLayout.TOP -> { clock(); apps(); Spacer(modifier = Modifier.weight(1f)); widget() }
            HomeLayout.THUMB -> { clock(); Spacer(modifier = Modifier.weight(1f)); apps(); widget() }
            HomeLayout.CENTERED -> { Spacer(modifier = Modifier.weight(1f)); clock(); apps(); widget(); Spacer(modifier = Modifier.weight(1f)) }
            HomeLayout.ALL_TOP -> { clock(); apps(); widget(); Spacer(modifier = Modifier.weight(1f)) }
            HomeLayout.ALL_BOTTOM -> { Spacer(modifier = Modifier.weight(1f)); clock(); apps(); widget() }
            else -> { clock(); Spacer(modifier = Modifier.weight(1f)); apps(); Spacer(modifier = Modifier.weight(1f)); widget() }
        }
    }
}
