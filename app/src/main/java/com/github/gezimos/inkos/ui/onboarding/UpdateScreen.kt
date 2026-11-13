package com.github.gezimos.inkos.ui.onboarding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.SwipeVertical
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.github.gezimos.inkos.R
import com.github.gezimos.inkos.style.SettingsTheme
import com.github.gezimos.inkos.style.scaled

class UpdateFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setContent {
                UpdateScreen.Show(onBack = { findNavController().popBackStack() })
            }
        }
    }
}

object UpdateScreen {

    private enum class Mock { Layouts, Columns }

    private class Page(
        val title: Int,
        val description: Int,
        val icon: ImageVector? = null,
        val mock: Mock? = null,
        val paths: List<List<Int>>
    )

    private val pages = listOf(
        Page(
            R.string.home_layout, R.string.update_desc_layout, mock = Mock.Layouts,
            paths = listOf(
                listOf(R.string.settings_name, R.string.settings_home_title, R.string.row_app_style, R.string.home_layout),
                listOf(R.string.edit_mode, R.string.home_item_apps, R.string.home_layout)
            )
        ),
        Page(
            R.string.home_apps_columns, R.string.update_desc_columns, mock = Mock.Columns,
            paths = listOf(
                listOf(R.string.settings_name, R.string.settings_home_title, R.string.row_pages_other, R.string.home_apps_columns),
                listOf(R.string.edit_mode, R.string.home_item_apps, R.string.home_apps_columns)
            )
        ),
        Page(
            R.string.edit_mode, R.string.update_desc_edit, icon = Icons.Rounded.Edit,
            paths = listOf(listOf(R.string.action_quick_menu, R.string.edit_mode))
        ),
        Page(
            R.string.audio_widget_style, R.string.update_desc_media, icon = Icons.Rounded.MusicNote,
            paths = listOf(listOf(R.string.edit_mode, R.string.bottom_widget, R.string.audio_widget_style))
        ),
        Page(
            R.string.update_widget_clock_title, R.string.update_desc_widget_clock, icon = Icons.Rounded.Widgets,
            paths = listOf(listOf(R.string.edit_mode, R.string.clock_section, R.string.row_clock_style, R.string.clock_module_widget))
        ),
        Page(
            R.string.update_date_styles_title, R.string.update_desc_date, icon = Icons.Rounded.CalendarToday,
            paths = listOf(listOf(R.string.edit_mode, R.string.date_section, R.string.row_date_style))
        ),
        Page(
            R.string.tooltip_app_folders_title, R.string.update_desc_folders, icon = Icons.Rounded.Folder,
            paths = listOf(listOf(R.string.app_drawer, R.string.app_folder_add))
        ),
        Page(
            R.string.shortcut_widgets_short, R.string.update_desc_widgets, icon = Icons.Rounded.Widgets,
            paths = listOf(
                listOf(R.string.settings_name, R.string.settings_gestures_title, R.string.shortcut_widgets_short),
                listOf(R.string.app_drawer, R.string.shortcut_widgets_short)
            )
        ),
        Page(
            R.string.bottom_widget_total_usage, R.string.update_desc_usage, icon = Icons.Rounded.HourglassBottom,
            paths = listOf(listOf(R.string.edit_mode, R.string.bottom_widget, R.string.bottom_widget_total_usage))
        ),
        Page(
            R.string.update_swipes_title, R.string.update_desc_swipes, icon = Icons.Rounded.SwipeVertical,
            paths = listOf(listOf(R.string.settings_name, R.string.settings_gestures_title))
        ),
        Page(
            R.string.dpad_keypad_settings_title, R.string.update_desc_keymapper, icon = Icons.Rounded.Dialpad,
            paths = listOf(listOf(R.string.settings_name, R.string.dpad_keypad_settings_title))
        ),
        Page(
            R.string.update_font_weight_title, R.string.update_desc_weight, icon = Icons.Rounded.FormatBold,
            paths = listOf(
                listOf(R.string.settings_name, R.string.fonts_settings_title, R.string.home_item_clock, R.string.typo_weight),
                listOf(R.string.edit_mode, R.string.clock_section, R.string.clock_font, R.string.typo_weight)
            )
        ),
        Page(
            R.string.update_languages_title, R.string.update_desc_languages, icon = Icons.Rounded.Language,
            paths = listOf(listOf(R.string.settings_name, R.string.settings_advanced_title, R.string.app_language))
        )
    )

