package com.github.gezimos.inkos.ui.dialogs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.github.gezimos.inkos.R
import com.github.gezimos.inkos.ui.compose.AudioWidgetStylePreview
import com.github.gezimos.inkos.ui.compose.HomeUiRenderState
import kotlinx.coroutines.flow.StateFlow

@Composable
fun AudioWidgetStyleSheet(
    renderState: StateFlow<HomeUiRenderState>,
    selected: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val state by renderState.collectAsState()
    Column(modifier = Modifier.fillMaxWidth()) {
        SheetTitle(stringResource(R.string.audio_widget_style))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .verticalScroll(rememberScrollState())
        ) {
            listOf(0 to R.string.option_default, 1 to R.string.audio_widget_style_minimal, 2 to R.string.audio_widget_style_card, 3 to R.string.audio_widget_style_cover).forEach { (option, label) ->
                PreviewCard(
                    label = stringResource(label),
                    selected = option == selected,
                    height = null,
                    bordered = false,
                    radio = true,
                    onClick = {
                        onSelect(option)
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AudioWidgetStylePreview(state, option)
                }
                Spacer(modifier = Modifier.height(previewGap()))
            }
        }
    }
}
