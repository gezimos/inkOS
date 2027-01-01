package com.github.gezimos.inkos.ui.home

import com.github.gezimos.inkos.ui.common.horizontal

import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawOutline
import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.gezimos.inkos.R
import com.github.gezimos.inkos.data.ClockStyles
import androidx.compose.ui.layout.LastBaseline
import kotlin.math.roundToInt
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.layout
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.foundation.layout.IntrinsicSize
import com.github.gezimos.inkos.data.DateRowMode
import com.github.gezimos.inkos.data.Constants
import com.github.gezimos.inkos.helper.ui.HighlightHelper
import com.github.gezimos.inkos.helper.ui.ShapeHelper
import com.github.gezimos.inkos.helper.ui.focusIsland
import com.github.gezimos.inkos.helper.ui.underlineHighlight
import com.github.gezimos.inkos.style.Theme
import com.github.gezimos.inkos.style.rememberScreenScale
import com.github.gezimos.inkos.style.scaled
import androidx.compose.ui.unit.Dp
import java.text.DateFormatSymbols
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws a single 7-segment digit on a Canvas.
 * Each segment is a hexagon with beveled ends (like a real LCD/LED display).
 */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSevenSegmentDigit(
    digit: Int,
    color: Color,
    ghostBrush: androidx.compose.ui.graphics.Brush,
    ox: Float,
    oy: Float,
    w: Float,
    h: Float
) {
    val segments = when (digit) {
        0 -> booleanArrayOf(true, true, true, true, true, true, false)
        1 -> booleanArrayOf(false, true, true, false, false, false, false)
        2 -> booleanArrayOf(true, true, false, true, true, false, true)
        3 -> booleanArrayOf(true, true, true, true, false, false, true)
        4 -> booleanArrayOf(false, true, true, false, false, true, true)
        5 -> booleanArrayOf(true, false, true, true, false, true, true)
        6 -> booleanArrayOf(true, false, true, true, true, true, true)
        7 -> booleanArrayOf(true, true, true, false, false, false, false)
        8 -> booleanArrayOf(true, true, true, true, true, true, true)
        9 -> booleanArrayOf(true, true, true, true, false, true, true)
        else -> booleanArrayOf(false, false, false, false, false, false, false)
    }

    val t = w * 0.15f
    val g = w * 0.012f
    val ht = t * 0.5f
    val midY = h * 0.5f

    fun seg(on: Boolean, path: androidx.compose.ui.graphics.Path) {
        if (on) drawPath(path, color) else drawPath(path, brush = ghostBrush)
    }

    fun hSeg(left: Float, right: Float, top: Float): androidx.compose.ui.graphics.Path {
        return androidx.compose.ui.graphics.Path().apply {
            moveTo(left, top + ht)
            lineTo(left + ht, top)
            lineTo(right - ht, top)
            lineTo(right, top + ht)
            lineTo(right - ht, top + t)
            lineTo(left + ht, top + t)
            close()
        }
    }

    fun vSeg(left: Float, top: Float, bottom: Float): androidx.compose.ui.graphics.Path {
        return androidx.compose.ui.graphics.Path().apply {
            moveTo(left + ht, top)
            lineTo(left + t, top + ht)
            lineTo(left + t, bottom - ht)
            lineTo(left + ht, bottom)
            lineTo(left, bottom - ht)
            lineTo(left, top + ht)
            close()
        }
    }

    // Horizontal segments sit between the vertical segment columns
    val hL = ox + t + g
    val hR = ox + w - t - g

    // Vertical segments sit between the horizontal segment rows
    val vTop = oy + t + g
    val vMidTop = oy + midY - ht - g
    val vMidBot = oy + midY + ht + g
    val vBot = oy + h - t - g

    seg(segments[0], hSeg(hL, hR, oy))                  // A (top)
    seg(segments[3], hSeg(hL, hR, oy + h - t))          // D (bottom)
    seg(segments[6], hSeg(hL, hR, oy + midY - ht))      // G (middle)

    seg(segments[5], vSeg(ox, vTop, vMidTop))            // F (top-left)
    seg(segments[1], vSeg(ox + w - t, vTop, vMidTop))    // B (top-right)

    seg(segments[4], vSeg(ox, vMidBot, vBot))            // E (bottom-left)
    seg(segments[2], vSeg(ox + w - t, vMidBot, vBot))    // C (bottom-right)
}

@Composable
private fun SevenSegmentClock(
    clockText: String,
    color: Color,
    sizeDp: Dp,
    modifier: Modifier = Modifier
) {
    val hours = clockText.substringBefore(":").trim()
    val minutes = clockText.substringAfter(":", "").trim().take(2)
    val digits = listOf(
        hours.padStart(2, '0')[0].digitToIntOrNull() ?: 0,
        hours.padStart(2, '0')[1].digitToIntOrNull() ?: 0,
        minutes.padStart(2, '0')[0].digitToIntOrNull() ?: 0,
        minutes.padStart(2, '0')[1].digitToIntOrNull() ?: 0
    )

    val digitWidth = sizeDp * 0.55f
    val digitHeight = sizeDp
    val digitSpacing = sizeDp * 0.06f
    val colonWidth = sizeDp * 0.18f
    val totalWidth = digitWidth * 4 + digitSpacing * 3 + colonWidth
    val isEink = remember { com.github.gezimos.inkos.helper.system.DeviceHelper.isEinkDevice() }
    val ghostBrush = remember(color, isEink) {
        if (isEink) {
            val argb = color.toArgb()
            val bmp = android.graphics.Bitmap.createBitmap(4, 4, android.graphics.Bitmap.Config.ARGB_8888)
            for (x in 0 until 4) for (y in 0 until 4) bmp.setPixel(x, y, 0)
            bmp.setPixel(0, 0, argb)
            bmp.setPixel(2, 2, argb)
            androidx.compose.ui.graphics.ShaderBrush(
                android.graphics.BitmapShader(bmp, android.graphics.Shader.TileMode.REPEAT, android.graphics.Shader.TileMode.REPEAT)
            )
        } else {
            androidx.compose.ui.graphics.SolidColor(color.copy(alpha = 0.06f))
        }
    }

    Canvas(modifier = modifier.size(width = totalWidth, height = digitHeight)) {
        val dw = digitWidth.toPx()
        val dh = digitHeight.toPx()
        val ds = digitSpacing.toPx()
        val cw = colonWidth.toPx()

        var x = 0f

        // Hour digits
        drawSevenSegmentDigit(digits[0], color, ghostBrush, x, 0f, dw, dh)
        x += dw + ds
        drawSevenSegmentDigit(digits[1], color, ghostBrush, x, 0f, dw, dh)
        x += dw + ds

        // Colon
        val dotSize = dw * 0.12f
        val colonCenterX = x + cw * 0.5f - dotSize * 0.5f
        drawRect(color, topLeft = Offset(colonCenterX, dh * 0.3f), size = Size(dotSize, dotSize))
        drawRect(color, topLeft = Offset(colonCenterX, dh * 0.63f), size = Size(dotSize, dotSize))
        x += cw + ds

        // Minute digits
        drawSevenSegmentDigit(digits[2], color, ghostBrush, x, 0f, dw, dh)
        x += dw + ds
        drawSevenSegmentDigit(digits[3], color, ghostBrush, x, 0f, dw, dh)
    }
}

/** 3x5 dot matrix patterns for digits 0-9. Each row is 3 bits wide (bit 2 = left, bit 0 = right). */
private val DOT_MATRIX_DIGITS = arrayOf(
    intArrayOf(0b111, 0b101, 0b101, 0b101, 0b111), // 0
    intArrayOf(0b010, 0b110, 0b010, 0b010, 0b010), // 1
    intArrayOf(0b111, 0b001, 0b111, 0b100, 0b111), // 2
    intArrayOf(0b111, 0b001, 0b111, 0b001, 0b111), // 3
    intArrayOf(0b101, 0b101, 0b111, 0b001, 0b001), // 4
    intArrayOf(0b111, 0b100, 0b111, 0b001, 0b111), // 5
    intArrayOf(0b111, 0b100, 0b111, 0b101, 0b111), // 6
    intArrayOf(0b111, 0b001, 0b010, 0b010, 0b010), // 7
    intArrayOf(0b111, 0b101, 0b111, 0b101, 0b111), // 8
    intArrayOf(0b111, 0b101, 0b111, 0b001, 0b111), // 9
)

/** Build a 17x5 boolean grid for "HH:MM" clock display.
 *  Layout: digit(3) + gap(1) + digit(3) + gap(1) + colon(1) + gap(1) + digit(3) + gap(1) + digit(3) = 17 */
private fun buildClockGrid(h1: Int, h2: Int, m1: Int, m2: Int): Array<BooleanArray> {
    val grid = Array(5) { BooleanArray(17) }
    fun placeDigit(digit: Int, colOffset: Int) {
        val p = DOT_MATRIX_DIGITS[digit.coerceIn(0, 9)]
        for (row in 0 until 5) for (col in 0 until 3) {
            grid[row][colOffset + col] = (p[row] shr (2 - col)) and 1 == 1
        }
    }
    placeDigit(h1, 0)    // cols 0-2
    placeDigit(h2, 4)    // cols 4-6
    grid[1][8] = true     // colon
    grid[3][8] = true
    placeDigit(m1, 10)   // cols 10-12
    placeDigit(m2, 14)   // cols 14-16
    return grid
}

