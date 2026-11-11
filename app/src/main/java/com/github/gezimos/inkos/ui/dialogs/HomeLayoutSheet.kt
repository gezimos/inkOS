package com.github.gezimos.inkos.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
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
import com.github.gezimos.inkos.MainViewModel
import com.github.gezimos.inkos.data.Constants
import com.github.gezimos.inkos.data.Prefs
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material3.Icon
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.github.gezimos.inkos.data.HomeLayout
import com.github.gezimos.inkos.style.SettingsTheme
import com.github.gezimos.inkos.style.Theme

@Composable
fun HomeLayoutSheet(
    viewModel: MainViewModel,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val uiState by viewModel.homeUiState.collectAsState()
    val selected = uiState.homeLayout
    val tab = remember { mutableIntStateOf(0) }
    Column(modifier = Modifier.fillMaxWidth()) {
        SheetTitle(stringResource(if (tab.intValue == 0) R.string.home_layout else R.string.margin_offset))
        SheetTabRow(
            selectedIndex = tab.intValue,
            tabs = listOf(
                { Icon(imageVector = Icons.Rounded.Dashboard, contentDescription = stringResource(R.string.home_layout)) },
                { Icon(imageVector = Icons.Rounded.Height, contentDescription = stringResource(R.string.margin_offset)) }
            ),
            onTabSelected = { tab.intValue = it }
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (tab.intValue == 1) {
            val context = LocalContext.current
            val defaults = remember { Prefs.defaults(context) }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                if (HomeLayout.appsOffsetAdjustable(selected)) {
                    SheetSlider(stringResource(R.string.home_apps_y_offset), uiState.homeAppsYOffset, Constants.MIN_HOME_APPS_Y_OFFSET, uiState.maxHomeAppsYOffset, defaults.homeAppsYOffset) { viewModel.setHomeAppsYOffset(it) }
                }
                SheetSlider(stringResource(R.string.top_widget_margin), uiState.topWidgetMargin, 0, Constants.MAX_TOP_WIDGET_MARGIN, defaults.topWidgetMargin) { viewModel.setTopWidgetMargin(it) }
                SheetSlider(stringResource(R.string.bottom_widget_margin), uiState.bottomWidgetMargin, 0, Constants.MAX_BOTTOM_WIDGET_MARGIN, defaults.bottomWidgetMargin) { viewModel.setBottomWidgetMargin(it) }
                Spacer(modifier = Modifier.height(8.dp))
            }
            return@Column
        }
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .verticalScroll(rememberScrollState())
        ) {
            val gap = previewGap()
            val columns = if (maxWidth < 480.dp) 2 else 3
            val cardSize = (maxWidth - gap * (columns - 1)) / columns
            val cardHeight = (cardSize * 0.75f).coerceAtMost(130.dp)
            val contentScale = (cardSize / 160.dp).coerceIn(0.5f, 1f)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(gap)
            ) {
                HomeLayout.ORDER.chunked(columns).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(gap)
                    ) {
                        row.forEach { layout ->
                            PreviewCard(
                                label = stringResource(HomeLayout.nameRes(layout)),
                                selected = layout == selected,
                                height = cardHeight,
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
            Text(text = "10:42", style = base, fontSize = (20 * scale).sp, lineHeight = (20 * scale).sp, color = ink, maxLines = 1)
            Text(text = "Sat 7 Nov", style = base, fontSize = (9 * scale).sp, lineHeight = (11 * scale).sp, color = ink, maxLines = 1)
            Spacer(modifier = Modifier.height(8.dp * scale))
        }
        @Composable
        fun apps() {
            listOf(0.9f, 0.7f, 0.8f).forEach { fraction ->
                Box(modifier = Modifier.fillMaxWidth(fraction).height(5.dp * scale).background(ink))
                Spacer(modifier = Modifier.height(6.dp * scale))
            }
            Spacer(modifier = Modifier.height(2.dp * scale))
        }
        @Composable
        fun widget() {
            Box(modifier = Modifier.fillMaxWidth(0.5f).height(3.dp * scale).background(ink))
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
