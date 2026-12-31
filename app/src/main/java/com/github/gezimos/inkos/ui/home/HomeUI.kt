package com.github.gezimos.inkos.ui.home

import com.github.gezimos.inkos.ui.common.textShadow

import com.github.gezimos.inkos.ui.common.FocusZone
import com.github.gezimos.inkos.ui.common.GestureHelper
import com.github.gezimos.inkos.ui.common.OneTimeTooltip
import com.github.gezimos.inkos.ui.common.TooltipBubble
import com.github.gezimos.inkos.ui.common.horizontal
import com.github.gezimos.inkos.ui.common.rememberInkosWallpaper
import com.github.gezimos.inkos.ui.settings.SettingsComposable

import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.draw.drawWithContent
import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.ui.unit.Density
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.layout
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.SwipeVertical
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import kotlin.math.roundToInt
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.github.gezimos.inkos.R
import com.github.gezimos.inkos.data.Constants
import com.github.gezimos.inkos.data.HomeLayout
import com.github.gezimos.inkos.data.HomeAppUiState
import com.github.gezimos.inkos.data.Prefs
import com.github.gezimos.inkos.helper.ui.EditModeHelper
import com.github.gezimos.inkos.helper.icon.IconUtility
import com.github.gezimos.inkos.data.ThemePreset
import com.github.gezimos.inkos.style.AppColors
import com.github.gezimos.inkos.style.LocalAppColors
import com.github.gezimos.inkos.style.Theme
import com.github.gezimos.inkos.style.rememberScreenScale
import com.github.gezimos.inkos.style.scaled
import com.github.gezimos.inkos.ui.dialogs.SheetTitle
import androidx.compose.runtime.CompositionLocalProvider
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import androidx.compose.ui.unit.Dp
import kotlin.math.abs

