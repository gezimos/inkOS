package com.github.gezimos.inkos.ui.dialogs

import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.github.gezimos.inkos.helper.system.VibrationHelper
import com.github.gezimos.inkos.style.SettingsTheme
import com.github.gezimos.inkos.style.Theme
import com.github.gezimos.inkos.ui.settings.SettingsComposable
import com.github.gezimos.inkos.ui.settings.rowValueWidth

@Composable
fun SettingRow(label: String, value: String, enabled: Boolean = true, note: String? = null, trailingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null, icon: androidx.compose.ui.graphics.vector.ImageVector? = null, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused = interactionSource.collectIsFocusedAsState().value
    val isHighlighted = enabled && isFocused
    val prefTextColor = Theme.colors.text
    val prefBackgroundColor = Theme.colors.background

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = {
                    try { VibrationHelper.trigger(VibrationHelper.Effect.CLICK) } catch (_: Exception) {}
                    onClick()
                }
            )
            .padding(vertical = 8.dp)
            .then(with(SettingsComposable) {
                Modifier.pillHighlight(isHighlighted, 6.dp, prefTextColor, outerVertical = 14.dp)
            })
            .alpha(if (enabled) 1f else 0.5f),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LeadingIcon(icon, SettingsComposable.highlightContentColor(isHighlighted, prefTextColor, prefBackgroundColor))
        RowLabel(label, note, SettingsComposable.highlightContentColor(isHighlighted, prefTextColor, prefBackgroundColor), Modifier.weight(1f))
        val icon = trailingIcon ?: if (value.isEmpty()) androidx.compose.material.icons.Icons.AutoMirrored.Rounded.KeyboardArrowRight else null
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = value.ifEmpty { null },
                tint = SettingsComposable.highlightContentColor(isHighlighted, prefTextColor, prefBackgroundColor),
                modifier = Modifier.size(20.dp)
            )
        } else {
            Text(
                text = value,
                color = SettingsComposable.highlightContentColor(isHighlighted, prefTextColor, prefBackgroundColor),
                style = SettingsTheme.typography.item.copy(fontFamily = SettingsTheme.typography.title.fontFamily),
                textAlign = TextAlign.End,
                modifier = Modifier.rowValueWidth().padding(end = 7.dp)
            )
        }
    }
}

@Composable
fun ToggleRow(text: String, checked: Boolean, enabled: Boolean = true, note: String? = null, icon: androidx.compose.ui.graphics.vector.ImageVector? = null, onToggle: (Boolean) -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused = interactionSource.collectIsFocusedAsState().value
    val isHighlighted = enabled && isFocused
    val prefTextColor = Theme.colors.text
    val prefBackgroundColor = Theme.colors.background

    val isChecked = checked

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    if (!enabled) return@clickable
                    try { VibrationHelper.trigger(VibrationHelper.Effect.CLICK) } catch (_: Exception) {}
                    onToggle(!isChecked)
                }
            )
            .padding(vertical = 8.dp)
            .alpha(if (enabled) 1f else 0.5f)
            .then(with(SettingsComposable) {
                Modifier.pillHighlight(isHighlighted, 6.dp, prefTextColor, outerVertical = 14.dp)
            }),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LeadingIcon(icon, SettingsComposable.highlightContentColor(isHighlighted, prefTextColor, prefBackgroundColor))
        RowLabel(text, note, SettingsComposable.highlightContentColor(isHighlighted, prefTextColor, prefBackgroundColor), Modifier.weight(1f))
        Box(modifier = Modifier.padding(end = 7.dp), contentAlignment = Alignment.Center) {
            SettingsComposable.CustomToggleSwitch(
                checked = isChecked,
                onCheckedChange = { checkedState ->
                    if (enabled) {
                        try { VibrationHelper.trigger(VibrationHelper.Effect.CLICK) } catch (_: Exception) {}
                        onToggle(checkedState)
                    }
                },
                tint = SettingsComposable.highlightContentColor(isHighlighted, prefTextColor, prefBackgroundColor)
            )
        }
    }
}

@Composable
fun CycleRow(label: String, options: Array<String>, currentIndex: Int, showAlignment: Boolean = false, enabled: Boolean = true, note: String? = null, icon: androidx.compose.ui.graphics.vector.ImageVector? = null, alignments: IntArray? = null, onCycle: (Int) -> Unit) {
    var idx by androidx.compose.runtime.remember(currentIndex) { mutableStateOf(currentIndex.coerceIn(0, options.size - 1)) }
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused = interactionSource.collectIsFocusedAsState().value
    val isHighlighted = enabled && isFocused
    val prefTextColor = Theme.colors.text
    val prefBackgroundColor = Theme.colors.background

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = {
                    idx = (idx + 1) % options.size
                    try { VibrationHelper.trigger(VibrationHelper.Effect.CLICK) } catch (_: Exception) {}
                    onCycle(idx)
                }
            )
            .padding(vertical = 8.dp)
            .then(with(SettingsComposable) {
                Modifier.pillHighlight(isHighlighted, 6.dp, prefTextColor, outerVertical = 14.dp)
            })
            .alpha(if (enabled) 1f else 0.5f),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LeadingIcon(icon, SettingsComposable.highlightContentColor(isHighlighted, prefTextColor, prefBackgroundColor))
        RowLabel(label, note, SettingsComposable.highlightContentColor(isHighlighted, prefTextColor, prefBackgroundColor), Modifier.weight(1f))
        if (showAlignment) {
            Box(modifier = Modifier.padding(end = 7.dp)) {
                with(SettingsComposable) {
                    AlignmentIcon(
                        alignment = alignments?.getOrNull(idx) ?: idx,
                        tint = SettingsComposable.highlightContentColor(isHighlighted, prefTextColor, prefBackgroundColor)
                    )
                }
            }
        } else {
            Text(
                text = options[idx],
                color = SettingsComposable.highlightContentColor(isHighlighted, prefTextColor, prefBackgroundColor),
                style = SettingsTheme.typography.item.copy(fontFamily = SettingsTheme.typography.title.fontFamily),
                textAlign = TextAlign.End,
                modifier = Modifier.rowValueWidth().padding(end = 7.dp)
            )
        }
    }
}

@Composable
fun LeadingIcon(icon: androidx.compose.ui.graphics.vector.ImageVector?, tint: Color) {
    if (icon == null) return
    Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
    Spacer(modifier = Modifier.width(12.dp))
}

@Composable
fun RowLabel(label: String, note: String?, color: Color, modifier: Modifier) {
    Column(modifier = modifier) {
        Text(text = label, color = color, style = SettingsTheme.typography.item)
        if (note != null) {
            Text(
                text = note,
                color = color,
                style = SettingsTheme.typography.item,
                fontSize = SettingsTheme.typography.item.fontSize * 0.7f
            )
        }
    }
}
