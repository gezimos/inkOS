package com.github.gezimos.inkos.ui.home

import com.github.gezimos.inkos.ui.common.GestureHelper
import com.github.gezimos.inkos.ui.common.horizontal
import com.github.gezimos.inkos.ui.common.rememberRoleFontFamily

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Reviews
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.PublicOff
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import com.github.gezimos.inkos.helper.system.VibrationHelper
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.github.gezimos.inkos.R
import com.github.gezimos.inkos.data.Constants
import com.github.gezimos.inkos.helper.ui.HighlightHelper
import com.github.gezimos.inkos.helper.ui.ShapeHelper
import com.github.gezimos.inkos.helper.ui.focusIsland
import com.github.gezimos.inkos.helper.ui.underlineHighlight
import com.github.gezimos.inkos.style.Theme
import com.github.gezimos.inkos.style.rememberScreenScale
import com.github.gezimos.inkos.style.scaled
import androidx.compose.ui.unit.Dp
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

@Composable
internal fun QuoteBlock(
    state: HomeUiRenderState,
    onClick: () -> Unit,
    isFocused: Boolean = false,
    showTextIslands: Boolean = false,
    showEditMode: Boolean = false
) {
    val context = LocalContext.current
    val quoteTypeface = remember(state.quoteFont, state.quoteCustomFontPath, state.fontWeights["quote"]) {
        state.quoteFont.getFont(context, state.quoteCustomFontPath, state.fontWeights["quote"])
    }
    val quoteFontFamily = quoteTypeface?.let { FontFamily(it) } ?: FontFamily.Default
    val scaledQuoteSize = state.quoteSize * rememberScreenScale()

    val textAlign = when (state.quoteAlignment) {
        0 -> TextAlign.Start
        2 -> TextAlign.End
        else -> TextAlign.Center
    }
    val blockAlignment = when (state.quoteAlignment) {
        0 -> Alignment.Start
        2 -> Alignment.End
        else -> Alignment.CenterHorizontally
    }
    val highlightColor = Theme.colors.text

    // Determine colors based on invert setting
    val islandBackgroundColor = if (state.textIslandsInverted) Theme.colors.background else Theme.colors.text
    val islandTextColor = if (state.textIslandsInverted) Theme.colors.text else Theme.colors.background
    val focusBackgroundColor = if (showTextIslands) (if (state.textIslandsInverted) Theme.colors.text else Theme.colors.background) else highlightColor
    val focusTextColor = if (showTextIslands) (if (state.textIslandsInverted) Theme.colors.background else Theme.colors.text) else Theme.colors.background
    val underlineFocus = HighlightHelper.isUnderline(state.highlightStyle)
    val focusUnderlineColor = if (showTextIslands) islandTextColor else Theme.colors.text
    val isFillFocused = isFocused && !underlineFocus
    val isUnderlined = isFocused && underlineFocus

    val bgShape = remember(state.textIslandsShape) {
        ShapeHelper.getRoundedCornerShape(
            textIslandsShape = state.textIslandsShape,
            pillRadius = 50.dp
        )
    }
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer(alpha = if (showEditMode && state.bottomWidgetType != Constants.BottomWidgetType.Quote.value) 0.5f else 1f),
        horizontalAlignment = blockAlignment
    ) {
        Text(
            text = state.quoteText,
            style = TextStyle(
                color = when {
                    isFillFocused && showTextIslands -> focusTextColor
                    isFillFocused -> Theme.colors.background
                    showTextIslands -> islandTextColor
                    else -> Theme.colors.text
                },
                fontSize = scaledQuoteSize.sp,
                fontFamily = quoteFontFamily,
                textAlign = textAlign
            ),
            modifier = Modifier
                .wrapContentSize()
                .then(
                    if (isFillFocused || showTextIslands) {
                        val bgColor = when {
                            isFillFocused && showTextIslands -> focusBackgroundColor
                            isFillFocused -> highlightColor
                            else -> islandBackgroundColor
                        }
                        Modifier.focusIsland(bgColor, bgShape, if (isUnderlined) focusUnderlineColor else null).padding(horizontal = 8.dp)
                    } else if (isUnderlined) {
                        Modifier.underlineHighlight(focusUnderlineColor)
                    } else {
                        Modifier
                    }
                )
                .clickableNoRipple(onClick),
            textAlign = textAlign
        )
    }
}

