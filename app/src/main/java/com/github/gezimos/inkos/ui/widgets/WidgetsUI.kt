package com.github.gezimos.inkos.ui.widgets

import com.github.gezimos.inkos.ui.common.horizontal
import com.github.gezimos.inkos.ui.home.PageIndicator
import com.github.gezimos.inkos.ui.home.WidgetEditButton
import com.github.gezimos.inkos.ui.home.WidgetHeightHandles
import com.github.gezimos.inkos.ui.recents.PageHeader

import android.appwidget.AppWidgetHostView
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.zIndex
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.unit.Constraints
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
import com.github.gezimos.inkos.helper.widget.AppWidgetHelper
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
    onWidgetHeightChange: (Int, Int) -> Unit,
    onWidgetMove: (Int, Int) -> Unit
) {
    val screenScale = rememberScreenScale()
    val gap = 12.dp.scaled(screenScale)
    val density = LocalDensity.current
    var draggingId by remember { mutableStateOf<Int?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    val header: @Composable (Int) -> Unit = { pageCount ->
        PageHeader(
            title = stringResource(R.string.shortcut_widgets_short),
            uiState = uiState,
            headerFocused = headerFocused,
            headerSelectedIndex = 1,
            settingsDescription = stringResource(R.string.cd_widgets_settings),
            onTitleClick = {},
            onSettingsClick = onSettingsClick,
            extra = if (pageCount > 1) {
                {
                    PageIndicator(
                        currentPage = currentPage,
                        totalPages = pageCount,
                        color = Theme.colors.text,
                        textIslandsShape = uiState.textIslandsShape,
                        dotSize = 12.dp.scaled(screenScale),
                        dotSpacing = 10.dp.scaled(screenScale),
                        borderWidth = 2.dp.scaled(screenScale),
                        horizontal = true,
                        reversed = uiState.appDrawerAlignment == 2
                    )
                }
            } else null
        )
    }
    val headerGap = 24.dp.scaled(screenScale)
    val heights = widgets.map { it.height.toFloat() }
    SubcomposeLayout(modifier = Modifier.fillMaxSize()) { constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val probeHeight = subcompose("probe") { header(0) }.maxOfOrNull { it.measure(loose).height } ?: 0
        val gapPx = headerGap.roundToPx()
        val availablePx = (constraints.maxHeight - probeHeight - gapPx).coerceAtLeast(0)
        val available = availablePx.toDp()
        val pages = if (widgets.isEmpty()) emptyList() else packWidgetPages(heights, available.value, gap.value)
        val headerPlaceables = subcompose("header") { header(pages.size) }.map { it.measure(loose.copy(maxWidth = constraints.maxWidth)) }
        val headerHeight = headerPlaceables.maxOfOrNull { it.height } ?: 0
        val contentPx = (constraints.maxHeight - headerHeight - gapPx).coerceAtLeast(0)
        val content = subcompose("content") {
            LaunchedEffect(pages.size) { onTotalPages(pages.size.coerceAtLeast(1)) }
            if (widgets.isEmpty()) {
                WidgetsEmpty(uiState, onEmptyClick)
            } else {
                val page = pages.getOrNull(currentPage.coerceIn(0, pages.lastIndex)).orEmpty()
                val widthDp = constraints.maxWidth.toDp().value.toInt()
                val pageAvailable = contentPx.toDp()
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(gap)
                ) {
                    fun endDrag(position: Int) {
                        val gapStep = with(density) { gap.toPx() }
                        fun stepPx(pos: Int) = with(density) { minOf(widgets[page[pos]].height.dp, pageAvailable).toPx() } + gapStep
                        var target = position
                        var remaining = dragOffsetY
                        while (remaining > 0 && target + 1 < page.size && remaining >= stepPx(target + 1) / 2) {
                            remaining -= stepPx(target + 1)
                            target++
                        }
                        while (remaining < 0 && target - 1 >= 0 && -remaining >= stepPx(target - 1) / 2) {
                            remaining += stepPx(target - 1)
                            target--
                        }
                        val id = draggingId
                        draggingId = null
                        dragOffsetY = 0f
                        if (id != null && target != position) onWidgetMove(id, target - position)
                    }
                    page.forEachIndexed { position, index ->
                        val widget = widgets[index]
                        key(widget.id) {
                            PageWidgetView(
                                dragOffsetY = if (draggingId == widget.id) dragOffsetY else 0f,
                                onDragStart = {
                                    draggingId = widget.id
                                    dragOffsetY = 0f
                                },
                                onDrag = { dragOffsetY += it },
                                onDragEnd = { endDrag(position) },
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
                }
            }
        }.map { it.measure(Constraints.fixed(constraints.maxWidth, contentPx)) }
        layout(constraints.maxWidth, constraints.maxHeight) {
            headerPlaceables.forEach { it.placeRelative(0, 0) }
            content.forEach { it.placeRelative(0, headerHeight + gapPx) }
        }
    }
}

@Composable
private fun WidgetsEmpty(uiState: AppsDrawerUiState, onClick: () -> Unit) {
    val ctx = LocalContext.current
    val screenScale = rememberScreenScale()
    val typeface = remember(uiState.appsFont, uiState.customFontPath, uiState.appsFontWeight) { uiState.appsFont.getFont(ctx, uiState.customFontPath, uiState.appsFontWeight) }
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
    onHeightChange: (Int) -> Unit,
    dragOffsetY: Float,
    onDragStart: () -> Unit,
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit
) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(12.dp)
    val latestDragStart by rememberUpdatedState(onDragStart)
    val latestDrag by rememberUpdatedState(onDrag)
    val latestDragEnd by rememberUpdatedState(onDragEnd)
    val showBorder by remember { AppWidgetHelper.getInstance(context) }.pageShowBorders.collectAsState()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .zIndex(if (dragOffsetY != 0f) 1f else 0f)
            .graphicsLayer {
                clip = false
                translationY = dragOffsetY
            },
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
                WidgetEditButton(
                    onClick = {},
                    icon = Icons.Rounded.DragHandle,
                    contentDescription = stringResource(R.string.cd_drag_to_reorder),
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { latestDragStart() },
                                onDragEnd = { latestDragEnd() },
                                onDragCancel = { latestDragEnd() },
                                onDrag = { change, amount ->
                                    change.consume()
                                    latestDrag(amount.y)
                                }
                            )
                        }
                )
            }
        }
        if (isEditMode) {
            WidgetHeightHandles(height = widgetHeight, onHeightChange = onHeightChange)
        }
    }
}