/** General-purpose dot matrix grid. isDotFilled returns true=filled, false=outlined, null=no dot. */
@Composable
private fun MatrixGrid(
    cols: Int,
    rows: Int,
    color: Color,
    dotPitchDp: Dp,
    isDotFilled: (col: Int, row: Int) -> Boolean?,
    modifier: Modifier = Modifier
) {
    val dotSize = dotPitchDp * 0.65f
    val isEink = remember { com.github.gezimos.inkos.helper.system.DeviceHelper.isEinkDevice() }
    val ghostBrush = remember(color, isEink) {
        if (isEink) {
            val argb = color.toArgb()
            val tile = 3
            val bmp = android.graphics.Bitmap.createBitmap(tile, tile, android.graphics.Bitmap.Config.ARGB_8888)
            for (x in 0 until tile) for (y in 0 until tile) bmp.setPixel(x, y, 0)
            bmp.setPixel(1, 1, argb)
            androidx.compose.ui.graphics.ShaderBrush(
                android.graphics.BitmapShader(bmp, android.graphics.Shader.TileMode.REPEAT, android.graphics.Shader.TileMode.REPEAT)
            )
        } else {
            androidx.compose.ui.graphics.SolidColor(color.copy(alpha = 0.15f))
        }
    }
    Canvas(modifier = modifier.size(width = dotPitchDp * cols, height = dotPitchDp * rows)) {
        val pitch = dotPitchDp.toPx()
        val dRad = dotSize.toPx() / 2f
        for (row in 0 until rows) for (col in 0 until cols) {
            val filled = isDotFilled(col, row) ?: continue
            val cx = col * pitch + pitch / 2f
            val cy = row * pitch + pitch / 2f
            if (filled) {
                drawCircle(color, dRad, Offset(cx, cy))
            } else {
                drawCircle(brush = ghostBrush, radius = dRad, center = Offset(cx, cy))
            }
        }
    }
}

/** 17x5 dot matrix clock grid. */
@Composable
private fun MatrixClockGrid(
    clockText: String,
    color: Color,
    dotPitchDp: Dp,
    modifier: Modifier = Modifier
) {
    val hours = clockText.substringBefore(":").trim().padStart(2, '0')
    val minutes = clockText.substringAfter(":", "").trim().take(2).padStart(2, '0')
    val h1 = hours[0].digitToIntOrNull() ?: 0
    val h2 = hours[1].digitToIntOrNull() ?: 0
    val m1 = minutes[0].digitToIntOrNull() ?: 0
    val m2 = minutes[1].digitToIntOrNull() ?: 0
    val grid = remember(h1, h2, m1, m2) { buildClockGrid(h1, h2, m1, m2) }

    MatrixGrid(
        cols = 17, rows = 5, color = color, dotPitchDp = dotPitchDp,
        isDotFilled = { col, row -> grid[row][col] },
        modifier = modifier
    )
}

@Composable
private fun rowIconSize(fontSize: Float): Dp =
    with(LocalDensity.current) { fontSize.sp.toDp() }

@Composable
private fun WeatherConditionIcon(icon: Int?, color: Color, fontSize: Float) {
    if (icon == null) return
    Spacer(modifier = Modifier.width(4.dp))
    Icon(
        painter = painterResource(icon),
        contentDescription = null,
        tint = color,
        modifier = Modifier.requiredSize(rowIconSize(fontSize))
    )
}

@Composable
private fun BoxScope.FlipGlyph(digit: Char, paint: android.graphics.Paint, bounds: android.graphics.Rect, color: Color) {
    Canvas(modifier = Modifier.matchParentSize()) {
        val argb = color.toArgb()
        val x = size.width / 2f - bounds.exactCenterX()
        val y = size.height / 2f - bounds.exactCenterY()
        drawIntoCanvas { canvas ->
            paint.color = argb
            canvas.nativeCanvas.drawText(digit.toString(), x, y, paint)
        }
    }
}

@Composable
private fun FlipClockDigit(
    digit: Char,
    clockSize: Int,
    fontFamily: FontFamily,
    containerShape: RoundedCornerShape,
    borderColor: Color,
    bgColor: Color,
    textColor: Color,
    boxWidthDp: Dp,
    boxHeightDp: Dp,
    showCenterLine: Boolean = true,
    showBorder: Boolean = true
) {
    val density = LocalDensity.current
    val resolver = androidx.compose.ui.platform.LocalFontFamilyResolver.current
    val typeface = remember(fontFamily, resolver) {
        resolver.resolve(fontFamily).value as? android.graphics.Typeface
    }
    val textPx = with(density) { clockSize.sp.toPx() }
    val paint = remember(typeface, textPx) {
        android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            textSize = textPx
        }
    }
    val bounds = remember(paint, digit) {
        android.graphics.Rect().also { paint.getTextBounds(digit.toString(), 0, 1, it) }
    }
    Box(
        modifier = Modifier
            .size(boxWidthDp, boxHeightDp)
            .then(if (showBorder) Modifier.border(2.dp, borderColor, containerShape) else Modifier)
            .then(if (bgColor != Color.Transparent) Modifier.background(bgColor, containerShape) else Modifier)
            .clipToBounds(),
        contentAlignment = Alignment.Center
    ) {
        FlipGlyph(digit, paint, bounds, textColor)
        if (showCenterLine) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer(compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen)
                    .drawWithContent {
                        val lineH = with(density) { 2.dp.toPx() }.coerceAtLeast(1f)
                        val cy = size.height / 2f
                        drawIntoCanvas { canvas ->
                            canvas.save()
                            canvas.clipRect(
                                left = 0f,
                                top = cy - lineH / 2f,
                                right = size.width,
                                bottom = cy + lineH / 2f
                            )
                        }
                        drawRect(textColor)
                        drawContent()
                        drawIntoCanvas { canvas -> canvas.restore() }
                    },
                contentAlignment = Alignment.Center
            ) {
                FlipGlyph(digit, paint, bounds, bgColor)
            }
        }
    }
}