    @Composable
    fun Show(onBack: () -> Unit = {}) {
        GuideScreen.Pager(
            bigTitle = stringResource(R.string.update_title),
            totalPages = pages.size,
            subtitle = { stringResource(R.string.update_subtitle) },
            onBack = onBack
        ) { page, titleFontSize, bodyFontSize, screenScale, textColor ->
            PageContent(pages[page.coerceIn(0, pages.lastIndex)], titleFontSize, bodyFontSize, screenScale, textColor)
        }
    }

    @Composable
    private fun PageContent(page: Page, titleFontSize: TextUnit, bodyFontSize: TextUnit, screenScale: Float, textColor: Color) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp.scaled(screenScale)),
                contentAlignment = Alignment.CenterStart
            ) {
                when {
                    page.mock != null -> MockCanvas(page.mock, screenScale, textColor)
                    page.icon != null -> Icon(
                        imageVector = page.icon,
                        contentDescription = null,
                        tint = textColor,
                        modifier = Modifier.size(64.dp.scaled(screenScale))
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp.scaled(screenScale)))
            Text(
                text = stringResource(page.title),
                style = SettingsTheme.typography.title,
                fontSize = (titleFontSize.value * 1.25f).sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
            Spacer(modifier = Modifier.height(8.dp.scaled(screenScale)))
            Text(
                text = stringResource(page.description),
                style = SettingsTheme.typography.body,
                fontSize = bodyFontSize,
                lineHeight = (bodyFontSize.value * 1.35f).sp,
                color = textColor
            )
            Spacer(modifier = Modifier.height(16.dp.scaled(screenScale)))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp.scaled(screenScale))) {
                page.paths.forEach { path ->
                    val text = path.map { stringResource(it) }.joinToString(" / ")
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp.scaled(screenScale))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = textColor,
                            modifier = Modifier.size(16.dp.scaled(screenScale))
                        )
                        Text(
                            text = text,
                            style = SettingsTheme.typography.title,
                            fontSize = (bodyFontSize.value * 0.9f).sp,
                            color = textColor
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun MockCanvas(mock: Mock, screenScale: Float, color: Color) {
        val phones = if (mock == Mock.Layouts) 3 else 1
        Canvas(
            modifier = Modifier
                .width((54 * phones + 14 * (phones - 1)).dp.scaled(screenScale))
                .height(96.dp.scaled(screenScale))
        ) {
            val phoneWidth = 54.dp.toPx() * screenScale
            val gap = 14.dp.toPx() * screenScale
            repeat(phones) { index ->
                val left = index * (phoneWidth + gap)
                phone(left, phoneWidth, color)
                when {
                    mock == Mock.Columns -> {
                        clockBar(left, phoneWidth, 0.14f, color)
                        appLines(left, phoneWidth, 0.42f, color, columns = 2)
                    }
                    index == 0 -> {
                        clockBar(left, phoneWidth, 0.14f, color)
                        appLines(left, phoneWidth, 0.42f, color)
                    }
                    index == 1 -> {
                        clockBar(left, phoneWidth, 0.14f, color)
                        appLines(left, phoneWidth, 0.28f, color)
                    }
                    else -> {
                        clockBar(left, phoneWidth, 0.46f, color)
                        appLines(left, phoneWidth, 0.62f, color)
                    }
                }
            }
        }
    }

    private fun DrawScope.phone(left: Float, width: Float, color: Color) {
        val stroke = 1.5.dp.toPx()
        drawRoundRect(
            color = color,
            topLeft = Offset(left + stroke / 2, stroke / 2),
            size = Size(width - stroke, size.height - stroke),
            cornerRadius = CornerRadius(6.dp.toPx()),
            style = Stroke(width = stroke)
        )
    }

    private fun DrawScope.clockBar(left: Float, width: Float, top: Float, color: Color) {
        drawLine(
            color = color,
            start = Offset(left + width * 0.18f, size.height * top),
            end = Offset(left + width * 0.6f, size.height * top),
            strokeWidth = 5.dp.toPx(),
            cap = StrokeCap.Round
        )
    }

    private fun DrawScope.appLines(left: Float, width: Float, top: Float, color: Color, columns: Int = 1) {
        val rowGap = size.height * 0.11f
        repeat(3) { row ->
            val y = size.height * top + row * rowGap
            repeat(columns) { column ->
                val start = if (columns == 1) 0.18f else 0.16f + column * 0.38f
                val length = if (columns == 1) 0.5f else 0.28f
                drawLine(
                    color = color,
                    start = Offset(left + width * start, y),
                    end = Offset(left + width * (start + length), y),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}
