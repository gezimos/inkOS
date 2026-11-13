package com.github.gezimos.inkos.ui.drawer

import android.content.Intent
import android.os.Bundle
import android.os.Vibrator
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import com.github.gezimos.inkos.ui.common.inkOsSafeDrawingPadding
import com.github.gezimos.inkos.ui.common.pageBackground
import com.github.gezimos.inkos.ui.common.textShadow
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.github.gezimos.common.hideKeyboard
import com.github.gezimos.common.isSystemApp
import com.github.gezimos.common.showShortToast
import com.github.gezimos.inkos.BuildConfig
import com.github.gezimos.inkos.MainViewModel
import com.github.gezimos.inkos.R
import com.github.gezimos.inkos.data.AppListItem
import com.github.gezimos.inkos.data.Constants
import com.github.gezimos.inkos.data.Prefs
import com.github.gezimos.inkos.helper.apps.AppFolders
import com.github.gezimos.inkos.helper.ui.EditModeHelper
import com.github.gezimos.inkos.helper.system.getHexForOpacity
import com.github.gezimos.inkos.helper.system.openAppInfo
import com.github.gezimos.inkos.style.SettingsTheme
import com.github.gezimos.inkos.style.Theme
import com.github.gezimos.inkos.style.rememberScreenScale
import com.github.gezimos.inkos.style.scaled
import com.github.gezimos.inkos.ui.drawer.AZSidebar
import com.github.gezimos.inkos.ui.drawer.AppsDrawerLayout
import com.github.gezimos.inkos.ui.home.EditModeOverlay
import com.github.gezimos.inkos.ui.common.NavHelper
import com.github.gezimos.inkos.helper.search.SearchHelper
import com.github.gezimos.inkos.ui.common.gestureHelper
import com.github.gezimos.inkos.ui.dialogs.ComposeDialogManager
import androidx.core.net.toUri
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

class AppsFragment : Fragment(), com.github.gezimos.inkos.ui.common.TranslucentPage {

    override fun isTranslucent(): Boolean = ::flag.isInitialized && (flag == Constants.AppDrawerFlag.LaunchApp || flag == Constants.AppDrawerFlag.AppFolder)


    private lateinit var prefs: Prefs
    private lateinit var viewModel: MainViewModel
    private lateinit var flag: Constants.AppDrawerFlag
    private val dialogManager: ComposeDialogManager by lazy {
        ComposeDialogManager(requireContext(), requireActivity())
    }
    private var appPosition: Int = 0
    private var currentSearchQuery: String = ""
    private var showSearchArg: Boolean = false
    private var searchMode: Int = -1 // -1=normal, 0=search (forces search bar + keyboard), 1=contacts (pre-loads all contacts)
    private var folderId: String? = null

