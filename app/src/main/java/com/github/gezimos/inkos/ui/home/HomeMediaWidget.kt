package com.github.gezimos.inkos.ui.home

import com.github.gezimos.inkos.ui.common.GestureHelper
import com.github.gezimos.inkos.ui.common.horizontal
import com.github.gezimos.inkos.ui.common.rememberRoleFontFamily

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.runtime.DisposableEffect
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.ui.unit.Density
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.gezimos.inkos.R
import com.github.gezimos.inkos.helper.ui.ShapeHelper
import com.github.gezimos.inkos.style.Theme
import com.github.gezimos.inkos.style.rememberScreenScale
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.Dp
import kotlin.math.abs

@Composable
internal fun HomeMediaWidget(
    state: HomeUiRenderState,
    callbacks: HomeUiCallbacks,
    selectedButtonIndex: Int? = null,
    showTextIslands: Boolean = false,
    textIslandsInverted: Boolean = false,
    textIslandsShape: Int = 0,
    showEditMode: Boolean = false,
    alwaysOn: Boolean = false,
    widgetAlignment: Int = 0,
    modifier: Modifier = Modifier
) {
    val baseDensity = LocalDensity.current
    val screenScale = rememberScreenScale()
    val scaledDensity = remember(baseDensity, screenScale) {
        androidx.compose.ui.unit.Density(baseDensity.density * screenScale, baseDensity.fontScale)
    }
    CompositionLocalProvider(LocalDensity provides scaledDensity) {
        Box(modifier = modifier) {
            HomeMediaWidgetContent(state, callbacks, selectedButtonIndex, showTextIslands, textIslandsInverted, textIslandsShape, showEditMode, alwaysOn, widgetAlignment)
            if (showEditMode) {
                Box(modifier = Modifier.matchParentSize().clickableNoRipple { callbacks.onMediaAction(HomeMediaAction.Open) })
            }
        }
    }
}