@Composable
internal fun HomeHeader(
    state: HomeUiRenderState,
    onClockClick: () -> Unit,
    onDateClick: () -> Unit,
    onBatteryClick: () -> Unit,
    onNotificationCountClick: () -> Unit,
    modifier: Modifier = Modifier,
    onWeatherClick: () -> Unit = {},
    onNextEventClick: () -> Unit = {},
    onLongPress: () -> Unit = {},
    isClockFocused: Boolean = false,
    isDateFocused: Boolean = false,
    selectedDateItem: Int = 0,
    showTextIslands: Boolean = false,
    showEditMode: Boolean = false,
    editOutline: EditOutline? = null,
    preview: Boolean = false
) {
    val context = LocalContext.current
    val editOutlineColor = Theme.colors.text.copy(alpha = 0.5f)
    val clockTypeface = remember(state.clockFont, state.clockCustomFontPath, state.fontWeights["clock"]) {
        state.clockFont.getFont(context, state.clockCustomFontPath, state.fontWeights["clock"])
    }
    val dateTypeface = remember(state.dateFont, state.dateCustomFontPath, state.fontWeights["date"]) {
        state.dateFont.getFont(context, state.dateCustomFontPath, state.fontWeights["date"])
    }
    val clockFontFamily = clockTypeface?.let { FontFamily(it) } ?: FontFamily.Default
    val dateFontFamily = dateTypeface?.let { FontFamily(it) } ?: FontFamily.Default
    val showWeatherItem = state.showWeather && state.weatherText != null
    val textAlign = when (state.clockAlignment) {
        0 -> TextAlign.Start
        2 -> TextAlign.End
        else -> TextAlign.Center
    }
    val dateRowAlign = when (state.dateAlignment) {
        0 -> Alignment.Start
        2 -> Alignment.End
        else -> Alignment.CenterHorizontally
    }
    val dateRowTextAlign = when (state.dateAlignment) {
        0 -> TextAlign.Start
        2 -> TextAlign.End
        else -> TextAlign.Center
    }
    val highlightColor = Theme.colors.text
    
    // Determine colors based on invert setting
    val islandBackgroundColor = if (state.textIslandsInverted) Theme.colors.background else Theme.colors.text
    val islandTextColor = if (state.textIslandsInverted) Theme.colors.text else Theme.colors.background
    val focusBackgroundColor = if (showTextIslands) (if (state.textIslandsInverted) Theme.colors.text else Theme.colors.background) else highlightColor
    val focusTextColor = if (showTextIslands) (if (state.textIslandsInverted) Theme.colors.background else Theme.colors.text) else Theme.colors.background
    val underlineFocus = HighlightHelper.isUnderline(state.highlightStyle)
    val focusUnderlineColor = if (showTextIslands) islandTextColor else Theme.colors.text
    val isClockFillFocused = isClockFocused && !underlineFocus
    val focusedDateItem = if (isDateFocused) dateRowItems(state).getOrNull(selectedDateItem) else null
    val clockUnderlined = isClockFocused && underlineFocus

    BoxWithConstraints(modifier = modifier.fillMaxWidth().wrapContentHeight()) {
        val maxWidthPx = constraints.maxWidth.toFloat()
        val textMeasurer = rememberTextMeasurer()
        val localDensity = LocalDensity.current
        val screenScale = rememberScreenScale()

        val effectiveClockSize = remember(
            state.clockStyle, state.clockSize, state.clockText, state.secondClockText,
            state.showSecondClock, clockFontFamily, maxWidthPx, screenScale
        ) {
            val s = (state.clockSize * screenScale).toInt()
            when (state.clockStyle) {
                3, 8 -> { // Round / Analog: diameter = clockSize * 4 dp
                    val diameterPx = s * 4f * localDensity.density
                    if (diameterPx <= maxWidthPx) s
                    else (s * maxWidthPx / diameterPx).toInt().coerceAtLeast(Constants.MIN_CLOCK_SIZE)
                }
                1 -> { // Flip: 4 boxes of ~clockSize*0.95dp + gaps
                    val totalPx = (s * 0.95f * 4 + 36) * localDensity.density
                    if (totalPx <= maxWidthPx) s
                    else (s * maxWidthPx / totalPx).toInt().coerceAtLeast(Constants.MIN_CLOCK_SIZE)
                }
                7 -> { // Stacked: hours over minutes
                    val singleWidth = textMeasurer.measure(
                        text = ClockDigits.tabular(state.clockText.substringBefore(":").padStart(2, '0'), ClockDigits.spacing(clockTypeface)),
                        style = TextStyle(fontSize = s.sp, fontFamily = clockFontFamily, fontFeatureSettings = TABULAR_DIGITS),
                        maxLines = 1
                    ).size.width
                    if (singleWidth <= maxWidthPx.toInt()) s
                    else (s * maxWidthPx / singleWidth).toInt().coerceAtLeast(Constants.MIN_CLOCK_SIZE)
                }
                else -> { // Default (0,2,6), Split (4), Horizontal (5)
                    val measureText = if (state.showSecondClock) {
                        state.clockText + "  /  " + state.secondClockText
                    } else state.clockText
                    val measured = textMeasurer.measure(
                        text = ClockDigits.tabular(measureText, ClockDigits.spacing(clockTypeface)),
                        style = TextStyle(fontSize = s.sp, fontFamily = clockFontFamily, fontFeatureSettings = TABULAR_DIGITS),
                        maxLines = 1
                    )
                    if (measured.size.width <= maxWidthPx.toInt()) s
                    else (s * maxWidthPx / measured.size.width).toInt().coerceAtLeast(Constants.MIN_CLOCK_SIZE)
                }
            }
        }

        val effectiveDateSize = remember(state.dateText, state.dateSize, dateFontFamily, maxWidthPx, screenScale) {
            val s = (state.dateSize * screenScale).toInt()
            if (state.dateText.isBlank()) s
            else {
                val measured = textMeasurer.measure(
                    text = state.dateText,
                    style = TextStyle(fontSize = s.sp, fontFamily = dateFontFamily),
                    maxLines = 1
                )
                if (measured.size.width <= maxWidthPx.toInt()) s
                else (s * maxWidthPx / measured.size.width).toInt().coerceAtLeast(8)
            }
        }

        @Suppress("NAME_SHADOWING")
        val state = state.copy(clockSize = effectiveClockSize, dateSize = effectiveDateSize)
        val scaledClockSize = if (state.clockStyle in intArrayOf(3, 8)) state.clockSize * 0.75f else state.clockSize.toFloat()
        val scaledDateSize = state.dateSize.toFloat()
        val clockTextPx = with(localDensity) { scaledClockSize.sp.toPx() }
        val hasTrailing = (!state.is24Hour && state.showAmPm && state.amPmText.isNotBlank()) || state.showSecondClock
        val ink = remember(clockTypeface, clockTextPx, state.clockText, hasTrailing) {
            clockInkBounds(state.clockText, clockTypeface, clockTextPx, hasTrailing)
        }

    val headerAlign = when (state.clockAlignment) {
        0 -> Alignment.Start
        2 -> Alignment.End
        else -> Alignment.CenterHorizontally
    }
    val unifiedHeader = !preview
    Column(
        modifier = if (unifiedHeader) {
            Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .longPressOverWidget(enabled = !showEditMode, onLongPress = onLongPress)
        } else Modifier.fillMaxWidth().wrapContentHeight(),
        horizontalAlignment = headerAlign
    ) {
            if (state.showClock) {
                Box(
                    modifier = Modifier
                        .editOutline(editOutline == EditOutline.Header, editOutlineColor)
                        .then(if (showEditMode) Modifier.clickableNoRipple(onClockClick) else Modifier)
                ) {
                val amPmLabels = remember { DateFormatSymbols(Locale.getDefault()).amPmStrings }
                val amLabel = amPmLabels.getOrNull(0) ?: "AM"
                val pmLabel = amPmLabels.getOrNull(1) ?: "PM"
                val amPmSize = if (state.clockSize > 0) (kotlin.math.max(10f, state.clockSize * 0.28f)).sp else 10.sp

                val clockPillRadius = (state.clockSize * 2).dp
                val bgShape = remember(state.textIslandsShape, clockPillRadius) {
                    ShapeHelper.getRoundedCornerShape(
                        textIslandsShape = state.textIslandsShape,
                        pillRadius = clockPillRadius
                    )
                }

                if (state.clockStyle == 3) {
                    val roundBgShape = remember { CircleShape }
                    val roundSizeDp = (state.clockSize * 4f).dp
                    val ringStrokeDp = 4.dp
                    val progress = run {
                        val hourPart = state.clockText.substringBefore(":").trim().toIntOrNull() ?: 0
                        val minutePart = state.clockText.substringAfter(":", "0").trim().take(2).toIntOrNull() ?: 0
                        val m = minutePart.coerceIn(0, 59)
                        val hour24 = if (state.is24Hour) {
                            hourPart.coerceIn(0, 23)
                        } else {
                            val h12 = hourPart.coerceIn(1, 12)
                            val isPm = state.amPmText.equals(pmLabel, ignoreCase = true)
                            if (isPm) if (h12 == 12) 12 else h12 + 12 else if (h12 == 12) 0 else h12
                        }
                        (hour24 * 60 + m) / (24f * 60f)
                    }
                    val roundTextColor = when {
                        isClockFillFocused && showTextIslands -> focusTextColor
                        isClockFillFocused -> Theme.colors.background
                        showTextIslands -> islandTextColor
                        else -> Theme.colors.text
                    }
                    Column(
                        modifier = Modifier
                            .wrapContentSize()
                            .then(
                                if (isClockFillFocused || showTextIslands) {
                                    val bgColor = when {
                                        isClockFillFocused && showTextIslands -> focusBackgroundColor
                                        isClockFillFocused -> highlightColor
                                        else -> islandBackgroundColor
                                    }
                                    Modifier.focusIsland(bgColor, roundBgShape, if (clockUnderlined) focusUnderlineColor else null).padding(8.dp)
                                } else if (clockUnderlined) {
                                    Modifier.underlineHighlight(focusUnderlineColor)
                                } else {
                                    Modifier
                                }
                            )
                            .clickableNoRipple(onClockClick),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier.size(roundSizeDp),
                            contentAlignment = Alignment.Center
                        ) {
                            val density = LocalDensity.current
                            Canvas(modifier = Modifier.matchParentSize()) {
                                val centerX = size.width / 2f
                                val centerY = size.height / 2f
                                val ringStrokePx = with(density) { ringStrokeDp.toPx() }
                                val arcRadiusPx = (size.minDimension / 2f) - ringStrokePx / 2f
                                val arcRect = Rect(
                                    left = centerX - arcRadiusPx,
                                    top = centerY - arcRadiusPx,
                                    right = centerX + arcRadiusPx,
                                    bottom = centerY + arcRadiusPx
                                )
                                drawCircle(
                                    color = roundTextColor.copy(alpha = 0.2f),
                                    radius = arcRadiusPx,
                                    center = Offset(centerX, centerY),
                                    style = Stroke(width = ringStrokePx)
                                )
                                drawArc(
                                    color = roundTextColor,
                                    startAngle = 270f,
                                    sweepAngle = progress * 360f,
                                    useCenter = false,
                                    topLeft = Offset(arcRect.left, arcRect.top),
                                    size = Size(arcRect.width, arcRect.height),
                                    style = Stroke(width = ringStrokePx)
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .wrapContentSize(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                val roundSmallSize = (state.clockSize * 0.45f).coerceAtLeast(10f)
                                if (state.showBattery || showWeatherItem) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        if (state.showBattery) {
                                            Row(
                                                modifier = Modifier.clickableNoRipple(onBatteryClick),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = state.batteryText,
                                                    style = TextStyle(
                                                        color = roundTextColor,
                                                        fontSize = roundSmallSize.sp,
                                                        fontFamily = dateFontFamily,
                                                        lineHeight = roundSmallSize.sp
                                                    ),
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 1
                                                )
                                                if (state.isCharging && !state.hideRowIcons) {
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Icon(
                                                        painter = painterResource(R.drawable.ic_row_bolt),
                                                        contentDescription = stringResource(R.string.cd_charging),
                                                        tint = roundTextColor,
                                                        modifier = Modifier.requiredSize(rowIconSize(roundSmallSize))
                                                    )
                                                }
                                            }
                                        }
                                        if (showWeatherItem) {
                                            if (state.showBattery) {
                                                Text(
                                                    text = " · ",
                                                    style = TextStyle(
                                                        color = roundTextColor,
                                                        fontSize = roundSmallSize.sp,
                                                        fontFamily = dateFontFamily,
                                                        lineHeight = roundSmallSize.sp
                                                    ),
                                                    maxLines = 1
                                                )
                                            }
                                            Row(
                                                modifier = Modifier.clickableNoRipple(onWeatherClick),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = state.weatherText.orEmpty(),
                                                    style = TextStyle(
                                                        color = roundTextColor,
                                                        fontSize = roundSmallSize.sp,
                                                        fontFamily = dateFontFamily,
                                                        lineHeight = roundSmallSize.sp
                                                    ),
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 1
                                                )
                                                WeatherConditionIcon(state.weatherIcon.takeUnless { state.hideRowIcons }, roundTextColor, roundSmallSize)
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height((state.clockSize * 0.12f).dp))
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickableNoRipple(onClockClick),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = rememberTabularClockText(state.clockText, clockTypeface),
                                        style = TextStyle(
                                            color = roundTextColor,
                                            fontSize = scaledClockSize.sp,
                                            fontFamily = clockFontFamily, fontFeatureSettings = TABULAR_DIGITS,
                                            lineHeight = scaledClockSize.sp
                                        ),
                                        textAlign = TextAlign.Center,
                                        maxLines = 1
                                    )
                                }
                                if (state.showDate && state.dateText.isNotBlank()) {
                                    Spacer(modifier = Modifier.height((state.clockSize * 0.12f).dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickableNoRipple(onDateClick),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = state.dateText,
                                            style = TextStyle(
                                                color = roundTextColor.copy(alpha = 0.9f),
                                                fontSize = roundSmallSize.sp,
                                                fontFamily = dateFontFamily,
                                                lineHeight = roundSmallSize.sp
                                            ),
                                            textAlign = TextAlign.Center,
                                            maxLines = 1
                                        )
                                    }
                                }
                                if (state.showNotificationCount) {
                                    Spacer(modifier = Modifier.height((state.clockSize * 0.12f).dp))
                                    Row(
                                        modifier = Modifier.clickableNoRipple(onNotificationCountClick),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = "${state.notificationCount}",
                                            style = TextStyle(
                                                color = roundTextColor,
                                                fontSize = roundSmallSize.sp,
                                                fontFamily = dateFontFamily,
                                                lineHeight = roundSmallSize.sp
                                            ),
                                            textAlign = TextAlign.Center,
                                            maxLines = 1
                                        )
                                        if (!state.hideRowIcons) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(
                                                painter = painterResource(R.drawable.ic_row_bell),
                                                contentDescription = stringResource(R.string.cd_notifications),
                                                tint = roundTextColor,
                                                modifier = Modifier.requiredSize(rowIconSize(roundSmallSize))
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else if (state.clockStyle == 1) {
                    val hoursPart = state.clockText.substringBefore(":").trim()
                    val minutesPart = state.clockText.substringAfter(":", "").trim().take(2)
                    val hoursPadded = hoursPart.padStart(2, '0').take(2)
                    val minutesPadded = minutesPart.padStart(2, '0').take(2)
                    val digitGap = 6.dp
                    val flipBoxWidth = (state.clockSize * 0.95f).dp
                    val flipBoxHeight = (state.clockSize * 1.35f).dp
                    val flipContainerShape = remember(state.textIslandsShape) {
                        val effectiveShape = if (state.textIslandsShape == 0) 1 else state.textIslandsShape
                        ShapeHelper.getRoundedCornerShape(
                            textIslandsShape = effectiveShape,
                            pillRadius = minOf(flipBoxWidth, flipBoxHeight) / 2,
                            roundedRadius = 8.dp
                        )
                    }
                    val flipBgColor = when {
                        isClockFillFocused && showTextIslands -> focusBackgroundColor
                        isClockFillFocused -> highlightColor
                        showTextIslands -> islandBackgroundColor
                        else -> Theme.colors.text
                    }
                    val flipTextColor = when {
                        isClockFillFocused && showTextIslands -> focusTextColor
                        isClockFillFocused -> Theme.colors.background
                        showTextIslands -> islandTextColor
                        else -> Theme.colors.background
                    }
                    val flipBorderColor = when {
                        isClockFillFocused && showTextIslands -> focusTextColor
                        isClockFillFocused -> Theme.colors.background
                        showTextIslands -> islandTextColor
                        else -> Theme.colors.text
                    }
                    val flipOutsideColor = Theme.colors.text
                    Row(
                        modifier = Modifier
                            .wrapContentSize()
                            .then(if (clockUnderlined) Modifier.underlineHighlight(focusUnderlineColor) else Modifier)
                            .clickableNoRipple(onClockClick),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box {
                            FlipClockDigit(
                                digit = hoursPadded.getOrElse(0) { '0' },
                                clockSize = state.clockSize,
                                fontFamily = clockFontFamily,
                                containerShape = flipContainerShape,
                                borderColor = flipBorderColor,
                                bgColor = flipBgColor,
                                textColor = flipTextColor,
                                boxWidthDp = flipBoxWidth,
                                boxHeightDp = flipBoxHeight,
                                showCenterLine = true,
                                showBorder = false
                            )
                            if (!state.is24Hour && state.showAmPm && state.amPmText.isNotBlank()) {
                                val activeLabel = if (state.amPmText.equals(amLabel, ignoreCase = true)) amLabel else pmLabel
                                Text(
                                    text = activeLabel,
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(start = 4.dp, top = 4.dp),
                                    style = TextStyle(
                                        color = flipTextColor,
                                        fontSize = (scaledClockSize * 0.2f).sp,
                                        fontFamily = clockFontFamily, fontFeatureSettings = TABULAR_DIGITS,
                                        lineHeight = (scaledClockSize * 0.2f).sp
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(digitGap))
                        FlipClockDigit(
                            digit = hoursPadded.getOrElse(1) { '0' },
                            clockSize = state.clockSize,
                            fontFamily = clockFontFamily,
                            containerShape = flipContainerShape,
                            borderColor = flipBorderColor,
                            bgColor = flipBgColor,
                            textColor = flipTextColor,

                            boxWidthDp = flipBoxWidth,
                            boxHeightDp = flipBoxHeight,
                            showCenterLine = true,
                            showBorder = false
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = ":",
                            style = TextStyle(
                                color = flipOutsideColor,
                                fontSize = scaledClockSize.sp,
                                fontFamily = clockFontFamily, fontFeatureSettings = TABULAR_DIGITS,
                                lineHeight = scaledClockSize.sp
                            ),
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        FlipClockDigit(
                            digit = minutesPadded.getOrElse(0) { '0' },
                            clockSize = state.clockSize,
                            fontFamily = clockFontFamily,
                            containerShape = flipContainerShape,
                            borderColor = flipBorderColor,
                            bgColor = flipBgColor,
                            textColor = flipTextColor,

                            boxWidthDp = flipBoxWidth,
                            boxHeightDp = flipBoxHeight,
                            showCenterLine = true,
                            showBorder = false
                        )
                        Spacer(modifier = Modifier.width(digitGap))
                        FlipClockDigit(
                            digit = minutesPadded.getOrElse(1) { '0' },
                            clockSize = state.clockSize,
                            fontFamily = clockFontFamily,
                            containerShape = flipContainerShape,
                            borderColor = flipBorderColor,
                            bgColor = flipBgColor,
                            textColor = flipTextColor,

                            boxWidthDp = flipBoxWidth,
                            boxHeightDp = flipBoxHeight,
                            showCenterLine = true,
                            showBorder = false
                        )
                    }
                } else if (state.clockStyle == 4) {
                    val splitHours = state.clockText.substringBefore(":").trim()
                    val splitMinutes = state.clockText.substringAfter(":", "").trim().take(2)
                    val splitSmallSize = (state.clockSize * 0.35f).coerceAtLeast(14f)
                    val splitColor = when {
                        isClockFillFocused && showTextIslands -> focusTextColor
                        isClockFillFocused -> Theme.colors.background
                        showTextIslands -> islandTextColor
                        else -> Theme.colors.text
                    }
                    val splitContentHeight = (state.clockSize * 1.1f).dp + 4.dp + (splitSmallSize * 0.9f).dp
                    val splitLineHeight = splitContentHeight + 16.dp
                    val splitBlockAlignment = when (state.clockAlignment) {
                        0 -> Alignment.CenterStart
                        2 -> Alignment.CenterEnd
                        else -> Alignment.Center
                    }
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = splitBlockAlignment
                    ) {
                        Row(
                            modifier = Modifier
                                .then(
                                    if (isClockFillFocused || showTextIslands) {
                                        val bgColor = when {
                                            isClockFillFocused && showTextIslands -> focusBackgroundColor
                                            isClockFillFocused -> highlightColor
                                            else -> islandBackgroundColor
                                        }
                                        Modifier.focusIsland(bgColor, bgShape, if (clockUnderlined) focusUnderlineColor else null).padding(vertical = 4.dp, horizontal = 12.dp)
                                    } else if (clockUnderlined) {
                                        Modifier.underlineHighlight(focusUnderlineColor)
                                    } else {
                                        Modifier
                                    }
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                        Column(horizontalAlignment = Alignment.End) {
                                Box(modifier = Modifier.clickableNoRipple(onClockClick)) {
                                    Text(
                                        text = rememberTabularClockText(splitHours, clockTypeface),
                                        style = TextStyle(color = splitColor, fontSize = scaledClockSize.sp, fontFamily = clockFontFamily, fontFeatureSettings = TABULAR_DIGITS, lineHeight = scaledClockSize.sp),
                                        maxLines = 1
                                    )
                                }
                                if (state.showDate && state.dateText.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Box(modifier = Modifier.clickableNoRipple(onDateClick)) {
                                        Text(
                                            text = state.dateText,
                                            style = TextStyle(color = splitColor, fontSize = splitSmallSize.sp, fontFamily = dateFontFamily, lineHeight = splitSmallSize.sp),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        Spacer(modifier = Modifier.width(12.dp.scaled(screenScale)))
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(splitLineHeight)
                                .background(splitColor)
                        )
                        Spacer(modifier = Modifier.width(12.dp.scaled(screenScale)))
                        Column(horizontalAlignment = Alignment.Start) {
                                Box(modifier = Modifier.clickableNoRipple(onClockClick)) {
                                    Text(
                                        text = rememberTabularClockText(splitMinutes, clockTypeface),
                                        style = TextStyle(color = splitColor, fontSize = scaledClockSize.sp, fontFamily = clockFontFamily, fontFeatureSettings = TABULAR_DIGITS, lineHeight = scaledClockSize.sp),
                                        maxLines = 1
                                    )
                                }
                                if (state.showBattery || showWeatherItem || state.showNotificationCount) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Start
                                    ) {
                                        if (state.showBattery) {
                                            Row(
                                                modifier = Modifier
                                                    .clickableNoRipple(onBatteryClick),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = state.batteryText,
                                                    style = TextStyle(color = splitColor, fontSize = splitSmallSize.sp, fontFamily = dateFontFamily),
                                                    maxLines = 1
                                                )
                                                if (state.isCharging && !state.hideRowIcons) {
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Icon(painterResource(R.drawable.ic_row_bolt), contentDescription = stringResource(R.string.cd_charging), tint = splitColor, modifier = Modifier.requiredSize(rowIconSize(splitSmallSize)))
                                                }
                                            }
                                        }
                                        if (showWeatherItem) {
                                            if (state.showBattery) Text(text = " · ", style = TextStyle(color = splitColor, fontSize = splitSmallSize.sp), maxLines = 1)
                                            Row(
                                                modifier = Modifier.clickableNoRipple(onWeatherClick),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = state.weatherText.orEmpty(),
                                                    style = TextStyle(color = splitColor, fontSize = splitSmallSize.sp, fontFamily = dateFontFamily),
                                                    maxLines = 1
                                                )
                                                WeatherConditionIcon(state.weatherIcon.takeUnless { state.hideRowIcons }, splitColor, splitSmallSize)
                                            }
                                        }
                                        if (state.showNotificationCount && (state.showBattery || showWeatherItem)) {
                                            Text(text = " · ", style = TextStyle(color = splitColor, fontSize = splitSmallSize.sp), maxLines = 1)
                                        }
                                        if (state.showNotificationCount) {
                                        Row(
                                            modifier = Modifier
                                                .clickableNoRipple(onNotificationCountClick),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${state.notificationCount}",
                                                style = TextStyle(color = splitColor, fontSize = splitSmallSize.sp, fontFamily = dateFontFamily),
                                                maxLines = 1
                                            )
                                            if (!state.hideRowIcons) {
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Icon(painterResource(R.drawable.ic_row_bell), contentDescription = stringResource(R.string.cd_notifications), tint = splitColor, modifier = Modifier.requiredSize(rowIconSize(splitSmallSize)))
                                            }
                                        }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else if (state.clockStyle == 5) {
                    val horizSmallSize = (state.clockSize * 0.35f).coerceAtLeast(14f)
                    val horizColor = when {
                        isClockFillFocused && showTextIslands -> focusTextColor
                        isClockFillFocused -> Theme.colors.background
                        showTextIslands -> islandTextColor
                        else -> Theme.colors.text
                    }
                    val horizDateColumnAlign = if (state.clockAlignment == 2) Alignment.End else Alignment.Start
                    val horizDateRowArrangement = if (state.clockAlignment == 2) Arrangement.End else Arrangement.Start
                    val horizDateTextAlign = if (state.clockAlignment == 2) TextAlign.End else TextAlign.Start
                    val horizDateColumn = @Composable {
                        Column(
                            modifier = Modifier.width(androidx.compose.foundation.layout.IntrinsicSize.Max),
                            horizontalAlignment = horizDateColumnAlign
                        ) {
                            if (state.showDate && state.dateText.isNotBlank()) {
                                Box(modifier = Modifier.clickableNoRipple(onDateClick)) {
                                    Text(
                                        text = state.dateText,
                                        style = TextStyle(color = horizColor, fontSize = horizSmallSize.sp, fontFamily = dateFontFamily, lineHeight = horizSmallSize.sp),
                                        textAlign = horizDateTextAlign,
                                        maxLines = 1
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(2.dp)
                                        .background(horizColor)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = horizDateRowArrangement
                                ) {
                                    if (state.showBattery) {
                                        Row(
                                            modifier = Modifier
                                                .clickableNoRipple(onBatteryClick),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = state.batteryText,
                                                style = TextStyle(color = horizColor, fontSize = horizSmallSize.sp, fontFamily = dateFontFamily),
                                                textAlign = horizDateTextAlign,
                                                maxLines = 1
                                            )
                                            if (state.isCharging && !state.hideRowIcons) {
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Icon(painterResource(R.drawable.ic_row_bolt), contentDescription = stringResource(R.string.cd_charging), tint = horizColor, modifier = Modifier.requiredSize(rowIconSize(horizSmallSize)))
                                            }
                                        }
                                    }
                                    if (showWeatherItem) {
                                        if (state.showBattery) Text(text = " · ", style = TextStyle(color = horizColor, fontSize = horizSmallSize.sp), maxLines = 1)
                                        Row(
                                            modifier = Modifier.clickableNoRipple(onWeatherClick),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = state.weatherText.orEmpty(),
                                                style = TextStyle(color = horizColor, fontSize = horizSmallSize.sp, fontFamily = dateFontFamily),
                                                textAlign = horizDateTextAlign,
                                                maxLines = 1
                                            )
                                            WeatherConditionIcon(state.weatherIcon.takeUnless { state.hideRowIcons }, horizColor, horizSmallSize)
                                        }
                                    }
                                    if (state.showNotificationCount && (state.showBattery || showWeatherItem)) {
                                        Text(text = " · ", style = TextStyle(color = horizColor, fontSize = horizSmallSize.sp), maxLines = 1)
                                    }
                                    if (state.showNotificationCount) {
                                        Row(
                                            modifier = Modifier
                                                .clickableNoRipple(onNotificationCountClick),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${state.notificationCount}",
                                                style = TextStyle(color = horizColor, fontSize = horizSmallSize.sp, fontFamily = dateFontFamily),
                                                textAlign = horizDateTextAlign,
                                                maxLines = 1
                                            )
                                            if (!state.hideRowIcons) {
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Icon(painterResource(R.drawable.ic_row_bell), contentDescription = stringResource(R.string.cd_notifications), tint = horizColor, modifier = Modifier.requiredSize(rowIconSize(horizSmallSize)))
                                            }
                                        }
                                    }
                                }
                        }
                    }
                    val horizTimeBlock = @Composable {
                        Box(modifier = Modifier.clickableNoRipple(onClockClick)) {
                            Text(
                                text = rememberTabularClockText(state.clockText, clockTypeface),
                                style = TextStyle(color = horizColor, fontSize = scaledClockSize.sp, fontFamily = clockFontFamily, lineHeight = scaledClockSize.sp, fontFeatureSettings = TABULAR_DIGITS),
                                maxLines = 1
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .wrapContentSize()
                            .then(
                                if (isClockFillFocused || showTextIslands) {
                                    val bgColor = when {
                                        isClockFillFocused && showTextIslands -> focusBackgroundColor
                                        isClockFillFocused -> highlightColor
                                        else -> islandBackgroundColor
                                    }
                                    Modifier.focusIsland(bgColor, bgShape, if (clockUnderlined) focusUnderlineColor else null).padding(8.dp)
                                } else if (clockUnderlined) {
                                    Modifier.underlineHighlight(focusUnderlineColor)
                                } else {
                                    Modifier
                                }
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start
                    ) {
                        if (state.clockAlignment == 2) {
                            horizDateColumn()
                            Spacer(modifier = Modifier.width(20.dp.scaled(screenScale)))
                            horizTimeBlock()
                        } else {
                            horizTimeBlock()
                            Spacer(modifier = Modifier.width(20.dp.scaled(screenScale)))
                            horizDateColumn()
                        }
                    }
                } else if (state.clockStyle == 7) {
                    val stackedHours = state.clockText.substringBefore(":").trim().padStart(2, '0').take(2)
                    val stackedMinutes = state.clockText.substringAfter(":", "").trim().take(2).padStart(2, '0')
                    val stackedColor = when {
                        isClockFillFocused && showTextIslands -> focusTextColor
                        isClockFillFocused -> Theme.colors.background
                        showTextIslands -> islandTextColor
                        else -> Theme.colors.text
                    }
                    val stackedBgModifier = when {
                        isClockFillFocused && showTextIslands -> Modifier.focusIsland(focusBackgroundColor, bgShape, null).padding(horizontal = 8.dp, vertical = 4.dp)

                        isClockFillFocused -> Modifier.focusIsland(highlightColor, bgShape, null).padding(horizontal = 8.dp, vertical = 4.dp)

                        showTextIslands -> Modifier.focusIsland(islandBackgroundColor, bgShape, if (clockUnderlined) focusUnderlineColor else null).padding(horizontal = 8.dp, vertical = 4.dp)

                        clockUnderlined -> Modifier.underlineHighlight(focusUnderlineColor)
                        else -> Modifier
                    }

                    val stackedTextStyle = TextStyle(
                        color = stackedColor,
                        fontSize = scaledClockSize.sp,
                        fontFamily = clockFontFamily, fontFeatureSettings = TABULAR_DIGITS,
                        lineHeight = scaledClockSize.sp,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                        lineHeightStyle = LineHeightStyle(
                            alignment = LineHeightStyle.Alignment.Center,
                            trim = LineHeightStyle.Trim.Both
                        )
                    )

                    @Composable
                    fun StackedClock(hours: String, minutes: String) {
                        Text(
                            text = rememberTabularClockText("$hours\n$minutes", clockTypeface),
                            style = stackedTextStyle,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.trimBelowBaseline(ink.bottom)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .wrapContentSize()
                            .then(stackedBgModifier)
                            .clickableNoRipple(onClockClick)
                    ) {
                        StackedClock(stackedHours, stackedMinutes)
                    }
                } else if (state.clockStyle == 8) {
                    val analogSizeDp = (state.clockSize * 4f).dp
                    val analogStrokeDp = 2.dp
                    val hourHandWidth = 4.dp
                    val minuteHandWidth = 2.dp
                    val centerDotRadius = 4.dp
                    val hourAngle = run {
                        val hourPart = state.clockText.substringBefore(":").trim().toIntOrNull() ?: 0
                        val minutePart = state.clockText.substringAfter(":", "0").trim().take(2).toIntOrNull() ?: 0
                        val m = minutePart.coerceIn(0, 59)
                        val hour12 = if (state.is24Hour) {
                            hourPart.coerceIn(0, 23) % 12
                        } else {
                            val h = hourPart.coerceIn(1, 12)
                            if (h == 12) 0 else h
                        }
                        (hour12 + m / 60f) * 30f
                    }
                    val minuteAngle = run {
                        val minutePart = state.clockText.substringAfter(":", "0").trim().take(2).toIntOrNull() ?: 0
                        minutePart.coerceIn(0, 59) * 6f
                    }
                    val analogColor = when {
                        isClockFillFocused && showTextIslands -> focusTextColor
                        isClockFillFocused -> Theme.colors.background
                        showTextIslands -> islandTextColor
                        else -> Theme.colors.text
                    }
                    Column(
                        modifier = Modifier
                            .wrapContentSize()
                            .then(
                                if (isClockFillFocused || showTextIslands) {
                                    val bgColor = when {
                                        isClockFillFocused && showTextIslands -> focusBackgroundColor
                                        isClockFillFocused -> highlightColor
                                        else -> islandBackgroundColor
                                    }
                                    Modifier.focusIsland(bgColor, remember { CircleShape }, if (clockUnderlined) focusUnderlineColor else null).padding(8.dp)
                                } else if (clockUnderlined) {
                                    Modifier.underlineHighlight(focusUnderlineColor)
                                } else {
                                    Modifier
                                }
                            )
                            .clickableNoRipple(onClockClick),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier.size(analogSizeDp),
                            contentAlignment = Alignment.Center
                        ) {
                            val density = LocalDensity.current
                            Canvas(modifier = Modifier.matchParentSize()) {
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val strokePx = with(density) { analogStrokeDp.toPx() }
                                val radius = (size.minDimension / 2f) - strokePx

                                // Circle outline
                                drawCircle(
                                    color = analogColor,
                                    radius = radius,
                                    center = Offset(cx, cy),
                                    style = Stroke(width = strokePx)
                                )

                                // Hour hand (55% of radius, thick)
                                val hourLen = radius * 0.55f
                                val hourRad = Math.toRadians((hourAngle - 90f).toDouble())
                                val hourEndX = cx + (hourLen * cos(hourRad)).toFloat()
                                val hourEndY = cy + (hourLen * sin(hourRad)).toFloat()
                                drawLine(
                                    color = analogColor,
                                    start = Offset(cx, cy),
                                    end = Offset(hourEndX, hourEndY),
                                    strokeWidth = with(density) { hourHandWidth.toPx() },
                                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                                )

                                // Minute hand (80% of radius, thinner)
                                val minLen = radius * 0.80f
                                val minRad = Math.toRadians((minuteAngle - 90f).toDouble())
                                val minEndX = cx + (minLen * cos(minRad)).toFloat()
                                val minEndY = cy + (minLen * sin(minRad)).toFloat()
                                drawLine(
                                    color = analogColor,
                                    start = Offset(cx, cy),
                                    end = Offset(minEndX, minEndY),
                                    strokeWidth = with(density) { minuteHandWidth.toPx() },
                                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                                )

                                // Center dot
                                drawCircle(
                                    color = analogColor,
                                    radius = with(density) { centerDotRadius.toPx() },
                                    center = Offset(cx, cy)
                                )
                            }
                        }

                    }
                } else if (state.clockStyle == 9) {
                    val digitalColor = when {
                        isClockFillFocused && showTextIslands -> focusTextColor
                        isClockFillFocused -> Theme.colors.background
                        showTextIslands -> islandTextColor
                        else -> Theme.colors.text
                    }
                    val digitalSizeDp = (state.clockSize * 1.8f).dp
                    Box(
                        modifier = Modifier
                            .wrapContentSize()
                            .then(
                                when {
                                    isClockFillFocused && showTextIslands -> Modifier.focusIsland(focusBackgroundColor, bgShape, null).padding(horizontal = 12.dp, vertical = 8.dp)

                                    isClockFillFocused -> Modifier.focusIsland(highlightColor, bgShape, null).padding(horizontal = 12.dp, vertical = 8.dp)

                                    showTextIslands -> Modifier.focusIsland(islandBackgroundColor, bgShape, if (clockUnderlined) focusUnderlineColor else null).padding(horizontal = 12.dp, vertical = 8.dp)

                                    clockUnderlined -> Modifier.underlineHighlight(focusUnderlineColor)
                                    else -> Modifier
                                }
                            )
                            .clickableNoRipple(onClockClick)
                    ) {
                        SevenSegmentClock(
                            clockText = state.clockText,
                            color = digitalColor,
                            sizeDp = digitalSizeDp
                        )
                    }
                } else if (state.clockStyle == 10) {
                    val matrixColor = when {
                        isClockFillFocused && showTextIslands -> focusTextColor
                        isClockFillFocused -> Theme.colors.background
                        showTextIslands -> islandTextColor
                        else -> Theme.colors.text
                    }
                    val matrixDotPitch = (state.clockSize * 0.22f).dp
                    val matrixBgMod = when {
                        isClockFillFocused && showTextIslands -> Modifier.focusIsland(focusBackgroundColor, bgShape, null).padding(horizontal = 8.dp, vertical = 6.dp)

                        isClockFillFocused -> Modifier.focusIsland(highlightColor, bgShape, null).padding(horizontal = 8.dp, vertical = 6.dp)

                        showTextIslands -> Modifier.focusIsland(islandBackgroundColor, bgShape, if (clockUnderlined) focusUnderlineColor else null).padding(horizontal = 8.dp, vertical = 6.dp)

                        clockUnderlined -> Modifier.underlineHighlight(focusUnderlineColor)
                        else -> Modifier
                    }
                    Row(
                        modifier = Modifier
                            .wrapContentSize()
                            .then(matrixBgMod),
                        verticalAlignment = Alignment.Top
                    ) {
                        MatrixClockGrid(
                            clockText = state.clockText, color = matrixColor, dotPitchDp = matrixDotPitch,
                            modifier = Modifier.clickableNoRipple(onClockClick)
                        )
                    }
                } else {
                    // Default (0), Box Solid (2), Box Outline (6)
                    val isBoxSolid = state.clockStyle == 2
                    val isBoxOutline = state.clockStyle == 6
                    val defaultTextColor = when {
                        isClockFillFocused && showTextIslands -> focusTextColor
                        isClockFillFocused -> Theme.colors.background
                        isBoxSolid -> Theme.colors.background
                        showTextIslands -> islandTextColor
                        else -> Theme.colors.text
                    }
                    val isBoxed = isBoxSolid || isBoxOutline
                    val boxPad = 16.dp
                    var mainTextTop by remember { mutableFloatStateOf(0f) }
                    var mainBaseline by remember { mutableFloatStateOf(0f) }
                    Row(
                        modifier = Modifier
                            .wrapContentSize()
                            .then(
                                when {
                                    isClockFillFocused && !isBoxed && showTextIslands -> {
                                        Modifier.focusIsland(focusBackgroundColor, bgShape, if (clockUnderlined) focusUnderlineColor else null).padding(horizontal = 12.dp)
                                    }
                                    isClockFillFocused && !isBoxed -> {
                                        Modifier.inkHighlight(
                                            color = highlightColor,
                                            shape = bgShape,
                                            top = { mainTextTop + mainBaseline + ink.top },
                                            bottom = { mainTextTop + mainBaseline + ink.bottom },
                                            padH = 10.dp,
                                            padV = 8.dp
                                        )
                                    }
                                    isClockFillFocused || (isBoxSolid && showTextIslands) -> {
                                        val bgColor = when {
                                            isClockFillFocused && showTextIslands -> focusBackgroundColor
                                            isClockFillFocused -> highlightColor
                                            else -> islandBackgroundColor
                                        }
                                        Modifier.focusIsland(bgColor, bgShape, if (clockUnderlined) focusUnderlineColor else null).padding(horizontal = boxPad)
                                    }
                                    clockUnderlined && !isBoxSolid && !isBoxOutline -> Modifier.underlineHighlight(focusUnderlineColor)
                                    isBoxSolid -> {
                                        Modifier.background(Theme.colors.text, bgShape).padding(horizontal = boxPad)
                                    }
                                    isBoxOutline && showTextIslands -> {
                                        Modifier.background(islandBackgroundColor, bgShape)
                                            .border(width = 2.dp, color = islandTextColor, shape = bgShape)
                                            .padding(horizontal = boxPad)
                                    }
                                    isBoxOutline -> {
                                        Modifier.border(width = 2.dp, color = Theme.colors.text, shape = bgShape).padding(horizontal = boxPad)
                                    }
                                    showTextIslands -> {
                                        Modifier.background(islandBackgroundColor, bgShape).padding(horizontal = 12.dp)
                                    }
                                    else -> Modifier
                                }
                            )
                            .clickableNoRipple(onClockClick),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = rememberTabularClockText(state.clockText, clockTypeface),
                            onTextLayout = { mainBaseline = it.firstBaseline },
                            modifier = Modifier
                                .onPlaced { mainTextTop = it.positionInParent().y }
                                .wrapContentHeight()
                                .then(
                                    when {
                                        isBoxed -> Modifier.inkPadding(ink, boxPad)
                                        showTextIslands -> Modifier.inkPadding(ink, 8.dp)
                                        else -> Modifier.trimBelowBaseline(ink.bottom)
                                    }
                                ),
                            style = TextStyle(
                                color = defaultTextColor,
                                fontSize = scaledClockSize.sp,
                                fontFamily = clockFontFamily,
                                lineHeight = scaledClockSize.sp,
                                fontFeatureSettings = TABULAR_DIGITS
                            ),
                            maxLines = 1,
                            textAlign = textAlign
                        )

                        if (!state.is24Hour && state.showAmPm && state.amPmText.isNotBlank()) {
                            Spacer(modifier = Modifier.width(8.dp))
                            val activeLabel = if (state.amPmText.equals(amLabel, ignoreCase = true)) amLabel else pmLabel
                            Text(
                                text = activeLabel,
                                modifier = Modifier
                                    .align(Alignment.CenterVertically)
                                    .wrapContentHeight(),
                                style = TextStyle(
                                    color = defaultTextColor,
                                    fontSize = amPmSize,
                                    fontFamily = clockFontFamily, fontFeatureSettings = TABULAR_DIGITS,
                                    lineHeight = amPmSize
                                ),
                                maxLines = 1
                            )
                        }

                        if (state.showSecondClock) {
                            Spacer(modifier = Modifier.width(12.dp.scaled(screenScale)))
                            Text(
                                text = "/",
                                modifier = Modifier.wrapContentHeight(),
                                style = TextStyle(
                                    color = defaultTextColor.copy(alpha = 0.9f),
                                    fontSize = (scaledClockSize * 0.5f).sp,
                                    fontFamily = clockFontFamily, fontFeatureSettings = TABULAR_DIGITS,
                                    lineHeight = (scaledClockSize * 0.5f).sp
                                ),
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = rememberTabularClockText(state.secondClockText, clockTypeface),
                                style = TextStyle(
                                    color = defaultTextColor,
                                    fontSize = scaledClockSize.sp,
                                    fontFamily = clockFontFamily,
                                    lineHeight = scaledClockSize.sp,
                                    fontFeatureSettings = TABULAR_DIGITS
                                ),
                                modifier = Modifier.trimBelowBaseline(ink.bottom),
                                maxLines = 1
                            )

                            if (!state.is24Hour && state.showAmPm && state.secondAmPmText.isNotBlank()) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = state.secondAmPmText,
                                    modifier = Modifier
                                        .align(Alignment.CenterVertically)
                                        .wrapContentHeight(),
                                    style = TextStyle(
                                        color = defaultTextColor,
                                        fontSize = amPmSize,
                                        fontFamily = clockFontFamily, fontFeatureSettings = TABULAR_DIGITS,
                                        lineHeight = amPmSize
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
                if (showEditMode && ClockStyles.hasBuiltInDate(state.clockStyle)) {
                    Box(modifier = Modifier.matchParentSize().clickableNoRipple(onClockClick))
                }
                }
            }
        val showsDateRow = state.showDateRow && (state.showDate || state.showBattery || showWeatherItem || state.showNotificationCount || state.dateRowMode != DateRowMode.ITEMS) && !ClockStyles.hasBuiltInDate(state.clockStyle)
        if (showsDateRow && state.showClock) Spacer(modifier = Modifier.height(state.dateGap.dp.scaled(screenScale)))
        if (showsDateRow) {
            val rowMode = state.dateRowMode
            val infoOnOwnRow = state.dateRowTwoLines || rowMode != DateRowMode.ITEMS
            val datePx = with(localDensity) { scaledDateSize.sp.toPx() }
            val firstLineText = if (state.showDate) state.dateText else "0123456789"
            val dateTrim = remember(dateTypeface, datePx, firstLineText, infoOnOwnRow) {
                dateRowTrim(firstLineText, dateTypeface, datePx, if (infoOnOwnRow) datePx * 0.65f else datePx)
            }
            val bgShape = remember(state.textIslandsShape) {
                ShapeHelper.getRoundedCornerShape(
                    textIslandsShape = state.textIslandsShape,
                    pillRadius = 50.dp
                )
            }
            val dateItemPadPx = with(localDensity) { 4.dp.toPx() }
            val themeTextColor = Theme.colors.text
            val themeBackgroundColor = Theme.colors.background
            fun dateItemColor(item: DateRowItem?): Color = when {
                item != null && item == focusedDateItem && !underlineFocus && showTextIslands -> focusTextColor
                item != null && item == focusedDateItem && !underlineFocus -> themeBackgroundColor
                showTextIslands -> islandTextColor
                else -> themeTextColor
            }
            fun Modifier.dateItemFocus(item: DateRowItem): Modifier {
                if (item != focusedDateItem) return this
                if (underlineFocus) return this.underlineHighlight(focusUnderlineColor)
                val fill = if (showTextIslands) focusBackgroundColor else highlightColor
                return this.drawBehind {
                    val outline = bgShape.createOutline(
                        Size(size.width + dateItemPadPx * 2, size.height + dateItemPadPx),
                        layoutDirection,
                        this
                    )
                    translate(-dateItemPadPx, -dateItemPadPx / 2) { drawOutline(outline, fill) }
                }
            }

                @Composable
                fun dateExtras(infoFontSize: Float, leadingSeparator: Boolean) {
                if (leadingSeparator && state.showDate && state.showBattery) {
                    Spacer(modifier = Modifier.width(12.dp.scaled(screenScale)))
                    Text(
                        text = "·",
                        style = TextStyle(
                            color = dateItemColor(null),
                            fontSize = infoFontSize.sp,
                            fontFamily = dateFontFamily,
                            textAlign = dateRowTextAlign
                        ),
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.width(12.dp.scaled(screenScale)))
                }
                
                if (state.showBattery) {
                    Box(
                        modifier = Modifier
                            .dateItemFocus(DateRowItem.Battery)
                            .clickableNoRipple(onBatteryClick)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = state.batteryText,
                                style = TextStyle(
                                    color = dateItemColor(DateRowItem.Battery),
                                    fontSize = infoFontSize.sp,
                                    fontFamily = dateFontFamily,
                                    textAlign = dateRowTextAlign
                                ),
                                maxLines = 1
                            )

                            if (state.isCharging && !state.hideRowIcons) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    painter = painterResource(R.drawable.ic_row_bolt),
                                    contentDescription = stringResource(R.string.cd_charging),
                                    tint = dateItemColor(DateRowItem.Battery),
                                    modifier = Modifier.requiredSize(rowIconSize(infoFontSize))
                                )
                            }
                        }
                    }
                }

                if (showWeatherItem && ((leadingSeparator && state.showDate) || state.showBattery)) {
                    Spacer(modifier = Modifier.width(12.dp.scaled(screenScale)))
                    Text(
                        text = "·",
                        style = TextStyle(
                            color = dateItemColor(null),
                            fontSize = infoFontSize.sp,
                            fontFamily = dateFontFamily,
                            textAlign = dateRowTextAlign
                        ),
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.width(12.dp.scaled(screenScale)))
                }

                if (showWeatherItem) {
                    Row(
                        modifier = Modifier.dateItemFocus(DateRowItem.Weather).clickableNoRipple(onWeatherClick),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = state.weatherText.orEmpty(),
                            style = TextStyle(
                                color = dateItemColor(DateRowItem.Weather),
                                fontSize = infoFontSize.sp,
                                fontFamily = dateFontFamily,
                                textAlign = dateRowTextAlign
                            ),
                            maxLines = 1
                        )
                        WeatherConditionIcon(state.weatherIcon.takeUnless { state.hideRowIcons }, dateItemColor(DateRowItem.Weather), infoFontSize)
                    }
                }

                if (((leadingSeparator && state.showDate) || state.showBattery || showWeatherItem) && state.showNotificationCount) {
                    Spacer(modifier = Modifier.width(12.dp.scaled(screenScale)))
                    Text(
                        text = "·",
                        style = TextStyle(
                            color = dateItemColor(null),
                            fontSize = infoFontSize.sp,
                            fontFamily = dateFontFamily,
                            textAlign = dateRowTextAlign
                        ),
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.width(12.dp.scaled(screenScale)))
                }
                
                if (state.showNotificationCount) {
                    Box(
                        modifier = Modifier
                            .dateItemFocus(DateRowItem.Notifications)
                            .clickableNoRipple(onNotificationCountClick)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${state.notificationCount}",
                                style = TextStyle(
                                    color = dateItemColor(DateRowItem.Notifications),
                                    fontSize = infoFontSize.sp,
                                    fontFamily = dateFontFamily,
                                    textAlign = dateRowTextAlign
                                ),
                                maxLines = 1
                            )
                            if (!state.hideRowIcons) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    painter = painterResource(R.drawable.ic_row_bell),
                                    contentDescription = stringResource(R.string.cd_notifications),
                                    tint = dateItemColor(DateRowItem.Notifications),
                                    modifier = Modifier.requiredSize(rowIconSize(infoFontSize))
                                )
                            }
                        }
                    }
                }
                }
            Column(
                modifier = Modifier
                    .align(dateRowAlign)
                    .editOutline(editOutline == EditOutline.Header, editOutlineColor)
                    .trimVertical(dateTrim.first, dateTrim.second)
                    .then(if (showEditMode) Modifier.clickableNoRipple(onDateClick) else Modifier),
                horizontalAlignment = dateRowAlign
            ) {
            Row(
                modifier = Modifier
                    .wrapContentWidth()
                    .then(
                        if (showTextIslands) {
                            Modifier.focusIsland(islandBackgroundColor, bgShape, null).padding(4.dp)
                        } else {
                            Modifier.padding(vertical = 2.dp)
                        }
                    ),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                    if (state.showDate) {
                        Box(
                            modifier = Modifier
                                .dateItemFocus(DateRowItem.Date)
                                .clickableNoRipple(onDateClick)
                        ) {
                            Text(
                                text = state.dateText,
                                style = TextStyle(
                                    color = dateItemColor(DateRowItem.Date),
                                    fontSize = scaledDateSize.sp,
                                    fontFamily = dateFontFamily,
                                    textAlign = dateRowTextAlign
                                ),
                                maxLines = 1
                            )
                        }
                    }
                    
                    if (!infoOnOwnRow) dateExtras(scaledDateSize, leadingSeparator = true)
                }
            if (rowMode == DateRowMode.EVENT) {
                val nextEvent = state.eventsList.firstOrNull()
                val eventText = when {
                    !state.hasCalendarPermission -> stringResource(R.string.events_grant_permission)
                    nextEvent == null -> stringResource(R.string.events_no_events)
                    else -> formatEventDate(context, nextEvent, android.text.format.DateFormat.is24HourFormat(context)) + " · " + nextEvent.title
                }
                Box(
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .dateItemFocus(DateRowItem.Event)
                        .clickableNoRipple(onNextEventClick)
                ) {
                    Text(
                        text = eventText,
                        style = TextStyle(
                            color = dateItemColor(DateRowItem.Event),
                            fontSize = (scaledDateSize * 0.65f).sp,
                            fontFamily = dateFontFamily,
                            textAlign = dateRowTextAlign
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else if (rowMode == DateRowMode.USAGE) {
                val (usageText, usageIcons) = rememberUsageLineText(state.usageLine, dateItemColor(DateRowItem.Event))
                Box(
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .dateItemFocus(DateRowItem.Event)
                        .clickableNoRipple(onNextEventClick)
                ) {
                    Text(
                        text = usageText,
                        inlineContent = usageIcons,
                        style = TextStyle(
                            color = dateItemColor(DateRowItem.Event),
                            fontSize = (scaledDateSize * 0.65f).sp,
                            fontFamily = dateFontFamily,
                            textAlign = dateRowTextAlign
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else if (infoOnOwnRow) {
                Row(
                    modifier = Modifier.wrapContentWidth().padding(top = 2.dp),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    dateExtras(scaledDateSize * 0.65f, leadingSeparator = false)
                }
            }
            }
            }
        }
    } // Column
    } // BoxWithConstraints

enum class DateRowItem { Date, Battery, Weather, Notifications, Event }

fun dateRowItems(state: HomeUiRenderState): List<DateRowItem> = buildList {
    if (!state.showDateRow && !ClockStyles.hasBuiltInDate(state.clockStyle)) return@buildList
    if (!ClockStyles.hasBuiltInDate(state.clockStyle)) {
        when (state.dateRowMode) {
            DateRowMode.EVENT, DateRowMode.USAGE -> {
                if (state.showDate) add(DateRowItem.Date)
                add(DateRowItem.Event)
                return@buildList
            }
        }
    }
    if (state.showDate) add(DateRowItem.Date)
    if (state.showBattery) add(DateRowItem.Battery)
    if (state.showWeather && state.weatherText != null) add(DateRowItem.Weather)
    if (state.showNotificationCount) add(DateRowItem.Notifications)
}

@Composable
fun ClockStylePreview(
    state: HomeUiRenderState,
    style: Int,
    twoLines: Boolean,
    showDateRow: Boolean,
    modifier: Modifier = Modifier,
    showClock: Boolean = true
) {
    HomeHeader(
        state = state.copy(
            clockStyle = style,
            dateRowTwoLines = twoLines,
            showClock = showClock,
            clockSize = when (style) { 8 -> 12; 3 -> 22; 5 -> 18; else -> 26 },
            dateSize = 13,
            showDate = state.showDate && showDateRow,
            showBattery = state.showBattery && showDateRow,
            showWeather = state.showWeather && showDateRow,
            showNotificationCount = state.showNotificationCount && showDateRow
        ),
        onClockClick = {},
        onDateClick = {},
        onBatteryClick = {},
        onNotificationCountClick = {},
        modifier = modifier,
        preview = true
    )
}

enum class EditOutline { Header, Apps, BottomWidget, Media }

internal fun Modifier.editOutline(show: Boolean, color: Color): Modifier =
    if (!show) this else this.drawWithContent {
        drawContent()
        drawEditOutline(androidx.compose.ui.geometry.Rect(Offset.Zero, size), color)
    }

internal fun Modifier.reportOutline(active: Boolean, key: Any, targets: MutableMap<Any, androidx.compose.ui.geometry.Rect>?): Modifier =
    if (!active || targets == null) this else this.onGloballyPositioned { targets[key] = it.boundsInRoot() }

internal fun androidx.compose.ui.graphics.drawscope.DrawScope.drawEditOutline(bounds: androidx.compose.ui.geometry.Rect, color: Color) {
    val pad = 6.dp.toPx()
    drawRect(
        color = color,
        topLeft = Offset(bounds.left - pad, bounds.top - pad),
        size = Size(bounds.width + pad * 2, bounds.height + pad * 2),
        style = Stroke(
            width = 1.5.dp.toPx(),
            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx()), 0f)
        )
    )
}

internal class ClockInk(val top: Float, val bottom: Float, val left: Float, val right: Float)

internal fun clockInkBounds(text: String, typeface: android.graphics.Typeface?, sizePx: Float, hasTrailing: Boolean): ClockInk {
    val paint = android.graphics.Paint().apply {
        this.typeface = typeface ?: android.graphics.Typeface.DEFAULT
        textSize = sizePx
        fontFeatureSettings = TABULAR_DIGITS
    }
    val digits = android.graphics.Rect()
    paint.getTextBounds("0123456789", 0, 10, digits)
    val bounds = android.graphics.Rect()
    paint.getTextBounds(text, 0, text.length, bounds)
    val advance = paint.measureText(text)
    val digitAdvance = paint.measureText("0")
    paint.letterSpacing = ClockDigits.trim(typeface)
    val edgeTrim = (digitAdvance - paint.measureText("0")) / 2
    return ClockInk(
        top = digits.top.toFloat(),
        bottom = digits.bottom.toFloat(),
        left = (bounds.left - edgeTrim).coerceAtLeast(0f),
        right = if (hasTrailing) 0f else (advance - bounds.right - edgeTrim).coerceAtLeast(0f)
    )
}

internal fun Modifier.inkPadding(ink: ClockInk, pad: Dp): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints.copy(minHeight = 0))
    val baseline = placeable[FirstBaseline]
    if (baseline == AlignmentLine.Unspecified) {
        layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    } else {
        val padPx = pad.toPx()
        val inkTop = baseline + ink.top
        val inkBottom = baseline + ink.bottom
        val width = (placeable.width - ink.left - ink.right).roundToInt().coerceAtLeast(0)
        val height = (inkBottom - inkTop + padPx * 2).roundToInt().coerceAtLeast(0)
        layout(width, height) {
            placeable.place(-ink.left.roundToInt(), (padPx - inkTop).roundToInt())
        }
    }
}

internal fun dateRowTrim(firstLine: String, typeface: android.graphics.Typeface?, firstPx: Float, lastPx: Float): Pair<Float, Float> {
    val paint = android.graphics.Paint().apply { this.typeface = typeface ?: android.graphics.Typeface.DEFAULT }
    val bounds = android.graphics.Rect()
    paint.textSize = firstPx
    paint.getTextBounds(firstLine, 0, firstLine.length, bounds)
    val top = (bounds.top - paint.fontMetrics.ascent).coerceAtLeast(0f)
    paint.textSize = lastPx
    paint.getTextBounds("0123456789", 0, 10, bounds)
    val bottom = (paint.fontMetrics.descent - bounds.bottom).coerceAtLeast(0f)
    return top to bottom
}

internal fun Modifier.trimVertical(top: Float, bottom: Float): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints.copy(minHeight = 0))
    val t = top.roundToInt().coerceIn(0, placeable.height)
    val b = bottom.roundToInt().coerceIn(0, placeable.height - t)
    layout(placeable.width, placeable.height - t - b) { placeable.place(0, -t) }
}

internal fun Modifier.inkHighlight(
    color: Color,
    shape: androidx.compose.ui.graphics.Shape,
    top: () -> Float,
    bottom: () -> Float,
    padH: Dp,
    padV: Dp
): Modifier = drawBehind {
    val ph = padH.toPx()
    val pv = padV.toPx()
    val t = top() - pv
    val h = bottom() + pv - t
    if (h <= 0f) return@drawBehind
    val outline = shape.createOutline(Size(size.width + ph * 2, h), layoutDirection, this)
    translate(-ph, t) { drawOutline(outline, color) }
}

internal fun Modifier.trimBelowBaseline(inkBottom: Float): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints.copy(minHeight = 0))
    val last = placeable[LastBaseline]
    if (last == AlignmentLine.Unspecified) {
        layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    } else {
        val height = (last + inkBottom).roundToInt().coerceIn(0, placeable.height)
        layout(placeable.width, height) { placeable.place(0, 0) }
    }
}

