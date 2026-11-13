package com.github.gezimos.inkos.ui.dialogs

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.github.gezimos.inkos.HomeUiState
import com.github.gezimos.inkos.R
import com.github.gezimos.inkos.data.ClockModule
import com.github.gezimos.inkos.data.ClockStyles
import com.github.gezimos.inkos.data.DateRowMode
import com.github.gezimos.inkos.data.DateStyle
import com.github.gezimos.inkos.style.SettingsTheme
import com.github.gezimos.inkos.style.Theme
import com.github.gezimos.inkos.ui.home.ClockStylePreview
import com.github.gezimos.inkos.ui.home.HomeUiRenderState
import kotlinx.coroutines.flow.StateFlow

@Composable
fun ClockDateStyleSheet(
    renderState: StateFlow<HomeUiRenderState>,
    uiState: StateFlow<HomeUiState>,
    initialTab: Int,
    onSelectClock: (Int) -> Unit,
    onSelectDate: (DateStyle) -> Unit
) {
    val state by renderState.collectAsState()
    val ui by uiState.collectAsState()
    var tab by rememberSaveable { mutableIntStateOf(initialTab.coerceIn(0, 1)) }
    Column(modifier = Modifier.fillMaxWidth()) {
        SheetTitle(stringResource(R.string.clock_date_section))
        SheetTabRow(
            selectedIndex = tab,
            tabs = listOf(
                { Text(stringResource(R.string.home_item_clock), style = SettingsTheme.typography.item, color = LocalContentColor.current) },
                { Text(stringResource(R.string.home_item_date), style = SettingsTheme.typography.item, color = LocalContentColor.current) }
            ),
            onTabSelected = { tab = it }
        )
        Spacer(modifier = Modifier.height(8.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .fadingScroll()
        ) {
            if (tab == 0) ClockTab(state, ui.clockModule, onSelectClock)
            else DateTab(state, ui, onSelectDate)
        }
    }
}

@Composable
private fun ClockTab(state: HomeUiRenderState, selected: Int, onSelect: (Int) -> Unit) {
    val previewState = state.copy(dateAlignment = state.clockAlignment)
    PreviewGrid(ClockModule.ORDER) { module, modifier ->
        PreviewCard(
            label = stringResource(ClockModule.nameRes(module)),
            selected = module == selected,
            height = PREVIEW_CARD_HEIGHT,
            contentPadding = previewCardPadding(),
            onClick = { onSelect(module) },
            modifier = modifier
        ) {
            if (module == ClockModule.WIDGET) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Widgets, contentDescription = null, tint = Theme.colors.text, modifier = Modifier.size(32.dp))
                }
            } else if (module != ClockModule.NONE || previewState.showDateRow) {
                ClockStylePreview(
                    previewState,
                    ClockModule.effectiveStyle(module),
                    twoLines = previewState.dateRowTwoLines,
                    showDateRow = previewState.showDateRow,
                    showClock = ClockModule.hasClock(module)
                )
            }
        }
    }
}

@Composable
private fun DateTab(state: HomeUiRenderState, ui: HomeUiState, onSelect: (DateStyle) -> Unit) {
    if (ui.hasClock && ClockStyles.hasBuiltInDate(ui.effectiveClockStyle)) {
        Text(
            stringResource(R.string.date_row_set_by_clock, stringResource(ClockStyles.nameRes(ui.effectiveClockStyle))),
            style = SettingsTheme.typography.item,
            color = Theme.colors.text,
            modifier = Modifier.padding(vertical = 16.dp)
        )
        return
    }
    DateStyle.entries.forEach { option ->
        PreviewCard(
            label = stringResource(option.labelRes),
            selected = option == ui.dateStyle,
            height = null,
            onClick = { onSelect(option) },
            modifier = Modifier.fillMaxWidth()
        ) {
            if (option != DateStyle.NONE) {
                ClockStylePreview(
                    state.copy(showDateRow = true, dateRowMode = when (option) { DateStyle.NEXT_EVENT -> DateRowMode.EVENT; DateStyle.SCREEN_TIME -> DateRowMode.USAGE; else -> DateRowMode.ITEMS }),
                    state.clockStyle,
                    twoLines = option == DateStyle.TWO_LINES,
                    showDateRow = true,
                    showClock = false
                )
            } else {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
        Spacer(modifier = Modifier.height(previewGap()))
    }
}

fun clockStylesNote(context: Context, styles: List<Int>): String =
    context.getString(R.string.note_only_for_styles, styles.joinToString(", ") { context.getString(ClockStyles.nameRes(it)) })
