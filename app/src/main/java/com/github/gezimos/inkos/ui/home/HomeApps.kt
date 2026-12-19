package com.github.gezimos.inkos.ui.home

import com.github.gezimos.inkos.ui.common.AppIconBox
import com.github.gezimos.inkos.ui.common.cachedTintFilter
import com.github.gezimos.inkos.ui.common.horizontal
import com.github.gezimos.inkos.ui.common.rememberAppIconBitmap
import com.github.gezimos.inkos.ui.common.themedFolderTileFilter

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import com.github.gezimos.inkos.style.scaled
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.gezimos.inkos.R
import com.github.gezimos.inkos.data.Constants
import com.github.gezimos.inkos.data.HomeAppUiState
import com.github.gezimos.inkos.data.Prefs
import com.github.gezimos.inkos.helper.icon.IconShape
import com.github.gezimos.inkos.helper.icon.IconShapeUtility
import com.github.gezimos.inkos.helper.icon.IconUtility
import com.github.gezimos.inkos.helper.ui.HighlightHelper
import com.github.gezimos.inkos.helper.ui.ShapeHelper
import com.github.gezimos.inkos.helper.ui.drawHighlight
import com.github.gezimos.inkos.style.Theme
import com.github.gezimos.inkos.style.rememberScreenScale
import androidx.compose.ui.unit.Dp

@Composable
fun PageIndicator(
    currentPage: Int,
    totalPages: Int,
    color: Color,
    modifier: Modifier = Modifier,
    showTextIslands: Boolean = false,
    textIslandsInverted: Boolean = false,
    textIslandsShape: Int = 0,
    dotSize: Dp = 12.dp,
    dotSpacing: Dp = 10.dp,
    borderWidth: Dp = 2.dp,
    horizontal: Boolean = false,
    reversed: Boolean = false
) {
    val density = LocalDensity.current
    val islandPaddingPx = with(density) { 2.dp.toPx() }
    
    // Determine colors based on invert setting
    val islandBackgroundColor = if (textIslandsInverted) Theme.colors.background else Theme.colors.text
    val islandTextColor = if (textIslandsInverted) Theme.colors.text else Theme.colors.background
    
    val dotColor = if (showTextIslands) islandTextColor else color
    val borderColor = if (showTextIslands) islandTextColor else color
    val inactiveBackgroundColor = if (showTextIslands) islandBackgroundColor else Theme.colors.background
    
    Box(
        modifier = modifier
            .drawBehind {
                if (showTextIslands) {
                    val highlightWidth = size.width + (islandPaddingPx * 2)
                    val highlightHeight = size.height + (islandPaddingPx * 2)
                    val corner = ShapeHelper.getCornerRadius(
                        textIslandsShape = textIslandsShape,
                        height = highlightHeight,
                        density = density
                    )
                    drawRoundRect(
                        color = islandBackgroundColor,
                        topLeft = Offset(-islandPaddingPx, -islandPaddingPx),
                        size = Size(highlightWidth.coerceAtLeast(0f), highlightHeight.coerceAtLeast(0f)),
                        cornerRadius = corner
                    )
                }
            }
    ) {
        val dots: @Composable () -> Unit = {
            val dotShape = remember(textIslandsShape) {
                when (textIslandsShape) {
                    0 -> CircleShape // Pill (fully rounded)
                    else -> ShapeHelper.getRoundedCornerShape(
                        textIslandsShape = textIslandsShape,
                        roundedRadius = 4.dp // Matching inner bar
                    )
                }
            }

            (if (reversed) (totalPages - 1 downTo 0) else (0 until totalPages)).forEach { index ->
                val selected = index == currentPage
                if (selected) {
                    Box(
                        modifier = Modifier
                            .size(dotSize)
                            .background(color = dotColor, shape = dotShape)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(dotSize)
                            .background(color = inactiveBackgroundColor, shape = dotShape)
                            .border(width = borderWidth, color = borderColor, shape = dotShape)
                    )
                }
            }
        }
        val padding = Modifier.padding(all = if (showTextIslands) 2.dp else 0.dp)
        if (horizontal) {
            Row(modifier = padding, horizontalArrangement = Arrangement.spacedBy(dotSpacing), verticalAlignment = Alignment.CenterVertically) { dots() }
        } else {
            Column(modifier = padding, verticalArrangement = Arrangement.spacedBy(dotSpacing), horizontalAlignment = Alignment.CenterHorizontally) { dots() }
        }
    }
}


