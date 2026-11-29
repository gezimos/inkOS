package com.github.gezimos.inkos.ui.home

import android.app.Notification
import com.github.gezimos.common.openCameraApp
import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.os.Vibrator
import android.provider.Settings
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.github.gezimos.inkos.ui.common.TooltipBubble
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.stringResource
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.github.gezimos.common.showShortToast
import com.github.gezimos.inkos.MainViewModel
import com.github.gezimos.inkos.R
import com.github.gezimos.inkos.data.Constants
import com.github.gezimos.inkos.data.Constants.Action
import com.github.gezimos.inkos.data.Constants.AppDrawerFlag
import com.github.gezimos.inkos.data.HomeAppUiState
import com.github.gezimos.inkos.data.Prefs
import com.github.gezimos.inkos.helper.widget.AudioWidgetHelper
import com.github.gezimos.inkos.helper.widget.AppWidgetHelper
import com.github.gezimos.inkos.helper.ui.EditModeHelper
import com.github.gezimos.inkos.helper.input.KeyMapperHelper
import com.github.gezimos.inkos.helper.system.openAppInfo
import com.github.gezimos.inkos.helper.system.BatteryReceiver
import com.github.gezimos.inkos.helper.apps.BiometricHelper
import com.github.gezimos.inkos.helper.system.VibrationHelper
import com.github.gezimos.inkos.services.NotificationManager
import com.github.gezimos.inkos.style.SettingsTheme
import com.github.gezimos.common.launchCalendar
import com.github.gezimos.common.launchCalendarEvent
import com.github.gezimos.inkos.ui.common.GestureHelper
import com.github.gezimos.inkos.ui.home.HomeMediaAction
import com.github.gezimos.inkos.ui.home.HomeUI
import com.github.gezimos.inkos.ui.home.HomeUiCallbacks
import com.github.gezimos.inkos.ui.common.NavHelper
import com.github.gezimos.inkos.ui.common.gestureHelper
import com.github.gezimos.inkos.ui.dialogs.ComposeDialogManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlin.math.abs

class HomeFragmentCompose : Fragment() {

    companion object {
        @JvmStatic
        var isHomeVisible: Boolean = false

        @JvmStatic
        var goToFirstPageSignal: Boolean = false

        @JvmStatic
        var pendingWidgetPickerSignal: Boolean = false
        var pendingTopWidgetPickerSignal: Boolean = false

        @JvmStatic
        fun sendGoToFirstPageSignal() {
            goToFirstPageSignal = true
        }
    }

