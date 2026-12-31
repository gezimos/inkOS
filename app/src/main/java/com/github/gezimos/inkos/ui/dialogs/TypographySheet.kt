package com.github.gezimos.inkos.ui.dialogs

import androidx.compose.material.icons.rounded.TextFormat
import androidx.compose.material.icons.rounded.Title
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import com.github.gezimos.inkos.helper.system.VibrationHelper
import com.github.gezimos.inkos.style.SettingsTheme
import com.github.gezimos.inkos.style.Theme
import android.content.Context
import com.github.gezimos.inkos.MainViewModel
import com.github.gezimos.inkos.R
import com.github.gezimos.inkos.data.Constants
import com.github.gezimos.inkos.data.Prefs
import com.github.gezimos.inkos.helper.font.VariableFonts
import java.io.File

class TypeSlider(
    val label: String,
    val value: Int,
    val min: Int,
    val max: Int,
    val default: Int?,
    val step: Int = 1,
    val note: String? = null,
    val onChange: (Int) -> Unit
)

class TypeFont(
    val name: String,
    val typeface: android.graphics.Typeface?,
    val enabled: Boolean,
    val onClick: () -> Unit
)

class TypeRow(
    val label: String,
    val value: String,
    val enabled: Boolean = true,
    val note: String? = null,
    val icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    val onClick: () -> Unit
)