@Composable
internal fun HomeAppsPager(
    modifier: Modifier = Modifier,
    state: HomeUiRenderState,
    callbacks: HomeUiCallbacks,
    selectedAppId: Int? = null,
    showDpadMode: Boolean = false,
    dpadActivatedAppId: Int? = null,
    onDpadActivatedHandled: (Int) -> Unit = {},
    outlineTargets: MutableMap<Any, androidx.compose.ui.geometry.Rect>? = null,
    editMode: Boolean = false
) {
    val screenScale = rememberScreenScale()
    val scaledAppTextSize = state.appTextSize * screenScale
    val appsPerPage = state.appsPerPage.coerceAtLeast(1)
    val chunks = remember(state.homeApps, appsPerPage) {
        state.homeApps.chunked(appsPerPage)
    }
    val pageIndex = state.currentPage.coerceIn(0, maxOf(chunks.size - 1, 0))
    val appsOnPage = chunks.getOrNull(pageIndex) ?: emptyList()
    val textAlign = when (state.homeAlignment) {
        0 -> android.view.Gravity.START
        2 -> android.view.Gravity.END
        else -> android.view.Gravity.CENTER
    }

    val horizontalAlignment = when (state.homeAlignment) {
        0 -> Alignment.Start
        2 -> Alignment.End
        else -> Alignment.CenterHorizontally
    }
    
    val iconCodes = state.iconCodes
    
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val pagerContext = LocalContext.current
    val pagerPrefs = remember(pagerContext) { com.github.gezimos.inkos.data.Prefs(pagerContext) }
    val pagerAppsFont = remember(pagerPrefs.appsFont) { pagerPrefs.appsFont }
    val pagerAppsCustomFontPath = remember(pagerPrefs) {
        try { pagerPrefs.getCustomFontPathForContext("apps") } catch (_: Exception) { null }
    }
    val pagerAppsWeight = state.fontWeights["apps"]
    val pagerAppsTypeface = remember(pagerAppsFont, pagerAppsCustomFontPath, pagerAppsWeight) {
        try { pagerAppsFont.getFont(pagerContext, pagerAppsCustomFontPath, pagerAppsWeight) } catch (_: Exception) { null }
    }
    val pagerAppsFontFamily = remember(pagerAppsTypeface) {
        if (pagerAppsTypeface != null) FontFamily(pagerAppsTypeface) else FontFamily.Default
    }
    val appNameHeight = remember(state.appTextSize, screenScale, pagerAppsFontFamily, textMeasurer) {
        try {
            val measuredHeight = textMeasurer.measure(
                text = AnnotatedString("Ag"),
                style = TextStyle(fontSize = scaledAppTextSize.sp, fontFamily = pagerAppsFontFamily)
            ).size.height
            with(density) { measuredHeight.toDp() }
        } catch (_: Exception) {
            state.appTextSize.dp
        }
    }
    
    val badgeConfig = remember(
        state.showNotificationBadge,
        state.allCapsApps,
        state.smallCapsApps,
        state.showMediaIndicator,
        state.showMediaName,
        state.showNotificationText,
        state.showNotificationSenderName,
        state.showNotificationGroupName,
        state.showNotificationMessage,
        state.homeAppCharLimit
    ) {
        NotificationBadgeConfig(
            showBadge = state.showNotificationBadge,
            allCapsApps = state.allCapsApps,
            smallCapsApps = state.smallCapsApps,
            showMediaIndicator = state.showMediaIndicator,
            showMediaName = state.showMediaName,
            showNotificationText = state.showNotificationText,
            showNotificationSenderName = state.showNotificationSenderName,
            showNotificationGroupName = state.showNotificationGroupName,
            showNotificationMessage = state.showNotificationMessage,
            homeAppCharLimit = state.homeAppCharLimit
        )
    }
    
    val context = LocalContext.current
    val notificationTypeface = remember(state.notificationFont, state.notificationCustomFontPath, state.fontWeights["notification"]) {
        state.notificationFont.getFont(context, state.notificationCustomFontPath, state.fontWeights["notification"])
    }
    val notificationFontFamily = remember(notificationTypeface) {
        notificationTypeface?.let { FontFamily(it) } ?: FontFamily.Default
    }
    
    val highlightColor = Theme.colors.text
    val islandBackgroundColor = if (state.textIslandsInverted) Theme.colors.background else Theme.colors.text
    val islandTextColor = if (state.textIslandsInverted) Theme.colors.text else Theme.colors.background
    val focusBackgroundColor = if (state.textIslands) {
        if (state.textIslandsInverted) Theme.colors.text else Theme.colors.background
    } else highlightColor
    val focusTextColor = if (state.textIslands) {
        if (state.textIslandsInverted) Theme.colors.background else Theme.colors.text
    } else Theme.colors.background

    val editTapModifier = if (editMode && appsOnPage.isNotEmpty()) {
        Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
            callbacks.onAppClick(appsOnPage.first())
        }
    } else Modifier

    val appButton: @Composable (HomeAppUiState, Int, Boolean, Float) -> Unit = { app, gravity, measuring, textSize ->
        val rowHeight = if (textSize == state.appTextSize || state.appTextSize <= 0f) appNameHeight else remember(textSize, screenScale, pagerAppsFontFamily, textMeasurer) {
            try {
                val measured = textMeasurer.measure(
                    text = AnnotatedString("Ag"),
                    style = TextStyle(fontSize = (textSize * screenScale).sp, fontFamily = pagerAppsFontFamily)
                ).size.height
                with(density) { measured.toDp() }
            } catch (_: Exception) {
                appNameHeight * (textSize / state.appTextSize)
            }
        }
        Box(modifier = Modifier.reportOutline(!measuring, app.id, outlineTargets)) {
            HomeAppButton(
                app = app,
                state = if (textSize == state.appTextSize) state else remember(state, textSize) { state.copy(appTextSize = textSize) },
                gravity = gravity,
                isSelected = measuring || (selectedAppId != null && app.id == selectedAppId),
                showDpadMode = measuring || showDpadMode,
                dpadActivatedAppId = if (measuring) null else dpadActivatedAppId,
                ignoreNotifications = measuring,
                onDpadActivatedHandled = onDpadActivatedHandled,
                onClick = { callbacks.onAppClick(app) },
                onLongClick = { callbacks.onAppLongClick(app) },
                showTextIslands = state.textIslands,
                iconCodes = iconCodes,
                appNameHeight = rowHeight,
                badgeConfig = badgeConfig,
                notificationFontFamily = notificationFontFamily,
                highlightColor = highlightColor,
                islandBackgroundColor = islandBackgroundColor,
                islandTextColor = islandTextColor,
                focusBackgroundColor = focusBackgroundColor,
                focusTextColor = focusTextColor
            )
        }
    }
    if (state.homeAppsColumns == 2 && appsOnPage.size > 1) {
        val rightAligned = state.homeAlignment == 2
        val half = dualColumnSplit(appsOnPage.size, rightAligned)
        val gapDp = state.homeAppsColumnGap.dp.scaled(screenScale)
        val centered = state.homeAlignment == 1
        val columnGravity = if (centered) android.view.Gravity.START else textAlign
        val columnAlignment = if (centered) Alignment.Start else horizontalAlignment
        val (allLeft, allRight) = remember(chunks, rightAligned) {
            val dualPages = chunks.filter { it.size > 1 }
            dualPages.flatMap { it.take(dualColumnSplit(it.size, rightAligned)) } to
                dualPages.flatMap { it.drop(dualColumnSplit(it.size, rightAligned)) }
        }
        androidx.compose.ui.layout.SubcomposeLayout(
            modifier = modifier
                .fillMaxWidth()
                .graphicsLayer(clip = false)
        ) { constraints ->
            val gap = gapDp.roundToPx()
            fun widthsAt(size: Float): Pair<Int, Int> {
                val lw = subcompose("measureLeft$size") {
                    Column { allLeft.forEach { appButton(it, columnGravity, true, size) } }
                }.maxOfOrNull { it.maxIntrinsicWidth(constraints.maxHeight) } ?: 0
                val rw = subcompose("measureRight$size") {
                    Column { allRight.forEach { appButton(it, columnGravity, true, size) } }
                }.maxOfOrNull { it.maxIntrinsicWidth(constraints.maxHeight) } ?: 0
                return lw to rw
            }
            var fitSize = state.appTextSize
            var (l, r) = widthsAt(fitSize)
            val avail = if (constraints.hasBoundedWidth) (constraints.maxWidth - gap).coerceAtLeast(0) else l + r
            var attempts = 0
            while (l + r > avail && fitSize > MIN_DUAL_COLUMN_TEXT && attempts < 6) {
                val scaled = kotlin.math.floor(fitSize * avail / (l + r)).toFloat()
                fitSize = minOf(scaled, fitSize - 1f).coerceAtLeast(MIN_DUAL_COLUMN_TEXT)
                val next = widthsAt(fitSize)
                l = next.first
                r = next.second
                attempts++
            }
            val (leftCol, rightCol) = dualColumnWidths(l, r, avail)
            val hit = if (editMode) subcompose("editHit") { Box(modifier = editTapModifier) } else emptyList()
            val columns = subcompose("columns") {
                listOf(appsOnPage.take(half), appsOnPage.drop(half)).forEach { columnApps ->
                    Column(
                        modifier = Modifier.graphicsLayer(clip = false),
                        verticalArrangement = Arrangement.Top,
                        horizontalAlignment = columnAlignment
                    ) {
                        columnApps.forEach { appButton(it, columnGravity, false, fitSize) }
                    }
                }
            }
            val loose = constraints.copy(minWidth = 0, minHeight = 0)
            val left = columns[0].measure(loose.copy(minWidth = leftCol, maxWidth = leftCol))
            val right = columns[1].measure(loose.copy(minWidth = rightCol, maxWidth = rightCol))
            val width = constraints.constrainWidth(avail + gap)
            val free = (width - leftCol - gap - rightCol).coerceAtLeast(0)
            val startX = when (state.homeAlignment) {
                1 -> free / 2
                2 -> free
                else -> 0
            }
            val height = constraints.constrainHeight(maxOf(left.height, right.height))
            val hitPlaceable = hit.firstOrNull()?.measure(androidx.compose.ui.unit.Constraints.fixed(leftCol + gap + rightCol, height))
            layout(width, height) {
                hitPlaceable?.placeRelative(startX, 0)
                left.placeRelative(startX, 0)
                right.placeRelative(startX + leftCol + gap, 0)
            }
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .graphicsLayer(clip = false),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = horizontalAlignment
        ) {
            Column(
                modifier = if (editMode) Modifier.width(IntrinsicSize.Max).then(editTapModifier) else Modifier,
                horizontalAlignment = horizontalAlignment
            ) {
                appsOnPage.forEach { appButton(it, textAlign, false, state.appTextSize) }
            }
        }
    }
}

