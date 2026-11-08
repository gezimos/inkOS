package com.github.gezimos.inkos

import com.github.gezimos.inkos.data.AppListItem
import com.github.gezimos.inkos.data.Constants

@androidx.compose.runtime.Stable
data class AppsDrawerUiState(
    val appList: List<AppListItem> = emptyList(),
    val hiddenApps: List<AppListItem> = emptyList(),
    val folderedApps: List<AppListItem> = emptyList(),
    val azLetters: List<Char> = listOf('★') + ('A'..'Z').toList(),
    // New fields for AppsUI refactor
    val appsFont: Constants.FontFamily = Constants.FontFamily.System,
    val appsFontWeight: Int? = null,
    val appDrawerSize: Int = 0,
    val appDrawerGap: Int = Constants.DEFAULT_APP_DRAWER_GAP,
    val appDrawerAlignment: Int = 0,
    val allCapsApps: Boolean = false,
    val smallCapsApps: Boolean = false,
    val showNotificationBadge: Boolean = false,
    val notificationIndicatorStyle: Int = 0,
    val hapticFeedback: Boolean = false,

    val lockedApps: Set<String> = emptySet(),
    val newlyInstalledApps: Set<String> = emptySet(),
    val appTheme: Constants.Theme = Constants.Theme.Light,
    val appDrawerAzFilter: Boolean = false,
    val customFontPath: String? = null,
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
    val extendHomeAppsArea: Boolean = false,
    val textIslandsShape: Int = 0,
    val highlightStyle: Int = 0,
    val drawerShowIcons: Boolean = false,
    val iconSourceMode: Int = 0,
    val iconShape: Int = 0,
    val iconTintContrast: Int = 10,
    val selectedIconPackPackage: String = "",
    // Recents screen preferences
    val recentsDefaultView: Int = 0,
    val recentsUsageFilter: Int = 1,
    val recentsUsageUnit: Int = 0,
    val recentsUnitCost: Int = 10,
    val recentsUnitCurrencyChar: String = "$",
    val recentsUnitCoffeePrice: Int = 3,
    val recentsUnitEmojiChar: String = "☕",
    val appDrawerSortOrder: Int = 0,
    val privateSpaceApps: List<AppListItem> = emptyList(),
    val hasPrivateSpace: Boolean = false
)
