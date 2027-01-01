package com.github.gezimos.inkos.data.repository

import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.os.Build
import android.util.Log
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.github.gezimos.inkos.BuildConfig
import com.github.gezimos.inkos.R
import com.github.gezimos.inkos.data.APP_FOLDERS
import com.github.gezimos.inkos.data.AppListItem
import com.github.gezimos.inkos.data.Constants
import com.github.gezimos.inkos.data.Constants.AppDrawerFlag
import com.github.gezimos.inkos.data.Prefs
import com.github.gezimos.inkos.helper.apps.AppFolders
import com.github.gezimos.inkos.helper.system.getAppsList
import com.github.gezimos.inkos.helper.icon.IconUtility
import com.github.gezimos.inkos.helper.apps.PinnedShortcutUtility
import com.github.gezimos.inkos.helper.apps.ProfileManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
class AppsRepository(application: Application) {
    private val appContext: Context = application.applicationContext
    private val prefs = Prefs(appContext)

    /** Blacklisted package names loaded from res/xml/blacklist.xml. */
    private val blacklist: Set<String> by lazy {
        val packages = mutableSetOf<String>()
        try {
            val parser = appContext.resources.getXml(R.xml.blacklist)
            while (parser.next() != org.xmlpull.v1.XmlPullParser.END_DOCUMENT) {
                if (parser.eventType == org.xmlpull.v1.XmlPullParser.START_TAG && parser.name == "app") {
                    parser.getAttributeValue(null, "packageName")?.let { packages.add(it) }
                }
            }
            parser.close()
        } catch (_: Exception) {}
        packages
    }
    private val profileManager = ProfileManager(appContext)
    /** Cached private space user handle — queried once, updated on package changes. */
    @Volatile private var cachedPrivateSpaceUser: android.os.UserHandle? =
        try { profileManager.getPrivateSpaceUser() } catch (_: Exception) { null }

    private val coroutineScope = kotlinx.coroutines.CoroutineScope(
        kotlinx.coroutines.Dispatchers.Default +
        kotlinx.coroutines.SupervisorJob()
    )

    private val userManager by lazy {
        appContext.getSystemService(Context.USER_SERVICE) as android.os.UserManager
    }

    private val appListCacheFile by lazy { java.io.File(appContext.filesDir, "app_list_cache.json") }
    @Volatile private var persistedJson: String? = null

    // Profiles are stored by serial number because a UserHandle cannot be rebuilt from JSON.
    private data class CachedApp(
        val label: String,
        val pkg: String,
        val cls: String,
        val userSerial: Long,
        val customLabel: String,
        val shortcutId: String?
    )
    
    // ================================================================================
    // STATE FLOWS
    // ================================================================================
    
    private val _appList = MutableStateFlow<List<AppListItem>>(emptyList())
    val appList: StateFlow<List<AppListItem>> = _appList.asStateFlow()
    
    private val _hiddenAppsList = MutableStateFlow<List<AppListItem>>(emptyList())
    val hiddenAppsList: StateFlow<List<AppListItem>> = _hiddenAppsList.asStateFlow()
    
    private val _allAppsList = MutableStateFlow<List<AppListItem>>(emptyList())
    val allAppsList: StateFlow<List<AppListItem>> = _allAppsList.asStateFlow()
    
    private val refreshMutex = Mutex()

    private val _folderedApps = MutableStateFlow<List<AppListItem>>(emptyList())
    val folderedApps: StateFlow<List<AppListItem>> = _folderedApps.asStateFlow()

    private val _azLetters = MutableStateFlow<List<Char>>(listOf('★') + ('A'..'Z').toList())
    val azLetters: StateFlow<List<Char>> = _azLetters.asStateFlow()
    
    // Private space apps (separated from main list)
    private val _privateSpaceApps = MutableStateFlow<List<AppListItem>>(emptyList())
    val privateSpaceApps: StateFlow<List<AppListItem>> = _privateSpaceApps.asStateFlow()

