package com.github.gezimos.inkos.ui.dialogs

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.github.gezimos.inkos.R
import com.github.gezimos.inkos.helper.time.TimeZones
import com.github.gezimos.inkos.style.SettingsTheme
import com.github.gezimos.inkos.style.Theme
import com.github.gezimos.inkos.ui.settings.SettingsComposable

@Composable
fun TimeZonePickerSheet(
    selectedId: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val zones = remember { TimeZones.all() }
    var query by remember { mutableStateOf("") }
    val filtered = remember(zones, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) zones
        else zones.filter { it.matches(q) }
    }
    val initialIndex = remember { zones.indexOfFirst { it.id == selectedId }.coerceAtLeast(0) }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    LaunchedEffect(query) {
        if (query.isNotBlank()) listState.scrollToItem(0)
    }

    val focusManager = LocalFocusManager.current
    fun pickFirst() {
        val first = filtered.firstOrNull() ?: return
        onSelect(first.id)
        onDismiss()
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        SheetTitle(stringResource(R.string.second_clock_zone))
        val textStyle = SettingsTheme.typography.item.copy(color = Theme.colors.text)
        BasicTextField(
            value = query,
            onValueChange = { query = it.replace("\n", "") },
            singleLine = true,
            textStyle = textStyle,
            cursorBrush = SolidColor(Theme.colors.text),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { pickFirst() }),
            modifier = Modifier
                .fillMaxWidth()
                .onPreviewKeyEvent { event ->
                    if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when (event.key) {
                        Key.Enter, Key.NumPadEnter -> { pickFirst(); true }
                        Key.DirectionDown -> focusManager.moveFocus(FocusDirection.Down)
                        else -> false
                    }
                }
                .padding(vertical = 6.dp)
                .border(1.dp, Theme.colors.text, RoundedCornerShape(4.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            decorationBox = { field ->
                Box {
                    if (query.isEmpty()) {
                        Text(stringResource(R.string.search), style = textStyle, color = Theme.colors.text.copy(alpha = 0.5f))
                    }
                    field()
                }
            }
        )
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth().height(56.dp * 6)
        ) {
            items(filtered, key = { it.id }) { zone ->
                SettingsComposable.SettingsHomeItem(
                    title = zone.title,
                    description = zone.detail,
                    imageVector = if (zone.id == selectedId) Icons.Rounded.Check else null,
                    onClick = {
                        onSelect(zone.id)
                        onDismiss()
                    },
                    horizontalPadding = 0.dp,
                    verticalPadding = 8.dp,
                    focusVerticalPadding = 16.dp
                )
            }
        }
    }
}