@Composable
private fun HomeMediaWidgetContent(
    state: HomeUiRenderState,
    callbacks: HomeUiCallbacks,
    selectedButtonIndex: Int?,
    showTextIslands: Boolean,
    textIslandsInverted: Boolean,
    textIslandsShape: Int,
    showEditMode: Boolean,
    alwaysOn: Boolean,
    widgetAlignment: Int
) {
    val density = LocalDensity.current
    
    val islandBackgroundColor = if (textIslandsInverted) Theme.colors.background else Theme.colors.text
    val islandTextColor = if (textIslandsInverted) Theme.colors.text else Theme.colors.background
    
    val tintColor = if (showTextIslands) islandTextColor else Theme.colors.text
    val highlightColor = if (showTextIslands) islandTextColor else Theme.colors.text
    val backgroundColor = if (showTextIslands) islandBackgroundColor else Color.Transparent
    
    val containerShape = remember(textIslandsShape) {
        ShapeHelper.getRoundedCornerShape(
            textIslandsShape = textIslandsShape,
            pillRadius = 50.dp
        )
    }
    val widgetAlpha = if (showEditMode && !alwaysOn && !state.showMediaWidget) 0.5f else 1f
    when (state.audioWidgetStyle) {
        1 -> {
            MinimalMediaWidget(state, callbacks, selectedButtonIndex, tintColor, highlightColor, showTextIslands, textIslandsShape, widgetAlpha, widgetAlignment)
            return
        }
        2 -> {
            CardMediaWidget(state, callbacks, selectedButtonIndex, tintColor, highlightColor, backgroundColor, showTextIslands, textIslandsShape, widgetAlpha)
            return
        }
        3 -> {
            CoverMediaWidget(state, callbacks, selectedButtonIndex, tintColor, showTextIslands, textIslandsShape, widgetAlpha, widgetAlignment, showEditMode)
            return
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer(alpha = widgetAlpha)
            .then(
                if (showTextIslands) {
                    Modifier.background(backgroundColor, containerShape).padding(horizontal = 8.dp, vertical = 5.dp)
                } else {
                    Modifier.border(width = 2.dp, color = Theme.colors.text, shape = containerShape).padding(horizontal = 8.dp, vertical = 5.dp)
                }
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val albumArtBitmap = rememberAlbumArt(state)

        // Shape for cover image/icon (36dp size)
        val coverShape = remember(textIslandsShape) {
            ShapeHelper.getRoundedCornerShape(
                textIslandsShape = textIslandsShape,
                pillRadius = 18.dp // 36dp / 2 = 18dp
            )
        }
        
        Box(
            modifier = Modifier
                .size(36.dp)
                .align(Alignment.CenterVertically)
                .drawBehind {
                    if (selectedButtonIndex == 0) {
                        if (textIslandsShape == 0) {
                            drawCircle(
                                color = highlightColor,
                                radius = size.minDimension / 2f + 4.dp.toPx()
                            )
                        } else {
                            val corner = ShapeHelper.getCornerRadius(
                                textIslandsShape = textIslandsShape,
                                height = 36.dp.toPx(),
                                density = density
                            )
                            drawRoundRect(
                                color = highlightColor,
                                size = Size(36.dp.toPx() + 8.dp.toPx(), 36.dp.toPx() + 8.dp.toPx()),
                                cornerRadius = corner,
                                topLeft = Offset(-4.dp.toPx(), -4.dp.toPx())
                            )
                        }
                    }
                }
                .clip(coverShape)
                .clickableNoRippleGestureAware { callbacks.onMediaAction(HomeMediaAction.Open) },
            contentAlignment = Alignment.Center
        ) {
            if (albumArtBitmap != null) {
                Image(
                    bitmap = albumArtBitmap.asImageBitmap(),
                    contentDescription = stringResource(id = R.string.open_music_app),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(coverShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .border(width = 2.dp, color = tintColor, shape = coverShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = stringResource(id = R.string.open_music_app),
                        tint = if (selectedButtonIndex == 0) (if (showTextIslands) Theme.colors.text else Theme.colors.background) else tintColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
        MediaButton(
            imageVector = Icons.Rounded.SkipPrevious,
            tint = tintColor,
            contentDescription = stringResource(id = R.string.previous_track),
            isSelected = selectedButtonIndex == 1,
            highlightColor = highlightColor,
            showTextIslands = showTextIslands,
            textIslandsShape = textIslandsShape,
            size = 32.dp
        ) {
            callbacks.onMediaAction(HomeMediaAction.Previous)
        }
        MediaButton(
            imageVector = if (state.mediaInfo?.isPlaying == true) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            tint = tintColor,
            contentDescription = stringResource(id = R.string.play_or_pause),
            size = 42.dp,
            isSelected = selectedButtonIndex == 2,
            highlightColor = highlightColor,
            showTextIslands = showTextIslands,
            textIslandsShape = textIslandsShape
        ) {
            callbacks.onMediaAction(HomeMediaAction.PlayPause)
        }
        MediaButton(
            imageVector = Icons.Rounded.SkipNext,
            tint = tintColor,
            contentDescription = stringResource(id = R.string.next_track),
            isSelected = selectedButtonIndex == 3,
            highlightColor = highlightColor,
            showTextIslands = showTextIslands,
            textIslandsShape = textIslandsShape,
            size = 32.dp
        ) {
            callbacks.onMediaAction(HomeMediaAction.Next)
        }
        Box(modifier = Modifier.padding(end = 8.dp)) {
            MediaButton(
                imageVector = Icons.Rounded.Stop,
                tint = tintColor,
                contentDescription = stringResource(id = R.string.stop_playback),
                isSelected = selectedButtonIndex == 4,
                highlightColor = highlightColor,
                showTextIslands = showTextIslands,
                textIslandsShape = textIslandsShape,
                size = 32.dp
            ) {
                callbacks.onMediaAction(HomeMediaAction.Stop)
            }
        }
    }
}
@Composable
private fun rememberAlbumArt(state: HomeUiRenderState): android.graphics.Bitmap? =
    state.mediaInfo?.albumArt?.takeIf { !it.isRecycled }

internal fun minimalMediaOrder(alignment: Int): List<Int> = when (alignment) {
    0 -> listOf(2, 0, 1, 3, 4)
    2 -> listOf(0, 1, 3, 4, 2)
    else -> listOf(0, 1, 2, 3, 4)
}

private class CappedSpaceBetween(private val maxGap: androidx.compose.ui.unit.Dp, private val alignment: Int) : Arrangement.Horizontal {
    override fun androidx.compose.ui.unit.Density.arrange(
        totalSize: Int,
        sizes: IntArray,
        layoutDirection: androidx.compose.ui.unit.LayoutDirection,
        outPositions: IntArray
    ) {
        val content = sizes.sum()
        val gap = if (sizes.size > 1) minOf((totalSize - content) / (sizes.size - 1), maxGap.roundToPx()).coerceAtLeast(0) else 0
        val used = content + gap * (sizes.size - 1)
        val free = (totalSize - used).coerceAtLeast(0)
        val rtl = layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl
        var x = when (alignment) {
            1 -> free / 2
            2 -> if (rtl) 0 else free
            else -> if (rtl) free else 0
        }
        val order = if (rtl) sizes.indices.reversed() else sizes.indices
        order.forEach { i ->
            outPositions[i] = x
            x += sizes[i] + gap
        }
    }
}

@Composable
private fun MinimalMediaWidget(
    state: HomeUiRenderState,
    callbacks: HomeUiCallbacks,
    selectedButtonIndex: Int?,
    tintColor: Color,
    highlightColor: Color,
    showTextIslands: Boolean,
    textIslandsShape: Int,
    alpha: Float,
    alignment: Int
) {
    val playSize = 42.dp
    val order = minimalMediaOrder(alignment)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer(alpha = alpha)
            .padding(vertical = 7.dp),
        horizontalArrangement = CappedSpaceBetween(32.dp, alignment),
        verticalAlignment = Alignment.CenterVertically
    ) {
        order.forEach { button ->
            when (button) {
                0 -> {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clickableNoRippleGestureAware { callbacks.onMediaAction(HomeMediaAction.Open) },
                        contentAlignment = Alignment.CenterStart
                    ) {
                        MediaButton(
                            iconRes = R.drawable.ic_audio_open,
                            tint = tintColor,
                            contentDescription = stringResource(id = R.string.open_music_app),
                            isSelected = selectedButtonIndex == order.indexOf(0),
                            highlightColor = highlightColor,
                            showTextIslands = showTextIslands,
                            textIslandsShape = textIslandsShape,
                            size = 16.dp
                        ) { callbacks.onMediaAction(HomeMediaAction.Open) }
                    }
                }
                1 -> {
                    MediaButton(
                        imageVector = Icons.Rounded.SkipPrevious,
                        tint = tintColor,
                        contentDescription = stringResource(id = R.string.previous_track),
                        isSelected = selectedButtonIndex == order.indexOf(1),
                        highlightColor = highlightColor,
                        showTextIslands = showTextIslands,
                        textIslandsShape = textIslandsShape,
                        size = 32.dp
                    ) { callbacks.onMediaAction(HomeMediaAction.Previous) }
                }
                2 -> {
                    val playSelected = selectedButtonIndex == order.indexOf(2)
                    Box(
                        modifier = Modifier
                            .size(playSize)
                            .drawBehind {
                                if (playSelected) {
                                    drawCircle(
                                        color = tintColor,
                                        radius = size.minDimension / 2f + 4.dp.toPx(),
                                        style = Stroke(width = 2.dp.toPx())
                                    )
                                }
                                drawCircle(color = tintColor)
                            }
                            .clickableNoRippleGestureAware { callbacks.onMediaAction(HomeMediaAction.PlayPause) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (state.mediaInfo?.isPlaying == true) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(id = R.string.play_or_pause),
                            tint = if (showTextIslands) Theme.colors.text else Theme.colors.background,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                3 -> {
                    MediaButton(
                        imageVector = Icons.Rounded.SkipNext,
                        tint = tintColor,
                        contentDescription = stringResource(id = R.string.next_track),
                        isSelected = selectedButtonIndex == order.indexOf(3),
                        highlightColor = highlightColor,
                        showTextIslands = showTextIslands,
                        textIslandsShape = textIslandsShape,
                        size = 32.dp
                    ) { callbacks.onMediaAction(HomeMediaAction.Next) }
                }
                4 -> {
                    Box {
                        MediaButton(
                            imageVector = Icons.Rounded.Stop,
                            tint = tintColor,
                            contentDescription = stringResource(id = R.string.stop_playback),
                            isSelected = selectedButtonIndex == order.indexOf(4),
                            highlightColor = highlightColor,
                            showTextIslands = showTextIslands,
                            textIslandsShape = textIslandsShape,
                            size = 32.dp
                        ) { callbacks.onMediaAction(HomeMediaAction.Stop) }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CoverMediaWidget(
    state: HomeUiRenderState,
    callbacks: HomeUiCallbacks,
    selectedButtonIndex: Int?,
    tintColor: Color,
    showTextIslands: Boolean,
    textIslandsShape: Int,
    alpha: Float,
    alignment: Int,
    editMode: Boolean
) {
    val context = LocalContext.current
    val tileSize = 60.dp
    val tileShape = remember(textIslandsShape) {
        ShapeHelper.getRoundedCornerShape(textIslandsShape = textIslandsShape, pillRadius = tileSize / 2, roundedRadius = 12.dp)
    }
    val fontFamily = remember(state.dateFont, state.dateCustomFontPath, state.fontWeights["date"]) {
        state.dateFont.getFont(context, state.dateCustomFontPath, state.fontWeights["date"])?.let { FontFamily(it) } ?: FontFamily.Default
    }
    val albumArt = rememberAlbumArt(state)
    val artist = state.mediaInfo?.artist?.trim().orEmpty()
    val title = state.mediaInfo?.title?.trim().orEmpty()
    val titleFontFamily = rememberRoleFontFamily(state.dateFont, state.dateCustomFontPath, state.fontWeights["date"], com.github.gezimos.inkos.helper.font.FontRole.Emphasis)
    val artistFontFamily = rememberRoleFontFamily(state.dateFont, state.dateCustomFontPath, state.fontWeights["date"], com.github.gezimos.inkos.helper.font.FontRole.Secondary)
    val outlineColor = if (showTextIslands) Theme.colors.text else Theme.colors.background
    val rightAligned = alignment == 2
    val playIcon = rememberVectorPainter(if (state.mediaInfo?.isPlaying == true) Icons.Rounded.Pause else Icons.Rounded.PlayArrow)
    val textAlign = if (rightAligned) TextAlign.End else TextAlign.Start
    val islandFill = if (state.textIslandsInverted) Theme.colors.background else Theme.colors.text
    val islandShape = remember(textIslandsShape) {
        ShapeHelper.getRoundedCornerShape(textIslandsShape = textIslandsShape, pillRadius = 50.dp)
    }

    val cover: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .size(tileSize)
                .drawBehind {
                    if (selectedButtonIndex != null) {
                        val outline = tileShape.createOutline(
                            Size(size.width + 8.dp.toPx(), size.height + 8.dp.toPx()), layoutDirection, this
                        )
                        translate(-4.dp.toPx(), -4.dp.toPx()) {
                            drawOutline(outline, tintColor, style = Stroke(width = 2.dp.toPx()))
                        }
                    }
                }
                .clip(tileShape)
                .border(2.dp, tintColor, tileShape)
                .combinedClickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { callbacks.onMediaAction(HomeMediaAction.PlayPause) },
                    onLongClick = { callbacks.onMediaAction(HomeMediaAction.Stop) }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (albumArt != null) {
                Image(
                    bitmap = albumArt.asImageBitmap(),
                    contentDescription = stringResource(id = R.string.open_music_app),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Canvas(modifier = Modifier.size(32.dp)) {
                val stroke = 1.5.dp.toPx()
                val outlineFilter = ColorFilter.tint(outlineColor)
                for (dx in -1..1) for (dy in -1..1) {
                    if (dx == 0 && dy == 0) continue
                    translate(dx * stroke, dy * stroke) {
                        with(playIcon) { draw(size, colorFilter = outlineFilter) }
                    }
                }
                with(playIcon) { draw(size, colorFilter = ColorFilter.tint(tintColor)) }
            }
        }
    }
    val text: @Composable (Modifier) -> Unit = { modifier ->
        Column(
            modifier = modifier.clickableNoRippleGestureAware { callbacks.onMediaAction(HomeMediaAction.Open) },
            horizontalAlignment = if (rightAligned) Alignment.End else Alignment.Start
        ) {
            val textColor = tintColor
            val islandModifier = if (showTextIslands) {
                Modifier.background(islandFill, islandShape).padding(horizontal = 8.dp, vertical = 2.dp)
            } else Modifier
            val nothingPlaying = state.mediaInfo == null
            if (artist.isNotEmpty() || nothingPlaying) {
                Text(
                    text = artist.ifEmpty { stringResource(R.string.media_press_play) },
                    style = TextStyle(color = textColor, fontSize = 17.sp, fontFamily = artistFontFamily, textAlign = textAlign),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = islandModifier
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
            Text(
                text = title.ifEmpty { stringResource(R.string.media_nothing_playing) },
                style = TextStyle(color = textColor, fontSize = 20.sp, fontFamily = titleFontFamily, textAlign = textAlign),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = islandModifier
            )
        }
    }
    val swipeEnabled = !editMode && state.mediaInfo?.isPlaying == true
    DisposableEffect(swipeEnabled) {
        onDispose {
            GestureHelper.mediaExclusionY = 0f
            GestureHelper.mediaExclusionHeight = 0f
        }
    }
    val swipeThresholdPx = with(LocalDensity.current) { 40.dp.toPx() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer(alpha = alpha)
            .then(
                if (swipeEnabled) {
                    var dragTotal = 0f
                    var triggered = false
                    Modifier
                        .onGloballyPositioned { coords ->
                            GestureHelper.mediaExclusionY = coords.positionInRoot().y
                            GestureHelper.mediaExclusionHeight = coords.size.height.toFloat()
                        }
                        .draggable(
                            state = rememberDraggableState { delta ->
                                dragTotal += delta
                                if (!triggered && abs(dragTotal) > swipeThresholdPx) {
                                    triggered = true
                                    GestureHelper.notifyElementClicked()
                                    callbacks.onMediaAction(if (dragTotal < 0) HomeMediaAction.Next else HomeMediaAction.Previous)
                                }
                            },
                            orientation = Orientation.Horizontal,
                            onDragStarted = { dragTotal = 0f; triggered = false }
                        )
                } else Modifier
            ),
        horizontalArrangement = when (alignment) {
            2 -> Arrangement.spacedBy(16.dp, Alignment.End)
            1 -> Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally)
            else -> Arrangement.spacedBy(16.dp, Alignment.Start)
        },
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (rightAligned) {
            text(Modifier.weight(1f, fill = false))
            cover()
        } else {
            cover()
            text(Modifier.weight(1f, fill = false))
        }
    }
}

@Composable
private fun CardMediaWidget(
    state: HomeUiRenderState,
    callbacks: HomeUiCallbacks,
    selectedButtonIndex: Int?,
    tintColor: Color,
    highlightColor: Color,
    backgroundColor: Color,
    showTextIslands: Boolean,
    textIslandsShape: Int,
    alpha: Float
) {
    val context = LocalContext.current
    val cardShape = remember(textIslandsShape) {
        ShapeHelper.getRoundedCornerShape(textIslandsShape = textIslandsShape, pillRadius = 24.dp, roundedRadius = 16.dp)
    }
    val fontFamily = remember(state.dateFont, state.dateCustomFontPath, state.fontWeights["date"]) {
        state.dateFont.getFont(context, state.dateCustomFontPath, state.fontWeights["date"])?.let { FontFamily(it) } ?: FontFamily.Default
    }
    val albumArt = rememberAlbumArt(state)
    val songTitle = state.mediaInfo?.title?.trim()?.takeIf { it.isNotBlank() }
    val songArtist = state.mediaInfo?.artist?.trim()?.takeIf { it.isNotBlank() }
    val titleFontFamily = rememberRoleFontFamily(state.dateFont, state.dateCustomFontPath, state.fontWeights["date"], com.github.gezimos.inkos.helper.font.FontRole.Emphasis)
    val artistFontFamily = rememberRoleFontFamily(state.dateFont, state.dateCustomFontPath, state.fontWeights["date"], com.github.gezimos.inkos.helper.font.FontRole.Secondary)
    val openLabel = stringResource(R.string.media_nothing_playing)
    val songLabel = remember(songTitle, songArtist, titleFontFamily, artistFontFamily, openLabel) {
        androidx.compose.ui.text.buildAnnotatedString {
            if (songTitle == null && songArtist == null) append(openLabel)
            songTitle?.let { withStyle(androidx.compose.ui.text.SpanStyle(fontFamily = titleFontFamily)) { append(it) } }
            if (songTitle != null && songArtist != null) append(" - ")
            songArtist?.let { withStyle(androidx.compose.ui.text.SpanStyle(fontFamily = artistFontFamily)) { append(it) } }
        }
    }
    val lineWidth = 2.dp
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(88.dp)
            .graphicsLayer(alpha = alpha)
            .clip(cardShape)
            .background(backgroundColor)
            .border(lineWidth, tintColor, cardShape)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 14.dp)
                .clickableNoRippleGestureAware { callbacks.onMediaAction(HomeMediaAction.Open) },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = songLabel,
                style = TextStyle(color = tintColor, fontSize = 16.sp, fontFamily = fontFamily),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Box(modifier = Modifier.fillMaxWidth().height(lineWidth).background(tintColor))
        Row(
            modifier = Modifier.fillMaxWidth().weight(1.4f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val artSelected = selectedButtonIndex == 0
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .aspectRatio(1f)
                    .background(if (artSelected) highlightColor else Color.Transparent)
                    .clickableNoRippleGestureAware { callbacks.onMediaAction(HomeMediaAction.Open) },
                contentAlignment = Alignment.Center
            ) {
                if (albumArt != null) {
                    Image(
                        bitmap = albumArt.asImageBitmap(),
                        contentDescription = stringResource(id = R.string.open_music_app),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().padding(if (artSelected) 4.dp else 0.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = stringResource(id = R.string.open_music_app),
                        tint = if (artSelected) (if (showTextIslands) Theme.colors.text else Theme.colors.background) else tintColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Box(modifier = Modifier.fillMaxHeight().width(lineWidth).background(tintColor))
            Row(
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MediaButton(
                    imageVector = Icons.Rounded.SkipPrevious,
                    tint = tintColor,
                    contentDescription = stringResource(id = R.string.previous_track),
                    isSelected = selectedButtonIndex == 1,
                    highlightColor = highlightColor,
                    showTextIslands = showTextIslands,
                    textIslandsShape = textIslandsShape,
                    size = 28.dp
                ) { callbacks.onMediaAction(HomeMediaAction.Previous) }
                MediaButton(
                    imageVector = if (state.mediaInfo?.isPlaying == true) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    tint = tintColor,
                    contentDescription = stringResource(id = R.string.play_or_pause),
                    isSelected = selectedButtonIndex == 2,
                    highlightColor = highlightColor,
                    showTextIslands = showTextIslands,
                    textIslandsShape = textIslandsShape,
                    size = 36.dp
                ) { callbacks.onMediaAction(HomeMediaAction.PlayPause) }
                MediaButton(
                    imageVector = Icons.Rounded.SkipNext,
                    tint = tintColor,
                    contentDescription = stringResource(id = R.string.next_track),
                    isSelected = selectedButtonIndex == 3,
                    highlightColor = highlightColor,
                    showTextIslands = showTextIslands,
                    textIslandsShape = textIslandsShape,
                    size = 28.dp
                ) { callbacks.onMediaAction(HomeMediaAction.Next) }
                MediaButton(
                    imageVector = Icons.Rounded.Stop,
                    tint = tintColor,
                    contentDescription = stringResource(id = R.string.stop_playback),
                    isSelected = selectedButtonIndex == 4,
                    highlightColor = highlightColor,
                    showTextIslands = showTextIslands,
                    textIslandsShape = textIslandsShape,
                    size = 28.dp
                ) { callbacks.onMediaAction(HomeMediaAction.Stop) }
            }
        }
    }
}

@Composable
private fun MediaButton(
    imageVector: ImageVector? = null,
    iconRes: Int? = null,
    tint: Color,
    contentDescription: String,
    size: Dp = 32.dp,
    isSelected: Boolean = false,
    highlightColor: Color = Color.White,
    showTextIslands: Boolean = false,
    textIslandsShape: Int = 0,
    onClick: () -> Unit
) {
    val density = LocalDensity.current
    
    if (imageVector != null) {
        Box(
            modifier = Modifier
                .size(size)
                .drawBehind {
                    if (isSelected) {
                        if (textIslandsShape == 0) {
                            drawCircle(
                                color = highlightColor,
                                radius = size.toPx() / 2f + 4.dp.toPx()
                            )
                        } else {
                            val corner = ShapeHelper.getCornerRadius(
                                textIslandsShape = textIslandsShape,
                                height = size.toPx(),
                                density = density
                            )
                            drawRoundRect(
                                color = highlightColor,
                                size = Size(size.toPx() + 8.dp.toPx(), size.toPx() + 8.dp.toPx()),
                                cornerRadius = corner,
                                topLeft = Offset(-4.dp.toPx(), -4.dp.toPx())
                            )
                        }
                    }
                }
        ) {
            Icon(
                imageVector = imageVector,
                contentDescription = contentDescription,
                tint = if (isSelected) (if (showTextIslands) Theme.colors.text else Theme.colors.background) else tint,
                modifier = Modifier
                    .size(size)
                    .clickableNoRippleGestureAware(onClick)
            )
        }
    } else if (iconRes != null) {
        Box(
            modifier = Modifier
                .size(size)
                .drawBehind {
                    if (isSelected) {
                        if (textIslandsShape == 0) {
                            drawCircle(
                                color = highlightColor,
                                radius = size.toPx() / 2f + 4.dp.toPx()
                            )
                        } else {
                            val corner = ShapeHelper.getCornerRadius(
                                textIslandsShape = textIslandsShape,
                                height = size.toPx(),
                                density = density
                            )
                            drawRoundRect(
                                color = highlightColor,
                                size = Size(size.toPx() + 8.dp.toPx(), size.toPx() + 8.dp.toPx()),
                                cornerRadius = corner,
                                topLeft = Offset(-4.dp.toPx(), -4.dp.toPx())
                            )
                        }
                    }
                }
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = contentDescription,
                colorFilter = ColorFilter.tint(if (isSelected) Theme.colors.background else tint),
                modifier = Modifier
                    .size(size)
                    .clickableNoRippleGestureAware(onClick)
            )
        }
    }
}
@Composable
fun AudioWidgetStylePreview(state: HomeUiRenderState, style: Int) {
    HomeMediaWidget(
        state = state.copy(audioWidgetStyle = style, showMediaWidget = true),
        callbacks = HomeUiCallbacks(
            onAppClick = {}, onAppLongClick = {}, onClockClick = {}, onDateClick = {}, onBatteryClick = {},
            onNotificationCountClick = {}, onBottomWidgetClick = {}, onMediaAction = {}, onSwipeLeft = {},
            onSwipeRight = {}, onPageDelta = {}, onRootLongPress = {}
        ),
        showTextIslands = state.textIslands,
        textIslandsInverted = state.textIslandsInverted,
        textIslandsShape = state.textIslandsShape,
        alwaysOn = true
    )
}
