package com.github.gezimos.inkos.helper

import android.content.Context
import com.github.gezimos.common.showLongToast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.github.gezimos.inkos.ui.dialogs.IconStylePickerSheet
import com.github.gezimos.inkos.ui.dialogs.SheetTabRow
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Add
import com.github.gezimos.inkos.ui.dialogs.focusHalo
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.EditNotifications
import androidx.compose.material.icons.automirrored.rounded.FormatAlignLeft
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.github.gezimos.inkos.ui.compose.rowValueWidth
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.core.os.bundleOf
import androidx.navigation.fragment.findNavController
import com.github.gezimos.inkos.BuildConfig
import com.github.gezimos.inkos.R
import com.github.gezimos.inkos.data.ClockModule
import com.github.gezimos.inkos.data.ClockStyles
import com.github.gezimos.inkos.ui.compose.EditOutline
import com.github.gezimos.inkos.data.Constants
import com.github.gezimos.inkos.data.Prefs
import com.github.gezimos.inkos.helper.utils.ProfileManager
import com.github.gezimos.inkos.helper.utils.VibrationHelper
import com.github.gezimos.inkos.style.SettingsTheme
import com.github.gezimos.inkos.style.Theme
import com.github.gezimos.inkos.style.rememberScreenScale
import com.github.gezimos.inkos.style.scaled
import com.github.gezimos.inkos.ui.compose.SettingsComposable
import com.github.gezimos.inkos.ui.dialogs.ComposeBottomSheetHost
import com.github.gezimos.inkos.ui.dialogs.SheetTitle
import com.github.gezimos.inkos.ui.dialogs.ComposeDialogManager
import com.github.gezimos.inkos.ui.dialogs.clockStylesNote
import com.github.gezimos.inkos.ui.dialogs.ShortcutGroup
import com.github.gezimos.inkos.ui.dialogs.ShortcutItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.lang.ref.WeakReference
object EditModeHelper {
    
    private val _isEditModeActive = MutableStateFlow(false)
    val isEditModeFlow: StateFlow<Boolean> = _isEditModeActive
    private var fontPickerCallback: ((callback: (android.graphics.Typeface, String) -> Unit) -> Unit)? = null

    fun initFontPicker(launcher: (callback: (android.graphics.Typeface, String) -> Unit) -> Unit) {
        fontPickerCallback = launcher
    }

    private val _editOutline = MutableStateFlow<EditOutline?>(null)
    val editOutline: StateFlow<EditOutline?> = _editOutline
    private var pendingOutline: EditOutline? = null

    private var currentSheetRef: WeakReference<ComposeBottomSheetHost>? = null
    private inline var currentSheet: ComposeBottomSheetHost?
        get() = currentSheetRef?.get()
        set(value) { currentSheetRef = value?.let { WeakReference(it) } }
    fun toggleEditMode(): Boolean {
        val newState = !_isEditModeActive.value
        _isEditModeActive.value = newState
        VibrationHelper.trigger(VibrationHelper.Effect.CLICK)
        return newState
    }
    fun isEditMode(): Boolean = _isEditModeActive.value
    fun exitEditMode() {
        _isEditModeActive.value = false
        currentSheet?.dismiss()
        currentSheet = null
        _editOutline.value = null
    }
    private fun buildGestureActions(
        context: Context,
        notificationsEnabled: Boolean,
        includeOpenApp: Boolean
    ): List<Constants.Action> {
        val psm = ProfileManager(context)
        val actions = Constants.Action.entries.filter {
            (psm.isPrivateSpaceSetUp() || it != Constants.Action.TogglePrivateSpace) &&
            (psm.hasWorkProfile() || it != Constants.Action.ToggleWorkProfile)
        }
        val result = actions.filter { action ->
            if (!includeOpenApp && action == Constants.Action.OpenApp) return@filter false
            when (action) {
                Constants.Action.OpenLettersScreen -> notificationsEnabled
                Constants.Action.NextPage, Constants.Action.PreviousPage -> false
                else -> true
            }
        }.toMutableList()
        if (!result.contains(Constants.Action.Brightness)) result.add(Constants.Action.Brightness)
        if (!result.contains(Constants.Action.OpenAppDrawer)) result.add(Constants.Action.OpenAppDrawer)
        if (!result.contains(Constants.Action.ExitLauncher)) result.add(Constants.Action.ExitLauncher)
        if (!result.contains(Constants.Action.LockScreen)) result.add(Constants.Action.LockScreen)
        if (!result.contains(Constants.Action.ShowRecents)) result.add(Constants.Action.ShowRecents)
        if (!result.contains(Constants.Action.OpenQuickSettings)) result.add(Constants.Action.OpenQuickSettings)
        if (!result.contains(Constants.Action.OpenPowerDialog)) result.add(Constants.Action.OpenPowerDialog)
        return result
    }

    private fun getFontDisplayName(prefs: Prefs, font: Constants.FontFamily, contextKey: String): String {
        val fontName = if (font == Constants.FontFamily.Custom) {
            val path = if (contextKey == "notifications") {
                prefs.getCustomFontPath("notifications") ?: prefs.getCustomFontPath("universal")
            } else { prefs.getCustomFontPathForContext(contextKey) }
            path?.let { java.io.File(it).name } ?: font.name
        } else { font.name }
        return if (fontName.length > 12) "${fontName.take(12)}..." else fontName
    }

    private fun showFontPickerDialog(
        context: Context,
        dialogManager: ComposeDialogManager,
        vm: com.github.gezimos.inkos.MainViewModel,
        prefs: Prefs,
        titleResId: Int,
        fontContextKey: String,
        getCurrentFont: () -> Constants.FontFamily,
        setFont: (Constants.FontFamily) -> Unit,
        onUpdate: () -> Unit
    ) {
        val fontFamilyEntries = FontCoverage.selectable().filter { it != Constants.FontFamily.Custom }
        val builtInFontOptions = fontFamilyEntries.map { it.getString(context) }
        val builtInFonts = fontFamilyEntries.map { it.getFont(context) ?: getTrueSystemFont() }
        val oflFontOptions = fontFamilyEntries
            .filter { it != Constants.FontFamily.System }
            .map { it.getString(context) }

        val customFonts = Constants.FontFamily.getAllCustomFonts(context)
        val customFontOptions = customFonts.map { it.first }
        val customFontPaths = customFonts.map { it.second }
        val customFontTypefaces = customFontPaths.map { path ->
            Constants.FontFamily.Custom.getFont(context, path) ?: getTrueSystemFont()
        }

        val hasCustomFontPicker = fontPickerCallback != null

        var selectedIndex: Int? = null
        try {
            val currentFont = getCurrentFont()
            if (currentFont == Constants.FontFamily.Custom) {
                val path = prefs.getCustomFontPathForContext(fontContextKey)
                if (path != null) {
                    val idx = customFontPaths.indexOf(path)
                    if (idx != -1) selectedIndex = builtInFontOptions.size + idx
                }
            } else {
                val idx = fontFamilyEntries.indexOf(currentFont)
                if (idx != -1) selectedIndex = idx
            }
        } catch (_: Exception) {}

        dialogManager.showTabbedFontPicker(
            context = context,
            titleResId = titleResId,
            builtInOptions = builtInFontOptions,
            builtInFonts = builtInFonts,
            customOptions = customFontOptions,
            customFonts = customFontTypefaces,
            selectedIndex = selectedIndex,
            isBuiltInFont = { option -> oflFontOptions.contains(option) },
            onInfoClick = {
                dialogManager.dismissAll()
                dialogManager.showFontLicenseSheet()
            },
            addCustomFontLabel = if (hasCustomFontPicker) context.getString(R.string.add_custom_font) else null,
            onAddCustomFont = if (hasCustomFontPicker) { {
                fontPickerCallback?.invoke { _, path ->
                    vm.setUniversalFontEnabled(false)
                    vm.setCustomFontPath(fontContextKey, path)
                    vm.addCustomFontPath(path)
                    prefs.setCustomFontPath(fontContextKey, path)
                    setFont(Constants.FontFamily.Custom)
                    onUpdate()
                    dialogManager.dismissAll()
                }
            } } else null,
            onItemSelected = { selectedName, isCustom ->
                vm.setUniversalFontEnabled(false)
                if (!isCustom) {
                    val builtInIndex = builtInFontOptions.indexOf(selectedName)
                    if (builtInIndex != -1) {
                        val selectedFont = fontFamilyEntries[builtInIndex]
                        prefs.setCustomFontPath(fontContextKey, "")
                        setFont(selectedFont)
                        onUpdate()
                    }
                } else {
                    val customIndex = customFontOptions.indexOf(selectedName)
                    if (customIndex != -1) {
                        val path = customFontPaths[customIndex]
                        prefs.setCustomFontPath(fontContextKey, path)
                        vm.setCustomFontPath(fontContextKey, path)
                        setFont(Constants.FontFamily.Custom)
                        onUpdate()
                    }
                }
            },
            onItemDeleted = { deletedName, dismiss ->
                val customIndex = customFontOptions.indexOf(deletedName)
                if (customIndex != -1) {
                    val path = customFontPaths[customIndex]
                    vm.removeCustomFontPathByPath(path)
                    prefs.customFontPathMap.filterValues { it == path }.keys.forEach { key ->
                        vm.setCustomFontPath(key, null)
                        when (key) {
                            "universal" -> vm.setUniversalFont(Constants.FontFamily.System)
                            "settings" -> vm.setFontFamily(Constants.FontFamily.System)
                            "apps" -> vm.setAppsFont(Constants.FontFamily.System)
                            "clock" -> vm.setClockFont(Constants.FontFamily.System)
                            "date" -> vm.setDateFont(Constants.FontFamily.System)
                            "quote" -> vm.setQuoteFont(Constants.FontFamily.System)
                            "notification" -> vm.setLabelNotificationsFont(Constants.FontFamily.System)
                            "notifications" -> vm.setNotificationsFont(Constants.FontFamily.System)
                            "lettersTitle" -> vm.setLettersTitleFont(Constants.FontFamily.System)
                        }
                    }
                    onUpdate()
                    dismiss()
                }
            }
        )
    }
    fun showClockSettings(context: Context, fragment: Fragment, prefs: Prefs, onUpdate: () -> Unit) {
        currentSheet?.dismiss()
        pendingOutline = EditOutline.Header

        val dialogManager = ComposeDialogManager(context, fragment.requireActivity())
        dialogManager.onAfterDismiss = { if (fragment.isAdded) showClockSettings(context, fragment, prefs, onUpdate) }
        val vm = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]

