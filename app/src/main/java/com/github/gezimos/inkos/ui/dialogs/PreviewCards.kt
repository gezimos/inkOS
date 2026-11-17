package com.github.gezimos.inkos.ui.dialogs

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.gezimos.inkos.style.SettingsTheme
import com.github.gezimos.inkos.style.Theme
import com.github.gezimos.inkos.style.scaled
import com.github.gezimos.inkos.style.rememberScreenScale

internal val PREVIEW_CARD_HEIGHT = 112.dp

@Composable
internal fun previewGap(): Dp = 12.dp.scaled(rememberScreenScale())

@Composable
internal fun previewCardPadding(): Dp = 12.dp.scaled(rememberScreenScale())

@Composable
internal fun <T> PreviewGrid(items: List<T>, card: @Composable (T, Modifier) -> Unit) {
    val gap = previewGap()
    items.chunked(2).forEach { pair ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            pair.forEach { card(it, Modifier.weight(1f)) }
            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(gap))
    }
}

@Composable
internal fun PreviewCard(
    label: String,
    selected: Boolean,
    height: Dp?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: Dp = 10.dp,
    bordered: Boolean = true,
    radio: Boolean = false,
    preview: @Composable () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(10.dp)
    val borderWidth = if (selected) 3.dp else 1.dp
    Box(modifier = modifier) {
        Column(horizontalAlignment = Alignment.Start) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (height != null) Modifier.height(height) else Modifier)
                    .focusHalo(interaction, shape)
                    .then(
                        when {
                            !bordered -> Modifier
                            selected -> Modifier.border(borderWidth, Theme.colors.text, shape)
                            else -> Modifier.dashedBorder(borderWidth, Theme.colors.text, 10.dp)
                        }
                    )
                    .padding(contentPadding)
                    .clipToBounds()
                    .focusProperties { onEnter = { cancelFocusChange() } }
                    .focusGroup(),
                contentAlignment = Alignment.Center
            ) {
                preview()
            }
            if (radio) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    RadioButton(
                        selected = selected,
                        onClick = null,
                        colors = RadioButtonDefaults.colors(selectedColor = Theme.colors.text, unselectedColor = Theme.colors.text)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = label,
                        style = SettingsTheme.typography.item,
                        color = Theme.colors.text,
                        maxLines = 1
                    )
                }
            } else {
                Text(
                    text = label,
                    style = if (selected) SettingsTheme.typography.title else SettingsTheme.typography.item,
                    color = Theme.colors.text,
                    maxLines = 1,
                    modifier = Modifier.padding(top = 6.dp, start = 6.dp)
                )
            }
        }
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(interactionSource = interaction, indication = null, onClick = onClick)
        )
    }
}

private fun Modifier.dashedBorder(width: Dp, color: androidx.compose.ui.graphics.Color, radius: Dp): Modifier =
    drawBehind {
        val stroke = width.toPx()
        val dash = 6.dp.toPx()
        val inset = stroke / 2f
        drawRoundRect(
            color = color,
            topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
            size = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius.toPx() - inset),
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = stroke,
                pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(dash, dash * 0.7f))
            )
        )
    }