    private lateinit var prefs: Prefs
    private lateinit var viewModel: MainViewModel
    private lateinit var batteryReceiver: BatteryReceiver
    private val weatherUpdater: HomeWeatherUpdater by lazy {
        HomeWeatherUpdater(requireContext().applicationContext, prefs) { text, icon -> viewModel.updateWeather(text, icon) }
    }
    private val timeTickReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            try { viewModel.refreshClock() } catch (_: Exception) {}
        }
    }
    
    private val notificationManager: NotificationManager by lazy {
        NotificationManager.getInstance(requireContext())
    }
    private val audioWidgetHelper: AudioWidgetHelper by lazy {
        AudioWidgetHelper.getInstance(requireContext())
    }
    private fun isAudioPlaying(): Boolean = try {
        audioWidgetHelper.getCurrentMediaPlayer()?.isPlaying == true
    } catch (_: Exception) { false }
    private val appWidgetHelper: AppWidgetHelper by lazy {
        AppWidgetHelper.getInstance(requireContext())
    }
    private val biometricHelper: BiometricHelper by lazy { BiometricHelper(this) }
    private val dialogManager: ComposeDialogManager by lazy {
        ComposeDialogManager(requireContext(), requireActivity())
    }
    private var vibrator: Vibrator? = null

    // D-pad on a widget that owns left/right (shortcuts, media, events): Activity passes left/right to NavHelper
    @Volatile
    private var dpadZoneConsumesLeftRight: Boolean = false

    // Widget picker launcher
    var pendingWidgetId: Int = -1
    var pendingWidgetTop: Boolean = false
    private lateinit var widgetPickerLauncher: ActivityResultLauncher<Intent>
    private lateinit var calendarPermissionLauncher: ActivityResultLauncher<String>
    lateinit var widgetConfigureLauncher: ActivityResultLauncher<Intent>
    lateinit var widgetBindLauncher: ActivityResultLauncher<Intent>

    // Font picker launcher for edit mode
    private var onCustomFontSelected: ((android.graphics.Typeface, String) -> Unit)? = null
    private lateinit var fontPickerLauncher: ActivityResultLauncher<Array<String>>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel = ViewModelProvider(requireActivity())[MainViewModel::class.java]
        prefs = viewModel.getPrefs()
        vibrator = try {
            requireContext().getSystemService(Vibrator::class.java)
        } catch (_: Exception) {
            null
        }

        // Register widget picker result handler
        widgetPickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == android.app.Activity.RESULT_OK) {
                val widgetId = result.data?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, -1) ?: -1
                if (widgetId != -1) {
                    // Check if widget needs configuration
                    val configIntent = appWidgetHelper.getConfigureIntent(widgetId)
                    if (configIntent != null) {
                        pendingWidgetId = widgetId
                        try {
                            widgetConfigureLauncher.launch(configIntent)
                        } catch (_: Exception) {
                            appWidgetHelper.deallocateWidgetId(widgetId)
                            pendingWidgetId = -1
                            requireContext().showShortToast(requireContext().getString(R.string.toast_widget_config_unavailable))
                        }
                    } else {
                        appWidgetHelper.onWidgetPicked(widgetId)
                        viewModel.setAndroidWidgetId(widgetId)
                    }
                }
            } else {
                if (pendingWidgetId != -1) {
                    appWidgetHelper.deallocateWidgetId(pendingWidgetId)
                    pendingWidgetId = -1
                }
            }
        }

        // Register widget configure result handler
        widgetConfigureLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == android.app.Activity.RESULT_OK && pendingWidgetId != -1) {
                commitPendingWidget(pendingWidgetId)
            } else if (pendingWidgetId != -1) {
                appWidgetHelper.deallocateWidgetId(pendingWidgetId)
            }
            pendingWidgetId = -1
        }

        // Register calendar permission for Events widget
        calendarPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            viewModel.refreshEvents(requireContext())
            viewModel.refreshHomeAppsUiState(requireContext())
        }

        // Register font picker for edit mode
        fontPickerLauncher = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: android.net.Uri? ->
            if (uri != null) {
                val fontFile = copyFontToInternalStorage(uri)
                if (fontFile != null) {
                    try {
                        val typeface = android.graphics.Typeface.createFromFile(fontFile)
                        typeface.style // validate
                        onCustomFontSelected?.invoke(typeface, fontFile.absolutePath)
                    } catch (e: Exception) {
                        e.printStackTrace()
                        dialogManager.showErrorDialog(requireContext(), title = requireContext().getString(R.string.error_invalid_font_title), message = requireContext().getString(R.string.error_invalid_font_message))
                    }
                } else {
                    dialogManager.showErrorDialog(requireContext(), title = requireContext().getString(R.string.error_file_copy_title), message = requireContext().getString(R.string.error_file_copy_message))
                }
            }
        }
        EditModeHelper.initFontPicker { callback ->
            onCustomFontSelected = callback
            fontPickerLauncher.launch(arrayOf(
                "font/ttf", "font/otf", "application/x-font-ttf",
                "application/x-font-opentype", "application/octet-stream"
            ))
        }

        // Register widget bind permission result handler
        widgetBindLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == android.app.Activity.RESULT_OK && pendingWidgetId != -1) {
                // Binding granted — check if configure is needed
                val configIntent = appWidgetHelper.getConfigureIntent(pendingWidgetId)
                if (configIntent != null) {
                    try {
                        widgetConfigureLauncher.launch(configIntent)
                    } catch (_: Exception) {
                        appWidgetHelper.deallocateWidgetId(pendingWidgetId)
                        pendingWidgetId = -1
                        requireContext().showShortToast(requireContext().getString(R.string.toast_widget_config_unavailable))
                    }
                } else {
                    commitPendingWidget(pendingWidgetId)
                    pendingWidgetId = -1
                }
            } else if (pendingWidgetId != -1) {
                appWidgetHelper.deallocateWidgetId(pendingWidgetId)
                pendingWidgetId = -1
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                LocalContext.current

                val fullRenderState by viewModel.homeRenderState.collectAsState()
                
                val isDark = remember(fullRenderState.backgroundColor) {
                    val color = fullRenderState.backgroundColor
                    val r = android.graphics.Color.red(color) / 255f
                    val g = android.graphics.Color.green(color) / 255f
                    val b = android.graphics.Color.blue(color) / 255f
                    val luminance = 0.299f * r + 0.587f * g + 0.114f * b
                    luminance < 0.5f
                }

                SettingsTheme(isDark = isDark) {
                    val homeAppsBoundsState = remember { mutableStateOf<androidx.compose.ui.geometry.Rect?>(null) }
                    val gestureOrigin = remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
                    LocalDensity.current

                    val chunks = remember(fullRenderState.homeApps, fullRenderState.appsPerPage) {
                        fullRenderState.homeApps.chunked(fullRenderState.appsPerPage)
                    }
                    val appsOnPage = remember(chunks, fullRenderState.currentPage) {
                        chunks.getOrNull(fullRenderState.currentPage) ?: emptyList()
                    }
                    val selectedIndex = remember { mutableStateOf(0) }
                    val dpadMode = remember { mutableStateOf(false) }
                    val dpadActivatedAppId = remember { mutableStateOf<Int?>(null) }
                    val keyPressTracker = remember { com.github.gezimos.inkos.ui.common.KeyPressTracker() }
                    val focusRequester = remember { FocusRequester() }
                    
                    // Multi-zone focus navigation state
                    val focusZone = remember { mutableStateOf(com.github.gezimos.inkos.ui.common.FocusZone.APPS) }
                    val selectedMediaButton = remember { mutableStateOf(0) }
                    val selectedShortcutButton = remember { mutableStateOf(0) } // 0 = left, 1 = right
                    val selectedDateItem = remember { mutableStateOf(0) }

                    
                    // Observe edit mode state changes
                    val isEditMode by EditModeHelper.isEditModeFlow.collectAsState()
                    val editOutline by EditModeHelper.editOutline.collectAsState()

                    // One-time edit mode tooltip — multi-step with Next button
                    val editTooltipKey = "tooltip_edit_mode_shown"
                    var editTooltipStep by remember { mutableIntStateOf(0) }
                    LaunchedEffect(isEditMode) {
                        editTooltipStep = if (isEditMode && !prefs.isTooltipShown(editTooltipKey)) 1 else 0
                    }
                    if (isEditMode && editTooltipStep in 1..5) {
                        val isLastEditStep = editTooltipStep == 5
                        TooltipBubble(
                            title = when (editTooltipStep) {
                                1 -> stringResource(R.string.background_color)
                                2 -> stringResource(R.string.clock_section)
                                3 -> stringResource(R.string.show_date)
                                4 -> stringResource(R.string.bottom_widget)
                                else -> stringResource(R.string.tooltip_edit_cue_bars_title)
                            },
                            lines = when (editTooltipStep) {
                                1 -> listOf(stringResource(R.string.tooltip_edit_background_line))
                                2 -> listOf(stringResource(R.string.tooltip_edit_clock_line))
                                3 -> listOf(stringResource(R.string.tooltip_edit_date_line))
                                4 -> listOf(stringResource(R.string.tooltip_edit_bottom_widget_line))
                                else -> listOf(stringResource(R.string.tooltip_edit_cue_bars_line))
                            },
                            icon = when (editTooltipStep) {
                                1 -> Icons.Rounded.Palette
                                2 -> Icons.Rounded.AccessTime
                                3 -> Icons.Rounded.CalendarMonth
                                4 -> Icons.Rounded.Widgets
                                else -> Icons.Rounded.DragHandle
                            },
                            alignment = Alignment.Center,
                            nextLabel = if (isLastEditStep) stringResource(R.string.done) else stringResource(R.string.next),
                            minContentHeight = 80.dp,
                            onNext = {
                                if (isLastEditStep) {
                                    prefs.markTooltipShown(editTooltipKey)
                                    editTooltipStep = 0
                                } else {
                                    editTooltipStep++
                                }
                            },
                            onDismiss = {
                                prefs.markTooltipShown(editTooltipKey)
                                editTooltipStep = 0
                            }
                        )
                    }

                    val lastPinchTriggerTime = remember { mutableStateOf(0L) }

                    LaunchedEffect(Unit) {
                        try { focusRequester.requestFocus() } catch (_: Exception) {}
                    }

                    LaunchedEffect(fullRenderState.currentPage, appsOnPage.size) {
                        selectedIndex.value = selectedIndex.value.coerceIn(0, maxOf(appsOnPage.size - 1, 0))
                    }
                    
        val isShortcutsWidget = fullRenderState.bottomWidgetType == Constants.BottomWidgetType.Shortcuts.value
        val shortcutLeftVisible = fullRenderState.shortcutLeftIcon != Constants.ShortcutIcon.Disabled
        val shortcutRightVisible = fullRenderState.shortcutRightIcon != Constants.ShortcutIcon.Disabled
        val shortcutBothVisible = isShortcutsWidget && shortcutLeftVisible && shortcutRightVisible
        val isEventsWidget = fullRenderState.bottomWidgetType == Constants.BottomWidgetType.Events.value
        val isMediaWidget = fullRenderState.bottomWidgetType == Constants.BottomWidgetType.Media.value
        val dateItems = com.github.gezimos.inkos.ui.home.dateRowItems(fullRenderState)
        LaunchedEffect(dateItems.size) {
            selectedDateItem.value = selectedDateItem.value.coerceIn(0, maxOf(dateItems.size - 1, 0))
        }

        LaunchedEffect(focusZone.value) {
            if (focusZone.value != com.github.gezimos.inkos.ui.common.FocusZone.APPS) {
                selectedIndex.value = -1
            } else if (appsOnPage.isNotEmpty() && selectedIndex.value < 0) {
                selectedIndex.value = 0
            }
            if (focusZone.value != com.github.gezimos.inkos.ui.common.FocusZone.MEDIA_WIDGET) {
                selectedMediaButton.value = 0
            }
            if (focusZone.value != com.github.gezimos.inkos.ui.common.FocusZone.DATE) {
                selectedDateItem.value = 0
            }
            if (focusZone.value == com.github.gezimos.inkos.ui.common.FocusZone.QUOTE) {
                selectedShortcutButton.value = if (shortcutLeftVisible) 0 else 1
            }
        }

        LaunchedEffect(focusZone.value, dpadMode.value, shortcutBothVisible, isEventsWidget, dateItems.size) {
            val z = focusZone.value
            dpadZoneConsumesLeftRight = dpadMode.value && (
                z == com.github.gezimos.inkos.ui.common.FocusZone.MEDIA_WIDGET ||
                (z == com.github.gezimos.inkos.ui.common.FocusZone.DATE && dateItems.size > 1) ||
                (z == com.github.gezimos.inkos.ui.common.FocusZone.QUOTE && (shortcutBothVisible || isEventsWidget))
            )
        }
        
                    val gestureDensity = LocalDensity.current
                    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
                    val bottomDeadzonePx = if (prefs.bottomSwipeDeadzone) {
                        with(gestureDensity) { 48.dp.roundToPx() }
                    } else 0

                    Box(modifier = androidx.compose.ui.Modifier.fillMaxSize()
                        .focusRequester(focusRequester)
                        .focusable()
                        .onPreviewKeyEvent { keyEvent ->
                            try {
                                val handled = NavHelper.handleHomeKeyEvent(
                                    keyEvent = keyEvent,
                                    keyPressTracker = keyPressTracker,
                                    dpadMode = dpadMode,
                                    selectedIndex = selectedIndex,
                                    appsOnPageSize = if (fullRenderState.showHomeApps) appsOnPage.size else 0,
                                    currentPage = fullRenderState.currentPage,
                                    totalPages = fullRenderState.totalPages,
                                    appsPerPage = fullRenderState.appsPerPage,
                                    adjustPageBy = { delta -> try { adjustPageBy(delta, fullRenderState.totalPages) } catch (_: Exception) {} },
                                    onAppClick = { index ->
                                        val app = appsOnPage.getOrNull(index)
                                        if (app != null) {
                                            dpadActivatedAppId.value = app.id
                                            handleHomeAppClick(app)
                                        }
                                    },
                                    onAppLongClick = { index ->
                                        val app = appsOnPage.getOrNull(index)
                                        if (app != null) {
                                            handleHomeAppLongClick(app)
                                        }
                                    },
                                    onNavigateBack = { /* not used here */ },
                                    // Multi-zone parameters
                                    focusZone = focusZone,
                                    selectedMediaButton = selectedMediaButton,
                                    selectedShortcutButton = selectedShortcutButton,
                                    selectedDateItem = selectedDateItem,
                                    dateItemCount = dateItems.size,
                                    dateItemsStacked = (fullRenderState.dateRowTwoLines || fullRenderState.dateRowMode != 0) && !com.github.gezimos.inkos.data.ClockStyles.hasBuiltInDate(fullRenderState.clockStyle) && dateItems.firstOrNull() == com.github.gezimos.inkos.ui.home.DateRowItem.Date,
                                    onDateItemActivate = { index ->
                                        when (dateItems.getOrNull(index)) {
                                            com.github.gezimos.inkos.ui.home.DateRowItem.Battery -> handleBatteryClick()
                                            com.github.gezimos.inkos.ui.home.DateRowItem.Weather -> handleWeatherClick()
                                            com.github.gezimos.inkos.ui.home.DateRowItem.Notifications -> handleNotificationCountClick()
                                            com.github.gezimos.inkos.ui.home.DateRowItem.Event -> handleNextEventClick()
                                            else -> handleDateClick()
                                        }
                                    },
                                    shortcutBothVisible = shortcutBothVisible,
                                    onShortcutActivate = if (isShortcutsWidget) {
                                        { index -> if (index == 1) activateShortcutRight() else activateShortcutLeft() }
                                    } else null,
                                    isEventsWidget = isEventsWidget,
                                    onEventsPrev = { viewModel.setEventsIndex(viewModel.homeUiState.value.eventsIndex - 1) },
                                    onEventsNext = { viewModel.setEventsIndex(viewModel.homeUiState.value.eventsIndex + 1) },
                                    showClock = fullRenderState.showClock,
                                    showDate = dateItems.isNotEmpty(),
                                    showMediaWidget = isMediaWidget || (fullRenderState.showMediaWidget && fullRenderState.mediaInfo != null),
                                    mediaWidgetOnTop = !isMediaWidget && fullRenderState.audioWidgetPosition == 1,
                                    mediaButtonCount = if (fullRenderState.audioWidgetStyle == 3) 1 else 5,
                                    onMediaSkip = if (fullRenderState.audioWidgetStyle == 3 && !isEditMode) {
                                        { forward -> handleMediaAction(if (forward) HomeMediaAction.Next else HomeMediaAction.Previous) }
                                    } else null,
                                    showQuote = !isMediaWidget && fullRenderState.bottomWidgetType != Constants.BottomWidgetType.Disabled.value,
                                    onClockClick = { handleClockClick() },
                                    onDateClick = { handleDateClick() },
                                    onMediaAction = { position ->
                                        val buttonIndex = if (fullRenderState.audioWidgetStyle == 1) {
                                            val onTop = !isMediaWidget && fullRenderState.audioWidgetPosition == 1
                                            com.github.gezimos.inkos.ui.home.minimalMediaOrder(
                                                if (onTop) fullRenderState.dateAlignment else fullRenderState.quoteAlignment
                                            ).getOrElse(position) { position }
                                        } else position
                                        val action = if (fullRenderState.audioWidgetStyle == 3) HomeMediaAction.PlayPause else when (buttonIndex) {
                                            0 -> HomeMediaAction.Open
                                            1 -> HomeMediaAction.Previous
                                            2 -> HomeMediaAction.PlayPause
                                            3 -> HomeMediaAction.Next
                                            4 -> HomeMediaAction.Stop
                                            else -> HomeMediaAction.PlayPause
                                        }
                                        handleMediaAction(action)
                                    },
                                    onQuoteClick = { handleBottomWidgetClick() },
                                    // Crossed on purpose, as in v0.6: up past the top swipes down
                                    onPastTop = if (prefs.longSwipeDownAction != Action.Disabled) {
                                        {
                                            try { GestureHelper.handleSwipeDown(requireContext(), this@HomeFragmentCompose, viewModel, prefs) } catch (_: Exception) {}
                                        }
                                    } else null,
                                    onPastBottom = if (prefs.longSwipeUpAction != Action.Disabled) {
                                        {
                                            try { GestureHelper.handleSwipeUp(requireContext(), this@HomeFragmentCompose, viewModel, prefs) } catch (_: Exception) {}
                                        }
                                    } else null,
                                    isRtl = isRtl
                                )

                                return@onPreviewKeyEvent handled

                                // continues to the Activity.
                            } catch (_: Exception) {}
                            false
                        }
                        .onGloballyPositioned { gestureOrigin.value = it.positionInRoot() }
                        .gestureHelper(
                            shortSwipeRatio = prefs.shortSwipeThresholdRatio,
                            longSwipeRatio = prefs.longSwipeThresholdRatio,
                            shortSwipeAllowed = { x, y ->
                                val bounds = homeAppsBoundsState.value
                                val hasApps = prefs.showHomeApps && prefs.homeAppsNum > 0
                                prefs.shortSwipeZone == 0 || !hasApps || bounds == null ||
                                    bounds.contains(androidx.compose.ui.geometry.Offset(x, y) + gestureOrigin.value)
                            },
                            onDoubleTap = {
                                try { dpadMode.value = false } catch (_: Exception) {}
                                try { handleDoubleTapAction() } catch (_: Exception) {}
                            },
                            onSwipeLeft = {
                                GestureHelper.handleSwipeLeft(requireContext(), this@HomeFragmentCompose, viewModel, prefs)
                            },
                            onSwipeRight = {
                                GestureHelper.handleSwipeRight(requireContext(), this@HomeFragmentCompose, viewModel, prefs)
                            },
                            onShortSwipeLeft = if (prefs.shortSwipeLeftAction != Action.Disabled) {
                                {
                                    try { GestureHelper.handleShortSwipeLeft(requireContext(), this@HomeFragmentCompose, viewModel, prefs) } catch (_: Exception) {}
                                }
                            } else null,
                            onShortSwipeRight = if (prefs.shortSwipeRightAction != Action.Disabled) {
                                {
                                    try { GestureHelper.handleShortSwipeRight(requireContext(), this@HomeFragmentCompose, viewModel, prefs) } catch (_: Exception) {}
                                }
                            } else null,
                            onShortSwipeUp = if (prefs.shortSwipeUpAction != Action.Disabled) {
                                {
                                    try { GestureHelper.handleShortSwipeUp(requireContext(), this@HomeFragmentCompose, viewModel, prefs) } catch (_: Exception) {}
                                }
                            } else null,
                            onShortSwipeDown = if (prefs.shortSwipeDownAction != Action.Disabled) {
                                {
                                    try { GestureHelper.handleShortSwipeDown(requireContext(), this@HomeFragmentCompose, viewModel, prefs) } catch (_: Exception) {}
                                }
                            } else null,
                            onSwipeUp = if (prefs.longSwipeUpAction != Action.Disabled) {
                                {
                                    try { GestureHelper.handleSwipeUp(requireContext(), this@HomeFragmentCompose, viewModel, prefs) } catch (_: Exception) {}
                                }
                            } else null,
                            onSwipeDown = if (prefs.longSwipeDownAction != Action.Disabled) {
                                {
                                    try { GestureHelper.handleSwipeDown(requireContext(), this@HomeFragmentCompose, viewModel, prefs) } catch (_: Exception) {}
                                }
                            } else null,
                            onAnyTouch = { try {
                                dpadMode.value = false
                                focusZone.value = com.github.gezimos.inkos.ui.common.FocusZone.APPS
                            } catch (_: Exception) {} },
                            bottomDeadzonePx = bottomDeadzonePx
                        )
                        .pointerInput(Unit) {
                            detectTransformGestures { _, _, zoom, _ ->
                                    val currentTime = System.currentTimeMillis()
                                    if (zoom < 0.99f && currentTime - lastPinchTriggerTime.value > 800L) {
                                        lastPinchTriggerTime.value = currentTime
                                        try { VibrationHelper.trigger(VibrationHelper.Effect.CLICK) } catch (_: Exception) {}
                                        showQuickMenuWithAuth()
                                    }
                                }
                        }
                    ) {
                        HomeUI(
                            state = fullRenderState,
                            selectedAppId = appsOnPage.getOrNull(selectedIndex.value)?.id,
                            showDpadMode = dpadMode.value,
                            dpadActivatedAppId = dpadActivatedAppId.value,
                            onDpadActivatedHandled = { id -> if (dpadActivatedAppId.value == id) dpadActivatedAppId.value = null },
                            focusZone = focusZone.value,
                            selectedMediaButton = selectedMediaButton.value,
                            selectedDateItem = selectedDateItem.value,
                            selectedShortcutButton = selectedShortcutButton.value,
                            showEditMode = isEditMode,
                            editOutline = editOutline,
                            callbacks = HomeUiCallbacks(
                                onAppClick = { handleHomeAppClick(it) },
                                onAppLongClick = { handleHomeAppLongClick(it) },
                                onWidgetLongPress = {
                                    vibratePaging()
                                    showQuickMenuWithAuth()
                                },
                                onClockClick = { handleClockClick() },
                                onNextEventClick = { handleNextEventClick() },
                                onDateClick = { handleDateClick() },
                                onBatteryClick = { handleBatteryClick() },
                                onWeatherClick = { handleWeatherClick() },
                                onNotificationCountClick = { handleNotificationCountClick() },
                                onBottomWidgetClick = { handleBottomWidgetClick() },
                                onEventsGrantPermissionClick = { handleEventsGrantPermissionClick() },
                                onEventsCalendarClick = { requireContext().launchCalendar() },
                                onEventsEventClick = { event -> requireContext().launchCalendarEvent(event.eventId) },
                                onEventsPrevClick = { viewModel.setEventsIndex(viewModel.homeUiState.value.eventsIndex - 1) },
                                onEventsNextClick = { viewModel.setEventsIndex(viewModel.homeUiState.value.eventsIndex + 1) },
                                onEventsFirstClick = { viewModel.setEventsIndex(0) },
                                onEventsLastClick = { viewModel.setEventsIndex(viewModel.homeUiState.value.eventsList.size - 1) },
                                onShortcutLeftClick = { activateShortcutLeft() },
                                onShortcutRightClick = { activateShortcutRight() },
                                onMediaAction = { action -> handleMediaAction(action) },
                                onSwipeLeft = {},
                                onSwipeRight = {},
                                onPageDelta = { delta -> adjustPageBy(delta, fullRenderState.totalPages) },
                                onRootLongPress = { /* handled by wrapper */ },
                                onBackgroundClick = { handleBackgroundClick() },
                                onAndroidWidgetHeightChange = { height -> viewModel.setAndroidWidgetHeight(height) },
                                onTopWidgetClick = { handleTopWidgetClick() },
                                onTopWidgetHeightChange = { height -> viewModel.setTopWidgetHeight(height) },
                                onAndroidWidgetMarginStartChange = { margin -> viewModel.setAndroidWidgetMarginStart(margin) },
                                onAndroidWidgetMarginEndChange = { margin -> viewModel.setAndroidWidgetMarginEnd(margin) },
                                onTopMarginDrag = { viewModel.setTopWidgetMargin(it) },
                                onAppsYOffsetDrag = { viewModel.setHomeAppsYOffset(it) },
                                onBottomMarginDrag = { viewModel.setBottomWidgetMargin(it) },
                                onHomeVisibilityClick = {
                                    EditModeHelper.showHomeVisibilitySettings(requireContext(), this@HomeFragmentCompose, prefs) {
                                        viewModel.refreshHomeAppsUiState(requireContext())
                                    }
                                },
                                onEditFunctionsClick = {
                                    EditModeHelper.showFunctionsSheet(requireContext(), this@HomeFragmentCompose, prefs) {
                                        viewModel.refreshHomeAppsUiState(requireContext())
                                    }
                                },
                                onEditModeInfoClick = { dialogManager.showEditModeInfoSheet() },
                                onAppsFit = { viewModel.setHomeAppsFit(it) }
                            ),
                            onHomeAppsBoundsChanged = {
                                homeAppsBoundsState.value = it
                                it?.let { bounds -> viewModel.updateHomeLayout(appsTopPx = bounds.top) }
                            },
                            onHeaderTopChanged = { viewModel.updateHomeLayout(headerTopPx = it) },
                            onBottomWidgetHeightChanged = { viewModel.updateBottomWidgetHeightPx(it) }
                        )
                    }
                }

            }

        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.isinkosDefault()
        viewModel.refreshHomeAppsUiState(requireContext())
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                NotificationManager.getInstance(requireContext()).notificationInfoState.collect { _ ->
                    // Refresh home apps to update notification badges
                    viewModel.refreshHomeAppsUiState(requireContext())
                }
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                viewModel.homeUiState
                    .map { it.showClockSeconds && com.github.gezimos.inkos.data.ClockStyles.supportsSeconds(it.effectiveClockStyle) }
                    .distinctUntilChanged()
                    .collectLatest { secondsActive ->
                        if (secondsActive) {
                            while (true) {
                                val now = System.currentTimeMillis()
                                kotlinx.coroutines.delay(1000L - now % 1000L)
                                viewModel.refreshClock()
                            }
                        }
                    }
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                viewModel.homeUiState
                    .map { it.showWeather }
                    .distinctUntilChanged()
                    .collect { enabled ->
                        if (enabled) weatherUpdater.start(viewLifecycleOwner.lifecycleScope) else weatherUpdater.stop()
                    }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        // Start listening for AppWidget updates
        appWidgetHelper.startListening()
        batteryReceiver = BatteryReceiver { newDateText: String, newBatteryText: String, isCharging: Boolean ->
            try { viewModel.updateDateAndBatteryText(newDateText, newBatteryText, isCharging) } catch (_: Exception) {}
        }
        try {
            val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            requireContext().registerReceiver(batteryReceiver, filter)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        try {
            val batteryIntent = requireContext().registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            batteryIntent?.let { batteryReceiver.onReceive(requireContext(), it) }
        } catch (_: Exception) {
        }

        try {
            val timeFilter = IntentFilter().apply {
                addAction(Intent.ACTION_TIME_TICK)
                addAction(Intent.ACTION_TIME_CHANGED)
                addAction(Intent.ACTION_TIMEZONE_CHANGED)
            }
            requireContext().registerReceiver(timeTickReceiver, timeFilter)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onStop() {
        super.onStop()
        // Stop listening for AppWidget updates
        appWidgetHelper.stopListening()
        try {
            requireContext().unregisterReceiver(batteryReceiver)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        try {
            requireContext().unregisterReceiver(timeTickReceiver)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        weatherUpdater.stop()
    }

    override fun onResume() {
        super.onResume()
        isHomeVisible = true
        GestureHelper.quickMenuRequest = { showQuickMenuWithAuth() }

        viewModel.refreshClock()
        
        if (goToFirstPageSignal) {
            viewModel.setCurrentPage(0)
            goToFirstPageSignal = false
        } else if (prefs.homeReset) {
            viewModel.setCurrentPage(0)
        }

        if (prefs.bottomWidgetType == Constants.BottomWidgetType.Events.value || viewModel.showsNextEvent()) {
            viewModel.refreshEvents(requireContext())
        }

        // Refresh total usage when returning to home
        if (viewModel.showsUsage()) {
            viewModel.loadDailyTotalUsage()
        }

        if (pendingWidgetPickerSignal) {
            pendingWidgetPickerSignal = false
            launchWidgetPicker()
        }
        if (pendingTopWidgetPickerSignal) {
            pendingTopWidgetPickerSignal = false
            EditModeHelper.showWidgetPickerSheet(requireContext(), this, prefs, appWidgetHelper, viewModel, top = true) {
                viewModel.refreshHomeAppsUiState(requireContext())
            }
        }

        val act = activity as? com.github.gezimos.inkos.MainActivity ?: return
        act.fragmentKeyHandler = object : com.github.gezimos.inkos.MainActivity.FragmentKeyHandler {
            override fun handleKeyEvent(keyCode: Int, event: KeyEvent): Boolean {
                try {
                    // While focused on a widget that owns left/right, let those reach NavHelper
                    if (dpadZoneConsumesLeftRight &&
                        (keyCode == KeyEvent.KEYCODE_DPAD_LEFT || keyCode == KeyEvent.KEYCODE_DPAD_RIGHT)
                    ) {
                        return false
                    }
                    // A bound volume key still yields to playback, so volume stays adjustable
                    if (KeyMapperHelper.isVolumeKey(keyCode) && isAudioPlaying()) return false
                    when (val mapped = KeyMapperHelper.mapHomeKey(prefs, keyCode, event)) {
                        KeyMapperHelper.HomeKeyAction.None -> return false
                        is KeyMapperHelper.HomeKeyAction.RunSlot -> {
                            val slotAction = prefs.getKeyAction(mapped.slot)
                            // The quick menu needs the fragment's auth flow, so it cannot go
                            // through the shared executeAction.
                            if (slotAction == Action.OpenQuickMenu) {
                                showQuickMenuWithAuth()
                            } else {
                                GestureHelper.executeAction(
                                    requireContext(),
                                    this@HomeFragmentCompose,
                                    viewModel,
                                    slotAction,
                                    prefs.getKeyApp(mapped.slot)
                                )
                            }
                            return true
                        }
                    }
                } catch (_: Exception) {}
                return false
            }
        }
    }

    override fun onPause() {
        super.onPause()
        isHomeVisible = false
        GestureHelper.quickMenuRequest = null
        val act = activity as? com.github.gezimos.inkos.MainActivity ?: return
        if (act.fragmentKeyHandler != null) act.fragmentKeyHandler = null
    }

    // Called by Activity when window focus is regained
    fun onWindowFocusGained() {
        viewModel.refreshClock()
    }

    private fun handleSwipeUp(totalPages: Int) {
        if (totalPages <= 0) return
        if (viewModel.homeUiState.value.currentPage > 0) {
            viewModel.previousPage()
            vibratePaging()
        }
    }

    private fun handleSwipeDown(totalPages: Int) {
        if (totalPages <= 0) return
        if (viewModel.homeUiState.value.currentPage < totalPages - 1) {
            viewModel.nextPage()
            vibratePaging()
        }
    }

    private fun adjustPageBy(delta: Int, totalPages: Int) {
        if (delta == 0) return
        if (totalPages <= 0) return
        val steps = abs(delta)
        if (delta > 0) {
            repeat(steps) { handleSwipeDown(totalPages) }
        } else {
            repeat(steps) { handleSwipeUp(totalPages) }
        }
    }

    private fun handleHomeAppClick(app: HomeAppUiState) {
        if (EditModeHelper.isEditMode()) {
            EditModeHelper.showAppSettings(requireContext(), this, prefs) {
                viewModel.refreshHomeAppsUiState(requireContext())
            }
            return
        }
        
        val homeApp = prefs.getHomeAppModel(app.id)
        if (homeApp.activityPackage.isEmpty() || Constants.isSeparator(homeApp.activityPackage)) {
            return
        }

        if (Constants.isAppFolder(homeApp.activityPackage)) {
            launchAppMaybeBiometric(homeApp)
            return
        }

        val notifications = notificationManager.notificationInfoState.value
        val notificationInfo = notifications[homeApp.activityPackage]
        val isMedia = notificationInfo?.category == Notification.CATEGORY_TRANSPORT
        if (!isMedia) {
            notificationManager.updateBadgeNotification(homeApp.activityPackage, null)
            if (prefs.clearConversationOnAppOpen) {
                val conversations = notificationManager.conversationNotificationsState.value
                conversations[homeApp.activityPackage]?.forEach { conversation ->
                    (conversation.conversationId as String?)?.let { id ->
                        notificationManager.removeConversationNotification(homeApp.activityPackage, id)
                    }
                }
            }
        }

        launchAppMaybeBiometric(homeApp)
    }

    private fun handleHomeAppLongClick(app: HomeAppUiState) {
        if (EditModeHelper.isEditMode()) {
            EditModeHelper.showAppSettings(requireContext(), this, prefs) {
                viewModel.refreshHomeAppsUiState(requireContext())
            }
            return
        }
        
        vibratePaging()
        if (prefs.homeLocked) {
            if (prefs.longPressAppInfoEnabled) {
                val model = prefs.getHomeAppModel(app.id)
                if (model.activityPackage.isNotEmpty()) {
                    openAppInfo(requireContext(), model.user, model.activityPackage)
                }
            }
            return
        }
        showQuickMenuWithAuth(app)
    }

    private fun commitPendingWidget(widgetId: Int) {
        appWidgetHelper.onWidgetPicked(widgetId, pendingWidgetTop)
        if (pendingWidgetTop) viewModel.setTopWidgetId(widgetId) else viewModel.setAndroidWidgetId(widgetId)
        pendingWidgetTop = false
    }

    private fun handleTopWidgetClick() {
        if (EditModeHelper.isEditMode() || prefs.topWidgetId != -1) {
            handleClockClick()
            return
        }
        EditModeHelper.showWidgetPickerSheet(requireContext(), this, prefs, appWidgetHelper, viewModel, top = true) {
            viewModel.refreshHomeAppsUiState(requireContext())
        }
    }

    private fun openDateSettings() {
        EditModeHelper.showDateSettings(requireContext(), this, prefs) {
            viewModel.refreshHomeAppsUiState(requireContext())
        }
    }

    private fun handleClockClick() {
        if (EditModeHelper.isEditMode()) {
            EditModeHelper.showClockSettings(requireContext(), this, prefs) {
                viewModel.refreshHomeAppsUiState(requireContext())
            }
            return
        }
        GestureHelper.handleClockClick(requireContext(), this, viewModel, prefs)
    }

    private fun handleDateClick() {
        if (EditModeHelper.isEditMode()) {
            openDateSettings()
            return
        }
        GestureHelper.handleDateClick(requireContext(), this, viewModel, prefs)
    }

    private fun handleWeatherClick() {
        if (EditModeHelper.isEditMode()) {
            openDateSettings()
            return
        }
        if (com.github.gezimos.inkos.helper.weather.WeatherHelper.openApp(requireContext())) return
        com.github.gezimos.inkos.helper.weather.SmartspaceWeather.click()
    }

    private fun handleBatteryClick() {
        if (EditModeHelper.isEditMode()) {
            openDateSettings()
            return
        }

        try {
            val intent = Intent(Intent.ACTION_POWER_USAGE_SUMMARY)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            requireContext().startActivity(intent)
        } catch (_: android.content.ActivityNotFoundException) {
            try {
                val fallbackIntent = Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS)
                fallbackIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                requireContext().startActivity(fallbackIntent)
            } catch (_: Exception) {
                try {
                    val generalIntent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                    generalIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    requireContext().startActivity(generalIntent)
                } catch (_: Exception) {}
            }
        }
    }

    private fun handleEventsGrantPermissionClick() {
        calendarPermissionLauncher.launch(android.Manifest.permission.READ_CALENDAR)
    }

    private fun handleNextEventClick() {
        if (EditModeHelper.isEditMode()) {
            handleDateClick()
            return
        }
        if (prefs.dateRowMode == com.github.gezimos.inkos.data.DateRowMode.USAGE) {
            try { findNavController().navigate(R.id.recentsFragment) } catch (_: Exception) {}
            return
        }
        if (!com.github.gezimos.inkos.helper.time.CalendarEventsHelper.hasCalendarPermission(requireContext())) {
            handleEventsGrantPermissionClick()
            return
        }
        viewModel.homeUiState.value.eventsList.firstOrNull()?.let { requireContext().launchCalendarEvent(it.eventId) }
    }

    private fun handleBottomWidgetClick() {
        if (EditModeHelper.isEditMode()) {
            EditModeHelper.showBottomWidgetSettings(requireContext(), this, prefs) {
                viewModel.refreshHomeAppsUiState(requireContext())
            }
            return
        }
        when (prefs.bottomWidgetType) {
            Constants.BottomWidgetType.Quote.value ->
                GestureHelper.handleQuoteClick(requireContext(), this, viewModel, prefs)
            Constants.BottomWidgetType.Events.value -> {
                if (!com.github.gezimos.inkos.helper.time.CalendarEventsHelper.hasCalendarPermission(requireContext())) {
                    handleEventsGrantPermissionClick()
                } else {
                    requireContext().launchCalendar()
                }
            }
            Constants.BottomWidgetType.AndroidWidget.value -> {
                if (prefs.androidWidgetId == -1) {
                    EditModeHelper.showWidgetPickerSheet(
                        requireContext(), this, prefs, appWidgetHelper, viewModel
                    ) {
                        viewModel.refreshHomeAppsUiState(requireContext())
                    }
                }
            }
            Constants.BottomWidgetType.Shortcuts.value -> {
                val action = viewModel.homeUiState.value.shortcutLeftAction
                val app = prefs.appShortcutLeft
                GestureHelper.executeAction(requireContext(), this, viewModel, action, app)
            }
            Constants.BottomWidgetType.TotalUsage.value -> {
                try {
                    findNavController().navigate(R.id.recentsFragment)
                } catch (_: Exception) {}
            }
            else -> {}
        }
    }

    private fun activateShortcutLeft() {
        val action = viewModel.homeUiState.value.shortcutLeftAction
        val app = prefs.appShortcutLeft
        GestureHelper.executeAction(requireContext(), this, viewModel, action, app)
    }

    private fun activateShortcutRight() {
        val action = viewModel.homeUiState.value.shortcutRightAction
        val app = prefs.appShortcutRight
        if (action == Constants.Action.OpenApp && app.activityPackage.isEmpty()) {
            requireContext().openCameraApp()
        } else {
            GestureHelper.executeAction(requireContext(), this, viewModel, action, app)
        }
    }

    private fun handleNotificationCountClick() {
        if (EditModeHelper.isEditMode()) {
            openDateSettings()
            return
        }

        when (prefs.notificationCountSource) {
            1 -> {
                // Letters mode: navigate to LettersFragment
                try {
                    findNavController().navigate(R.id.lettersFragment)
                } catch (_: Exception) {}
            }
            2 -> {
                // Hub mode: navigate to HubFragment
                try {
                    findNavController().navigate(R.id.action_mainFragment_to_hubFragment)
                } catch (_: Exception) {
                    try {
                        findNavController().navigate(R.id.hubFragment)
                    } catch (_: Exception) {}
                }
            }
            3 -> {
                try {
                    com.github.gezimos.inkos.helper.system.initActionService(requireContext())
                        ?.openNotificationShade()
                } catch (_: Exception) {}
            }
            else -> {
                // SimpleTray mode (default)
                try {
                    findNavController().navigate(R.id.action_mainFragment_to_simpleTrayFragment)
                } catch (_: Exception) {
                    try {
                        findNavController().navigate(R.id.simpleTrayFragment)
                    } catch (_: Exception) {}
                }
            }
        }
    }

    private fun handleBackgroundClick() {
        if (EditModeHelper.isEditMode()) {
            EditModeHelper.showBackgroundSettings(requireContext(), this, prefs) {
                viewModel.refreshHomeAppsUiState(requireContext())
            }
            return
        }
    }


    fun launchWidgetPicker() {
        val oldId = prefs.androidWidgetId
        if (oldId != -1) {
            appWidgetHelper.removeWidget()
            viewModel.setAndroidWidgetId(-1)
        }

        val widgetId = appWidgetHelper.allocateWidgetId()
        pendingWidgetId = widgetId
        pendingWidgetTop = false
        val intent = appWidgetHelper.buildPickerIntent(widgetId)
        try {
            widgetPickerLauncher.launch(intent)
        } catch (_: Exception) {
            appWidgetHelper.deallocateWidgetId(widgetId)
            pendingWidgetId = -1
            requireContext().showShortToast(requireContext().getString(R.string.toast_widget_picker_unavailable))
        }
    }

    private fun handleDoubleTapAction() {
        GestureHelper.handleDoubleTap(requireContext(), this, viewModel, prefs)
    }

    private fun handleMediaAction(action: HomeMediaAction) {
        if (EditModeHelper.isEditMode()) {
            if (prefs.bottomWidgetType == Constants.BottomWidgetType.Media.value) {
                handleBottomWidgetClick()
            } else {
                EditModeHelper.showAudioWidgetSettings(requireContext(), this, prefs) {
                    viewModel.refreshHomeAppsUiState(requireContext())
                }
            }
            return
        }
        val vibrate = { vibrateForWidget() }
        when (action) {
            HomeMediaAction.Open -> if (audioWidgetHelper.openMediaApp()) vibrate()
            HomeMediaAction.Previous -> if (audioWidgetHelper.skipToPrevious()) vibrate()
            HomeMediaAction.PlayPause -> if (audioWidgetHelper.playPauseMedia()) vibrate()
            HomeMediaAction.Next -> if (audioWidgetHelper.skipToNext()) vibrate()
            HomeMediaAction.Stop -> if (audioWidgetHelper.stopMedia()) vibrate()
        }
    }
    private fun launchAppMaybeBiometric(appListItem: com.github.gezimos.inkos.data.AppListItem) {
        val packageName = appListItem.activityPackage

        val fragment = this
        if (viewModel.isAppLocked(appListItem)) {
            biometricHelper.startBiometricAuth(appListItem, object : BiometricHelper.CallbackApp {
                override fun onAuthenticationSucceeded(appListItem: com.github.gezimos.inkos.data.AppListItem) {
                    val appsRepo = com.github.gezimos.inkos.data.repository.AppsRepository.getInstance(requireContext().applicationContext as android.app.Application)
                    if (appsRepo.launchSyntheticOrSystemApp(requireContext(), packageName, fragment, appListItem.shortcutId)) {
                        return
                    }
                    viewModel.launchApp(appListItem)
                }

                override fun onAuthenticationFailed() {
                    android.util.Log.e("Authentication", getString(R.string.text_authentication_failed))
                }

                override fun onAuthenticationError(errorCode: Int, errorMessage: CharSequence?) {
                    when (errorCode) {
                        BiometricPrompt.ERROR_USER_CANCELED -> android.util.Log.e(
                            "Authentication",
                            getString(R.string.text_authentication_cancel)
                        )
                        else -> android.util.Log.e(
                            "Authentication",
                            getString(R.string.text_authentication_error).format(errorMessage, errorCode)
                        )
                    }
                }
            })
            return
        }

        val appsRepo = com.github.gezimos.inkos.data.repository.AppsRepository.getInstance(requireContext().applicationContext as android.app.Application)
        if (appsRepo.launchSyntheticOrSystemApp(requireContext(), packageName, this, appListItem.shortcutId)) {
            return
        }
        viewModel.launchApp(appListItem)
    }

    private fun showAppList(flag: AppDrawerFlag, includeHiddenApps: Boolean, n: Int = 0) {
        viewModel.getAppList(includeHiddenApps = includeHiddenApps, flag = flag)
        val bundle = bundleOf(
            "flag" to flag.toString(),
            "n" to n,
            "showSearch" to false
        )
        try {
            findNavController().navigate(R.id.appsFragment, bundle)
        } catch (_: Exception) {
            try {
                findNavController().navigate(R.id.action_mainFragment_to_appListFragment, bundle)
            } catch (_: Exception) {
                findNavController().navigate(R.id.appListFragment, bundle)
            }
        }
    }

    private fun showQuickMenu(slotApp: HomeAppUiState? = null) {
        val slotHasApp = slotApp != null && prefs.getHomeAppModel(slotApp.id).activityPackage.isNotEmpty()
        dialogManager.showQuickMenu(
            slotTitle = slotApp?.let { getString(if (slotHasApp) R.string.replace_app else R.string.select_app) },
            slotIcon = if (slotHasApp) Icons.Rounded.SwapHoriz else Icons.Rounded.Add,
            onSlotAction = slotApp?.let { { showAppList(AppDrawerFlag.SetHomeApp, includeHiddenApps = true, n = it.id) } },
            onInkOSSettings = { sendToSettingFragment() },
            onEditMode = {
                EditModeHelper.toggleEditMode()
                viewModel.refreshHomeAppsUiState(requireContext())
            },
            onEditFavorites = { navigateToEditFavorites() },
            onLookFeel = { navigateToLookFeel() },
            onHelp = {
                dialogManager.showHelpMenu(
                    onTooltips = { prefs.resetTooltips() },
                    onWhatsNew = { findNavController().navigate(R.id.updateFragment) },
                    onGuide = { findNavController().navigate(R.id.guideFragment) },
                    onAbout = { navigateToAbout() }
                )
            }
        )
    }

    private fun showQuickMenuWithAuth(slotApp: HomeAppUiState? = null) {
        if (prefs.settingsLocked) {
            biometricHelper.startBiometricSettingsAuth(object : BiometricHelper.CallbackSettings {
                override fun onAuthenticationSucceeded() {
                    showQuickMenu(slotApp)
                }
                override fun onAuthenticationFailed() {
                    android.util.Log.e("Authentication", getString(R.string.text_authentication_failed))
                }
                override fun onAuthenticationError(errorCode: Int, errorMessage: CharSequence?) {
                    if (errorCode != BiometricPrompt.ERROR_USER_CANCELED) {
                        android.util.Log.e("Authentication", getString(R.string.text_authentication_error).format(errorMessage, errorCode))
                    }
                }
            })
        } else {
            showQuickMenu(slotApp)
        }
    }

    private fun trySettings() {
        try {
            VibrationHelper.trigger(VibrationHelper.Effect.LONG_PRESS)
        } catch (_: Exception) {}
        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.Main) {
            if (prefs.settingsLocked) {
                biometricHelper.startBiometricSettingsAuth(object : BiometricHelper.CallbackSettings {
                    override fun onAuthenticationSucceeded() {
                        sendToSettingFragment()
                    }

                    override fun onAuthenticationFailed() {
                        android.util.Log.e("Authentication", getString(R.string.text_authentication_failed))
                    }

                    override fun onAuthenticationError(errorCode: Int, errorMessage: CharSequence?) {
                        when (errorCode) {
                            BiometricPrompt.ERROR_USER_CANCELED -> android.util.Log.e(
                                "Authentication",
                                getString(R.string.text_authentication_cancel)
                            )
                            else -> android.util.Log.e(
                                "Authentication",
                                getString(R.string.text_authentication_error).format(errorMessage, errorCode)
                            )
                        }
                    }
                })
            } else {
                sendToSettingFragment()
            }
        }
    }

    private fun sendToSettingFragment() {
        try {
            findNavController().navigate(R.id.action_mainFragment_to_settingsFragment)
        } catch (_: Exception) {
        }
    }

    private fun vibratePaging() {
        VibrationHelper.trigger(VibrationHelper.Effect.PAGE)
    }

    private fun vibrateForWidget() {
        VibrationHelper.trigger(VibrationHelper.Effect.CLICK)
    }

    private fun showLongPressToast() = requireContext().showShortToast(getString(R.string.long_press_to_select_app))
    
    // Quick Menu Actions
    private fun navigateToInkOSSettings() {
        try {
            findNavController().navigate(R.id.action_mainFragment_to_settingsFragment)
        } catch (_: Exception) {
            // Fallback to direct navigation
            try {
                findNavController().navigate(R.id.settingsFragment)
            } catch (_: Exception) {}
        }
    }
    
    private fun toggleHomeLock() {
        val isLocked = prefs.homeLocked
        viewModel.setHomeLocked(!isLocked)
        VibrationHelper.trigger(VibrationHelper.Effect.CLICK)
    }
    
    private fun openSystemSettings() {
        try {
            val intent = Intent(Settings.ACTION_SETTINGS)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            requireContext().startActivity(intent)
        } catch (_: Exception) {
            navigateToInkOSSettings()
        }
    }
    
    private fun navigateToWallpaper() {
        try {
            findNavController().navigate(R.id.wallpaperFragment)
        } catch (_: Exception) {}
    }
    
    private fun navigateToLookFeel() {
        try {
            findNavController().navigate(
                R.id.settingsFragment,
                androidx.core.os.bundleOf("initialRoute" to "LookFeel")
            )
        } catch (_: Exception) {}
    }

    private fun navigateToAbout() {
        try {
            findNavController().navigate(
                R.id.settingsFragment,
                androidx.core.os.bundleOf("initialRoute" to "Support")
            )
        } catch (_: Exception) {}
    }
    
    private fun navigateToEditFavorites() {
        showAppList(AppDrawerFlag.EditFavorites, includeHiddenApps = true)
    }

    private fun copyFontToInternalStorage(uri: android.net.Uri): java.io.File? {
        val fileName = getFileName(uri) ?: "custom_font.ttf"
        val file = java.io.File(requireContext().filesDir, fileName)
        try {
            val inputStream = requireContext().contentResolver.openInputStream(uri)
            val outputStream = java.io.FileOutputStream(file)
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()
            return file
        } catch (e: Exception) { e.printStackTrace() }
        return null
    }

    private fun getFileName(uri: android.net.Uri): String? {
        var name: String? = null
        val cursor = requireContext().contentResolver.query(uri, null, null, null, null)
        cursor?.use { if (it.moveToFirst()) { val index = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME); if (index >= 0) name = it.getString(index) } }
        return name
    }
}
