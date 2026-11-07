package com.github.gezimos.inkos.ui.compose

import android.appwidget.AppWidgetHostView
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.gezimos.inkos.AppsDrawerUiState
import com.github.gezimos.inkos.R
import com.github.gezimos.inkos.data.Prefs
import com.github.gezimos.inkos.helper.AppWidgetHelper
import com.github.gezimos.inkos.style.Theme
import com.github.gezimos.inkos.style.rememberScreenScale
import com.github.gezimos.inkos.style.scaled

internal fun packWidgetPages(heights: List<Float>, available: Float, gap: Float): List<List<Int>> {
    val pages = mutableListOf<MutableList<Int>>()
    var used = 0f
    heights.forEachIndexed { index, raw ->
        val h = raw.coerceAtMost(available)
        val current = pages.lastOrNull()
        if (current != null && used + gap + h <= available) {
            current.add(index)
            used += gap + h
        } else {
            pages.add(mutableListOf(index))
            used = h
        }
    }
    return pages
}

@Composable
fun WidgetsLayout(
    uiState: AppsDrawerUiState,
    widgets: List<Prefs.PageWidget>,
    views: Map<Int, AppWidgetHostView>,
    currentPage: Int,
    onTotalPages: (Int) -> Unit,
    headerFocused: Boolean,
    isEditMode: Boolean,
    onSettingsClick: () -> Unit,
    onEmptyClick: () -> Unit,
    onWidgetEditClick: (Int) -> Unit,
    onWidgetHeightChange: (Int, Int) -> Unit
) {
    val screenScale = rememberScreenScale()
    val gap = 12.dp.scaled(screenScale)
    Column(modifier = Modifier.fillMaxSize()) {
        PageHeader(
            title = stringResource(R.string.shortcut_widgets_short),
            uiState = uiState,
            headerFocused = headerFocused,
            headerSelectedIndex = 1,
            settingsDescription = stringResource(R.string.cd_widgets_settings),
            onTitleClick = {},
            onSettingsClick = onSettingsClick
        )
        Spacer(modifier = Modifier.height(24.dp.scaled(screenScale)))
        if (widgets.isEmpty()) {
            LaunchedEffect(Unit) { onTotalPages(1) }
            WidgetsEmpty(uiState, onEmptyClick)
            return@Column
        }
        BoxWithConstraints(modifier = Modifier.fillMaxWidth().weight(1f)) {
            val heights = widgets.map { it.height.toFloat() }
            val dotsArea = 12.dp.scaled(screenScale) + gap
            val fullPages = packWidgetPages(heights, maxHeight.value, gap.value)
            val pages = if (fullPages.size > 1) packWidgetPages(heights, (maxHeight - dotsArea).value, gap.value) else fullPages
            val pageAvailable = if (pages.size > 1) maxHeight - dotsArea else maxHeight
            LaunchedEffect(pages.size) { onTotalPages(pages.size) }
            val page = pages.getOrNull(currentPage.coerceIn(0, pages.lastIndex)).orEmpty()
            val widthDp = maxWidth.value.toInt()
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(gap)
            ) {
                page.forEach { index ->
                    val widget = widgets[index]
                    key(widget.id) {
                        PageWidgetView(
                            view = views[widget.id],
                            widthDp = widthDp,
                            widgetHeight = widget.height,
                            height = minOf(widget.height.dp, pageAvailable),
                            isEditMode = isEditMode,
                            onEditClick = { onWidgetEditClick(widget.id) },
                            onHeightChange = { onWidgetHeightChange(widget.id, it) }
                        )
                    }
                }
                if (pages.size > 1) {
                    Spacer(modifier = Modifier.weight(1f))
                    PageIndicator(
                        currentPage = currentPage,
                        totalPages = pages.size,
                        color = Theme.colors.text,
                        textIslandsShape = uiState.textIslandsShape,
                        dotSize = 12.dp.scaled(screenScale),
                        dotSpacing = 10.dp.scaled(screenScale),
                        borderWidth = 2.dp.scaled(screenScale),
                        horizontal = true,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }
}

@Composable
private fun WidgetsEmpty(uiState: AppsDrawerUiState, onClick: () -> Unit) {
    val ctx = LocalContext.current
    val screenScale = rememberScreenScale()
    val typeface = remember(uiState.appsFont, uiState.customFontPath) { uiState.appsFont.getFont(ctx, uiState.customFontPath) }
    val fontFamily = remember(typeface) { if (typeface != null) FontFamily(typeface) else FontFamily.Default }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = stringResource(R.string.no_page_widgets),
            color = Theme.colors.text,
            fontSize = uiState.appDrawerSize.sp.scaled(screenScale),
            fontFamily = fontFamily,
            textAlign = TextAlign.Center,
            modifier = Modifier.clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
        )
    }
}

@Composable
private fun PageWidgetView(
    view: AppWidgetHostView?,
    widthDp: Int,
    widgetHeight: Int,
    height: Dp,
    isEditMode: Boolean,
    onEditClick: () -> Unit,
    onHeightChange: (Int) -> Unit
) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(12.dp)
    val showBorder by remember { AppWidgetHelper.getInstance(context) }.pageShowBorders.collectAsState()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .graphicsLayer(clip = false),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (isEditMode || view == null || showBorder) Modifier.border(2.dp, Theme.colors.text, shape) else Modifier)
                .clip(shape),
            contentAlignment = Alignment.Center
        ) {
            if (view != null) {
                val heightDp = height.value.toInt()
                LaunchedEffect(view, widthDp, heightDp) {
                    AppWidgetHelper.getInstance(context).applyWidgetSize(view, widthDp, heightDp)
                }
                key(view) {
                    AndroidView(
                        factory = { ctx ->
                            FrameLayout(ctx).apply {
                                (view.parent as? ViewGroup)?.removeView(view)
                                addView(view, FrameLayout.LayoutParams(
                                    FrameLayout.LayoutParams.MATCH_PARENT,
                                    FrameLayout.LayoutParams.MATCH_PARENT
                                ).apply { gravity = Gravity.CENTER })
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else {
                Text(stringResource(R.string.loading_widget), color = Theme.colors.text.copy(alpha = 0.5f), fontSize = 14.sp)
            }
            if (isEditMode) {
                WidgetEditButton(onClick = onEditClick, modifier = Modifier.align(Alignment.CenterEnd))
            }
        }
        if (isEditMode) {
            WidgetHeightHandles(height = widgetHeight, onHeightChange = onHeightChange)
        }
    }
}