        showDialog(context, prefs) {
            val selectedTab = remember { mutableStateOf(0) }
            val screenScale = rememberScreenScale()
            val uiState by vm.homeUiState.collectAsState()
            val hasClock = uiState.hasClock
            val clockTitle = when (selectedTab.value) {
                0 -> stringResource(R.string.tab_style)
                1 -> stringResource(R.string.tab_function)
                2 -> stringResource(R.string.date_row_section)
                else -> stringResource(R.string.tab_gestures)
            }
            SheetTitle(clockTitle)
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                SheetTabRow(
                    selectedIndex = selectedTab.value,
                    tabs = listOf(
                        { Icon(imageVector = Icons.Rounded.TextFields, contentDescription = stringResource(R.string.tab_style)) },
                        { Icon(imageVector = Icons.Rounded.Checklist, contentDescription = stringResource(R.string.tab_function)) },
                        { Icon(imageVector = Icons.Rounded.Event, contentDescription = stringResource(R.string.date_row_section)) },
                        { Icon(imageVector = Icons.Rounded.TouchApp, contentDescription = stringResource(R.string.tab_gestures)) }
                    ),
                    onTabSelected = { selectedTab.value = it }
                )
                Spacer(modifier = Modifier.height(8.dp.scaled(screenScale)))
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                when (selectedTab.value) {
                    0 -> {
                        val dateBuiltIn = ClockStyles.hasBuiltInDate(uiState.effectiveClockStyle) && hasClock
                        val moduleName = stringResource(ClockModule.nameRes(uiState.clockModule))
                        SettingRow(
                            label = stringResource(R.string.clock_date_style),
                            value = if (dateBuiltIn) moduleName else moduleName + " / " + stringResource(uiState.dateStyle.labelRes)
                        ) {
                            currentSheet?.dismiss()
                            dialogManager.showClockDateStylePicker(vm, 0) { onUpdate() }
                        }
                        CycleRow(label = stringResource(R.string.tab_alignment), options = arrayOf(stringResource(R.string.left), stringResource(R.string.center), stringResource(R.string.right)), currentIndex = uiState.clockAlignment.coerceIn(0, 2), showAlignment = true) { nextIndex ->
                            vm.setHomeClockAlignment(nextIndex)
                            onUpdate()
                        }
                        if (hasClock) {
                            SettingRow(label = stringResource(R.string.clock_text_size), value = "${uiState.clockSize}") {
                                currentSheet?.dismiss()
                                dialogManager.showSliderDialog(
                                    context = context,
                                    title = context.getString(R.string.clock_text_size),
                                    minValue = Constants.MIN_CLOCK_SIZE,
                                    maxValue = Constants.MAX_CLOCK_SIZE,
                                    currentValue = uiState.clockSize, defaultValue = Prefs.defaults(context).clockSize,
                                    liveUpdate = true,
                                    onValueSelected = { value ->
                                        vm.setClockSize(value)
                                        onUpdate()
                                    }
                                )
                            }

                            SettingRow(label = stringResource(R.string.clock_font), value = getFontDisplayName(prefs, uiState.clockFont, "clock")) {
                                currentSheet?.dismiss()
                                showFontPickerDialog(
                                    context = context,
                                    dialogManager = dialogManager,
                                    vm = vm,
                                    prefs = prefs,
                                    titleResId = R.string.clock_font,
                                    fontContextKey = "clock",
                                    getCurrentFont = { prefs.clockFont },
                                    setFont = { font ->
                                        vm.setClockFont(font)
                                    },
                                    onUpdate = onUpdate
                                )
                            }
                        }

                        DateStyleRows(context, prefs, vm, uiState, dialogManager, onUpdate)

                        SettingRow(label = stringResource(R.string.fonts_settings_title), value = "") {
                            currentSheet?.dismiss()
                            try {
                                fragment.findNavController().navigate(
                                    R.id.settingsFragment,
                                    bundleOf("initialRoute" to "Fonts")
                                )
                            } catch (_: Exception) {}
                        }
                    }
                    1 -> {
                        // Function tab
                        val effectiveStyle = uiState.effectiveClockStyle

                        if (hasClock) {
                            val clockOptions = arrayOf(stringResource(R.string.option_system), stringResource(R.string.option_24_hour), stringResource(R.string.option_12_hour), stringResource(R.string.option_12_hour_alt))
                            val clockIndex = uiState.clockMode.coerceIn(0, clockOptions.size - 1)
                            SettingRow(label = stringResource(R.string.clock_format), value = clockOptions[clockIndex]) {
                                currentSheet?.dismiss()
                                dialogManager.showSingleChoiceDialog(
                                    context = context,
                                    options = clockOptions,
                                    titleResId = R.string.clock_format,
                                    selectedIndex = clockIndex,
                                    onItemSelected = { label ->
                                        vm.setClockMode(clockOptions.indexOf(label).coerceAtLeast(0))
                                        onUpdate()
                                    }
                                )
                            }
                            DateFormatRow(context, vm, uiState, dialogManager, onUpdate)

                            ToggleRow(stringResource(R.string.show_am_pm), uiState.showAmPm) { checked ->
                                vm.setShowAmPm(checked)
                                onUpdate()
                            }

                            val secondsSupported = ClockStyles.supportsSeconds(effectiveStyle)
                            ToggleRow(
                                stringResource(R.string.show_clock_seconds),
                                uiState.showClockSeconds && secondsSupported,
                                enabled = secondsSupported,
                                note = if (secondsSupported) null else clockStylesNote(context, ClockStyles.SECONDS)
                            ) { checked ->
                                vm.setShowClockSeconds(checked)
                                onUpdate()
                            }

                            val secondClockSupported = ClockStyles.supportsSecondClock(effectiveStyle)
                            ToggleRow(
                                stringResource(R.string.dual_clocks),
                                uiState.showSecondClock && secondClockSupported,
                                enabled = secondClockSupported,
                                note = if (secondClockSupported) null else clockStylesNote(context, ClockStyles.SECOND_CLOCK)
                            ) { checked ->
                                vm.setShowSecondClock(checked)
                                onUpdate()
                            }

                            if (secondClockSupported) {
                                if (uiState.showSecondClock) {
                                    SettingRow(label = stringResource(R.string.second_clock_zone), value = remember(uiState.secondClockZone) { com.github.gezimos.inkos.helper.TimeZones.city(uiState.secondClockZone) }) {
                                        currentSheet?.dismiss()
                                        dialogManager.showTimeZonePicker(uiState.secondClockZone) { zone ->
                                            vm.setSecondClockZone(zone)
                                            onUpdate()
                                        }
                                    }
                                }
                            }
                        }
                        if (!hasClock) DateFormatRow(context, vm, uiState, dialogManager, onUpdate)
                    }
                    2 -> {
                        DateFunctionRows(context, prefs, vm, uiState, dialogManager, onUpdate)
                    }
                    3 -> {
                        // Gestures tab
                        val clickClockActions = buildGestureActions(context, uiState.notificationsEnabled, includeOpenApp = true)
                        val appLabelClickClock = prefs.appClickClock.activityLabel
                        val clickClockDisplay = when (uiState.clickClockAction) {
                            Constants.Action.OpenApp -> if (appLabelClickClock.isEmpty()) context.getString(R.string.open_app) else appLabelClickClock
                            Constants.Action.OpenAppDrawer -> context.getString(R.string.app_drawer)
                            else -> uiState.clickClockAction.getString(context)
                        }
                        SettingRow(label = stringResource(R.string.clock_click_app), value = clickClockDisplay) {
                            currentSheet?.dismiss()
                            dialogManager.showGestureActionPicker(
                                context = context,
                                titleResId = R.string.clock_click_app,
                                flag = Constants.AppDrawerFlag.SetClickClock,
                                allowedActions = clickClockActions,
                                currentAction = uiState.clickClockAction,
                                currentAppLabel = appLabelClickClock,
                                viewModel = vm,
                                onSelect = { action, app ->
                                    if (action == Constants.Action.OpenApp && app != null) {
                                        vm.selectAppForFlag(app, Constants.AppDrawerFlag.SetClickClock)
                                    } else {
                                        vm.setClickClockAction(action)
                                    }
                                    onUpdate()
                                }
                            )
                        }

                        ClickDateRow(context, prefs, vm, uiState, dialogManager, onUpdate)

                        SettingRow(label = stringResource(R.string.edit_all_gestures), value = "") {
                            currentSheet?.dismiss()
                            try {
                                fragment.findNavController().navigate(
                                    R.id.settingsFragment,
                                    bundleOf("initialRoute" to "Gestures")
                                )
                            } catch (_: Exception) {}
                        }

                        SettingRow(label = stringResource(R.string.dpad_keypad_settings_title), value = "") {
                            currentSheet?.dismiss()
                            try {
                                fragment.findNavController().navigate(
                                    R.id.settingsFragment,
                                    bundleOf("initialRoute" to "DpadKeypad")
                                )
                            } catch (_: Exception) {}
                        }
                    }
                }
                }
            }
        }
    }
    fun showHomeVisibilitySettings(context: Context, fragment: Fragment, prefs: Prefs, onUpdate: () -> Unit) {
        currentSheet?.dismiss()
        val vm = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]

        showDialog(context, prefs) {
            val uiState by vm.homeUiState.collectAsState()
            SheetTitle(stringResource(R.string.show_on_home))
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                ToggleRow(stringResource(R.string.home_item_clock), uiState.hasClock) { checked ->
                    vm.setClockVisible(checked)
                    onUpdate()
                }
                ToggleRow(stringResource(R.string.home_item_date), uiState.showDateRow) { checked ->
                    vm.setDateVisible(checked)
                    onUpdate()
                }
                ToggleRow(stringResource(R.string.home_item_apps), uiState.showHomeApps) { checked ->
                    vm.setShowHomeApps(checked)
                    onUpdate()
                }
                ToggleRow(stringResource(R.string.home_item_bottom_widget), uiState.bottomWidgetType != Constants.BottomWidgetType.Disabled.value) { checked ->
                    vm.setBottomWidgetVisible(checked)
                    onUpdate()
                }
                ToggleRow(stringResource(R.string.auto_media_widget_section), uiState.showAudioWidget) { checked ->
                    vm.setShowAudioWidget(checked)
                    onUpdate()
                }
            }
        }
    }

    fun showAudioWidgetSettings(context: Context, fragment: Fragment, prefs: Prefs, onUpdate: () -> Unit) {
        currentSheet?.dismiss()
        pendingOutline = EditOutline.Media

        val dialogManager = ComposeDialogManager(context, fragment.requireActivity())
        dialogManager.onAfterDismiss = { if (fragment.isAdded) showAudioWidgetSettings(context, fragment, prefs, onUpdate) }
        val vm = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]

        showDialog(context, prefs) {
            val uiState by vm.homeUiState.collectAsState()
            SheetTitle(stringResource(R.string.auto_media_widget_section))
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                ToggleRow(stringResource(R.string.show_audio_widget), uiState.showAudioWidget) { checked ->
                    vm.setShowAudioWidget(checked)
                    onUpdate()
                }
                CycleRow(
                    label = stringResource(R.string.audio_widget_position),
                    options = arrayOf(stringResource(R.string.audio_widget_above_bottom), stringResource(R.string.audio_widget_under_date)),
                    currentIndex = uiState.audioWidgetPosition.coerceIn(0, 1)
                ) { nextIndex ->
                    vm.setAudioWidgetPosition(nextIndex)
                    onUpdate()
                }
                SettingRow(
                    label = stringResource(R.string.audio_widget_style),
                    value = stringResource(arrayOf(R.string.option_default, R.string.audio_widget_style_minimal, R.string.audio_widget_style_card, R.string.audio_widget_style_cover)[uiState.audioWidgetStyle.coerceIn(0, 3)])
                ) {
                    currentSheet?.dismiss()
                    dialogManager.showAudioWidgetStylePicker(vm) { onUpdate() }
                }
            }
        }
    }

    @Composable
    private fun ClickDateRow(
        context: Context,
        prefs: Prefs,
        vm: com.github.gezimos.inkos.MainViewModel,
        uiState: com.github.gezimos.inkos.HomeUiState,
        dialogManager: ComposeDialogManager,
        onUpdate: () -> Unit
    ) {
        val clickDateActions = buildGestureActions(context, uiState.notificationsEnabled, includeOpenApp = true)
        val appLabelClickDate = prefs.appClickDate.activityLabel
        val clickDateDisplay = when (uiState.clickDateAction) {
            Constants.Action.OpenApp -> if (appLabelClickDate.isEmpty()) context.getString(R.string.open_app) else appLabelClickDate
            Constants.Action.OpenAppDrawer -> context.getString(R.string.app_drawer)
            else -> uiState.clickDateAction.getString(context)
        }
        SettingRow(label = stringResource(R.string.date_click_app), value = clickDateDisplay) {
            currentSheet?.dismiss()
            dialogManager.showGestureActionPicker(
                context = context,
                titleResId = R.string.date_click_app,
                flag = Constants.AppDrawerFlag.SetClickDate,
                allowedActions = clickDateActions,
                currentAction = uiState.clickDateAction,
                currentAppLabel = appLabelClickDate,
                viewModel = vm,
                onSelect = { action, app ->
                    if (action == Constants.Action.OpenApp && app != null) {
                        vm.selectAppForFlag(app, Constants.AppDrawerFlag.SetClickDate)
                    } else {
                        vm.setClickDateAction(action)
                    }
                    onUpdate()
                }
            )
        }
    }

    @Composable
    private fun DateStyleRows(
        context: Context,
        prefs: Prefs,
        vm: com.github.gezimos.inkos.MainViewModel,
        uiState: com.github.gezimos.inkos.HomeUiState,
        dialogManager: ComposeDialogManager,
        onUpdate: () -> Unit
    ) {
        SettingRow(label = stringResource(R.string.date_text_size), value = "${uiState.dateSize}") {
            currentSheet?.dismiss()
            dialogManager.showSliderDialog(
                context = context,
                title = context.getString(R.string.date_text_size),
                minValue = 10,
                maxValue = 64,
                currentValue = uiState.dateSize, defaultValue = Prefs.defaults(context).dateSize,
                liveUpdate = true,
                onValueSelected = { value ->
                    vm.setDateSize(value)
                    onUpdate()
                }
            )
        }

        SettingRow(label = stringResource(R.string.date_font), value = getFontDisplayName(prefs, uiState.dateFont, "date")) {
            currentSheet?.dismiss()
            showFontPickerDialog(
                context = context,
                dialogManager = dialogManager,
                vm = vm,
                prefs = prefs,
                titleResId = R.string.date_font,
                fontContextKey = "date",
                getCurrentFont = { prefs.getFontForContext("date") },
                setFont = { font ->
                    vm.setDateFont(font)
                },
                onUpdate = onUpdate
            )
        }
    }

    @Composable
    private fun DateFunctionRows(
        context: Context,
        prefs: Prefs,
        vm: com.github.gezimos.inkos.MainViewModel,
        uiState: com.github.gezimos.inkos.HomeUiState,
        dialogManager: ComposeDialogManager,
        onUpdate: () -> Unit
    ) {
        val hasWeatherSource = remember {
            com.github.gezimos.inkos.helper.device.DeviceHelper.hasWeatherSource(context)
        }

        ToggleRow(stringResource(R.string.show_date_row_date), uiState.showDate) { checked ->
            vm.setShowDate(checked)
            vm.refreshDateBattery(context)
            onUpdate()
        }
        ToggleRow(stringResource(R.string.show_battery), uiState.showDateBatteryCombo) { checked ->
            vm.setShowDateBatteryCombo(checked)
            vm.refreshDateBattery(context)
            onUpdate()
        }
        if (hasWeatherSource) {
            ToggleRow(stringResource(R.string.show_weather), uiState.showWeather) { checked ->
                vm.setShowWeather(checked)
                onUpdate()
            }
        }
        ToggleRow(stringResource(R.string.show_date_row_notifications), uiState.showNotificationCount) { checked ->
            vm.setShowNotificationCount(checked)
            onUpdate()
        }

        if (uiState.showNotificationCount) {
            val countSourceOptions = arrayOf(stringResource(R.string.option_simple_tray), stringResource(R.string.option_letters), stringResource(R.string.option_hub), stringResource(R.string.option_android))
            val countIndex = uiState.notificationCountSource.coerceIn(0, countSourceOptions.size - 1)
            SettingRow(label = stringResource(R.string.notification_count_origin), value = countSourceOptions[countIndex]) {
                currentSheet?.dismiss()
                dialogManager.showSingleChoiceDialog(
                    context = context,
                    options = countSourceOptions,
                    titleResId = R.string.notification_count_origin,
                    description = context.getString(R.string.desc_notification_count_origin),
                    selectedIndex = countIndex,
                    onItemSelected = { label ->
                        vm.setNotificationCountSource(countSourceOptions.indexOf(label).coerceAtLeast(0))
                        onUpdate()
                    }
                )
            }
        }

        ToggleRow(stringResource(R.string.date_row_icons), !uiState.hideRowIcons) { checked ->
            vm.setHideRowIcons(!checked)
            onUpdate()
        }
    }

    @Composable
    private fun DateFormatRow(
        context: Context,
        vm: com.github.gezimos.inkos.MainViewModel,
        uiState: com.github.gezimos.inkos.HomeUiState,
        dialogManager: ComposeDialogManager,
        onUpdate: () -> Unit
    ) {
        if (!uiState.showDate) return
        val dateFormatOptions = arrayOf(stringResource(R.string.option_date_format_1), stringResource(R.string.option_date_format_2), stringResource(R.string.option_date_format_3), stringResource(R.string.option_date_format_4), stringResource(R.string.option_date_format_5))
        val dateIndex = uiState.dateFormatStyle.coerceIn(0, dateFormatOptions.size - 1)
        SettingRow(label = stringResource(R.string.date_format), value = dateFormatOptions[dateIndex]) {
            currentSheet?.dismiss()
            dialogManager.showSingleChoiceDialog(
                context = context,
                options = dateFormatOptions,
                titleResId = R.string.date_format,
                selectedIndex = dateIndex,
                onItemSelected = { label ->
                    vm.setDateFormatStyle(dateFormatOptions.indexOf(label).coerceAtLeast(0))
                    vm.refreshDateBattery(context)
                    onUpdate()
                }
            )
        }
    }

    fun showEventsCalendarPicker(
        context: Context,
        dialogManager: ComposeDialogManager,
        viewModel: com.github.gezimos.inkos.MainViewModel,
        prefs: Prefs,
        onComplete: () -> Unit = {}
    ) {
        val calendars = CalendarEventsHelper.loadCalendars(context)
        if (calendars.isEmpty()) {
            android.widget.Toast.makeText(context, context.getString(R.string.events_no_calendar), android.widget.Toast.LENGTH_SHORT).show()
            onComplete()
            return
        }
        val selected = prefs.eventsCalendarIds
        val labels = calendars.map { it.second }
        val checked = calendars.map { selected.isEmpty() || selected.contains(it.first) }.toBooleanArray()
        dialogManager.showMultiChoiceDialog(
            context = context,
            title = context.getString(R.string.events_choose_calendar),
            items = labels.toTypedArray(),
            initialChecked = checked,
            showSelectAll = true,
            onConfirm = { selectedIndices ->
                val ids = selectedIndices.mapNotNull { calendars.getOrNull(it)?.first }.toSet()
                viewModel.setEventsCalendars(if (ids.size == calendars.size) emptySet() else ids)
                onComplete()
            }
        )
    }
    fun showBottomWidgetSettings(context: Context, fragment: Fragment, prefs: Prefs, onUpdate: () -> Unit) {
        currentSheet?.dismiss()
        pendingOutline = EditOutline.BottomWidget
        val dialogManager = ComposeDialogManager(context, fragment.requireActivity())
        dialogManager.onAfterDismiss = { if (fragment.isAdded) showBottomWidgetSettings(context, fragment, prefs, onUpdate) }
        val vm = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]
        val appWidgetHelper = AppWidgetHelper.getInstance(context)
        val bottomWidgetLabels = listOf(
            context.getString(R.string.bottom_widget_disabled),
            context.getString(R.string.bottom_widget_quote),
            context.getString(R.string.bottom_widget_events),
            context.getString(R.string.bottom_widget_android),
            context.getString(R.string.bottom_widget_shortcuts),
            context.getString(R.string.bottom_widget_total_usage),
            context.getString(R.string.bottom_widget_page_dots),
            context.getString(R.string.bottom_widget_media)
        )
        val bottomWidgetValues = listOf(
            Constants.BottomWidgetType.Disabled.value,
            Constants.BottomWidgetType.Quote.value,
            Constants.BottomWidgetType.Events.value,
            Constants.BottomWidgetType.AndroidWidget.value,
            Constants.BottomWidgetType.Shortcuts.value,
            Constants.BottomWidgetType.TotalUsage.value,
            Constants.BottomWidgetType.PageDots.value,
            Constants.BottomWidgetType.Media.value
        )
        showDialog(context, prefs) {
            val selectedTabIndex = remember { mutableStateOf(0) }
            val screenScale = rememberScreenScale()
            val uiState by vm.homeUiState.collectAsState()
            val widgetTitle = when (selectedTabIndex.value) { 0 -> stringResource(R.string.tab_function); 1 -> stringResource(R.string.tab_style); else -> stringResource(R.string.tab_gestures) }
            SheetTitle(widgetTitle)
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                SheetTabRow(
                    selectedIndex = selectedTabIndex.value,
                    tabs = listOf(
                        { Icon(imageVector = Icons.Rounded.Checklist, contentDescription = stringResource(R.string.tab_function), ) },
                        { Icon(imageVector = Icons.Rounded.TextFields, contentDescription = stringResource(R.string.tab_style), ) },
                        { Icon(imageVector = Icons.Rounded.TouchApp, contentDescription = stringResource(R.string.tab_gestures), ) }
                    ),
                    onTabSelected = { selectedTabIndex.value = it }
                )
                Spacer(modifier = Modifier.height(8.dp.scaled(screenScale)))
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                when (selectedTabIndex.value) {
                    0 -> {
                        val currentIdx = bottomWidgetValues.indexOf(uiState.bottomWidgetType).coerceAtLeast(0)
                        SettingRow(label = context.getString(R.string.bottom_widget), value = bottomWidgetLabels.getOrElse(currentIdx) { "" }) {
                            currentSheet?.dismiss()
                            dialogManager.showSingleChoiceDialog(
                                context = context,
                                options = bottomWidgetLabels.toTypedArray(),
                                titleResId = R.string.bottom_widget,
                                selectedIndex = currentIdx,
                                onItemSelected = { selectedLabel ->
                                    val idx = bottomWidgetLabels.indexOf(selectedLabel)
                                    if (idx >= 0) vm.setBottomWidgetType(bottomWidgetValues[idx])
                                    onUpdate()
                                }
                            )
                        }
                        when (uiState.bottomWidgetType) {
                            Constants.BottomWidgetType.Quote.value -> {
                                SettingRow(label = stringResource(R.string.quote_text), value = uiState.quoteText) {
                                    currentSheet?.dismiss()
                                    dialogManager.showInputDialog(context = context, title = context.getString(R.string.quote_text), initialValue = uiState.quoteText) {
                                        vm.setQuoteText(it)
                                        onUpdate()
                                    }
                                }
                            }
                            Constants.BottomWidgetType.Events.value -> {
                                val selectedCalendars = prefs.eventsCalendarIds
                                val calendarDisplayName = if (selectedCalendars.isEmpty()) {
                                    context.getString(R.string.events_all_calendars)
                                } else {
                                    "${selectedCalendars.size}" + context.getString(R.string.count_selected_suffix)
                                }
                                SettingRow(label = context.getString(R.string.events_choose_calendar), value = calendarDisplayName) {
                                    currentSheet?.dismiss()
                                    if (!CalendarEventsHelper.hasCalendarPermission(context)) {
                                        android.widget.Toast.makeText(context, context.getString(R.string.events_grant_permission_subtitle), android.widget.Toast.LENGTH_SHORT).show()
                                        return@SettingRow
                                    }
                                    showEventsCalendarPicker(context, dialogManager, vm, prefs, onUpdate)
                                }
                                val filterLabels = listOf(
                                    context.getString(R.string.events_filter_24h),
                                    context.getString(R.string.events_filter_1week),
                                    context.getString(R.string.events_filter_2weeks),
                                    context.getString(R.string.events_filter_1month),
                                    context.getString(R.string.events_filter_3months)
                                )
                                SettingRow(label = context.getString(R.string.events_filter), value = filterLabels.getOrElse(prefs.eventsFilter) { context.getString(R.string.events_filter_1week) }) {
                                    currentSheet?.dismiss()
                                    dialogManager.showSingleChoiceDialog(
                                        context = context,
                                        options = filterLabels.toTypedArray(),
                                        titleResId = R.string.events_filter,
                                        selectedIndex = prefs.eventsFilter,
                                        onItemSelected = { selectedLabel ->
                                            val idx = filterLabels.indexOf(selectedLabel)
                                            if (idx >= 0) {
                                                vm.setEventsFilter(idx)
                                                onUpdate()
                                            }
                                        }
                                    )
                                }
                                ToggleRow(stringResource(R.string.events_hide_controls), prefs.eventsHideControls) { checked ->
                                    vm.setEventsHideControls(checked)
                                    onUpdate()
                                }
                            }
                            Constants.BottomWidgetType.AndroidWidget.value -> {
                                val currentLabel = appWidgetHelper.getCurrentWidgetLabel() ?: stringResource(R.string.option_none_widget)
                                SettingRow(label = stringResource(R.string.choose_android_widget), value = currentLabel) {
                                    currentSheet?.dismiss()
                                    showWidgetPickerSheet(context, fragment, prefs, appWidgetHelper, vm, onUpdate)
                                }
                                if (uiState.androidWidgetId != -1) {
                                    SettingRow(label = stringResource(R.string.remove_android_widget), value = "") {
                                        currentSheet?.dismiss()
                                        appWidgetHelper.removeWidget()
                                        vm.setAndroidWidgetId(-1)
                                        onUpdate()
                                    }
                                }
                            }
                            Constants.BottomWidgetType.Shortcuts.value -> {
                                val shortcutActions = buildGestureActions(context, uiState.notificationsEnabled, includeOpenApp = true)

                                SettingRow(label = stringResource(R.string.shortcut_left_icon), value = uiState.shortcutLeftIcon.name) {
                                    currentSheet?.dismiss()
                                    dialogManager.showShortcutIconPicker(
                                        currentIcon = uiState.shortcutLeftIcon,
                                        onSelect = { icon ->
                                            vm.setShortcutLeftIcon(icon)
                                            onUpdate()
                                        }
                                    )
                                }
                                val appLabelLeft = prefs.appShortcutLeft.activityLabel
                                val leftDisplay = when (uiState.shortcutLeftAction) {
                                    Constants.Action.OpenApp -> if (appLabelLeft.isEmpty()) context.getString(R.string.open_app) else appLabelLeft
                                    else -> uiState.shortcutLeftAction.getString(context)
                                }
                                SettingRow(label = stringResource(R.string.shortcut_left_action), value = leftDisplay) {
                                    currentSheet?.dismiss()
                                    dialogManager.showGestureActionPicker(
                                        context = context,
                                        titleResId = R.string.bottom_widget,
                                        flag = Constants.AppDrawerFlag.SetShortcutLeft,
                                        allowedActions = shortcutActions,
                                        currentAction = uiState.shortcutLeftAction,
                                        currentAppLabel = appLabelLeft,
                                        viewModel = vm,
                                        onSelect = { action, app ->
                                            if (action == Constants.Action.OpenApp && app != null) {
                                                vm.selectAppForFlag(app, Constants.AppDrawerFlag.SetShortcutLeft)
                                            } else {
                                                vm.setShortcutLeftAction(action)
                                            }
                                            onUpdate()
                                        }
                                    )
                                }

                                SettingRow(label = stringResource(R.string.shortcut_right_icon), value = uiState.shortcutRightIcon.name) {
                                    currentSheet?.dismiss()
                                    dialogManager.showShortcutIconPicker(
                                        currentIcon = uiState.shortcutRightIcon,
                                        onSelect = { icon ->
                                            vm.setShortcutRightIcon(icon)
                                            onUpdate()
                                        }
                                    )
                                }
                                val appLabelRight = prefs.appShortcutRight.activityLabel
                                val rightDisplay = when (uiState.shortcutRightAction) {
                                    Constants.Action.OpenApp -> if (appLabelRight.isEmpty()) context.getString(R.string.open_app) else appLabelRight
                                    else -> uiState.shortcutRightAction.getString(context)
                                }
                                SettingRow(label = stringResource(R.string.shortcut_right_action), value = rightDisplay) {
                                    currentSheet?.dismiss()
                                    dialogManager.showGestureActionPicker(
                                        context = context,
                                                titleResId = R.string.bottom_widget,
                                                flag = Constants.AppDrawerFlag.SetShortcutRight,
                                                allowedActions = shortcutActions,
                                                currentAction = uiState.shortcutRightAction,
                                                currentAppLabel = appLabelRight,
                                                viewModel = vm,
                                                onSelect = { action, app ->
                                                    if (action == Constants.Action.OpenApp && app != null) {
                                                        vm.selectAppForFlag(app, Constants.AppDrawerFlag.SetShortcutRight)
                                                    } else {
                                                        vm.setShortcutRightAction(action)
                                                    }
                                                    onUpdate()
                                                }
                                            )
                                        }

                                // Bottom Page Dots
                                ToggleRow(stringResource(R.string.bottom_widget_page_dots), uiState.shortcutPageDots) { checked ->
                                    vm.setShortcutPageDots(checked)
                                }
                                ToggleRow(stringResource(R.string.hide_outline), uiState.shortcutHideOutline) { checked ->
                                    vm.setShortcutHideOutline(checked)
                                }
                            }
                            Constants.BottomWidgetType.TotalUsage.value -> {
                                val periodOptions = arrayOf(stringResource(R.string.option_today), stringResource(R.string.option_this_week), stringResource(R.string.option_this_month), stringResource(R.string.option_all_time))
                                CycleRow(stringResource(R.string.usage_period), periodOptions, uiState.totalUsagePeriod) { next ->
                                    vm.setTotalUsagePeriod(next)
                                }
                                ScreenTimeToggles(vm, uiState)
                            }
                            else -> {}
                        }
                    }
                    1 -> {
                        if (uiState.bottomWidgetType == Constants.BottomWidgetType.Media.value) {
                            SettingRow(
                                label = stringResource(R.string.audio_widget_style),
                                value = stringResource(arrayOf(R.string.option_default, R.string.audio_widget_style_minimal, R.string.audio_widget_style_card, R.string.audio_widget_style_cover)[uiState.audioWidgetStyle.coerceIn(0, 3)])
                            ) {
                                currentSheet?.dismiss()
                                dialogManager.showAudioWidgetStylePicker(vm) { onUpdate() }
                            }
                        }
                        CycleRow(label = stringResource(R.string.home_quote_alignment), options = arrayOf(stringResource(R.string.left), stringResource(R.string.center), stringResource(R.string.right)), currentIndex = uiState.quoteAlignment.coerceIn(0, 2), showAlignment = true) { nextIndex ->
                            vm.setHomeQuoteAlignment(nextIndex)
                            onUpdate()
                        }
                        when (uiState.bottomWidgetType) {
                            Constants.BottomWidgetType.Quote.value -> {
                                SettingRow(label = stringResource(R.string.quote_size), value = "${uiState.quoteSize}") {
                                    currentSheet?.dismiss()
                                    dialogManager.showSliderDialog(context = context, title = context.getString(R.string.quote_size), minValue = 10, maxValue = 64, currentValue = uiState.quoteSize, liveUpdate = true, defaultValue = Prefs.defaults(context).quoteSize) {
                                        vm.setQuoteSize(it)
                                        onUpdate()
                                    }
                                }
                                SettingRow(label = stringResource(R.string.quote_font_2), value = getFontDisplayName(prefs, uiState.quoteFont, "quote")) {
                                    currentSheet?.dismiss()
                                    showFontPickerDialog(context = context, dialogManager = dialogManager, vm = vm, prefs = prefs, titleResId = R.string.quote_font, fontContextKey = "quote", getCurrentFont = { prefs.quoteFont }, setFont = { vm.setQuoteFont(it) }, onUpdate = onUpdate)
                                }
                            }
                            Constants.BottomWidgetType.Events.value -> {
                                SettingRow(label = stringResource(R.string.quote_size), value = "${uiState.quoteSize}") {
                                    currentSheet?.dismiss()
                                    dialogManager.showSliderDialog(context = context, title = context.getString(R.string.quote_size), minValue = 10, maxValue = 64, currentValue = uiState.quoteSize, liveUpdate = true, defaultValue = Prefs.defaults(context).quoteSize) {
                                        vm.setQuoteSize(it)
                                        onUpdate()
                                    }
                                }
                                SettingRow(label = stringResource(R.string.quote_font_2), value = getFontDisplayName(prefs, uiState.quoteFont, "quote")) {
                                    currentSheet?.dismiss()
                                    showFontPickerDialog(context = context, dialogManager = dialogManager, vm = vm, prefs = prefs, titleResId = R.string.quote_font, fontContextKey = "quote", getCurrentFont = { prefs.quoteFont }, setFont = { vm.setQuoteFont(it) }, onUpdate = onUpdate)
                                }
                            }
                            Constants.BottomWidgetType.Shortcuts.value -> {
                                SettingRow(label = stringResource(R.string.icon_size), value = "${uiState.quoteSize}") {
                                    currentSheet?.dismiss()
                                    dialogManager.showSliderDialog(context = context, title = context.getString(R.string.icon_size), minValue = 10, maxValue = 64, currentValue = uiState.quoteSize, liveUpdate = true, defaultValue = Prefs.defaults(context).quoteSize) {
                                        vm.setQuoteSize(it)
                                        onUpdate()
                                    }
                                }
                            }
                            Constants.BottomWidgetType.TotalUsage.value -> {
                                SettingRow(label = stringResource(R.string.text_size), value = "${uiState.quoteSize}") {
                                    currentSheet?.dismiss()
                                    dialogManager.showSliderDialog(context = context, title = context.getString(R.string.text_size), minValue = 10, maxValue = 64, currentValue = uiState.quoteSize, liveUpdate = true, defaultValue = Prefs.defaults(context).quoteSize) {
                                        vm.setQuoteSize(it)
                                        onUpdate()
                                    }
                                }
                                SettingRow(label = stringResource(R.string.config_font), value = getFontDisplayName(prefs, uiState.quoteFont, "quote")) {
                                    currentSheet?.dismiss()
                                    showFontPickerDialog(context = context, dialogManager = dialogManager, vm = vm, prefs = prefs, titleResId = R.string.quote_font, fontContextKey = "quote", getCurrentFont = { prefs.quoteFont }, setFont = { vm.setQuoteFont(it) }, onUpdate = onUpdate)
                                }
                            }
                            Constants.BottomWidgetType.AndroidWidget.value -> {
                                WidgetColorsRow(context, page = false)
                                SettingRow(label = stringResource(R.string.quote_text_size), value = "${uiState.androidWidgetHeight}dp / ${uiState.androidWidgetMarginStart}% / ${uiState.androidWidgetMarginEnd}%") {
                                    currentSheet?.dismiss()
                                    showDialog(context, prefs) {
                                        var height by remember { androidx.compose.runtime.mutableIntStateOf(prefs.androidWidgetHeight) }
                                        var leftMargin by remember { androidx.compose.runtime.mutableIntStateOf(prefs.androidWidgetMarginStart) }
                                        var rightMargin by remember { androidx.compose.runtime.mutableIntStateOf(prefs.androidWidgetMarginEnd) }

                                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                            Text(stringResource(R.string.widget_height_label) + "${height}dp", style = SettingsTheme.typography.item, color = Theme.colors.text)
                                            com.github.gezimos.inkos.ui.dialogs.StepperSlider(
                                                value = height,
                                                onValueChange = { value ->
                                                    height = value
                                                    vm.setAndroidWidgetHeight(value)
                                                    onUpdate()
                                                },
                                                minValue = Constants.MIN_ANDROID_WIDGET_HEIGHT,
                                                maxValue = Constants.MAX_ANDROID_WIDGET_HEIGHT,
                                                defaultValue = Prefs.defaults(context).androidWidgetHeight
                                            )

                                            Text(stringResource(R.string.left_margin_label) + "${leftMargin}%", style = SettingsTheme.typography.item, color = Theme.colors.text)
                                            com.github.gezimos.inkos.ui.dialogs.StepperSlider(
                                                value = leftMargin,
                                                onValueChange = { value ->
                                                    leftMargin = value
                                                    vm.setAndroidWidgetMarginStart(value)
                                                    onUpdate()
                                                },
                                                minValue = 0,
                                                maxValue = Constants.MAX_ANDROID_WIDGET_MARGIN,
                                                defaultValue = Prefs.defaults(context).androidWidgetMarginStart
                                            )

                                            Text(stringResource(R.string.right_margin_label) + "${rightMargin}%", style = SettingsTheme.typography.item, color = Theme.colors.text)
                                            com.github.gezimos.inkos.ui.dialogs.StepperSlider(
                                                value = rightMargin,
                                                onValueChange = { value ->
                                                    rightMargin = value
                                                    vm.setAndroidWidgetMarginEnd(value)
                                                    onUpdate()
                                                },
                                                minValue = 0,
                                                maxValue = Constants.MAX_ANDROID_WIDGET_MARGIN,
                                                defaultValue = Prefs.defaults(context).androidWidgetMarginEnd
                                            )
                                        }
                                    }
                                }
                            }
                            else -> {}
                        }
                        SettingRow(label = stringResource(R.string.fonts_settings_title), value = "") {
                            currentSheet?.dismiss()
                            try {
                                fragment.findNavController().navigate(
                                    R.id.settingsFragment,
                                    bundleOf("initialRoute" to "Fonts")
                                )
                            } catch (_: Exception) {}
                        }
                    }
                    2 -> {
                        when (uiState.bottomWidgetType) {
                            Constants.BottomWidgetType.Quote.value -> {
                                val quoteActions = buildGestureActions(context, uiState.notificationsEnabled, includeOpenApp = true)
                                val appLabelQuote = prefs.appQuoteWidget.activityLabel
                                val quoteDisplay = when (uiState.quoteAction) {
                                    Constants.Action.OpenApp -> if (appLabelQuote.isEmpty()) context.getString(R.string.open_app) else appLabelQuote
                                    Constants.Action.OpenAppDrawer -> context.getString(R.string.app_drawer)
                                    else -> uiState.quoteAction.getString(context)
                                }
                                SettingRow(label = stringResource(R.string.click_quote_action), value = quoteDisplay) {
                                    currentSheet?.dismiss()
                                    dialogManager.showGestureActionPicker(
                                        context = context,
                                        titleResId = R.string.quote_click_app,
                                        flag = Constants.AppDrawerFlag.SetQuoteWidget,
                                        allowedActions = quoteActions,
                                        currentAction = uiState.quoteAction,
                                        currentAppLabel = appLabelQuote,
                                        viewModel = vm,
                                        onSelect = { action, app ->
                                            if (action == Constants.Action.OpenApp && app != null) {
                                                vm.selectAppForFlag(app, Constants.AppDrawerFlag.SetQuoteWidget)
                                            } else {
                                                vm.setQuoteAction(action)
                                            }
                                            onUpdate()
                                        }
                                    )
                                }
                            }
                            else -> {}
                        }
                        SettingRow(label = stringResource(R.string.edit_all_gestures), value = "") {
                            currentSheet?.dismiss()
                            try { fragment.findNavController().navigate(R.id.settingsFragment, bundleOf("initialRoute" to "Gestures")) } catch (_: Exception) {}
                        }

                        SettingRow(label = stringResource(R.string.dpad_keypad_settings_title), value = "") {
                            currentSheet?.dismiss()
                            try { fragment.findNavController().navigate(R.id.settingsFragment, bundleOf("initialRoute" to "DpadKeypad")) } catch (_: Exception) {}
                        }
                    }
                }
                }
            }
        }
    }
    fun showBackgroundSettings(context: Context, fragment: Fragment, prefs: Prefs, onUpdate: () -> Unit) {
        currentSheet?.dismiss()

        val dialogManager = ComposeDialogManager(context, fragment.requireActivity())
        dialogManager.onAfterDismiss = { if (fragment.isAdded) showBackgroundSettings(context, fragment, prefs, onUpdate) }
        val vm = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]
        
        showDialog(context, prefs) {
            val selectedTabIndex = remember { mutableStateOf(0) }
            val screenScale = rememberScreenScale()
            val uiState by vm.homeUiState.collectAsState()
            val bgTitle = when (selectedTabIndex.value) { 0 -> stringResource(R.string.tab_theme); 1 -> stringResource(R.string.tab_alignment); 2 -> stringResource(R.string.tab_islands_corners); else -> stringResource(R.string.tab_gestures) }
            SheetTitle(bgTitle)
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                SheetTabRow(
                    selectedIndex = selectedTabIndex.value,
                    tabs = listOf(
                        { Icon(imageVector = Icons.Rounded.Palette, contentDescription = stringResource(R.string.tab_theme), ) },
                        { Icon(imageVector = Icons.AutoMirrored.Rounded.FormatAlignLeft, contentDescription = stringResource(R.string.tab_alignment), ) },
                        { Icon(imageVector = Icons.AutoMirrored.Rounded.ViewList, contentDescription = stringResource(R.string.tab_islands_corners), ) },
                        { Icon(imageVector = Icons.Rounded.TouchApp, contentDescription = stringResource(R.string.tab_gestures), ) }
                    ),
                    onTabSelected = { selectedTabIndex.value = it }
                )
                Spacer(modifier = Modifier.height(8.dp.scaled(screenScale)))
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                when (selectedTabIndex.value) {
                    0 -> {
                        // Theme tab

                        SettingRow(label = stringResource(R.string.theme_mode_2), value = when (uiState.appTheme) {
                            Constants.Theme.Dark -> Constants.Theme.Dark.getString(context)
                            Constants.Theme.Light -> Constants.Theme.Light.getString(context)
                            else -> Constants.Theme.System.getString(context)
                        }) {
                            currentSheet?.dismiss()
                            val themeOptions = arrayOf(
                                Constants.Theme.Light,
                                Constants.Theme.Dark,
                                Constants.Theme.System
                            )
                            val selectedIndex = themeOptions.indexOf(uiState.appTheme).coerceAtLeast(0)
                            dialogManager.showSingleChoiceDialog(
                                context = context,
                                options = themeOptions,
                                titleResId = R.string.theme_mode,
                                selectedIndex = selectedIndex,
                                onItemSelected = { newTheme ->
                                    vm.setAppTheme(newTheme)
                                    try {
                                        fragment.requireActivity().recreate()
                                    } catch (_: Exception) {
                                        try { vm.refreshHomeAppsUiState(fragment.requireContext()) } catch (_: Exception) {}
                                    }
                                    onUpdate()
                                }
                            )
                        }

                        SettingRow(label = stringResource(R.string.chosen_theme), value = com.github.gezimos.inkos.ui.compose.getChosenThemeDisplayName(context)) {
                            currentSheet?.dismiss()
                            fragment.findNavController().navigate(R.id.themePresetsFragment)
                        }

                        ColorSettingRow(
                            label = stringResource(R.string.element_colors),
                            color1 = Color(uiState.backgroundColor),
                            color2 = Color(uiState.textColor),
                        ) {
                            currentSheet?.dismiss()
                            fragment.findNavController().navigate(R.id.colorEditorFragment)
                        }

                        val wallpaperVis = 100 - (uiState.backgroundOpacity.coerceIn(0, 255) * 100 / 255)
                        SettingRow(label = stringResource(R.string.wallpaper_visibility), value = "$wallpaperVis%") {
                            showWallpaperVisibilitySettings(context, fragment, prefs)
                        }

                        SettingRow(label = stringResource(R.string.wallpaper), value = stringResource(R.string.set)) {
                            currentSheet?.dismiss()
                            fragment.findNavController().navigate(R.id.wallpaperFragment)
                        }

                        ToggleRow(stringResource(R.string.show_status_bar), uiState.showStatusBar) { checked ->
                            vm.setShowStatusBar(checked)
                            val activity = fragment.requireActivity()
                            if (checked) showStatusBar(activity) else hideStatusBar(activity)
                            onUpdate()
                            android.os.Handler(android.os.Looper.getMainLooper()).post {
                                if (fragment.isAdded) showBackgroundSettings(context, fragment, prefs, onUpdate)
                            }
                        }
                    }
                    1 -> {
                        // Alignment tab

                        val alignmentOptions = arrayOf(stringResource(R.string.left), stringResource(R.string.center), stringResource(R.string.right))

                        CycleRow(label = context.getString(R.string.clock_date_alignment), options = alignmentOptions, currentIndex = uiState.clockAlignment.coerceIn(0, 2), showAlignment = true) { nextIndex ->
                            vm.setHomeClockAlignment(nextIndex)
                            onUpdate()
                        }

                        CycleRow(label = stringResource(R.string.home_apps_alignment_2), options = alignmentOptions, currentIndex = uiState.homeAlignment.coerceIn(0, 2), showAlignment = true) { nextIndex ->
                            vm.setHomeAlignment(nextIndex)
                            onUpdate()
                        }

                        SettingRow(label = stringResource(R.string.home_layout), value = stringResource(com.github.gezimos.inkos.data.HomeLayout.nameRes(uiState.homeLayout))) {
                            currentSheet?.dismiss()
                            dialogManager.showHomeLayoutPicker(vm) { onUpdate() }
                        }

                        CycleRow(label = context.getString(R.string.home_quote_alignment), options = alignmentOptions, currentIndex = uiState.quoteAlignment.coerceIn(0, 2), showAlignment = true) { nextIndex ->
                            vm.setHomeQuoteAlignment(nextIndex)
                            onUpdate()
                        }

                        SettingRow(label = stringResource(R.string.margin_offset), value = "${uiState.topWidgetMargin}/${uiState.bottomWidgetMargin}/${uiState.homeAppsYOffset}") {
                            currentSheet?.dismiss()
                            showDialog(context, prefs) {
                                var topMargin by remember { androidx.compose.runtime.mutableIntStateOf(prefs.topWidgetMargin) }
                                var bottomMargin by remember { androidx.compose.runtime.mutableIntStateOf(prefs.bottomWidgetMargin) }
                                var yOffset by remember { androidx.compose.runtime.mutableIntStateOf(prefs.homeAppsYOffset) }

                                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                    Text(
                                        stringResource(R.string.top_widget_margin_label) + "$topMargin",
                                        style = SettingsTheme.typography.item,
                                        color = Theme.colors.text
                                    )
                                    com.github.gezimos.inkos.ui.dialogs.StepperSlider(
                                        value = topMargin,
                                        onValueChange = { value ->
                                            topMargin = value
                                            try {
                                                val vmRef = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]
                                                vmRef.setTopWidgetMargin(value)
                                            } catch (_: Exception) {
                                                prefs.topWidgetMargin = value
                                            }
                                            onUpdate()
                                        },
                                        minValue = 0,
                                        maxValue = Constants.MAX_TOP_WIDGET_MARGIN,
                                        defaultValue = Prefs.defaults(context).topWidgetMargin
                                    )

                                    Text(
                                        stringResource(R.string.bottom_widget_margin_label) + "$bottomMargin",
                                        style = SettingsTheme.typography.item,
                                        color = Theme.colors.text
                                    )
                                    com.github.gezimos.inkos.ui.dialogs.StepperSlider(
                                        value = bottomMargin,
                                        onValueChange = { value ->
                                            bottomMargin = value
                                            try {
                                                val vmRef = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]
                                                vmRef.setBottomWidgetMargin(value)
                                            } catch (_: Exception) {
                                                prefs.bottomWidgetMargin = value
                                            }
                                            onUpdate()
                                        },
                                        minValue = 0,
                                        maxValue = Constants.MAX_BOTTOM_WIDGET_MARGIN,
                                        defaultValue = Prefs.defaults(context).bottomWidgetMargin
                                    )

                                    Text(
                                        stringResource(R.string.home_apps_y_offset_label) + "$yOffset",
                                        style = SettingsTheme.typography.item,
                                        color = Theme.colors.text
                                    )
                                    com.github.gezimos.inkos.ui.dialogs.StepperSlider(
                                        value = yOffset,
                                        onValueChange = { value ->
                                            yOffset = value
                                            try {
                                                val vmRef = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]
                                                vmRef.setHomeAppsYOffset(value)
                                            } catch (_: Exception) {
                                                prefs.homeAppsYOffset = value
                                            }
                                            onUpdate()
                                        },
                                        minValue = Constants.MIN_HOME_APPS_Y_OFFSET,
                                        maxValue = uiState.maxHomeAppsYOffset,
                                        defaultValue = Prefs.defaults(context).homeAppsYOffset
                                    )
                                }
                            }
                        }
                    }
                    2 -> {
                        // Islands/Corners tab

                        ToggleRow(stringResource(R.string.text_islands), uiState.textIslands) { checked ->
                            vm.setTextIslands(checked)
                            onUpdate()
                        }

                        ToggleRow(stringResource(R.string.invert_islands), uiState.textIslandsInverted) { checked ->
                            vm.setTextIslandsInverted(checked)
                            onUpdate()
                        }

                        val shapeOptions = arrayOf(stringResource(R.string.option_pill), stringResource(R.string.option_rounded), stringResource(R.string.option_square))
                        CycleRow(
                            label = stringResource(R.string.corners),
                            options = shapeOptions,
                            currentIndex = uiState.textIslandsShape,
                        ) { next ->
                            vm.setTextIslandsShape(next)
                            onUpdate()
                        }

                        val highlightOptions = arrayOf(stringResource(R.string.option_filled), stringResource(R.string.option_underline))
                        CycleRow(
                            label = stringResource(R.string.highlight_style),
                            options = highlightOptions,
                            currentIndex = uiState.highlightStyle,
                        ) { next ->
                            vm.setHighlightStyle(next)
                            onUpdate()
                        }
                    }
                    3 -> {
                        // Gestures tab (Double tap action)
                        val doubleTapActions = buildGestureActions(context, uiState.notificationsEnabled, includeOpenApp = true)
                        val appLabelDoubleTap = prefs.appDoubleTap.activityLabel
                        val doubleTapDisplay = when (uiState.doubleTapAction) {
                            Constants.Action.OpenApp -> appLabelDoubleTap.ifEmpty { uiState.doubleTapAction.getString(context) }
                            Constants.Action.OpenAppDrawer -> context.getString(R.string.app_drawer)
                            else -> uiState.doubleTapAction.getString(context)
                        }
                        SettingRow(label = stringResource(R.string.double_tap_action), value = doubleTapDisplay) {
                            currentSheet?.dismiss()
                            dialogManager.showGestureActionPicker(
                                context = context,
                                titleResId = R.string.double_tap,
                                flag = Constants.AppDrawerFlag.SetDoubleTap,
                                allowedActions = doubleTapActions,
                                currentAction = uiState.doubleTapAction,
                                currentAppLabel = appLabelDoubleTap,
                                viewModel = vm,
                                onSelect = { action, _ ->
                                    vm.setDoubleTapAction(action)
                                    onUpdate()
                                }
                            )
                        }

                        val swipeActions = remember(uiState.notificationsEnabled) {
                            buildGestureActions(context, uiState.notificationsEnabled, includeOpenApp = true) +
                                listOf(Constants.Action.NextPage, Constants.Action.PreviousPage)
                        }
                        val swipeAppLabel: (Constants.AppDrawerFlag) -> String = { flag ->
                            when (flag) {
                                Constants.AppDrawerFlag.SetShortSwipeUp -> prefs.appShortSwipeUp.activityLabel
                                Constants.AppDrawerFlag.SetShortSwipeDown -> prefs.appShortSwipeDown.activityLabel
                                Constants.AppDrawerFlag.SetShortSwipeLeft -> prefs.appShortSwipeLeft.activityLabel
                                Constants.AppDrawerFlag.SetShortSwipeRight -> prefs.appShortSwipeRight.activityLabel
                                Constants.AppDrawerFlag.SetSwipeUp -> prefs.appLongSwipeUp.activityLabel
                                Constants.AppDrawerFlag.SetSwipeDown -> prefs.appLongSwipeDown.activityLabel
                                Constants.AppDrawerFlag.SetSwipeLeft -> prefs.appLongSwipeLeft.activityLabel.ifEmpty { prefs.defaultCameraApp()?.activityLabel.orEmpty() }
                                Constants.AppDrawerFlag.SetSwipeRight -> prefs.appLongSwipeRight.activityLabel.ifEmpty { prefs.defaultDialerApp()?.activityLabel.orEmpty() }
                                else -> ""
                            }
                        }
                        val onSwipeClick: (Constants.AppDrawerFlag, Int) -> Unit = { flag, titleRes ->
                            currentSheet?.dismiss()
                            dialogManager.showGestureActionPicker(
                                context = context,
                                titleResId = titleRes,
                                flag = flag,
                                allowedActions = swipeActions,
                                currentAction = swipeAction(uiState, flag),
                                currentAppLabel = swipeAppLabel(flag),
                                viewModel = vm,
                                onSelect = { action, app ->
                                    if (action == Constants.Action.OpenApp && app != null) vm.selectAppForFlag(app, flag) else setSwipeAction(vm, flag, action)
                                    onUpdate()
                                }
                            )
                        }
                        listOf(R.string.short_swipes_section to false, R.string.long_swipes_section to true).forEach { (titleRes, long) ->
                            Text(
                                text = stringResource(titleRes),
                                style = SettingsTheme.typography.title,
                                color = Theme.colors.text,
                                modifier = Modifier.padding(top = 12.dp, bottom = 8.dp)
                            )
                            com.github.gezimos.inkos.ui.dialogs.SwipeGestureGrid(
                                long = long,
                                state = uiState,
                                appLabel = swipeAppLabel,
                                onClick = onSwipeClick
                            )
                        }
                    }
                }
                }
            }
        }
    }
    private fun swipeAction(state: com.github.gezimos.inkos.HomeUiState, flag: Constants.AppDrawerFlag): Constants.Action = when (flag) {
        Constants.AppDrawerFlag.SetShortSwipeUp -> state.shortSwipeUpAction
        Constants.AppDrawerFlag.SetShortSwipeDown -> state.shortSwipeDownAction
        Constants.AppDrawerFlag.SetShortSwipeLeft -> state.shortSwipeLeftAction
        Constants.AppDrawerFlag.SetShortSwipeRight -> state.shortSwipeRightAction
        Constants.AppDrawerFlag.SetSwipeUp -> state.longSwipeUpAction
        Constants.AppDrawerFlag.SetSwipeDown -> state.longSwipeDownAction
        Constants.AppDrawerFlag.SetSwipeLeft -> state.longSwipeLeftAction
        else -> state.longSwipeRightAction
    }

    private fun setSwipeAction(vm: com.github.gezimos.inkos.MainViewModel, flag: Constants.AppDrawerFlag, action: Constants.Action) {
        when (flag) {
            Constants.AppDrawerFlag.SetShortSwipeUp -> vm.setShortSwipeUpAction(action)
            Constants.AppDrawerFlag.SetShortSwipeDown -> vm.setShortSwipeDownAction(action)
            Constants.AppDrawerFlag.SetShortSwipeLeft -> vm.setShortSwipeLeftAction(action)
            Constants.AppDrawerFlag.SetShortSwipeRight -> vm.setShortSwipeRightAction(action)
            Constants.AppDrawerFlag.SetSwipeUp -> vm.setLongSwipeUpAction(action)
            Constants.AppDrawerFlag.SetSwipeDown -> vm.setLongSwipeDownAction(action)
            Constants.AppDrawerFlag.SetSwipeLeft -> vm.setLongSwipeLeftAction(action)
            Constants.AppDrawerFlag.SetSwipeRight -> vm.setLongSwipeRightAction(action)
            else -> {}
        }
    }

    fun showWidgetPickerSheet(
        context: Context,
        fragment: Fragment,
        prefs: Prefs,
        appWidgetHelper: AppWidgetHelper,
        vm: com.github.gezimos.inkos.MainViewModel,
        onUpdate: () -> Unit
    ) {
        val widgetApps = appWidgetHelper.getInstalledWidgetsByApp()
        if (widgetApps.isEmpty()) {
            android.widget.Toast.makeText(context, context.getString(R.string.toast_no_widgets_available), android.widget.Toast.LENGTH_SHORT).show()
            return
        }

        showDialog(context, prefs) {
            val selectedApp = remember { mutableStateOf<AppWidgetHelper.WidgetApp?>(null) }
            val app = selectedApp.value

            if (app == null) {
                WidgetAppListContent(
                    context = context,
                    widgetApps = widgetApps,
                    onAppSelected = { selectedApp.value = it },
                    onClose = { currentSheet?.dismiss() }
                )
            } else {
                WidgetListContent(
                    app = app,
                    appWidgetHelper = appWidgetHelper,
                    onBack = { selectedApp.value = null },
                    onWidgetPicked = { providerInfo ->
                        currentSheet?.dismiss()
                        appWidgetHelper.pickWidgetFromProvider(
                            providerInfo = providerInfo,
                            onSuccess = { widgetId ->
                                vm.setAndroidWidgetId(widgetId)
                                onUpdate()
                            },
                            onNeedsPermission = { widgetId, bindIntent ->
                                val homeFragment = fragment as? com.github.gezimos.inkos.ui.HomeFragmentCompose
                                if (homeFragment != null) {
                                    homeFragment.pendingWidgetId = widgetId
                                    homeFragment.widgetBindLauncher.launch(bindIntent)
                                }
                            },
                            onNeedsConfigure = { widgetId, configIntent ->
                                val homeFragment = fragment as? com.github.gezimos.inkos.ui.HomeFragmentCompose
                                if (homeFragment != null) {
                                    homeFragment.pendingWidgetId = widgetId
                                    try {
                                        homeFragment.widgetConfigureLauncher.launch(configIntent)
                                    } catch (e: SecurityException) {
                                        android.util.Log.e("EditModeHelper", "Widget configure activity not exported", e)
                                        context.showLongToast(context.getString(R.string.toast_widget_config_unavailable))
                                    }
                                }
                            }
                        )
                    }
                )
            }
        }
    }
    fun showAppSettings(context: Context, fragment: Fragment, prefs: Prefs, initialTabIndex: Int = 0, onUpdate: () -> Unit = {}) {
        currentSheet?.dismiss()
        pendingOutline = EditOutline.Apps

        val dialogManager = ComposeDialogManager(context, fragment.requireActivity())
        dialogManager.onAfterDismiss = { if (fragment.isAdded) showAppSettings(context, fragment, prefs, initialTabIndex, onUpdate) }
        val vm = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]
        
        showDialog(context, prefs) {
        val selectedTabIndex = remember { mutableStateOf(initialTabIndex.coerceIn(0, 3)) }
        val uiState by vm.homeUiState.collectAsState()
        val appTitle = when (selectedTabIndex.value) { 0 -> stringResource(R.string.tab_style); 1 -> stringResource(R.string.tab_icons); 2 -> stringResource(R.string.tab_function); else -> stringResource(R.string.cd_notifications) }
        SheetTitle(appTitle)
        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                SheetTabRow(
                    selectedIndex = selectedTabIndex.value,
                    tabs = listOf(
                        { Icon(imageVector = Icons.Rounded.TextFields, contentDescription = stringResource(R.string.tab_style), ) },
                        { Icon(imageVector = Icons.Rounded.Stars, contentDescription = stringResource(R.string.tab_icons), ) },
                        { Icon(imageVector = Icons.Rounded.Checklist, contentDescription = stringResource(R.string.tab_function), ) },
                        { Icon(imageVector = Icons.Rounded.EditNotifications, contentDescription = stringResource(R.string.cd_notifications), ) }
                    ),
                    onTabSelected = { selectedTabIndex.value = it }
                )
            Spacer(modifier = Modifier.height(16.dp))
            when (selectedTabIndex.value) {
                0 -> {
                    // Style tab

                    SettingRow(label = context.getString(R.string.apps_font), value = getFontDisplayName(prefs, uiState.appsFont, "apps")) {
                        currentSheet?.dismiss()
                        showFontPickerDialog(
                            context = context,
                            dialogManager = dialogManager,
                            vm = vm,
                            prefs = prefs,
                            titleResId = R.string.apps_font,
                            fontContextKey = "apps",
                            getCurrentFont = { prefs.getFontForContext("apps") },
                            setFont = { font ->
                                vm.setAppsFont(font)
                            },
                            onUpdate = onUpdate
                        )
                    }

                    SettingRow(label = stringResource(R.string.app_size_gap), value = "${uiState.appSize}/${uiState.textPaddingSize}") {
                        currentSheet?.dismiss()
                        showDialog(context, prefs) {
                            var appSize by remember { androidx.compose.runtime.mutableIntStateOf(prefs.appSize) }
                            var appGap by remember { androidx.compose.runtime.mutableIntStateOf(prefs.textPaddingSize) }

                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                Text(
                                    stringResource(R.string.app_text_size_label) + "$appSize",
                                    style = SettingsTheme.typography.item,
                                    color = Theme.colors.text
                                )
                                com.github.gezimos.inkos.ui.dialogs.StepperSlider(
                                    value = appSize,
                                    onValueChange = { value ->
                                        appSize = value
                                        vm.setAppSize(value)
                                        onUpdate()
                                    },
                                    minValue = Constants.MIN_APP_SIZE,
                                    maxValue = Constants.MAX_APP_SIZE,
                                    defaultValue = Prefs.defaults(context).appSize
                                )

                                Text(
                                    stringResource(R.string.app_gap_label) + "$appGap",
                                    style = SettingsTheme.typography.item,
                                    color = Theme.colors.text
                                )
                                com.github.gezimos.inkos.ui.dialogs.StepperSlider(
                                    value = appGap,
                                    onValueChange = { value ->
                                        appGap = value
                                        vm.setTextPaddingSize(value)
                                        onUpdate()
                                    },
                                    minValue = Constants.MIN_TEXT_PADDING,
                                    maxValue = Constants.MAX_TEXT_PADDING,
                                    defaultValue = Prefs.defaults(context).textPaddingSize
                                )

                                if (prefs.homeAppsColumns == 2) {
                                    var columnGap by remember { androidx.compose.runtime.mutableIntStateOf(prefs.homeAppsColumnGap) }
                                    Text(
                                        stringResource(R.string.home_apps_column_gap) + ": $columnGap",
                                        style = SettingsTheme.typography.item,
                                        color = Theme.colors.text
                                    )
                                    com.github.gezimos.inkos.ui.dialogs.StepperSlider(
                                        value = columnGap,
                                        onValueChange = { value ->
                                            columnGap = value
                                            vm.setHomeAppsColumnGap(value)
                                            onUpdate()
                                        },
                                        minValue = 0,
                                        maxValue = 120,
                                        step = 4,
                                        defaultValue = Prefs.defaults(context).homeAppsColumnGap
                                    )
                                }
                            }
                        }
                    }

                    

                    val appNameOptions = arrayOf(
                        context.getString(R.string.app_name_mode_normal),
                        context.getString(R.string.small_caps_apps),
                        context.getString(R.string.app_name_mode_all_caps)
                    )
                    val appNameCurrent = when {
                        uiState.smallCapsApps -> 1
                        uiState.allCapsApps -> 2
                        else -> 0
                    }
                    CycleRow(label = stringResource(R.string.app_name_mode), options = appNameOptions, currentIndex = appNameCurrent) { nextIndex ->
                        when (nextIndex) {
                            0 -> { vm.setAllCapsApps(false); vm.setSmallCapsApps(false) }
                            1 -> { vm.setAllCapsApps(false); vm.setSmallCapsApps(true) }
                            2 -> { vm.setAllCapsApps(true); vm.setSmallCapsApps(false) }
                        }
                        onUpdate()
                    }
                    CycleRow(label = stringResource(R.string.home_apps_alignment_2), options = arrayOf(stringResource(R.string.left), stringResource(R.string.center), stringResource(R.string.right)), currentIndex = uiState.homeAlignment.coerceIn(0, 2), showAlignment = true) { nextIndex ->
                        vm.setHomeAlignment(nextIndex)
                        onUpdate()
                    }
                    SettingRow(label = stringResource(R.string.home_layout), value = stringResource(com.github.gezimos.inkos.data.HomeLayout.nameRes(uiState.homeLayout))) {
                        currentSheet?.dismiss()
                        dialogManager.showHomeLayoutPicker(vm) { onUpdate() }
                    }
                    SettingRow(label = stringResource(R.string.fonts_settings_title), value = "") {
                        currentSheet?.dismiss()
                        try {
                            fragment.findNavController().navigate(
                                R.id.settingsFragment,
                                bundleOf("initialRoute" to "Fonts")
                            )
                        } catch (_: Exception) {}
                    }
                }
                1 -> {
                    val packs = remember { IconPackUtility.getInstalledIconPacks(context) }
                    IconStylePickerSheet(
                        currentMode = uiState.iconSourceMode,
                        currentIconPack = uiState.selectedIconPackPackage,
                        iconPacks = packs,
                        showIcons = uiState.showIcons,
                        currentIconShape = uiState.iconShape,
                        onSelect = { mode, packPkg ->
                            if (mode == -1) {
                                vm.setShowIcons(false)
                            } else {
                                vm.setShowIcons(true)
                                vm.setIconSourceMode(mode)
                                if (mode == 3 && packPkg != null) {
                                    vm.setSelectedIconPackPackage(packPkg)
                                }
                            }
                            onUpdate()
                        },
                        onShapeSelect = { shape ->
                            vm.setIconShape(shape)
                            onUpdate()
                        },
                        onGetLawnicons = {
                            currentSheet?.dismiss()
                            dialogManager.showLawniconsInfo()
                        },
                        onDismiss = {}
                    )

                    if (uiState.iconSourceMode == 4) {
                        SettingRow(
                            label = context.getString(R.string.icon_tint_contrast),
                            value = String.format("%.1f×", uiState.iconTintContrast / 10f)
                        ) {
                            currentSheet?.dismiss()
                            dialogManager.showSliderDialog(
                                context = context,
                                title = context.getString(R.string.icon_tint_contrast),
                                minValue = 0, maxValue = 30,
                                currentValue = uiState.iconTintContrast, defaultValue = Prefs.defaults(context).iconTintContrast,
                                onValueSelected = { v ->
                                    vm.setIconTintContrast(v)
                                    onUpdate()
                                }
                            )
                        }
                    }
                }
                2 -> {
                    // Function tab

                    SettingRow(label = stringResource(R.string.nr_apps_pages), value = "${uiState.homeAppsNum}/${uiState.homePagesNum}") {
                        currentSheet?.dismiss()
                        try { Constants.updateMaxHomePages(context) } catch (_: Exception) {}
                        showDialog(context, prefs) {
                            var homeApps by remember { androidx.compose.runtime.mutableIntStateOf(prefs.homeAppsNum) }
                            var homePages by remember { androidx.compose.runtime.mutableIntStateOf(prefs.homePagesNum) }

                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                Text(
                                    stringResource(R.string.number_of_home_apps_label) + "$homeApps",
                                    style = SettingsTheme.typography.item,
                                    color = Theme.colors.text
                                )
                                com.github.gezimos.inkos.ui.dialogs.StepperSlider(
                                    value = homeApps,
                                    onValueChange = { value ->
                                        homeApps = value
                                        vm.setHomeAppsNum(value)
                                        try { Constants.updateMaxHomePages(context) } catch (_: Exception) {}
                                        if (homePages > Constants.MAX_HOME_PAGES) {
                                            homePages = Constants.MAX_HOME_PAGES
                                            vm.setHomePagesNum(homePages)
                                        }
                                        onUpdate()
                                    },
                                    minValue = Constants.MIN_HOME_APPS,
                                    maxValue = Constants.MAX_HOME_APPS,
                                    defaultValue = Prefs.defaults(context).homeAppsNum
                                )

                                Text(
                                    stringResource(R.string.number_of_pages_label) + "$homePages",
                                    style = SettingsTheme.typography.item,
                                    color = Theme.colors.text
                                )
                                com.github.gezimos.inkos.ui.dialogs.StepperSlider(
                                    value = homePages,
                                    onValueChange = { value ->
                                        homePages = value
                                        vm.setHomePagesNum(value)
                                        onUpdate()
                                    },
                                    minValue = Constants.MIN_HOME_PAGES,
                                    maxValue = Constants.MAX_HOME_PAGES,
                                    defaultValue = Prefs.defaults(context).homePagesNum
                                )

                                var dualColumns by remember { mutableStateOf(prefs.homeAppsColumns == 2) }
                                ToggleRow(stringResource(R.string.home_apps_columns), dualColumns) { checked ->
                                    dualColumns = checked
                                    vm.setHomeAppsColumns(if (checked) 2 else 1)
                                    onUpdate()
                                }
                            }
                        }
                    }

                    ToggleRow(stringResource(R.string.page_indicators), uiState.pageIndicatorVisible) { checked ->
                        vm.setPageIndicatorVisible(checked)
                        onUpdate()
                    }

                    // Home page reset (from FeaturesFragment)
                    ToggleRow(context.getString(R.string.home_page_reset), uiState.homeReset) { checked ->
                        vm.setHomeReset(checked)
                        onUpdate()
                    }

                    ToggleRow(context.getString(R.string.extend_home_apps_area), uiState.extendHomeAppsArea) { checked ->
                        vm.setExtendHomeAppsArea(checked)
                        onUpdate()
                    }
                }
                3 -> {
                    // Notifications tab

                    ToggleRow(stringResource(R.string.notification_badge), uiState.showNotificationBadge) { checked ->
                        vm.setShowNotificationBadge(checked)
                        onUpdate()
                    }

                    if (uiState.showNotificationBadge) {
                        val indicators = com.github.gezimos.inkos.data.Constants.NotificationIndicator.entries
                        val currentIdx = uiState.notificationIndicatorStyle.coerceIn(0, indicators.lastIndex)
                        val current = indicators[currentIdx]
                        SettingRow(label = stringResource(R.string.badge_indicator), value = current.symbol) {
                            currentSheet?.dismiss()
                            dialogManager.showBadgeIndicatorPicker(
                                currentIndicator = current,
                                onSelect = { indicator ->
                                    vm.setNotificationIndicatorStyle(indicator.ordinal)
                                    onUpdate()
                                }
                            )
                        }
                    }

                    ToggleRow(stringResource(R.string.label_notifications), uiState.showNotificationText) { checked ->
                        vm.setShowNotificationText(checked)
                        onUpdate()
                    }

                    ToggleRow(stringResource(R.string.media_playing_badge), uiState.showMediaIndicator) { checked ->
                        vm.setShowMediaIndicator(checked)
                        onUpdate()
                    }

                    ToggleRow(stringResource(R.string.show_media_playing_name), uiState.showMediaName) { checked ->
                        vm.setShowMediaName(checked)
                        onUpdate()
                    }

                    // Move Character Limit above the Audio Widget
                    SettingRow(label = stringResource(R.string.badge_character_limit), value = "${uiState.homeAppCharLimit}") {
                        currentSheet?.dismiss()
                        dialogManager.showSliderDialog(
                            context = context,
                            title = context.getString(R.string.badge_character_limit),
                            minValue = 5,
                            maxValue = 50,
                            currentValue = uiState.homeAppCharLimit, defaultValue = Prefs.defaults(context).homeAppCharLimit,
                            liveUpdate = true,
                            onValueSelected = { value ->
                                vm.setHomeAppCharLimit(value)
                                onUpdate()
                            }
                        )
                    }

                    if (uiState.bottomWidgetType != Constants.BottomWidgetType.Media.value) {
                        ToggleRow(stringResource(R.string.show_audio_widget), uiState.showAudioWidget) { checked ->
                            vm.setShowAudioWidget(checked)
                            onUpdate()
                        }
                        if (uiState.showAudioWidget) {
                            CycleRow(
                                label = stringResource(R.string.audio_widget_position),
                                options = arrayOf(stringResource(R.string.audio_widget_above_bottom), stringResource(R.string.audio_widget_under_date)),
                                currentIndex = uiState.audioWidgetPosition.coerceIn(0, 1)
                            ) { nextIndex ->
                                vm.setAudioWidgetPosition(nextIndex)
                                onUpdate()
                            }
                            SettingRow(
                                label = stringResource(R.string.audio_widget_style),
                                value = stringResource(arrayOf(R.string.option_default, R.string.audio_widget_style_minimal, R.string.audio_widget_style_card, R.string.audio_widget_style_cover)[uiState.audioWidgetStyle.coerceIn(0, 3)])
                            ) {
                                currentSheet?.dismiss()
                                dialogManager.showAudioWidgetStylePicker(vm) { onUpdate() }
                            }
                        }
                    }

                    // Link to full notification settings fragment
                    SettingRow(label = stringResource(R.string.all_notification_settings), value = "") {
                        currentSheet?.dismiss()
                        try {
                            fragment.findNavController().navigate(
                                R.id.settingsFragment,
                                bundleOf("initialRoute" to "Notifications")
                            )
                        } catch (_: Exception) {}
                    }
                }
            }
        }
    }
    }
    fun showHomeAppsAndPagesOnly(context: Context, fragment: Fragment, prefs: Prefs, onUpdate: () -> Unit) {
        currentSheet?.dismiss()
        pendingOutline = EditOutline.Apps
        try { Constants.updateMaxHomePages(context) } catch (_: Exception) {}
        showDialog(context, prefs) {
            val vm = try {
                androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]
            } catch (_: Exception) { null }

            var homeApps by remember { androidx.compose.runtime.mutableIntStateOf(prefs.homeAppsNum) }
            var homePages by remember { androidx.compose.runtime.mutableIntStateOf(prefs.homePagesNum) }

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // Home apps slider
                Text(
                    stringResource(R.string.number_of_home_apps_label) + "$homeApps",
                    style = SettingsTheme.typography.item,
                    color = Theme.colors.text
                )
                com.github.gezimos.inkos.ui.dialogs.StepperSlider(
                    value = homeApps,
                    onValueChange = { value ->
                        homeApps = value
                        if (vm != null) vm.setHomeAppsNum(value) else prefs.homeAppsNum = value
                        try { Constants.updateMaxHomePages(context) } catch (_: Exception) {}
                        if (homePages > Constants.MAX_HOME_PAGES) {
                            homePages = Constants.MAX_HOME_PAGES
                            if (vm != null) vm.setHomePagesNum(homePages) else prefs.homePagesNum = homePages
                        }
                        onUpdate()
                    },
                    minValue = Constants.MIN_HOME_APPS,
                    maxValue = Constants.MAX_HOME_APPS,
                    defaultValue = Prefs.defaults(context).homeAppsNum
                )

                // Pages slider
                Text(
                    stringResource(R.string.number_of_pages_label) + "$homePages",
                    style = SettingsTheme.typography.item,
                    color = Theme.colors.text
                )
                com.github.gezimos.inkos.ui.dialogs.StepperSlider(
                    value = homePages,
                    onValueChange = { value ->
                        homePages = value
                        if (vm != null) vm.setHomePagesNum(value) else prefs.homePagesNum = value
                        onUpdate()
                    },
                    minValue = Constants.MIN_HOME_PAGES,
                    maxValue = Constants.MAX_HOME_PAGES,
                    defaultValue = Prefs.defaults(context).homePagesNum
                )

                var dualColumns by remember { mutableStateOf(prefs.homeAppsColumns == 2) }
                ToggleRow(stringResource(R.string.home_apps_columns), dualColumns) { checked ->
                    dualColumns = checked
                    val columns = if (checked) 2 else 1
                    if (vm != null) vm.setHomeAppsColumns(columns) else prefs.homeAppsColumns = columns
                    onUpdate()
                }
            }
        }
    }
    fun showAppDrawerSettings(
        context: Context,
        fragment: Fragment,
        prefs: Prefs,
        onUpdate: () -> Unit,
        folderPickerLauncher: androidx.activity.result.ActivityResultLauncher<android.net.Uri?>? = null,
        contactsPermissionLauncher: androidx.activity.result.ActivityResultLauncher<String>? = null,
        audioPermissionLauncher: androidx.activity.result.ActivityResultLauncher<String>? = null
    ) {
        currentSheet?.dismiss()
        val dialogManager = ComposeDialogManager(context, fragment.requireActivity())
        dialogManager.onAfterDismiss = { if (fragment.isAdded) showAppDrawerSettings(context, fragment, prefs, onUpdate, folderPickerLauncher, contactsPermissionLauncher, audioPermissionLauncher) }
        val vm = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]
        showDialog(context, prefs) {
            val selectedTabIndex = remember { mutableStateOf(0) }
            val screenScale = rememberScreenScale()
            val uiState by vm.homeUiState.collectAsState()
            val drawerState by vm.appsDrawerUiState.collectAsState()
            val drawerTitle = when (selectedTabIndex.value) { 0 -> stringResource(R.string.tab_style); 1 -> stringResource(R.string.search); else -> stringResource(R.string.tab_filtering) }
            SheetTitle(drawerTitle)
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                SheetTabRow(
                    selectedIndex = selectedTabIndex.value,
                    tabs = listOf(
                        { Icon(imageVector = Icons.Rounded.TextFields, contentDescription = stringResource(R.string.tab_style), ) },
                        { Icon(imageVector = Icons.Rounded.Search, contentDescription = stringResource(R.string.search), ) },
                        { Icon(imageVector = Icons.Rounded.FilterList, contentDescription = stringResource(R.string.tab_filtering), ) }
                    ),
                    onTabSelected = { selectedTabIndex.value = it }
                )
                Spacer(modifier = Modifier.height(8.dp.scaled(screenScale)))
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                when (selectedTabIndex.value) {
                    0 -> {
                        SettingRow(label = stringResource(R.string.app_size_gap), value = "${uiState.appDrawerSize}/${uiState.appDrawerGap}") {
                            currentSheet?.dismiss()
                            showDialog(context, prefs) {
                                var drawerSize by remember { androidx.compose.runtime.mutableIntStateOf(uiState.appDrawerSize) }
                                var drawerGap by remember { androidx.compose.runtime.mutableIntStateOf(uiState.appDrawerGap) }

                                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                    Text(
                                        stringResource(R.string.app_size_label) + "$drawerSize",
                                        style = SettingsTheme.typography.item,
                                        color = Theme.colors.text
                                    )
                                    com.github.gezimos.inkos.ui.dialogs.StepperSlider(
                                        value = drawerSize,
                                        onValueChange = { value ->
                                            drawerSize = value
                                            vm.setAppDrawerSize(value)
                                            onUpdate()
                                        },
                                        minValue = Constants.MIN_APP_SIZE,
                                        maxValue = Constants.MAX_APP_SIZE,
                                        defaultValue = Prefs.defaults(context).appDrawerSize
                                    )

                                    Text(
                                        stringResource(R.string.app_gap_label) + "$drawerGap",
                                        style = SettingsTheme.typography.item,
                                        color = Theme.colors.text
                                    )
                                    com.github.gezimos.inkos.ui.dialogs.StepperSlider(
                                        value = drawerGap,
                                        onValueChange = { value ->
                                            drawerGap = value
                                            vm.setAppDrawerGap(value)
                                            onUpdate()
                                        },
                                        minValue = Constants.MIN_TEXT_PADDING,
                                        maxValue = Constants.MAX_TEXT_PADDING,
                                        defaultValue = Prefs.defaults(context).appDrawerGap
                                    )
                                }
                            }
                        }
                        val alignmentLabels = arrayOf(
                            context.getString(R.string.left),
                            context.getString(R.string.center),
                            context.getString(R.string.right)
                        )
                        CycleRow(
                            label = context.getString(R.string.app_drawer_alignment),
                            options = alignmentLabels,
                            currentIndex = uiState.appDrawerAlignment,
                            showAlignment = true
                        ) { nextIndex ->
                            vm.setAppDrawerAlignment(nextIndex)
                            onUpdate()
                        }
                        ToggleRow(stringResource(R.string.enable_icons), drawerState.drawerShowIcons) { checked ->
                            vm.setDrawerShowIcons(checked)
                            onUpdate()
                        }
                        PageWallpaperRow(context, dialogManager, vm, Constants.Page.Drawer)
                    }
                    1 -> {
                        ToggleRow(stringResource(R.string.enable_search), uiState.appDrawerSearchEnabled) { checked ->
                            vm.setAppDrawerSearchEnabled(checked)
                            onUpdate()
                        }
                        val searchEnabled = uiState.appDrawerSearchEnabled
                        ToggleRow(stringResource(R.string.auto_show_keyboard), uiState.appDrawerAutoShowKeyboard, enabled = searchEnabled) { checked ->
                            vm.setAppDrawerAutoShowKeyboard(checked)
                            onUpdate()
                        }
                        ToggleRow(stringResource(R.string.auto_launch_result), uiState.appDrawerAutoLaunch, enabled = searchEnabled) { checked ->
                            vm.setAppDrawerAutoLaunch(checked)
                            onUpdate()
                        }
                        ToggleRow(context.getString(R.string.search_hidden_apps), uiState.appDrawerSearchHiddenAppsEnabled, enabled = searchEnabled) { checked ->
                            vm.setAppDrawerSearchHiddenAppsEnabled(checked)
                            onUpdate()
                        }
                        ToggleRow(stringResource(R.string.search_contacts_2), uiState.appDrawerSearchContactsEnabled, enabled = searchEnabled) { checked ->
                            if (checked && contactsPermissionLauncher != null && !ContactsHelper.hasContactsPermission(context)) {
                                contactsPermissionLauncher.launch(android.Manifest.permission.READ_CONTACTS)
                            } else {
                                vm.setAppDrawerSearchContactsEnabled(checked)
                                onUpdate()
                            }
                        }
                        if (uiState.appDrawerSearchContactsEnabled && searchEnabled) {
                            val accounts = remember { ContactsHelper.getAvailableAccounts(context) }
                            if (accounts.size > 1) {
                                val selectedAccounts = uiState.appDrawerSearchContactAccounts
                                val displayOption = if (selectedAccounts == null) stringResource(R.string.option_all) else "${selectedAccounts.size}/${accounts.size}"
                                SettingRow(label = stringResource(R.string.contacts_to_show), value = displayOption) {
                                    currentSheet?.dismiss()
                                    val items = accounts.map { it.second }.toTypedArray()
                                    val initialChecked = BooleanArray(accounts.size) { idx ->
                                        selectedAccounts == null || accounts[idx].first in selectedAccounts
                                    }
                                    dialogManager.showMultiChoiceDialog(
                                        context = context,
                                        title = context.getString(R.string.contacts_to_show),
                                        items = items,
                                        initialChecked = initialChecked,
                                        onConfirm = { selectedIndices ->
                                            val selected = selectedIndices.map { accounts[it].first }.toSet()
                                            vm.setAppDrawerSearchContactAccounts(
                                                if (selected.size == accounts.size) null else selected
                                            )
                                            onUpdate()
                                        }
                                    )
                                }
                            }
                        }
                        ToggleRow(stringResource(R.string.search_web_2), uiState.appDrawerSearchWebEnabled, enabled = searchEnabled) { checked ->
                            vm.setAppDrawerSearchWebEnabled(checked)
                            onUpdate()
                        }
                        ToggleRow(stringResource(R.string.search_settings_2), uiState.appDrawerSearchSettingsEnabled, enabled = searchEnabled) { checked ->
                            vm.setAppDrawerSearchSettingsEnabled(checked)
                            onUpdate()
                        }
                        ToggleRow(stringResource(R.string.search_music_2), uiState.appDrawerSearchMusicEnabled, enabled = searchEnabled) { checked ->
                            if (checked && audioPermissionLauncher != null && !com.github.gezimos.inkos.helper.MusicSearchHelper.hasAudioPermission(context)) {
                                audioPermissionLauncher.launch(
                                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) android.Manifest.permission.READ_MEDIA_AUDIO
                                    else android.Manifest.permission.READ_EXTERNAL_STORAGE
                                )
                            } else {
                                vm.setAppDrawerSearchMusicEnabled(checked)
                                onUpdate()
                            }
                        }
                        ToggleRow(stringResource(R.string.search_files_2), uiState.appDrawerSearchFilesEnabled, enabled = searchEnabled) { checked ->
                            vm.setAppDrawerSearchFilesEnabled(checked)
                            onUpdate()
                            if (checked && folderPickerLauncher != null && FileSearchHelper.getPersistedFolders(context).isEmpty()) {
                                currentSheet?.dismiss()
                                folderPickerLauncher.launch(null)
                            }
                        }
                        if (uiState.appDrawerSearchFilesEnabled && searchEnabled && folderPickerLauncher != null) {
                            val folderCount = remember {
                                FileSearchHelper.getPersistedFolders(context).size
                            }
                            SettingRow(label = stringResource(R.string.search_folders), value = if (folderCount == 0) stringResource(R.string.cd_add) else folderCount.toString()) {
                                currentSheet?.dismiss()
                                dialogManager.showSheet {
                                    com.github.gezimos.inkos.ui.dialogs.SearchFoldersSheet(
                                        context = context,
                                        onAddFolder = {
                                            dialogManager.dismissAll()
                                            folderPickerLauncher.launch(null)
                                        },
                                        onRemoveFolder = { uri ->
                                            FileSearchHelper.removeFolderAccess(context, uri)
                                        },
                                        onFolderCountChanged = { },
                                        onDismiss = { dialogManager.dismissAll() }
                                    )
                                }
                            }
                        }
                    }
                    2 -> {
                        ToggleRow(context.getString(R.string.az_filter), uiState.appDrawerAzFilter) { checked ->
                            vm.setAppDrawerAzFilter(checked)
                            onUpdate()
                        }
                        val sortOrderOptions = arrayOf(stringResource(R.string.option_az), stringResource(R.string.option_most_used), stringResource(R.string.option_last_used))
                        CycleRow(
                            label = stringResource(R.string.sort_order),
                            options = sortOrderOptions,
                            currentIndex = drawerState.appDrawerSortOrder.coerceIn(0, 2),
                        ) { nextIndex ->
                            vm.setAppDrawerSortOrder(nextIndex)
                            onUpdate()
                        }
                        ToggleRow(stringResource(R.string.hide_home_apps), uiState.hideHomeApps) { checked ->
                            vm.setHideHomeApps(checked)
                            onUpdate()
                        }
                        SettingRow(
                            label = context.getString(R.string.settings_hidden_apps_title),
                            value = if (prefs.hiddenApps.isEmpty()) stringResource(R.string.option_none_widget) else "${prefs.hiddenApps.size}" + stringResource(R.string.count_hidden_suffix),
                        ) {
                            currentSheet?.dismiss()
                            vm.getHiddenApps()
                            fragment.findNavController().navigate(
                                R.id.appsFragment,
                                bundleOf("flag" to Constants.AppDrawerFlag.HiddenApps.toString())
                            )
                            onUpdate()
                        }
                        val appShortcutsOptionText = run {
                            val allShortcuts = getAllAppShortcuts(context)
                            val settingsPairs = SettingsSearchHelper.asShortcutItems(context)
                            val validKeys = allShortcuts.map { it.key }.toSet() + settingsPairs.map { it.first }.toSet()
                            val selectedRaw = prefs.selectedAppShortcuts
                            val selectionBeenSet = prefs.hasSelectedAppShortcutsBeenSet()
                            val effectiveSelection = if (!selectionBeenSet) {
                                com.github.gezimos.inkos.helper.computeDefaultShortcutSelection(allShortcuts, BuildConfig.APPLICATION_ID)
                            } else {
                                selectedRaw.filter { validKeys.contains(it) }.toSet()
                            }
                            if (allShortcuts.isEmpty() && settingsPairs.isEmpty()) stringResource(R.string.option_none_widget)
                            else if (effectiveSelection.isEmpty()) stringResource(R.string.option_none_widget)
                            else "${effectiveSelection.size}" + stringResource(R.string.count_selected_suffix)
                        }
                        SettingRow(
                            label = context.getString(R.string.app_shortcuts),
                            value = appShortcutsOptionText,
                        ) {
                            currentSheet?.dismiss()
                            val allShortcuts = getAllAppShortcuts(context)
                            val settingsPairs = SettingsSearchHelper.asShortcutItems(context)
                            if (allShortcuts.isEmpty() && settingsPairs.isEmpty()) {
                                android.widget.Toast.makeText(context, context.getString(R.string.no_app_shortcuts), android.widget.Toast.LENGTH_SHORT).show()
                                return@SettingRow
                            }
                            val systemItems = settingsPairs.map { ShortcutItem(it.first, it.second) }
                            val inkosShortcuts = allShortcuts.filter {
                                it.packageName == BuildConfig.APPLICATION_ID && it.shortcutId.startsWith("inkos_")
                            }
                            val pinnedShortcuts = allShortcuts.filter {
                                it.isPinned && it.packageName != BuildConfig.APPLICATION_ID
                            }
                            val appShortcuts = allShortcuts.filter {
                                !it.isPinned && it.packageName != BuildConfig.APPLICATION_ID
                            }
                            val inkosItems = inkosShortcuts.map { ShortcutItem(it.key, it.label) }
                            val pinnedItems = pinnedShortcuts.map { ShortcutItem(it.key, it.label) }
                            val pm = context.packageManager
                            val appGroups = appShortcuts.groupBy { it.packageName }.map { (pkg, shortcuts) ->
                                val appName = try {
                                    pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
                                } catch (_: Exception) { pkg.substringAfterLast('.') }
                                ShortcutGroup(
                                    groupName = appName,
                                    items = shortcuts.map { ShortcutItem(it.key, it.label) }
                                )
                            }.sortedBy { it.groupName.lowercase() }
                            val validKeys = allShortcuts.map { it.key }.toSet() + settingsPairs.map { it.first }.toSet()
                            val inkosKeysSet = inkosShortcuts.map { it.key }.toSet()
                            val selectedRaw = prefs.selectedAppShortcuts
                            val selectionBeenSet = prefs.hasSelectedAppShortcutsBeenSet()
                            val effectiveSelection = if (!selectionBeenSet) {
                                pinnedShortcuts.map { it.key }.toSet() + inkosKeysSet
                            } else {
                                selectedRaw.filter { validKeys.contains(it) }.toSet()
                            }
                            if (selectionBeenSet && effectiveSelection.size < selectedRaw.size) {
                                vm.setSelectedAppShortcuts(effectiveSelection)
                            }
                            dialogManager.showTabbedShortcutsDialog(
                                title = context.getString(R.string.app_shortcuts),
                                appGroups = appGroups,
                                inkosItems = inkosItems,
                                systemItems = systemItems,
                                pinnedItems = pinnedItems,
                                selectedKeys = effectiveSelection,
                                onSelectionChanged = { selected -> vm.setSelectedAppShortcuts(selected); onUpdate() }
                            )
                        }
                    }
                }
                }
            }
        }
    }
    fun showNotificationScreenSettings(context: Context, fragment: Fragment, prefs: Prefs, onUpdate: () -> Unit) {
        currentSheet?.dismiss()
        val dialogManager = ComposeDialogManager(context, fragment.requireActivity())
        dialogManager.onAfterDismiss = { if (fragment.isAdded) showNotificationScreenSettings(context, fragment, prefs, onUpdate) }
        val vm = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]
        showDialog(context, prefs) {
            val selectedTabIndex = remember { mutableStateOf(0) }
            val screenScale = rememberScreenScale()
            val uiState by vm.homeUiState.collectAsState()
            val notifTitle = when (selectedTabIndex.value) { 0 -> stringResource(R.string.tab_style); else -> stringResource(R.string.tab_function) }
            SheetTitle(notifTitle)
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                SheetTabRow(
                    selectedIndex = selectedTabIndex.value,
                    tabs = listOf(
                        { Icon(imageVector = Icons.Rounded.TextFields, contentDescription = stringResource(R.string.tab_style), ) },
                        { Icon(imageVector = Icons.Rounded.Checklist, contentDescription = stringResource(R.string.tab_function), ) }
                    ),
                    onTabSelected = { selectedTabIndex.value = it }
                )
                Spacer(modifier = Modifier.height(8.dp.scaled(screenScale)))
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                when (selectedTabIndex.value) {
                    0 -> {
                        // Style tab: notification screen typography
                        SettingRow(
                            label = context.getString(R.string.title_label),
                            value = uiState.lettersTitle,
                        ) {
                            currentSheet?.dismiss()
                            dialogManager.showInputDialog(
                                context = context,
                                title = context.getString(R.string.title_label),
                                initialValue = uiState.lettersTitle,
                                onValueEntered = { text ->
                                    val singleLine = text.replace("\n", "")
                                    vm.setLettersTitle(singleLine)
                                    onUpdate()
                                }
                            )
                        }
                        SettingRow(
                            label = context.getString(R.string.title_font),
                            value = getFontDisplayName(prefs, uiState.lettersTitleFont, "lettersTitle"),
                        ) {
                            currentSheet?.dismiss()
                            showFontPickerDialog(
                                context = context,
                                dialogManager = dialogManager,
                                vm = vm,
                                prefs = prefs,
                                titleResId = R.string.title_font,
                                fontContextKey = "lettersTitle",
                                getCurrentFont = { prefs.getFontForContext("lettersTitle") },
                                setFont = { font ->
                                    vm.setLettersTitleFont(font)
                                },
                                onUpdate = onUpdate
                            )
                        }
                        SettingRow(
                            label = context.getString(R.string.title_size),
                            value = "${uiState.lettersTitleSize}",
                        ) {
                            currentSheet?.dismiss()
                            dialogManager.showSliderDialog(
                                context = context,
                                title = context.getString(R.string.title_size),
                                minValue = 10,
                                maxValue = 60,
                                currentValue = uiState.lettersTitleSize, defaultValue = Prefs.defaults(context).lettersTitleSize,
                                liveUpdate = true,
                                onValueSelected = { value ->
                                    vm.setLettersTitleSize(value)
                                    onUpdate()
                                }
                            )
                        }
                        SettingRow(
                            label = context.getString(R.string.body_font),
                            value = getFontDisplayName(prefs, uiState.notificationsFont, "notifications"),
                        ) {
                            currentSheet?.dismiss()
                            showFontPickerDialog(
                                context = context,
                                dialogManager = dialogManager,
                                vm = vm,
                                prefs = prefs,
                                titleResId = R.string.body_font,
                                fontContextKey = "notifications",
                                getCurrentFont = { prefs.getFontForContext("notifications") },
                                setFont = { font ->
                                    vm.setNotificationsFont(font)
                                },
                                onUpdate = onUpdate
                            )
                        }
                        SettingRow(
                            label = context.getString(R.string.body_text_size),
                            value = "${uiState.notificationsTextSize}",
                        ) {
                            currentSheet?.dismiss()
                            dialogManager.showSliderDialog(
                                context = context,
                                title = context.getString(R.string.body_text_size),
                                minValue = Constants.MIN_LABEL_NOTIFICATION_TEXT_SIZE,
                                maxValue = Constants.MAX_LABEL_NOTIFICATION_TEXT_SIZE,
                                currentValue = uiState.notificationsTextSize, defaultValue = Prefs.defaults(context).notificationsTextSize,
                                liveUpdate = true,
                                onValueSelected = { value ->
                                    vm.setNotificationsTextSize(value)
                                    onUpdate()
                                }
                            )
                        }
                        PageWallpaperRow(context, dialogManager, vm, Constants.Page.Letters)
                    }
                    1 -> {
                        // Function tab: toggles + links to full settings
                        ToggleRow(
                            context.getString(R.string.letters_window),
                            uiState.notificationsEnabled
                        ) { checked ->
                            vm.setNotificationsEnabled(checked)
                            onUpdate()
                        }
                        ToggleRow(
                            stringResource(R.string.clear_conversation_on_app_open_2),
                            uiState.clearConversationOnAppOpen
                        ) { checked ->
                            vm.setClearConversationOnAppOpen(checked)
                            onUpdate()
                        }
                        SettingRow(label = stringResource(R.string.all_notification_settings), value = "") {
                            currentSheet?.dismiss()
                            try {
                                fragment.findNavController().navigate(R.id.settingsFragment, bundleOf("initialRoute" to "Notifications"))
                            } catch (_: Exception) {}
                        }
                        SettingRow(
                            label = context.getString(R.string.letters_allowlist),
                            value = if (uiState.allowedNotificationApps.isEmpty()) stringResource(R.string.option_none_widget) else "${uiState.allowedNotificationApps.size}" + stringResource(R.string.count_selected_suffix),
                        ) {
                            currentSheet?.dismiss()
                            fragment.viewLifecycleOwner.lifecycleScope.launch {
                                vm.getAppList(includeHiddenApps = true).collectLatest { appListItems ->
                                    if (appListItems.isEmpty()) return@collectLatest
                                    val filteredApps = appListItems.filter {
                                        val pkg = it.activityPackage
                                        pkg.isNotBlank() &&
                                            !IconUtility.isSyntheticPackage(pkg) &&
                                            !(it.isShortcut && it.shortcutId != null && IconUtility.isInkOSInternalShortcut(it.shortcutId))
                                    }
                                    data class AppInfo(val label: String, val packageName: String, val user: String)
                                    val allApps = filteredApps.map {
                                        AppInfo(
                                            label = it.customLabel.takeIf { l -> l.isNotEmpty() } ?: it.activityLabel,
                                            packageName = it.activityPackage,
                                            user = it.user.toString()
                                        )
                                    }
                                    val initialSelected = vm.homeUiState.value.allowedNotificationApps
                                    val collator = java.text.Collator.getInstance().apply { strength = java.text.Collator.PRIMARY }
                                    val sortedApps = allApps.sortedWith(
                                        compareByDescending<AppInfo> { initialSelected.contains(it.packageName) }
                                            .then(compareBy(collator) { it.label })
                                    )
                                    val appLabels = sortedApps.map { it.label }
                                    val appPackages = sortedApps.map { it.packageName }
                                    val checkedItems = appPackages.mapIndexed { idx, pkg ->
                                        val userStr = sortedApps[idx].user
                                        val pkgWithUser = if (userStr.isNotBlank()) "$pkg|$userStr" else pkg
                                        initialSelected.contains(pkg) || initialSelected.contains(pkgWithUser)
                                    }.toBooleanArray()
                                    dialogManager.showMultiChoiceDialog(
                                        context = context,
                                        title = context.getString(R.string.letters_allowlist),
                                        items = appLabels.toTypedArray(),
                                        initialChecked = checkedItems,
                                       
                                        onConfirm = { selectedIndices ->
                                            val selectedPkgs = selectedIndices.map { idx ->
                                                val pkg = appPackages[idx]
                                                val userStr = sortedApps[idx].user
                                                val pkgWithUser = if (userStr.isNotBlank()) "$pkg|$userStr" else pkg
                                                if (initialSelected.contains(pkgWithUser)) pkgWithUser else pkg
                                            }.toSet()
                                            vm.setAllowedNotificationApps(selectedPkgs)
                                            onUpdate()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
                }
            }
        }
    }
    fun showSimpleTrayNotificationSettings(context: Context, fragment: Fragment, prefs: Prefs, onUpdate: () -> Unit) {
        currentSheet?.dismiss()
        val dialogManager = ComposeDialogManager(context, fragment.requireActivity())
        dialogManager.onAfterDismiss = { if (fragment.isAdded) showSimpleTrayNotificationSettings(context, fragment, prefs, onUpdate) }
        val vm = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]
        showDialog(context, prefs) {
            val uiState by vm.homeUiState.collectAsState()
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                Title(text = stringResource(R.string.shortcut_simple_tray_short))
                PageWallpaperRow(context, dialogManager, vm, Constants.Page.SimpleTray)
                SettingRow(
                    label = context.getString(R.string.notifications_per_page),
                    value = uiState.notificationsPerPage.toString(),
                ) {
                    val next = (uiState.notificationsPerPage % 5) + 1
                    vm.setNotificationsPerPage(next)
                    onUpdate()
                }
                ToggleRow(stringResource(R.string.show_brightness_slider), uiState.showBrightnessSlider) { checked ->
                    vm.setShowBrightnessSlider(checked)
                    onUpdate()
                }
                ToggleRow(stringResource(R.string.enable_bottom_navigation), uiState.enableBottomNav) { checked ->
                    vm.setEnableBottomNav(checked)
                    onUpdate()
                }
                SettingRow(
                    label = stringResource(R.string.simple_tray_allowlist),
                    value = if (uiState.allowedSimpleTrayApps.isEmpty()) stringResource(R.string.option_none_widget) else "${uiState.allowedSimpleTrayApps.size}" + stringResource(R.string.count_selected_suffix),
                ) {
                    currentSheet?.dismiss()
                    fragment.viewLifecycleOwner.lifecycleScope.launch {
                        vm.getAppList(includeHiddenApps = true).collectLatest { appListItems ->
                            if (appListItems.isEmpty()) return@collectLatest
                            val filteredApps = appListItems.filter {
                                val pkg = it.activityPackage
                                pkg.isNotBlank() &&
                                    !IconUtility.isSyntheticPackage(pkg) &&
                                    !(it.isShortcut && it.shortcutId != null && IconUtility.isInkOSInternalShortcut(it.shortcutId))
                            }
                            data class AppInfo(val label: String, val packageName: String, val user: String)
                            val allApps = filteredApps.map {
                                AppInfo(
                                    label = it.customLabel.takeIf { l -> l.isNotEmpty() } ?: it.activityLabel,
                                    packageName = it.activityPackage,
                                    user = it.user.toString()
                                )
                            }
                            val initialSelected = vm.homeUiState.value.allowedSimpleTrayApps
                            val collator = java.text.Collator.getInstance().apply { strength = java.text.Collator.PRIMARY }
                            val sortedApps = allApps.sortedWith(
                                compareByDescending<AppInfo> { initialSelected.contains(it.packageName) }
                                    .then(compareBy(collator) { it.label })
                            )
                            val appLabels = sortedApps.map { it.label }
                            val appPackages = sortedApps.map { it.packageName }
                            val checkedItems = appPackages.mapIndexed { idx, pkg ->
                                val userStr = sortedApps[idx].user
                                val pkgWithUser = if (userStr.isNotBlank()) "$pkg|$userStr" else pkg
                                initialSelected.contains(pkg) || initialSelected.contains(pkgWithUser)
                            }.toBooleanArray()
                            dialogManager.showMultiChoiceDialog(
                                context = context,
                                title = context.getString(R.string.simple_tray_apps),
                                items = appLabels.toTypedArray(),
                                initialChecked = checkedItems,
                               
                                onConfirm = { selectedIndices ->
                                    val selectedPkgs = selectedIndices.map { idx ->
                                        val pkg = appPackages[idx]
                                        val userStr = sortedApps[idx].user
                                        val pkgWithUser = if (userStr.isNotBlank()) "$pkg|$userStr" else pkg
                                        if (initialSelected.contains(pkgWithUser)) pkgWithUser else pkg
                                    }.toSet()
                                    vm.setAllowedSimpleTrayApps(selectedPkgs)
                                    onUpdate()
                                }
                            )
                        }
                    }
                }
                SettingRow(label = stringResource(R.string.all_notification_settings_2), value = "") {
                    currentSheet?.dismiss()
                    try {
                        fragment.findNavController().navigate(R.id.settingsFragment, bundleOf("initialRoute" to "Notifications"))
                    } catch (_: Exception) {}
                }
            }
        }
    }
    fun showHubSettings(context: Context, fragment: Fragment, prefs: Prefs, onUpdate: () -> Unit) {
        currentSheet?.dismiss()
        val dialogManager = ComposeDialogManager(context, fragment.requireActivity())
        dialogManager.onAfterDismiss = { if (fragment.isAdded) showHubSettings(context, fragment, prefs, onUpdate) }
        val vm = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]
        showDialog(context, prefs) {
            val uiState by vm.homeUiState.collectAsState()
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                Title(text = stringResource(R.string.shortcut_hub_short))
                PageWallpaperRow(context, dialogManager, vm, Constants.Page.Hub)
                SettingRow(
                    label = stringResource(R.string.hub_allowlist),
                    value = if (uiState.allowedSimpleTrayApps.isEmpty()) stringResource(R.string.option_none_widget) else "${uiState.allowedSimpleTrayApps.size}" + stringResource(R.string.count_selected_suffix),
                ) {
                    currentSheet?.dismiss()
                    fragment.viewLifecycleOwner.lifecycleScope.launch {
                        vm.getAppList(includeHiddenApps = true).collectLatest { appListItems ->
                            if (appListItems.isEmpty()) return@collectLatest
                            val filteredApps = appListItems.filter {
                                val pkg = it.activityPackage
                                pkg.isNotBlank() &&
                                    !IconUtility.isSyntheticPackage(pkg) &&
                                    !(it.isShortcut && it.shortcutId != null && IconUtility.isInkOSInternalShortcut(it.shortcutId))
                            }
                            data class AppInfo(val label: String, val packageName: String, val user: String)
                            val allApps = filteredApps.map {
                                AppInfo(
                                    label = it.customLabel.takeIf { l -> l.isNotEmpty() } ?: it.activityLabel,
                                    packageName = it.activityPackage,
                                    user = it.user.toString()
                                )
                            }
                            val initialSelected = vm.homeUiState.value.allowedSimpleTrayApps
                            val collator = java.text.Collator.getInstance().apply { strength = java.text.Collator.PRIMARY }
                            val sortedApps = allApps.sortedWith(
                                compareByDescending<AppInfo> { initialSelected.contains(it.packageName) }
                                    .then(compareBy(collator) { it.label })
                            )
                            val appLabels = sortedApps.map { it.label }
                            val appPackages = sortedApps.map { it.packageName }
                            val checkedItems = appPackages.mapIndexed { idx, pkg ->
                                val userStr = sortedApps[idx].user
                                val pkgWithUser = if (userStr.isNotBlank()) "$pkg|$userStr" else pkg
                                initialSelected.contains(pkg) || initialSelected.contains(pkgWithUser)
                            }.toBooleanArray()
                            dialogManager.showMultiChoiceDialog(
                                context = context,
                                title = context.getString(R.string.hub_apps),
                                items = appLabels.toTypedArray(),
                                initialChecked = checkedItems,
                               
                                onConfirm = { selectedIndices ->
                                    val selectedPkgs = selectedIndices.map { idx ->
                                        val pkg = appPackages[idx]
                                        val userStr = sortedApps[idx].user
                                        val pkgWithUser = if (userStr.isNotBlank()) "$pkg|$userStr" else pkg
                                        if (initialSelected.contains(pkgWithUser)) pkgWithUser else pkg
                                    }.toSet()
                                    vm.setAllowedSimpleTrayApps(selectedPkgs)
                                    onUpdate()
                                }
                            )
                        }
                    }
                }
                SettingRow(label = stringResource(R.string.all_notification_settings_2), value = "") {
                    currentSheet?.dismiss()
                    try {
                        fragment.findNavController().navigate(R.id.settingsFragment, bundleOf("initialRoute" to "Notifications"))
                    } catch (_: Exception) {}
                }
            }
        }
    }
    fun showWallpaperVisibilitySettings(context: Context, fragment: Fragment, prefs: Prefs) {
        currentSheet?.dismiss()
        val dialogManager = ComposeDialogManager(context, fragment.requireActivity())
        dialogManager.onAfterDismiss = { if (fragment.isAdded) showWallpaperVisibilitySettings(context, fragment, prefs) }
        val vm = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]
        showDialog(context, prefs) {
            val uiState by vm.homeUiState.collectAsState()
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                Title(text = stringResource(R.string.wallpaper_visibility))
                var universal by remember { mutableStateOf(prefs.universalOpacityEnabled) }
                ToggleRow(stringResource(R.string.universal_visibility), universal) { checked ->
                    vm.setUniversalOpacityEnabled(checked)
                    universal = checked
                }
                val homeLabel = if (universal) stringResource(R.string.all_pages) else stringResource(R.string.settings_home_title)
                val homeVisibility = 100 - (uiState.backgroundOpacity.coerceIn(0, 255) * 100 / 255)
                SettingRow(label = homeLabel, value = "$homeVisibility%") {
                    currentSheet?.dismiss()
                    dialogManager.showSliderDialog(
                        context = context,
                        title = homeLabel,
                        minValue = 0,
                        maxValue = 100,
                        currentValue = homeVisibility, defaultValue = 100 - (Prefs.defaults(context).backgroundOpacity.coerceIn(0, 255) * 100 / 255),
                        liveUpdate = true,
                        onValueSelected = { value -> vm.setWallpaperOpacity(null, 255 - (value * 255 / 100)) }
                    )
                }
                PageWallpaperRow(context, dialogManager, vm, Constants.Page.Drawer, stringResource(R.string.app_drawer), enabled = !universal)
                PageWallpaperRow(context, dialogManager, vm, Constants.Page.Recents, stringResource(R.string.shortcut_recents_short), enabled = !universal)
                PageWallpaperRow(context, dialogManager, vm, Constants.Page.Widgets, stringResource(R.string.shortcut_widgets_short), enabled = !universal)
                PageWallpaperRow(context, dialogManager, vm, Constants.Page.SimpleTray, stringResource(R.string.shortcut_simple_tray_short), enabled = !universal)
                PageWallpaperRow(context, dialogManager, vm, Constants.Page.Hub, stringResource(R.string.shortcut_hub_short), enabled = !universal)
                PageWallpaperRow(context, dialogManager, vm, Constants.Page.Letters, stringResource(R.string.shortcut_letters_short), enabled = !universal)
                var textShadow by remember { mutableStateOf(prefs.textShadowEnabled) }
                ToggleRow(stringResource(R.string.text_shadow), textShadow) { checked ->
                    prefs.textShadowEnabled = checked
                    textShadow = checked
                }
            }
        }
    }

    fun showScreenTimeSettings(context: Context, fragment: Fragment, prefs: Prefs) {
        currentSheet?.dismiss()
        val dialogManager = ComposeDialogManager(context, fragment.requireActivity())
        dialogManager.onAfterDismiss = { if (fragment.isAdded) showScreenTimeSettings(context, fragment, prefs) }
        val vm = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]
        showDialog(context, prefs) {
            val homeUiState by vm.homeUiState.collectAsState()
            Column(
                modifier = Modifier
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                Title(text = stringResource(R.string.screen_time))
                Text(
                    text = stringResource(R.string.desc_screen_time),
                    color = Theme.colors.text,
                    style = SettingsTheme.typography.item,
                    fontSize = SettingsTheme.typography.item.fontSize * 0.7f,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                UsagePermissionRow(context)
                ScreenTimeToggles(vm, homeUiState)
                val formatOptions = arrayOf(
                    stringResource(R.string.option_time_hours_minutes),
                    stringResource(R.string.option_time_hours),
                    stringResource(R.string.option_time_minutes)
                )
                val formatIndex = homeUiState.screenTimeFormat.coerceIn(0, formatOptions.size - 1)
                SettingRow(stringResource(R.string.screen_time_format), formatOptions[formatIndex]) {
                    currentSheet?.dismiss()
                    dialogManager.showSingleChoiceDialog(
                        context = context,
                        options = formatOptions,
                        titleResId = R.string.screen_time_format,
                        selectedIndex = formatIndex,
                        onItemSelected = { label -> vm.setScreenTimeFormat(formatOptions.indexOf(label).coerceAtLeast(0)) }
                    )
                }
                if (homeUiState.showScreenTimeSplit) {
                    SettingRow(stringResource(R.string.online_apps), prefs.screenTimeOnlineApps.size.toString()) {
                        currentSheet?.dismiss()
                        fragment.findNavController().navigate(
                            R.id.appsFragment,
                            androidx.core.os.bundleOf("flag" to Constants.AppDrawerFlag.EditOnlineApps.toString())
                        )
                    }
                }
            }
        }
    }

    fun showRecentsSettings(context: Context, fragment: Fragment, prefs: Prefs, onUpdate: () -> Unit) {
        currentSheet?.dismiss()
        val dialogManager = ComposeDialogManager(context, fragment.requireActivity())
        dialogManager.onAfterDismiss = { if (fragment.isAdded) showRecentsSettings(context, fragment, prefs, onUpdate) }
        val vm = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]
        showDialog(context, prefs) {
            val uiState by vm.appsDrawerUiState.collectAsState()
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                Title(text = stringResource(R.string.shortcut_recents_short))
                PageWallpaperRow(context, dialogManager, vm, Constants.Page.Recents)

                val viewOptions = arrayOf(stringResource(R.string.shortcut_recents_short), stringResource(R.string.option_most_used))
                CycleRow(stringResource(R.string.default_view), viewOptions, uiState.recentsDefaultView) { next ->
                    vm.setRecentsDefaultView(next)
                    onUpdate()
                }

                val filterOptions = arrayOf(stringResource(R.string.option_today), stringResource(R.string.option_this_week), stringResource(R.string.option_this_month), stringResource(R.string.option_all_time))
                CycleRow(stringResource(R.string.usage_period), filterOptions, uiState.recentsUsageFilter) { next ->
                    vm.setRecentsUsageFilter(next)
                    onUpdate()
                }

                val unitOptions = arrayOf(stringResource(R.string.option_time), stringResource(R.string.option_money), stringResource(R.string.option_coffee))
                CycleRow(stringResource(R.string.most_used_unit), unitOptions, uiState.recentsUsageUnit) { next ->
                    vm.setRecentsUsageUnit(next)
                    onUpdate()
                }

                val homeUiState by vm.homeUiState.collectAsState()
                SettingRow(
                    stringResource(R.string.screen_time),
                    stringResource(if (homeUiState.showScreenTimeSplit || homeUiState.showUnlockCount) R.string.enabled else R.string.disabled)
                ) {
                    showScreenTimeSettings(context, fragment, prefs)
                }

                if (uiState.recentsUsageUnit == 1) { // Money
                    SettingRow(stringResource(R.string.currency_symbol), uiState.recentsUnitCurrencyChar) {
                        currentSheet?.dismiss()
                        dialogManager.showInputDialog(
                            context = context,
                            title = context.getString(R.string.currency_symbol),
                            initialValue = uiState.recentsUnitCurrencyChar
                        ) { input ->
                            val char = input.trim().take(1).ifEmpty { "$" }
                            vm.setRecentsUnitCurrencyChar(char)
                            onUpdate()
                        }
                    }
                    SettingRow(stringResource(R.string.hourly_rate), uiState.recentsUnitCost.toString()) {
                        currentSheet?.dismiss()
                        dialogManager.showInputDialog(
                            context = context,
                            title = context.getString(R.string.hourly_rate_hint),
                            initialValue = uiState.recentsUnitCost.toString()
                        ) { input ->
                            val cost = input.filter { it.isDigit() }.toIntOrNull()?.coerceIn(1, 99999)
                                ?: uiState.recentsUnitCost
                            vm.setRecentsUnitCost(cost)
                            onUpdate()
                        }
                    }
                } else if (uiState.recentsUsageUnit == 2) { // Coffee
                    SettingRow(stringResource(R.string.unit_emoji), uiState.recentsUnitEmojiChar) {
                        currentSheet?.dismiss()
                        dialogManager.showInputDialog(
                            context = context,
                            title = context.getString(R.string.unit_emoji),
                            initialValue = uiState.recentsUnitEmojiChar
                        ) { input ->
                            val emoji = input.trim().ifEmpty { "☕" }
                            vm.setRecentsUnitEmojiChar(emoji)
                            onUpdate()
                        }
                    }
                    SettingRow(stringResource(R.string.coffee_price), uiState.recentsUnitCoffeePrice.toString()) {
                        currentSheet?.dismiss()
                        dialogManager.showInputDialog(
                            context = context,
                            title = context.getString(R.string.coffee_price_hint),
                            initialValue = uiState.recentsUnitCoffeePrice.toString()
                        ) { input ->
                            val price = input.filter { it.isDigit() }.toIntOrNull()?.coerceIn(1, 99999)
                                ?: uiState.recentsUnitCoffeePrice
                            vm.setRecentsUnitCoffeePrice(price)
                            onUpdate()
                        }
                    }
                    SettingRow(stringResource(R.string.hourly_rate), uiState.recentsUnitCost.toString()) {
                        currentSheet?.dismiss()
                        dialogManager.showInputDialog(
                            context = context,
                            title = context.getString(R.string.hourly_rate_hint),
                            initialValue = uiState.recentsUnitCost.toString()
                        ) { input ->
                            val cost = input.filter { it.isDigit() }.toIntOrNull()?.coerceIn(1, 99999)
                                ?: uiState.recentsUnitCost
                            vm.setRecentsUnitCost(cost)
                            onUpdate()
                        }
                    }
                }

                UsagePermissionRow(context)
            }
        }
    }

    fun showWidgetsSettings(context: Context, fragment: com.github.gezimos.inkos.ui.WidgetFragment, prefs: Prefs) {
        currentSheet?.dismiss()
        val dialogManager = ComposeDialogManager(context, fragment.requireActivity())
        dialogManager.onAfterDismiss = { if (fragment.isAdded) showWidgetsSettings(context, fragment, prefs) }
        val vm = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]
        showDialog(context, prefs) {
            val widgets by fragment.pageWidgets.collectAsState()
            val editMode by isEditModeFlow.collectAsState()
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                TitleWithAction(
                    text = stringResource(R.string.shortcut_widgets_short),
                    icon = androidx.compose.material.icons.Icons.Rounded.Add,
                    actionDescription = stringResource(R.string.add_widget)
                ) {
                    showPageWidgetPicker(context, fragment, prefs) { fragment.addWidget(it) }
                }
                if (widgets.isNotEmpty()) {
                    ToggleRow(stringResource(R.string.edit_mode), editMode) { checked ->
                        if (checked != isEditMode()) toggleEditMode()
                        if (checked) currentSheet?.dismiss()
                    }
                }
                PageWallpaperRow(context, dialogManager, vm, Constants.Page.Widgets)
                WidgetColorsRow(context, page = true)
                if (widgets.isNotEmpty()) SheetDivider()
                widgets.forEach { widget ->
                    SettingRow(fragment.widgetLabel(widget.id), "${widget.height}dp") {
                        showPageWidgetSettings(context, fragment, prefs, widget.id)
                    }
                }
            }
        }
    }

    fun showPageWidgetSettings(context: Context, fragment: com.github.gezimos.inkos.ui.WidgetFragment, prefs: Prefs, widgetId: Int) {
        currentSheet?.dismiss()
        val dialogManager = ComposeDialogManager(context, fragment.requireActivity())
        dialogManager.onAfterDismiss = {
            if (fragment.isAdded) {
                if (fragment.pageWidgets.value.any { it.id == widgetId }) showPageWidgetSettings(context, fragment, prefs, widgetId)
                else showWidgetsSettings(context, fragment, prefs)
            }
        }
        showDialog(context, prefs) {
            val widgets by fragment.pageWidgets.collectAsState()
            val index = widgets.indexOfFirst { it.id == widgetId }
            val widget = widgets.getOrNull(index) ?: return@showDialog
            val label = fragment.widgetLabel(widgetId)
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                Title(text = label)
                SettingRow(stringResource(R.string.replace_widget), "") {
                    showPageWidgetPicker(context, fragment, prefs) { fragment.replaceWidget(widgetId, it) }
                }
                SettingRow(stringResource(R.string.android_widget_height), "${widget.height}dp") {
                    currentSheet?.dismiss()
                    dialogManager.showSliderDialog(
                        context = context,
                        title = context.getString(R.string.android_widget_height),
                        minValue = Constants.MIN_ANDROID_WIDGET_HEIGHT,
                        maxValue = Constants.MAX_ANDROID_WIDGET_HEIGHT,
                        currentValue = widget.height,
                        liveUpdate = true,
                        defaultValue = fragment.defaultWidgetHeight(widgetId)
                    ) { fragment.setWidgetHeight(widgetId, it) }
                }
                if (index > 0) {
                    SettingRow(stringResource(R.string.move_widget_up), "") { fragment.moveWidget(widgetId, -1) }
                }
                if (index < widgets.lastIndex) {
                    SettingRow(stringResource(R.string.move_widget_down), "") { fragment.moveWidget(widgetId, 1) }
                }
                SettingRow(stringResource(R.string.remove_android_widget), "") {
                    currentSheet?.dismiss()
                    dialogManager.showConfirmSheet(
                        title = label,
                        message = context.getString(R.string.remove_widget_confirm),
                        confirmText = context.getString(R.string.remove_android_widget),
                        cancelText = context.getString(android.R.string.cancel)
                    ) { fragment.removeWidget(widgetId) }
                }
            }
        }
    }

    fun showPageWidgetPicker(context: Context, fragment: Fragment, prefs: Prefs, onPicked: (android.appwidget.AppWidgetProviderInfo) -> Unit) {
        val appWidgetHelper = AppWidgetHelper.getInstance(context)
        val widgetApps = appWidgetHelper.getInstalledWidgetsByApp()
        if (widgetApps.isEmpty()) {
            android.widget.Toast.makeText(context, context.getString(R.string.toast_no_widgets_available), android.widget.Toast.LENGTH_SHORT).show()
            return
        }
        currentSheet?.dismiss()
        showDialog(context, prefs) {
            val selectedApp = remember { mutableStateOf<AppWidgetHelper.WidgetApp?>(null) }
            val app = selectedApp.value
            if (app == null) {
                WidgetAppListContent(
                    context = context,
                    widgetApps = widgetApps,
                    onAppSelected = { selectedApp.value = it },
                    onClose = { currentSheet?.dismiss() }
                )
            } else {
                WidgetListContent(
                    app = app,
                    appWidgetHelper = appWidgetHelper,
                    onBack = { selectedApp.value = null },
                    onWidgetPicked = { providerInfo ->
                        currentSheet?.dismiss()
                        if (fragment.isAdded) onPicked(providerInfo)
                    }
                )
            }
        }
    }

    // Helper functions (Compose)

    @Composable
    private fun TitleWithAction(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector, actionDescription: String, onAction: () -> Unit) {
        val interaction = remember { MutableInteractionSource() }
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = text.uppercase(),
                style = SettingsTheme.typography.header,
                color = Theme.colors.text,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .focusHalo(interaction, androidx.compose.foundation.shape.CircleShape)
                    .clickable(interactionSource = interaction, indication = null) {
                        try { VibrationHelper.trigger(VibrationHelper.Effect.CLICK) } catch (_: Exception) {}
                        onAction()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = actionDescription,
                    tint = Theme.colors.text,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }

    @Composable
    private fun SheetDivider() {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .height(1.dp)
                .background(Theme.colors.text)
        )
    }

    @Composable
    private fun Title(text: String) {
        Text(
            text = text.uppercase(),
            style = SettingsTheme.typography.header,
            color = Theme.colors.text,
            textAlign = TextAlign.Start,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        )
    }

    @Composable
    private fun PageWallpaperRow(context: Context, dialogManager: ComposeDialogManager, vm: com.github.gezimos.inkos.MainViewModel, page: Constants.Page, label: String = stringResource(R.string.wallpaper_visibility), enabled: Boolean = true) {
        val visibility = 100 - (com.github.gezimos.inkos.ui.compose.rememberPageOpacity(page) * 100 / 255)
        SettingRow(label = label, value = "$visibility%", enabled = enabled) {
            currentSheet?.dismiss()
            dialogManager.showSliderDialog(
                context = context,
                title = label,
                minValue = 0,
                maxValue = 100,
                currentValue = visibility, defaultValue = 100 - (Prefs.defaults(context).getPageOpacity(page) * 100 / 255),
                liveUpdate = true,
                onValueSelected = { value -> vm.setWallpaperOpacity(page, 255 - (value * 255 / 100)) }
            )
        }
    }

    @Composable
    private fun ScreenTimeToggles(vm: com.github.gezimos.inkos.MainViewModel, uiState: com.github.gezimos.inkos.HomeUiState) {
        ToggleRow(stringResource(R.string.screen_time_split), uiState.showScreenTimeSplit) { checked ->
            vm.setShowScreenTimeSplit(checked)
        }
        if (ScreenTimeHelper.unlocksSupported) {
            ToggleRow(stringResource(R.string.screen_time_show_unlocks), uiState.showUnlockCount) { checked ->
                vm.setShowUnlockCount(checked)
            }
        }
    }

    @Composable
    private fun SettingRow(label: String, value: String, enabled: Boolean = true, note: String? = null, trailingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null, onClick: () -> Unit) {
        val interactionSource = remember { MutableInteractionSource() }
        val isFocused = interactionSource.collectIsFocusedAsState().value
        val isHighlighted = enabled && isFocused
        val prefTextColor = Theme.colors.text
        val prefBackgroundColor = Theme.colors.background

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    onClick = {
                        try { VibrationHelper.trigger(VibrationHelper.Effect.CLICK) } catch (_: Exception) {}
                        onClick()
                    }
                )
                .padding(vertical = 8.dp)
                .then(with(SettingsComposable) {
                    Modifier.pillHighlight(isHighlighted, 6.dp, prefTextColor, outerVertical = 14.dp)
                })
                .alpha(if (enabled) 1f else 0.5f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RowLabel(label, note, SettingsComposable.highlightContentColor(isHighlighted, prefTextColor, prefBackgroundColor), Modifier.weight(1f))
            if (trailingIcon != null) {
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = value.ifEmpty { null },
                    tint = SettingsComposable.highlightContentColor(isHighlighted, prefTextColor, prefBackgroundColor),
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Text(
                    text = value,
                    color = SettingsComposable.highlightContentColor(isHighlighted, prefTextColor, prefBackgroundColor),
                    style = SettingsTheme.typography.item,
                    textAlign = TextAlign.End,
                    modifier = Modifier.rowValueWidth()
                )
            }
        }
    }

    @Composable
    private fun UsagePermissionRow(context: Context) {
        val granted = ScreenTimeHelper.hasUsageAccess(context)
        SettingRow(
            label = stringResource(R.string.usage_permission),
            value = stringResource(if (granted) R.string.enabled else R.string.disabled),
            trailingIcon = if (granted) androidx.compose.material.icons.Icons.Rounded.Check else androidx.compose.material.icons.Icons.Rounded.Close
        ) {
            currentSheet?.dismiss()
            try {
                context.startActivity(android.content.Intent(android.provider.Settings.ACTION_USAGE_ACCESS_SETTINGS))
            } catch (_: Exception) {}
        }
    }

    @Composable
    private fun ColorSettingRow(label: String, color1: Color, color2: Color, onClick: () -> Unit) {
        val interactionSource = remember { MutableInteractionSource() }
        val isFocused = interactionSource.collectIsFocusedAsState().value
        val isHighlighted = isFocused
        val prefTextColor = Theme.colors.text
        val prefBackgroundColor = Theme.colors.background
        val circleBorder = SettingsComposable.highlightContentColor(isHighlighted, prefTextColor, prefBackgroundColor)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = {
                        try { VibrationHelper.trigger(VibrationHelper.Effect.CLICK) } catch (_: Exception) {}
                        onClick()
                    }
                )
                .padding(vertical = 8.dp)
                .then(with(SettingsComposable) {
                    Modifier.pillHighlight(isHighlighted, 6.dp, prefTextColor, outerVertical = 14.dp)
                }),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                color = SettingsComposable.highlightContentColor(isHighlighted, prefTextColor, prefBackgroundColor),
                style = SettingsTheme.typography.item,
                modifier = Modifier.weight(1f)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier
                        .requiredSize(16.dp)
                        .border(1.5.dp, circleBorder, CircleShape)
                        .padding(1.5.dp)
                        .border(1.dp, Color.White, CircleShape)
                        .background(color1, CircleShape)
                )
                Box(
                    modifier = Modifier
                        .requiredSize(16.dp)
                        .border(1.5.dp, circleBorder, CircleShape)
                        .padding(1.5.dp)
                        .border(1.dp, Color.White, CircleShape)
                        .background(color2, CircleShape)
                )
            }
        }
    }

    @Composable
    private fun ToggleRow(text: String, checked: Boolean, enabled: Boolean = true, note: String? = null, onToggle: (Boolean) -> Unit) {
        val interactionSource = remember { MutableInteractionSource() }
        val isFocused = interactionSource.collectIsFocusedAsState().value
        val isHighlighted = enabled && isFocused
        val prefTextColor = Theme.colors.text
        val prefBackgroundColor = Theme.colors.background

        val isChecked = checked

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = {
                        if (!enabled) return@clickable
                        try { VibrationHelper.trigger(VibrationHelper.Effect.CLICK) } catch (_: Exception) {}
                        onToggle(!isChecked)
                    }
                )
                .padding(vertical = 8.dp)
                .alpha(if (enabled) 1f else 0.5f)
                .then(with(SettingsComposable) {
                    Modifier.pillHighlight(isHighlighted, 6.dp, prefTextColor, outerVertical = 14.dp)
                }),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RowLabel(text, note, SettingsComposable.highlightContentColor(isHighlighted, prefTextColor, prefBackgroundColor), Modifier.weight(1f))
            Box(contentAlignment = Alignment.Center) {
                SettingsComposable.CustomToggleSwitch(
                    checked = isChecked,
                    onCheckedChange = { checkedState ->
                        if (enabled) {
                            try { VibrationHelper.trigger(VibrationHelper.Effect.CLICK) } catch (_: Exception) {}
                            onToggle(checkedState)
                        }
                    },
                    tint = SettingsComposable.highlightContentColor(isHighlighted, prefTextColor, prefBackgroundColor)
                )
            }
        }
    }

    @Composable
    private fun WidgetColorsRow(context: Context, page: Boolean) {
        val options = arrayOf(
            stringResource(R.string.widget_colors_original),
            stringResource(R.string.widget_colors_theme),
            stringResource(R.string.widget_colors_grayscale),
            stringResource(R.string.widget_colors_high_contrast),
            stringResource(R.string.widget_colors_inverted)
        )
        val helper = remember { AppWidgetHelper.getInstance(context) }
        CycleRow(stringResource(R.string.widget_colors), options, helper.colorMode(page)) { next ->
            helper.setColorMode(page, next)
        }
        val borders by helper.bordersFlow(page).collectAsState()
        ToggleRow(stringResource(R.string.widget_borders), borders) { helper.setShowBorders(page, it) }
    }

    @Composable
    private fun CycleRow(label: String, options: Array<String>, currentIndex: Int, showAlignment: Boolean = false, enabled: Boolean = true, note: String? = null, onCycle: (Int) -> Unit) {
        var idx by androidx.compose.runtime.remember(currentIndex) { mutableStateOf(currentIndex.coerceIn(0, options.size - 1)) }
        val interactionSource = remember { MutableInteractionSource() }
        val isFocused = interactionSource.collectIsFocusedAsState().value
        val isHighlighted = enabled && isFocused
        val prefTextColor = Theme.colors.text
        val prefBackgroundColor = Theme.colors.background

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    onClick = {
                        idx = (idx + 1) % options.size
                        try { VibrationHelper.trigger(VibrationHelper.Effect.CLICK) } catch (_: Exception) {}
                        onCycle(idx)
                    }
                )
                .padding(vertical = 8.dp)
                .then(with(SettingsComposable) {
                    Modifier.pillHighlight(isHighlighted, 6.dp, prefTextColor, outerVertical = 14.dp)
                })
                .alpha(if (enabled) 1f else 0.5f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RowLabel(label, note, SettingsComposable.highlightContentColor(isHighlighted, prefTextColor, prefBackgroundColor), Modifier.weight(1f))
            if (showAlignment) {
                with(SettingsComposable) {
                    AlignmentIcon(
                        alignment = idx,
                        tint = SettingsComposable.highlightContentColor(isHighlighted, prefTextColor, prefBackgroundColor)
                    )
                }
            } else {
                Text(
                    text = options[idx],
                    color = SettingsComposable.highlightContentColor(isHighlighted, prefTextColor, prefBackgroundColor),
                    style = SettingsTheme.typography.item,
                    textAlign = TextAlign.End,
                    modifier = Modifier.rowValueWidth()
                )
            }
        }
    }
    
    @Composable
    private fun RowLabel(label: String, note: String?, color: Color, modifier: Modifier) {
        Column(modifier = modifier) {
            Text(text = label, color = color, style = SettingsTheme.typography.item)
            if (note != null) {
                Text(
                    text = note,
                    color = color,
                    style = SettingsTheme.typography.item,
                    fontSize = SettingsTheme.typography.item.fontSize * 0.7f
                )
            }
        }
    }

    private fun showDialog(context: Context, prefs: Prefs, content: @Composable () -> Unit) {
        currentSheet?.dismiss()
        val activity = context as? android.app.Activity ?: return
        val host = ComposeBottomSheetHost(activity)
        _editOutline.value = pendingOutline
        pendingOutline = null
        host.onDismissed = {
            activity.window.decorView.post {
                if (!ComposeBottomSheetHost.isShowing) _editOutline.value = null
            }
        }
        host.show {
            SettingsTheme(isDark = prefs.getResolvedTheme() == Constants.Theme.Dark) {
                content()
            }
        }
        currentSheet = host
    }
    
}