    private val _hasPrivateSpace = MutableStateFlow(
        cachedPrivateSpaceUser != null && try { !profileManager.isPrivateSpaceLocked() } catch (_: Exception) { false }
    )
    val hasPrivateSpace: StateFlow<Boolean> = _hasPrivateSpace.asStateFlow()

    private val _iconCodes = MutableStateFlow<Map<String, String>>(emptyMap())
    val iconCodes: StateFlow<Map<String, String>> = _iconCodes.asStateFlow()
    
    // ================================================================================
    // PACKAGE INSTALL RECEIVER
    // ================================================================================
    
    private var packageInstallReceiver: PackageInstallReceiver? = null
    private var profileChangeReceiver: android.content.BroadcastReceiver? = null
    private inner class PackageInstallReceiver : android.content.BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val action = intent.action
            val packageName = intent.data?.schemeSpecificPart

            if (action != Intent.ACTION_PACKAGE_ADDED &&
                action != Intent.ACTION_PACKAGE_REPLACED &&
                action != Intent.ACTION_PACKAGE_REMOVED) {
                return
            }

            if (packageName.isNullOrEmpty()) {
                return
            }

            try {
                if (action == Intent.ACTION_PACKAGE_ADDED && !intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)) {
                    val newlyInstalled = prefs.newlyInstalledApps.toMutableSet()
                    newlyInstalled.add(packageName)
                    prefs.newlyInstalledApps = newlyInstalled
                } else if (action == Intent.ACTION_PACKAGE_REMOVED) {
                    // Remove from newly installed set when uninstalled
                    val newlyInstalled = prefs.newlyInstalledApps.toMutableSet()
                    newlyInstalled.remove(packageName)
                    prefs.newlyInstalledApps = newlyInstalled
                    // Clean up orphaned shortcut icon files
                    IconUtility.deleteShortcutIconsForPackage(context, packageName)
                    if (!intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)) {
                        AppFolders.removePackage(context, packageName)
                    }
                }

                // A reinstall or update can change the icon, so the stored one is no longer valid
                IconUtility.evictPackage(context, packageName)
                com.github.gezimos.inkos.helper.icon.IconPackUtility.forgetPack(packageName)

                onPackageChanged()
            } catch (e: Exception) {
                // Silently ignore errors
            }
        }
    }
    
    // ================================================================================
    // SHORTCUT CHANGE LISTENER
    // ================================================================================
    
    private var shortcutChangeCallback: LauncherApps.Callback? = null
    private inner class ShortcutChangeCallback : LauncherApps.Callback() {
        override fun onPackageRemoved(packageName: String?, user: android.os.UserHandle?) {
        }
        
        override fun onPackageAdded(packageName: String?, user: android.os.UserHandle?) {
        }
        
        override fun onPackageChanged(packageName: String?, user: android.os.UserHandle?) {
            try {
                this@AppsRepository.onPackageChanged()
            } catch (e: Exception) {
                Log.w("AppsRepository", "onPackageChanged callback failed", e)
            }
        }

        override fun onPackagesAvailable(
            packageNames: Array<out String>?,
            user: android.os.UserHandle?,
            replacing: Boolean
        ) {
            try {
                this@AppsRepository.onPackageChanged()
            } catch (e: Exception) {
                Log.w("AppsRepository", "onPackagesAvailable callback failed", e)
            }
        }

        override fun onPackagesUnavailable(
            packageNames: Array<out String>?,
            user: android.os.UserHandle?,
            replacing: Boolean
        ) {
            try {
                this@AppsRepository.onPackageChanged()
            } catch (e: Exception) {
                Log.w("AppsRepository", "onPackagesUnavailable callback failed", e)
            }
        }

        override fun onShortcutsChanged(
            packageName: String,
            shortcuts: MutableList<android.content.pm.ShortcutInfo>,
            user: android.os.UserHandle
        ) {
            Log.d("AppsRepository", "Shortcuts changed for $packageName: ${shortcuts.size} shortcuts")
            try {
                this@AppsRepository.onPackageChanged()
            } catch (e: Exception) {
                Log.w("AppsRepository", "onShortcutsChanged callback failed", e)
            }
        }
    }
    
    // ================================================================================
    // INITIALIZATION
    // ================================================================================
    
    init {
        coroutineScope.launch { loadCachedAppList() }

        coroutineScope.launch {
            prefs.preferenceChangeFlow.collect { key ->
                when {
                    key == "SELECTED_APP_SHORTCUTS" ||
                    key == "notifications_enabled" ||
                    key == Constants.PrefKeys.APP_DRAWER_SEARCH_ENABLED ||
                    key == "HIDDEN_APPS" ||
                    key == Constants.PrefKeys.HIDE_HOME_APPS ||
                    key == "HOME_APPS_NUM" ||
                    key == "PINNED_SHORTCUTS" ||
                    key == APP_FOLDERS ||
                    key.startsWith("app_alias_") -> {
                        refreshAppList(includeHiddenApps = false, flag = null)
                    }
                }
            }
        }
    }
    
    // The drawer would otherwise sit empty until the system finishes listing every installed app,
    // which takes about a second on a cold start. The stored list fills it immediately and the
    // fresh one replaces it as soon as it arrives.
    private fun loadCachedAppList() {
        try {
            if (_appList.value.isNotEmpty()) return
            if (!appListCacheFile.exists()) return
            val json = appListCacheFile.readText()
            if (json.isBlank()) return
            persistedJson = json
            val type = object : com.google.gson.reflect.TypeToken<List<CachedApp>>() {}.type
            val cached: List<CachedApp> = com.google.gson.Gson().fromJson(json, type) ?: return
            com.github.gezimos.inkos.data.AppInitials.configure(
                com.github.gezimos.inkos.helper.system.systemLocaleContext(appContext)
                    .resources.configuration.locales.get(0) ?: java.util.Locale.ENGLISH
            )
            val apps = cached.mapNotNull { entry ->
                val user = try {
                    userManager.getUserForSerialNumber(entry.userSerial)
                } catch (_: Exception) {
                    null
                } ?: return@mapNotNull null
                AppListItem(
                    activityLabel = entry.label,
                    activityPackage = entry.pkg,
                    activityClass = entry.cls,
                    user = user,
                    customLabel = entry.customLabel,
                    shortcutId = entry.shortcutId
                )
            }
            if (apps.isEmpty()) return
            if (_appList.value.isEmpty()) {
                _appList.value = apps
                _azLetters.value = computeAzLetters(apps)
            }
        } catch (e: Exception) {
            Log.w("AppsRepository", "Could not load cached app list", e)
        }
    }

    private fun persistAppList(apps: List<AppListItem>) {
        coroutineScope.launch {
            try {
                val cached = apps.map { app ->
                    CachedApp(
                        label = app.activityLabel,
                        pkg = app.activityPackage,
                        cls = app.activityClass,
                        userSerial = try {
                            userManager.getSerialNumberForUser(app.user)
                        } catch (_: Exception) {
                            0L
                        },
                        customLabel = app.customLabel,
                        shortcutId = app.shortcutId
                    )
                }
                val json = com.google.gson.Gson().toJson(cached)
                if (json == persistedJson) return@launch
                appListCacheFile.writeText(json)
                persistedJson = json
            } catch (e: Exception) {
                Log.w("AppsRepository", "Could not store app list", e)
            }
        }
    }

    // ================================================================================
    // PUBLIC API - PACKAGE RECEIVER
    // ================================================================================
    
    fun registerPackageReceiver(activity: android.app.Activity) {
        try {
            packageInstallReceiver = PackageInstallReceiver()
            val filter = android.content.IntentFilter().apply {
                addAction(Intent.ACTION_PACKAGE_ADDED)
                addAction(Intent.ACTION_PACKAGE_REPLACED)
                addAction(Intent.ACTION_PACKAGE_REMOVED)
                addDataScheme("package")
            }
            activity.registerReceiver(packageInstallReceiver, filter)
        } catch (_: Exception) {
            // Silently ignore registration errors
        }
        
        try {
            profileChangeReceiver = object : android.content.BroadcastReceiver() {
                override fun onReceive(context: Context, intent: Intent) {
                    onPackageChanged()
                }
            }
            val profileFilter = android.content.IntentFilter().apply {
                addAction(Intent.ACTION_PROFILE_AVAILABLE)
                addAction(Intent.ACTION_PROFILE_UNAVAILABLE)
            }
            activity.registerReceiver(profileChangeReceiver, profileFilter)
        } catch (_: Exception) {}

        // Register shortcut change listener (API 25+)
        registerShortcutChangeListener()
    }
    
    fun unregisterPackageReceiver(activity: android.app.Activity) {
        try {
            packageInstallReceiver?.let {
                activity.unregisterReceiver(it)
                packageInstallReceiver = null
            }
        } catch (_: Exception) {
            // Silently ignore unregistration errors
        }
        
        try {
            profileChangeReceiver?.let {
                activity.unregisterReceiver(it)
                profileChangeReceiver = null
            }
        } catch (_: Exception) {}

        // Unregister shortcut change listener
        unregisterShortcutChangeListener()
    }
    private fun registerShortcutChangeListener() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1) {
            try {
                val launcherApps = appContext.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps
                if (launcherApps != null && shortcutChangeCallback == null) {
                    shortcutChangeCallback = ShortcutChangeCallback()
                    launcherApps.registerCallback(shortcutChangeCallback)
                    Log.d("AppsRepository", "Shortcut change listener registered")
                }
            } catch (e: Exception) {
                Log.e("AppsRepository", "Failed to register shortcut change listener", e)
            }
        }
    }
    private fun unregisterShortcutChangeListener() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1) {
            try {
                val launcherApps = appContext.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps
                shortcutChangeCallback?.let {
                    launcherApps?.unregisterCallback(it)
                    shortcutChangeCallback = null
                    Log.d("AppsRepository", "Shortcut change listener unregistered")
                }
            } catch (e: Exception) {
                Log.e("AppsRepository", "Failed to unregister shortcut change listener", e)
            }
        }
    }
    
    fun onPackageChanged() {
        cachedPrivateSpaceUser = try { profileManager.getPrivateSpaceUser() } catch (_: Exception) { null }
        refreshAppList(includeHiddenApps = false, flag = null)
        if (prefs.hiddenApps.isNotEmpty()) refreshHiddenApps()
    }
    
    // ================================================================================
    // PUBLIC API - APP LIST MANAGEMENT
    // ================================================================================
    fun refreshAppList(includeHiddenApps: Boolean = false, flag: AppDrawerFlag? = null) {
        coroutineScope.launch {
            refreshMutex.withLock {
            try {
                com.github.gezimos.inkos.data.AppInitials.configure(
                    com.github.gezimos.inkos.helper.system.systemLocaleContext(appContext)
                        .resources.configuration.locales.get(0) ?: java.util.Locale.ENGLISH
                )
                // Get regular installed apps (including shortcuts)
                val apps = getAppsList(
                    appContext,
                    includeRegularApps = true,
                    includeHiddenApps = includeHiddenApps,
                    includeShortcuts = true
                )
                
                // Load custom labels for each app
                apps.forEach { app ->
                    val aliasKey = if (app.isShortcut) {
                        "app_alias_${app.activityPackage}_${app.shortcutId}"
                    } else {
                        "app_alias_${app.activityPackage}"
                    }
                    val customLabel = prefs.getAppAlias(aliasKey)
                    if (customLabel.isNotEmpty()) {
                        app.customLabel = customLabel
                    }
                }
                
                val hiddenAppsSet = prefs.hiddenApps
                
                val homeAppKeys: Set<String> = if (!includeHiddenApps && prefs.hideHomeApps && (flag == null || flag == AppDrawerFlag.LaunchApp)) {
                    (0 until prefs.homeAppsNum).mapNotNull { index ->
                        val homeApp = prefs.getHomeAppModel(index)
                        if (homeApp.activityPackage.isNotEmpty()) {
                            getAppKey(homeApp)
                        } else {
                            null
                        }
                    }.toSet()
                } else {
                    emptySet()
                }
                
                val filteredApps: MutableList<AppListItem> = if (includeHiddenApps) {
                    apps.filter { app ->
                        val key = getAppKey(app)
                        val isHomeApp = homeAppKeys.isNotEmpty() && homeAppKeys.contains(key)
                        !isHomeApp && isShortcutInSelection(app, key)
                    }.toMutableList()
                } else {
                    apps.filter { app ->
                        val key = getAppKey(app)
                        val regularKey = "${app.activityPackage}|${app.user.toString()}"
                        val isHidden = hiddenAppsSet.contains(key) ||
                            hiddenAppsSet.contains(regularKey) ||
                            hiddenAppsSet.contains(app.activityPackage)
                        val isHomeApp = homeAppKeys.contains(key)
                        !isHidden && !isHomeApp && isShortcutInSelection(app, key)
                    }.toMutableList()
                }
                

                // Filter blacklisted packages
                if (blacklist.isNotEmpty()) {
                    filteredApps.removeIf { app -> blacklist.contains(app.activityPackage) }
                }
                
                val pinnedShortcuts = PinnedShortcutUtility.getPinnedShortcutsAsAppItems(appContext)
                if (pinnedShortcuts.isNotEmpty()) {
                    val visiblePinnedShortcuts = pinnedShortcuts.filter { app ->
                        val key = getAppKey(app)
                        val isHidden = if (!includeHiddenApps) hiddenAppsSet.contains(key) else false
                        val isHomeApp = homeAppKeys.contains(key)
                        isShortcutInSelection(app, key) && !isHidden && !isHomeApp
                    }
                    Log.d("AppsRepository", "Adding ${visiblePinnedShortcuts.size} pinned shortcuts to app list (${pinnedShortcuts.size - visiblePinnedShortcuts.size} filtered out)")
                    filteredApps.addAll(visiblePinnedShortcuts)
                }

                val settingsItems = com.github.gezimos.inkos.helper.search.SettingsSearchHelper.getAll(appContext)
                if (settingsItems.isNotEmpty()) {
                    val visibleSettingsItems = settingsItems.filter { app ->
                        val key = getAppKey(app)
                        val isHidden = if (!includeHiddenApps) hiddenAppsSet.contains(key) else false
                        val isHomeApp = homeAppKeys.contains(key)
                        isShortcutInSelection(app, key) && !isHidden && !isHomeApp
                    }
                    filteredApps.addAll(visibleSettingsItems)
                }
                
                val privateSpaceUser = cachedPrivateSpaceUser
                val isUnlocked = privateSpaceUser != null &&
                    try { !profileManager.isPrivateSpaceLocked() } catch (_: Exception) { false }
                _hasPrivateSpace.value = isUnlocked

                val regularApps: MutableList<AppListItem>
                val psApps: List<AppListItem>
                if (privateSpaceUser != null) {
                    val (ps, regular) = filteredApps.partition { it.user == privateSpaceUser }
                    regularApps = regular.toMutableList()
                    psApps = if (isUnlocked) ps else emptyList()
                } else {
                    regularApps = filteredApps
                    psApps = emptyList()
                }

                val folders = AppFolders.all(appContext)
                val memberKeys = folders.flatMapTo(HashSet()) { it.apps }
                val (foldered, unfoldered) = if (memberKeys.isEmpty()) {
                    emptyList<AppListItem>() to regularApps
                } else {
                    regularApps.partition { memberKeys.contains(getAppKey(it)) }
                }
                val presentKeys = foldered.mapTo(HashSet()) { getAppKey(it) }
                val folderRows = folders
                    .filter { folder -> folder.apps.any { presentKeys.contains(it) } }
                    .map { folder ->
                        AppListItem(
                            activityLabel = folder.name,
                            activityPackage = folder.packageName,
                            activityClass = "",
                            user = android.os.Process.myUserHandle(),
                            customLabel = prefs.getAppAlias("app_alias_${folder.packageName}")
                        )
                    }
                    .filterNot { homeAppKeys.contains(getAppKey(it)) }

                // Update State
                if (!includeHiddenApps) {
                    val drawerApps = unfoldered + folderRows
                    _folderedApps.value = foldered
                    _appList.value = drawerApps
                    persistAppList(drawerApps)
                    _privateSpaceApps.value = psApps
                    _azLetters.value = computeAzLetters(drawerApps)
                } else {
                    _allAppsList.value = filteredApps + folderRows
                }
            } catch (e: Exception) {
                Log.e("AppsRepository", "Error refreshing app list", e)
            }
            }
        }
    }
    fun refreshHiddenApps() {
        val hidden = prefs.hiddenApps
        if (hidden.isEmpty()) {
            _hiddenAppsList.value = emptyList()
            return
        }
        coroutineScope.launch {
            try {
                val hiddenAppsList = getHiddenAppsList(hidden)
                _hiddenAppsList.value = hiddenAppsList
            } catch (e: Exception) {
                Log.e("AppsRepository", "Error refreshing hidden apps", e)
            }
        }
    }
    
    // ================================================================================
    // PUBLIC API - LAUNCH HELPERS
    // ================================================================================
    fun launchSyntheticOrSystemApp(
        context: Context, packageName: String, fragment: Fragment, shortcutId: String? = null
    ): Boolean {
        when {
            packageName == Constants.INTERNAL_SETTINGS -> {
                val action = shortcutId ?: return false
                com.github.gezimos.inkos.helper.search.SettingsSearchHelper.launch(context, action)
                return true
            }

            Constants.isAppFolder(packageName) -> {
                val id = AppFolders.idOf(packageName) ?: return true
                if (AppFolders.get(context, id) == null) return true
                try {
                    fragment.findNavController().navigate(
                        R.id.appsFragment,
                        bundleOf("flag" to AppDrawerFlag.AppFolder.toString(), "folderId" to id)
                    )
                } catch (e: Exception) {
                    Log.w("AppsRepository", "Could not open folder $id", e)
                }
                return true
            }

            packageName == BuildConfig.APPLICATION_ID && shortcutId != null -> {
                try {
                    when (shortcutId) {
                        Constants.INKOS_SHORTCUT_APP_DRAWER -> {
                            if (fragment.findNavController().currentDestination?.id == R.id.mainFragment) {
                                fragment.findNavController()
                                    .navigate(R.id.action_mainFragment_to_appListFragment)
                            } else {
                                fragment.findNavController().navigate(R.id.appListFragment)
                            }
                        }
                        Constants.INKOS_SHORTCUT_NOTIFICATIONS ->
                            fragment.findNavController().navigate(R.id.lettersFragment)
                        Constants.INKOS_SHORTCUT_SIMPLE_TRAY ->
                            fragment.findNavController().navigate(R.id.simpleTrayFragment)
                        Constants.INKOS_SHORTCUT_HUB ->
                            fragment.findNavController().navigate(R.id.hubFragment)
                        Constants.INKOS_SHORTCUT_RECENTS ->
                            fragment.findNavController().navigate(R.id.recentsFragment)
                        Constants.INKOS_SHORTCUT_WIDGETS ->
                            fragment.findNavController().navigate(R.id.widgetsFragment)
                        Constants.INKOS_SHORTCUT_SETTINGS ->
                            fragment.findNavController().navigate(R.id.settingsFragment)
                        else -> return false
                    }
                } catch (_: Exception) {
                    return false
                }
                return true
            }

            else -> return false
        }
    }
    
    // ================================================================================
    // HIDDEN APPS SECTION
    // ================================================================================
    private suspend fun getHiddenAppsList(hiddenAppsSet: Set<String>): List<AppListItem> {
        val hiddenApps = mutableListOf<AppListItem>()

        val allApps = getAppsList(appContext, includeRegularApps = true, includeHiddenApps = true, includeShortcuts = true)

        for (hiddenApp in hiddenAppsSet) {
            try {
                val parts = hiddenApp.split("|")
                val packageName = parts[0]
                
                val isAppShortcut = parts.size == 3 &&
                    !packageName.startsWith("com.inkos.")

                when {
                    isAppShortcut -> {
                        val shortcutId = parts[1]
                        val userHandleString = parts[2]
                        val app = allApps.find { item ->
                            item.activityPackage == packageName &&
                            item.shortcutId == shortcutId &&
                            item.user.toString() == userHandleString
                        }
                        
                        app?.let {
                            val customLabel = prefs.getAppAlias("app_alias_${it.activityPackage}_${it.shortcutId}")
                            if (customLabel.isNotEmpty()) {
                                it.customLabel = customLabel
                            }
                            hiddenApps.add(it)
                        }
                    }

                    else -> {
                        val app = if (parts.size > 1) {
                            allApps.find { item ->
                                item.activityPackage == packageName &&
                                item.shortcutId == null && // Regular app, not a shortcut
                                item.user.toString() == parts[1]
                            }
                        } else {
                            allApps.find { item ->
                                item.activityPackage == packageName &&
                                item.shortcutId == null // Regular app, not a shortcut
                            }
                        }

                        app?.let {
                            val customLabel = prefs.getAppAlias("app_alias_${it.activityPackage}")
                            if (customLabel.isNotEmpty()) {
                                it.customLabel = customLabel
                            }
                            hiddenApps.add(it)
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("AppsRepository", "Error processing hidden app: $hiddenApp", e)
                continue
            }
        }

        return hiddenApps
    }
    
    // ================================================================================
    // PINNED SHORTCUTS SECTION
    // ================================================================================
    fun isPinnedShortcut(app: AppListItem): Boolean {
        if (app.shortcutId == null) return false
        return PinnedShortcutUtility.isPinned(appContext, app)
    }
    fun unpinShortcut(app: AppListItem): Boolean {
        if (app.shortcutId == null) return false
        val removed = PinnedShortcutUtility.removePinnedShortcut(
            context = appContext,
            packageName = app.activityPackage,
            shortcutId = app.shortcutId,
            userHandle = app.user
        )
        if (removed) {
            prefs.notifyPinnedShortcutsChanged()
        }
        return removed
    }
    
    // ================================================================================
    // UTILITY METHODS
    // ================================================================================
    private fun getAppKey(app: AppListItem): String {
        return if (app.isShortcut && app.shortcutId != null) {
            "${app.activityPackage}|${app.shortcutId}|${app.user.toString()}"
        } else {
            "${app.activityPackage}|${app.user.toString()}"
        }
    }
    
    /** Whether a shortcut is selected for display (regular apps always true). */
    private fun isShortcutInSelection(app: AppListItem, key: String): Boolean = when {
        !app.isShortcut -> true
        else -> prefs.isAppShortcutSelected(appContext, key)
    }
    private fun computeAzLetters(apps: List<AppListItem>): List<Char> {
        return try {
            val present = BooleanArray(26)
            var hasOther = false
            for (app in apps) {
                val ch = app.normalizedFirstChar
                if (ch == null) hasOther = true else present[ch - 'A'] = true
            }
            val letters = mutableListOf<Char>()
            if (hasOther) letters.add('#')
            for (i in 0 until 26) if (present[i]) letters.add(('A' + i))
            listOf('★') + letters
        } catch (_: Exception) {
            listOf('★') + ('A'..'Z').toList()
        }
    }
    fun updateIconCodes(labels: List<String>, showIcons: Boolean) {
        coroutineScope.launch {
            try {
                if (showIcons && labels.isNotEmpty()) {
                    val codes = IconUtility.generateIconCodes(labels)
                    _iconCodes.value = codes
                } else {
                    _iconCodes.value = emptyMap()
                }
            } catch (e: Exception) {
                Log.e("AppsRepository", "Error computing icon codes", e)
                _iconCodes.value = emptyMap()
            }
        }
    }
    
    // ================================================================================
    // SINGLETON
    // ================================================================================
    
    companion object {
        @Volatile
        private var INSTANCE: AppsRepository? = null
        
        fun getInstance(application: Application): AppsRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: AppsRepository(application).also { INSTANCE = it }
            }
        }
    }
}