@Composable
fun HomeUI(
    state: HomeUiRenderState,
    callbacks: HomeUiCallbacks,
    selectedAppId: Int? = null,
    showDpadMode: Boolean = false,
    dpadActivatedAppId: Int? = null,
    onDpadActivatedHandled: (Int) -> Unit = {},
    onHomeAppsBoundsChanged: (Rect?) -> Unit = {},
    onBottomWidgetHeightChanged: (Int) -> Unit = {},
    onHeaderTopChanged: (Float) -> Unit = {},
    focusZone: FocusZone? = null,
    selectedMediaButton: Int? = null,
    selectedDateItem: Int = 0,
    selectedShortcutButton: Int? = null,
    showEditMode: Boolean = false,
    editOutline: EditOutline? = null,
    isPreview: Boolean = false,
    clockState: kotlinx.coroutines.flow.StateFlow<com.github.gezimos.inkos.ClockState>? = null
) {
    val alignment = when (state.quoteAlignment) {
        0 -> Alignment.Start
        2 -> Alignment.End
        else -> Alignment.CenterHorizontally
    }

    val bgAlpha = (state.backgroundOpacity.coerceIn(0, 255).toFloat() / 255f)
    val screenScale = rememberScreenScale()

    
    val density = LocalDensity.current
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }
    
    // --- Insets ---
    val statusBarPadding = if (isPreview || !prefs.showStatusBar) 0.dp else {
        val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val cutoutTop = WindowInsets.displayCutout.asPaddingValues().calculateTopPadding()
        maxOf(statusTop, cutoutTop)
    }
    val navBarPadding = if (isPreview || !prefs.showNavigationBar) 0.dp else {
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    }

    val topOffset = maxOf(statusBarPadding, state.topWidgetMargin.dp)
    val outlineColor = Theme.colors.text.copy(alpha = 0.5f)
    val outlineTargets = remember(showEditMode, state.currentPage) { androidx.compose.runtime.mutableStateMapOf<Any, androidx.compose.ui.geometry.Rect>() }
    var homeOrigin by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    var headerHeightDp by remember { mutableStateOf(48.dp) }
    val homeLayout = state.homeLayout
    val appsGap = 16.dp.scaled(screenScale)
    val widgetBottomPadding = maxOf(state.bottomWidgetMargin.dp, navBarPadding)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { homeOrigin = it.positionInRoot() }
            .drawWithContent {
                drawContent()
                val union = outlineTargets.filterKeys { it !is String }.values.reduceOrNull { a, b ->
                    androidx.compose.ui.geometry.Rect(minOf(a.left, b.left), minOf(a.top, b.top), maxOf(a.right, b.right), maxOf(a.bottom, b.bottom))
                }
                if (union != null) drawEditOutline(union.translate(-homeOrigin), outlineColor)
                outlineTargets.forEach { (key, rect) ->
                    if (key is String && rect.width > 0f && rect.height > 0f) drawEditOutline(rect.translate(-homeOrigin), outlineColor)
                }
            }
    ) {
        if (!isPreview) {
            val inkosBitmap = rememberInkosWallpaper()
            if (inkosBitmap != null) {
                Image(
                    bitmap = inkosBitmap,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }
        
        // Background overlay on top of inkOS wallpaper
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Theme.colors.background.copy(alpha = bgAlpha))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    callbacks.onBackgroundClick()
                }
        )
        
        // First-launch tooltip sequence: pinch → swipe pages → long swipe drawer.
        // Single persistent bubble; Next advances through steps, X / outside skips remaining.
        if (!isPreview) {
            val tooltipKeyPinch = "tooltip_home_pinch_settings"
            val tooltipKeySwipePages = "tooltip_home_swipe_pages"
            val tooltipKeyLongSwipeDrawer = "tooltip_home_long_swipe_drawer"
            var tooltipStep by remember { mutableIntStateOf(-1) }
            val tooltipReset by Prefs.tooltipReset.collectAsState()
            val longSwipeSteps = remember(tooltipReset) {
                listOf(
                    Triple(prefs.longSwipeUpAction, R.string.tooltip_long_swipe_up, Icons.Rounded.ArrowUpward),
                    Triple(prefs.longSwipeDownAction, R.string.tooltip_long_swipe_down, Icons.Rounded.ArrowDownward),
                    Triple(prefs.longSwipeLeftAction, R.string.tooltip_long_swipe_left, Icons.AutoMirrored.Rounded.ArrowBack),
                    Triple(prefs.longSwipeRightAction, R.string.tooltip_long_swipe_right, Icons.AutoMirrored.Rounded.ArrowForward)
                ).filter { it.first != Constants.Action.Disabled }
            }
            val firstPendingTooltip = {
                when {
                    !prefs.isTooltipShown(tooltipKeyPinch) -> 1
                    !prefs.isTooltipShown(tooltipKeySwipePages) -> 2
                    !prefs.isTooltipShown(tooltipKeyLongSwipeDrawer) && longSwipeSteps.isNotEmpty() -> 3
                    else -> 0
                }
            }
            LaunchedEffect(prefs.firstOpen, tooltipReset) {
                tooltipStep = if (prefs.firstOpen) 0 else firstPendingTooltip()
            }
            val lastTooltipStep = 2 + longSwipeSteps.size
            if (tooltipStep in 1..lastTooltipStep) {
                val longStep = longSwipeSteps.getOrNull(tooltipStep - 3)
                val isLastStep = tooltipStep == lastTooltipStep
                TooltipBubble(
                    title = when {
                        tooltipStep == 1 -> stringResource(R.string.settings_name)
                        tooltipStep == 2 -> stringResource(R.string.tooltip_home_pages_title)
                        else -> longStep?.first?.getString(context) ?: ""
                    },
                    lines = when {
                        tooltipStep == 1 -> listOf(stringResource(R.string.tooltip_pinch_settings))
                        tooltipStep == 2 -> listOf(stringResource(R.string.tooltip_swipe_pages))
                        else -> listOf(longStep?.let { stringResource(it.second) } ?: "")
                    },
                    icon = when {
                        tooltipStep == 1 -> null
                        tooltipStep == 2 -> Icons.Rounded.SwipeVertical
                        else -> longStep?.third
                    },
                    animFrames = if (tooltipStep == 1) listOf(R.drawable.pinch1, R.drawable.pinch2) else emptyList(),
                    alignment = Alignment.Center,
                    nextLabel = if (isLastStep) stringResource(R.string.done) else stringResource(R.string.next),
                    onNext = {
                        when {
                            tooltipStep == 1 -> { prefs.markTooltipShown(tooltipKeyPinch); tooltipStep = firstPendingTooltip() }
                            tooltipStep == 2 -> { prefs.markTooltipShown(tooltipKeySwipePages); tooltipStep = firstPendingTooltip() }
                            isLastStep -> { prefs.markTooltipShown(tooltipKeyLongSwipeDrawer); tooltipStep = 0 }
                            else -> tooltipStep++
                        }
                    },
                    onDismiss = {
                        prefs.markTooltipShown(tooltipKeyPinch)
                        prefs.markTooltipShown(tooltipKeySwipePages)
                        prefs.markTooltipShown(tooltipKeyLongSwipeDrawer)
                        tooltipStep = 0
                    }
                )
            }

            // Single-page users are the only ones whose bindings changed meaning when short and
            // long swipes were split, so only they get told.
            if (tooltipStep == 0 && prefs.gestureSplitNoticePending && prefs.homePagesNum <= 1) {
                OneTimeTooltip(
                    key = "tooltip_gesture_split",
                    title = stringResource(R.string.gesture_split_notice_title),
                    lines = listOf(
                        stringResource(R.string.gesture_split_notice_body),
                        stringResource(R.string.gesture_split_notice_body2)
                    ),
                    icon = Icons.Rounded.SwipeVertical,
                    alignment = Alignment.Center
                )
            }

            // D-pad up and down no longer fall back to a swipe action at the list boundary, so
            // anyone who had gesture settings before is told where the bindings moved.
            if (tooltipStep == 0 && prefs.keypadNoticePending) {
                OneTimeTooltip(
                    key = "tooltip_keypad_split",
                    title = stringResource(R.string.keypad_notice_title),
                    lines = listOf(
                        stringResource(R.string.keypad_notice_body),
                        stringResource(R.string.keypad_notice_body2)
                    ),
                    icon = Icons.Rounded.Dialpad,
                    alignment = Alignment.Center
                )
            }

            // Keypad devices have no way to discover that the number keys do anything, so tell
            // them once. Android reports the D-pad itself on these phones.
            if (tooltipStep == 0 && !prefs.keypadNoticePending &&
                com.github.gezimos.inkos.helper.system.DeviceHelper.isDpadDevice(LocalContext.current)
            ) {
                OneTimeTooltip(
                    key = "tooltip_dpad_keys",
                    title = stringResource(R.string.dpad_keys_tip_title),
                    lines = listOf(
                        stringResource(R.string.dpad_keys_tip_body),
                        stringResource(R.string.dpad_keys_tip_body2)
                    ),
                    icon = Icons.Rounded.Dialpad,
                    alignment = Alignment.Center
                )
            }
        }

        val fitKey = listOf(state.appTextSize, state.appPadding, state.homeAppsColumns, state.iconSourceMode, state.fontWeights["apps"], state.allCapsApps, state.smallCapsApps, prefs.appsFont)
        val pagerHeight = remember(fitKey) { mutableIntStateOf(0) }
        val pagerRows = remember(fitKey) { mutableIntStateOf(0) }
        val rowsOnPage = run {
            val perPage = state.appsPerPage.coerceAtLeast(1)
            val count = (state.homeApps.size - state.currentPage * perPage).coerceIn(0, perPage)
            if (state.homeAppsColumns == 2 && count > 1) (count + 1) / 2 else count
        }
        val showPageDots = state.pageIndicatorVisible && state.totalPages > 1
            && !(state.shortcutPageDots && state.bottomWidgetType == Constants.BottomWidgetType.Shortcuts.value)
            && state.bottomWidgetType != Constants.BottomWidgetType.PageDots.value
        val dotsBeside = HomeLayout.pageDotsBeside(homeLayout)
        val pageDots: @Composable (Modifier, Boolean) -> Unit = { dotsModifier, horizontal ->
            PageIndicator(
                currentPage = state.currentPage,
                totalPages = state.totalPages,
                color = Theme.colors.text,
                showTextIslands = state.textIslands,
                textIslandsInverted = state.textIslandsInverted,
                textIslandsShape = state.textIslandsShape,
                dotSize = state.pageIndicatorDotSize.dp.scaled(screenScale),
                dotSpacing = (state.pageIndicatorDotSize * 0.8f).dp.scaled(screenScale),
                borderWidth = (state.pageIndicatorDotSize / 6f).dp.scaled(screenScale),
                modifier = dotsModifier,
                horizontal = horizontal,
                reversed = horizontal && state.homeAlignment == 2
            )
        }
        val dotsFixed = showPageDots && state.showHomeApps && homeLayout == HomeLayout.CLASSIC
        val fullRows = state.appsPerPage.coerceAtLeast(1).let { if (state.homeAppsColumns == 2 && it > 1) (it + 1) / 2 else it }
        val fullBlockPx = remember(fullRows, state.homeAppsColumns) { mutableIntStateOf(0) }
        HomeSections(
            layout = homeLayout,
            topOffset = topOffset,
            pagerHeight = { if (pagerRows.intValue == rowsOnPage) pagerHeight.intValue else 0 },
            rows = if (isPreview || !state.showHomeApps) 0 else rowsOnPage,
            minBlockPx = { fullBlockPx.intValue },
            columns = if (state.homeAppsColumns == 2) 2 else 1,
            onFit = callbacks.onAppsFit,
            fitKey = fitKey,
            dots = {
                if (dotsFixed) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp.scaled(screenScale))
                            .textShadow(),
                        contentAlignment = if (state.homeAlignment == 2) Alignment.CenterStart else Alignment.CenterEnd
                    ) { pageDots(Modifier, false) }
                }
            },
            appsGap = appsGap,
            widgetGap = appsGap - 12.dp.scaled(screenScale),
            widgetBottomPadding = widgetBottomPadding,
            appsYOffset = if (HomeLayout.appsOffsetAdjustable(homeLayout)) state.homeAppsYOffset.dp else 0.dp,
            header = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .textShadow()
                        .padding(horizontal = 32.dp.scaled(screenScale), vertical = 10.dp)
                        .onGloballyPositioned {
                            headerHeightDp = with(density) { it.size.height.toDp() }
                            onHeaderTopChanged(it.boundsInRoot().top)
                        }
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                    if (state.showTopWidget) {
                        HomeAndroidWidget(
                            widgetHeight = state.topWidgetHeight,
                            marginStart = 0,
                            marginEnd = 0,
                            hasWidget = state.topWidgetId != -1,
                            isEditMode = showEditMode,
                            onClick = callbacks.onTopWidgetClick,
                            onHeightChange = callbacks.onTopWidgetHeightChange,
                            onMarginStartChange = {},
                            onMarginEndChange = {},
                            top = true
                        )
                        Spacer(modifier = Modifier.height(16.dp.scaled(screenScale)))
                    }
                    val clock = clockState?.collectAsState()?.value
                    HomeHeader(
                        state = if (clock == null) state else remember(state, clock) { state.withClock(clock) },
                        onClockClick = callbacks.onClockClick,
                        onDateClick = callbacks.onDateClick,
                        onBatteryClick = callbacks.onBatteryClick,
                        onWeatherClick = callbacks.onWeatherClick,
                        onNextEventClick = callbacks.onNextEventClick,
                        onNotificationCountClick = callbacks.onNotificationCountClick,
                        onLongPress = callbacks.onWidgetLongPress,
                        modifier = Modifier,
                        isClockFocused = showDpadMode && focusZone == FocusZone.CLOCK,
                        isDateFocused = showDpadMode && focusZone == FocusZone.DATE,
                        selectedDateItem = selectedDateItem,
                        showTextIslands = state.textIslands,
                        showEditMode = showEditMode,
                        editOutline = if (showEditMode) EditOutline.Header else null
                    )
                    if (state.showMediaWidget && state.mediaInfo != null && state.bottomWidgetType != Constants.BottomWidgetType.Media.value && state.audioWidgetPosition == 1) {
                        Spacer(modifier = Modifier.height(appsGap))
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = when (state.dateAlignment) {
                                0 -> Alignment.CenterStart
                                2 -> Alignment.CenterEnd
                                else -> Alignment.Center
                            }
                        ) {
                            HomeMediaWidget(
                                state = state,
                                callbacks = callbacks,
                                selectedButtonIndex = if (showDpadMode && focusZone == FocusZone.MEDIA_WIDGET) selectedMediaButton else null,
                                showTextIslands = state.textIslands,
                                textIslandsInverted = state.textIslandsInverted,
                                textIslandsShape = state.textIslandsShape,
                                showEditMode = showEditMode,
                                widgetAlignment = state.dateAlignment,
                                modifier = Modifier.reportOutline(showEditMode, "media", outlineTargets)
                            )
                        }
                    }
                    }
                }
            },
            apps = {
                if (state.showHomeApps) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp.scaled(screenScale))
                            .textShadow()
                            .padding(vertical = HOME_SECTION_PADDING)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = when (state.homeAlignment) {
                                0 -> Alignment.Start
                                2 -> Alignment.End
                                else -> Alignment.CenterHorizontally
                            }
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .layout { measurable, constraints ->
                                        val min = fullBlockPx.intValue.coerceIn(constraints.minHeight, constraints.maxHeight)
                                        val placeable = measurable.measure(constraints.copy(minHeight = min))
                                        layout(placeable.width, placeable.height) { placeable.place(0, 0) }
                                    }
                            ) {
                                HomeAppsPager(
                                    state = state,
                                    callbacks = callbacks,
                                    selectedAppId = selectedAppId,
                                    showDpadMode = showDpadMode,
                                    dpadActivatedAppId = dpadActivatedAppId,
                                    onDpadActivatedHandled = onDpadActivatedHandled,
                                    outlineTargets = if (showEditMode) outlineTargets else null,
                                    editMode = showEditMode,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .onSizeChanged {
                                            pagerHeight.intValue = it.height
                                            pagerRows.intValue = rowsOnPage
                                            if (rowsOnPage == fullRows) fullBlockPx.intValue = it.height
                                        }
                                        .onGloballyPositioned { coordinates ->
                                            onHomeAppsBoundsChanged(coordinates.boundsInRoot())
                                        }
                                )
                                if (showPageDots && dotsBeside && !dotsFixed) {
                                    pageDots(Modifier.align(if (state.homeAlignment == 2) Alignment.CenterStart else Alignment.CenterEnd), false)
                                }
                            }
                            if (showPageDots && !dotsBeside) {
                                Spacer(modifier = Modifier.height(24.dp.scaled(screenScale)))
                                pageDots(Modifier, true)
                            }
                        }
                    }
                }
            },
            widget = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp.scaled(screenScale))
                        .onGloballyPositioned { onBottomWidgetHeightChanged(it.size.height) }
                        .textShadow(),
                    horizontalAlignment = alignment,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    if (state.showMediaWidget && state.mediaInfo != null && state.bottomWidgetType != Constants.BottomWidgetType.Media.value && state.audioWidgetPosition == 0) {
                        Spacer(modifier = Modifier.height(16.dp.scaled(screenScale)))
                        HomeMediaWidget(
                            state = state,
                            callbacks = callbacks,
                            selectedButtonIndex = if (showDpadMode && focusZone == FocusZone.MEDIA_WIDGET) selectedMediaButton else null,
                            showTextIslands = state.textIslands,
                            textIslandsInverted = state.textIslandsInverted,
                            textIslandsShape = state.textIslandsShape,
                            showEditMode = showEditMode,
                            widgetAlignment = state.quoteAlignment,
                            modifier = Modifier.reportOutline(showEditMode, "media", outlineTargets)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .reportOutline(showEditMode, "bottom", outlineTargets)
                            .longPressOverWidget(
                            enabled = !showEditMode &&
                                state.bottomWidgetType != Constants.BottomWidgetType.Events.value &&
                                state.bottomWidgetType != Constants.BottomWidgetType.Media.value,
                            onLongPress = callbacks.onWidgetLongPress
                        ),
                        horizontalAlignment = alignment
                    ) {
                        when (state.bottomWidgetType) {
                            Constants.BottomWidgetType.Quote.value -> {
                                if ((state.quoteText.isNotBlank()) || showEditMode) {
                                    Spacer(modifier = Modifier.height(12.dp.scaled(screenScale)))
                                    QuoteBlock(
                                        state = state,
                                        onClick = callbacks.onBottomWidgetClick,
                                        isFocused = showDpadMode && focusZone == FocusZone.QUOTE,
                                        showTextIslands = state.textIslands,
                                        showEditMode = showEditMode
                                    )
                                }
                            }
                            Constants.BottomWidgetType.Events.value -> {
                                Spacer(modifier = Modifier.height(12.dp.scaled(screenScale)))
                                val eventsIs24Hour = if (clockState == null) state.is24Hour else remember(clockState) {
                                    clockState.map { it.systemIs24Hour }.distinctUntilChanged()
                                }.collectAsState(initial = clockState.value.systemIs24Hour).value
                                EventsBlock(
                                    state = state,
                                    callbacks = callbacks,
                                    onBottomWidgetClick = callbacks.onBottomWidgetClick,
                                    isEditMode = showEditMode,
                                    isFocused = showDpadMode && focusZone == FocusZone.QUOTE,
                                    showTextIslands = state.textIslands,
                                    is24Hour = eventsIs24Hour
                                )
                            }
                            Constants.BottomWidgetType.AndroidWidget.value -> {
                                Spacer(modifier = Modifier.height(12.dp.scaled(screenScale)))
                                HomeAndroidWidget(
                                    widgetHeight = state.androidWidgetHeight,
                                    marginStart = state.androidWidgetMarginStart,
                                    marginEnd = state.androidWidgetMarginEnd,
                                    hasWidget = state.androidWidgetId != -1,
                                    isEditMode = showEditMode,
                                    onClick = callbacks.onBottomWidgetClick,
                                    onHeightChange = callbacks.onAndroidWidgetHeightChange,
                                    onMarginStartChange = callbacks.onAndroidWidgetMarginStartChange,
                                    onMarginEndChange = callbacks.onAndroidWidgetMarginEndChange
                                )
                            }
                            Constants.BottomWidgetType.Shortcuts.value -> {
                                Spacer(modifier = Modifier.height(12.dp.scaled(screenScale)))
                                ShortcutsBlock(
                                    state = state,
                                    onLeftClick = callbacks.onShortcutLeftClick,
                                    onRightClick = callbacks.onShortcutRightClick,
                                    onBottomWidgetClick = callbacks.onBottomWidgetClick,
                                    isEditMode = showEditMode,
                                    isFocused = showDpadMode && focusZone == FocusZone.QUOTE,
                                    selectedIndex = selectedShortcutButton,
                                    showTextIslands = state.textIslands
                                )
                            }
                            Constants.BottomWidgetType.TotalUsage.value -> {
                                Spacer(modifier = Modifier.height(12.dp.scaled(screenScale)))
                                TotalUsageBlock(
                                    state = state,
                                    onClick = callbacks.onBottomWidgetClick,
                                    isFocused = showDpadMode && focusZone == FocusZone.QUOTE,
                                    showTextIslands = state.textIslands,
                                    showEditMode = showEditMode
                                )
                            }
                            Constants.BottomWidgetType.PageDots.value -> {
                                if (state.totalPages > 1 || showEditMode) {
                                    Spacer(modifier = Modifier.height(12.dp.scaled(screenScale)))
                                    PageDotsBlock(
                                        state = state,
                                        onClick = callbacks.onBottomWidgetClick,
                                        isEditMode = showEditMode,
                                        showTextIslands = state.textIslands
                                    )
                                }
                            }
                            Constants.BottomWidgetType.Media.value -> {
                                Spacer(modifier = Modifier.height(12.dp.scaled(screenScale)))
                                HomeMediaWidget(
                                    state = state,
                                    callbacks = callbacks,
                                    selectedButtonIndex = if (showDpadMode && focusZone == FocusZone.MEDIA_WIDGET) selectedMediaButton else null,
                                    showTextIslands = state.textIslands,
                                    textIslandsInverted = state.textIslandsInverted,
                                    textIslandsShape = state.textIslandsShape,
                                    showEditMode = showEditMode,
                                    alwaysOn = true,
                                    widgetAlignment = state.quoteAlignment
                                )
                            }
                            Constants.BottomWidgetType.Disabled.value -> {}
                            else -> {
                                if ((state.quoteText.isNotBlank()) || showEditMode) {
                                    Spacer(modifier = Modifier.height(12.dp.scaled(screenScale)))
                                    QuoteBlock(
                                        state = state,
                                        onClick = callbacks.onBottomWidgetClick,
                                        isFocused = showDpadMode && focusZone == FocusZone.QUOTE,
                                        showTextIslands = state.textIslands,
                                        showEditMode = showEditMode
                                    )
                                }
                            }
                        }
                    }
                }
        
            }
        )

        // Edit mode: drag cue handles + overlay
        if (showEditMode) {
            // Top cue — drag to adjust top widget margin
            if (HomeLayout.headerFixedTop(homeLayout)) {
                DragCueHandle(
                    currentValueDp = state.topWidgetMargin,
                    minValueDp = 0,
                    maxValueDp = Constants.MAX_TOP_WIDGET_MARGIN,
                    onValueChanged = callbacks.onTopMarginDrag,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = topOffset + headerHeightDp)
                )
            }

            if (HomeLayout.appsOffsetAdjustable(homeLayout)) {
                DragCueHandle(
                    currentValueDp = state.homeAppsYOffset,
                    minValueDp = Constants.MIN_HOME_APPS_Y_OFFSET,
                    maxValueDp = state.maxHomeAppsYOffset,
                    onValueChanged = callbacks.onAppsYOffsetDrag,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = state.homeAppsYOffset.dp)
                )
            }

            if (!HomeLayout.widgetFollowsApps(homeLayout)) {
                val bottomWidgetHeightDp = with(density) { state.bottomWidgetHeightPx.toDp() }
                DragCueHandle(
                    currentValueDp = state.bottomWidgetMargin,
                    minValueDp = 0,
                    maxValueDp = Constants.MAX_BOTTOM_WIDGET_MARGIN,
                    onValueChanged = callbacks.onBottomMarginDrag,
                    invertDirection = true,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = maxOf(state.bottomWidgetMargin.dp, navBarPadding))
                        .offset(y = -bottomWidgetHeightDp)
                )
            }

            EditModeOverlay()

            Column(
                modifier = Modifier
                    .align(if (state.homeAlignment == 2) Alignment.BottomStart else Alignment.BottomEnd)
                    .padding(horizontal = 32.dp.scaled(screenScale))
                    .padding(bottom = navBarPadding + 32.dp.scaled(screenScale)),
                verticalArrangement = Arrangement.spacedBy(12.dp.scaled(screenScale))
            ) {
                HomeVisibilityButton(
                    shape = state.textIslandsShape,
                    onClick = callbacks.onEditFunctionsClick,
                    icon = Icons.Rounded.Tune,
                    contentDescription = stringResource(R.string.edit_functions)
                )
                HomeVisibilityButton(
                    shape = state.textIslandsShape,
                    onClick = callbacks.onHomeVisibilityClick
                )
                HomeVisibilityButton(
                    shape = state.textIslandsShape,
                    onClick = callbacks.onEditModeInfoClick,
                    icon = Icons.Rounded.Info,
                    contentDescription = stringResource(R.string.edit_mode_help)
                )
            }
        }
    }
}
internal fun Modifier.clickableNoRipple(onClick: () -> Unit): Modifier =
    this.clickable(interactionSource = null, indication = null) {
        GestureHelper.notifyElementClicked()
        onClick()
    }