private const val MIN_DUAL_COLUMN_TEXT = 16f

internal fun dualColumnSplit(count: Int, rightAligned: Boolean): Int =
    if (rightAligned) count / 2 else (count + 1) / 2

internal fun dualColumnWidths(left: Int, right: Int, available: Int): Pair<Int, Int> {
    val halfLeft = available / 2
    val halfRight = available - halfLeft
    return when {
        left + right <= available -> left to right
        left <= halfLeft -> left to available - left
        right <= halfRight -> available - right to right
        else -> halfLeft to halfRight
    }
}

private fun calculateIconCodeFontSize(iconCode: String, appTextSize: Float): Float {
    val baseSize = appTextSize * 0.7f
    return if (iconCode.length > 1) {
        baseSize * 0.85f
    } else {
        baseSize
    }
}

@Composable
private fun HomeAppIconContent(
    context: android.content.Context,
    app: HomeAppUiState,
    iconSourceMode: Int,
    selectedIconPackPackage: String,
    letterCode: String?,
    appNameHeight: Dp,
    appTextSize: Float,
    labelColor: Color,
    labelFontFamily: FontFamily,
    iconShape: androidx.compose.ui.graphics.Shape? = null,
    iconShapeId: Int = -1,
    /** When set and the mode is tinted (4 or 5), use this for the icon tint so the bitmap does not change on focus. */
    systemTintedIconTintOverride: Color? = null,
    /** When non-null and the mode is inkOS (4), recolor the icon at compose time (used only on the focused item). */
    iconInvertColor: Color? = null,
    iconTintContrast: Int = 10,
    iconBgColor: Color = Color.Transparent
) {
    val density = LocalDensity.current
    val sizePx = with(density) { appNameHeight.toPx().toInt() }.coerceAtLeast(1)

    val isPlaceholder = app.activityPackage.isBlank() && app.shortcutId == null

    val isSyntheticForIcon = remember(app.activityPackage, app.shortcutId) {
        IconUtility.isSyntheticEntry(app.activityPackage, app.shortcutId)
    }
    val isShortcutOverride = app.shortcutId != null && !isSyntheticForIcon

    if (iconSourceMode == 0 && !isPlaceholder) {
        // Mode 0: Letter codes for all apps and shortcuts
        if (!letterCode.isNullOrEmpty()) {
            val dynamicFontSize = remember(letterCode, appTextSize) {
                calculateIconCodeFontSize(letterCode, appTextSize)
            }
            Text(
                text = letterCode,
                modifier = Modifier.wrapContentWidth(),
                style = TextStyle(
                    color = labelColor,
                    fontSize = dynamicFontSize.sp,
                    fontFamily = labelFontFamily,
                    textAlign = TextAlign.Center
                ),
                maxLines = 1
            )
        }
    } else {
        val effectivePackage = if (isPlaceholder) "app.inkos" else app.activityPackage
        val tintArgb = remember(systemTintedIconTintOverride, labelColor, iconSourceMode) {
            if (IconShapeUtility.isTintedMode(iconSourceMode)) (systemTintedIconTintOverride ?: labelColor).toArgb() else 0
        }
        val bgArgb = remember(iconBgColor, iconSourceMode) {
            if (iconSourceMode == 6) iconBgColor.toArgb() else 0
        }
        val imageBitmap = rememberAppIconBitmap(
            context, effectivePackage, iconSourceMode, selectedIconPackPackage, sizePx,
            app.activityClass, app.user, app.shortcutId, tintArgb, iconShapeId,
            iconTintContrast = iconTintContrast,
            bgArgb = bgArgb
        )
        val invertFilter = remember(iconInvertColor, iconSourceMode) {
            if (iconInvertColor != null && IconShapeUtility.isInkOsMode(iconSourceMode)) cachedTintFilter(iconInvertColor) else null
        }
        val themeText = Theme.colors.text
        val themeBackground = Theme.colors.background
        val folderTileFilter = remember(app.activityPackage, iconSourceMode, tintArgb, themeText, themeBackground) {
            themedFolderTileFilter(app.activityPackage, iconSourceMode, tintArgb, themeText, themeBackground)
        }
        val clipMod = remember(iconShape) {
            if (iconShape != null) Modifier.clip(iconShape) else Modifier
        }

        if (imageBitmap != null) {
            Box(modifier = Modifier.fillMaxSize().then(clipMod)) {
                Image(
                    bitmap = imageBitmap,
                    contentDescription = app.label,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit,
                    colorFilter = invertFilter ?: folderTileFilter
                )
            }
        }
    }
}