@Composable
internal fun WidgetAppListContent(
    context: Context,
    widgetApps: List<AppWidgetHelper.WidgetApp>,
    onAppSelected: (AppWidgetHelper.WidgetApp) -> Unit,
    onClose: () -> Unit
) {
    val pm = context.packageManager
    Text(
        text = stringResource(R.string.choose_app),
        style = SettingsTheme.typography.header,
        color = Theme.colors.text,
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        textAlign = TextAlign.Start
    )
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(0.dp),
        modifier = Modifier.height(400.dp)
    ) {
        items(widgetApps) { app ->
            val interactionSource = remember { MutableInteractionSource() }
            val isFocused = interactionSource.collectIsFocusedAsState().value
            val isHighlighted = isFocused
            val prefTextColor = Theme.colors.text
            val prefBackgroundColor = Theme.colors.background

            val icon = remember(app.packageName) {
                try { pm.getApplicationIcon(app.packageName) } catch (_: Exception) { null }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = {
                            try { VibrationHelper.trigger(VibrationHelper.Effect.CLICK) } catch (_: Exception) {}
                            onAppSelected(app)
                        }
                    )
                    .padding(vertical = 6.dp)
                    .then(with(SettingsComposable) {
                        Modifier.pillHighlight(isHighlighted, 6.dp, prefTextColor, outerVertical = 12.dp)
                    }),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (icon != null) {
                    val bmp = remember(app.packageName) {
                        drawableToBitmap(icon).asImageBitmap()
                    }
                    androidx.compose.foundation.Image(
                        painter = androidx.compose.ui.graphics.painter.BitmapPainter(bmp),
                        contentDescription = app.appLabel,
                        modifier = Modifier
                            .height(32.dp)
                            .padding(end = 12.dp)
                    )
                }
                Text(
                    text = app.appLabel,
                    style = SettingsTheme.typography.item,
                    color = SettingsComposable.highlightContentColor(isHighlighted, prefTextColor, prefBackgroundColor),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${app.widgets.size}",
                    style = SettingsTheme.typography.item,
                    color = if (isHighlighted) prefBackgroundColor.copy(alpha = 0.7f) else prefTextColor.copy(alpha = 0.5f)
                )
            }
        }
    }
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.End) {
        androidx.compose.material3.TextButton(onClick = onClose) {
            Text(stringResource(R.string.close), color = Theme.colors.text, style = SettingsTheme.typography.button)
        }
    }
}

