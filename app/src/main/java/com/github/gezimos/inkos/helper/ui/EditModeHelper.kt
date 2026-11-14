package com.github.gezimos.inkos.helper.ui

import com.github.gezimos.inkos.helper.apps.ScreenTimeHelper
import com.github.gezimos.inkos.helper.font.FontCoverage
import com.github.gezimos.inkos.helper.icon.IconPackUtility
import com.github.gezimos.inkos.helper.icon.IconUtility
import com.github.gezimos.inkos.helper.search.ContactsHelper
import com.github.gezimos.inkos.helper.search.FileSearchHelper
import com.github.gezimos.inkos.helper.search.SettingsSearchHelper
import com.github.gezimos.inkos.helper.system.getAllAppShortcuts
import com.github.gezimos.inkos.helper.system.getTrueSystemFont
import com.github.gezimos.inkos.helper.system.hideNavigationBar
import com.github.gezimos.inkos.helper.system.hideStatusBar
import com.github.gezimos.inkos.helper.system.showNavigationBar
import com.github.gezimos.inkos.helper.system.showStatusBar
import com.github.gezimos.inkos.helper.time.CalendarEventsHelper
import com.github.gezimos.inkos.helper.widget.AppWidgetHelper

import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BorderClear
import androidx.compose.material.icons.rounded.BorderOuter
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.CallToAction
import androidx.compose.material.icons.rounded.ClearAll
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.EmojiSymbols
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Highlight
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.CropFree
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.InvertColors
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.automirrored.rounded.Label
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Paid
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoSizeSelectSmall
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.RoundedCorner
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.OfflineBolt
import androidx.compose.material.icons.rounded.SwipeVertical
import androidx.compose.material.icons.automirrored.rounded.ShortText
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.Timelapse
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material.icons.rounded.VerticalAlignCenter
import androidx.compose.material.icons.rounded.ViewColumn
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.ZoomIn
import android.content.Context
import com.github.gezimos.inkos.ui.dialogs.fadingScroll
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.shape.CircleShape
import com.github.gezimos.inkos.ui.dialogs.IconStylePickerSheet
import com.github.gezimos.inkos.ui.dialogs.SheetTabRow
import com.github.gezimos.inkos.ui.dialogs.SheetTabLabel
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Add
import com.github.gezimos.inkos.ui.dialogs.focusHalo
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Event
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
import com.github.gezimos.inkos.data.ClockStyles
import com.github.gezimos.inkos.ui.home.EditOutline
import com.github.gezimos.inkos.data.Constants
import com.github.gezimos.inkos.data.Prefs
import com.github.gezimos.inkos.helper.apps.ProfileManager
import com.github.gezimos.inkos.helper.system.VibrationHelper
import com.github.gezimos.inkos.ui.dialogs.TypeElement
import com.github.gezimos.common.openAccessibilitySettings
import com.github.gezimos.inkos.ui.dialogs.SheetSlider
import com.github.gezimos.inkos.ui.dialogs.CycleRow
import com.github.gezimos.inkos.ui.dialogs.ToggleRow
import com.github.gezimos.inkos.ui.dialogs.SettingRow
import com.github.gezimos.inkos.ui.dialogs.TypographyEditor
import com.github.gezimos.inkos.style.SettingsTheme
import com.github.gezimos.inkos.style.Theme
import com.github.gezimos.inkos.style.rememberScreenScale
import com.github.gezimos.inkos.style.scaled
import com.github.gezimos.inkos.ui.settings.SettingsComposable
import com.github.gezimos.inkos.ui.dialogs.ComposeBottomSheetHost
import com.github.gezimos.inkos.ui.dialogs.SheetTitle
import com.github.gezimos.inkos.ui.dialogs.ComposeDialogManager
import com.github.gezimos.inkos.ui.dialogs.clockStylesNote
import com.github.gezimos.inkos.ui.dialogs.ShortcutGroup
import com.github.gezimos.inkos.ui.dialogs.ShortcutItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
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
    private var pendingClockTab: Int? = null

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

    private fun openTypography(
        context: Context,
        dialogManager: ComposeDialogManager,
        vm: com.github.gezimos.inkos.MainViewModel,
        prefs: Prefs,
        el: TypeElement,
        onUpdate: () -> Unit,
        title: String = context.getString(el.labelRes)
    ) {
        val parentReopen = dialogManager.onAfterDismiss
        currentSheet?.dismiss()
        TypographyEditor.show(
            context = context,
            dialogManager = dialogManager,
            vm = vm,
            prefs = prefs,
            el = el,
            title = title,
            pickFont = { done ->
                showFontPickerDialog(
                    context = context,
                    dialogManager = dialogManager,
                    vm = vm,
                    prefs = prefs,
                    titleResId = el.pickerRes,
                    fontContextKey = el.ctx,
                    getCurrentFont = { prefs.getFontForContext(el.ctx) },
                    setFont = { font -> TypographyEditor.setFont(vm, el, font, null) },
                    onUpdate = { onUpdate(); done() }
                )
            },
            onClosed = parentReopen,
            onChanged = onUpdate
        )
    }

    private fun showAppFilterPicker(
        context: Context,
        fragment: Fragment,
        vm: com.github.gezimos.inkos.MainViewModel,
        dialogManager: ComposeDialogManager,
        title: String,
        initialSelected: Set<String>,
        onSelected: (Set<String>) -> Unit
    ) {
        fragment.viewLifecycleOwner.lifecycleScope.launch {
            val items = vm.getAppList(includeHiddenApps = true).first { it.isNotEmpty() }
            val collator = java.text.Collator.getInstance().apply { strength = java.text.Collator.PRIMARY }
            val apps = items.filter {
                val pkg = it.activityPackage
                pkg.isNotBlank() &&
                    !IconUtility.isSyntheticPackage(pkg) &&
                    !(it.isShortcut && it.shortcutId != null && IconUtility.isInkOSInternalShortcut(it.shortcutId))
            }.map {
                val pkg = it.activityPackage
                val user = it.user.toString()
                Triple(it.customLabel.ifEmpty { it.activityLabel }, pkg, if (user.isNotBlank()) "$pkg|$user" else pkg)
            }.sortedWith(
                compareByDescending<Triple<String, String, String>> { initialSelected.contains(it.second) }
                    .then(compareBy(collator) { it.first })
            )
            dialogManager.showMultiChoiceDialog(
                context = context,
                title = title,
                items = apps.map { it.first }.toTypedArray(),
                initialChecked = apps.map { initialSelected.contains(it.second) || initialSelected.contains(it.third) }.toBooleanArray(),
                showSelectAll = true,
                onConfirm = { selected ->
                    onSelected(selected.map { idx ->
                        val app = apps[idx]
                        if (initialSelected.contains(app.third)) app.third else app.second
                    }.toSet())
                }
            )
        }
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
                dialogManager.swapSheet { dialogManager.showFontLicenseSheet() }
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
    fun showClockSettings(context: Context, fragment: Fragment, prefs: Prefs, initialTab: Int = 0, onUpdate: () -> Unit) {
        currentSheet?.dismiss()
        pendingOutline = EditOutline.Header

        var lastTab = initialTab
        val dialogManager = ComposeDialogManager(context, fragment.requireActivity())
        dialogManager.onAfterDismiss = {
            val tab = pendingClockTab ?: lastTab
            pendingClockTab = null
            if (fragment.isAdded) showClockSettings(context, fragment, prefs, tab, onUpdate)
        }
        val vm = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]

        showDialog(context, prefs) {
            val selectedTab = remember { mutableStateOf(initialTab) }
            lastTab = selectedTab.value
            val screenScale = rememberScreenScale()
            val uiState by vm.homeUiState.collectAsState()
            val hasClock = uiState.hasClock
            val clockTitle = when (selectedTab.value) {
                0 -> stringResource(R.string.tab_style)
                1 -> stringResource(R.string.tab_function)
                else -> stringResource(R.string.tab_gestures)
            }
            SheetTitle(clockTitle)
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                SheetTabRow(
                    selectedIndex = selectedTab.value,
                    tabs = listOf(
                        { Icon(imageVector = Icons.Rounded.TextFields, contentDescription = stringResource(R.string.tab_style)) },
                        { Icon(imageVector = Icons.Rounded.Checklist, contentDescription = stringResource(R.string.tab_function)) },
                        { Icon(imageVector = Icons.Rounded.TouchApp, contentDescription = stringResource(R.string.tab_gestures)) }
                    ),
                    onTabSelected = { selectedTab.value = it }
                )
                Spacer(modifier = Modifier.height(8.dp.scaled(screenScale)))
                Column(modifier = Modifier.fadingScroll()) {
                ClockTab(context, fragment, prefs, selectedTab.value, dialogManager, onUpdate, reopen = { if (fragment.isAdded) showClockSettings(context, fragment, prefs, lastTab, onUpdate) })
                }
            }
        }
    }
    fun showDateSettings(context: Context, fragment: Fragment, prefs: Prefs, initialTab: Int = 0, onUpdate: () -> Unit) {
        currentSheet?.dismiss()
        pendingOutline = EditOutline.Header

        var lastTab = initialTab
        val dialogManager = ComposeDialogManager(context, fragment.requireActivity())
        dialogManager.onAfterDismiss = { if (fragment.isAdded) showDateSettings(context, fragment, prefs, lastTab, onUpdate) }

        showDialog(context, prefs) {
            val selectedTab = remember { mutableStateOf(initialTab) }
            lastTab = selectedTab.value
            val screenScale = rememberScreenScale()
            val title = when (selectedTab.value) {
                0 -> stringResource(R.string.tab_style)
                1 -> stringResource(R.string.tab_function)
                else -> stringResource(R.string.tab_gestures)
            }
            SheetTitle(title)
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                SheetTabRow(
                    selectedIndex = selectedTab.value,
                    tabs = listOf(
                        { Icon(imageVector = Icons.Rounded.TextFields, contentDescription = stringResource(R.string.tab_style)) },
                        { Icon(imageVector = Icons.Rounded.Checklist, contentDescription = stringResource(R.string.tab_function)) },
                        { Icon(imageVector = Icons.Rounded.TouchApp, contentDescription = stringResource(R.string.tab_gestures)) }
                    ),
                    onTabSelected = { selectedTab.value = it }
                )
                Spacer(modifier = Modifier.height(8.dp.scaled(screenScale)))
                Column(modifier = Modifier.fadingScroll()) {
                    DateTab(context, fragment, prefs, selectedTab.value, dialogManager, onUpdate)
                }
            }
        }
    }

    @Composable
    fun DateTab(context: Context, fragment: Fragment, prefs: Prefs, tab: Int, dialogManager: ComposeDialogManager, onUpdate: () -> Unit) {
        val vm = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]
        val uiState by vm.homeUiState.collectAsState()
        when (tab) {
            0 -> {
                SettingRow(label = stringResource(R.string.row_date_style), value = stringResource(uiState.dateStyle.labelRes), note = stringResource(R.string.desc_date_row_sheet), icon = Icons.Rounded.Style) {
                    currentSheet?.dismiss()
                    dialogManager.showClockDateStylePicker(vm, 1) { onUpdate() }
                }
                CycleRow(label = stringResource(R.string.tab_alignment), options = arrayOf(stringResource(R.string.left), stringResource(R.string.center), stringResource(R.string.right)), currentIndex = uiState.dateAlignment.coerceIn(0, 2), showAlignment = true, note = stringResource(R.string.desc_date_align), icon = Icons.AutoMirrored.Rounded.FormatAlignLeft) { nextIndex ->
                    vm.setHomeDateAlignment(nextIndex)
                    onUpdate()
                }
                if (uiState.hasClock) {
                    SettingRow(label = stringResource(R.string.date_gap), value = "${uiState.dateGap}dp", note = stringResource(R.string.desc_date_gap), icon = Icons.Rounded.Height) {
                        currentSheet?.dismiss()
                        dialogManager.showSliderDialog(
                            context = context,
                            title = context.getString(R.string.date_gap),
                            minValue = 0,
                            maxValue = 60,
                            currentValue = uiState.dateGap,
                            defaultValue = 10,
                            liveUpdate = true,
                            onValueSelected = { vm.setDateGap(it) }
                        )
                    }
                }
                DateStyleRows(context, prefs, vm, uiState, dialogManager, onUpdate)
            }
            1 -> {
                DateFormatRow(context, vm, uiState, dialogManager, onUpdate)
                DateFunctionRows(context, prefs, vm, uiState, dialogManager, onUpdate)
            }
            else -> {
                ClickDateRow(context, prefs, vm, uiState, dialogManager, onUpdate)
                SettingRow(label = stringResource(R.string.edit_all_gestures), value = "", note = stringResource(R.string.desc_gestures_settings), icon = Icons.Rounded.TouchApp) {
                    currentSheet?.dismiss()
                    try {
                        showGesturesSettings(context, fragment, prefs, onUpdate)
                    } catch (_: Exception) {}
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
            Column(modifier = Modifier.fadingScroll(), verticalArrangement = Arrangement.spacedBy(0.dp)) {
                ToggleRow(stringResource(R.string.home_item_clock), uiState.hasClock, note = stringResource(R.string.desc_vis_clock), icon = Icons.Rounded.Schedule) { checked ->
                    vm.setClockVisible(checked)
                    onUpdate()
                }
                ToggleRow(stringResource(R.string.home_item_date), uiState.showDateRow, note = stringResource(R.string.desc_show_date), icon = Icons.Rounded.CalendarToday) { checked ->
                    vm.setDateVisible(checked)
                    onUpdate()
                }
                ToggleRow(stringResource(R.string.home_item_apps), uiState.showHomeApps, note = stringResource(R.string.desc_show_home_apps), icon = Icons.Rounded.Menu) { checked ->
                    vm.setShowHomeApps(checked)
                    onUpdate()
                }
                ToggleRow(stringResource(R.string.home_item_bottom_widget), uiState.bottomWidgetType != Constants.BottomWidgetType.Disabled.value, note = stringResource(R.string.desc_vis_bottom_widget), icon = Icons.Rounded.Widgets) { checked ->
                    vm.setBottomWidgetVisible(checked)
                    onUpdate()
                }
                ToggleRow(stringResource(R.string.auto_media_widget_section), uiState.showAudioWidget, note = stringResource(R.string.desc_audio_widget), icon = Icons.Rounded.MusicNote) { checked ->
                    vm.setShowAudioWidget(checked)
                    onUpdate()
                }
                SettingRow(label = stringResource(R.string.edit_mode_help), value = "", note = stringResource(R.string.desc_edit_mode_help), icon = Icons.AutoMirrored.Rounded.HelpOutline) {
                    currentSheet?.dismiss()
                    val dm = ComposeDialogManager(context, fragment.requireActivity())
                    dm.onAfterDismiss = { if (fragment.isAdded) showHomeVisibilitySettings(context, fragment, prefs, onUpdate) }
                    dm.showEditModeInfoSheet()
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
            SheetTitle(stringResource(R.string.auto_media_widget_section))
            Column(modifier = Modifier.fadingScroll(), verticalArrangement = Arrangement.spacedBy(0.dp)) {
                MediaWidgetTab(fragment, dialogManager, onUpdate)
            }
        }
    }

    @Composable
    fun MediaWidgetTab(fragment: Fragment, dialogManager: ComposeDialogManager, onUpdate: () -> Unit) {
        val vm = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]
        val uiState by vm.homeUiState.collectAsState()
                ToggleRow(stringResource(R.string.show_audio_widget), uiState.showAudioWidget, note = stringResource(R.string.desc_audio_widget), icon = Icons.Rounded.MusicNote) { checked ->
                    vm.setShowAudioWidget(checked)
                    onUpdate()
                }
                CycleRow(
                    label = stringResource(R.string.audio_widget_position),
                    options = arrayOf(stringResource(R.string.audio_widget_above_bottom), stringResource(R.string.audio_widget_under_date)),
                    currentIndex = uiState.audioWidgetPosition.coerceIn(0, 1)
                , note = stringResource(R.string.desc_audio_widget_position), icon = Icons.Rounded.VerticalAlignCenter) { nextIndex ->
                    vm.setAudioWidgetPosition(nextIndex)
                    onUpdate()
                }
                SettingRow(
                    label = stringResource(R.string.audio_widget_style),
                    value = stringResource(arrayOf(R.string.option_default, R.string.audio_widget_style_minimal, R.string.audio_widget_style_card, R.string.audio_widget_style_cover)[uiState.audioWidgetStyle.coerceIn(0, 3)])
                , note = stringResource(R.string.desc_audio_widget_style), icon = Icons.Rounded.Style) {
                    currentSheet?.dismiss()
                    dialogManager.showAudioWidgetStylePicker(vm) { onUpdate() }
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
        val clickDateActions = buildGestureActions(context, includeOpenApp = true)
        val appLabelClickDate = prefs.appClickDate.activityLabel
        val clickDateDisplay = when (uiState.clickDateAction) {
            Constants.Action.OpenApp -> if (appLabelClickDate.isEmpty()) context.getString(R.string.open_app) else appLabelClickDate
            Constants.Action.OpenAppDrawer -> context.getString(R.string.app_drawer)
            else -> uiState.clickDateAction.getString(context)
        }
        SettingRow(label = stringResource(R.string.date_click_app), value = clickDateDisplay, note = stringResource(R.string.desc_date_tap), icon = Icons.Rounded.CalendarToday) {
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
        SettingRow(label = stringResource(TypeElement.Date.pickerRes), value = TypographyEditor.summary(context, prefs, vm, TypeElement.Date), note = TypographyEditor.fontNote(context, prefs, TypeElement.Date), icon = Icons.Rounded.CalendarToday) {
            openTypography(context, dialogManager, vm, prefs, TypeElement.Date, onUpdate)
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
            com.github.gezimos.inkos.helper.system.DeviceHelper.hasWeatherSource(context)
        }
        if (uiState.dateRowMode == com.github.gezimos.inkos.data.DateRowMode.USAGE) {
            val periodOptions = arrayOf(stringResource(R.string.option_today), stringResource(R.string.option_this_week), stringResource(R.string.option_this_month), stringResource(R.string.option_all_time))
            CycleRow(stringResource(R.string.usage_period), periodOptions, uiState.totalUsagePeriod, note = stringResource(R.string.desc_usage_period), icon = Icons.Rounded.DateRange) { next ->
                vm.setTotalUsagePeriod(next)
            }
            ScreenTimeToggles(context, dialogManager, vm, uiState)
        }

        ToggleRow(stringResource(R.string.show_date_row_date), uiState.showDate, note = stringResource(R.string.desc_show_date), icon = Icons.Rounded.CalendarToday) { checked ->
            vm.setShowDate(checked)
            vm.refreshDateBattery(context)
            onUpdate()
        }
        if (uiState.dateRowMode == com.github.gezimos.inkos.data.DateRowMode.ITEMS) {
            ToggleRow(stringResource(R.string.show_battery), uiState.showDateBatteryCombo, note = stringResource(R.string.desc_show_battery), icon = Icons.Rounded.BatteryFull) { checked ->
                vm.setShowDateBatteryCombo(checked)
                vm.refreshDateBattery(context)
                onUpdate()
            }
            if (hasWeatherSource) {
                ToggleRow(stringResource(R.string.show_weather), uiState.showWeather, note = stringResource(R.string.desc_show_weather), icon = Icons.Rounded.WbSunny) { checked ->
                    vm.setShowWeather(checked)
                    onUpdate()
                }
            }
            ToggleRow(stringResource(R.string.show_date_row_notifications), uiState.showNotificationCount, note = stringResource(R.string.desc_notification_count), icon = Icons.Rounded.Notifications) { checked ->
                vm.setShowNotificationCount(checked)
                onUpdate()
            }

            if (uiState.showNotificationCount) {
                val countSourceOptions = arrayOf(stringResource(R.string.option_simple_tray), stringResource(R.string.option_letters), stringResource(R.string.option_hub), stringResource(R.string.option_android))
                val countIndex = uiState.notificationCountSource.coerceIn(0, countSourceOptions.size - 1)
                SettingRow(label = stringResource(R.string.notification_count_origin), value = countSourceOptions[countIndex], note = stringResource(R.string.desc_notification_style), icon = Icons.Rounded.Tag) {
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
        }

        ToggleRow(stringResource(R.string.date_row_icons), !uiState.hideRowIcons, note = stringResource(R.string.desc_date_row_icons), icon = Icons.Rounded.EmojiSymbols) { checked ->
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
        SettingRow(label = stringResource(R.string.date_format), value = dateFormatOptions[dateIndex], note = stringResource(R.string.desc_date_format), icon = Icons.Rounded.DateRange) {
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
                Column(modifier = Modifier.fadingScroll()) {
                BottomWidgetTab(context, fragment, prefs, selectedTabIndex.value, dialogManager, onUpdate, reopen = { if (fragment.isAdded) showBottomWidgetSettings(context, fragment, prefs, onUpdate) })
                }
            }
        }
    }
    fun showBackgroundSettings(context: Context, fragment: Fragment, prefs: Prefs, initialTab: Int = 0, onUpdate: () -> Unit) {
        currentSheet?.dismiss()

        var lastTab = initialTab
        val dialogManager = ComposeDialogManager(context, fragment.requireActivity())
        dialogManager.onAfterDismiss = { if (fragment.isAdded) showBackgroundSettings(context, fragment, prefs, lastTab, onUpdate) }
        val vm = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]

        showDialog(context, prefs) {
            val selectedTabIndex = remember { mutableStateOf(initialTab) }
            lastTab = selectedTabIndex.value
            val screenScale = rememberScreenScale()
            val uiState by vm.homeUiState.collectAsState()
            val bgTitle = when (selectedTabIndex.value) { 0 -> stringResource(R.string.tab_theme); 1 -> stringResource(R.string.tab_alignment); else -> stringResource(R.string.tab_islands_corners) }
            SheetTitle(bgTitle)
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                SheetTabRow(
                    selectedIndex = selectedTabIndex.value,
                    tabs = listOf(
                        { Icon(imageVector = Icons.Rounded.Palette, contentDescription = stringResource(R.string.tab_theme), ) },
                        { Icon(imageVector = Icons.AutoMirrored.Rounded.FormatAlignLeft, contentDescription = stringResource(R.string.tab_alignment), ) },
                        { Icon(imageVector = Icons.AutoMirrored.Rounded.ViewList, contentDescription = stringResource(R.string.tab_islands_corners), ) }
                    ),
                    onTabSelected = { selectedTabIndex.value = it }
                )
                Spacer(modifier = Modifier.height(8.dp.scaled(screenScale)))
                Column(modifier = Modifier.fadingScroll()) {
                BackgroundTab(context, fragment, prefs, selectedTabIndex.value, dialogManager, onUpdate, reopen = { if (fragment.isAdded) showBackgroundSettings(context, fragment, prefs, 0, onUpdate) })
                }
            }
        }
    }

    fun showGesturesSettings(context: Context, fragment: Fragment, prefs: Prefs, onUpdate: () -> Unit, initialTab: Int = 0) {
        currentSheet?.dismiss()
        var lastTab = initialTab
        val dialogManager = ComposeDialogManager(context, fragment.requireActivity())
        dialogManager.onAfterDismiss = { if (fragment.isAdded) showGesturesSettings(context, fragment, prefs, onUpdate, lastTab) }
        val vm = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]
        showDialog(context, prefs) {
            val selectedTab = remember { mutableStateOf(initialTab) }
            lastTab = selectedTab.value
            val uiState by vm.homeUiState.collectAsState()
            val screenScale = rememberScreenScale()
            val title = when (selectedTab.value) {
                0 -> stringResource(R.string.swipe_movement)
                1 -> stringResource(R.string.tap_click_actions)
                else -> stringResource(R.string.other_functions)
            }
            SheetTitle(title)
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                SheetTabRow(
                    selectedIndex = selectedTab.value,
                    tabs = listOf(
                        { Icon(imageVector = Icons.Rounded.Swipe, contentDescription = stringResource(R.string.swipe_movement)) },
                        { Icon(imageVector = Icons.Rounded.TouchApp, contentDescription = stringResource(R.string.tap_click_actions)) },
                        { Icon(imageVector = Icons.Rounded.Tune, contentDescription = stringResource(R.string.other_functions)) }
                    ),
                    onTabSelected = { selectedTab.value = it }
                )
                Spacer(modifier = Modifier.height(8.dp.scaled(screenScale)))
                Column(modifier = Modifier.fadingScroll()) {
                    GesturesTab(context, fragment, prefs, selectedTab.value, dialogManager, onUpdate)
                }
            }
        }
    }

    @Composable
    fun ClockTab(context: Context, fragment: Fragment, prefs: Prefs, tab: Int, dialogManager: ComposeDialogManager, onUpdate: () -> Unit, reopen: () -> Unit = {}) {
        val vm = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]
        val screenScale = rememberScreenScale()
        val uiState by vm.homeUiState.collectAsState()
        val hasClock = uiState.hasClock
        when (tab) {
            0 -> {
                SettingRow(
                    label = stringResource(R.string.row_clock_style),
                    value = stringResource(com.github.gezimos.inkos.data.ClockModule.nameRes(uiState.clockModule))
                , note = stringResource(R.string.desc_clock_style), icon = Icons.Rounded.Style) {
                    currentSheet?.dismiss()
                    dialogManager.showClockDateStylePicker(vm, 0, onWidgetChosen = {
                        val settings = fragment as? com.github.gezimos.inkos.ui.settings.SettingsFragment
                        if (settings != null) settings.openClockFunction() else pendingClockTab = 1
                    }) { onUpdate() }
                }
                CycleRow(label = stringResource(R.string.tab_alignment), options = arrayOf(stringResource(R.string.left), stringResource(R.string.center), stringResource(R.string.right)), currentIndex = uiState.clockAlignment.coerceIn(0, 2), showAlignment = true, note = stringResource(R.string.desc_clock_align), icon = Icons.AutoMirrored.Rounded.FormatAlignLeft) { nextIndex ->
                    vm.setHomeClockAlignment(nextIndex)
                    onUpdate()
                }
                if (hasClock) {
                    SettingRow(label = stringResource(TypeElement.Clock.pickerRes), value = TypographyEditor.summary(context, prefs, vm, TypeElement.Clock), note = TypographyEditor.fontNote(context, prefs, TypeElement.Clock), icon = Icons.Rounded.Schedule) {
                        openTypography(context, dialogManager, vm, prefs, TypeElement.Clock, onUpdate)
                    }
                }

                SettingRow(label = stringResource(R.string.fonts_settings_title), value = "", note = stringResource(R.string.desc_fonts_settings), icon = Icons.Rounded.FontDownload) {
                    currentSheet?.dismiss()
                    try {
                        openSettings(fragment, "Fonts")
                    } catch (_: Exception) {}
                }
            }
            1 -> {
                val effectiveStyle = uiState.effectiveClockStyle

                if (uiState.clockModule == com.github.gezimos.inkos.data.ClockModule.WIDGET) {
                    val widgetHelper = remember { AppWidgetHelper.getInstance(context) }
                    val widgetLabel = remember(uiState.topWidgetId) { widgetHelper.getCurrentWidgetLabel(top = true) } ?: stringResource(R.string.option_none_widget)
                    SettingRow(label = stringResource(R.string.choose_android_widget), value = widgetLabel, note = stringResource(R.string.desc_choose_widget), icon = Icons.Rounded.Widgets) {
                        currentSheet?.dismiss()
                        if (fragment is com.github.gezimos.inkos.ui.home.HomeFragmentCompose) {
                            showWidgetPickerSheet(context, fragment, prefs, widgetHelper, vm, top = true, onUpdate = onUpdate)
                        } else {
                            com.github.gezimos.inkos.ui.home.HomeFragmentCompose.pendingTopWidgetPickerSignal = true
                            try { fragment.findNavController().popBackStack(R.id.mainFragment, false) } catch (_: Exception) {}
                        }
                    }
                    SettingRow(label = stringResource(R.string.android_widget_height), value = "${uiState.topWidgetHeight}dp", note = stringResource(R.string.desc_top_widget_height), icon = Icons.Rounded.Height) {
                        currentSheet?.dismiss()
                        dialogManager.showSliderDialog(
                            context = context,
                            title = context.getString(R.string.android_widget_height),
                            minValue = Constants.MIN_ANDROID_WIDGET_HEIGHT,
                            maxValue = Constants.MAX_ANDROID_WIDGET_HEIGHT,
                            currentValue = uiState.topWidgetHeight,
                            defaultValue = Constants.DEFAULT_ANDROID_WIDGET_HEIGHT,
                            liveUpdate = true,
                            onValueSelected = { vm.setTopWidgetHeight(it) }
                        )
                    }
                    if (uiState.topWidgetId != -1) {
                        SettingRow(label = stringResource(R.string.remove_android_widget), value = "", note = stringResource(R.string.desc_remove_widget), icon = Icons.Rounded.Delete) {
                            currentSheet?.dismiss()
                            widgetHelper.removeWidget(top = true)
                            vm.setTopWidgetId(-1)
                            onUpdate()
                        }
                    }
                    WidgetColorsRow(context, page = false)
                }

                if (hasClock) {
                    val clockOptions = arrayOf(stringResource(R.string.option_system), stringResource(R.string.option_24_hour), stringResource(R.string.option_12_hour), stringResource(R.string.option_12_hour_alt))
                    val clockIndex = uiState.clockMode.coerceIn(0, clockOptions.size - 1)
                    SettingRow(label = stringResource(R.string.clock_format), value = clockOptions[clockIndex], note = stringResource(R.string.desc_clock_format), icon = Icons.Rounded.AccessTime) {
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

                    ToggleRow(stringResource(R.string.show_am_pm), uiState.showAmPm, note = stringResource(R.string.desc_show_am_pm), icon = Icons.Rounded.AccessTime) { checked ->
                        vm.setShowAmPm(checked)
                        onUpdate()
                    }

                    val secondsSupported = ClockStyles.supportsSeconds(effectiveStyle)
                    ToggleRow(
                        stringResource(R.string.show_clock_seconds),
                        uiState.showClockSeconds && secondsSupported,
                        enabled = secondsSupported,
                        note = if (secondsSupported) stringResource(R.string.desc_show_clock_seconds) else clockStylesNote(context, ClockStyles.SECONDS), icon = Icons.Rounded.Timer
                    ) { checked ->
                        vm.setShowClockSeconds(checked)
                        onUpdate()
                    }

                    val secondClockSupported = ClockStyles.supportsSecondClock(effectiveStyle)
                    ToggleRow(
                        stringResource(R.string.dual_clocks),
                        uiState.showSecondClock && secondClockSupported,
                        enabled = secondClockSupported,
                        note = if (secondClockSupported) stringResource(R.string.desc_dual_clocks) else clockStylesNote(context, ClockStyles.SECOND_CLOCK), icon = Icons.Rounded.Public
                    ) { checked ->
                        vm.setShowSecondClock(checked)
                        onUpdate()
                    }

                    if (secondClockSupported) {
                        if (uiState.showSecondClock) {
                            SettingRow(label = stringResource(R.string.second_clock_zone), value = remember(uiState.secondClockZone) { com.github.gezimos.inkos.helper.time.TimeZones.city(uiState.secondClockZone) }, note = stringResource(R.string.desc_second_clock_zone), icon = Icons.Rounded.Public) {
                                currentSheet?.dismiss()
                                dialogManager.showTimeZonePicker(uiState.secondClockZone) { zone ->
                                    vm.setSecondClockZone(zone)
                                    onUpdate()
                                }
                            }
                        }
                    }
                }
            }
            2 -> {
                val clickClockActions = buildGestureActions(context, includeOpenApp = true)
                val appLabelClickClock = prefs.appClickClock.activityLabel
                val clickClockDisplay = when (uiState.clickClockAction) {
                    Constants.Action.OpenApp -> if (appLabelClickClock.isEmpty()) context.getString(R.string.open_app) else appLabelClickClock
                    Constants.Action.OpenAppDrawer -> context.getString(R.string.app_drawer)
                    else -> uiState.clickClockAction.getString(context)
                }
                SettingRow(label = stringResource(R.string.clock_click_app), value = clickClockDisplay, note = stringResource(R.string.desc_clock_tap), icon = Icons.Rounded.Schedule) {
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

                SettingRow(label = stringResource(R.string.edit_all_gestures), value = "", note = stringResource(R.string.desc_gestures_settings), icon = Icons.Rounded.TouchApp) {
                    currentSheet?.dismiss()
                    try {
                        showGesturesSettings(context, fragment, prefs, onUpdate)
                    } catch (_: Exception) {}
                }

                SettingRow(label = stringResource(R.string.dpad_keypad_settings_title), value = "", note = stringResource(R.string.desc_dpad_keypad_settings), icon = Icons.Rounded.Keyboard) {
                    currentSheet?.dismiss()
                    try {
                        openSettings(fragment, "DpadKeypad")
                    } catch (_: Exception) {}
                }
            }
        }
    }

    @Composable
    fun BottomWidgetTab(context: Context, fragment: Fragment, prefs: Prefs, tab: Int, dialogManager: ComposeDialogManager, onUpdate: () -> Unit, reopen: () -> Unit = {}) {
        val vm = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]
        val screenScale = rememberScreenScale()
        val uiState by vm.homeUiState.collectAsState()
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
        when (tab) {
            0 -> {
                val currentIdx = bottomWidgetValues.indexOf(uiState.bottomWidgetType).coerceAtLeast(0)
                SettingRow(label = context.getString(R.string.choose_android_widget), value = bottomWidgetLabels.getOrElse(currentIdx) { "" }, note = stringResource(R.string.desc_bottom_widget), icon = Icons.Rounded.Widgets) {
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
                        SettingRow(label = stringResource(R.string.quote_text), value = uiState.quoteText, note = stringResource(R.string.desc_quote_text), icon = Icons.Rounded.FormatQuote) {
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
                            "${selectedCalendars.size}"
                        }
                        SettingRow(label = context.getString(R.string.events_choose_calendar), value = calendarDisplayName, note = stringResource(R.string.desc_events_calendar), icon = Icons.Rounded.Event) {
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
                        SettingRow(label = context.getString(R.string.events_filter), value = filterLabels.getOrElse(prefs.eventsFilter) { context.getString(R.string.events_filter_1week) }, note = stringResource(R.string.desc_events_filter), icon = Icons.Rounded.FilterList) {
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
                        ToggleRow(stringResource(R.string.events_hide_controls), prefs.eventsHideControls, note = stringResource(R.string.desc_events_hide_controls), icon = Icons.Rounded.VisibilityOff) { checked ->
                            vm.setEventsHideControls(checked)
                            onUpdate()
                        }
                    }
                    Constants.BottomWidgetType.AndroidWidget.value -> {
                        val currentLabel = appWidgetHelper.getCurrentWidgetLabel() ?: stringResource(R.string.option_none_widget)
                        SettingRow(label = stringResource(R.string.choose_android_widget), value = currentLabel, note = stringResource(R.string.desc_choose_widget), icon = Icons.Rounded.Widgets) {
                            currentSheet?.dismiss()
                            showWidgetPickerSheet(context, fragment, prefs, appWidgetHelper, vm, onUpdate = onUpdate)
                        }
                        if (uiState.androidWidgetId != -1) {
                            SettingRow(label = stringResource(R.string.remove_android_widget), value = "", note = stringResource(R.string.desc_remove_widget), icon = Icons.Rounded.Delete) {
                                currentSheet?.dismiss()
                                appWidgetHelper.removeWidget()
                                vm.setAndroidWidgetId(-1)
                                onUpdate()
                            }
                        }
                    }
                    Constants.BottomWidgetType.Shortcuts.value -> {
                        val shortcutActions = buildGestureActions(context, includeOpenApp = true)

                        SettingRow(label = stringResource(R.string.shortcut_left_icon), value = uiState.shortcutLeftIcon.name, note = stringResource(R.string.desc_shortcut_icon), icon = Icons.Rounded.Stars) {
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
                        SettingRow(label = stringResource(R.string.shortcut_left_action), value = leftDisplay, note = stringResource(R.string.desc_shortcut_action), icon = Icons.Rounded.TouchApp) {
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

                        SettingRow(label = stringResource(R.string.shortcut_right_icon), value = uiState.shortcutRightIcon.name, note = stringResource(R.string.desc_shortcut_icon), icon = Icons.Rounded.Stars) {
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
                        SettingRow(label = stringResource(R.string.shortcut_right_action), value = rightDisplay, note = stringResource(R.string.desc_shortcut_action), icon = Icons.Rounded.TouchApp) {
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

                        ToggleRow(stringResource(R.string.bottom_widget_page_dots), uiState.shortcutPageDots, note = stringResource(R.string.desc_shortcut_page_dots), icon = Icons.Rounded.MoreHoriz) { checked ->
                            vm.setShortcutPageDots(checked)
                        }
                        ToggleRow(stringResource(R.string.hide_outline), uiState.shortcutHideOutline, note = stringResource(R.string.desc_hide_outline), icon = Icons.Rounded.BorderClear) { checked ->
                            vm.setShortcutHideOutline(checked)
                        }
                    }
                    Constants.BottomWidgetType.TotalUsage.value -> {
                        val periodOptions = arrayOf(stringResource(R.string.option_today), stringResource(R.string.option_this_week), stringResource(R.string.option_this_month), stringResource(R.string.option_all_time))
                        CycleRow(stringResource(R.string.usage_period), periodOptions, uiState.totalUsagePeriod, note = stringResource(R.string.desc_usage_period), icon = Icons.Rounded.DateRange) { next ->
                            vm.setTotalUsagePeriod(next)
                        }
                        ScreenTimeToggles(context, dialogManager, vm, uiState)
                    }
                    else -> {}
                }
            }
            1 -> {
                if (uiState.bottomWidgetType == Constants.BottomWidgetType.Media.value) {
                    SettingRow(
                        label = stringResource(R.string.audio_widget_style),
                        value = stringResource(arrayOf(R.string.option_default, R.string.audio_widget_style_minimal, R.string.audio_widget_style_card, R.string.audio_widget_style_cover)[uiState.audioWidgetStyle.coerceIn(0, 3)])
                    , note = stringResource(R.string.desc_audio_widget_style), icon = Icons.Rounded.Style) {
                        currentSheet?.dismiss()
                        dialogManager.showAudioWidgetStylePicker(vm) { onUpdate() }
                    }
                }
                CycleRow(label = stringResource(R.string.home_quote_alignment), options = arrayOf(stringResource(R.string.left), stringResource(R.string.center), stringResource(R.string.right)), currentIndex = uiState.quoteAlignment.coerceIn(0, 2), showAlignment = true, note = stringResource(R.string.desc_quote_alignment), icon = Icons.AutoMirrored.Rounded.FormatAlignLeft) { nextIndex ->
                    vm.setHomeQuoteAlignment(nextIndex)
                    onUpdate()
                }
                when (uiState.bottomWidgetType) {
                    Constants.BottomWidgetType.Quote.value -> {
                        SettingRow(label = stringResource(TypeElement.Quote.pickerRes), value = TypographyEditor.summary(context, prefs, vm, TypeElement.Quote), note = TypographyEditor.fontNote(context, prefs, TypeElement.Quote), icon = Icons.Rounded.FormatQuote) {
                            openTypography(context, dialogManager, vm, prefs, TypeElement.Quote, onUpdate)
                        }
                    }
                    Constants.BottomWidgetType.Events.value -> {
                        SettingRow(label = stringResource(TypeElement.Quote.pickerRes), value = TypographyEditor.summary(context, prefs, vm, TypeElement.Quote), note = TypographyEditor.fontNote(context, prefs, TypeElement.Quote), icon = Icons.Rounded.FormatQuote) {
                            openTypography(context, dialogManager, vm, prefs, TypeElement.Quote, onUpdate, title = context.getString(R.string.bottom_widget_events))
                        }
                    }
                    Constants.BottomWidgetType.Shortcuts.value -> {
                        SettingRow(label = stringResource(R.string.icon_size), value = "${uiState.quoteSize}", note = stringResource(R.string.desc_shortcut_icon_size), icon = Icons.Rounded.PhotoSizeSelectSmall) {
                            currentSheet?.dismiss()
                            dialogManager.showSliderDialog(context = context, title = context.getString(R.string.icon_size), minValue = 10, maxValue = 64, currentValue = uiState.quoteSize, liveUpdate = true, defaultValue = Prefs.defaults(context).quoteSize) {
                                vm.setQuoteSize(it)
                                onUpdate()
                            }
                        }
                    }
                    Constants.BottomWidgetType.TotalUsage.value -> {
                        SettingRow(label = stringResource(TypeElement.Quote.pickerRes), value = TypographyEditor.summary(context, prefs, vm, TypeElement.Quote), note = TypographyEditor.fontNote(context, prefs, TypeElement.Quote), icon = Icons.Rounded.FormatQuote) {
                            openTypography(context, dialogManager, vm, prefs, TypeElement.Quote, onUpdate, title = context.getString(R.string.bottom_widget_total_usage))
                        }
                    }
                    Constants.BottomWidgetType.AndroidWidget.value -> {
                        WidgetColorsRow(context, page = false)
                        SettingRow(label = stringResource(R.string.quote_text_size), value = "${uiState.androidWidgetHeight}dp / ${uiState.androidWidgetMarginStart}% / ${uiState.androidWidgetMarginEnd}%", note = stringResource(R.string.desc_widget_size_margins), icon = Icons.Rounded.FormatSize) {
                            currentSheet?.dismiss()
                            dialogManager.showSheet {
                                val ws by vm.homeUiState.collectAsState()
                                val d = remember { Prefs.defaults(context) }
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    SheetTitle(
                                        stringResource(R.string.quote_text_size),
                                        onReset = {
                                            vm.setAndroidWidgetHeight(d.androidWidgetHeight)
                                            vm.setAndroidWidgetMarginStart(d.androidWidgetMarginStart)
                                            vm.setAndroidWidgetMarginEnd(d.androidWidgetMarginEnd)
                                            onUpdate()
                                        },
                                        resetEnabled = ws.androidWidgetHeight != d.androidWidgetHeight || ws.androidWidgetMarginStart != d.androidWidgetMarginStart || ws.androidWidgetMarginEnd != d.androidWidgetMarginEnd
                                    )
                                    SheetSlider(stringResource(R.string.android_widget_height), ws.androidWidgetHeight, Constants.MIN_ANDROID_WIDGET_HEIGHT, Constants.MAX_ANDROID_WIDGET_HEIGHT, d.androidWidgetHeight) { vm.setAndroidWidgetHeight(it); onUpdate() }
                                    SheetSlider(stringResource(R.string.android_widget_margin_start), ws.androidWidgetMarginStart, 0, Constants.MAX_ANDROID_WIDGET_MARGIN, d.androidWidgetMarginStart) { vm.setAndroidWidgetMarginStart(it); onUpdate() }
                                    SheetSlider(stringResource(R.string.android_widget_margin_end), ws.androidWidgetMarginEnd, 0, Constants.MAX_ANDROID_WIDGET_MARGIN, d.androidWidgetMarginEnd) { vm.setAndroidWidgetMarginEnd(it); onUpdate() }
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                            }
                        }
                    }
                    else -> {}
                }
                SettingRow(label = stringResource(R.string.fonts_settings_title), value = "", note = stringResource(R.string.desc_fonts_settings), icon = Icons.Rounded.FontDownload) {
                    currentSheet?.dismiss()
                    try {
                        openSettings(fragment, "Fonts")
                    } catch (_: Exception) {}
                }
            }
            2 -> {
                when (uiState.bottomWidgetType) {
                    Constants.BottomWidgetType.Quote.value -> {
                        val quoteActions = buildGestureActions(context, includeOpenApp = true)
                        val appLabelQuote = prefs.appQuoteWidget.activityLabel
                        val quoteDisplay = when (uiState.quoteAction) {
                            Constants.Action.OpenApp -> if (appLabelQuote.isEmpty()) context.getString(R.string.open_app) else appLabelQuote
                            Constants.Action.OpenAppDrawer -> context.getString(R.string.app_drawer)
                            else -> uiState.quoteAction.getString(context)
                        }
                        SettingRow(label = stringResource(R.string.click_quote_action), value = quoteDisplay, note = stringResource(R.string.desc_quote_tap), icon = Icons.Rounded.TouchApp) {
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
                SettingRow(label = stringResource(R.string.edit_all_gestures), value = "", note = stringResource(R.string.desc_gestures_settings), icon = Icons.Rounded.TouchApp) {
                    currentSheet?.dismiss()
                    try { showGesturesSettings(context, fragment, prefs, onUpdate) } catch (_: Exception) {}
                }

                SettingRow(label = stringResource(R.string.dpad_keypad_settings_title), value = "", note = stringResource(R.string.desc_dpad_keypad_settings), icon = Icons.Rounded.Keyboard) {
                    currentSheet?.dismiss()
                    try { openSettings(fragment, "DpadKeypad") } catch (_: Exception) {}
                }
            }
        }
    }

    @Composable
    fun BackgroundTab(context: Context, fragment: Fragment, prefs: Prefs, tab: Int, dialogManager: ComposeDialogManager, onUpdate: () -> Unit, reopen: () -> Unit = {}) {
        val vm = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]
        val screenScale = rememberScreenScale()
        val uiState by vm.homeUiState.collectAsState()
        when (tab) {
            0 -> {
                val detectedScale = remember { com.github.gezimos.inkos.style.detectScaleMode(context) }
                val scaleModes = com.github.gezimos.inkos.style.UiScaleMode.entries.filter { it != com.github.gezimos.inkos.style.UiScaleMode.AUTO }
                val activeScale = com.github.gezimos.inkos.style.UiScaleMode.fromId(prefs.uiScaleMode)
                val autoSuffix = stringResource(R.string.label_auto_suffix)
                val scaleLabels = scaleModes.map { mode -> context.getString(mode.labelRes) + if (mode == detectedScale) autoSuffix else "" }
                val scaleIndex = scaleModes.indexOf(if (activeScale == com.github.gezimos.inkos.style.UiScaleMode.AUTO) detectedScale else activeScale)
                SettingRow(label = stringResource(R.string.themes), value = com.github.gezimos.inkos.ui.settings.getChosenThemeDisplayName(context), note = stringResource(R.string.desc_theme_preset), icon = Icons.Rounded.Palette) {
                    currentSheet?.dismiss()
                    fragment.findNavController().navigate(R.id.themePresetsFragment)
                }

                SettingRow(label = stringResource(R.string.theme_mode), value = when (uiState.appTheme) {
                    Constants.Theme.Dark -> Constants.Theme.Dark.getString(context)
                    Constants.Theme.Light -> Constants.Theme.Light.getString(context)
                    else -> Constants.Theme.System.getString(context)
                }, note = stringResource(R.string.desc_theme_mode), icon = Icons.Rounded.DarkMode) {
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

                ColorSettingRow(
                    label = stringResource(R.string.element_colors),
                    color1 = Color(uiState.backgroundColor),
                    color2 = Color(uiState.textColor),
                    note = stringResource(R.string.desc_element_colors),
                    icon = Icons.Rounded.ColorLens
                ) {
                    currentSheet?.dismiss()
                    fragment.findNavController().navigate(R.id.colorEditorFragment)
                }

                val wallpaperVis = 100 - (uiState.backgroundOpacity.coerceIn(0, 255) * 100 / 255)
                SettingRow(label = stringResource(R.string.wallpaper_visibility), value = "$wallpaperVis%", note = stringResource(R.string.desc_wallpaper_opacity), icon = Icons.Rounded.Opacity) {
                    showWallpaperVisibilitySettings(context, fragment, prefs)
                }

                SettingRow(label = stringResource(R.string.wallpaper), value = stringResource(R.string.set), note = stringResource(R.string.desc_wallpaper), icon = Icons.Rounded.Wallpaper) {
                    currentSheet?.dismiss()
                    fragment.findNavController().navigate(R.id.wallpaperFragment)
                }

                SettingRow(label = stringResource(R.string.ui_scale), value = scaleLabels.getOrElse(scaleIndex) { "" }, note = stringResource(R.string.desc_ui_scale), icon = Icons.Rounded.ZoomIn) {
                    currentSheet?.dismiss()
                    dialogManager.showSingleChoiceDialog(
                        context = context,
                        options = scaleLabels.toTypedArray(),
                        titleResId = R.string.ui_scale,
                        selectedIndex = scaleIndex,
                        onItemSelected = { label ->
                            val mode = scaleModes[scaleLabels.indexOf(label)]
                            vm.applyUiScale(if (mode == detectedScale) 0 else mode.id, mode.scale)
                            try { fragment.requireActivity().recreate() } catch (_: Exception) {}
                            onUpdate()
                        }
                    )
                }

                ToggleRow(stringResource(R.string.show_status_bar), uiState.showStatusBar, note = stringResource(R.string.desc_status_bar), icon = Icons.Rounded.SignalCellularAlt) { checked ->
                    vm.setShowStatusBar(checked)
                    val activity = fragment.requireActivity()
                    if (checked) showStatusBar(activity) else hideStatusBar(activity)
                    onUpdate()
                    android.os.Handler(android.os.Looper.getMainLooper()).post {
                        reopen()
                    }
                }
                ToggleRow(stringResource(R.string.show_navigation_bar), uiState.showNavigationBar, note = stringResource(R.string.desc_navigation_bar), icon = Icons.Rounded.Navigation) { checked ->
                    vm.setShowNavigationBar(checked)
                    val activity = fragment.requireActivity()
                    if (checked) showNavigationBar(activity) else hideNavigationBar(activity)
                    onUpdate()
                    android.os.Handler(android.os.Looper.getMainLooper()).post {
                        reopen()
                    }
                }
            }
            1 -> {

                val alignmentOptions = arrayOf(stringResource(R.string.left), stringResource(R.string.center), stringResource(R.string.right))

                CycleRow(label = context.getString(R.string.home_item_clock), options = alignmentOptions, currentIndex = uiState.clockAlignment.coerceIn(0, 2), showAlignment = true, note = stringResource(R.string.desc_clock_align), icon = Icons.AutoMirrored.Rounded.FormatAlignLeft) { nextIndex ->
                    vm.setHomeClockAlignment(nextIndex)
                    onUpdate()
                }

                CycleRow(label = context.getString(R.string.home_item_date), options = alignmentOptions, currentIndex = uiState.dateAlignment.coerceIn(0, 2), showAlignment = true, note = stringResource(R.string.desc_date_align), icon = Icons.AutoMirrored.Rounded.FormatAlignLeft) { nextIndex ->
                    vm.setHomeDateAlignment(nextIndex)
                    onUpdate()
                }

                CycleRow(label = stringResource(R.string.home_apps_alignment_2), options = alignmentOptions, currentIndex = uiState.homeAlignment.coerceIn(0, 2), showAlignment = true, note = stringResource(R.string.desc_home_alignment), icon = Icons.AutoMirrored.Rounded.FormatAlignLeft) { nextIndex ->
                    vm.setHomeAlignment(nextIndex)
                    onUpdate()
                }

                CycleRow(label = context.getString(R.string.home_quote_alignment), options = alignmentOptions, currentIndex = uiState.quoteAlignment.coerceIn(0, 2), showAlignment = true, note = stringResource(R.string.desc_quote_alignment), icon = Icons.AutoMirrored.Rounded.FormatAlignLeft) { nextIndex ->
                    vm.setHomeQuoteAlignment(nextIndex)
                    onUpdate()
                }

                SettingRow(label = stringResource(R.string.home_layout), value = stringResource(com.github.gezimos.inkos.data.HomeLayout.nameRes(uiState.homeLayout)), note = stringResource(R.string.desc_home_layout), icon = Icons.Rounded.Dashboard) {
                    currentSheet?.dismiss()
                    dialogManager.showHomeLayoutPicker(vm) { onUpdate() }
                }

                SettingRow(label = stringResource(R.string.margin_offset), value = "${uiState.topWidgetMargin}/${uiState.bottomWidgetMargin}/${uiState.homeAppsYOffset}", note = stringResource(R.string.desc_margin_offset), icon = Icons.Rounded.Height) {
                    currentSheet?.dismiss()
                    dialogManager.showHomeLayoutPicker(vm, initialTab = 1) { onUpdate() }
                }
            }
            2 -> {

                ToggleRow(stringResource(R.string.text_islands), uiState.textIslands, note = stringResource(R.string.desc_text_islands), icon = Icons.AutoMirrored.Rounded.ViewList) { checked ->
                    vm.setTextIslands(checked)
                    onUpdate()
                }

                ToggleRow(stringResource(R.string.invert_islands), uiState.textIslandsInverted, note = stringResource(R.string.desc_invert_islands), icon = Icons.Rounded.InvertColors) { checked ->
                    vm.setTextIslandsInverted(checked)
                    onUpdate()
                }

                val shapeOptions = arrayOf(stringResource(R.string.option_pill), stringResource(R.string.option_rounded), stringResource(R.string.option_square))
                CycleRow(
                    label = stringResource(R.string.corners),
                    options = shapeOptions,
                    currentIndex = uiState.textIslandsShape,
                note = stringResource(R.string.desc_button_corners), icon = Icons.Rounded.RoundedCorner) { next ->
                    vm.setTextIslandsShape(next)
                    onUpdate()
                }

                val highlightOptions = arrayOf(stringResource(R.string.option_filled), stringResource(R.string.option_underline))
                CycleRow(
                    label = stringResource(R.string.highlight_style),
                    options = highlightOptions,
                    currentIndex = uiState.highlightStyle,
                note = stringResource(R.string.desc_highlight_style), icon = Icons.Rounded.Highlight) { next ->
                    vm.setHighlightStyle(next)
                    onUpdate()
                }
            }
        }
    }

    @Composable
    fun AppsTab(context: Context, fragment: Fragment, prefs: Prefs, tab: Int, dialogManager: ComposeDialogManager, onUpdate: () -> Unit, reopen: () -> Unit = {}) {
        val vm = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]
        val screenScale = rememberScreenScale()
        val uiState by vm.homeUiState.collectAsState()
        when (tab) {
            0 -> {

                SettingRow(label = stringResource(TypeElement.Apps.pickerRes), value = TypographyEditor.summary(context, prefs, vm, TypeElement.Apps), note = TypographyEditor.fontNote(context, prefs, TypeElement.Apps), icon = Icons.Rounded.Menu) {
                    openTypography(context, dialogManager, vm, prefs, TypeElement.Apps, onUpdate)
                }
                CycleRow(label = stringResource(R.string.home_apps_alignment_2), options = arrayOf(stringResource(R.string.left), stringResource(R.string.center), stringResource(R.string.right)), currentIndex = uiState.homeAlignment.coerceIn(0, 2), showAlignment = true, note = stringResource(R.string.desc_home_alignment), icon = Icons.AutoMirrored.Rounded.FormatAlignLeft) { nextIndex ->
                    vm.setHomeAlignment(nextIndex)
                    onUpdate()
                }
                SettingRow(label = stringResource(R.string.home_layout), value = stringResource(com.github.gezimos.inkos.data.HomeLayout.nameRes(uiState.homeLayout)), note = stringResource(R.string.desc_home_layout), icon = Icons.Rounded.Dashboard) {
                    currentSheet?.dismiss()
                    dialogManager.showHomeLayoutPicker(vm) { onUpdate() }
                }
                SettingRow(label = stringResource(R.string.fonts_settings_title), value = "", note = stringResource(R.string.desc_fonts_settings), icon = Icons.Rounded.FontDownload) {
                    currentSheet?.dismiss()
                    try {
                        openSettings(fragment, "Fonts")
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
                    , note = stringResource(R.string.desc_icon_tint_contrast), icon = Icons.Rounded.Contrast) {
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

                ToggleRow(stringResource(R.string.show_home_apps), uiState.showHomeApps, note = stringResource(R.string.desc_show_home_apps), icon = Icons.Rounded.Apps) { checked ->
                    vm.setShowHomeApps(checked)
                    onUpdate()
                }

                SettingRow(label = stringResource(R.string.nr_apps_pages), value = "${uiState.homeAppsNum}/${uiState.homePagesNum}", note = stringResource(R.string.desc_nr_apps_pages), icon = Icons.Rounded.Layers) {
                    currentSheet?.dismiss()
                    try { Constants.updateMaxHomePages(context) } catch (_: Exception) {}
                    dialogManager.showSheet {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            SheetTitle(stringResource(R.string.nr_apps_pages))
                            AppsPagesContent(context, vm, onUpdate)
                        }
                    }
                }

                ToggleRow(stringResource(R.string.home_apps_columns), uiState.homeAppsColumns == 2, note = stringResource(R.string.desc_home_apps_columns), icon = Icons.Rounded.ViewColumn) { checked ->
                    vm.setHomeAppsColumns(if (checked) 2 else 1)
                    onUpdate()
                }

                ToggleRow(stringResource(R.string.page_indicators), uiState.pageIndicatorVisible, note = stringResource(R.string.desc_page_indicator), icon = Icons.Rounded.MoreHoriz) { checked ->
                    vm.setPageIndicatorVisible(checked)
                    onUpdate()
                }

                ToggleRow(context.getString(R.string.home_page_reset), uiState.homeReset, note = stringResource(R.string.desc_page_reset), icon = Icons.Rounded.Restore) { checked ->
                    vm.setHomeReset(checked)
                    onUpdate()
                }

                ToggleRow(context.getString(R.string.extend_home_apps_area), uiState.extendHomeAppsArea, note = stringResource(R.string.desc_extend_area), icon = Icons.Rounded.OpenInFull) { checked ->
                    vm.setExtendHomeAppsArea(checked)
                    onUpdate()
                }
            }
        }
    }

    @Composable
    fun DrawerTab(context: Context, fragment: Fragment, prefs: Prefs, tab: Int, dialogManager: ComposeDialogManager, onUpdate: () -> Unit,
        folderPickerLauncher: androidx.activity.result.ActivityResultLauncher<android.net.Uri?>? = null,
        contactsPermissionLauncher: androidx.activity.result.ActivityResultLauncher<String>? = null,
        audioPermissionLauncher: androidx.activity.result.ActivityResultLauncher<String>? = null, reopen: () -> Unit = {}) {
        val vm = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]
        val screenScale = rememberScreenScale()
        val uiState by vm.homeUiState.collectAsState()
        val drawerState by vm.appsDrawerUiState.collectAsState()
        when (tab) {
            0 -> {
                SettingRow(label = stringResource(R.string.app_size_gap), value = "${uiState.appDrawerSize}/${uiState.appDrawerGap}", note = stringResource(R.string.desc_drawer_size_gap), icon = Icons.Rounded.FormatSize) {
                    currentSheet?.dismiss()
                    dialogManager.showSheet { com.github.gezimos.inkos.ui.dialogs.DrawerSizeGapSheet(vm, onUpdate) }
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
                    showAlignment = true,
                    note = stringResource(R.string.desc_drawer_alignment), icon = Icons.AutoMirrored.Rounded.FormatAlignLeft
                ) { nextIndex ->
                    vm.setAppDrawerAlignment(nextIndex)
                    onUpdate()
                }
                ToggleRow(stringResource(R.string.enable_icons), drawerState.drawerShowIcons, note = stringResource(R.string.desc_drawer_icons), icon = Icons.Rounded.Stars) { checked ->
                    vm.setDrawerShowIcons(checked)
                    onUpdate()
                }
                PageWallpaperRow(context, dialogManager, vm, Constants.Page.Drawer)
            }
            1 -> {
                ToggleRow(stringResource(R.string.enable_search), uiState.appDrawerSearchEnabled, note = stringResource(R.string.desc_show_search_bar), icon = Icons.Rounded.Search) { checked ->
                    vm.setAppDrawerSearchEnabled(checked)
                    onUpdate()
                }
                val searchEnabled = uiState.appDrawerSearchEnabled
                ToggleRow(stringResource(R.string.auto_show_keyboard), uiState.appDrawerAutoShowKeyboard, enabled = searchEnabled, note = stringResource(R.string.desc_auto_keyboard), icon = Icons.Rounded.Keyboard) { checked ->
                    vm.setAppDrawerAutoShowKeyboard(checked)
                    onUpdate()
                }
                ToggleRow(stringResource(R.string.auto_launch_result), uiState.appDrawerAutoLaunch, enabled = searchEnabled, note = stringResource(R.string.desc_auto_open_result), icon = Icons.Rounded.RocketLaunch) { checked ->
                    vm.setAppDrawerAutoLaunch(checked)
                    onUpdate()
                }
                ToggleRow(context.getString(R.string.search_hidden_apps), uiState.appDrawerSearchHiddenAppsEnabled, enabled = searchEnabled, note = stringResource(R.string.desc_search_hidden), icon = Icons.Rounded.VisibilityOff) { checked ->
                    vm.setAppDrawerSearchHiddenAppsEnabled(checked)
                    onUpdate()
                }
                ToggleRow(stringResource(R.string.search_contacts_2), uiState.appDrawerSearchContactsEnabled, enabled = searchEnabled, note = stringResource(R.string.desc_search_contacts), icon = Icons.Rounded.Contacts) { checked ->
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
                        SettingRow(label = stringResource(R.string.contacts_to_show), value = displayOption, note = stringResource(R.string.desc_contact_lists), icon = Icons.Rounded.Contacts) {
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
                ToggleRow(stringResource(R.string.search_web_2), uiState.appDrawerSearchWebEnabled, enabled = searchEnabled, note = stringResource(R.string.desc_search_web), icon = Icons.Rounded.Language) { checked ->
                    vm.setAppDrawerSearchWebEnabled(checked)
                    onUpdate()
                }
                ToggleRow(stringResource(R.string.search_settings_2), uiState.appDrawerSearchSettingsEnabled, enabled = searchEnabled, note = stringResource(R.string.desc_search_settings), icon = Icons.Rounded.Settings) { checked ->
                    vm.setAppDrawerSearchSettingsEnabled(checked)
                    onUpdate()
                }
                ToggleRow(stringResource(R.string.search_music_2), uiState.appDrawerSearchMusicEnabled, enabled = searchEnabled, note = stringResource(R.string.desc_search_music), icon = Icons.Rounded.MusicNote) { checked ->
                    if (checked && audioPermissionLauncher != null && !com.github.gezimos.inkos.helper.search.MusicSearchHelper.hasAudioPermission(context)) {
                        audioPermissionLauncher.launch(
                            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) android.Manifest.permission.READ_MEDIA_AUDIO
                            else android.Manifest.permission.READ_EXTERNAL_STORAGE
                        )
                    } else {
                        vm.setAppDrawerSearchMusicEnabled(checked)
                        onUpdate()
                    }
                }
                ToggleRow(stringResource(R.string.search_files_2), uiState.appDrawerSearchFilesEnabled, enabled = searchEnabled, note = stringResource(R.string.desc_search_files), icon = Icons.Rounded.Folder) { checked ->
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
                    SettingRow(label = stringResource(R.string.search_folders), value = if (folderCount == 0) stringResource(R.string.cd_add) else folderCount.toString(), note = stringResource(R.string.desc_search_folders), icon = Icons.Rounded.FolderOpen) {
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
                ToggleRow(context.getString(R.string.az_filter), uiState.appDrawerAzFilter, note = stringResource(R.string.desc_az_filter), icon = Icons.Rounded.SortByAlpha) { checked ->
                    vm.setAppDrawerAzFilter(checked)
                    onUpdate()
                }
                val sortOrderOptions = arrayOf(stringResource(R.string.option_az), stringResource(R.string.option_most_used), stringResource(R.string.option_last_used))
                CycleRow(
                    label = stringResource(R.string.sort_order),
                    options = sortOrderOptions,
                    currentIndex = drawerState.appDrawerSortOrder.coerceIn(0, 2),
                note = stringResource(R.string.desc_drawer_sort), icon = Icons.AutoMirrored.Rounded.Sort) { nextIndex ->
                    vm.setAppDrawerSortOrder(nextIndex)
                    onUpdate()
                }
                ToggleRow(stringResource(R.string.hide_home_apps), uiState.hideHomeApps, note = stringResource(R.string.desc_hide_home_apps), icon = Icons.Rounded.VisibilityOff) { checked ->
                    vm.setHideHomeApps(checked)
                    onUpdate()
                }
                SettingRow(
                    label = context.getString(R.string.settings_hidden_apps_title),
                    value = if (prefs.hiddenApps.isEmpty()) stringResource(R.string.option_none_widget) else "${prefs.hiddenApps.size}" + stringResource(R.string.count_hidden_suffix),
                note = stringResource(R.string.desc_hidden_apps), icon = Icons.Rounded.VisibilityOff) {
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
                        com.github.gezimos.inkos.helper.system.computeDefaultShortcutSelection(allShortcuts, BuildConfig.APPLICATION_ID)
                    } else {
                        selectedRaw.filter { validKeys.contains(it) }.toSet()
                    }
                    if (allShortcuts.isEmpty() && settingsPairs.isEmpty()) stringResource(R.string.option_none_widget)
                    else if (effectiveSelection.isEmpty()) stringResource(R.string.option_none_widget)
                    else "${effectiveSelection.size}"
                }
                SettingRow(
                    label = context.getString(R.string.app_shortcuts),
                    value = appShortcutsOptionText,
                note = stringResource(R.string.desc_app_shortcuts), icon = Icons.Rounded.Bolt) {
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

    @Composable
    fun GesturesTab(context: Context, fragment: Fragment, prefs: Prefs, tab: Int, dialogManager: ComposeDialogManager, onUpdate: () -> Unit) {
        val vm = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]
        val uiState by vm.homeUiState.collectAsState()
        when (tab) {
            0 -> SwipeRows(context, prefs, vm, uiState, dialogManager, onUpdate)
            1 -> TapRows(context, prefs, vm, uiState, dialogManager, onUpdate)
            else -> GestureOtherRows(context, fragment, vm, uiState, dialogManager, onUpdate)
        }
    }

    @Composable
    fun NotificationsTab(context: Context, fragment: Fragment, prefs: Prefs, tab: Int, dialogManager: ComposeDialogManager, onUpdate: () -> Unit) {
        val vm = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]
        val uiState by vm.homeUiState.collectAsState()
        when (tab) {
            0 -> HomeNotificationRows(context, fragment, prefs, vm, uiState, dialogManager, onUpdate)
            1 -> ChatNotificationRows(context, fragment, prefs, vm, uiState, dialogManager, onUpdate)
            2 -> {
                LettersStyleRows(context, fragment, prefs, vm, uiState, dialogManager, onUpdate)
                LettersFunctionRows(context, fragment, prefs, vm, uiState, dialogManager, onUpdate)
            }
            else -> SimpleTrayRows(context, fragment, prefs, vm, uiState, dialogManager, onUpdate)
        }
    }

    @Composable
    private fun SwipeRows(context: Context, prefs: Prefs, vm: com.github.gezimos.inkos.MainViewModel, uiState: com.github.gezimos.inkos.HomeUiState, dialogManager: ComposeDialogManager, onUpdate: () -> Unit) {
        val swipeActions = remember {
                buildGestureActions(context, includeOpenApp = true) +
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
                        askActionPermission(context, dialogManager, action)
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
                if (!long) {
                    var zone by remember { mutableIntStateOf(prefs.shortSwipeZone) }
                    val zoneOptions = arrayOf(stringResource(R.string.option_zone_whole), stringResource(R.string.option_zone_apps))
                    SettingRow(stringResource(R.string.short_swipe_zone), "", note = zoneOptions[zone.coerceIn(0, 1)], icon = Icons.Rounded.CropFree) {
                        currentSheet?.dismiss()
                        dialogManager.showSingleChoiceDialog(
                            context = context,
                            options = zoneOptions,
                            titleResId = R.string.short_swipe_zone,
                            selectedIndex = zone.coerceIn(0, 1),
                            onItemSelected = { label ->
                                val next = zoneOptions.indexOf(label).coerceAtLeast(0)
                                prefs.shortSwipeZone = next
                                zone = next
                            }
                        )
                    }
                }
            }
    }

    @Composable
    private fun TapRows(context: Context, prefs: Prefs, vm: com.github.gezimos.inkos.MainViewModel, uiState: com.github.gezimos.inkos.HomeUiState, dialogManager: ComposeDialogManager, onUpdate: () -> Unit) {
        @Suppress("UNUSED_VARIABLE") val appsRevision = uiState.gestureAppsRevision
        val actions = remember { buildGestureActions(context, includeOpenApp = true) }
        fun label(action: Constants.Action, app: String): String = when (action) {
            Constants.Action.OpenApp -> app.ifEmpty { context.getString(R.string.open_app) }
            Constants.Action.OpenAppDrawer -> context.getString(R.string.app_drawer)
            else -> action.getString(context)
        }
        fun pick(titleRes: Int, flag: Constants.AppDrawerFlag, current: Constants.Action, app: String, set: (Constants.Action) -> Unit) {
            currentSheet?.dismiss()
            dialogManager.showGestureActionPicker(
                context = context,
                titleResId = titleRes,
                flag = flag,
                allowedActions = actions,
                currentAction = current,
                currentAppLabel = app,
                viewModel = vm,
                onSelect = { action, picked ->
                    if (action == Constants.Action.OpenApp && picked != null) vm.selectAppForFlag(picked, flag) else set(action)
                    askActionPermission(context, dialogManager, action)
                    onUpdate()
                }
            )
        }
        val doubleTapApp = prefs.appDoubleTap.activityLabel
        val clockApp = prefs.appClickClock.activityLabel.ifEmpty { prefs.defaultAlarmApp()?.activityLabel.orEmpty() }
        val dateApp = prefs.appClickDate.activityLabel.ifEmpty { prefs.defaultCalendarApp()?.activityLabel.orEmpty() }
        val quoteApp = prefs.appQuoteWidget.activityLabel
        com.github.gezimos.inkos.ui.dialogs.GestureCardGrid(
            items = listOf(
                com.github.gezimos.inkos.ui.dialogs.GestureCard(context.getString(R.string.double_tap), label(uiState.doubleTapAction, doubleTapApp), {
                    pick(R.string.double_tap, Constants.AppDrawerFlag.SetDoubleTap, uiState.doubleTapAction, doubleTapApp) { vm.setDoubleTapAction(it) }
                }) { com.github.gezimos.inkos.ui.dialogs.GestureIconGlyph(Icons.Rounded.TouchApp, it) },
                com.github.gezimos.inkos.ui.dialogs.GestureCard(context.getString(R.string.home_item_clock), label(uiState.clickClockAction, clockApp), {
                    pick(R.string.clock_click_app, Constants.AppDrawerFlag.SetClickClock, uiState.clickClockAction, clockApp) { vm.setClickClockAction(it) }
                }) { com.github.gezimos.inkos.ui.dialogs.GestureIconGlyph(Icons.Rounded.Schedule, it) },
                com.github.gezimos.inkos.ui.dialogs.GestureCard(context.getString(R.string.home_item_date), label(uiState.clickDateAction, dateApp), {
                    pick(R.string.date_click_app, Constants.AppDrawerFlag.SetClickDate, uiState.clickDateAction, dateApp) { vm.setClickDateAction(it) }
                }) { com.github.gezimos.inkos.ui.dialogs.GestureIconGlyph(Icons.Rounded.CalendarToday, it) },
                com.github.gezimos.inkos.ui.dialogs.GestureCard(context.getString(R.string.quote_widget_label), label(uiState.quoteAction, quoteApp), {
                    pick(R.string.quote_click_app, Constants.AppDrawerFlag.SetQuoteWidget, uiState.quoteAction, quoteApp) { vm.setQuoteAction(it) }
                }) { com.github.gezimos.inkos.ui.dialogs.GestureIconGlyph(Icons.Rounded.FormatQuote, it) }
            ),
            modifier = Modifier.padding(vertical = 4.dp)
        )
    }

    @Composable
    private fun GestureOtherRows(context: Context, fragment: Fragment, vm: com.github.gezimos.inkos.MainViewModel, uiState: com.github.gezimos.inkos.HomeUiState, dialogManager: ComposeDialogManager, onUpdate: () -> Unit) {
        val d = remember { Prefs.defaults(context) }
        val ratio: (Int) -> String = { context.getString(R.string.swipe_ratio_display_format, it / 100f) }
        SettingRow(label = stringResource(R.string.gesture_vs_page_conflict_title), value = stringResource(R.string.option_read_more), note = stringResource(R.string.desc_gesture_vs_page_conflict), icon = Icons.Rounded.Info) {
            currentSheet?.dismiss()
            dialogManager.showGestureVsPageConflictSheet()
        }
        SettingRow(label = stringResource(R.string.short_swipe_ratio), value = ratio((uiState.shortSwipeThresholdRatio * 100).toInt()), note = stringResource(R.string.desc_short_swipe), icon = Icons.Rounded.Swipe) {
            currentSheet?.dismiss()
            dialogManager.showSliderDialog(context, context.getString(R.string.short_swipe_ratio), (Constants.MIN_SHORT_SWIPE_RATIO * 100).toInt(), (Constants.MAX_SHORT_SWIPE_RATIO * 100).toInt(), (uiState.shortSwipeThresholdRatio * 100).toInt(), valueFormatter = ratio, defaultValue = kotlin.math.round(d.shortSwipeThresholdRatio * 100).toInt()) {
                vm.setShortSwipeThresholdRatio(it / 100f)
                onUpdate()
            }
        }
        SettingRow(label = stringResource(R.string.long_swipe_ratio), value = ratio((uiState.longSwipeThresholdRatio * 100).toInt()), note = stringResource(R.string.desc_long_swipe), icon = Icons.Rounded.Swipe) {
            currentSheet?.dismiss()
            dialogManager.showSliderDialog(context, context.getString(R.string.long_swipe_ratio), (Constants.MIN_LONG_SWIPE_RATIO * 100).toInt(), (Constants.MAX_LONG_SWIPE_RATIO * 100).toInt(), (uiState.longSwipeThresholdRatio * 100).toInt(), valueFormatter = ratio, defaultValue = kotlin.math.round(d.longSwipeThresholdRatio * 100).toInt()) {
                vm.setLongSwipeThresholdRatio(it / 100f)
                onUpdate()
            }
        }
        ToggleRow(stringResource(R.string.edge_swipe_back), uiState.edgeSwipeBackEnabled, note = stringResource(R.string.desc_edge_swipe), icon = Icons.AutoMirrored.Rounded.ArrowBack) {
            vm.setEdgeSwipeBackEnabled(it)
            onUpdate()
        }
        ToggleRow(stringResource(R.string.bottom_swipe_deadzone), uiState.bottomSwipeDeadzone, note = stringResource(R.string.desc_bottom_swipe_deadzone), icon = Icons.Rounded.Block) {
            vm.setBottomSwipeDeadzone(it)
            onUpdate()
        }
        SettingRow(label = stringResource(R.string.dpad_keypad_settings_title), value = "", note = stringResource(R.string.desc_dpad_keypad_settings), icon = Icons.Rounded.Keyboard) {
            currentSheet?.dismiss()
            openSettings(fragment, "DpadKeypad")
        }
    }

    private fun askActionPermission(context: Context, dialogManager: ComposeDialogManager, action: Constants.Action) {
        val accessibility = action in setOf(Constants.Action.LockScreen, Constants.Action.ShowRecents, Constants.Action.OpenNotificationShade, Constants.Action.OpenQuickSettings, Constants.Action.OpenPowerDialog) &&
            com.github.gezimos.inkos.services.ActionService.instance() == null
        val writeSettings = action == Constants.Action.Brightness && !android.provider.Settings.System.canWrite(context)
        if (!accessibility && !writeSettings) return
        val back = dialogManager.onAfterDismiss
        dialogManager.onAfterDismiss = {
            dialogManager.showConfirmSheet(
                title = context.getString(if (accessibility) R.string.accessibility_permission_title else R.string.write_settings_permission_title),
                message = context.getString(if (accessibility) R.string.accessibility_permission_message else R.string.write_settings_permission_message),
                confirmText = context.getString(R.string.btn_allow),
                cancelText = context.getString(R.string.btn_deny)
            ) {
                if (accessibility) {
                    context.openAccessibilitySettings()
                } else {
                    context.startActivity(android.content.Intent(android.provider.Settings.ACTION_MANAGE_WRITE_SETTINGS, android.net.Uri.parse("package:${context.packageName}")).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            }
            dialogManager.onAfterDismiss = back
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
        top: Boolean = false,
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
                            top = top,
                            providerInfo = providerInfo,
                            onSuccess = { widgetId ->
                                if (top) vm.setTopWidgetId(widgetId) else vm.setAndroidWidgetId(widgetId)
                                onUpdate()
                            },
                            onNeedsPermission = { widgetId, bindIntent ->
                                val homeFragment = fragment as? com.github.gezimos.inkos.ui.home.HomeFragmentCompose
                                if (homeFragment != null) {
                                    homeFragment.pendingWidgetId = widgetId
                                    homeFragment.pendingWidgetTop = top
                                    homeFragment.widgetBindLauncher.launch(bindIntent)
                                } else {
                                    com.github.gezimos.inkos.ui.home.HomeFragmentCompose.pendingWidgetPickerSignal = true
                                    try { fragment.findNavController().popBackStack(R.id.mainFragment, false) } catch (_: Exception) {}
                                }
                            },
                            onNeedsConfigure = { widgetId, configIntent ->
                                val homeFragment = fragment as? com.github.gezimos.inkos.ui.home.HomeFragmentCompose
                                if (homeFragment != null) {
                                    homeFragment.pendingWidgetId = widgetId
                                    homeFragment.pendingWidgetTop = top
                                    try {
                                        homeFragment.widgetConfigureLauncher.launch(configIntent)
                                    } catch (e: SecurityException) {
                                        android.util.Log.e("EditModeHelper", "Widget configure activity not exported", e)
                                        context.showLongToast(context.getString(R.string.toast_widget_config_unavailable))
                                    }
                                } else {
                                    com.github.gezimos.inkos.ui.home.HomeFragmentCompose.pendingWidgetPickerSignal = false
                                    try { fragment.findNavController().popBackStack(R.id.mainFragment, false) } catch (_: Exception) {}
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
        val selectedTabIndex = remember { mutableStateOf(initialTabIndex.coerceIn(0, 2)) }
        val uiState by vm.homeUiState.collectAsState()
        val appTitle = when (selectedTabIndex.value) { 0 -> stringResource(R.string.tab_style); 1 -> stringResource(R.string.tab_icons); else -> stringResource(R.string.tab_function) }
        SheetTitle(appTitle)
        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                SheetTabRow(
                    selectedIndex = selectedTabIndex.value,
                    tabs = listOf(
                        { Icon(imageVector = Icons.Rounded.TextFields, contentDescription = stringResource(R.string.tab_style), ) },
                        { Icon(imageVector = Icons.Rounded.Stars, contentDescription = stringResource(R.string.tab_icons), ) },
                        { Icon(imageVector = Icons.Rounded.Checklist, contentDescription = stringResource(R.string.tab_function), ) }
                    ),
                    onTabSelected = { selectedTabIndex.value = it }
                )
            Spacer(modifier = Modifier.height(16.dp))
            Column(modifier = Modifier.fadingScroll()) {
            AppsTab(context, fragment, prefs, selectedTabIndex.value, dialogManager, onUpdate, reopen = { if (fragment.isAdded) showAppSettings(context, fragment, prefs, initialTabIndex, onUpdate) })
            }
        }
    }
    }

    fun showHomeNotificationSettings(context: Context, fragment: Fragment, prefs: Prefs, onUpdate: () -> Unit, initialTab: Int = 0) {
        currentSheet?.dismiss()
        var lastTab = initialTab
        val dialogManager = ComposeDialogManager(context, fragment.requireActivity())
        dialogManager.onAfterDismiss = { if (fragment.isAdded) showHomeNotificationSettings(context, fragment, prefs, onUpdate, lastTab) }
        val vm = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]
        showDialog(context, prefs) {
            val selectedTab = remember { mutableStateOf(initialTab) }
            lastTab = selectedTab.value
            val uiState by vm.homeUiState.collectAsState()
            val screenScale = rememberScreenScale()
            val title = when (selectedTab.value) {
                0 -> stringResource(R.string.notification_home)
                1 -> stringResource(R.string.chat_notifications_section)
                2 -> stringResource(R.string.letters_window)
                else -> stringResource(R.string.simple_tray_hub)
            }
            SheetTitle(title)
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                SheetTabRow(
                    selectedIndex = selectedTab.value,
                    tabs = listOf(
                        { Icon(imageVector = Icons.Rounded.Home, contentDescription = stringResource(R.string.notification_home)) },
                        { Icon(imageVector = Icons.Rounded.Forum, contentDescription = stringResource(R.string.chat_notifications_section)) },
                        { Icon(imageVector = Icons.Rounded.Mail, contentDescription = stringResource(R.string.letters_window)) },
                        { Icon(imageVector = Icons.Rounded.Inbox, contentDescription = stringResource(R.string.simple_tray_hub)) }
                    ),
                    onTabSelected = { selectedTab.value = it }
                )
                Spacer(modifier = Modifier.height(8.dp.scaled(screenScale)))
                Column(modifier = Modifier.fadingScroll()) {
                    NotificationsTab(context, fragment, prefs, selectedTab.value, dialogManager, onUpdate)
                }
            }
        }
    }

    @Composable
    private fun HomeNotificationRows(context: Context, fragment: Fragment, prefs: Prefs, vm: com.github.gezimos.inkos.MainViewModel, uiState: com.github.gezimos.inkos.HomeUiState, dialogManager: ComposeDialogManager, onUpdate: () -> Unit) {

        ToggleRow(stringResource(R.string.notification_badge), uiState.showNotificationBadge, note = stringResource(R.string.desc_noti_dots), icon = Icons.Rounded.Notifications) { checked ->
            vm.setShowNotificationBadge(checked)
            onUpdate()
        }

        if (uiState.showNotificationBadge) {
            val indicators = com.github.gezimos.inkos.data.Constants.NotificationIndicator.entries
            val currentIdx = uiState.notificationIndicatorStyle.coerceIn(0, indicators.lastIndex)
            val current = indicators[currentIdx]
            SettingRow(label = stringResource(R.string.badge_indicator), value = current.symbol, note = stringResource(R.string.desc_badge_indicator), icon = Icons.Rounded.FiberManualRecord) {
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

        ToggleRow(stringResource(R.string.label_notifications), uiState.showNotificationText, note = stringResource(R.string.desc_noti_text_home), icon = Icons.AutoMirrored.Rounded.Label) { checked ->
            vm.setShowNotificationText(checked)
            onUpdate()
        }

        ToggleRow(stringResource(R.string.media_playing_badge), uiState.showMediaIndicator, note = stringResource(R.string.desc_media_indicator), icon = Icons.Rounded.MusicNote) { checked ->
            vm.setShowMediaIndicator(checked)
            onUpdate()
        }

        ToggleRow(stringResource(R.string.show_media_playing_name), uiState.showMediaName, note = stringResource(R.string.desc_media_track_name), icon = Icons.Rounded.MusicNote) { checked ->
            vm.setShowMediaName(checked)
            onUpdate()
        }

        if (uiState.bottomWidgetType != Constants.BottomWidgetType.Media.value) {
            ToggleRow(stringResource(R.string.show_audio_widget), uiState.showAudioWidget, note = stringResource(R.string.desc_audio_widget), icon = Icons.Rounded.MusicNote) { checked ->
                vm.setShowAudioWidget(checked)
                onUpdate()
            }
            if (uiState.showAudioWidget) {
                CycleRow(
                    label = stringResource(R.string.audio_widget_position),
                    options = arrayOf(stringResource(R.string.audio_widget_above_bottom), stringResource(R.string.audio_widget_under_date)),
                    currentIndex = uiState.audioWidgetPosition.coerceIn(0, 1)
                , note = stringResource(R.string.desc_audio_widget_position), icon = Icons.Rounded.VerticalAlignCenter) { nextIndex ->
                    vm.setAudioWidgetPosition(nextIndex)
                    onUpdate()
                }
                SettingRow(
                    label = stringResource(R.string.audio_widget_style),
                    value = stringResource(arrayOf(R.string.option_default, R.string.audio_widget_style_minimal, R.string.audio_widget_style_card, R.string.audio_widget_style_cover)[uiState.audioWidgetStyle.coerceIn(0, 3)])
                , note = stringResource(R.string.desc_audio_widget_style), icon = Icons.Rounded.Style) {
                    currentSheet?.dismiss()
                    dialogManager.showAudioWidgetStylePicker(vm) { onUpdate() }
                }
            }
        }
        SettingRow(
            label = stringResource(R.string.home_notifications_allowlist),
            value = if (uiState.allowedBadgeNotificationApps.isEmpty()) stringResource(R.string.option_none_widget) else "${uiState.allowedBadgeNotificationApps.size}",
            note = stringResource(R.string.desc_noti_app_filter), icon = Icons.Rounded.Checklist
        ) {
            currentSheet?.dismiss()
            showAppFilterPicker(context, fragment, vm, dialogManager, context.getString(R.string.label_notification_apps_title), vm.homeUiState.value.allowedBadgeNotificationApps) { vm.setAllowedBadgeNotificationApps(it); onUpdate() }
        }
    }

    @Composable
    private fun ChatNotificationRows(context: Context, fragment: Fragment, prefs: Prefs, vm: com.github.gezimos.inkos.MainViewModel, uiState: com.github.gezimos.inkos.HomeUiState, dialogManager: ComposeDialogManager, onUpdate: () -> Unit) {
        ToggleRow(stringResource(R.string.show_sender_name), uiState.showNotificationSenderName, note = stringResource(R.string.desc_sender_name), icon = Icons.Rounded.Person) { checked ->
            vm.setShowNotificationSenderName(checked)
            onUpdate()
        }
        ToggleRow(stringResource(R.string.show_conversation_group_name), uiState.showNotificationGroupName, note = stringResource(R.string.desc_group_name), icon = Icons.Rounded.Group) { checked ->
            vm.setShowNotificationGroupName(checked)
            onUpdate()
        }
        ToggleRow(stringResource(R.string.show_message), uiState.showNotificationMessage, note = stringResource(R.string.desc_message_preview), icon = Icons.AutoMirrored.Rounded.Message) { checked ->
            vm.setShowNotificationMessage(checked)
            onUpdate()
        }
        SettingRow(label = stringResource(R.string.badge_character_limit), value = "${uiState.homeAppCharLimit}", note = stringResource(R.string.desc_noti_char_limit), icon = Icons.AutoMirrored.Rounded.ShortText) {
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
    }

    @Composable
    private fun LettersStyleRows(context: Context, fragment: Fragment, prefs: Prefs, vm: com.github.gezimos.inkos.MainViewModel, uiState: com.github.gezimos.inkos.HomeUiState, dialogManager: ComposeDialogManager, onUpdate: () -> Unit) {
        SettingRow(label = stringResource(R.string.title_label), value = uiState.lettersTitle, note = stringResource(R.string.desc_letters_title_text), icon = Icons.Rounded.Title) {
            currentSheet?.dismiss()
            dialogManager.showInputDialog(context, context.getString(R.string.title_label), uiState.lettersTitle) { text ->
                vm.setLettersTitle(text.replace("\n", ""))
                onUpdate()
            }
        }
        CycleRow(
            label = stringResource(R.string.tab_alignment),
            options = arrayOf(stringResource(R.string.left), stringResource(R.string.right)),
            currentIndex = if (uiState.lettersAlignment == 2) 1 else 0,
            showAlignment = true,
            note = stringResource(R.string.desc_letters_alignment),
            icon = Icons.AutoMirrored.Rounded.FormatAlignLeft,
            alignments = intArrayOf(0, 2)
        ) { next ->
            vm.setLettersAlignment(if (next == 1) 2 else 0)
            onUpdate()
        }
        SettingRow(label = stringResource(R.string.title_font), value = TypographyEditor.summary(context, prefs, vm, TypeElement.LettersTitle), note = TypographyEditor.fontNote(context, prefs, TypeElement.LettersTitle), icon = Icons.Rounded.Title) {
            openTypography(context, dialogManager, vm, prefs, TypeElement.LettersTitle, onUpdate)
        }
        SettingRow(label = stringResource(R.string.body_font), value = TypographyEditor.summary(context, prefs, vm, TypeElement.LettersBody), note = TypographyEditor.fontNote(context, prefs, TypeElement.LettersBody), icon = Icons.Rounded.FontDownload) {
            openTypography(context, dialogManager, vm, prefs, TypeElement.LettersBody, onUpdate)
        }
        PageWallpaperRow(context, dialogManager, vm, Constants.Page.Letters)
    }

    @Composable
    private fun LettersFunctionRows(context: Context, fragment: Fragment, prefs: Prefs, vm: com.github.gezimos.inkos.MainViewModel, uiState: com.github.gezimos.inkos.HomeUiState, dialogManager: ComposeDialogManager, onUpdate: () -> Unit) {
        ToggleRow(
            stringResource(R.string.clear_conversation_on_app_open_2),
            uiState.clearConversationOnAppOpen
        , note = stringResource(R.string.desc_clear_on_open), icon = Icons.Rounded.ClearAll) { checked ->
            vm.setClearConversationOnAppOpen(checked)
            onUpdate()
        }
        SettingRow(
            label = context.getString(R.string.letters_allowlist),
            value = if (uiState.allowedNotificationApps.isEmpty()) stringResource(R.string.option_none_widget) else "${uiState.allowedNotificationApps.size}",
        note = stringResource(R.string.desc_letters_filter), icon = Icons.Rounded.Checklist) {
            currentSheet?.dismiss()
            showAppFilterPicker(context, fragment, vm, dialogManager, context.getString(R.string.letters_allowlist), vm.homeUiState.value.allowedNotificationApps) { vm.setAllowedNotificationApps(it); onUpdate() }
        }
    }

    @Composable
    private fun SimpleTrayRows(context: Context, fragment: Fragment, prefs: Prefs, vm: com.github.gezimos.inkos.MainViewModel, uiState: com.github.gezimos.inkos.HomeUiState, dialogManager: ComposeDialogManager, onUpdate: () -> Unit) {
        PageWallpaperRow(context, dialogManager, vm, Constants.Page.SimpleTray)
        SettingRow(
            label = context.getString(R.string.notifications_per_page),
            value = uiState.notificationsPerPage.toString(),
        note = stringResource(R.string.desc_noti_per_page), icon = Icons.Rounded.FormatListNumbered) {
            val next = (uiState.notificationsPerPage % 5) + 1
            vm.setNotificationsPerPage(next)
            onUpdate()
        }
        ToggleRow(stringResource(R.string.show_brightness_slider), uiState.showBrightnessSlider, note = stringResource(R.string.desc_brightness_slider), icon = Icons.Rounded.BrightnessMedium) { checked ->
            vm.setShowBrightnessSlider(checked)
            onUpdate()
        }
        ToggleRow(stringResource(R.string.enable_bottom_navigation), uiState.enableBottomNav, note = stringResource(R.string.desc_bottom_nav), icon = Icons.Rounded.CallToAction) { checked ->
            vm.setEnableBottomNav(checked)
            onUpdate()
        }
        SettingRow(
            label = stringResource(R.string.simple_tray_allowlist),
            value = if (uiState.allowedSimpleTrayApps.isEmpty()) stringResource(R.string.option_none_widget) else "${uiState.allowedSimpleTrayApps.size}",
        note = stringResource(R.string.desc_simple_tray_filter), icon = Icons.Rounded.Checklist) {
            currentSheet?.dismiss()
            showAppFilterPicker(context, fragment, vm, dialogManager, context.getString(R.string.simple_tray_apps), vm.homeUiState.value.allowedSimpleTrayApps) { vm.setAllowedSimpleTrayApps(it); onUpdate() }
        }
    }

    fun showFunctionsSheet(context: Context, fragment: Fragment, prefs: Prefs, onUpdate: () -> Unit) {
        currentSheet?.dismiss()
        showDialog(context, prefs) {
            SheetTitle(stringResource(R.string.edit_functions))
            Column(modifier = Modifier.fadingScroll()) {
                SettingRow(label = stringResource(R.string.tab_gestures), value = "", note = stringResource(R.string.desc_gestures_settings), icon = Icons.Rounded.SwipeVertical) {
                    showGesturesSettings(context, fragment, prefs, onUpdate)
                }
                SettingRow(label = stringResource(R.string.cd_notifications), value = "", note = stringResource(R.string.desc_notifications_settings), icon = Icons.Rounded.Notifications) {
                    showHomeNotificationSettings(context, fragment, prefs, onUpdate)
                }
                SettingRow(label = stringResource(R.string.advanced_settings_title), value = "", note = stringResource(R.string.desc_advanced_settings), icon = Icons.Rounded.Settings) {
                    currentSheet?.dismiss()
                    openSettings(fragment, "Advanced")
                }
                SettingRow(label = stringResource(R.string.extra_features), value = "", note = stringResource(R.string.desc_extras_settings), icon = Icons.Rounded.OfflineBolt) {
                    currentSheet?.dismiss()
                    openSettings(fragment, "Extras")
                }
            }
        }
    }

    fun showHomeAppsAndPagesOnly(context: Context, fragment: Fragment, prefs: Prefs, onUpdate: () -> Unit) {
        currentSheet?.dismiss()
        pendingOutline = EditOutline.Apps
        val vm = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]
        showDialog(context, prefs) {
            SheetTitle(stringResource(R.string.nr_apps_pages))
            AppsPagesContent(context, vm, onUpdate)
        }
    }

    @Composable
    private fun AppsPagesContent(context: Context, vm: com.github.gezimos.inkos.MainViewModel, onUpdate: () -> Unit) {
        val ui by vm.homeUiState.collectAsState()
        val d = remember { Prefs.defaults(context) }
        remember(ui.homeAppsNum) { try { Constants.updateMaxHomePages(context) } catch (_: Exception) {} }
        SheetSlider(stringResource(R.string.apps_on_home_screen), ui.homeAppsNum, Constants.MIN_HOME_APPS, Constants.MAX_HOME_APPS, d.homeAppsNum) {
            vm.setHomeAppsNum(it)
            try { Constants.updateMaxHomePages(context) } catch (_: Exception) {}
            if (vm.homeUiState.value.homePagesNum > Constants.MAX_HOME_PAGES) vm.setHomePagesNum(Constants.MAX_HOME_PAGES)
            onUpdate()
        }
        val auto = stringResource(R.string.pages_auto)
        SheetSlider(stringResource(R.string.pages_on_home_screen), ui.homePagesNum, 0, Constants.MAX_HOME_PAGES, d.homePagesNum, format = { if (it == 0) auto else it.toString() }) {
            vm.setHomePagesNum(it)
            onUpdate()
        }
        ToggleRow(stringResource(R.string.home_apps_columns), ui.homeAppsColumns == 2, note = stringResource(R.string.desc_home_apps_columns), icon = Icons.Rounded.ViewColumn) { checked ->
            vm.setHomeAppsColumns(if (checked) 2 else 1)
            onUpdate()
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
    fun showAppDrawerSettings(
        context: Context,
        fragment: Fragment,
        prefs: Prefs,
        onUpdate: () -> Unit,
        folderPickerLauncher: androidx.activity.result.ActivityResultLauncher<android.net.Uri?>? = null,
        contactsPermissionLauncher: androidx.activity.result.ActivityResultLauncher<String>? = null,
        audioPermissionLauncher: androidx.activity.result.ActivityResultLauncher<String>? = null,
        initialTab: Int = 0
    ) {
        currentSheet?.dismiss()
        var lastTab = initialTab
        val dialogManager = ComposeDialogManager(context, fragment.requireActivity())
        dialogManager.onAfterDismiss = { if (fragment.isAdded) showAppDrawerSettings(context, fragment, prefs, onUpdate, folderPickerLauncher, contactsPermissionLauncher, audioPermissionLauncher, lastTab) }
        val vm = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]
        showDialog(context, prefs) {
            val selectedTabIndex = remember { mutableStateOf(initialTab) }
            lastTab = selectedTabIndex.value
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
                Column(modifier = Modifier.fadingScroll()) {
                DrawerTab(context, fragment, prefs, selectedTabIndex.value, dialogManager, onUpdate, folderPickerLauncher, contactsPermissionLauncher, audioPermissionLauncher, reopen = { if (fragment.isAdded) showAppDrawerSettings(context, fragment, prefs, onUpdate, folderPickerLauncher, contactsPermissionLauncher, audioPermissionLauncher, lastTab) })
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
                Column(modifier = Modifier.fadingScroll()) {
                when (selectedTabIndex.value) {
                    0 -> {
                        // Style tab: notification screen typography
                        LettersStyleRows(context, fragment, prefs, vm, uiState, dialogManager, onUpdate)
                    }
                    1 -> {
                        // Function tab: toggles + links to full settings
                        LettersFunctionRows(context, fragment, prefs, vm, uiState, dialogManager, onUpdate)
                        SettingRow(label = stringResource(R.string.all_notification_settings), value = "", note = stringResource(R.string.desc_notifications_settings), icon = Icons.Rounded.Notifications) {
                            currentSheet?.dismiss()
                            try {
                                openSettings(fragment, "Notifications")
                            } catch (_: Exception) {}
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
            Column(modifier = Modifier.fadingScroll(), verticalArrangement = Arrangement.spacedBy(0.dp)) {
                Title(text = stringResource(R.string.shortcut_simple_tray_short))
                SimpleTrayRows(context, fragment, prefs, vm, uiState, dialogManager, onUpdate)
                SettingRow(label = stringResource(R.string.all_notification_settings_2), value = "", note = stringResource(R.string.desc_notifications_settings), icon = Icons.Rounded.Notifications) {
                    currentSheet?.dismiss()
                    try {
                        openSettings(fragment, "Notifications")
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
            Column(modifier = Modifier.fadingScroll(), verticalArrangement = Arrangement.spacedBy(0.dp)) {
                Title(text = stringResource(R.string.shortcut_hub_short))
                PageWallpaperRow(context, dialogManager, vm, Constants.Page.Hub)
                SettingRow(
                    label = stringResource(R.string.hub_allowlist),
                    value = if (uiState.allowedSimpleTrayApps.isEmpty()) stringResource(R.string.option_none_widget) else "${uiState.allowedSimpleTrayApps.size}",
                note = stringResource(R.string.desc_hub_filter), icon = Icons.Rounded.Checklist) {
                    currentSheet?.dismiss()
                    showAppFilterPicker(context, fragment, vm, dialogManager, context.getString(R.string.hub_apps), vm.homeUiState.value.allowedSimpleTrayApps) { vm.setAllowedSimpleTrayApps(it); onUpdate() }
                }
                SettingRow(label = stringResource(R.string.all_notification_settings_2), value = "", note = stringResource(R.string.desc_notifications_settings), icon = Icons.Rounded.Notifications) {
                    currentSheet?.dismiss()
                    try {
                        openSettings(fragment, "Notifications")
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
            Column(modifier = Modifier.fadingScroll(), verticalArrangement = Arrangement.spacedBy(0.dp)) {
                Title(text = stringResource(R.string.wallpaper_visibility))
                var universal by remember { mutableStateOf(prefs.universalOpacityEnabled) }
                ToggleRow(stringResource(R.string.universal_visibility), universal, note = stringResource(R.string.desc_universal_visibility), icon = Icons.Rounded.Visibility) { checked ->
                    vm.setUniversalOpacityEnabled(checked)
                    universal = checked
                }
                val homeLabel = if (universal) stringResource(R.string.all_pages) else stringResource(R.string.settings_home_title)
                val homeVisibility = 100 - (uiState.backgroundOpacity.coerceIn(0, 255) * 100 / 255)
                SettingRow(label = homeLabel, value = "$homeVisibility%", icon = Icons.Rounded.Tune) {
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
                ToggleRow(stringResource(R.string.text_shadow), textShadow, note = stringResource(R.string.desc_text_shadow), icon = Icons.Rounded.BlurOn) { checked ->
                    prefs.textShadowEnabled = checked
                    textShadow = checked
                }
            }
        }
    }

    fun showLockSettings(context: Context, fragment: Fragment, prefs: Prefs, showSettingsLock: Boolean) {
        currentSheet?.dismiss()
        val vm = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]
        showDialog(context, prefs) {
            val uiState by vm.homeUiState.collectAsState()
            Column(
                modifier = Modifier
                    .heightIn(max = 520.dp)
                    .fadingScroll(),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                SheetTitle(stringResource(R.string.locks_title))
                ToggleRow(stringResource(R.string.lock_home_apps), uiState.homeLocked, note = stringResource(R.string.desc_lock_home_apps), icon = Icons.Rounded.Lock) { checked ->
                    vm.setHomeLocked(checked)
                    if (!checked) vm.setLongPressAppInfoEnabled(false)
                }
                ToggleRow(stringResource(R.string.longpress_app_info), uiState.longPressAppInfoEnabled, enabled = uiState.homeLocked, note = stringResource(R.string.desc_longpress_app_info), icon = Icons.Rounded.Info) { checked ->
                    vm.setLongPressAppInfoEnabled(checked)
                }
                if (showSettingsLock) {
                    ToggleRow(stringResource(R.string.lock_settings), uiState.settingsLocked, note = stringResource(R.string.desc_lock_settings), icon = Icons.Rounded.AdminPanelSettings) { checked ->
                        vm.setSettingsLocked(checked)
                    }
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
                    .fadingScroll(),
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
                ScreenTimeRows(context, fragment, prefs, vm, homeUiState, dialogManager)
            }
        }
    }

    fun showRecentsSettings(context: Context, fragment: Fragment, prefs: Prefs, initialTab: Int = 0, onUpdate: () -> Unit) {
        currentSheet?.dismiss()
        var lastTab = initialTab.coerceIn(0, 2)
        val dialogManager = ComposeDialogManager(context, fragment.requireActivity())
        dialogManager.onAfterDismiss = { if (fragment.isAdded) showRecentsSettings(context, fragment, prefs, lastTab, onUpdate) }
        val vm = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]
        showDialog(context, prefs) {
            val uiState by vm.appsDrawerUiState.collectAsState()
            val homeUiState by vm.homeUiState.collectAsState()
            val tab = remember { mutableStateOf(lastTab) }
            lastTab = tab.value
            val screenScale = rememberScreenScale()
            SheetTitle(stringResource(when (tab.value) { 1 -> R.string.option_most_used; 2 -> R.string.screen_time; else -> R.string.shortcut_recents_short }))
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                SheetTabRow(
                    selectedIndex = tab.value,
                    tabs = listOf(
                        { SheetTabLabel(Icons.Rounded.History, stringResource(R.string.shortcut_recents_short)) },
                        { SheetTabLabel(Icons.Rounded.BarChart, stringResource(R.string.tab_usage)) },
                        { SheetTabLabel(Icons.Rounded.HourglassBottom, stringResource(R.string.tab_sot)) }
                    ),
                    onTabSelected = { tab.value = it }
                )
                Spacer(modifier = Modifier.height(8.dp.scaled(screenScale)))
                Column(
                    modifier = Modifier
                        .heightIn(max = 520.dp)
                        .fadingScroll(),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    when (tab.value) {
                        0 -> {
                            PageWallpaperRow(context, dialogManager, vm, Constants.Page.Recents)
                            val viewOptions = arrayOf(stringResource(R.string.shortcut_recents_short), stringResource(R.string.option_most_used))
                            CycleRow(stringResource(R.string.default_view), viewOptions, uiState.recentsDefaultView.coerceIn(0, 1), note = stringResource(R.string.desc_default_view), icon = Icons.Rounded.Visibility) { next ->
                                vm.setRecentsDefaultView(next)
                                onUpdate()
                            }
                            val filterOptions = arrayOf(stringResource(R.string.option_today), stringResource(R.string.option_this_week), stringResource(R.string.option_this_month), stringResource(R.string.option_all_time))
                            CycleRow(stringResource(R.string.usage_period), filterOptions, uiState.recentsUsageFilter, note = stringResource(R.string.desc_usage_period), icon = Icons.Rounded.DateRange) { next ->
                                vm.setRecentsUsageFilter(next)
                                onUpdate()
                            }
                            UsagePermissionRow(context)
                        }
                        1 -> {
                            val defaultViewOptions = arrayOf(stringResource(R.string.shortcut_recents_short), stringResource(R.string.option_most_used))
                            CycleRow(stringResource(R.string.default_view), defaultViewOptions, uiState.recentsDefaultView.coerceIn(0, 1), note = stringResource(R.string.desc_default_view), icon = Icons.Rounded.Visibility) { next ->
                                vm.setRecentsDefaultView(next)
                                onUpdate()
                            }
                            val unitOptions = arrayOf(stringResource(R.string.option_time), stringResource(R.string.option_money), stringResource(R.string.option_coffee))
                            CycleRow(stringResource(R.string.most_used_unit), unitOptions, uiState.recentsUsageUnit, note = stringResource(R.string.desc_most_used_unit), icon = Icons.Rounded.Straighten) { next ->
                                vm.setRecentsUsageUnit(next)
                                onUpdate()
                            }
                            if (uiState.recentsUsageUnit == 1) {
                                SettingRow(stringResource(R.string.currency_symbol), uiState.recentsUnitCurrencyChar, note = stringResource(R.string.desc_currency_symbol), icon = Icons.Rounded.AttachMoney) {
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
                                SettingRow(stringResource(R.string.hourly_rate), uiState.recentsUnitCost.toString(), note = stringResource(R.string.desc_hourly_rate), icon = Icons.Rounded.Paid) {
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
                            } else if (uiState.recentsUsageUnit == 2) {
                                SettingRow(stringResource(R.string.unit_emoji), uiState.recentsUnitEmojiChar, note = stringResource(R.string.desc_unit_emoji), icon = Icons.Rounded.EmojiEmotions) {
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
                                SettingRow(stringResource(R.string.coffee_price), uiState.recentsUnitCoffeePrice.toString(), note = stringResource(R.string.desc_coffee_price), icon = Icons.Rounded.Coffee) {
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
                                SettingRow(stringResource(R.string.hourly_rate), uiState.recentsUnitCost.toString(), note = stringResource(R.string.desc_hourly_rate), icon = Icons.Rounded.Paid) {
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
                        }
                        else -> ScreenTimeRows(context, fragment, prefs, vm, homeUiState, dialogManager)
                    }
                }
            }
        }
    }

    @Composable
    private fun ScreenTimeRows(
        context: Context,
        fragment: Fragment,
        prefs: Prefs,
        vm: com.github.gezimos.inkos.MainViewModel,
        homeUiState: com.github.gezimos.inkos.HomeUiState,
        dialogManager: ComposeDialogManager
    ) {
        UsagePermissionRow(context)
        ScreenTimeToggles(context, dialogManager, vm, homeUiState)
        val formatOptions = arrayOf(
            stringResource(R.string.option_time_hours_minutes),
            stringResource(R.string.option_time_hours),
            stringResource(R.string.option_time_minutes)
        )
        val formatIndex = homeUiState.screenTimeFormat.coerceIn(0, formatOptions.size - 1)
        SettingRow(stringResource(R.string.screen_time_format), formatOptions[formatIndex], note = stringResource(R.string.desc_screen_time_format), icon = Icons.Rounded.Timelapse) {
            currentSheet?.dismiss()
            dialogManager.showSingleChoiceDialog(
                context = context,
                options = formatOptions,
                titleResId = R.string.screen_time_format,
                selectedIndex = formatIndex,
                onItemSelected = { label -> vm.setScreenTimeFormat(formatOptions.indexOf(label).coerceAtLeast(0)) }
            )
        }
        if (homeUiState.screenTimeSplit > 0) {
            SettingRow(stringResource(R.string.online_apps), prefs.screenTimeOnlineApps.size.toString(), note = stringResource(R.string.desc_online_apps), icon = Icons.Rounded.Wifi) {
                currentSheet?.dismiss()
                fragment.findNavController().navigate(
                    R.id.appsFragment,
                    androidx.core.os.bundleOf("flag" to Constants.AppDrawerFlag.EditOnlineApps.toString())
                )
            }
        }
    }

    fun showWidgetsSettings(context: Context, fragment: com.github.gezimos.inkos.ui.widgets.WidgetFragment, prefs: Prefs) {
        currentSheet?.dismiss()
        val dialogManager = ComposeDialogManager(context, fragment.requireActivity())
        dialogManager.onAfterDismiss = { if (fragment.isAdded) showWidgetsSettings(context, fragment, prefs) }
        val vm = androidx.lifecycle.ViewModelProvider(fragment.requireActivity())[com.github.gezimos.inkos.MainViewModel::class.java]
        showDialog(context, prefs) {
            val widgets by fragment.pageWidgets.collectAsState()
            val editMode by isEditModeFlow.collectAsState()
            Column(modifier = Modifier.fadingScroll(), verticalArrangement = Arrangement.spacedBy(0.dp)) {
                TitleWithAction(
                    text = stringResource(R.string.shortcut_widgets_short),
                    icon = androidx.compose.material.icons.Icons.Rounded.Add,
                    actionDescription = stringResource(R.string.add_widget)
                ) {
                    showPageWidgetPicker(context, fragment, prefs) { fragment.addWidget(it) }
                }
                if (widgets.isNotEmpty()) {
                    ToggleRow(stringResource(R.string.edit_mode), editMode, note = stringResource(R.string.desc_widgets_edit_mode), icon = Icons.Rounded.Edit) { checked ->
                        if (checked != isEditMode()) toggleEditMode()
                        if (checked) currentSheet?.dismiss()
                    }
                }
                PageWallpaperRow(context, dialogManager, vm, Constants.Page.Widgets)
                WidgetColorsRow(context, page = true)
                if (widgets.isNotEmpty()) SheetDivider()
                widgets.forEach { widget ->
                    SettingRow(fragment.widgetLabel(widget.id), "${widget.height}dp", icon = Icons.Rounded.Tune) {
                        showPageWidgetSettings(context, fragment, prefs, widget.id)
                    }
                }
            }
        }
    }

    fun showPageWidgetSettings(context: Context, fragment: com.github.gezimos.inkos.ui.widgets.WidgetFragment, prefs: Prefs, widgetId: Int) {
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
                SettingRow(stringResource(R.string.replace_widget), "", note = stringResource(R.string.desc_replace_widget), icon = Icons.Rounded.SwapHoriz) {
                    showPageWidgetPicker(context, fragment, prefs) { fragment.replaceWidget(widgetId, it) }
                }
                SettingRow(stringResource(R.string.android_widget_height), "${widget.height}dp", note = stringResource(R.string.desc_widget_height), icon = Icons.Rounded.Height) {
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
                    SettingRow(stringResource(R.string.move_widget_up), "", note = stringResource(R.string.desc_move_widget), icon = Icons.Rounded.ArrowUpward) { fragment.moveWidget(widgetId, -1) }
                }
                if (index < widgets.lastIndex) {
                    SettingRow(stringResource(R.string.move_widget_down), "", note = stringResource(R.string.desc_move_widget), icon = Icons.Rounded.ArrowDownward) { fragment.moveWidget(widgetId, 1) }
                }
                SettingRow(stringResource(R.string.remove_android_widget), "", note = stringResource(R.string.desc_remove_widget), icon = Icons.Rounded.Delete) {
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
        val visibility = 100 - (com.github.gezimos.inkos.ui.common.rememberPageOpacity(page) * 100 / 255)
        SettingRow(label = label, value = "$visibility%", enabled = enabled, note = stringResource(R.string.desc_wallpaper_opacity), icon = Icons.Rounded.Opacity) {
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
    private fun ScreenTimeToggles(context: Context, dialogManager: ComposeDialogManager, vm: com.github.gezimos.inkos.MainViewModel, uiState: com.github.gezimos.inkos.HomeUiState) {
        val splitOptions = arrayOf(
            stringResource(R.string.option_split_total),
            stringResource(R.string.option_split_online),
            stringResource(R.string.option_split_all)
        )
        val splitIndex = uiState.screenTimeSplit.coerceIn(0, splitOptions.size - 1)
        SettingRow(stringResource(R.string.screen_time_split), "", note = splitOptions[splitIndex], icon = Icons.Rounded.DonutLarge) {
            currentSheet?.dismiss()
            dialogManager.showSingleChoiceDialog(
                context = context,
                options = splitOptions,
                titleResId = R.string.screen_time_split,
                selectedIndex = splitIndex,
                onItemSelected = { label -> vm.setScreenTimeSplit(splitOptions.indexOf(label).coerceAtLeast(0)) }
            )
        }
        if (ScreenTimeHelper.unlocksSupported) {
            ToggleRow(stringResource(R.string.screen_time_show_unlocks), uiState.showUnlockCount, note = stringResource(R.string.desc_screen_time_unlocks), icon = Icons.Rounded.LockOpen) { checked ->
                vm.setShowUnlockCount(checked)
            }
        }
    }

    @Composable
    private fun UsagePermissionRow(context: Context) {
        val granted = ScreenTimeHelper.hasUsageAccess(context)
        SettingRow(
            label = stringResource(R.string.usage_permission),
            value = stringResource(if (granted) R.string.enabled else R.string.disabled),
            trailingIcon = if (granted) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel
        , note = stringResource(R.string.desc_usage_permission), icon = Icons.Rounded.Security) {
            currentSheet?.dismiss()
            try {
                context.startActivity(android.content.Intent(android.provider.Settings.ACTION_USAGE_ACCESS_SETTINGS))
            } catch (_: Exception) {}
        }
    }

    @Composable
    private fun ColorSettingRow(label: String, color1: Color, color2: Color, note: String? = null, icon: androidx.compose.ui.graphics.vector.ImageVector? = null, onClick: () -> Unit) {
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
            com.github.gezimos.inkos.ui.dialogs.LeadingIcon(icon, SettingsComposable.highlightContentColor(isHighlighted, prefTextColor, prefBackgroundColor))
            com.github.gezimos.inkos.ui.dialogs.RowLabel(label, note, SettingsComposable.highlightContentColor(isHighlighted, prefTextColor, prefBackgroundColor), Modifier.weight(1f))
            Row(modifier = Modifier.padding(end = 7.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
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
    private fun WidgetColorsRow(context: Context, page: Boolean) {
        val options = arrayOf(
            stringResource(R.string.widget_colors_original),
            stringResource(R.string.widget_colors_theme),
            stringResource(R.string.widget_colors_grayscale),
            stringResource(R.string.widget_colors_high_contrast),
            stringResource(R.string.widget_colors_inverted)
        )
        val helper = remember { AppWidgetHelper.getInstance(context) }
        CycleRow(stringResource(R.string.widget_colors), options, helper.colorMode(page), note = stringResource(R.string.desc_widget_colors), icon = Icons.Rounded.ColorLens) { next ->
            helper.setColorMode(page, next)
        }
        val borders by helper.bordersFlow(page).collectAsState()
        ToggleRow(stringResource(R.string.widget_borders), borders, note = stringResource(R.string.desc_widget_borders), icon = Icons.Rounded.BorderOuter) { helper.setShowBorders(page, it) }
    }

    private fun openSettings(fragment: Fragment, route: String) {
        val settings = fragment as? com.github.gezimos.inkos.ui.settings.SettingsFragment
        if (settings != null) {
            currentSheet?.dismiss()
            settings.openRoute(route)
        } else {
            fragment.findNavController().navigate(R.id.settingsFragment, bundleOf("initialRoute" to route))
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
