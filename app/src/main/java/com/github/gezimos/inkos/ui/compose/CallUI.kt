package com.github.gezimos.inkos.ui.compose

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalCursorBlinkEnabled
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.gezimos.inkos.AppsDrawerUiState
import com.github.gezimos.inkos.R
import com.github.gezimos.inkos.helper.HighlightHelper
import com.github.gezimos.inkos.helper.drawHighlight
import com.github.gezimos.inkos.style.Theme
import com.github.gezimos.inkos.style.rememberScreenScale
import com.github.gezimos.inkos.style.scaled

data class CallContactRow(
    val id: String,
    val lookupKey: String,
    val name: String,
    val number: String
)

@Composable
fun CallLayout(
    uiState: AppsDrawerUiState,
    number: TextFieldValue,
    onNumberChange: (TextFieldValue) -> Unit,
    matches: List<CallContactRow>,
    selectedIndex: Int,
    isDpadMode: Boolean,
    numberFocusRequester: FocusRequester,
    onContactClick: (CallContactRow) -> Unit,
    onDialClick: () -> Unit
) {
    val screenScale = rememberScreenScale()
    val ctx = LocalContext.current
    val customPath = uiState.customFontPath
    val typefaceNullable = remember(uiState.appsFont, customPath) {
        uiState.appsFont.getFont(ctx, customPath)
    }
    val fontFamily = remember(typefaceNullable) {
        if (typefaceNullable != null) FontFamily(typefaceNullable) else FontFamily.Default
    }
    val fontSize = uiState.appDrawerSize.sp.scaled(screenScale)
    val horizontalAlignment = when (uiState.appDrawerAlignment) {
        1 -> Alignment.CenterHorizontally
        2 -> Alignment.End
        else -> Alignment.Start
    }

    Column(modifier = Modifier.fillMaxSize()) {
        NumberField(
            number = number,
            onNumberChange = onNumberChange,
            fontFamily = fontFamily,
            fontSize = fontSize,
            gap = uiState.appDrawerGap.dp,
            focusRequester = numberFocusRequester,
            alignment = uiState.appDrawerAlignment,
            onGo = onDialClick
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Top,
            userScrollEnabled = false,
            horizontalAlignment = horizontalAlignment
        ) {
            itemsIndexed(matches, key = { _, c -> c.id }) { index, contact ->
                CallRow(
                    primary = contact.name,
                    secondary = contact.number,
                    isSelected = isDpadMode && selectedIndex == index,
                    uiState = uiState,
                    fontFamily = fontFamily,
                    fontSize = fontSize,
                    gap = uiState.appDrawerGap.dp,
                    onClick = { onContactClick(contact) }
                )
            }
            if (number.text.isNotEmpty()) {
                item(key = "dial_raw") {
                    CallRow(
                        primary = stringResource(R.string.call_dial_number, number.text),
                        secondary = null,
                        isSelected = isDpadMode && selectedIndex == matches.size,
                        uiState = uiState,
                        fontFamily = fontFamily,
                        fontSize = fontSize,
                        gap = uiState.appDrawerGap.dp,
                        onClick = onDialClick
                    )
                }
            }
        }
    }
}

@Composable
private fun NumberField(
    number: TextFieldValue,
    onNumberChange: (TextFieldValue) -> Unit,
    fontFamily: FontFamily,
    fontSize: androidx.compose.ui.unit.TextUnit,
    gap: androidx.compose.ui.unit.Dp,
    focusRequester: FocusRequester,
    alignment: Int,
    onGo: () -> Unit
) {
    val textStyle = TextStyle(
        color = Theme.colors.text,
        fontSize = fontSize,
        fontFamily = fontFamily
    )
    // Blinking cursors force partial refreshes, which flicker on e-ink.
    CompositionLocalProvider(LocalCursorBlinkEnabled provides false) {
        BasicTextField(
            value = number,
            onValueChange = onNumberChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = gap)
                .focusRequester(focusRequester),
            textStyle = textStyle,
            cursorBrush = SolidColor(Theme.colors.text),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Go
            ),
            keyboardActions = KeyboardActions(onGo = { onGo() }),
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = when (alignment) {
                        1 -> Arrangement.Center
                        2 -> Arrangement.End
                        else -> Arrangement.Start
                    },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (number.text.isEmpty()) {
                        Text(
                            text = stringResource(R.string.call_number_hint),
                            color = Theme.colors.text.copy(alpha = 0.4f),
                            fontSize = fontSize,
                            fontFamily = fontFamily
                        )
                    }
                    innerTextField()
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CallRow(
    primary: String,
    secondary: String?,
    isSelected: Boolean,
    uiState: AppsDrawerUiState,
    fontFamily: FontFamily,
    fontSize: androidx.compose.ui.unit.TextUnit,
    gap: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit
) {
    val textColor = Theme.colors.text
    val bgColor = Theme.colors.background
    val density = LocalDensity.current
    val padPx = with(density) { 4.dp.toPx() }

    Column(
        modifier = Modifier
            .padding(bottom = gap)
            .combinedClickable(
                onClick = onClick,
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            )
    ) {
        Text(
            text = primary,
            color = HighlightHelper.contentColor(uiState.highlightStyle, isSelected, textColor, bgColor),
            fontSize = fontSize,
            fontFamily = fontFamily,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .graphicsLayer(clip = false)
                .drawBehind {
                    if (!isSelected) return@drawBehind
                    val w = size.width + padPx * 2
                    if (HighlightHelper.isUnderline(uiState.highlightStyle)) {
                        drawHighlight(
                            highlightStyle = HighlightHelper.UNDERLINE,
                            textIslandsShape = uiState.textIslandsShape,
                            color = textColor,
                            topLeft = Offset(-padPx, 0f),
                            size = Size(w, size.height),
                            density = density
                        )
                    } else {
                        drawRoundRect(
                            color = textColor,
                            topLeft = Offset(-padPx, 0f),
                            size = Size(w, size.height),
                            cornerRadius = CornerRadius(4.dp.toPx())
                        )
                    }
                }
        )
        if (!secondary.isNullOrEmpty()) {
            Text(
                text = secondary,
                color = textColor.copy(alpha = 0.6f),
                fontSize = fontSize * 0.75f,
                fontFamily = fontFamily,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