@Composable
fun TypographySheet(
    title: String,
    font: TypeFont?,
    sliders: List<TypeSlider>,
    extraRows: List<TypeRow> = emptyList()
) {
    val values = remember(sliders) { sliders.map { it.value }.toMutableStateList() }
    Column(modifier = Modifier.fillMaxWidth()) {
        SheetTitle(
            title,
            onReset = if (sliders.any { it.default != null }) {
                {
                    sliders.forEachIndexed { i, slider ->
                        val d = slider.default ?: return@forEachIndexed
                        if (values[i] != d) {
                            values[i] = d
                            slider.onChange(d)
                        }
                    }
                }
            } else null,
            resetEnabled = sliders.indices.any { sliders[it].default != null && values[it] != sliders[it].default }
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .fadingScroll()
        ) {
            if (font != null) FontCard(font)
            sliders.forEachIndexed { i, slider ->
                SheetSlider(slider.label, values[i], slider.min, slider.max, slider.default, slider.step, slider.note) {
                    values[i] = it
                    slider.onChange(it)
                }
            }
            if (extraRows.isNotEmpty()) Spacer(modifier = Modifier.height(12.dp))
            extraRows.forEach { row -> SettingRow(row.label, row.value, enabled = row.enabled, note = row.note, icon = row.icon, onClick = row.onClick) }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun FontCard(font: TypeFont) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val screenScale = com.github.gezimos.inkos.style.rememberScreenScale()
    val textColor = Theme.colors.text
    val islandsShape = remember { com.github.gezimos.inkos.data.Prefs(context).textIslandsShape }
    val shape = remember(islandsShape) { com.github.gezimos.inkos.helper.ui.ShapeHelper.getRoundedCornerShape(islandsShape, pillRadius = 12.dp, roundedRadius = 6.dp) }
    val interaction = remember { MutableInteractionSource() }
    val family = remember(font.typeface) { font.typeface?.let { androidx.compose.ui.text.font.FontFamily(it) } }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
            .focusHalo(interaction, shape)
            .clip(shape)
            .border(1.5.dp, textColor, shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = font.enabled,
                onClick = {
                    try { VibrationHelper.trigger(VibrationHelper.Effect.CLICK) } catch (_: Exception) {}
                    font.onClick()
                }
            )
            .alpha(if (font.enabled) 1f else 0.5f)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Aa",
            color = textColor,
            fontFamily = family,
            fontSize = (32 * screenScale).sp,
            lineHeight = (36 * screenScale).sp,
            maxLines = 1
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = font.name,
            color = textColor,
            style = SettingsTheme.typography.item,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        androidx.compose.material3.Icon(
            imageVector = androidx.compose.material.icons.Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = textColor,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
fun SheetSlider(label: String, value: Int, min: Int, max: Int, default: Int?, step: Int = 1, note: String? = null, format: (Int) -> String = { it.toString() }, onChange: (Int) -> Unit) {
    var current by remember(label, value) { mutableIntStateOf(value.coerceIn(min, max)) }
    Spacer(modifier = Modifier.height(12.dp))
    Text(text = "$label: ${format(current)}", style = SettingsTheme.typography.item, color = Theme.colors.text)
    if (note != null) {
        Text(text = note, style = SettingsTheme.typography.item, color = Theme.colors.text, fontSize = SettingsTheme.typography.item.fontSize * 0.7f)
    }
    Spacer(modifier = Modifier.height(8.dp))
    StepperSlider(
        value = current,
        onValueChange = {
            current = it
            onChange(it)
        },
        minValue = min,
        maxValue = max,
        step = step
    )
}

enum class TypeElement(val ctx: String, val labelRes: Int, val pickerRes: Int) {
    Settings("settings", R.string.settings_entry_settings, R.string.settings_font_section),
    Apps("apps", R.string.home_item_apps, R.string.apps_font),
    Clock("clock", R.string.home_item_clock, R.string.clock_font),
    Date("date", R.string.home_item_date, R.string.date_font),
    Quote("quote", R.string.quote_widget_label, R.string.quote_font),
    Labels("notification", R.string.label_notifications, R.string.app_notification_font),
    LettersTitle("lettersTitle", R.string.typo_letters_title, R.string.letters_font),
    LettersBody("notifications", R.string.typo_letters_body, R.string.letters_font)
}

object TypographyEditor {

    class SizeSpec(val value: Int, val min: Int, val max: Int, val default: Int, val set: (Int) -> Unit)

    fun sizeSpec(context: Context, prefs: Prefs, vm: MainViewModel, el: TypeElement): SizeSpec {
        val d = Prefs.defaults(context)
        return when (el) {
            TypeElement.Settings -> SizeSpec(prefs.settingsSize, Constants.MIN_SETTINGS_TEXT_SIZE, Constants.MAX_SETTINGS_TEXT_SIZE, d.settingsSize) { vm.setSettingsSize(it) }
            TypeElement.Apps -> SizeSpec(prefs.appSize, Constants.MIN_APP_SIZE, Constants.MAX_APP_SIZE, d.appSize) { vm.setAppSize(it) }
            TypeElement.Clock -> SizeSpec(prefs.clockSize, Constants.MIN_CLOCK_SIZE, Constants.MAX_CLOCK_SIZE, d.clockSize) { vm.setClockSize(it) }
            TypeElement.Date -> SizeSpec(prefs.dateSize, 10, 64, d.dateSize) { vm.setDateSize(it) }
            TypeElement.Quote -> SizeSpec(prefs.quoteSize, 10, 64, d.quoteSize) { vm.setQuoteSize(it) }
            TypeElement.Labels -> SizeSpec(prefs.labelnotificationsTextSize, Constants.MIN_LABEL_NOTIFICATION_TEXT_SIZE, Constants.MAX_LABEL_NOTIFICATION_TEXT_SIZE, d.labelnotificationsTextSize) { vm.setLabelNotificationsTextSize(it) }
            TypeElement.LettersTitle -> SizeSpec(prefs.lettersTitleSize, 10, 60, d.lettersTitleSize) { vm.setLettersTitleSize(it) }
            TypeElement.LettersBody -> SizeSpec(prefs.notificationsTextSize, Constants.MIN_LABEL_NOTIFICATION_TEXT_SIZE, Constants.MAX_LABEL_NOTIFICATION_TEXT_SIZE, d.notificationsTextSize) { vm.setNotificationsTextSize(it) }
        }
    }

    fun setFont(vm: MainViewModel, el: TypeElement, font: Constants.FontFamily, customPath: String?) {
        when (el) {
            TypeElement.Settings -> vm.setFontFamily(font)
            TypeElement.Apps -> vm.setAppsFont(font)
            TypeElement.Clock -> vm.setClockFont(font)
            TypeElement.Date -> vm.setDateFont(font)
            TypeElement.Quote -> vm.setQuoteFont(font)
            TypeElement.Labels -> vm.setLabelNotificationsFont(font)
            TypeElement.LettersTitle -> vm.setLettersTitleFont(font)
            TypeElement.LettersBody -> vm.setNotificationsFont(font)
        }
        if (el != TypeElement.Settings && font == Constants.FontFamily.Custom && customPath != null) vm.setCustomFontPath(el.ctx, customPath)
    }

    fun weightInfo(context: Context, prefs: Prefs, el: TypeElement): Pair<IntRange, Int>? {
        if (el == TypeElement.Settings) return null
        val font = prefs.getFontForContext(el.ctx)
        val range = VariableFonts.weightRange(context, font, prefs.getCustomFontPathForContext(el.ctx)) ?: return null
        val fontDefault = VariableFonts.defaultWeight(font).coerceIn(range)
        return range to fontDefault
    }

    fun currentWeight(prefs: Prefs, el: TypeElement, info: Pair<IntRange, Int>): Int =
        (prefs.fontWeights()[el.ctx] ?: info.second).coerceIn(info.first)

    fun fontName(prefs: Prefs, el: TypeElement): String = fontDisplayName(prefs, prefs.getFontForContext(el.ctx), el.ctx)

    fun fontNote(context: Context, prefs: Prefs, el: TypeElement): String = context.getString(R.string.font_note, fontName(prefs, el))

    fun fontDisplayName(prefs: Prefs, font: Constants.FontFamily, contextKey: String): String {
        val name = if (font == Constants.FontFamily.Custom) {
            val path = if (contextKey == "notifications") {
                prefs.getCustomFontPath("notifications") ?: prefs.getCustomFontPath("universal")
            } else prefs.getCustomFontPathForContext(contextKey)
            path?.let { File(it).name } ?: font.name
        } else font.name
        return if (name.length > 12) "${name.take(12)}..." else name
    }

    fun summary(context: Context, prefs: Prefs, vm: MainViewModel, el: TypeElement): String {
        val parts = mutableListOf(sizeSpec(context, prefs, vm, el).value.toString())
        weightInfo(context, prefs, el)?.let { parts += currentWeight(prefs, el, it).toString() }
        return parts.joinToString(" · ")
    }


    fun show(
        context: Context,
        dialogManager: ComposeDialogManager,
        vm: MainViewModel,
        prefs: Prefs,
        el: TypeElement,
        title: String = context.getString(el.labelRes),
        fontLocked: Boolean = false,
        pickFont: (onPicked: () -> Unit) -> Unit,
        onClosed: (() -> Unit)? = null,
        onChanged: () -> Unit = {}
    ) {
        val reopen: () -> Unit = {
            show(context, dialogManager, vm, prefs, el, title, fontLocked, pickFont, onClosed, onChanged)
        }
        val d = Prefs.defaults(context)
        val size = sizeSpec(context, prefs, vm, el)
        val weight = weightInfo(context, prefs, el)
        val fontNow = prefs.getFontForContext(el.ctx)
        val typeface = if (fontNow == Constants.FontFamily.Custom) {
            prefs.getCustomFontPathForContext(el.ctx)?.let { Constants.FontFamily.Custom.getFont(context, it) }
        } else fontNow.getFont(context)
        val font = TypeFont(fontName(prefs, el), typeface, !fontLocked) {
            dialogManager.openChild(reopen) {
                pickFont {
                    onChanged()
                    dialogManager.onAfterDismiss = reopen
                }
            }
        }
        val sliders = mutableListOf(
            TypeSlider(context.getString(R.string.typo_size), size.value, size.min, size.max, size.default) { size.set(it); onChanged() }
        )
        if (el == TypeElement.Apps) {
            sliders += TypeSlider(context.getString(R.string.app_padding_size), prefs.textPaddingSize, Constants.MIN_TEXT_PADDING, Constants.MAX_TEXT_PADDING, d.textPaddingSize) { vm.setTextPaddingSize(it); onChanged() }
            if (prefs.homeAppsColumns == 2) {
                sliders += TypeSlider(context.getString(R.string.home_apps_column_gap), prefs.homeAppsColumnGap, 0, 120, d.homeAppsColumnGap, step = 4) { vm.setHomeAppsColumnGap(it); onChanged() }
            }
            sliders += TypeSlider(context.getString(R.string.app_drawer_size), prefs.appDrawerSize, Constants.MIN_APP_SIZE, Constants.MAX_APP_SIZE, d.appDrawerSize) { vm.setAppDrawerSize(it); onChanged() }
        }
        if (weight != null) {
            sliders += TypeSlider(context.getString(R.string.typo_weight), currentWeight(prefs, el, weight), weight.first.first, weight.first.last, weight.second, step = 50) {
                vm.setFontWeight(el.ctx, it); onChanged()
            }
        }
        val extraRows = mutableListOf<TypeRow>()
        if (el == TypeElement.LettersTitle) {
            extraRows += TypeRow(context.getString(R.string.title_label), prefs.lettersTitle, icon = androidx.compose.material.icons.Icons.Rounded.Title) {
                dialogManager.openChild(reopen) {
                    dialogManager.showInputDialog(context, context.getString(R.string.title_label), prefs.lettersTitle) { newTitle ->
                        vm.setLettersTitle(newTitle.replace("\n", ""))
                        onChanged()
                    }
                }
            }
        }
        if (el == TypeElement.Apps) {
            val labels = listOf(context.getString(R.string.app_name_mode_normal), context.getString(R.string.small_caps_apps), context.getString(R.string.app_name_mode_all_caps))
            val mode = when { prefs.allCapsApps -> 2; prefs.smallCapsApps -> 1; else -> 0 }
            extraRows += TypeRow(context.getString(R.string.app_name_mode), labels[mode], icon = androidx.compose.material.icons.Icons.Rounded.TextFormat) {
                val next = (mode + 1) % 3
                vm.setSmallCapsApps(next == 1); vm.setAllCapsApps(next == 2)
                onChanged()
                dialogManager.onAfterDismiss = reopen
                dialogManager.dismissAll()
            }
        }
        dialogManager.showSheet {
            TypographySheet(title = title, font = font, sliders = sliders, extraRows = extraRows)
        }
        dialogManager.onAfterDismiss = onClosed
    }
}

@Composable
fun DrawerSizeGapSheet(vm: MainViewModel, onChanged: () -> Unit = {}) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val ui by vm.homeUiState.collectAsState()
    val defaults = remember { Prefs.defaults(context) }
    Column(modifier = Modifier.fillMaxWidth()) {
        SheetTitle(
            stringResource(R.string.app_size_gap),
            onReset = {
                vm.setAppDrawerGap(defaults.appDrawerGap)
                vm.setAppDrawerSize(defaults.appDrawerSize)
                onChanged()
            },
            resetEnabled = ui.appDrawerGap != defaults.appDrawerGap || ui.appDrawerSize != defaults.appDrawerSize
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .fadingScroll()
        ) {
            SheetSlider(
                label = stringResource(R.string.app_padding_size),
                value = ui.appDrawerGap,
                min = Constants.MIN_TEXT_PADDING,
                max = Constants.MAX_TEXT_PADDING,
                default = defaults.appDrawerGap,
                note = stringResource(R.string.desc_drawer_gap)
            ) { vm.setAppDrawerGap(it); onChanged() }
            SheetSlider(
                label = stringResource(R.string.app_drawer_size),
                value = ui.appDrawerSize,
                min = Constants.MIN_APP_SIZE,
                max = Constants.MAX_APP_SIZE,
                default = defaults.appDrawerSize,
                note = stringResource(R.string.desc_drawer_font_size)
            ) { vm.setAppDrawerSize(it); onChanged() }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
