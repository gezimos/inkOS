package com.github.gezimos.inkos.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.gezimos.inkos.style.Theme
import com.github.gezimos.inkos.style.scaled
import com.github.gezimos.inkos.style.rememberScreenScale
import com.github.gezimos.inkos.helper.ui.ShapeHelper
import com.github.gezimos.inkos.R
import androidx.compose.ui.res.stringResource
import androidx.compose.material3.Icon
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.Icons

@Composable
fun EditModeOverlay() {
    val borderColor = Theme.colors.text.copy(alpha = 0.5f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
            .drawBehind {
                val strokeWidth = 1.5.dp.toPx()
                val dash = 8.dp.toPx()
                val gap = 6.dp.toPx()

                val path = androidx.compose.ui.graphics.Path().apply {
                    addRect(Rect(0f, 0f, size.width, size.height))
                }
                drawPath(
                    path = path,
                    color = borderColor,
                    style = Stroke(
                        width = strokeWidth,
                        pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                            intervals = floatArrayOf(dash, gap),
                            phase = 0f
                        )
                    )
                )
            }
    )
}
@Composable
internal fun DragCueHandle(
    currentValueDp: Int,
    minValueDp: Int,
    maxValueDp: Int,
    onValueChanged: (Int) -> Unit,
    invertDirection: Boolean = false,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val textColor = Theme.colors.text
    var dragStartValueDp by remember { mutableStateOf(currentValueDp) }
    var dragAccumulatorPx by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }
    val latestValueDp by rememberUpdatedState(currentValueDp)
    val latestOnValueChanged by rememberUpdatedState(onValueChanged)

    val directionMultiplier = if (invertDirection) -1f else 1f

    Box(
        modifier = modifier
            .width(80.dp)
            .height(32.dp)
            .pointerInput(minValueDp, maxValueDp) {
                detectVerticalDragGestures(
                    onDragStart = {
                        isDragging = true
                        dragStartValueDp = latestValueDp
                        dragAccumulatorPx = 0f
                    },
                    onDragEnd = {
                        isDragging = false
                        dragAccumulatorPx = 0f
                    },
                    onDragCancel = {
                        isDragging = false
                        dragAccumulatorPx = 0f
                    },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        dragAccumulatorPx += dragAmount
                        val deltaDp = (dragAccumulatorPx * directionMultiplier / density.density).toInt()
                        val newValue = (dragStartValueDp + deltaDp).coerceIn(minValueDp, maxValueDp)
                        if (newValue != latestValueDp) latestOnValueChanged(newValue)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        // Visible line
        Box(
            modifier = Modifier
                .width(60.dp)
                .height(4.dp)
                .background(textColor.copy(alpha = 0.5f), RoundedCornerShape(2.dp))
        )
        if (isDragging) {
            Text(
                text = "$dragStartValueDp",
                color = textColor.copy(alpha = 0.5f),
                fontSize = 14.sp,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = (-16).dp)
            )
            Text(
                text = "$currentValueDp",
                color = textColor.copy(alpha = 0.8f),
                fontSize = 14.sp,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = 16.dp)
            )
        }
    }
}

@Composable
internal fun HomeVisibilityButton(
    shape: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Rounded.Visibility,
    contentDescription: String = stringResource(R.string.show_on_home)
) {
    val size = 52.dp.scaled(rememberScreenScale())
    val buttonShape = remember(shape) { ShapeHelper.getRoundedCornerShape(textIslandsShape = shape, pillRadius = 50.dp, roundedRadius = 12.dp) }
    Box(
        modifier = modifier
            .size(size)
            .background(Theme.colors.text, buttonShape)
            .clickableNoRipple(onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Theme.colors.background,
            modifier = Modifier.size(size * 0.5f)
        )
    }
}