@Composable
internal fun WidgetListContent(
    app: AppWidgetHelper.WidgetApp,
    appWidgetHelper: AppWidgetHelper,
    onBack: () -> Unit,
    onWidgetPicked: (android.appwidget.AppWidgetProviderInfo) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val backInteraction = remember { MutableInteractionSource() }
        val backShape = androidx.compose.foundation.shape.CircleShape
        Icon(
            imageVector = Icons.Rounded.ChevronLeft,
            contentDescription = stringResource(R.string.cd_previous),
            tint = Theme.colors.text,
            modifier = Modifier
                .padding(end = 8.dp)
                .size(40.dp)
                .focusHalo(backInteraction, backShape)
                .clickable(interactionSource = backInteraction, indication = null) {
                    try { VibrationHelper.trigger(VibrationHelper.Effect.CLICK) } catch (_: Exception) {}
                    onBack()
                }
        )
        Text(
            text = app.appLabel.uppercase(),
            style = SettingsTheme.typography.header,
            color = Theme.colors.text,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Start
        )
    }
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.height(400.dp)
    ) {
        items(app.widgets) { widget ->
            val label = widget.first
            val providerInfo = widget.second
            val interactionSource = remember { MutableInteractionSource() }
            val isFocused = interactionSource.collectIsFocusedAsState().value
            val isHighlighted = isFocused
            val prefTextColor = Theme.colors.text
            val prefBackgroundColor = Theme.colors.background

            val preview = remember(providerInfo.provider.className) {
                appWidgetHelper.loadWidgetPreview(providerInfo)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = {
                            try { VibrationHelper.trigger(VibrationHelper.Effect.CLICK) } catch (_: Exception) {}
                            onWidgetPicked(providerInfo)
                        }
                    )
                    .padding(vertical = 8.dp)
                    .then(with(SettingsComposable) {
                        Modifier.pillHighlight(isHighlighted, 8.dp, prefTextColor)
                    })
            ) {
                Text(
                    text = label,
                    style = SettingsTheme.typography.title,
                    color = SettingsComposable.highlightContentColor(isHighlighted, prefTextColor, prefBackgroundColor)
                )
                if (preview != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    val bmp = remember(providerInfo.provider.className) {
                        drawableToBitmap(preview).asImageBitmap()
                    }
                    androidx.compose.foundation.Image(
                        painter = androidx.compose.ui.graphics.painter.BitmapPainter(bmp),
                        contentDescription = label,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                        alpha = if (isHighlighted) 0.9f else 1f
                    )
                }
                val minW = providerInfo.minWidth
                val minH = providerInfo.minHeight
                if (minW > 0 && minH > 0) {
                    Text(
                        text = stringResource(R.string.widget_dimensions_dp, minW, minH),
                        style = SettingsTheme.typography.item,
                        color = (SettingsComposable.highlightContentColor(isHighlighted, prefTextColor, prefBackgroundColor)).copy(alpha = 0.5f),
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.End) {
        androidx.compose.material3.TextButton(onClick = onBack) {
            Text(stringResource(R.string.btn_back), color = Theme.colors.text, style = SettingsTheme.typography.button)
        }
    }
}

internal fun drawableToBitmap(drawable: android.graphics.drawable.Drawable): android.graphics.Bitmap {
    if (drawable is android.graphics.drawable.BitmapDrawable && drawable.bitmap != null) {
        return drawable.bitmap
    }
    val width = if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth else 96
    val height = if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight else 96
    val bitmap = androidx.core.graphics.createBitmap(width, height, android.graphics.Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)
    return bitmap
}
