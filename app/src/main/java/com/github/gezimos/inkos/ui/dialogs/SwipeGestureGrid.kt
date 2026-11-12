package com.github.gezimos.inkos.ui.dialogs

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.github.gezimos.inkos.data.Prefs
import com.github.gezimos.inkos.helper.ui.ShapeHelper
import com.github.gezimos.inkos.style.SettingsTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.github.gezimos.inkos.HomeUiState
import com.github.gezimos.inkos.R
import com.github.gezimos.inkos.data.Constants.Action
import com.github.gezimos.inkos.data.Constants.AppDrawerFlag
import com.github.gezimos.inkos.style.Theme
import com.github.gezimos.inkos.style.rememberScreenScale
import com.github.gezimos.inkos.style.scaled

private class SwipeSlot(val flag: AppDrawerFlag, val titleRes: Int, val long: Boolean, val degrees: Float, val directionRes: Int)

private val SHORT_SLOTS = listOf(
    SwipeSlot(AppDrawerFlag.SetShortSwipeUp, R.string.short_swipe_up_app, false, 0f, R.string.direction_up),
    SwipeSlot(AppDrawerFlag.SetShortSwipeDown, R.string.short_swipe_down_app, false, 180f, R.string.direction_down),
    SwipeSlot(AppDrawerFlag.SetShortSwipeLeft, R.string.short_swipe_left_app, false, 270f, R.string.left),
    SwipeSlot(AppDrawerFlag.SetShortSwipeRight, R.string.short_swipe_right_app, false, 90f, R.string.right)
)

private val LONG_SLOTS = listOf(
    SwipeSlot(AppDrawerFlag.SetSwipeUp, R.string.swipe_up_app, true, 0f, R.string.direction_up),
    SwipeSlot(AppDrawerFlag.SetSwipeDown, R.string.swipe_down_app, true, 180f, R.string.direction_down),
    SwipeSlot(AppDrawerFlag.SetSwipeLeft, R.string.swipe_left_app, true, 270f, R.string.left),
    SwipeSlot(AppDrawerFlag.SetSwipeRight, R.string.swipe_right_app, true, 90f, R.string.right)
)

private fun actionFor(state: HomeUiState, flag: AppDrawerFlag): Action = when (flag) {
    AppDrawerFlag.SetShortSwipeUp -> state.shortSwipeUpAction
    AppDrawerFlag.SetShortSwipeDown -> state.shortSwipeDownAction
    AppDrawerFlag.SetShortSwipeLeft -> state.shortSwipeLeftAction
    AppDrawerFlag.SetShortSwipeRight -> state.shortSwipeRightAction
    AppDrawerFlag.SetSwipeUp -> state.longSwipeUpAction
    AppDrawerFlag.SetSwipeDown -> state.longSwipeDownAction
    AppDrawerFlag.SetSwipeLeft -> state.longSwipeLeftAction
    AppDrawerFlag.SetSwipeRight -> state.longSwipeRightAction
    else -> Action.Disabled
}

@Composable
fun SwipeGestureGrid(
    long: Boolean,
    state: HomeUiState,
    appLabel: (AppDrawerFlag) -> String,
    onClick: (AppDrawerFlag, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    fun label(slot: SwipeSlot): String = when (val action = actionFor(state, slot.flag)) {
        Action.OpenApp -> appLabel(slot.flag).ifEmpty { context.getString(R.string.open_app) }
        Action.OpenAppDrawer -> context.getString(R.string.app_drawer)
        else -> action.getString(context)
    }
    GestureCardGrid(
        items = (if (long) LONG_SLOTS else SHORT_SLOTS).map { slot ->
            GestureCard(context.getString(slot.directionRes), label(slot), { onClick(slot.flag, slot.titleRes) }) { m ->
                SwipeGlyph(long = slot.long, degrees = slot.degrees, modifier = m)
            }
        },
        modifier = modifier
    )
}

class GestureCard(
    val gesture: String,
    val target: String,
    val onClick: () -> Unit,
    val glyph: @Composable (Modifier) -> Unit
)

@Composable
fun GestureCardGrid(items: List<GestureCard>, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val screenScale = rememberScreenScale()
    val textColor = Theme.colors.text
    val islandsShape = remember { Prefs(context).textIslandsShape }
    val cardShape = remember(islandsShape) { ShapeHelper.getRoundedCornerShape(islandsShape, pillRadius = 12.dp, roundedRadius = 6.dp) }
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val gap = 8.dp.scaled(screenScale)
        val columns = if ((maxWidth + gap) / (80.dp.scaled(screenScale) + gap) >= 4f) 4 else 2
        val cardWidth = (maxWidth - gap * (columns - 1)) / columns
        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            items.chunked(columns).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    row.forEach { item ->
                        val interaction = remember { MutableInteractionSource() }
                        Column(modifier = Modifier.width(cardWidth), horizontalAlignment = Alignment.CenterHorizontally) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusHalo(interaction, cardShape)
                                    .clip(cardShape)
                                    .border(1.5.dp.scaled(screenScale), textColor, cardShape)
                                    .clickable(interactionSource = interaction, indication = null, onClick = item.onClick)
                                    .padding(horizontal = 4.dp.scaled(screenScale), vertical = 10.dp.scaled(screenScale)),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                item.glyph(Modifier.size(28.dp.scaled(screenScale)))
                                Spacer(Modifier.height(6.dp.scaled(screenScale)))
                                Text(
                                    text = item.target,
                                    style = SettingsTheme.typography.item,
                                    fontSize = (12 * screenScale).sp,
                                    color = textColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp)
                                )
                            }
                            Text(
                                text = item.gesture,
                                style = SettingsTheme.typography.item,
                                fontSize = (12 * screenScale).sp,
                                color = textColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(top = 6.dp.scaled(screenScale))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GestureIconGlyph(icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    androidx.compose.material3.Icon(imageVector = icon, contentDescription = null, tint = Theme.colors.text, modifier = modifier)
}

@Composable
private fun SwipeGlyph(long: Boolean, degrees: Float, modifier: Modifier = Modifier) {
    val ink = Theme.colors.text
    Canvas(modifier = modifier) {
        val s = size.minDimension
        val stroke = Stroke(width = s * 0.1f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val half = s * 0.25f
        val rise = s * 0.25f
        fun chevron(centerY: Float) {
            val path = Path().apply {
                moveTo(center.x - half, centerY + rise / 2)
                lineTo(center.x, centerY - rise / 2)
                lineTo(center.x + half, centerY + rise / 2)
            }
            drawPath(path, ink, style = stroke)
        }
        rotate(degrees, pivot = Offset(center.x, center.y)) {
            if (long) {
                chevron(center.y - s * 0.15f)
                chevron(center.y + s * 0.15f)
            } else {
                chevron(center.y)
            }
        }
    }
}