    private var pendingUninstallPackage: String? = null
    private val uninstallLauncher =
        registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()) {
            pendingUninstallPackage?.let {
                viewModel.refreshAppListAfterUninstall(includeHiddenApps = false)
                pendingUninstallPackage = null
            }
        }

    val folderPickerLauncher =
        registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.OpenDocumentTree()) { uri ->
            uri?.let {
                requireContext().contentResolver.takePersistableUriPermission(
                    it, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
        }

    private val contactsPermissionLauncher =
        registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) viewModel.setAppDrawerSearchContactsEnabled(true)
        }

    private val audioPermissionLauncher =
        registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) viewModel.setAppDrawerSearchMusicEnabled(true)
        }

    private fun showDrawerSettings() {
        EditModeHelper.showAppDrawerSettings(
            requireContext(), this, prefs, { }, folderPickerLauncher,
            contactsPermissionLauncher, audioPermissionLauncher
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel = ViewModelProvider(requireActivity())[MainViewModel::class.java]
        prefs = viewModel.getPrefs()

        val flagString = arguments?.getString("flag", Constants.AppDrawerFlag.LaunchApp.toString())
            ?: Constants.AppDrawerFlag.LaunchApp.toString()
        flag = Constants.AppDrawerFlag.valueOf(flagString)
        appPosition = arguments?.getInt("n", 0) ?: 0
        showSearchArg = arguments?.getBoolean("showSearch", false) ?: false
        searchMode = arguments?.getInt("searchMode", -1) ?: -1
        folderId = arguments?.getString("folderId")

        val includeHidden = flag == Constants.AppDrawerFlag.SetHomeApp || flag == Constants.AppDrawerFlag.HiddenApps || flag == Constants.AppDrawerFlag.EditFavorites || flag == Constants.AppDrawerFlag.EditHiddenApps

        if (includeHidden || flag == Constants.AppDrawerFlag.HiddenApps) {
            viewModel.getAppList(includeHiddenApps = includeHidden, flag = flag)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val fragment = this
        val ctx = requireContext()

        val backgroundColor = getHexForOpacity(ctx)
        val root = android.widget.FrameLayout(ctx).apply {
            if (!isTranslucent()) setBackgroundColor(backgroundColor)
            clipToPadding = false
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val composeView = ComposeView(ctx).apply {
            setViewCompositionStrategy(androidx.compose.ui.platform.ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                val context = LocalContext.current
                val density = LocalDensity.current
                remember {
                    try { context.getSystemService(Vibrator::class.java) } catch (_: Exception) { null }
                }
                
                // Consolidated ViewModel state
                val appsDrawer by viewModel.appsDrawerUiState.collectAsState()
                val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
                
                LaunchedEffect(Unit) {
                    if (appsDrawer.appList.isEmpty()) {
                        viewModel.getAppList(includeHiddenApps = false, flag = flag)
                    }
                    if ((flag == Constants.AppDrawerFlag.HiddenApps || flag == Constants.AppDrawerFlag.EditHiddenApps) && appsDrawer.hiddenApps.isEmpty()) {
                        viewModel.getHiddenApps()
                    }
                }

                val folderKeys = remember(appsDrawer.folderedApps, appsDrawer.appList) {
                    folderId?.let { AppFolders.get(context, it)?.apps?.toSet() }.orEmpty()
                }
                val baseAppList = when (flag) {
                    Constants.AppDrawerFlag.HiddenApps -> appsDrawer.hiddenApps
                    Constants.AppDrawerFlag.EditHiddenApps -> appsDrawer.appList + appsDrawer.hiddenApps
                    Constants.AppDrawerFlag.EditOnlineApps -> appsDrawer.appList
                        .filter { it.shortcutId == null && !Constants.isAppFolder(it.activityPackage) && !it.activityPackage.startsWith("com.inkos.") && !it.activityPackage.startsWith("app.inkos") }
                        .distinctBy { it.activityPackage }
                    Constants.AppDrawerFlag.AppFolder -> appsDrawer.folderedApps.filter { AppFolders.keyOf(it) in folderKeys }
                    Constants.AppDrawerFlag.EditAppFolder -> appsDrawer.appList.filter { AppFolders.isEligible(it) } +
                        appsDrawer.folderedApps.filter { AppFolders.keyOf(it) in folderKeys }
                    else -> appsDrawer.appList
                }
                val appsForDrawer = remember(baseAppList, flag) {
                    baseAppList
                }
                
                val state = remember {
                    AppsDrawerState(
                        flag = flag,
                        position = appPosition,
                        apps = appsForDrawer
                    ).also {
                        if (searchMode >= 0) {
                            it.searchEnabled = true
                        }
                    }
                }
                
                LaunchedEffect(flag) {
                    if (flag == Constants.AppDrawerFlag.EditFavorites) {
                        state.selectedFavorites.clear()
                        val homeAppsCount = prefs.homeAppsNum
                        for (i in 0 until homeAppsCount) {
                            val homeApp = prefs.getHomeAppModel(i)
                            if (homeApp.activityPackage.isNotEmpty()) {
                                state.selectedFavorites.add(homeApp)
                            }
                        }
                    }
                }

                // Initialize hidden-apps selection once the full app list is available
                var hiddenInitialized by remember { mutableStateOf(false) }
                LaunchedEffect(flag, appsForDrawer) {
                    if (flag == Constants.AppDrawerFlag.EditHiddenApps && !hiddenInitialized && appsForDrawer.isNotEmpty()) {
                        val hiddenSet = prefs.hiddenApps
                        state.selectedHidden.clear()
                        appsForDrawer.forEach { app ->
                            val key = if (app.shortcutId != null) {
                                "${app.activityPackage}|${app.shortcutId}|${app.user}"
                            } else {
                                "${app.activityPackage}|${app.user}"
                            }
                            val matched = hiddenSet.contains(key) ||
                                hiddenSet.contains(app.activityPackage) ||
                                hiddenSet.contains("${app.activityPackage}|${app.user}")
                            if (matched) state.selectedHidden.add(app)
                        }
                        hiddenInitialized = true
                    }
                    if (flag == Constants.AppDrawerFlag.EditOnlineApps && !hiddenInitialized && appsForDrawer.isNotEmpty()) {
                        val onlineSet = prefs.screenTimeOnlineApps
                        state.selectedHidden.clear()
                        appsForDrawer.forEach { app -> if (app.activityPackage in onlineSet) state.selectedHidden.add(app) }
                        hiddenInitialized = true
                    }
                }
                
                var folderInitialized by remember { mutableStateOf(false) }
                LaunchedEffect(flag, appsForDrawer) {
                    if (flag == Constants.AppDrawerFlag.EditAppFolder && !folderInitialized && appsForDrawer.isNotEmpty()) {
                        state.selectedFolderApps.clear()
                        state.selectedFolderApps.addAll(appsForDrawer.filter { AppFolders.keyOf(it) in folderKeys })
                        folderInitialized = true
                    }
                }

                LaunchedEffect(flag, folderKeys, appsDrawer.appList) {
                    val folder = folderId?.let { AppFolders.get(context, it) }
                    if (folder != null) {
                        state.folderTitle = prefs.getAppAlias("app_alias_${folder.packageName}").ifEmpty { folder.name }
                    } else if (flag == Constants.AppDrawerFlag.AppFolder) {
                        findNavController().popBackStack()
                    }
                }

                // Disable search for SetHomeApp/EditFavorites
                LaunchedEffect(appsDrawer.appDrawerSearchEnabled, flag) {
                    state.searchEnabled = (appsDrawer.appDrawerSearchEnabled || searchMode >= 0) && flag != Constants.AppDrawerFlag.SetHomeApp && flag != Constants.AppDrawerFlag.EditFavorites && flag != Constants.AppDrawerFlag.EditHiddenApps && flag != Constants.AppDrawerFlag.EditOnlineApps && !state.isAppFolderMode && !state.isEditAppFolderMode
                }
                
                LaunchedEffect(state.showRenameOverlay) {
                    val act = context as? com.github.gezimos.inkos.MainActivity
                    act?.suppressKeyForwarding = state.showRenameOverlay
                }
                
                LaunchedEffect(appsForDrawer) {
                    state.apps = appsForDrawer
                }
                
                LaunchedEffect(Unit) {
                    try {
                        viewModel.typedCharEvents.collect { ch ->
                            if (state.searchEnabled) {
                                state.searchQuery = SearchHelper.appendCharToSearch(state.searchQuery, ch)
                            }
                        }
                    } catch (_: Exception) {}
                }

                LaunchedEffect(Unit) {
                    try {
                        viewModel.backspaceEvents.collect {
                            if (state.searchEnabled && state.searchQuery.text.isNotEmpty()) {
                                state.searchQuery = SearchHelper.backspaceSearch(state.searchQuery)
                            }
                        }
                    } catch (_: Exception) {}
                }
                
                var containerSize by remember { mutableStateOf(IntSize.Zero) }

                // Use persisted cache for instant rendering
                val usesCachedPageSize = flag == Constants.AppDrawerFlag.LaunchApp
                val cachedAppsPerPage = if (usesCachedPageSize) viewModel.getCachedAppsPerPage() else null
                var isCalculated by remember {
                    mutableStateOf(cachedAppsPerPage != null)
                }

                if (cachedAppsPerPage != null) {
                    if (state.appsPerPage != cachedAppsPerPage) {
                        state.appsPerPage = cachedAppsPerPage
                    }
                    if (!isCalculated) {
                        isCalculated = true
                    }
                }

                val iconTextMeasurer = rememberTextMeasurer()
                val iconTypefaceNullable = remember(appsDrawer.appsFont, appsDrawer.customFontPath, appsDrawer.appsFontWeight) {
                    try { appsDrawer.appsFont.getFont(context, appsDrawer.customFontPath, appsDrawer.appsFontWeight) } catch (_: Exception) { null }
                }
                val iconFontFamily = remember(iconTypefaceNullable) {
                    if (iconTypefaceNullable != null) FontFamily(iconTypefaceNullable) else FontFamily.Default
                }
                val drawerScreenScale = rememberScreenScale()
                val iconSizePx = remember(appsDrawer.appDrawerSize, iconFontFamily, iconTextMeasurer, drawerScreenScale) {
                    try {
                        iconTextMeasurer.measure(
                            text = AnnotatedString("Ag"),
                            style = TextStyle(fontSize = appsDrawer.appDrawerSize.sp.scaled(drawerScreenScale), fontFamily = iconFontFamily)
                        ).size.height.coerceAtLeast(1)
                    } catch (_: Exception) {
                        with(density) { appsDrawer.appDrawerSize.dp.scaled(drawerScreenScale).toPx().toInt() }.coerceAtLeast(1)
                    }
                }

                run {
                    val gapPx = remember(appsDrawer.appDrawerGap, density) {
                        try { with(density) { appsDrawer.appDrawerGap.dp.roundToPx() } } catch (_: Exception) { 0 }
                    }.coerceAtLeast(0)
                    val rowTextHeightPx = iconSizePx
                    val rowHeightPx = remember(rowTextHeightPx, gapPx) {
                        (rowTextHeightPx + (gapPx * 2)).coerceAtLeast(1)
                    }
                    val headerRows = remember(appsDrawer.appDrawerSearchEnabled, state.searchEnabled, state.isHiddenAppsMode, flag) {
                        var rows = 0
                        if (flag == Constants.AppDrawerFlag.SetHomeApp || flag == Constants.AppDrawerFlag.HiddenApps || flag == Constants.AppDrawerFlag.EditFavorites || flag == Constants.AppDrawerFlag.EditHiddenApps || flag == Constants.AppDrawerFlag.EditOnlineApps || state.isAppFolderMode || state.isEditAppFolderMode) {
                            rows++
                        }
                        if (!state.isHiddenAppsMode && state.searchEnabled) {
                            rows++
                        }
                        rows
                    }
                    val appsPerPageCalculated = remember(containerSize.height, rowHeightPx, headerRows) {
                        val h = containerSize.height
                        if (h <= 0) 1
                        else {
                            val headerHeight = headerRows * rowHeightPx
                            val available = (h - headerHeight - rowHeightPx).coerceAtLeast(rowHeightPx)
                            (available / rowHeightPx).coerceAtLeast(1)
                        }
                    }
                    LaunchedEffect(appsPerPageCalculated, containerSize.height) {
                        if (containerSize.height > 0) {
                            if (state.appsPerPage != appsPerPageCalculated) state.appsPerPage = appsPerPageCalculated
                            if (usesCachedPageSize) viewModel.cacheAppsPerPage(appsPerPageCalculated)
                            isCalculated = true
                        } else if (cachedAppsPerPage == null) {
                            isCalculated = false
                        }
                    }
                }
                
                val usageStatsMap by viewModel.appUsageStats.collectAsState()

                val sortedApps by remember {
                    derivedStateOf {
                        if (state.isEditFavoritesMode) {
                            val favSet = state.selectedFavorites.map { it.activityPackage to it.activityClass }.toSet()
                            val remaining = state.apps.filter { app ->
                                (app.activityPackage to app.activityClass) !in favSet
                            }.sorted()
                            state.selectedFavorites.toList() + remaining
                        } else if (state.isCheckListMode) {
                            val (checked, unchecked) = state.apps.partition { app ->
                                state.selectedHidden.any { it.activityPackage == app.activityPackage && it.activityClass == app.activityClass }
                            }
                            checked.sorted() + unchecked.sorted()
                        } else if (state.isEditAppFolderMode) {
                            val checkedKeys = state.selectedFolderApps.mapTo(HashSet()) { AppFolders.keyOf(it) }
                            val (checked, unchecked) = state.apps.partition { AppFolders.keyOf(it) in checkedKeys }
                            checked.sorted() + unchecked.sorted()
                        } else {
                            val (folderRows, apps) = state.apps.partition { Constants.isAppFolder(it.activityPackage) }
                            when (appsDrawer.appDrawerSortOrder) {
                                1 -> { // Most Used
                                    if (usageStatsMap.isEmpty()) state.apps.sorted()
                                    else {
                                        val isInkOS = { app: AppListItem -> app.activityPackage == BuildConfig.APPLICATION_ID }
                                        val (withStats, noStats) = apps.partition { !isInkOS(it) && usageStatsMap.containsKey(it.activityPackage) }
                                        withStats.sortedByDescending { usageStatsMap[it.activityPackage]!!.second } + noStats.sorted() + folderRows.sorted()
                                    }
                                }
                                2 -> { // Last Used
                                    if (usageStatsMap.isEmpty()) state.apps.sorted()
                                    else {
                                        val isInkOS = { app: AppListItem -> app.activityPackage == BuildConfig.APPLICATION_ID }
                                        val (withStats, noStats) = apps.partition { !isInkOS(it) && usageStatsMap.containsKey(it.activityPackage) }
                                        withStats.sortedByDescending { usageStatsMap[it.activityPackage]!!.first } + noStats.sorted() + folderRows.sorted()
                                    }
                                }
                                else -> state.apps.sorted() // Alphabetical
                            }
                        }
                    }
                }
                

                var searchVersion by remember { mutableIntStateOf(0) }
                LaunchedEffect(state.searchQuery.text) { searchVersion++; currentSearchQuery = state.searchQuery.text }
                val musicCache = remember(appsDrawer.appDrawerSearchMusicEnabled) { android.util.LruCache<String, List<AppListItem>>(16) }
                val fileCache = remember(appsDrawer.appDrawerSearchFilesEnabled) { android.util.LruCache<String, List<AppListItem>>(16) }
                var allContacts by remember { mutableStateOf<List<AppListItem>>(emptyList()) }
                LaunchedEffect(appsDrawer.appDrawerSearchContactsEnabled, appsDrawer.appDrawerSearchContactAccounts) {
                    if (appsDrawer.appDrawerSearchContactsEnabled) {
                        allContacts = withContext(Dispatchers.IO) {
                            if (com.github.gezimos.inkos.helper.search.ContactsHelper.hasContactsPermission(requireContext())) {
                                com.github.gezimos.inkos.helper.search.ContactsHelper.searchContacts(requireContext(), "", listAll = true, allowedAccounts = appsDrawer.appDrawerSearchContactAccounts)
                                    .map { com.github.gezimos.inkos.helper.search.ContactsHelper.convertToAppListItem(it) }
                            } else emptyList()
                        }
                    } else {
                        allContacts = emptyList()
                    }
                }

                var musicSearchResults by remember { mutableStateOf<List<AppListItem>>(emptyList()) }
                var fileSearchResults by remember { mutableStateOf<List<AppListItem>>(emptyList()) }
                var asyncSearchDone by remember { mutableStateOf(true) }
                val settingsSearchResults by remember {
                    derivedStateOf {
                        val q = state.searchQuery.text.lowercase()
                        if (q.isBlank() || !appsDrawer.appDrawerSearchSettingsEnabled) emptyList()
                        else com.github.gezimos.inkos.helper.search.SettingsSearchHelper.search(requireContext(), q)
                    }
                }
                LaunchedEffect(state.searchQuery.text) {
                    // Music, files and their caches match literally, so normalize case here
                    val query = state.searchQuery.text.lowercase()
                    val version = searchVersion

                    val wantMusic = query.isNotBlank() && appsDrawer.appDrawerSearchMusicEnabled
                    val wantFiles = query.isNotBlank() && appsDrawer.appDrawerSearchFilesEnabled

                    if (!wantMusic && !wantFiles) {
                        if (musicSearchResults.isNotEmpty()) musicSearchResults = emptyList()
                        if (fileSearchResults.isNotEmpty()) fileSearchResults = emptyList()
                        asyncSearchDone = true
                        return@LaunchedEffect
                    }
                    asyncSearchDone = false

                    val cachedMusic = if (wantMusic) musicCache.get(query) else emptyList()
                    val cachedFiles = if (wantFiles) fileCache.get(query) else emptyList()
                    if (cachedMusic != null && cachedFiles != null) {
                        musicSearchResults = cachedMusic
                        fileSearchResults = cachedFiles
                        asyncSearchDone = true
                        return@LaunchedEffect
                    }

                    delay(if (wantFiles && cachedFiles == null) 200L else 100L)
                    if (version != searchVersion) return@LaunchedEffect

                    val musicDeferred: Deferred<List<AppListItem>>? = if (wantMusic && cachedMusic == null) {
                        async(Dispatchers.IO) {
                            if (com.github.gezimos.inkos.helper.search.MusicSearchHelper.hasAudioPermission(requireContext())) {
                                com.github.gezimos.inkos.helper.search.MusicSearchHelper.search(requireContext(), query)
                            } else emptyList()
                        }
                    } else null

                    val filesDeferred: Deferred<List<AppListItem>>? = if (wantFiles && cachedFiles == null) {
                        async(Dispatchers.IO) {
                            withTimeoutOrNull(2000) {
                                if (com.github.gezimos.inkos.helper.search.FileSearchHelper.hasFolderAccess(requireContext())) {
                                    com.github.gezimos.inkos.helper.search.FileSearchHelper.search(requireContext(), query)
                                } else emptyList()
                            } ?: emptyList()
                        }
                    } else null

                    val music = cachedMusic ?: musicDeferred?.await() ?: emptyList()
                    val files = cachedFiles ?: filesDeferred?.await() ?: emptyList()

                    if (version != searchVersion) return@LaunchedEffect

                    if (cachedMusic == null) musicCache.put(query, music)
                    if (cachedFiles == null) fileCache.put(query, files)

                    musicSearchResults = music
                    fileSearchResults = files
                    asyncSearchDone = true
                }

                val filteredApps by remember {
                    derivedStateOf {
                        val query = state.searchQuery.text
                        val isSearchActive = query.isNotBlank() && !state.isHiddenAppsMode && state.azFilterLetter == null

                        if (state.privateSpaceFilter) {
                            appsDrawer.privateSpaceApps.sorted()
                        } else if (state.isHiddenAppsMode) {
                            sortedApps
                        } else if (state.azFilterLetter != null) {
                            val filterChar = state.azFilterLetter!!
                            sortedApps.filter { app ->
                                if (filterChar == '#') app.normalizedFirstChar == null
                                else app.normalizedFirstChar == filterChar
                            }
                        } else if (!isSearchActive) {
                            sortedApps
                        } else {
                            buildList {
                                val normalizedQuery = SearchHelper.normalizeString(query)
                                val ctx = requireContext()
                                val scored = ArrayList<Pair<AppListItem, Int>>()

                                // A digits-only query means the keypad sent numbers rather than
                                // letters, so score it as T9. No toggle: it only ever adds matches.
                                val t9Active = com.github.gezimos.inkos.helper.search.T9Helper.isT9Query(normalizedQuery)

                                fun scoreApp(app: AppListItem): Int {
                                    val aliasScore = SearchHelper.scorePreNormalized(app.normalizedLabel, normalizedQuery, 100, app.label)
                                    val origScore = app.normalizedOriginalLabel?.let {
                                        SearchHelper.scorePreNormalized(it, normalizedQuery, 100, app.activityLabel)
                                    } ?: 0
                                    val t9Score = if (t9Active) {
                                        com.github.gezimos.inkos.helper.search.T9Helper.score(app.normalizedLabel, normalizedQuery, 100)
                                    } else 0
                                    return maxOf(aliasScore, origScore, t9Score)
                                }

                                for (app in sortedApps) {
                                    var score = scoreApp(app)
                                    if (score > 0) {
                                        score += SearchHelper.getFrequencyBoost(ctx, normalizedQuery, app.activityPackage)
                                        scored.add(app to score)
                                    }
                                }
                                if (!state.isAppFolderMode) {
                                    for (app in appsDrawer.folderedApps) {
                                        var score = scoreApp(app)
                                        if (score > 0) {
                                            score += SearchHelper.getFrequencyBoost(ctx, normalizedQuery, app.activityPackage)
                                            scored.add(app to score)
                                        }
                                    }
                                }
                                if (appsDrawer.appDrawerSearchHiddenAppsEnabled) {
                                    for (app in appsDrawer.hiddenApps) {
                                        var score = scoreApp(app)
                                        if (score > 0) {
                                            score += SearchHelper.getFrequencyBoost(ctx, normalizedQuery, app.activityPackage)
                                            scored.add(app to score)
                                        }
                                    }
                                }

                                val contactScored = ArrayList<Pair<AppListItem, Int>>()
                                for (app in allContacts) {
                                    var score = SearchHelper.scorePreNormalized(app.normalizedLabel, normalizedQuery, 75, app.label)
                                    if (t9Active) {
                                        val t9 = com.github.gezimos.inkos.helper.search.T9Helper.score(app.normalizedLabel, normalizedQuery, 75)
                                        if (t9 > score) score = t9
                                    }
                                    if (score > 0) contactScored.add(app to score)
                                }
                                contactScored.sortByDescending { it.second }
                                for (i in 0 until contactScored.size.coerceAtMost(10)) {
                                    scored.add(contactScored[i])
                                }

                                for ((index, app) in settingsSearchResults.withIndex()) {
                                    scored.add(app to (45 - index))
                                }

                                for (app in musicSearchResults) {
                                    val score = SearchHelper.scoreStrict(app.normalizedLabel, normalizedQuery, 40)
                                    if (score > 0) scored.add(app to score)
                                }

                                for (app in fileSearchResults) {
                                    val score = SearchHelper.scoreStrict(app.normalizedLabel, normalizedQuery, 40)
                                    if (score > 0) scored.add(app to score)
                                }

                                scored.sortByDescending { it.second }
                                for ((app, _) in scored) add(app)

                                if (appsDrawer.appDrawerSearchWebEnabled) {
                                    add(SearchHelper.createWebSearchItem(ctx, query))
                                }
                            }
                        }
                    }
                }
                
                val appsWithSeparators by remember {
                    derivedStateOf {
                        val showSeparators = (flag == Constants.AppDrawerFlag.SetHomeApp || flag == Constants.AppDrawerFlag.EditFavorites)
                            && state.azFilterLetter == null
                            && state.searchQuery.text.isBlank()
                            && !state.privateSpaceFilter
                        if (showSeparators) {
                            val u = android.os.Process.myUserHandle()
                            val separators = listOf(
                                AppListItem(activityLabel = " ", activityPackage = Constants.SEPARATOR_EMPTY, activityClass = "", user = u, customLabel = context.getString(R.string.separator_empty)),
                                AppListItem(activityLabel = "\u2014", activityPackage = Constants.SEPARATOR_EM_DASH, activityClass = "", user = u, customLabel = context.getString(R.string.separator_em_dash)),
                                AppListItem(activityLabel = "\u00B7 \u00B7 \u00B7", activityPackage = Constants.SEPARATOR_DOTS, activityClass = "", user = u, customLabel = context.getString(R.string.separator_dots))
                            )
                            val selectedPkgs = state.selectedFavorites.map { it.activityPackage }.toSet()
                            filteredApps + separators.filter { it.activityPackage !in selectedPkgs }
                        } else filteredApps
                    }
                }

                var profileSwitchedThisGesture by remember { mutableStateOf(false) }
                val totalPages by remember {
                    derivedStateOf {
                        if (state.appsPerPage > 0) {
                            ((appsWithSeparators.size + state.appsPerPage - 1) / state.appsPerPage).coerceAtLeast(1)
                        } else {
                            1
                        }
                    }
                }

                var maxFavoritesState by remember { mutableStateOf(prefs.homeAppsNum) }
                LaunchedEffect(flag) {
                    if (flag == Constants.AppDrawerFlag.EditFavorites) maxFavoritesState = prefs.homeAppsNum
                }

                // Clamp page into valid range
                val setCurrentPageSafe: (Int) -> Unit = remember {
                    { newPage: Int ->
                        val maxPage = (totalPages - 1).coerceAtLeast(0)
                        val clamped = newPage.coerceIn(0, maxPage)
                        if (state.currentPage != clamped) state.currentPage = clamped
                    }
                }

                LaunchedEffect(state.searchQuery.text) {
                    setCurrentPageSafe(0)
                    state.selectedItemIndex = 0
                    if (state.searchQuery.text.isNotBlank()) {
                        state.azFilterLetter = null
                    }
                }
                

                LaunchedEffect(state.currentPage, totalPages) {
                    val maxPage = (totalPages - 1).coerceAtLeast(0)
                    val clamped = state.currentPage.coerceIn(0, maxPage)
                    if (state.currentPage != clamped) {
                        state.currentPage = clamped
                    }
                }
                
                val displayApps = remember(appsWithSeparators, state.currentPage, state.appsPerPage) {
                    val safePage = state.currentPage.coerceIn(0, (totalPages - 1).coerceAtLeast(0))
                    val startIndex = safePage * state.appsPerPage
                    val endIndex = (startIndex + state.appsPerPage).coerceAtMost(appsWithSeparators.size)
                    if (startIndex < appsWithSeparators.size) {
                        appsWithSeparators.subList(startIndex, endIndex)
                    } else {
                        emptyList()
                    }
                }
                
                LaunchedEffect(displayApps.size) {
                    if (state.selectedItemIndex >= displayApps.size) {
                        state.selectedItemIndex = (displayApps.size - 1).coerceAtLeast(0)
                    }
                }
                
                val paddedDisplayApps = remember(displayApps, state.appsPerPage) {
                    val missing = (state.appsPerPage - displayApps.size).coerceAtLeast(0)
                    if (missing == 0) displayApps
                    else displayApps + List(missing) { null }
                }
                
                fun vibratePage() {
                    com.github.gezimos.inkos.helper.system.VibrationHelper.trigger(com.github.gezimos.inkos.helper.system.VibrationHelper.Effect.PAGE)
                }

                fun vibrateFeedback() {
                    com.github.gezimos.inkos.helper.system.VibrationHelper.trigger(com.github.gezimos.inkos.helper.system.VibrationHelper.Effect.LONG_PRESS)
                }
                
                fun nextPage() {
                    val newPage = state.currentPage + 1
                    if (newPage <= totalPages - 1) {
                        setCurrentPageSafe(newPage)
                        vibratePage()
                    }
                }

                fun previousPage() {
                    val newPage = state.currentPage - 1
                    if (newPage >= 0) {
                        setCurrentPageSafe(newPage)
                        vibratePage()
                    }
                }
                
                // aren't missed and the wrong app isn't launched.
                LaunchedEffect(state.searchQuery.text, displayApps.size, asyncSearchDone) {
                    if (appsDrawer.appDrawerAutoLaunch && state.searchQuery.text.isNotBlank() && asyncSearchDone) {
                        val launchableApps = filteredApps.filter { app ->
                            app.activityPackage != Constants.INTERNAL_WEB_SEARCH && !Constants.isAppFolder(app.activityPackage)
                        }
                        if (launchableApps.size == 1) {
                            delay(150)
                            handleAppClick(launchableApps[0])
                        }
                    }
                }
                
                LaunchedEffect(Unit) {
                    try {
                        viewModel.appDrawerPageRequests.collect { delta ->
                            try {
                                if (delta > 0) previousPage() else nextPage()
                            } catch (_: Exception) {}
                        }
                    } catch (_: Exception) {}
                }
                
                val isDark = appsDrawer.appTheme == Constants.Theme.Dark
                
                val backgroundColor = getHexForOpacity(requireContext())
                val drawerOpacity = com.github.gezimos.inkos.ui.common.rememberPageOpacity(Constants.Page.Drawer)
                val columnFocusRequester = remember { FocusRequester() }
                val searchFocusRequester = remember { FocusRequester() }
                val keyboardController = androidx.compose.ui.platform.LocalSoftwareKeyboardController.current
                val keyPressTracker = remember { com.github.gezimos.inkos.ui.common.KeyPressTracker() }
                val imeVisible = WindowInsets.ime.getBottom(density) > 0
                val imeUp = rememberUpdatedState(imeVisible)

                LaunchedEffect(state.searchQuery.text) {
                    if (state.searchQuery.text.isNotBlank() && state.searchEnabled) {
                        delay(300)
                        // Refocusing mid-word restarts input and drops a composing T9 character
                        if (state.searchFieldHasFocus) return@LaunchedEffect
                        try { searchFocusRequester.requestFocus() } catch (_: Exception) {}
                    }
                }

                LaunchedEffect(appsDrawer.appDrawerAutoShowKeyboard, appsDrawer.appDrawerSearchEnabled, state.searchEnabled) {
                    try {
                        if ((appsDrawer.appDrawerAutoShowKeyboard || searchMode >= 0) && state.searchEnabled) {
                            // Keep trying, but never while a number key is still held
                            val act = activity as? com.github.gezimos.inkos.MainActivity
                            delay(if (searchMode >= 0) 10L else 50L)
                            repeat(40) {
                                // Stop on real focus; retrying past it restarts input while typing
                                if (state.searchFieldHasFocus || imeUp.value) return@LaunchedEffect
                                if (act?.isNumberKeyHeld != true) {
                                    try { searchFocusRequester.requestFocus() } catch (_: Exception) {}
                                    try { keyboardController?.show() } catch (_: Exception) {}
                                }
                                delay(75)
                            }
                        }
                    } catch (_: Exception) {}
                }

                // MainActivity fires this when a held number key is released
                LaunchedEffect(viewModel) {
                    viewModel.keyboardPokeEvents.collect {
                        if (!state.searchEnabled || state.searchFieldHasFocus) return@collect
                        try { searchFocusRequester.requestFocus() } catch (_: Exception) {}
                        try { keyboardController?.show() } catch (_: Exception) {}
                    }
                }


                LaunchedEffect(state.showRenameOverlay) {
                    keyPressTracker.reset()
                }
                
                LaunchedEffect(state.searchFocused) {
                    if (state.searchFocused) {
                        state.isDpadMode = false
                        state.selectedItemIndex = -1
                        state.azFilterFocused = false
                    }
                }

                val imeWasVisible = remember { mutableStateOf(false) }
                LaunchedEffect(imeVisible) {
                    if (imeVisible) {
                        imeWasVisible.value = true
                    } else if (imeWasVisible.value) {
                        imeWasVisible.value = false
                        // Still focused means the IME stood aside for the keypad, not an exit
                        if (state.searchFieldHasFocus) return@LaunchedEffect
                        if (state.searchEnabled && !state.showRenameOverlay) {
                            if (state.searchQuery.text.isNotEmpty()) {
                                state.searchQuery = androidx.compose.ui.text.input.TextFieldValue("")
                                setCurrentPageSafe(0)
                            }
                            state.searchFocused = false
                            state.isDpadMode = true
                            state.selectedItemIndex = 0
                            try { columnFocusRequester.requestFocus() } catch (_: Exception) {}
                        }
                    }
                }

                LaunchedEffect(Unit) {
                    try {
                        columnFocusRequester.requestFocus()
                    } catch (_: Exception) {}
                }
                
                SettingsTheme(isDark = isDark) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pageBackground(Color(backgroundColor), if (isTranslucent()) drawerOpacity else 255)
                            .textShadow()
                            .inkOsSafeDrawingPadding()
                    ) {
                        val screenScale = rememberScreenScale()
                        val pageDotSize = com.github.gezimos.inkos.ui.drawer.azSidebarWidth.scaled(screenScale)

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp.scaled(screenScale))
                                .onSizeChanged { containerSize = it }
                                .focusRequester(columnFocusRequester)
                                .focusable()
                                .onPreviewKeyEvent { keyEvent ->
                                    if (state.showRenameOverlay) {
                                        return@onPreviewKeyEvent false
                                    }

                                    if (keyEvent.type == KeyEventType.KeyDown && (keyEvent.key == Key.Back || keyEvent.key == Key.Escape)) {
                                        if (state.azFilterLetter != null) {
                                            state.azFilterLetter = null
                                            state.azFilterSelectedIndex = 0
                                            state.azFilterFocused = false
                                            setCurrentPageSafe(0)
                                            return@onPreviewKeyEvent true
                                        }
                                        if (state.searchFocused || (state.searchEnabled && state.searchQuery.text.isNotEmpty())) {
                                            if (state.searchQuery.text.isNotEmpty()) {
                                                state.searchQuery = androidx.compose.ui.text.input.TextFieldValue("")
                                                setCurrentPageSafe(0)
                                            }
                                            state.searchFocused = false
                                            state.isDpadMode = true
                                            state.selectedItemIndex = 0
                                            try { keyboardController?.hide() } catch (_: Exception) {}
                                            columnFocusRequester.requestFocus()
                                            return@onPreviewKeyEvent true
                                        }
                                    }

                                    try {
                                        val handled = NavHelper.handleAppsKeyEvent(
                                            keyEvent = keyEvent,
                                            keyPressTracker = keyPressTracker,
                                            isDpadModeSetter = { v -> state.isDpadMode = v },
                                            selectedIndexGetter = { state.selectedItemIndex },
                                            selectedIndexSetter = { v ->
                                                state.selectedItemIndex = v
                                                state.dragHandleFocused = false
                                            },
                                            currentPage = state.currentPage,
                                            totalPages = totalPages,
                                            displayAppsSize = displayApps.size,
                                            onPreviousPage = { previousPage() },
                                            onNextPage = { nextPage() },
                                            onAppClick = { index ->
                                                val selectedApp = displayApps.getOrNull(index)
                                                if (selectedApp != null) {
                                                    handleAppClick(selectedApp)
                                                }
                                            },
                                            onAppLongClick = { index ->
                                                val selectedApp = displayApps.getOrNull(index)
                                                if (selectedApp != null) {
                                                    vibrateFeedback()
                                                    when (flag) {
                                                        Constants.AppDrawerFlag.SetHomeApp,
                                                        Constants.AppDrawerFlag.SetSwipeLeft,
                                                        Constants.AppDrawerFlag.SetSwipeRight,
                                                        Constants.AppDrawerFlag.SetSwipeUp,
                                                        Constants.AppDrawerFlag.SetSwipeDown,
                                                        Constants.AppDrawerFlag.SetClickClock,
                                                        Constants.AppDrawerFlag.SetClickDate,
                                                        Constants.AppDrawerFlag.SetQuoteWidget,
                                                        Constants.AppDrawerFlag.SetDoubleTap -> {
                                                            viewModel.selectAppForFlag(selectedApp, flag, appPosition)
                                                            findNavController().popBackStack()
                                                        }
                                                        else -> {
                                                            dialogManager.showAppContextMenu(
                                                                app = selectedApp,
                                                                flag = flag,
                                                                isLocked = viewModel.isAppLocked(selectedApp),
                                                                onDelete = { handleAppDelete(it) },
                                                                onRename = { pkg, newName ->
                                                                    if (newName.isEmpty()) {
                                                                        val parts = pkg.split("|", limit = 2)
                                                                        val app = displayApps.find { it.activityPackage == parts[0] && (parts.size < 2 || it.shortcutId == parts[1]) }
                                                                        if (app != null) {
                                                                            state.renameApp = app
                                                                            state.showRenameOverlay = true
                                                                        }
                                                                    } else {
                                                                        val appToRename = state.renameApp
                                                                        if (appToRename != null) handleRenameApp(appToRename, newName)
                                                                        state.showRenameOverlay = false
                                                                        state.renameApp = null
                                                                    }
                                                                },
                                                                onHideShow = { f, app ->
                                                                    handleHideShowApp(f, app)
                                                                    if (f == Constants.AppDrawerFlag.HiddenApps && viewModel.getPrefs().hiddenApps.isEmpty()) {
                                                                        findNavController().popBackStack()
                                                                    }
                                                                },
                                                                onLock = { app -> handleLockApp(app) {} },
                                                                onInfo = { app ->
                                                                    handleInfoApp(app)
                                                                    findNavController().popBackStack(R.id.mainFragment, false)
                                                                },
                                                                onEditFolder = { id -> openFolderEditor(id) }
                                                            )
                                                        }
                                                    }
                                                }
                                            },
                                            onNavigateBack = { findNavController().popBackStack() },
                                            isDpadActive = state.isDpadMode,
                                            showAzFilter = appsDrawer.appDrawerAzFilter && !state.showRenameOverlay && !state.isHiddenAppsMode && !state.isEditFavoritesMode && !state.isCheckListMode && !state.isAppFolderMode && !state.isEditAppFolderMode,
                                            azFilterFocused = state.azFilterFocused,
                                            onAzFilterFocusChange = { focused ->
                                                state.azFilterFocused = focused
                                                if (focused) {
                                                    state.azFilterSelectedIndex = 0
                                                }
                                            },
                                            azFilterSelectedIndex = state.azFilterSelectedIndex,
                                            onAzFilterIndexChange = { index ->
                                                state.azFilterSelectedIndex = index
                                            },
                                            azFilterSize = appsDrawer.azLetters.size,
                                            onAzFilterActivate = {
                                                val letter = appsDrawer.azLetters.getOrNull(state.azFilterSelectedIndex)?.toString()
                                                if (letter != null) {
                                                    try { com.github.gezimos.inkos.helper.system.VibrationHelper.trigger(com.github.gezimos.inkos.helper.system.VibrationHelper.Effect.SOFT) } catch (_: Exception) {}
                                                    val newFilter = if (letter == "★") null else letter.firstOrNull()?.uppercaseChar()
                                                    state.azFilterLetter = newFilter
                                                    setCurrentPageSafe(0)
                                                }
                                            },
                                            showSearch = state.searchEnabled && !state.isHiddenAppsMode,
                                            onSearchFocus = {
                                                state.searchFocused = true
                                                try {
                                                    searchFocusRequester.requestFocus()
                                                    keyboardController?.show()
                                                } catch (_: Exception) {}
                                            },
                                            // Selection-mode DPAD support (Edit Favorites / Edit Hidden Apps)
                                            isEditFavoritesMode = state.isEditFavoritesMode || state.isMultiSelectMode,
                                            allowDragReorder = state.isEditFavoritesMode,
                                            titleFocusable = flag == Constants.AppDrawerFlag.HiddenApps || state.isAppFolderMode,
                                            hasDoneButton = state.isEditFavoritesMode || state.isMultiSelectMode,
                                            doneFocused = state.doneFocused,
                                            onDoneFocusChange = { focused ->
                                                state.doneFocused = focused
                                                if (focused) state.titleFocused = false
                                            },
                                            onDoneActivate = {
                                                when {
                                                    state.isEditAppFolderMode -> saveFolderApps(state)
                                                    state.isEditOnlineMode -> {
                                                        viewModel.saveOnlineApps(state.selectedHidden.toList())
                                                        findNavController().popBackStack()
                                                    }
                                                    state.isEditHiddenMode -> {
                                                        viewModel.saveEditHiddenApps(state.selectedHidden.toList())
                                                        findNavController().popBackStack()
                                                    }
                                                    state.isEditFavoritesMode -> {
                                                        viewModel.saveEditFavorites(state.selectedFavorites.toList())
                                                        findNavController().popBackStack()
                                                    }
                                                }
                                            },
                                            titleFocused = state.titleFocused,
                                            onTitleFocusChange = { focused ->
                                                state.titleFocused = focused
                                                if (focused) state.doneFocused = false
                                            },
                                            onTitleActivate = {
                                                when (flag) {
                                                    Constants.AppDrawerFlag.EditFavorites -> {
                                                        EditModeHelper.showHomeAppsAndPagesOnly(requireContext(), this@AppsFragment, prefs) {
                                                            maxFavoritesState = prefs.homeAppsNum
                                                        }
                                                    }
                                                    Constants.AppDrawerFlag.HiddenApps -> {
                                                        findNavController().navigate(
                                                            R.id.appsFragment,
                                                            androidx.core.os.bundleOf("flag" to Constants.AppDrawerFlag.EditHiddenApps.toString())
                                                        )
                                                    }
                                                    Constants.AppDrawerFlag.AppFolder -> openFolderMenu()
                                                    else -> {}
                                                }
                                            },
                                            onFavoriteToggle = if (state.isEditFavoritesMode || state.isMultiSelectMode) { { index ->
                                                val app = displayApps.getOrNull(index)
                                                if (app != null) {
                                                    if (state.isEditAppFolderMode) {
                                                        toggleFolderApp(state, app)
                                                    } else if (state.isCheckListMode) {
                                                        val existingIndex = state.selectedHidden.indexOfFirst { it.activityPackage == app.activityPackage && it.activityClass == app.activityClass }
                                                        if (existingIndex >= 0) state.selectedHidden.removeAt(existingIndex)
                                                        else state.selectedHidden.add(app)
                                                    } else {
                                                        val existingIndex = state.selectedFavorites.indexOfFirst { it.activityPackage == app.activityPackage && it.activityClass == app.activityClass }
                                                        if (existingIndex >= 0) {
                                                            state.selectedFavorites.removeAt(existingIndex)
                                                        } else if (state.selectedFavorites.size < prefs.homeAppsNum) {
                                                            state.selectedFavorites.add(app)
                                                        } else {
                                                            Toast.makeText(requireContext(), getString(R.string.max_favorites_reached, prefs.homeAppsNum), Toast.LENGTH_SHORT).show()
                                                        }
                                                    }
                                                }
                                            } } else null,
                                            // DPAD drag reorder
                                            dragHandleFocused = state.dragHandleFocused,
                                            onDragHandleFocusChange = { focused -> state.dragHandleFocused = focused },
                                            dpadGrabbedIndex = state.dpadGrabbedIndex,
                                            onDpadGrab = {
                                                val app = displayApps.getOrNull(state.selectedItemIndex)
                                                if (app != null) {
                                                    val favIndex = state.selectedFavorites.indexOfFirst {
                                                        it.activityPackage == app.activityPackage && it.activityClass == app.activityClass
                                                    }
                                                    if (favIndex >= 0) {
                                                        state.dpadGrabbedIndex = favIndex
                                                        state.draggingIndex = favIndex
                                                    }
                                                }
                                            },
                                            onDpadDrop = {
                                                state.dpadGrabbedIndex = null
                                                state.draggingIndex = null
                                                state.dragOffsetY = 0f
                                            },
                                            onDpadMoveUp = {
                                                val idx = state.dpadGrabbedIndex
                                                if (idx != null && idx > 0) {
                                                    val item = state.selectedFavorites.removeAt(idx)
                                                    state.selectedFavorites.add(idx - 1, item)
                                                    state.dpadGrabbedIndex = idx - 1
                                                    state.draggingIndex = idx - 1
                                                    state.dragOffsetY = 0f
                                                    if (state.selectedItemIndex > 0) {
                                                        state.selectedItemIndex = state.selectedItemIndex - 1
                                                    }
                                                }
                                            },
                                            onDpadMoveDown = {
                                                val idx = state.dpadGrabbedIndex
                                                if (idx != null && idx < state.selectedFavorites.size - 1) {
                                                    val item = state.selectedFavorites.removeAt(idx)
                                                    state.selectedFavorites.add(idx + 1, item)
                                                    state.dpadGrabbedIndex = idx + 1
                                                    state.draggingIndex = idx + 1
                                                    state.dragOffsetY = 0f
                                                    if (state.selectedItemIndex < displayApps.size - 1) {
                                                        state.selectedItemIndex = state.selectedItemIndex + 1
                                                    }
                                                }
                                            },
                                            isItemChecked = if (state.isEditAppFolderMode) { { index ->
                                                val app = displayApps.getOrNull(index)
                                                app != null && isFolderAppChecked(state, app)
                                            } } else if (state.isEditFavoritesMode || state.isCheckListMode) { { index ->
                                                val app = displayApps.getOrNull(index)
                                                val targetList = if (state.isCheckListMode) state.selectedHidden else state.selectedFavorites
                                                app != null && targetList.any {
                                                    it.activityPackage == app.activityPackage && it.activityClass == app.activityClass
                                                }
                                            } } else null,
                                            isRtl = isRtl,
                                            azFilterAtStart = appsDrawer.appDrawerAlignment == 2
                                        )
                                        if (handled) return@onPreviewKeyEvent true
                                    } catch (_: Exception) {}
                                    
                                    if (keyEvent.type == KeyEventType.KeyDown && keyEvent.key == Key.DirectionDown && state.searchFocused) {
                                        state.searchFocused = false
                                        state.isDpadMode = true
                                        state.selectedItemIndex = 0
                                        columnFocusRequester.requestFocus()
                                        return@onPreviewKeyEvent true
                                    }

                                    // Only type by hand in D-pad mode; once focused the IME owns the text
                                    if (keyEvent.type == KeyEventType.KeyDown && !state.searchFieldHasFocus) {
                                        when (keyEvent.key) {
                                            Key.Backspace, Key.Delete -> {
                                                if (state.searchEnabled && state.searchQuery.text.isNotEmpty()) {
                                                    state.searchQuery = SearchHelper.backspaceSearch(state.searchQuery)
                                                    return@onPreviewKeyEvent true
                                                }
                                                return@onPreviewKeyEvent false
                                            }
                                            else -> {
                                                if (state.searchEnabled) {
                                                    val char = SearchHelper.keyToChar(keyEvent.key)
                                                    if (char != null) {
                                                        state.searchQuery = SearchHelper.appendCharToSearch(state.searchQuery, char)
                                                        return@onPreviewKeyEvent true
                                                    }
                                                    // Number keys must reach the search field too,
                                                    // otherwise a keypad can only start a search.
                                                    val digit = SearchHelper.keyToDigit(keyEvent.key)
                                                    if (digit != null) {
                                                        state.searchQuery = SearchHelper.appendCharToSearch(state.searchQuery, digit)
                                                        return@onPreviewKeyEvent true
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    false
                                }
                                .gestureHelper(
                                    shortSwipeRatio = prefs.shortSwipeThresholdRatio,
                                    longSwipeRatio = prefs.longSwipeThresholdRatio,
                                    scrollPageMoveMultiplier = if (state.azFilterLetter != null) 1.5f else 3.0f,
                                    onAnyTouch = { profileSwitchedThisGesture = false },
                                    onVerticalPageMove = { delta ->
                                        try {
                                            if (state.draggingIndex != null) return@gestureHelper
                                            if (delta > 0) {
                                                val newPage = (state.currentPage + delta).coerceAtMost(totalPages - 1)
                                                if (newPage != state.currentPage) {
                                                    setCurrentPageSafe(newPage)
                                                    vibratePage()
                                                }
                                            } else if (delta < 0) {
                                                val steps = -delta
                                                val newPage = (state.currentPage - steps).coerceAtLeast(0)
                                                if (newPage != state.currentPage) {
                                                    setCurrentPageSafe(newPage)
                                                    vibratePage()
                                                } else if (state.currentPage == 0 && !profileSwitchedThisGesture) {
                                                    profileSwitchedThisGesture = true
                                                    val toggledProfile = when {
                                                        state.privateSpaceFilter -> { state.privateSpaceFilter = false; true }
                                                        appsDrawer.hasPrivateSpace -> { state.privateSpaceFilter = true; true }
                                                        else -> false
                                                    }
                                                    val clearedFilter = state.azFilterLetter != null
                                                    state.azFilterLetter = null
                                                    setCurrentPageSafe(0)
                                                    if (toggledProfile || clearedFilter) {
                                                        try { com.github.gezimos.inkos.helper.system.VibrationHelper.trigger(com.github.gezimos.inkos.helper.system.VibrationHelper.Effect.CLICK) } catch (_: Exception) {}
                                                    }
                                                }
                                            }
                                        } catch (_: Exception) {}
                                    },
                                    onLongSwipeDown = {
                                        try {
                                            if (state.draggingIndex != null) return@gestureHelper
                                            if (state.currentPage == 0 && flag != Constants.AppDrawerFlag.EditFavorites && flag != Constants.AppDrawerFlag.EditHiddenApps && flag != Constants.AppDrawerFlag.EditAppFolder) {
                                                vibratePage()
                                                findNavController().popBackStack()
                                            }
                                        } catch (_: Exception) {}
                                    }
                                )
                        ) {
                            AppsDrawerLayout(
                                state = state,
                                uiState = appsDrawer,
                                displayApps = displayApps,
                                paddedDisplayApps = paddedDisplayApps,
                                isCalculated = isCalculated,
                                searchFocusRequester = searchFocusRequester,
                                onAppClick = { app ->
                                    state.selectedItemIndex = displayApps.indexOf(app)
                                    state.isDpadMode = false
                                    handleAppClick(app)
                                },
                                onAppLongClick = { app ->
                                    if (EditModeHelper.isEditMode()) {
                                        showDrawerSettings()
                                    } else {
                                        state.selectedItemIndex = displayApps.indexOf(app)
                                        state.isDpadMode = false
                                        vibrateFeedback()
                                        when (flag) {
                                            Constants.AppDrawerFlag.SetHomeApp,
                                            Constants.AppDrawerFlag.SetSwipeLeft,
                                            Constants.AppDrawerFlag.SetSwipeRight,
                                            Constants.AppDrawerFlag.SetSwipeUp,
                                            Constants.AppDrawerFlag.SetSwipeDown,
                                            Constants.AppDrawerFlag.SetClickClock,
                                            Constants.AppDrawerFlag.SetClickDate,
                                            Constants.AppDrawerFlag.SetQuoteWidget,
                                            Constants.AppDrawerFlag.SetDoubleTap -> {
                                                viewModel.selectAppForFlag(app, flag, appPosition)
                                                findNavController().popBackStack()
                                            }
                                            else -> {
                                                dialogManager.showAppContextMenu(
                                                    app = app,
                                                    flag = flag,
                                                    isLocked = viewModel.isAppLocked(app),
                                                    onDelete = { handleAppDelete(it) },
                                                    onRename = { pkg, newName ->
                                                        if (newName.isEmpty()) {
                                                            val rParts = pkg.split("|", limit = 2)
                                                            val a = displayApps.find { it.activityPackage == rParts[0] && (rParts.size < 2 || it.shortcutId == rParts[1]) }
                                                            if (a != null) {
                                                                state.renameApp = a
                                                                state.showRenameOverlay = true
                                                            }
                                                        } else {
                                                            val appToRename = state.renameApp
                                                            if (appToRename != null) handleRenameApp(appToRename, newName)
                                                            state.showRenameOverlay = false
                                                            state.renameApp = null
                                                        }
                                                    },
                                                    onHideShow = { f, a ->
                                                        handleHideShowApp(f, a)
                                                        if (f == Constants.AppDrawerFlag.HiddenApps && viewModel.getPrefs().hiddenApps.isEmpty()) {
                                                            findNavController().popBackStack()
                                                        }
                                                    },
                                                    onLock = { a -> handleLockApp(a) {} },
                                                    onInfo = { a ->
                                                        handleInfoApp(a)
                                                        findNavController().popBackStack(R.id.mainFragment, false)
                                                    },
                                                    onEditFolder = { id -> openFolderEditor(id) }
                                                )
                                            }
                                        }
                                    }
                                },
                                onRename = { pkg, newName ->
                                    try { com.github.gezimos.inkos.helper.system.VibrationHelper.trigger(com.github.gezimos.inkos.helper.system.VibrationHelper.Effect.CLICK) } catch (_: Exception) {}
                                    if (newName.isEmpty()) {
                                        val parts = pkg.split("|", limit = 2)
                                        val app = displayApps.find { it.activityPackage == parts[0] && (parts.size < 2 || it.shortcutId == parts[1]) }
                                        if (app != null) {
                                            state.renameApp = app
                                            state.showRenameOverlay = true
                                        }
                                    } else {
                                        val appToRename = state.renameApp
                                        if (appToRename != null) handleRenameApp(appToRename, newName)
                                        state.showRenameOverlay = false
                                        state.renameApp = null
                                    }
                                },
                                onSearchQueryChange = { newQuery ->
                                    // Verbatim: rewriting the IME's text resyncs it and kills T9
                                    // multi-tap. Matching normalizes case instead.
                                    state.searchQuery = newQuery
                                },
                                onSearchAction = {
                                    try {
                                        val target = if (state.isDpadMode && state.selectedItemIndex in displayApps.indices)
                                            displayApps[state.selectedItemIndex]
                                        else displayApps.firstOrNull()
                                        if (target != null) handleAppClick(target)
                                    } catch (_: Exception) {}
                                },
                                onInteract = { state.isDpadMode = false },
                                onCloseMenu = {
                                    state.showContextMenu = false
                                    state.showRenameOverlay = false
                                    state.contextMenuApp = null
                                    state.renameApp = null
                                },
                                // Selection mode parameters (Edit Favorites / Edit Hidden Apps)
                                onFavoriteToggle = when (flag) {
                                    Constants.AppDrawerFlag.EditFavorites -> { app ->
                                        val existingIndex = state.selectedFavorites.indexOfFirst { it.activityPackage == app.activityPackage && it.activityClass == app.activityClass }
                                        if (existingIndex >= 0) {
                                            state.selectedFavorites.removeAt(existingIndex)
                                        } else if (state.selectedFavorites.size < prefs.homeAppsNum) {
                                            state.selectedFavorites.add(app)
                                        } else {
                                            Toast.makeText(requireContext(), getString(R.string.max_favorites_reached, prefs.homeAppsNum), Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                    Constants.AppDrawerFlag.EditHiddenApps, Constants.AppDrawerFlag.EditOnlineApps -> { app ->
                                        val existingIndex = state.selectedHidden.indexOfFirst { it.activityPackage == app.activityPackage && it.activityClass == app.activityClass }
                                        if (existingIndex >= 0) {
                                            state.selectedHidden.removeAt(existingIndex)
                                        } else {
                                            state.selectedHidden.add(app)
                                        }
                                    }
                                    Constants.AppDrawerFlag.EditAppFolder -> { app -> toggleFolderApp(state, app) }
                                    else -> null
                                },
                                onDone = when (flag) {
                                    Constants.AppDrawerFlag.EditFavorites -> {
                                        {
                                            viewModel.saveEditFavorites(state.selectedFavorites.toList())
                                            findNavController().popBackStack()
                                        }
                                    }
                                    Constants.AppDrawerFlag.EditHiddenApps -> {
                                        {
                                            viewModel.saveEditHiddenApps(state.selectedHidden.toList())
                                            findNavController().popBackStack()
                                        }
                                    }
                                    Constants.AppDrawerFlag.EditOnlineApps -> {
                                        {
                                            viewModel.saveOnlineApps(state.selectedHidden.toList())
                                            findNavController().popBackStack()
                                        }
                                    }
                                    Constants.AppDrawerFlag.EditAppFolder -> { { saveFolderApps(state) } }
                                    else -> null
                                },
                                selectedFavoritesCount = when (flag) {
                                    Constants.AppDrawerFlag.EditFavorites -> state.selectedFavorites.size
                                    Constants.AppDrawerFlag.EditHiddenApps, Constants.AppDrawerFlag.EditOnlineApps -> state.selectedHidden.size
                                    Constants.AppDrawerFlag.EditAppFolder -> state.selectedFolderApps.size
                                    else -> 0
                                },
                                maxFavorites = if (flag == Constants.AppDrawerFlag.EditFavorites) maxFavoritesState else 0,
                                isFavoriteChecked = when (flag) {
                                    Constants.AppDrawerFlag.EditFavorites -> { app ->
                                        state.selectedFavorites.any { it.activityPackage == app.activityPackage && it.activityClass == app.activityClass }
                                    }
                                    Constants.AppDrawerFlag.EditHiddenApps, Constants.AppDrawerFlag.EditOnlineApps -> { app ->
                                        state.selectedHidden.any { it.activityPackage == app.activityPackage && it.activityClass == app.activityClass }
                                    }
                                    Constants.AppDrawerFlag.EditAppFolder -> { app -> isFolderAppChecked(state, app) }
                                    else -> null
                                },
                                onTitleClick = when (flag) {
                                    Constants.AppDrawerFlag.EditFavorites -> {
                                        {
                                            EditModeHelper.showHomeAppsAndPagesOnly(context, fragment, prefs) {
                                                maxFavoritesState = prefs.homeAppsNum
                                            }
                                        }
                                    }
                                    Constants.AppDrawerFlag.HiddenApps -> {
                                        {
                                            findNavController().navigate(
                                                R.id.appsFragment,
                                                androidx.core.os.bundleOf("flag" to Constants.AppDrawerFlag.EditHiddenApps.toString())
                                            )
                                        }
                                    }
                                    Constants.AppDrawerFlag.AppFolder -> { { openFolderMenu() } }
                                    else -> null
                                },
                                homePagesNum = prefs.homePagesNum
                            )

                            val azLetters = appsDrawer.azLetters

                            if (isCalculated && appsDrawer.appDrawerAzFilter && !state.showRenameOverlay && !state.isHiddenAppsMode && !state.isEditFavoritesMode && !state.isCheckListMode && !state.isAppFolderMode && !state.isEditAppFolderMode) {
                                AZSidebar(
                                    modifier = Modifier
                                        .align(if (appsDrawer.appDrawerAlignment == 2) Alignment.CenterStart else Alignment.CenterEnd),
                                    edgeWidth = pageDotSize,
                                    letters = azLetters,
                                    appTextColor = Theme.colors.text,
                                    containerHeightPx = containerSize.height,
                                    selectedLetter = state.azFilterLetter,
                                    onLetterSelected = { letter ->
                                        try { com.github.gezimos.inkos.helper.system.VibrationHelper.trigger(com.github.gezimos.inkos.helper.system.VibrationHelper.Effect.AZ_FILTER) } catch (_: Exception) {}
                                        try {
                                            state.privateSpaceFilter = false
                                            val newFilter = if (letter == "★") null else letter.firstOrNull()?.uppercaseChar()
                                            if (newFilter != state.azFilterLetter) {
                                                state.azFilterLetter = newFilter
                                                setCurrentPageSafe(0)
                                            }
                                        } catch (_: Exception) {}
                                    },
                                    onTouchStart = { /* no-op */ },
                                    onTouchEnd = { finalLetter ->
                                        try { com.github.gezimos.inkos.helper.system.VibrationHelper.trigger(com.github.gezimos.inkos.helper.system.VibrationHelper.Effect.SOFT) } catch (_: Exception) {}
                                        try {
                                            val newFilter = if (finalLetter == null || finalLetter == "★") null else finalLetter.firstOrNull()?.uppercaseChar()
                                            if (newFilter != state.azFilterLetter) {
                                                state.azFilterLetter = newFilter
                                            }
                                            if (finalLetter == "★") {
                                                setCurrentPageSafe(0)
                                            }
                                        } catch (_: Exception) {}
                                    },
                                    dpadSelectedIndex = if (state.azFilterFocused) state.azFilterSelectedIndex else null,
                                    onDpadIndexChange = { index ->
                                        state.azFilterSelectedIndex = index
                                        val letter = azLetters.getOrNull(index)?.toString()
                                        if (letter != null) {
                                            try { com.github.gezimos.inkos.helper.system.VibrationHelper.trigger(com.github.gezimos.inkos.helper.system.VibrationHelper.Effect.SOFT) } catch (_: Exception) {}
                                            val newFilter = if (letter == "★") null else letter.firstOrNull()?.uppercaseChar()
                                            if (newFilter != state.azFilterLetter) {
                                                state.azFilterLetter = newFilter
                                                setCurrentPageSafe(0)
                                            }
                                        }
                                    },
                                    textIslandsShape = appsDrawer.textIslandsShape,
                                    fontFamily = iconFontFamily,
                                    showPrivateSpace = appsDrawer.hasPrivateSpace,
                                    isPrivateSpaceActive = state.privateSpaceFilter,
                                    onPrivateSpaceTap = {
                                        try { com.github.gezimos.inkos.helper.system.VibrationHelper.trigger(com.github.gezimos.inkos.helper.system.VibrationHelper.Effect.CLICK) } catch (_: Exception) {}
                                        state.privateSpaceFilter = !state.privateSpaceFilter
                                        state.azFilterLetter = null
                                        setCurrentPageSafe(0)
                                    },
                                    onPrivateSpaceLongPress = {
                                        try { com.github.gezimos.inkos.helper.system.VibrationHelper.trigger(com.github.gezimos.inkos.helper.system.VibrationHelper.Effect.SELECT) } catch (_: Exception) {}
                                        try {
                                            com.github.gezimos.inkos.helper.apps.ProfileManager(requireContext())
                                                .togglePrivateSpaceLock(showToast = true, launchSettings = false)
                                        } catch (_: Exception) {}
                                        state.privateSpaceFilter = false
                                        state.azFilterLetter = null
                                        setCurrentPageSafe(0)
                                    }
                                )
                            }
                        }
                        if (EditModeHelper.isEditMode()) {
                            EditModeOverlay()
                        }
                    }
                }
            }
        }

        root.addView(composeView)
        return root
    }

    private fun handleAppClick(app: AppListItem) {
        if (flag == Constants.AppDrawerFlag.EditFavorites || flag == Constants.AppDrawerFlag.EditHiddenApps || flag == Constants.AppDrawerFlag.EditOnlineApps || flag == Constants.AppDrawerFlag.EditAppFolder) return

        // Record launch for frequency boosting
        if (currentSearchQuery.isNotBlank()) {
            SearchHelper.recordLaunch(requireContext(), currentSearchQuery, app.activityPackage)
        }
        
        if (EditModeHelper.isEditMode()) {
            showDrawerSettings()
            return
        }
        if (app.activityPackage.startsWith(Constants.INTERNAL_CONTACT_PREFIX)) {
            val contactId = app.activityPackage.removePrefix(Constants.INTERNAL_CONTACT_PREFIX)
            val lookupKey = com.github.gezimos.inkos.helper.search.ContactsHelper.getLookupKey(requireContext(), contactId) ?: contactId
            com.github.gezimos.inkos.helper.search.ContactsHelper.launchContactQuickActions(
                requireContext(),
                contactId,
                lookupKey
            )
            return
        }

        if (app.activityPackage == Constants.INTERNAL_WEB_SEARCH) {
            // Query is stored in activityClass
            val query = app.activityClass
            SearchHelper.launchWebSearch(requireContext(), query)
            return
        }

        if (app.activityPackage == Constants.INTERNAL_SETTINGS) {
            // Action string is stored in activityClass
            com.github.gezimos.inkos.helper.search.SettingsSearchHelper.launch(requireContext(), app.activityClass)
            return
        }

        if (app.activityPackage == Constants.INTERNAL_MUSIC) {
            // Content URI is stored in activityClass
            com.github.gezimos.inkos.helper.search.MusicSearchHelper.launch(requireContext(), app.activityClass)
            return
        }

        if (app.activityPackage == Constants.INTERNAL_FILES) {
            com.github.gezimos.inkos.helper.search.FileSearchHelper.launch(requireContext(), app.activityClass)
            return
        }

        // For flag-based actions, select and navigate back
        when (flag) {
            Constants.AppDrawerFlag.SetHomeApp,
            Constants.AppDrawerFlag.SetSwipeLeft,
            Constants.AppDrawerFlag.SetSwipeRight,
            Constants.AppDrawerFlag.SetSwipeUp,
            Constants.AppDrawerFlag.SetSwipeDown,
            Constants.AppDrawerFlag.SetClickClock,
            Constants.AppDrawerFlag.SetClickDate,
            Constants.AppDrawerFlag.SetQuoteWidget,
            Constants.AppDrawerFlag.SetDoubleTap -> {
                viewModel.selectAppForFlag(app, flag, appPosition)
                findNavController().popBackStack()
                return
            }
            else -> { /* Launch app */ }
        }
        
        clearAppBadge(app.activityPackage)
        val appsRepo = com.github.gezimos.inkos.data.repository.AppsRepository.getInstance(requireContext().applicationContext as android.app.Application)
        if (viewModel.isAppLocked(app)) {
            promptBiometric(
                onSuccess = {
                    if (appsRepo.launchSyntheticOrSystemApp(requireContext(), app.activityPackage, this, app.shortcutId)) return@promptBiometric
                    viewModel.launchApp(app)
                },
                title = getString(R.string.biometric_authenticate_to_open, app.label)
            )
        } else {
            if (appsRepo.launchSyntheticOrSystemApp(requireContext(), app.activityPackage, this, app.shortcutId)) return
            viewModel.launchApp(app)
        }
    }

    private fun handleAppDelete(app: AppListItem) {
        val appsRepo = com.github.gezimos.inkos.data.repository.AppsRepository.getInstance(requireContext().applicationContext as android.app.Application)
        if (appsRepo.isPinnedShortcut(app)) {
            val unpinned = appsRepo.unpinShortcut(app)
            if (unpinned) {
                AppFolders.removeApp(requireContext(), AppFolders.keyOf(app))
                showShortToast(getString(R.string.toast_shortcut_unpinned))
                viewModel.refreshAppListAfterUninstall(includeHiddenApps = false)
            } else {
                showShortToast(getString(R.string.toast_unpin_failed))
            }
            return
        }

        if (app.shortcutId != null) {
            val key = "${app.activityPackage}|${app.shortcutId}|${app.user}"
            val allShortcuts = try {
                com.github.gezimos.inkos.helper.system.getAllAppShortcuts(requireContext())
            } catch (_: Exception) { emptyList() }
            val effectiveSelected = if (!prefs.hasSelectedAppShortcutsBeenSet()) {
                com.github.gezimos.inkos.helper.system.computeDefaultShortcutSelection(allShortcuts, BuildConfig.APPLICATION_ID).toMutableSet()
            } else {
                prefs.selectedAppShortcuts.toMutableSet()
            }
            effectiveSelected.remove(key)
            AppFolders.removeApp(requireContext(), key)
            viewModel.setSelectedAppShortcuts(effectiveSelected)
            viewModel.refreshAppListAfterUninstall(includeHiddenApps = false)
            showShortToast(getString(R.string.toast_shortcut_removed))
            return
        }

        if (requireContext().isSystemApp(app.activityPackage)) {
            showShortToast(getString(R.string.can_not_delete_system_apps))
        } else {
            val intent = Intent(Intent.ACTION_DELETE).apply {
                data = "package:${app.activityPackage}".toUri()
                if (app.user != android.os.Process.myUserHandle()) {
                    putExtra(Intent.EXTRA_USER, app.user)
                }
            }
            pendingUninstallPackage = app.activityPackage
            uninstallLauncher.launch(intent)
        }
    }

    private fun clearAppBadge(packageName: String) {
        if (Constants.isAppFolder(packageName)) return
        val notificationManager = com.github.gezimos.inkos.services.NotificationManager.getInstance(requireContext())
        val info = notificationManager.notificationInfoState.value[packageName] ?: return
        if (info.category == android.app.Notification.CATEGORY_TRANSPORT) return
        notificationManager.updateBadgeNotification(packageName, null)
        if (prefs.clearConversationOnAppOpen) {
            notificationManager.conversationNotificationsState.value[packageName]?.forEach { conversation ->
                (conversation.conversationId as String?)?.let { id ->
                    notificationManager.removeConversationNotification(packageName, id)
                }
            }
        }
    }

    private fun isFolderAppChecked(state: AppsDrawerState, app: AppListItem): Boolean {
        val key = AppFolders.keyOf(app)
        return state.selectedFolderApps.any { AppFolders.keyOf(it) == key }
    }

    private fun toggleFolderApp(state: AppsDrawerState, app: AppListItem) {
        val key = AppFolders.keyOf(app)
        val index = state.selectedFolderApps.indexOfFirst { AppFolders.keyOf(it) == key }
        if (index >= 0) state.selectedFolderApps.removeAt(index) else state.selectedFolderApps.add(app)
    }

    private fun saveFolderApps(state: AppsDrawerState) {
        val id = folderId ?: return
        AppFolders.setApps(requireContext(), id, state.selectedFolderApps.map { AppFolders.keyOf(it) })
        findNavController().popBackStack()
    }

    private fun openFolderMenu() {
        val id = folderId ?: return
        val folder = AppFolders.get(requireContext(), id) ?: return
        dialogManager.showFolderMenu(
            id = id,
            onEdit = { openFolderEditor(id) },
            onRename = { name -> viewModel.renameApp(folder.packageName, name, flag) }
        )
    }

    private fun openFolderEditor(id: String? = folderId) {
        if (id == null) return
        findNavController().navigate(
            R.id.appsFragment,
            androidx.core.os.bundleOf("flag" to Constants.AppDrawerFlag.EditAppFolder.toString(), "folderId" to id)
        )
    }

    private fun handleRenameApp(app: AppListItem, newName: String) {
        if (newName == "RESET_TO_ORIGINAL") {
            viewModel.renameApp(app.activityPackage, "", flag, app.shortcutId)
        } else {
            viewModel.renameApp(app.activityPackage, newName, flag, app.shortcutId)
        }
    }

    private fun handleHideShowApp(f: Constants.AppDrawerFlag, app: AppListItem) {
        viewModel.hideOrShowApp(f, app)
        if (f == Constants.AppDrawerFlag.HiddenApps && viewModel.getPrefs().hiddenApps.isEmpty()) {
            findNavController().popBackStack()
        }
    }

    private fun handleLockApp(app: AppListItem, onSuccess: () -> Unit) {
        promptBiometric(
            onSuccess = {
                viewModel.toggleAppLock(app)
                onSuccess()
            },
            title = if (viewModel.isAppLocked(app)) getString(R.string.biometric_authenticate_to_unlock) else getString(R.string.biometric_authenticate_to_lock)
        )
    }

    private fun handleInfoApp(app: AppListItem) {
        openAppInfo(requireContext(), app.user, app.activityPackage)
    }

    private fun promptBiometric(onSuccess: () -> Unit, title: String = getString(R.string.biometric_authenticate)) {
        val biometricManager = BiometricManager.from(requireContext())
        val canAuth = biometricManager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
        )
        if (canAuth != BiometricManager.BIOMETRIC_SUCCESS) {
            Toast.makeText(requireContext(), getString(R.string.toast_biometric_unavailable), Toast.LENGTH_SHORT).show()
            return
        }

        val executor = ContextCompat.getMainExecutor(requireContext())
        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                try {
                    onSuccess()
                } catch (_: Exception) {}
            }

        }

        val biometricPrompt = BiometricPrompt(this, executor, callback)
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setNegativeButtonText(getString(R.string.cancel))
            .build()

        biometricPrompt.authenticate(promptInfo)
    }

    override fun onResume() {
        super.onResume()
        if (flag == Constants.AppDrawerFlag.SetHomeApp ||
            flag == Constants.AppDrawerFlag.SetSwipeLeft ||
            flag == Constants.AppDrawerFlag.SetSwipeRight ||
            flag == Constants.AppDrawerFlag.SetSwipeUp ||
            flag == Constants.AppDrawerFlag.SetSwipeDown ||
            flag == Constants.AppDrawerFlag.SetClickClock ||
            flag == Constants.AppDrawerFlag.SetClickDate ||
            flag == Constants.AppDrawerFlag.SetQuoteWidget ||
            flag == Constants.AppDrawerFlag.SetDoubleTap ||
            flag == Constants.AppDrawerFlag.EditFavorites ||
            flag == Constants.AppDrawerFlag.EditHiddenApps ||
            flag == Constants.AppDrawerFlag.EditOnlineApps ||
            flag == Constants.AppDrawerFlag.EditAppFolder
        ) {
            EditModeHelper.exitEditMode()
        }
        val act = activity as? com.github.gezimos.inkos.MainActivity ?: return
        act.pageNavigationHandler = object : com.github.gezimos.inkos.MainActivity.PageNavigationHandler {
            override val handleDpadAsPage: Boolean = false

            override fun pageUp() {
                try {
                    viewModel.requestAppDrawerPageUp()
                } catch (_: Exception) {}
            }

            override fun pageDown() {
                try {
                    viewModel.requestAppDrawerPageDown()
                } catch (_: Exception) {}
            }
        }
    }

    override fun onPause() {
        try { hideKeyboard() } catch (_: Exception) {}
        super.onPause()
        val act = activity as? com.github.gezimos.inkos.MainActivity ?: return
        if (act.pageNavigationHandler != null) act.pageNavigationHandler = null
        try {
            viewModel.clearTypedCharReplay()
        } catch (_: Exception) {}
        act.suppressKeyForwarding = false
    }
}
