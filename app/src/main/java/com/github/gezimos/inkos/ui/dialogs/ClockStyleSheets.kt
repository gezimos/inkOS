package com.github.gezimos.inkos.ui.dialogs

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.github.gezimos.inkos.R
import com.github.gezimos.inkos.data.ClockModule
import com.github.gezimos.inkos.data.ClockStyles
import com.github.gezimos.inkos.data.DateRowMode
import com.github.gezimos.inkos.data.DateStyle
import com.github.gezimos.inkos.style.SettingsTheme
import com.github.gezimos.inkos.style.Theme
import com.github.gezimos.inkos.ui.compose.ClockStylePreview
import com.github.gezimos.inkos.ui.compose.HomeUiRenderState
import kotlinx.coroutines.flow.StateFlow

@Composable
fun ClockModulePickerSheet(
    renderState: StateFlow<HomeUiRenderState>,
    selected: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val state by renderState.collectAsState()
    val previewState = state.copy(dateAlignment = state.clockAlignment)
    fun pick(module: Int) {
        onSelect(module)
        onDismiss()
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        SheetTitle(stringResource(R.string.clock_date_section))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .verticalScroll(rememberScrollState())
        ) {
            PreviewGrid(ClockModule.ORDER) { module, modifier ->
                PreviewCard(
                    label = stringResource(ClockModule.nameRes(module)),
                    selected = module == selected,
                    height = PREVIEW_CARD_HEIGHT,
                    contentPadding = previewCardPadding(),
                    onClick = { pick(module) },
                    modifier = modifier
                ) {
                    if (module != ClockModule.NONE || previewState.showDateRow) {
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
    }
}

@Composable
fun DateRowLayoutSheet(
    renderState: StateFlow<HomeUiRenderState>,
    selected: DateStyle,
    onSelect: (DateStyle) -> Unit,
    onDismiss: () -> Unit
) {
    val state by renderState.collectAsState()
    Column(modifier = Modifier.fillMaxWidth()) {
        SheetTitle(stringResource(R.string.date_row_layout))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .verticalScroll(rememberScrollState())
        ) {
            DateStyle.entries.forEach { option ->
                PreviewCard(
                    label = stringResource(option.labelRes),
                    selected = option == selected,
                    height = null,
                    onClick = {
                        onSelect(option)
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (option != DateStyle.NONE) {
                        ClockStylePreview(
                            state.copy(showDateRow = true, dateRowMode = if (option == DateStyle.NEXT_EVENT) DateRowMode.EVENT else DateRowMode.ITEMS),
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
    }
}

fun clockStylesNote(context: Context, styles: List<Int>): String =
    context.getString(R.string.note_only_for_styles, styles.joinToString(", ") { context.getString(ClockStyles.nameRes(it)) })
