package com.github.gezimos.inkos

import com.github.gezimos.inkos.data.ClockModule
import com.github.gezimos.inkos.data.Constants
import com.github.gezimos.inkos.data.HomeAppUiState
import com.github.gezimos.inkos.helper.time.CalendarEventsHelper

data class HomeUiState(
    val homeApps: List<HomeAppUiState> = emptyList(),
    val showDate: Boolean = true,
    val showDateBatteryCombo: Boolean = false,
    val showWeather: Boolean = false,
    val hideRowIcons: Boolean = false,
    val dateRowTwoLines: Boolean = false,
    val showDateRow: Boolean = true,
    val dateRowMode: Int = 0,
    val audioWidgetPosition: Int = 0,
    val audioWidgetStyle: Int = 0,
    val weatherText: String? = null,
    val weatherIcon: Int? = null,
    val showNotificationCount: Boolean = false,
    val notificationCountSource: Int = 0, // 0 = SimpleTray, 1 = Letters
    val screenTimeSplit: Int = 0,
    val showUnlockCount: Boolean = false,
    val screenTimeFormat: Int = 0,
    val totalUsagePeriod: Int = 0,
    val showQuote: Boolean = false,
    val showAmPm: Boolean = true,
    val showSecondClock: Boolean = false,
    val showClockSeconds: Boolean = false,
    val secondClockZone: String = "",
    val quoteText: String = "",
    val showAudioWidget: Boolean = false,
    val homeAppsNum: Int = 8,
    val homePagesNum: Int = 1,
    val homeAppsFit: Int = 0,
    val homeAppsColumns: Int = 1,
    val homeAppsColumnGap: Int = 32,
    val appTheme: Constants.Theme = Constants.Theme.Light,
    val textColor: Int = 0,
    val backgroundColor: Int = 0,
    val appsFont: Constants.FontFamily = Constants.FontFamily.System,
    val fontWeights: Map<String, Int> = emptyMap(),
    val clockFont: Constants.FontFamily = Constants.FontFamily.System,
    val quoteFont: Constants.FontFamily = Constants.FontFamily.System,
    val notificationsFont: Constants.FontFamily = Constants.FontFamily.System,
    val notificationFont: Constants.FontFamily = Constants.FontFamily.System,
    val statusFont: Constants.FontFamily = Constants.FontFamily.System,
    val lettersFont: Constants.FontFamily = Constants.FontFamily.System,
    val lettersTitleFont: Constants.FontFamily = Constants.FontFamily.System,
    val lettersTitle: String = "Letters",
    val lettersAlignment: Int = 0,
    val lettersTitleSize: Int = 36,
    val notificationsTextSize: Int = 18,
    val textPaddingSize: Int = 0,
    val appSize: Int = 0,
    val clockSize: Int = 0,
    val quoteSize: Int = 0,
    val settingsSize: Int = 16,
    val showStatusBar: Boolean = false,
    val showNavigationBar: Boolean = false,
    val backgroundOpacity: Int = 0,
    val dateText: String = "",
    val batteryText: String = "",
    val isCharging: Boolean = false,
    // New fields for HomeUI refactor
    val homeAlignment: Int = 0,
    val homeLayout: Int = com.github.gezimos.inkos.data.HomeLayout.CLASSIC,
    val clockAlignment: Int = 0,
    val dateAlignment: Int = 0,
    val dateGap: Int = 10,
    val quoteAlignment: Int = 0,
    val homeAppsYOffset: Int = 0,

    val bottomWidgetHeightPx: Int = 0,
    val screenHeightDp: Int = 0,
    val topWidgetMargin: Int = 0,
    val bottomWidgetMargin: Int = 0,
    val hideHomeApps: Boolean = false,
    val dateFont: Constants.FontFamily = Constants.FontFamily.System,
    val dateSize: Int = 0,
    val allCapsApps: Boolean = false,
    val smallCapsApps: Boolean = false,
    val showNotificationBadge: Boolean = false,
    val notificationIndicatorStyle: Int = 0,
    val hapticFeedback: Boolean = false,
    val vibrationScale: Int = 100,
    val pageIndicatorVisible: Boolean = false,
    val textIslands: Boolean = false,
    val textIslandsInverted: Boolean = false,
    val textIslandsShape: Int = 0,
    val highlightStyle: Int = 0,
    val showIcons: Boolean = false,
    val iconSourceMode: Int = 0,
    val iconShape: Int = 0,
    val iconTintContrast: Int = 10,
    val selectedIconPackPackage: String = "",
    // Notification Settings
    val pushNotificationsEnabled: Boolean = false,
    val showNotificationText: Boolean = false,
    val showMediaIndicator: Boolean = false,
    val showMediaName: Boolean = false,
    val showNotificationSenderName: Boolean = false,
    val showNotificationGroupName: Boolean = false,
    val showNotificationMessage: Boolean = false,
    val homeAppCharLimit: Int = 0,
    val clearConversationOnAppOpen: Boolean = false,
    val allowedBadgeNotificationApps: Set<String> = emptySet(),
    val allowedNotificationApps: Set<String> = emptySet(),
    val allowedSimpleTrayApps: Set<String> = emptySet(),
    // SimpleTray Settings
    val notificationsPerPage: Int = 3,
    val enableBottomNav: Boolean = true,
    val showBrightnessSlider: Boolean = true,
    // Extras Settings
    val einkRefreshEnabled: Boolean = false,
    val einkRefreshHomeButtonOnly: Boolean = false,
    val einkRefreshDelay: Int = 0,
    val useVolumeKeysForPages: Boolean = false,
    val selectedAppShortcuts: Set<String>? = null, // null means all selected by default
    val einkHelperMode: Int = 0,
    // Advanced Settings
    val homeLocked: Boolean = false,
    val settingsLocked: Boolean = false,
    val longPressAppInfoEnabled: Boolean = false,
    val homeReset: Boolean = false,
    val bottomSwipeDeadzone: Boolean = false,
    val extendHomeAppsArea: Boolean = false,
    val bottomWidgetType: String = "quote",
    val shortcutLeftIcon: Constants.ShortcutIcon = Constants.ShortcutIcon.Search,
    val shortcutLeftAction: Constants.Action = Constants.Action.Search,
    val shortcutRightIcon: Constants.ShortcutIcon = Constants.ShortcutIcon.Phone,
    val shortcutRightAction: Constants.Action = Constants.Action.OpenApp,
    val shortcutPageDots: Boolean = false,
    val shortcutHideOutline: Boolean = false,
    // Android AppWidget hosting
    val showAndroidWidget: Boolean = false,
    val androidWidgetId: Int = -1,
    val topWidgetId: Int = -1,
    val topWidgetHeight: Int = 120,
    val androidWidgetHeight: Int = 120,
    val androidWidgetMarginStart: Int = 0,
    val androidWidgetMarginEnd: Int = 0,
    // Gesture Settings
    val shortSwipeThresholdRatio: Float = 0f,
    val longSwipeThresholdRatio: Float = 0f,
    val doubleTapAction: Constants.Action = Constants.Action.Disabled,
    val clickClockAction: Constants.Action = Constants.Action.Disabled,
    val clickDateAction: Constants.Action = Constants.Action.Disabled,
    val longSwipeLeftAction: Constants.Action = Constants.Action.Disabled,
    val longSwipeRightAction: Constants.Action = Constants.Action.Disabled,
    val longSwipeUpAction: Constants.Action = Constants.Action.Disabled,
    val longSwipeDownAction: Constants.Action = Constants.Action.Disabled,
    val shortSwipeLeftAction: Constants.Action = Constants.Action.Disabled,
    val shortSwipeRightAction: Constants.Action = Constants.Action.Disabled,
    val shortSwipeUpAction: Constants.Action = Constants.Action.Disabled,
    val shortSwipeDownAction: Constants.Action = Constants.Action.Disabled,
    val quoteAction: Constants.Action = Constants.Action.Disabled,
    val edgeSwipeBackEnabled: Boolean = true,

    // D-pad & Keypad Settings
    val keyActions: Map<String, Constants.Action> = emptyMap(),
    // Bumped whenever an app is assigned to a gesture or key slot. The settings pages read those
    // app labels straight from prefs, so without this the state would dedupe and never recompose.
    val gestureAppsRevision: Int = 0,

    // Drawer Settings
    val appDrawerSize: Int = Constants.DEFAULT_APP_DRAWER_SIZE,
    val appDrawerGap: Int = Constants.DEFAULT_APP_DRAWER_GAP,
    val appDrawerAlignment: Int = 0, // 0: Left, 1: Center, 2: Right
    val appDrawerAzFilter: Boolean = false,
    val appDrawerSearchEnabled: Boolean = true,
    val appDrawerAutoLaunch: Boolean = true,
    val appDrawerAutoShowKeyboard: Boolean = false,
    val appDrawerSearchContactsEnabled: Boolean = false,
    val appDrawerSearchContactAccounts: Set<String>? = null,
    val appDrawerSearchWebEnabled: Boolean = false,
    val appDrawerSearchSettingsEnabled: Boolean = false,
    val appDrawerSearchMusicEnabled: Boolean = false,
    val appDrawerSearchFilesEnabled: Boolean = false,
    val appDrawerSearchHiddenAppsEnabled: Boolean = false,

    val labelnotificationsTextSize: Int = 0,
    val clockCustomFontPath: String? = null,
    val dateCustomFontPath: String? = null,
    val quoteCustomFontPath: String? = null,
    val notificationCustomFontPath: String? = null,
    val currentPage: Int = 0,
    
    // Runtime clock data (updated by ticker)
    val clockText: String = "",
    val amPmText: String = "",
    val is24Hour: Boolean = false,
    val dateFormatStyle: Int = 0,
    val clockMode: Int = 0,
    val clockModule: Int = 0,
    val showHomeApps: Boolean = true,
    val secondClockText: String = "",
    val secondAmPmText: String = "",
    // Events widget
    val eventsList: List<CalendarEventsHelper.CalendarEvent> = emptyList(),
    val eventsIndex: Int = 0,
    val hasCalendarPermission: Boolean = false,
    val eventsHideControls: Boolean = false,
    val maxHomeAppsYOffset: Int = Constants.MAX_HOME_APPS_Y_OFFSET
) {
    val effectiveClockStyle: Int get() = ClockModule.effectiveStyle(clockModule)
    val hasClock: Boolean get() = ClockModule.hasClock(clockModule)
    val dateStyle: com.github.gezimos.inkos.data.DateStyle get() = com.github.gezimos.inkos.data.DateStyle.of(showDateRow, dateRowTwoLines, dateRowMode)
}

/**
 * Separate clock state so the 60-second ticker doesn't mutate the 140-field HomeUiState,
 * avoiding unnecessary recompositions in settings/drawer that observe HomeUiState.
 */
data class ClockState(
    val clockText: String = "",
    val amPmText: String = "",
    val is24Hour: Boolean = false,
    val secondClockText: String = "",
    val secondAmPmText: String = ""
)

fun homePaging(count: Int, pagesSetting: Int, fit: Int): Pair<Int, Int> {
    val n = count.coerceAtLeast(1)
    val wanted = if (pagesSetting > 0) (n + pagesSetting - 1) / pagesSetting else n
    val perPage = if (fit > 0) minOf(wanted, fit) else wanted
    val pages = (n + perPage - 1) / perPage
    return perPage to if (pagesSetting > 0 && perPage == wanted) maxOf(pagesSetting, pages) else pages
}

fun HomeUiState.effectiveHomePages(): Int = homePaging(homeApps.size, homePagesNum, homeAppsFit).second