internal fun Modifier.clickableNoRippleGestureAware(onClick: () -> Unit): Modifier {
    return this.then(
        Modifier.pointerInput(Unit) {
            val clickThreshold = 10.dp.toPx() // Maximum movement to consider it a click
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                var maxMovement = 0f
                var isClick = true
                
                // Track movement through the gesture
                do {
                    val event = awaitPointerEvent()
                    event.changes.forEach { change ->
                        if (change.id == down.id) {
                            val movement = abs(change.position.x - down.position.x) + abs(change.position.y - down.position.y)
                            maxMovement = maxOf(maxMovement, movement)
                            if (movement > clickThreshold) {
                                isClick = false
                            }
                        }
                    }
                } while (event.changes.any { it.pressed })
                
                if (isClick && maxMovement <= clickThreshold) {
                    onClick()
                }
            }
        }
    )
}
@Composable
internal fun HomeScreenPreview(preset: ThemePreset, isDark: Boolean) {
    val bgColorInt = if (isDark) preset.darkBackgroundColor else preset.lightBackgroundColor
    val textColorInt = if (isDark) preset.darkTextColor else preset.lightTextColor
    val bgColor = Color(bgColorInt)
    val textColor = Color(textColorInt)
    val context = LocalContext.current
    val presetTypeface = remember(preset.font) { preset.font.getFont(context) }
    val fakeState = remember(preset, isDark, presetTypeface) {
        val pm = context.packageManager
        val launchIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val pagesNum = preset.homePagesNum
        val appsPerPage = if (preset.homeAppsNum <= 0 || pagesNum <= 0) {
            0
        } else {
            kotlin.math.ceil(preset.homeAppsNum.toDouble() / pagesNum).toInt().coerceAtLeast(1)
        }
        val previewLabels = listOf("Phone", "Messages", "Camera", "Gallery", "Contacts", "Spotify", "Podcasts", "Calendar", "Clock", "Maps", "Notes", "Music", "Weather", "Settings")
        val resolved = try {
            pm.queryIntentActivities(launchIntent, PackageManager.GET_META_DATA)
                .filter { it.activityInfo.packageName != context.packageName }
                .take(appsPerPage)
        } catch (_: Exception) {
            emptyList()
        }
        val fakeApps = resolved.mapIndexed { i, ri ->
            HomeAppUiState(
                id = i,
                label = previewLabels.getOrElse(i) { "App" },
                font = presetTypeface,
                activityPackage = ri.activityInfo.packageName,
                activityClass = ri.activityInfo.name,
                user = android.os.Process.myUserHandle(),
            )
        }.ifEmpty {
            previewLabels.take(appsPerPage).mapIndexed { i, label ->
                HomeAppUiState(id = i, label = label, font = presetTypeface, activityPackage = "com.android.phone")
            }
        }.take(appsPerPage)
        val isEvents = preset.bottomWidgetType == "events"
        val fakeEventList = if (isEvents) {
            listOf(
                com.github.gezimos.inkos.helper.time.CalendarEventsHelper.CalendarEvent(
                    eventId = 1L, title = "Team Standup", location = null,
                    beginTime = 1704362400000L, endTime = 1704366000000L,
                ),
                com.github.gezimos.inkos.helper.time.CalendarEventsHelper.CalendarEvent(
                    eventId = 2L, title = "Lunch", location = null,
                    beginTime = 1704376800000L, endTime = 1704380400000L,
                ),
            )
        } else emptyList()
        HomeUiRenderState(
            homeApps = fakeApps,
            clockText = if (preset.showSeconds && com.github.gezimos.inkos.data.ClockStyles.supportsSeconds(preset.clockStyle)) "10:24:36" else "10:24",
            dateText = "Mon, Mar 3",
            amPmText = "AM",
            is24Hour = true,
            isCharging = false,
            showClock = preset.showClock,
            showDate = preset.showDate,
            showBattery = preset.showDateBatteryCombo,
            batteryText = "75%",
            showNotificationCount = preset.showNotificationCount,
            notificationCount = if (preset.showNotificationCount) 3 else 0,
            audioWidgetStyle = preset.audioWidgetStyle ?: 0,
            quoteText = preset.quoteTextRes?.let { context.getString(it) } ?: "stay inspired",
            backgroundColor = bgColorInt,
            backgroundOpacity = preset.backgroundOpacityFor(isDark) ?: 255,
            textColor = textColorInt,
            appsPerPage = appsPerPage,
            totalPages = pagesNum,
            currentPage = 0,
            notifications = emptyMap(),
            mediaInfo = if (preset.bottomWidgetType == Constants.BottomWidgetType.Media.value) {
                com.github.gezimos.inkos.helper.widget.AudioWidgetHelper.MediaPlayerInfo(
                    packageName = "",
                    isPlaying = false,
                    title = "Morning Walk",
                    artist = "Quiet Hours",
                    controller = null
                )
            } else null,
            showMediaWidget = false,
            showMediaIndicator = false,
            showMediaName = false,
            clockFont = preset.font,
            fontWeights = mapOf("clock" to preset.clockWeight),
            quoteFont = preset.font,
            clockSize = preset.clockSize,
            clockStyle = preset.clockStyle,
            dateRowTwoLines = preset.dateRowTwoLines,
            quoteSize = preset.quoteSize ?: (context.resources.getDimensionPixelSize(R.dimen.default_quote_size) / context.resources.displayMetrics.scaledDensity).toInt(),
            dateFont = preset.font,
            dateSize = preset.dateSize ?: (context.resources.getDimensionPixelSize(R.dimen.default_date_size) / context.resources.displayMetrics.scaledDensity).toInt(),
            homeAlignment = preset.homeAlignment,
            clockAlignment = preset.clockAlignment,
            dateAlignment = preset.dateAlignment ?: preset.clockAlignment,
            quoteAlignment = preset.homeAlignment,
            homeLayout = preset.homeLayout,
            homeAppsColumns = preset.homeAppsColumns,
            homeAppsYOffset = preset.homeAppsYOffset,
            bottomWidgetMargin = preset.bottomWidgetMargin ?: 32,
            topWidgetMargin = preset.topWidgetMargin ?: 32,
            pageIndicatorVisible = true,
            pageIndicatorDotSize = 12f,
            appPadding = preset.appGap,
            appTextSize = preset.appSize.toFloat(),
            showAmPm = false,
            showSecondClock = preset.showSecondClock,
            secondClockText = if (preset.showSecondClock) "02:24" else "",
            secondAmPmText = if (preset.showSecondClock) "AM" else "",
            allCapsApps = preset.allCapsApps,
            smallCapsApps = preset.smallCapsApps,
            showNotificationBadge = false,
            showNotificationText = false,
            showNotificationSenderName = false,
            showNotificationGroupName = false,
            showNotificationMessage = false,
            homeAppCharLimit = 20,
            notificationTextSize = 12,
            notificationFont = preset.font,
            textIslands = preset.textIslands,
            textIslandsInverted = false,
            textIslandsShape = preset.textIslandsShape,
            showIcons = preset.showIcons,
            iconSourceMode = preset.iconMode,
            iconShape = preset.iconShape,
            selectedIconPackPackage = "",
            iconCodes = if (preset.iconMode == 0 && preset.showIcons)
                IconUtility.generateIconCodes(fakeApps.map { it.label })
            else emptyMap(),
            clockCustomFontPath = null,
            dateCustomFontPath = null,
            quoteCustomFontPath = null,
            notificationCustomFontPath = null,
            extendHomeAppsArea = false,
            bottomWidgetType = preset.bottomWidgetType,
            shortcutHideOutline = preset.shortcutHideOutline,
            eventsList = fakeEventList,
            eventsIndex = 0,
            hasCalendarPermission = isEvents,
        )
    }
    val fakeCallbacks = remember {
        HomeUiCallbacks(
            onAppClick = {},
            onAppLongClick = {},
            onClockClick = {},
            onDateClick = {},
            onBatteryClick = {},
            onNotificationCountClick = {},
            onBottomWidgetClick = {},
            onMediaAction = {},
        )
    }
    @Suppress("UnusedBoxWithConstraintsScope")
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        // Wallpaper background if preset has one
        if (preset.wallpaperResourceId != null) {
            val fgR = textColor.red; val fgG = textColor.green; val fgB = textColor.blue
            val bgR = bgColor.red; val bgG = bgColor.green; val bgB = bgColor.blue
            val colorMatrix = androidx.compose.ui.graphics.ColorMatrix(floatArrayOf(
                (bgR - fgR) * 0.299f, (bgR - fgR) * 0.587f, (bgR - fgR) * 0.114f, 0f, fgR * 255f,
                (bgG - fgG) * 0.299f, (bgG - fgG) * 0.587f, (bgG - fgG) * 0.114f, 0f, fgG * 255f,
                (bgB - fgB) * 0.299f, (bgB - fgB) * 0.587f, (bgB - fgB) * 0.114f, 0f, fgB * 255f,
                0f, 0f, 0f, 1f, 0f
            ))
            if (preset.wallpaperResourceId > 0) {
                // Drawable resource wallpaper
                Image(
                    painter = painterResource(preset.wallpaperResourceId),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    colorFilter = ColorFilter.colorMatrix(colorMatrix)
                )
            } else {
                val generatedBitmap = remember(preset.wallpaperResourceId, bgColorInt, textColorInt, presetTypeface) {
                    try {
                        val wu = com.github.gezimos.inkos.helper.wallpaper.WallpaperUtility(context)
                        if (com.github.gezimos.inkos.helper.wallpaper.WallpaperUtility.isMesh(preset.wallpaperResourceId)) {
                            wu.loadGeneratedWallpaper(preset.wallpaperResourceId, bgColorInt, textColorInt, presetTypeface, preset.meshSeed, wu.screenWidth / 3, wu.screenHeight / 3)
                        } else {
                            wu.loadGeneratedWallpaper(preset.wallpaperResourceId, bgColorInt, textColorInt, presetTypeface)
                        }
                    } catch (_: Exception) { null }
                }
                if (generatedBitmap != null) {
                    Image(
                        bitmap = generatedBitmap.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }
        val widthScale = maxWidth.value / 360f
        val heightScale = maxHeight.value / 640f
        val scale = minOf(widthScale, heightScale).coerceAtMost(1f)
        val origDensity = LocalDensity.current
        CompositionLocalProvider(
            LocalDensity provides Density(
                density = origDensity.density * scale,
                fontScale = origDensity.fontScale,
            ),
            LocalAppColors provides AppColors(text = textColor, background = bgColor),
        ) {
            HomeUI(state = fakeState, callbacks = fakeCallbacks, isPreview = true)
        }
    }
}
@Composable
fun QuickMenuSheet(
    slotTitle: String? = null,
    slotIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onSlotAction: (() -> Unit)? = null,
    onInkOSSettings: () -> Unit,
    onEditMode: () -> Unit,
    onEditFavorites: () -> Unit,
    onLookFeel: () -> Unit,
    onHelp: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val slotShape = remember { com.github.gezimos.inkos.helper.ui.ShapeHelper.getRoundedCornerShape(Prefs(context).textIslandsShape, pillRadius = 50.dp, roundedRadius = 8.dp) }

    SheetTitle(stringResource(R.string.quick_menu))

    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
        if (slotTitle != null && onSlotAction != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, Theme.colors.text, slotShape)
                    .padding(horizontal = 12.dp)
            ) {
                SettingsComposable.SettingsHomeItem(
                    title = slotTitle,
                    imageVector = slotIcon,
                    horizontalPadding = 0.dp,
                    verticalPadding = 8.dp,
                    focusVerticalPadding = 16.dp,
                    onClick = {
                        onDismiss()
                        onSlotAction()
                    }
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
        // inkOS Settings
        SettingsComposable.SettingsHomeItem(
            title = stringResource(R.string.inkos_settings),
            iconRes = R.drawable.ic_foreground,
            iconPadding = 2.dp,
            horizontalPadding = 0.dp,
            verticalPadding = 8.dp,
            focusVerticalPadding = 16.dp,
            onClick = {
                onInkOSSettings()
                onDismiss()
            }
        )

        // Edit Mode
        SettingsComposable.SettingsHomeItem(
            title = if (EditModeHelper.isEditMode()) stringResource(R.string.exit_edit_mode) else stringResource(R.string.edit_mode),
            imageVector = Icons.Rounded.FormatSize,
            horizontalPadding = 0.dp,
            verticalPadding = 8.dp,
            focusVerticalPadding = 16.dp,
            onClick = {
                onEditMode()
                onDismiss()
            }
        )

        // Edit Favorites
        SettingsComposable.SettingsHomeItem(
            title = stringResource(R.string.edit_favorites),
            imageVector = Icons.Rounded.Star,
            horizontalPadding = 0.dp,
            verticalPadding = 8.dp,
            focusVerticalPadding = 16.dp,
            onClick = {
                onEditFavorites()
                onDismiss()
            }
        )

        // Look & Feel
        SettingsComposable.SettingsHomeItem(
            title = stringResource(R.string.look_feel_settings_title),
            imageVector = Icons.Rounded.Palette,
            horizontalPadding = 0.dp,
            verticalPadding = 8.dp,
            focusVerticalPadding = 16.dp,
            onClick = {
                onLookFeel()
                onDismiss()
            }
        )

        SettingsComposable.SettingsHomeItem(
            title = stringResource(R.string.help),
            imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
            horizontalPadding = 0.dp,
            verticalPadding = 8.dp,
            focusVerticalPadding = 16.dp,
            onClick = {
                onDismiss()
                onHelp()
            }
        )
    }
}

private val HOME_SECTION_PADDING = 10.dp

@Composable
private fun HomeSections(
    layout: Int,
    topOffset: Dp,
    pagerHeight: () -> Int,
    rows: Int,
    minBlockPx: () -> Int,
    columns: Int,
    onFit: (Int) -> Unit,
    fitKey: Any,
    dots: @Composable () -> Unit,
    appsGap: Dp,
    widgetGap: Dp,
    widgetBottomPadding: Dp,
    appsYOffset: Dp,
    header: @Composable () -> Unit,
    apps: @Composable () -> Unit,
    widget: @Composable () -> Unit
) {
    val fitMemo = remember(fitKey) { floatArrayOf(-1f, 0f) }
    Layout(
        contents = listOf(header, apps, widget, dots),
        modifier = Modifier.fillMaxSize()
    ) { (headerMeasurables, appsMeasurables, widgetMeasurables, dotsMeasurables), constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val headerPlaceables = headerMeasurables.map { it.measure(loose) }
        val appsPlaceables = appsMeasurables.map { it.measure(loose) }
        val widgetPlaceables = widgetMeasurables.map { it.measure(loose) }
        val dotsPlaceables = dotsMeasurables.map { it.measure(loose) }
        val height = constraints.maxHeight
        val pad = HOME_SECTION_PADDING.toPx()
        val gap = appsGap.toPx()
        val bottom = widgetBottomPadding.toPx()
        val headerHeight = ((headerPlaceables.maxOfOrNull { it.height } ?: 0) - 2 * pad).coerceAtLeast(0f)
        val appsHeight = ((appsPlaceables.maxOfOrNull { it.height } ?: 0) - 2 * pad).coerceAtLeast(0f)
        val widgetHeight = (widgetPlaceables.maxOfOrNull { it.height } ?: 0).toFloat()
        val positions = HomeLayout.positions(
            layout = layout,
            homeHeight = height.toFloat(),
            topOffset = topOffset.toPx(),
            headerHeight = headerHeight,
            appsHeight = appsHeight,
            appsGap = gap,
            widgetHeight = widgetHeight,
            widgetGap = widgetGap.toPx(),
            widgetBottomPadding = bottom
        )
        val widgetTop = positions.widgetTop ?: (height - bottom - widgetHeight)
        val rowsPx = pagerHeight()
        if (rows > 0 && rowsPx > 0) {
            val after = if (HomeLayout.widgetFollowsApps(layout)) widgetGap.toPx() else gap
            val space = height - topOffset.toPx() - bottom - headerHeight - widgetHeight - gap - after
            val fitRows = ((space - (appsHeight - maxOf(rowsPx, minBlockPx()))) / (rowsPx.toFloat() / rows)).toInt().coerceAtLeast(1)
            val fresh = kotlin.math.abs(space - fitMemo[0]) > 1f
            val fit = if (fresh) fitRows else minOf(fitRows, fitMemo[1].toInt())
            if (fresh || fit != fitMemo[1].toInt()) {
                fitMemo[0] = space
                fitMemo[1] = fit.toFloat()
                onFit(fit * columns)
            }
        }
        val appsTop = when {
            HomeLayout.appsAnchorTop(layout) -> positions.headerTop + headerHeight + gap
            HomeLayout.appsAnchorBottom(layout) -> height - bottom - widgetHeight - gap - appsHeight
            else -> ((height - appsHeight) / 2f + appsYOffset.toPx())
                .coerceAtMost(widgetTop - gap - appsHeight)
                .coerceAtLeast(positions.headerTop + headerHeight + gap)
        }
        layout(constraints.maxWidth, height) {
            headerPlaceables.forEach { it.place(0, (positions.headerTop - pad).roundToInt()) }
            appsPlaceables.forEach { it.place(0, (appsTop - pad).roundToInt()) }
            widgetPlaceables.forEach { it.place(0, widgetTop.roundToInt()) }
            dotsPlaceables.forEach { it.place(0, (height - it.height) / 2) }
        }
    }
}
