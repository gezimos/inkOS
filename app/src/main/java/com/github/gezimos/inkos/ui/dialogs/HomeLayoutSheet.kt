package com.github.gezimos.inkos.ui.dialogs

import androidx.compose.material.icons.rounded.ViewColumn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.unit.dp
import com.github.gezimos.inkos.R
import com.github.gezimos.inkos.MainViewModel
import com.github.gezimos.inkos.data.Constants
import com.github.gezimos.inkos.data.Prefs
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.github.gezimos.inkos.data.HomeLayout
import com.github.gezimos.inkos.style.SettingsTheme
import com.github.gezimos.inkos.style.Theme

@Composable
private fun LayoutTab(icon: ImageVector, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, style = SettingsTheme.typography.item, color = LocalContentColor.current, maxLines = 1)
    }
}

@Composable
fun HomeLayoutSheet(
    viewModel: MainViewModel,
    initialTab: Int = 0,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val uiState by viewModel.homeUiState.collectAsState()
    val tab = remember { mutableIntStateOf(initialTab) }
    Column(modifier = Modifier.fillMaxWidth()) {
        val context = LocalContext.current
        val defaults = remember { Prefs.defaults(context) }
        val marginsTab = tab.intValue == 1
        SheetTitle(
            stringResource(if (marginsTab) R.string.margin_offset else R.string.home_layout),
            onReset = if (marginsTab) {
                {
                    viewModel.setHomeAppsYOffset(defaults.homeAppsYOffset)
                    viewModel.setTopWidgetMargin(defaults.topWidgetMargin)
                    viewModel.setBottomWidgetMargin(defaults.bottomWidgetMargin)
                }
            } else null,
            resetEnabled = uiState.homeAppsYOffset != defaults.homeAppsYOffset || uiState.topWidgetMargin != defaults.topWidgetMargin || uiState.bottomWidgetMargin != defaults.bottomWidgetMargin
        )
        SheetTabRow(
            selectedIndex = tab.intValue,
            tabs = listOf(
                { LayoutTab(Icons.Rounded.Dashboard, stringResource(R.string.config_layout)) },
                { LayoutTab(Icons.Rounded.Height, stringResource(R.string.tab_margins)) }
            ),
            onTabSelected = { tab.intValue = it }
        )
        Spacer(modifier = Modifier.height(16.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .fadingScroll()
        ) {
            if (tab.intValue == 1) {
                HomeMarginsContent(viewModel)
            } else {
                HomeLayoutGrid(viewModel) {
                    onSelect(it)
                    onDismiss()
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
fun HomeMarginsContent(viewModel: MainViewModel) {
    val uiState by viewModel.homeUiState.collectAsState()
    val context = LocalContext.current
    val defaults = remember { Prefs.defaults(context) }
    Column(modifier = Modifier.fillMaxWidth()) {
        if (HomeLayout.appsOffsetAdjustable(uiState.homeLayout)) {
            SheetSlider(stringResource(R.string.home_apps_y_offset), uiState.homeAppsYOffset, Constants.MIN_HOME_APPS_Y_OFFSET, uiState.maxHomeAppsYOffset, defaults.homeAppsYOffset) { viewModel.setHomeAppsYOffset(it) }
        }
        SheetSlider(stringResource(R.string.top_widget_margin), uiState.topWidgetMargin, 0, Constants.MAX_TOP_WIDGET_MARGIN, defaults.topWidgetMargin) { viewModel.setTopWidgetMargin(it) }
        SheetSlider(stringResource(R.string.bottom_widget_margin), uiState.bottomWidgetMargin, 0, Constants.MAX_BOTTOM_WIDGET_MARGIN, defaults.bottomWidgetMargin) { viewModel.setBottomWidgetMargin(it) }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
fun HomeLayoutGrid(viewModel: MainViewModel, onSelect: (Int) -> Unit) {
    val uiState by viewModel.homeUiState.collectAsState()
    val selected = uiState.homeLayout
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth()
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
                                onClick = { onSelect(layout) },
                                modifier = Modifier.width(cardSize)
                            ) {
                                MiniHomeLayout(layout, contentScale)
                            }
                        }
                    }
                }
                ToggleRow(stringResource(R.string.home_apps_columns), uiState.homeAppsColumns == 2, note = stringResource(R.string.desc_home_apps_columns), icon = Icons.Rounded.ViewColumn) { checked ->
                    viewModel.setHomeAppsColumns(if (checked) 2 else 1)
                }
            }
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