@Composable
private fun HomeAppButton(
    app: HomeAppUiState,
    state: HomeUiRenderState,
    gravity: Int,
    isSelected: Boolean = false,
    showDpadMode: Boolean = false,
    dpadActivatedAppId: Int? = null,
    onDpadActivatedHandled: (Int) -> Unit = {},
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    showTextIslands: Boolean = false,
    iconCodes: Map<String, String> = emptyMap(),
    appNameHeight: Dp,
    badgeConfig: NotificationBadgeConfig,
    notificationFontFamily: FontFamily,
    highlightColor: Color,
    islandBackgroundColor: Color,
    islandTextColor: Color,
    focusBackgroundColor: Color,
    focusTextColor: Color,
    ignoreNotifications: Boolean = false
) {
    val screenScale = rememberScreenScale()
    val scaledAppTextSize = state.appTextSize * screenScale
    val scaledIconTextSize = scaledAppTextSize
    val scaledNotifTextSize = state.notificationTextSize * screenScale
    val highlightPaddingPx = with(LocalDensity.current) { 8.dp.toPx() }
    val isDpadActivated = dpadActivatedAppId == app.id
    val pulseAlpha = remember { androidx.compose.animation.core.Animatable(0f) }
    val placeholderLabel = stringResource(id = R.string.select_app)
    val isOtherProfile = app.user != null && app.user != android.os.Process.myUserHandle()
    val rawLabel = (app.label.ifBlank { placeholderLabel }).let { if (isOtherProfile) "$it^" else it }
    val notificationInfo = if (ignoreNotifications) null else state.notifications[app.activityPackage]
    val badgeMediaInfo = if (ignoreNotifications) null else state.mediaInfo
    val fallbackMessage = stringResource(id = R.string.notification_received_fallback)

    // Use pre-computed badgeConfig from pager
    val badgeDisplay = remember(
        rawLabel,
        app.activityPackage,
        notificationInfo,
        badgeMediaInfo,
        badgeConfig,
        fallbackMessage
    ) {
        buildNotificationBadgeDisplay(
            label = rawLabel,
            packageName = app.activityPackage,
            notificationInfo = notificationInfo,
            mediaInfo = badgeMediaInfo,
            config = badgeConfig,
            fallbackMessage = fallbackMessage
        )
    }

    val resolvedLabel = badgeDisplay.label.ifBlank { placeholderLabel }
    val textAlign = when (gravity) {
        android.view.Gravity.END -> TextAlign.End
        android.view.Gravity.CENTER -> TextAlign.Center
        else -> TextAlign.Start
    }
    val horizontalAlignment = when (gravity) {
        android.view.Gravity.END -> Alignment.End
        android.view.Gravity.CENTER -> Alignment.CenterHorizontally
        else -> Alignment.Start
    }

    val labelFontFamily = remember(app.font) {
        app.font?.let { FontFamily(it) } ?: FontFamily.Default
    }
    val context = LocalContext.current
    val isSep = Constants.isSeparator(app.activityPackage)
    val hasIcon = !isSep && state.showIcons && gravity != android.view.Gravity.CENTER &&
        (state.iconSourceMode != 0 || (iconCodes[app.label]?.isNotEmpty() == true))
    val resolvedIconShape = remember(state.iconShape) {
        IconShape.fromPreference(state.iconShape)
    }
    val iconClipShape = remember(resolvedIconShape, state.iconSourceMode, state.selectedIconPackPackage, appNameHeight) {
        if (IconShapeUtility.shouldClipBitmap(state.iconSourceMode))
            IconShapeUtility.getComposeShape(resolvedIconShape, pillRadius = (appNameHeight * 1.25f) / 2)
        else null
    }
    val modeIsFullBleed = remember(state.iconSourceMode, state.selectedIconPackPackage) { IconShapeUtility.isFullBleedMode(state.iconSourceMode) }
    val modeIsInkOs = remember(state.iconSourceMode) { IconShapeUtility.isInkOsMode(state.iconSourceMode) }
    val modeIsTinted = remember(state.iconSourceMode, state.selectedIconPackPackage) { IconShapeUtility.isTintedMode(state.iconSourceMode) }
    val pulseColor = Theme.colors.text

    val isFocused = showDpadMode && isSelected
    val underlineFocus = HighlightHelper.isUnderline(state.highlightStyle)
    val focusUnderlineColor = if (showTextIslands) islandTextColor else Theme.colors.text
    val labelColor = when {
        isSep && app.activityPackage == Constants.SEPARATOR_EMPTY -> Color.Transparent
        isFocused && !underlineFocus && showTextIslands -> focusTextColor
        isFocused && !underlineFocus -> Theme.colors.background
        showTextIslands -> islandTextColor
        else -> Theme.colors.text
    }
    val systemTintedIconTintStable = when {
        showTextIslands && !state.textIslandsInverted && modeIsTinted -> Theme.colors.text
        showTextIslands -> islandTextColor
        else -> Theme.colors.text
    }
    val systemTintedIconBoxBg = when {
        showTextIslands && !state.textIslandsInverted && modeIsInkOs -> Theme.colors.background
        else -> null
    }
    val indicator = remember(state.notificationIndicatorStyle) {
        Constants.NotificationIndicator.fromOrdinal(state.notificationIndicatorStyle)
    }
    val isRightAligned = gravity == android.view.Gravity.END
    val labelAnnotated = remember(resolvedLabel, badgeDisplay.showIndicator, state.appTextSize, indicator, isRightAligned) {
        buildAnnotatedString {
            if (badgeDisplay.showIndicator && indicator.isSuperscript && isRightAligned) {
                withStyle(
                    SpanStyle(
                        baselineShift = BaselineShift(0.15f),
                        fontSize = (scaledAppTextSize * 0.75f).sp
                    )
                ) {
                    append(indicator.symbol)
                }
                append("\u2009")
            }
            append(resolvedLabel)
            if (badgeDisplay.showIndicator && indicator.isSuperscript && !isRightAligned) {
                append("\u2009")
                withStyle(
                    SpanStyle(
                        baselineShift = BaselineShift(0.15f),
                        fontSize = (scaledAppTextSize * 0.75f).sp
                    )
                ) {
                    append(indicator.symbol)
                }
            }
        }
    }
    val subtitle = badgeDisplay.subtitle?.takeIf { it.isNotBlank() }
    val subtitleColor = when {
        isFocused && !underlineFocus && showTextIslands -> focusTextColor
        isFocused && !underlineFocus -> Theme.colors.background
        showTextIslands -> islandTextColor
        else -> Theme.colors.text
    }

    val interactionSource = remember { MutableInteractionSource() }
    val density = LocalDensity.current

    fun DrawScope.drawLabelHighlight(padPx: Float, underline: Boolean = true) {
        val topLeft = Offset(-padPx, 0f)
        val rect = Size(size.width + padPx * 2, size.height)
        val fill = when {
            showTextIslands && isFocused && !underlineFocus -> focusBackgroundColor
            showTextIslands -> islandBackgroundColor
            isFocused && !underlineFocus -> highlightColor
            else -> null
        }
        if (fill != null) {
            drawHighlight(
                highlightStyle = HighlightHelper.FILLED,
                textIslandsShape = state.textIslandsShape,
                color = fill,
                topLeft = topLeft,
                size = rect,
                density = density
            )
        }
        if (isFocused && underlineFocus && underline) {
            drawHighlight(
                highlightStyle = HighlightHelper.UNDERLINE,
                textIslandsShape = state.textIslandsShape,
                color = focusUnderlineColor,
                topLeft = topLeft,
                size = rect,
                density = density
            )
        }
    }
    
    val boxContentAlignment = when (gravity) {
        android.view.Gravity.END -> Alignment.CenterEnd
        android.view.Gravity.CENTER -> Alignment.Center
        else -> Alignment.CenterStart
    }
    
    
    Box(
        modifier = Modifier
            .then(if (state.extendHomeAppsArea) Modifier.fillMaxWidth() else Modifier.wrapContentWidth())
            .graphicsLayer(clip = false)
            .padding(vertical = state.appPadding.dp)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            ),
        contentAlignment = boxContentAlignment
    ) {
        if (isDpadActivated) {
            LaunchedEffect(app.id) {
                try {
                    pulseAlpha.snapTo(0.9f)
                    pulseAlpha.animateTo(0f, animationSpec = tween(durationMillis = 220))
                } catch (_: Exception) {}
                onDpadActivatedHandled(app.id)
            }
        }

        // Otherwise, show normal layout (icon + app name)
        if (subtitle != null) {
            val isRightAligned = gravity == android.view.Gravity.END

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (hasIcon) Modifier.height(appNameHeight) else Modifier)
                    .graphicsLayer(clip = false),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = when (gravity) {
                    android.view.Gravity.END -> Arrangement.End
                    android.view.Gravity.CENTER -> Arrangement.Center
                    else -> Arrangement.Start
                }
            ) {
                if (!isRightAligned && hasIcon) {
                    AppIconBox(
                        iconSourceMode = state.iconSourceMode,
                        iconShape = resolvedIconShape,
                        size = appNameHeight * 1.25f,
                        showBackground = ((showDpadMode && isSelected) || showTextIslands) && !modeIsFullBleed,
                        backgroundColor = when {
                            isFocused && showTextIslands -> focusBackgroundColor
                            isFocused -> highlightColor
                            systemTintedIconBoxBg != null -> systemTintedIconBoxBg
                            else -> islandBackgroundColor
                        },
                        showBorder = !showTextIslands || modeIsInkOs,
                        borderColor = if (showTextIslands) islandBackgroundColor else Theme.colors.text,
                        paddingEnd = 10.dp
                    ) {
                        HomeAppIconContent(
                            context = context,
                            app = app,
                            iconSourceMode = state.iconSourceMode,
                            selectedIconPackPackage = state.selectedIconPackPackage,
                            letterCode = iconCodes[app.label],
                            appNameHeight = appNameHeight * 1.25f,
                            appTextSize = scaledIconTextSize,
                            labelColor = labelColor,
                            labelFontFamily = labelFontFamily,
                            iconShape = iconClipShape,
                            iconShapeId = state.iconShape,
                            systemTintedIconTintOverride = if (modeIsTinted) systemTintedIconTintStable else null,
                            iconInvertColor = if (isFocused) labelColor else null,
                            iconTintContrast = state.iconTintContrast,
                            iconBgColor = Theme.colors.background
                        )
                    }
                }

                val notificationRipplePad = if (showTextIslands || (showDpadMode && isSelected && !underlineFocus)) with(density) { highlightPaddingPx.toDp() } else 0.dp

                Layout(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .padding(
                            start = if (!isRightAligned && hasIcon) 10.dp else 0.dp,
                            end = if (isRightAligned && hasIcon) 10.dp else 0.dp
                        )
                        .height(appNameHeight)
                        .graphicsLayer(clip = false),
                    content = {
                        // App name
                        Box(
                            modifier = Modifier
                                .wrapContentWidth()
                                .padding(horizontal = notificationRipplePad)
                                .graphicsLayer(clip = false)
                                .drawBehind { drawLabelHighlight(highlightPaddingPx, underline = false) },
                            contentAlignment = when (horizontalAlignment) {
                                Alignment.Start -> Alignment.CenterStart
                                Alignment.End -> Alignment.CenterEnd
                                else -> Alignment.Center
                            }
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (badgeDisplay.showIndicator && !indicator.isSuperscript && isRightAligned) {
                                    val dotSize = (scaledAppTextSize * 0.3f).dp
                                    IndicatorDot(indicator, dotSize, labelColor)
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                Text(
                                    text = labelAnnotated,
                                    modifier = Modifier.wrapContentWidth().wrapContentHeight(unbounded = true),
                                    style = TextStyle(
                                        color = labelColor,
                                        fontSize = (scaledAppTextSize * 0.85f).sp,
                                        fontFamily = labelFontFamily,
                                        textAlign = textAlign
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (badgeDisplay.showIndicator && !indicator.isSuperscript && !isRightAligned) {
                                    val dotSize = (scaledAppTextSize * 0.3f).dp
                                    Spacer(modifier = Modifier.width(4.dp))
                                    IndicatorDot(indicator, dotSize, labelColor)
                                }
                            }
                        }

                        // Notification message
                        Box(
                            modifier = Modifier
                                .wrapContentWidth()
                                .padding(horizontal = notificationRipplePad)
                                .graphicsLayer(clip = false)
                                .drawBehind { drawLabelHighlight(highlightPaddingPx) },
                            contentAlignment = when (horizontalAlignment) {
                                Alignment.Start -> Alignment.CenterStart
                                Alignment.End -> Alignment.CenterEnd
                                else -> Alignment.Center
                            }
                        ) {
                            Text(
                                text = subtitle,
                                modifier = Modifier.wrapContentWidth(),
                                style = TextStyle(
                                    color = subtitleColor.copy(alpha = 0.9f),
                                    fontSize = scaledNotifTextSize.sp,
                                    fontFamily = notificationFontFamily,
                                    textAlign = textAlign
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                ) { measurables, constraints ->
                    val looseConstraints = constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity)
                    val labelPlaceable = measurables.getOrNull(0)?.measure(looseConstraints)
                    val notificationPlaceable = measurables.getOrNull(1)?.measure(looseConstraints)

                    val layoutHeight = constraints.minHeight
                    val contentWidth = listOfNotNull(labelPlaceable?.width, notificationPlaceable?.width).maxOrNull() ?: 0
                    val layoutWidth = constraints.constrainWidth(contentWidth)

                    fun horizontalX(width: Int): Int = when (horizontalAlignment) {
                        Alignment.End -> layoutWidth - width
                        Alignment.CenterHorizontally -> (layoutWidth - width) / 2
                        else -> 0
                    }

                    val totalContentHeight =
                        (labelPlaceable?.height ?: 0) + (notificationPlaceable?.height ?: 0)
                    val topOffset = (layoutHeight - totalContentHeight) / 2
                    val labelY = topOffset
                    val notificationY = labelY + (labelPlaceable?.height ?: 0)

                    layout(layoutWidth, layoutHeight) {
                        labelPlaceable?.placeRelative(horizontalX(labelPlaceable.width), labelY)
                        notificationPlaceable?.placeRelative(horizontalX(notificationPlaceable.width), notificationY)
                    }
                }

                // Icon on right (when right-aligned)
                if (isRightAligned && hasIcon) {
                    AppIconBox(
                        iconSourceMode = state.iconSourceMode,
                        iconShape = resolvedIconShape,
                        size = appNameHeight * 1.25f,
                        showBackground = ((showDpadMode && isSelected) || showTextIslands) && !modeIsFullBleed,
                        backgroundColor = when {
                            isFocused && showTextIslands -> focusBackgroundColor
                            isFocused -> highlightColor
                            else -> islandBackgroundColor
                        },
                        showBorder = !showTextIslands || modeIsInkOs,
                        borderColor = if (showTextIslands) islandBackgroundColor else Theme.colors.text,
                        paddingStart = 10.dp
                    ) {
                        HomeAppIconContent(
                            context = context,
                            app = app,
                            iconSourceMode = state.iconSourceMode,
                            selectedIconPackPackage = state.selectedIconPackPackage,
                            letterCode = iconCodes[app.label],
                            appNameHeight = appNameHeight * 1.25f,
                            appTextSize = scaledIconTextSize,
                            labelColor = labelColor,
                            labelFontFamily = labelFontFamily,
                            iconShape = iconClipShape,
                            iconShapeId = state.iconShape,
                            systemTintedIconTintOverride = if (modeIsTinted) systemTintedIconTintStable else null,
                            iconInvertColor = if (isFocused) labelColor else null,
                            iconTintContrast = state.iconTintContrast,
                            iconBgColor = Theme.colors.background
                        )
                    }
                }
            }
        } else {
            // Normal layout: icon + app name (no notification)
            val isRightAligned = gravity == android.view.Gravity.END

            Row(
                modifier = Modifier
                    .wrapContentWidth()
                    .then(if (hasIcon) Modifier.height(appNameHeight) else Modifier),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = when (gravity) {
                    android.view.Gravity.END -> Arrangement.End
                    android.view.Gravity.CENTER -> Arrangement.Center
                    else -> Arrangement.Start
                }
            ) {
                // Icon on left (when not right-aligned)
                if (!isRightAligned && hasIcon) {
                    AppIconBox(
                        iconSourceMode = state.iconSourceMode,
                        iconShape = resolvedIconShape,
                        size = appNameHeight * 1.25f,
                        showBackground = ((showDpadMode && isSelected) || showTextIslands) && !modeIsFullBleed,
                        backgroundColor = when {
                            isFocused && showTextIslands -> focusBackgroundColor
                            isFocused -> highlightColor
                            systemTintedIconBoxBg != null -> systemTintedIconBoxBg
                            else -> islandBackgroundColor
                        },
                        showBorder = !showTextIslands || modeIsInkOs,
                        borderColor = if (showTextIslands) islandBackgroundColor else Theme.colors.text,
                        paddingEnd = 10.dp
                    ) {
                        HomeAppIconContent(
                            context = context,
                            app = app,
                            iconSourceMode = state.iconSourceMode,
                            selectedIconPackPackage = state.selectedIconPackPackage,
                            letterCode = iconCodes[app.label],
                            appNameHeight = appNameHeight * 1.25f,
                            appTextSize = scaledIconTextSize,
                            labelColor = labelColor,
                            labelFontFamily = labelFontFamily,
                            iconShape = iconClipShape,
                            iconShapeId = state.iconShape,
                            systemTintedIconTintOverride = if (modeIsTinted) systemTintedIconTintStable else null,
                            iconInvertColor = if (isFocused) labelColor else null,
                            iconTintContrast = state.iconTintContrast,
                            iconBgColor = Theme.colors.background
                        )
                    }
                }

                // App label container (with its own ripple)
                val ripplePad = if (showTextIslands || (showDpadMode && isSelected && !underlineFocus)) with(density) { highlightPaddingPx.toDp() } else 0.dp
                Box(
                    modifier = Modifier
                        .padding(
                            start = if (!isRightAligned && hasIcon) 10.dp else 0.dp,
                            end = if (isRightAligned && hasIcon) 10.dp else 0.dp
                        )
                        .padding(horizontal = ripplePad)
                        .graphicsLayer(clip = false)
                        .drawBehind { drawLabelHighlight(highlightPaddingPx) }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (badgeDisplay.showIndicator && !indicator.isSuperscript && isRightAligned) {
                            val dotSize = (scaledAppTextSize * 0.35f).dp
                            IndicatorDot(indicator, dotSize, labelColor)
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = labelAnnotated,
                            modifier = Modifier.wrapContentWidth().wrapContentHeight(unbounded = true),
                            style = TextStyle(
                                color = labelColor,
                                fontSize = scaledAppTextSize.sp,
                                fontFamily = labelFontFamily,
                                textAlign = textAlign
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (badgeDisplay.showIndicator && !indicator.isSuperscript && !isRightAligned) {
                            val dotSize = (scaledAppTextSize * 0.35f).dp
                            Spacer(modifier = Modifier.width(4.dp))
                            IndicatorDot(indicator, dotSize, labelColor)
                        }
                    }
                }
                
                // Icon on right (when right-aligned)
                if (isRightAligned && hasIcon) {
                    AppIconBox(
                        iconSourceMode = state.iconSourceMode,
                        iconShape = resolvedIconShape,
                        size = appNameHeight * 1.25f,
                        showBackground = ((showDpadMode && isSelected) || showTextIslands) && !modeIsFullBleed,
                        backgroundColor = when {
                            isFocused && showTextIslands -> focusBackgroundColor
                            isFocused -> highlightColor
                            else -> islandBackgroundColor
                        },
                        showBorder = !showTextIslands || modeIsInkOs,
                        borderColor = if (showTextIslands) islandBackgroundColor else Theme.colors.text,
                        paddingStart = 10.dp
                    ) {
                        HomeAppIconContent(
                            context = context,
                            app = app,
                            iconSourceMode = state.iconSourceMode,
                            selectedIconPackPackage = state.selectedIconPackPackage,
                            letterCode = iconCodes[app.label],
                            appNameHeight = appNameHeight * 1.25f,
                            appTextSize = scaledIconTextSize,
                            labelColor = labelColor,
                            labelFontFamily = labelFontFamily,
                            iconShape = iconClipShape,
                            iconShapeId = state.iconShape,
                            systemTintedIconTintOverride = if (modeIsTinted) systemTintedIconTintStable else null,
                            iconInvertColor = if (isFocused) labelColor else null,
                            iconTintContrast = state.iconTintContrast,
                            iconBgColor = Theme.colors.background
                        )
                    }
                }
            }
        }

        if (isDpadActivated) {
            Box(
                modifier = Modifier
                    .wrapContentWidth()
                    .graphicsLayer(clip = false)
                    .drawBehind {
                        val alpha = pulseAlpha.value.coerceIn(0f, 1f)
                        if (alpha > 0f) {
                            val pad = highlightPaddingPx
                            val pulseWidth = size.width + (pad * 2)
                            val corner = CornerRadius(size.height / 2f, size.height / 2f)
                            drawRoundRect(
                                color = pulseColor.copy(alpha = alpha),
                                topLeft = Offset(-pad, 0f),
                                size = Size(pulseWidth.coerceAtLeast(0f), size.height),
                                cornerRadius = corner
                            )
                        }
                    }
            ) {}
        }
    }
}

@Composable
private fun IndicatorDot(
    indicator: Constants.NotificationIndicator,
    size: Dp,
    color: Color
) {
    Canvas(modifier = Modifier.size(size)) {
        when (indicator) {
            Constants.NotificationIndicator.FilledCircle ->
                drawCircle(color = color)
            Constants.NotificationIndicator.OutlineCircle ->
                drawCircle(color = color, style = Stroke(width = this.size.width * 0.2f))
            Constants.NotificationIndicator.FilledDiamond -> {
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(this@Canvas.size.width / 2, 0f)
                    lineTo(this@Canvas.size.width, this@Canvas.size.height / 2)
                    lineTo(this@Canvas.size.width / 2, this@Canvas.size.height)
                    lineTo(0f, this@Canvas.size.height / 2)
                    close()
                }
                drawPath(path, color = color)
            }
            Constants.NotificationIndicator.FilledSquare ->
                drawRect(color = color)
            else -> {}
        }
    }
}