@Composable
internal fun rememberUsageLineText(
    line: com.github.gezimos.inkos.helper.apps.ScreenTimeHelper.UsageLine,
    tint: androidx.compose.ui.graphics.Color
): Pair<androidx.compose.ui.text.AnnotatedString, Map<String, androidx.compose.foundation.text.InlineTextContent>> {
    val text = remember(line) {
        androidx.compose.ui.text.buildAnnotatedString {
            line.total?.let { append(it) }
            listOf("online" to line.online, "offline" to line.offline, "unlocks" to line.unlocks).forEach { (key, value) ->
                if (value != null) {
                    if (length > 0) append(" · ")
                    appendInlineContent(key, key)
                    append("\u00A0$value")
                }
            }
        }
    }
    val icons = remember(tint) {
        mapOf(
            "online" to Icons.Rounded.Public,
            "offline" to Icons.Rounded.PublicOff,
            "unlocks" to Icons.Rounded.LockOpen
        ).mapValues { (_, icon) ->
            androidx.compose.foundation.text.InlineTextContent(
                androidx.compose.ui.text.Placeholder(1.em, 1.em, androidx.compose.ui.text.PlaceholderVerticalAlign.TextCenter)
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.fillMaxSize())
            }
        }
    }
    return text to icons
}

@Composable
internal fun TotalUsageBlock(
    state: HomeUiRenderState,
    onClick: () -> Unit,
    isFocused: Boolean = false,
    showTextIslands: Boolean = false,
    showEditMode: Boolean = false
) {
    val context = LocalContext.current
    val quoteTypeface = remember(state.quoteFont, state.quoteCustomFontPath, state.fontWeights["quote"]) {
        state.quoteFont.getFont(context, state.quoteCustomFontPath, state.fontWeights["quote"])
    }
    val quoteFontFamily = quoteTypeface?.let { FontFamily(it) } ?: FontFamily.Default
    val scaledQuoteSize = state.quoteSize * rememberScreenScale()

    val textAlign = when (state.quoteAlignment) {
        0 -> TextAlign.Start
        2 -> TextAlign.End
        else -> TextAlign.Center
    }
    val blockAlignment = when (state.quoteAlignment) {
        0 -> Alignment.Start
        2 -> Alignment.End
        else -> Alignment.CenterHorizontally
    }
    val highlightColor = Theme.colors.text
    val islandBackgroundColor = if (state.textIslandsInverted) Theme.colors.background else Theme.colors.text
    val islandTextColor = if (state.textIslandsInverted) Theme.colors.text else Theme.colors.background
    val focusBackgroundColor = if (showTextIslands) (if (state.textIslandsInverted) Theme.colors.text else Theme.colors.background) else highlightColor
    val focusTextColor = if (showTextIslands) (if (state.textIslandsInverted) Theme.colors.background else Theme.colors.text) else Theme.colors.background
    val underlineFocus = HighlightHelper.isUnderline(state.highlightStyle)
    val focusUnderlineColor = if (showTextIslands) islandTextColor else Theme.colors.text
    val isFillFocused = isFocused && !underlineFocus
    val isUnderlined = isFocused && underlineFocus

    val bgShape = remember(state.textIslandsShape) {
        ShapeHelper.getRoundedCornerShape(
            textIslandsShape = state.textIslandsShape,
            pillRadius = 50.dp
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer(alpha = if (showEditMode && state.bottomWidgetType != Constants.BottomWidgetType.TotalUsage.value) 0.5f else 1f),
        horizontalAlignment = blockAlignment
    ) {
        val usageTextColor = when {
            isFillFocused && showTextIslands -> focusTextColor
            isFillFocused -> Theme.colors.background
            showTextIslands -> islandTextColor
            else -> Theme.colors.text
        }
        val (usageText, usageIcons) = rememberUsageLineText(state.usageLine, usageTextColor)
        Text(
            text = usageText,
            inlineContent = usageIcons,
            maxLines = 1,
            autoSize = androidx.compose.foundation.text.TextAutoSize.StepBased(
                minFontSize = 6.sp,
                maxFontSize = scaledQuoteSize.sp,
                stepSize = 0.5.sp
            ),
            style = TextStyle(
                color = usageTextColor,
                fontSize = scaledQuoteSize.sp,
                fontFamily = quoteFontFamily,
                textAlign = textAlign
            ),
            modifier = Modifier
                .wrapContentSize()
                .then(
                    if (isFillFocused || showTextIslands) {
                        val bgColor = when {
                            isFillFocused && showTextIslands -> focusBackgroundColor
                            isFillFocused -> highlightColor
                            else -> islandBackgroundColor
                        }
                        Modifier.focusIsland(bgColor, bgShape, if (isUnderlined) focusUnderlineColor else null).padding(horizontal = 8.dp)
                    } else if (isUnderlined) {
                        Modifier.underlineHighlight(focusUnderlineColor)
                    } else {
                        Modifier
                    }
                )
                .clickableNoRipple(onClick),
            textAlign = textAlign
        )
    }
}
@Composable
internal fun EventsBlock(
    state: HomeUiRenderState,
    callbacks: HomeUiCallbacks,
    onBottomWidgetClick: () -> Unit,
    isEditMode: Boolean = false,
    isFocused: Boolean = false,
    showTextIslands: Boolean = false,
    is24Hour: Boolean
) {
    val context = LocalContext.current
    LocalDensity.current
    val scaledQuoteSize = state.quoteSize * rememberScreenScale()
    val highlightColor = Theme.colors.text
    val islandBackgroundColor = if (state.textIslandsInverted) Theme.colors.background else Theme.colors.text
    val islandTextColor = if (state.textIslandsInverted) Theme.colors.text else Theme.colors.background
    val focusBackgroundColor = if (showTextIslands) (if (state.textIslandsInverted) Theme.colors.text else Theme.colors.background) else highlightColor
    val focusTextColor = if (showTextIslands) (if (state.textIslandsInverted) Theme.colors.background else Theme.colors.text) else Theme.colors.background
    val underlineFocus = HighlightHelper.isUnderline(state.highlightStyle)
    val focusUnderlineColor = if (showTextIslands) islandTextColor else Theme.colors.text
    val isFillFocused = isFocused && !underlineFocus
    val isUnderlined = isFocused && underlineFocus
    val textColor = when {
        isFillFocused && showTextIslands -> focusTextColor
        isFillFocused -> Theme.colors.background
        showTextIslands -> islandTextColor
        else -> Color(state.textColor)
    }
    val quoteTypeface = remember(state.quoteFont, state.quoteCustomFontPath, state.fontWeights["quote"]) {
        state.quoteFont.getFont(context, state.quoteCustomFontPath, state.fontWeights["quote"])
    }
    val quoteFontFamily = quoteTypeface?.let { FontFamily(it) } ?: FontFamily.Default
    val quoteEmphasisFamily = rememberRoleFontFamily(state.quoteFont, state.quoteCustomFontPath, state.fontWeights["quote"], com.github.gezimos.inkos.helper.font.FontRole.Emphasis)
    val blockAlignment = when (state.quoteAlignment) {
        0 -> Alignment.Start
        2 -> Alignment.End
        else -> Alignment.CenterHorizontally
    }
    val defaultQuoteSize = remember { context.resources.getDimensionPixelSize(R.dimen.default_quote_size) / context.resources.displayMetrics.scaledDensity }
    val iconScale = if (defaultQuoteSize > 0) state.quoteSize / defaultQuoteSize else 1f
    val iconButtonSize = (36 * iconScale).dp
    val buttonShape = remember(state.textIslandsShape) {
        ShapeHelper.getRoundedCornerShape(
            textIslandsShape = state.textIslandsShape,
            pillRadius = iconButtonSize / 2,
            roundedRadius = 8.dp
        )
    }
    val bgShape = remember(state.textIslandsShape) {
        ShapeHelper.getRoundedCornerShape(
            textIslandsShape = state.textIslandsShape,
            pillRadius = 50.dp
        )
    }

    val isRightAligned = state.quoteAlignment == 2
    val textAlign = when (state.quoteAlignment) {
        2 -> TextAlign.End
        1 -> TextAlign.Center
        else -> TextAlign.Start
    }

    // Shared composable lambdas to avoid duplication
    val hideControls = state.eventsHideControls
    val calendarIcon: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .size(iconButtonSize)
                .then(if (isFocused || showTextIslands) Modifier.border(1.5.dp, textColor, buttonShape) else Modifier.background(Theme.colors.background, buttonShape).border(1.5.dp, textColor, buttonShape))
                .clip(buttonShape)
                .then(if (isEditMode) Modifier else Modifier.clickableNoRipple(callbacks.onEventsCalendarClick)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.CalendarMonth,
                contentDescription = stringResource(R.string.events_choose_calendar),
                tint = textColor,
                modifier = Modifier.size((iconButtonSize * 0.6f))
            )
        }
    }

    val chevronSize = (28 * iconScale).dp
    val chevrons: @Composable () -> Unit = {
        val canPrev = state.eventsIndex > 0 && state.eventsList.isNotEmpty()
        val canNext = state.eventsIndex < state.eventsList.size - 1 && state.eventsList.isNotEmpty()
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.ChevronLeft,
                contentDescription = stringResource(R.string.cd_previous_event),
                tint = if (canPrev) textColor else textColor.copy(alpha = 0.4f),
                modifier = Modifier
                    .size(chevronSize)
                    .clip(androidx.compose.ui.graphics.RectangleShape)
                    .graphicsLayer { scaleX = 1.25f; scaleY = 1.25f }
                    .then(
                        when {
                            isEditMode -> Modifier
                            canPrev -> Modifier.combinedClickable(
                                interactionSource = null,
                                indication = null,
                                onClick = {
                                    try { VibrationHelper.trigger(VibrationHelper.Effect.SOFT) } catch (_: Exception) {}
                                    GestureHelper.notifyElementClicked()
                                    callbacks.onEventsPrevClick()
                                },
                                onLongClick = {
                                    try { VibrationHelper.trigger(VibrationHelper.Effect.SELECT) } catch (_: Exception) {}
                                    GestureHelper.notifyElementClicked()
                                    callbacks.onEventsFirstClick()
                                }
                            )
                            else -> Modifier.clickableNoRipple { }
                        }
                    )
            )
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = stringResource(R.string.cd_next_event),
                tint = if (canNext) textColor else textColor.copy(alpha = 0.4f),
                modifier = Modifier
                    .size(chevronSize)
                    .clip(androidx.compose.ui.graphics.RectangleShape)
                    .graphicsLayer { scaleX = 1.25f; scaleY = 1.25f }
                    .then(
                        when {
                            isEditMode -> Modifier
                            canNext -> Modifier.combinedClickable(
                                interactionSource = null,
                                indication = null,
                                onClick = {
                                    try { VibrationHelper.trigger(VibrationHelper.Effect.SOFT) } catch (_: Exception) {}
                                    GestureHelper.notifyElementClicked()
                                    callbacks.onEventsNextClick()
                                },
                                onLongClick = {
                                    try { VibrationHelper.trigger(VibrationHelper.Effect.SELECT) } catch (_: Exception) {}
                                    GestureHelper.notifyElementClicked()
                                    callbacks.onEventsLastClick()
                                }
                            )
                            else -> Modifier.clickableNoRipple { }
                        }
                    )
            )
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isFillFocused || showTextIslands) {
                    val bgColor = when {
                        isFillFocused && showTextIslands -> focusBackgroundColor
                        isFillFocused -> highlightColor
                        else -> islandBackgroundColor
                    }
                    Modifier.focusIsland(bgColor, bgShape, if (isUnderlined) focusUnderlineColor else null).padding(8.dp)
                } else if (isUnderlined) {
                    Modifier.underlineHighlight(focusUnderlineColor)
                } else {
                    Modifier
                }
            )
            .onGloballyPositioned { coords ->
                val pos = coords.positionInRoot()
                GestureHelper.exclusionY = pos.y
                GestureHelper.exclusionHeight = coords.size.height.toFloat()
            }
            .then(
                if (!isEditMode && state.eventsList.size > 1) {
                    val thresholdPx = with(LocalDensity.current) { 40.dp.toPx() }
                    var dragTotal = 0f
                    var triggered = false
                    Modifier.draggable(
                        state = rememberDraggableState { delta ->
                            dragTotal += delta
                            if (!triggered && abs(dragTotal) > thresholdPx) {
                                triggered = true
                                GestureHelper.notifyElementClicked()
                                try { VibrationHelper.trigger(VibrationHelper.Effect.SOFT) } catch (_: Exception) {}
                                if (dragTotal < 0 && state.eventsIndex < state.eventsList.size - 1) {
                                    callbacks.onEventsNextClick()
                                } else if (dragTotal > 0 && state.eventsIndex > 0) {
                                    callbacks.onEventsPrevClick()
                                }
                            }
                        },
                        orientation = Orientation.Horizontal,
                        onDragStarted = { dragTotal = 0f; triggered = false },
                    )
                } else Modifier
            )
            .clickableNoRipple(onBottomWidgetClick),
        horizontalArrangement = if (isRightAligned) Arrangement.End else Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!hideControls) {
            if (isRightAligned) chevrons() else calendarIcon()
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .then(if (hideControls) Modifier else Modifier.padding(start = 16.dp, end = 16.dp))
                .then(
                    when {
                        isEditMode -> Modifier
                        !state.hasCalendarPermission -> Modifier.clickableNoRipple(callbacks.onEventsGrantPermissionClick)
                        state.eventsList.isNotEmpty() -> Modifier.clickableNoRipple {
                            val event = state.eventsList.getOrNull(state.eventsIndex.coerceIn(0, state.eventsList.size - 1))
                                ?: state.eventsList.first()
                            callbacks.onEventsEventClick(event)
                        }
                        else -> Modifier
                    }
                ),
            horizontalAlignment = blockAlignment
        ) {
            when {
                !state.hasCalendarPermission -> {
                    Text(
                        text = stringResource(R.string.events_grant_permission) + " " + stringResource(R.string.events_grant_permission_subtitle),
                        style = TextStyle(
                            color = textColor,
                            fontSize = scaledQuoteSize.sp,
                            fontFamily = quoteEmphasisFamily
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                state.eventsList.isEmpty() -> {
                    Text(
                        text = stringResource(R.string.events_no_events),
                        style = TextStyle(
                            color = textColor,
                            fontSize = scaledQuoteSize.sp,
                            fontFamily = quoteFontFamily
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                else -> {
                    val event = state.eventsList.getOrNull(state.eventsIndex.coerceIn(0, state.eventsList.size - 1))
                        ?: state.eventsList.first()
                    val dateStr = formatEventDate(context, event, is24Hour)
                    val locationStr = event.location?.takeIf { it.isNotBlank() }
                    val titleLine = buildString {
                        append(dateStr)
                        if (locationStr != null) append(" • ").append(locationStr)
                    }
                    Text(
                        text = titleLine,
                        style = TextStyle(
                            color = textColor,
                            fontSize = (scaledQuoteSize * 0.75f).sp,
                            fontFamily = quoteEmphasisFamily,
                            textAlign = textAlign
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = event.title.ifBlank { stringResource(R.string.events_no_events) },
                        style = TextStyle(
                            color = textColor.copy(alpha = 0.9f),
                            fontSize = (scaledQuoteSize * 0.95f).sp,
                            fontFamily = quoteFontFamily,
                            textAlign = textAlign
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (!hideControls) {
            if (isRightAligned) calendarIcon() else chevrons()
        }
    }
}

internal fun formatEventDate(
    context: android.content.Context,
    event: com.github.gezimos.inkos.helper.time.CalendarEventsHelper.CalendarEvent,
    is24Hour: Boolean
): String {
    val beginTime = event.beginTime
    val cal = if (event.allDay) java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")) else java.util.Calendar.getInstance()
    cal.timeInMillis = beginTime
    val today = java.util.Calendar.getInstance()
    val isToday = cal.get(java.util.Calendar.YEAR) == today.get(java.util.Calendar.YEAR) &&
            cal.get(java.util.Calendar.DAY_OF_YEAR) == today.get(java.util.Calendar.DAY_OF_YEAR)
    if (event.allDay) {
        return if (isToday) {
            context.getString(R.string.option_today)
        } else {
            java.text.SimpleDateFormat("MMM d", Locale.getDefault())
                .apply { timeZone = java.util.TimeZone.getTimeZone("UTC") }
                .format(java.util.Date(beginTime))
        }
    }
    val timePattern = if (is24Hour) "HH:mm" else "h:mm a"
    return if (isToday) {
        java.text.SimpleDateFormat(timePattern, Locale.getDefault()).format(java.util.Date(beginTime))
            .let { context.getString(R.string.events_today_time, it) }
    } else {
        java.text.SimpleDateFormat("MMM d, $timePattern", Locale.getDefault()).format(java.util.Date(beginTime))
    }
}

internal fun Constants.ShortcutIcon.toImageVector(): ImageVector = when (this) {
    Constants.ShortcutIcon.Search -> Icons.Rounded.Search
    Constants.ShortcutIcon.Phone -> Icons.Rounded.Phone
    Constants.ShortcutIcon.Messages -> Icons.AutoMirrored.Rounded.Chat
    Constants.ShortcutIcon.Camera -> Icons.Rounded.CameraAlt
    Constants.ShortcutIcon.Notes -> Icons.Rounded.EditNote
    Constants.ShortcutIcon.Bubble -> Icons.Rounded.Reviews
    Constants.ShortcutIcon.Music -> Icons.Rounded.LibraryMusic
    Constants.ShortcutIcon.Light -> Icons.Rounded.LightMode
    Constants.ShortcutIcon.Star -> Icons.Rounded.Star
    Constants.ShortcutIcon.Clock -> Icons.Rounded.AccessTime
    Constants.ShortcutIcon.Disabled -> Icons.Rounded.Search
}

@Composable
internal fun ShortcutsBlock(
    state: HomeUiRenderState,
    onLeftClick: () -> Unit,
    onRightClick: () -> Unit,
    onBottomWidgetClick: () -> Unit,
    isEditMode: Boolean = false,
    isFocused: Boolean = false,
    selectedIndex: Int? = null,
    showTextIslands: Boolean = false
) {
    // Per-button focus: in D-pad mode only the selected icon is highlighted.
    // When selectedIndex is null (touch / edit mode) both fall back to the shared isFocused.
    val leftFocused = isFocused && (selectedIndex == null || selectedIndex == 0)
    val rightFocused = isFocused && (selectedIndex == null || selectedIndex == 1)
    val backgroundColor = Theme.colors.background
    val highlightColor = Theme.colors.text
    val islandBackgroundColor = if (state.textIslandsInverted) backgroundColor else Theme.colors.text
    val islandTextColor = if (state.textIslandsInverted) Theme.colors.text else backgroundColor
    val focusBackgroundColor = if (showTextIslands) (if (state.textIslandsInverted) Theme.colors.text else backgroundColor) else highlightColor
    val focusTextColor = if (showTextIslands) (if (state.textIslandsInverted) backgroundColor else Theme.colors.text) else backgroundColor
    fun iconColorFor(focused: Boolean) = when {
        focused && showTextIslands -> focusTextColor
        focused -> backgroundColor
        showTextIslands -> islandTextColor
        else -> Color(state.textColor)
    }
    val leftIconColor = iconColorFor(leftFocused)
    val rightIconColor = iconColorFor(rightFocused)
    val iconButtonSize = (state.quoteSize * 1.5f).dp
    val buttonShape = remember(state.textIslandsShape, iconButtonSize) {
        ShapeHelper.getRoundedCornerShape(
            textIslandsShape = state.textIslandsShape,
            pillRadius = iconButtonSize / 2,
            roundedRadius = 8.dp
        )
    }
    val showLeft = state.shortcutLeftIcon != Constants.ShortcutIcon.Disabled
    val showRight = state.shortcutRightIcon != Constants.ShortcutIcon.Disabled

    fun islandBgModifierFor(focused: Boolean) = if (focused || showTextIslands) {
        val bgColor = when {
            focused && showTextIslands -> focusBackgroundColor
            focused -> highlightColor
            else -> islandBackgroundColor
        }
        Modifier.background(bgColor, buttonShape).padding(4.dp)
    } else {
        Modifier
    }
    val leftBgModifier = islandBgModifierFor(leftFocused)
    val rightBgModifier = islandBgModifierFor(rightFocused)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isEditMode) Modifier.clickableNoRipple(onBottomWidgetClick) else Modifier),
        horizontalArrangement = when {
            isEditMode || (showLeft && showRight) -> Arrangement.SpaceBetween
            // Single icon + dots: spread them apart
            (showLeft || showRight) && state.shortcutPageDots && state.totalPages > 1 -> Arrangement.SpaceBetween
            showRight -> Arrangement.End
            else -> Arrangement.Start
        },
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showLeft || isEditMode) {
            Box(
                modifier = Modifier
                    .graphicsLayer(alpha = if (isEditMode && !showLeft) 0.5f else 1f)
                    .then(leftBgModifier)
                    .size(iconButtonSize)
                    .then(if (state.shortcutHideOutline) Modifier else if (leftFocused || showTextIslands) Modifier.border(1.5.dp, leftIconColor, buttonShape) else Modifier.background(Theme.colors.background, buttonShape).border(1.5.dp, leftIconColor, buttonShape))
                    .clip(buttonShape)
                    .then(if (isEditMode) Modifier else Modifier.clickableNoRipple(onLeftClick)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (showLeft) state.shortcutLeftIcon.toImageVector() else Icons.Rounded.Search,
                    contentDescription = stringResource(R.string.cd_left_shortcut),
                    tint = leftIconColor,
                    modifier = Modifier.size(if (state.shortcutHideOutline) iconButtonSize else iconButtonSize * 0.6f)
                )
            }
        }
        if (state.shortcutPageDots && state.totalPages > 1 && (showLeft || showRight)) {
            val sc = rememberScreenScale()
            val dotSize = state.pageIndicatorDotSize.dp.scaled(sc)
            val dotSpacing = (state.pageIndicatorDotSize * 0.8f).dp.scaled(sc)
            val dotBorderWidth = (state.pageIndicatorDotSize / 6f).dp.scaled(sc)
            val dotColor = Color(state.textColor)
            val dotShape = remember(state.textIslandsShape) {
                when (state.textIslandsShape) {
                    0 -> CircleShape
                    else -> ShapeHelper.getRoundedCornerShape(
                        textIslandsShape = state.textIslandsShape,
                        roundedRadius = 4.dp
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(dotSpacing),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(state.totalPages) { index ->
                    if (index == state.currentPage) {
                        Box(
                            modifier = Modifier
                                .size(dotSize)
                                .background(color = dotColor, shape = dotShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(dotSize)
                                .background(color = Theme.colors.background, shape = dotShape)
                                .border(width = dotBorderWidth, color = dotColor, shape = dotShape)
                        )
                    }
                }
            }
        }
        if (showRight || isEditMode) {
            Box(
                modifier = Modifier
                    .graphicsLayer(alpha = if (isEditMode && !showRight) 0.5f else 1f)
                    .then(rightBgModifier)
                    .size(iconButtonSize)
                    .then(if (state.shortcutHideOutline) Modifier else if (rightFocused || showTextIslands) Modifier.border(1.5.dp, rightIconColor, buttonShape) else Modifier.background(Theme.colors.background, buttonShape).border(1.5.dp, rightIconColor, buttonShape))
                    .clip(buttonShape)
                    .then(if (isEditMode) Modifier else Modifier.clickableNoRipple(onRightClick)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (showRight) state.shortcutRightIcon.toImageVector() else Icons.Rounded.Search,
                    contentDescription = stringResource(R.string.cd_right_shortcut),
                    tint = rightIconColor,
                    modifier = Modifier.size(if (state.shortcutHideOutline) iconButtonSize else iconButtonSize * 0.6f)
                )
            }
        }
    }
}

@Composable
internal fun PageDotsBlock(
    state: HomeUiRenderState,
    onClick: () -> Unit,
    isEditMode: Boolean = false,
    showTextIslands: Boolean = false
) {
    val blockAlignment = when (state.quoteAlignment) {
        0 -> Alignment.Start
        2 -> Alignment.End
        else -> Alignment.CenterHorizontally
    }
    val sc = rememberScreenScale()
    val dotSize = state.pageIndicatorDotSize.dp.scaled(sc)
    val dotSpacing = (state.pageIndicatorDotSize * 0.8f).dp.scaled(sc)
    val dotBorderWidth = (state.pageIndicatorDotSize / 6f).dp.scaled(sc)
    val dotColor = Color(state.textColor)
    val dotShape = remember(state.textIslandsShape) {
        when (state.textIslandsShape) {
            0 -> CircleShape
            else -> ShapeHelper.getRoundedCornerShape(
                textIslandsShape = state.textIslandsShape,
                roundedRadius = 4.dp
            )
        }
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isEditMode) Modifier.clickableNoRipple(onClick) else Modifier),
        horizontalAlignment = blockAlignment
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(dotSpacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            (if (state.quoteAlignment == 2) (state.totalPages - 1 downTo 0) else (0 until state.totalPages)).forEach { index ->
                if (index == state.currentPage) {
                    Box(modifier = Modifier.size(dotSize).background(color = dotColor, shape = dotShape))
                } else {
                    Box(modifier = Modifier.size(dotSize)
                        .background(color = Theme.colors.background, shape = dotShape)
                        .border(width = dotBorderWidth, color = dotColor, shape = dotShape))
                }
            }
        }
    }
}
@Composable
internal fun HomeAndroidWidget(
    widgetHeight: Int,
    marginStart: Int,
    marginEnd: Int,
    hasWidget: Boolean,
    isEditMode: Boolean,
    onClick: () -> Unit,
    onHeightChange: (Int) -> Unit,
    onMarginStartChange: (Int) -> Unit,
    onMarginEndChange: (Int) -> Unit,
    top: Boolean = false
) {
    val context = LocalContext.current
    val density = LocalDensity.current

    var containerWidthPx by remember { mutableStateOf(0f) }
    val handleBarColor = Theme.colors.text

    val latestMarginStart by androidx.compose.runtime.rememberUpdatedState(marginStart)
    val latestMarginEnd by androidx.compose.runtime.rememberUpdatedState(marginEnd)
    val latestOnMarginStartChange by androidx.compose.runtime.rememberUpdatedState(onMarginStartChange)
    val latestOnMarginEndChange by androidx.compose.runtime.rememberUpdatedState(onMarginEndChange)

    val showBorder by remember { com.github.gezimos.inkos.helper.widget.AppWidgetHelper.getInstance(context) }.showBorders.collectAsState()
    val startFraction = marginStart / 100f
    val endFraction = marginEnd / 100f
    val widgetShape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)

    @Suppress("UnusedBoxWithConstraintsScope")
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { containerWidthPx = it.size.width.toFloat() }
    ) {
        val totalWidth = maxWidth
        val startOffset = totalWidth * startFraction
        val widgetW = totalWidth * (1f - startFraction - endFraction)

        Box(
            modifier = Modifier
                .offset(x = startOffset)
                .width(widgetW)
                .height(widgetHeight.dp)
                .graphicsLayer(clip = false),
            contentAlignment = Alignment.Center
        ) {
            // Clipped content area
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (!hasWidget || isEditMode || showBorder) {
                            Modifier.border(2.dp, Theme.colors.text, widgetShape)
                        } else Modifier
                    )
                    .clip(widgetShape)
                    .then(
                        if (!hasWidget) Modifier.clickable { onClick() }
                        else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (hasWidget) {
                    val appWidgetHelper = remember {
                        com.github.gezimos.inkos.helper.widget.AppWidgetHelper.getInstance(context)
                    }
                    val widgetView by appWidgetHelper.viewState(top).collectAsState()

                    val widgetWidthDp = widgetW.value.roundToInt()
                    LaunchedEffect(widgetView, widgetWidthDp, widgetHeight) {
                        delay(150)
                        appWidgetHelper.updateWidgetSize(widgetWidthDp, widgetHeight, top)
                    }

                    widgetView?.let { view ->
                        key(view) {
                            androidx.compose.ui.viewinterop.AndroidView(
                                factory = { ctx ->
                                    android.widget.FrameLayout(ctx).apply {
                                        (view.parent as? android.view.ViewGroup)?.removeView(view)
                                        addView(view, android.widget.FrameLayout.LayoutParams(
                                            android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                                            android.widget.FrameLayout.LayoutParams.MATCH_PARENT
                                        ).apply { gravity = android.view.Gravity.CENTER })
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    } ?: run {
                        Text(stringResource(R.string.loading_widget), color = Theme.colors.text.copy(alpha = 0.5f), fontSize = 14.sp)
                    }
                } else {
                    Text(stringResource(R.string.tap_to_choose_widget), color = Theme.colors.text.copy(alpha = 0.5f), fontSize = 14.sp)
                }

                if (isEditMode && hasWidget) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable(interactionSource = null, indication = null) { onClick() }
                    )
                }
            }

            if (isEditMode) {
                WidgetHeightHandles(height = widgetHeight, onHeightChange = onHeightChange)
            }
            if (isEditMode && !top) {
                WidgetEdgeHandle(
                    modifier = Modifier.align(Alignment.CenterEnd).width(24.dp).fillMaxHeight().offset(x = 12.dp),
                    barWidth = 6.dp, barHeight = 40.dp, barColor = handleBarColor,
                    onDrag = { dragX, _ ->
                        if (containerWidthPx > 0f) {
                            val deltaPct = (dragX / containerWidthPx * 100f).toInt()
                            val maxEnd = (100 - latestMarginStart - 20).coerceAtLeast(0)
                            val m = (latestMarginEnd - deltaPct).coerceIn(0, maxEnd)
                            if (m != latestMarginEnd) latestOnMarginEndChange(m)
                        }
                    }
                )
                WidgetEdgeHandle(
                    modifier = Modifier.align(Alignment.CenterStart).width(24.dp).fillMaxHeight().offset(x = (-12).dp),
                    barWidth = 6.dp, barHeight = 40.dp, barColor = handleBarColor,
                    onDrag = { dragX, _ ->
                        if (containerWidthPx > 0f) {
                            val deltaPct = (dragX / containerWidthPx * 100f).toInt()
                            val maxStart = (100 - latestMarginEnd - 20).coerceAtLeast(0)
                            val m = (latestMarginStart + deltaPct).coerceIn(0, maxStart)
                            if (m != latestMarginStart) latestOnMarginStartChange(m)
                        }
                    }
                )
            }
        }
    }
}

@Composable
internal fun WidgetEditButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Rounded.Edit,
    contentDescription: String = stringResource(R.string.cd_edit_widget)
) {
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .padding(6.dp)
            .border(2.dp, Theme.colors.text, shape)
            .background(Theme.colors.background, shape)
            .padding(6.dp)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Theme.colors.text,
            modifier = Modifier.size(28.dp)
        )
    }
}

@Composable
internal fun BoxScope.WidgetHeightHandles(height: Int, onHeightChange: (Int) -> Unit) {
    val pxPerDp = with(LocalDensity.current) { 1.dp.toPx() }
    val barColor = Theme.colors.text
    val latestHeight by androidx.compose.runtime.rememberUpdatedState(height)
    val latestOnHeightChange by androidx.compose.runtime.rememberUpdatedState(onHeightChange)
    WidgetEdgeHandle(
        modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(24.dp).offset(y = 12.dp),
        barWidth = 40.dp, barHeight = 6.dp, barColor = barColor,
        onDrag = { _, dragY ->
            val h = (latestHeight + (dragY / pxPerDp).toInt())
                .coerceIn(Constants.MIN_ANDROID_WIDGET_HEIGHT, Constants.MAX_ANDROID_WIDGET_HEIGHT)
            if (h != latestHeight) latestOnHeightChange(h)
        }
    )
    WidgetEdgeHandle(
        modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth().height(24.dp).offset(y = (-12).dp),
        barWidth = 40.dp, barHeight = 6.dp, barColor = barColor,
        onDrag = { _, dragY ->
            val h = (latestHeight + (-dragY / pxPerDp).toInt())
                .coerceIn(Constants.MIN_ANDROID_WIDGET_HEIGHT, Constants.MAX_ANDROID_WIDGET_HEIGHT)
            if (h != latestHeight) latestOnHeightChange(h)
        }
    )
}

@Composable
private fun WidgetEdgeHandle(
    modifier: Modifier,
    barWidth: Dp,
    barHeight: Dp,
    barColor: Color,
    onDrag: (dragX: Float, dragY: Float) -> Unit
) {
    val latestOnDrag by androidx.compose.runtime.rememberUpdatedState(onDrag)
    Box(
        modifier = modifier
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    latestOnDrag(dragAmount.x, dragAmount.y)
                }
            }
            .drawBehind {
                val bw = barWidth.toPx()
                val bh = barHeight.toPx()
                val r = kotlin.math.min(bw, bh) / 2
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset((size.width - bw) / 2, (size.height - bh) / 2),
                    size = Size(bw, bh),
                    cornerRadius = CornerRadius(r, r)
                )
            }
    )
}

internal fun Modifier.longPressOverWidget(enabled: Boolean, onLongPress: () -> Unit): Modifier =
    if (!enabled) this else pointerInput(onLongPress) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val slop = viewConfiguration.touchSlop
            val released = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
                var ended = false
                while (!ended) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val change = event.changes.firstOrNull { it.id == down.id }
                    ended = change == null || !change.pressed || event.changes.size > 1 ||
                        (change.position - down.position).getDistance() > slop
                }
                true
            }
            if (released == null) {
                onLongPress()
                do {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    event.changes.forEach { it.consume() }
                } while (event.changes.any { it.pressed })
            }
        }
    }

