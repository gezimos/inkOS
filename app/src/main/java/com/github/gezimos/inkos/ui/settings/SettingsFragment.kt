package com.github.gezimos.inkos.ui.settings

import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RoundedCorner
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import android.Manifest
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.InvertColors
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.OfflineBolt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.SwipeVertical
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.verticalScroll
import kotlinx.coroutines.flow.first
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import com.github.gezimos.inkos.ui.common.gestureHelper
import kotlinx.coroutines.launch
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.core.os.bundleOf
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.github.gezimos.common.isBiometricEnabled
import com.github.gezimos.inkos.BuildConfig
import com.github.gezimos.inkos.EinkHelper
import com.github.gezimos.inkos.MainViewModel
import com.github.gezimos.inkos.R
import com.github.gezimos.inkos.data.ClockModule
import com.github.gezimos.inkos.data.ClockStyles
import com.github.gezimos.inkos.data.Constants
import com.github.gezimos.inkos.data.Constants.Action
import com.github.gezimos.inkos.data.Constants.AppDrawerFlag
import com.github.gezimos.inkos.ui.dialogs.TypeElement
import com.github.gezimos.inkos.ui.dialogs.fadingScroll
import com.github.gezimos.inkos.ui.dialogs.bottomFade
import com.github.gezimos.inkos.ui.dialogs.SettingRow
import com.github.gezimos.inkos.helper.apps.AppFolders
import com.github.gezimos.inkos.ui.dialogs.TypographyEditor
import com.github.gezimos.inkos.data.Constants.Theme.Dark
import com.github.gezimos.inkos.data.Prefs
import com.github.gezimos.inkos.helper.ui.EditModeHelper
import com.github.gezimos.inkos.helper.icon.IconPackUtility
import com.github.gezimos.inkos.helper.system.LanguageHelper
import com.github.gezimos.inkos.helper.ui.ShapeHelper
import com.github.gezimos.inkos.helper.system.getHexForOpacity
import com.github.gezimos.inkos.helper.system.getTrueSystemFont
import com.github.gezimos.inkos.helper.system.isinkosDefault
import com.github.gezimos.inkos.helper.system.openAppInfo
import com.github.gezimos.inkos.helper.system.showStatusBar
import com.github.gezimos.inkos.helper.apps.AppReloader
import com.github.gezimos.inkos.helper.apps.ProfileManager
import com.github.gezimos.inkos.helper.system.VibrationHelper
import com.github.gezimos.inkos.listener.DeviceAdmin
import com.github.gezimos.inkos.style.SettingsTheme
import com.github.gezimos.inkos.style.rememberScreenScale
import com.github.gezimos.inkos.style.scaled
import com.github.gezimos.inkos.ui.settings.SettingsComposable.PageHeader
import com.github.gezimos.inkos.ui.settings.SettingsComposable.PageIndicator
import com.github.gezimos.inkos.ui.settings.SettingsComposable.SettingsBody
import com.github.gezimos.inkos.ui.settings.SettingsComposable.SettingsHomeItem
import com.github.gezimos.inkos.ui.settings.SettingsComposable.SettingsSelect
import com.github.gezimos.inkos.ui.settings.SettingsComposable.SettingsSwitch
import com.github.gezimos.inkos.ui.settings.SettingsComposable.SettingsTitle
import com.github.gezimos.inkos.style.Theme
import com.github.gezimos.inkos.ui.dialogs.SheetTabRow
import com.github.gezimos.inkos.ui.dialogs.SheetTitle
import com.github.gezimos.inkos.ui.settings.getChosenThemeDisplayName
import com.github.gezimos.inkos.ui.dialogs.ComposeBottomSheetHost
import com.github.gezimos.inkos.ui.dialogs.ComposeDialogManager
import com.github.gezimos.inkos.services.ActionService
import com.github.gezimos.common.openAccessibilitySettings
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import androidx.core.net.toUri

// ---------------------------------------------------------------------------
// Route
// ---------------------------------------------------------------------------

sealed interface SettingsRoute {
    data object Home : SettingsRoute
    data object Features : SettingsRoute
    data object Drawer : SettingsRoute
    data object LookFeel : SettingsRoute
    data object Gestures : SettingsRoute
    data object DpadKeypad : SettingsRoute
    data object Fonts : SettingsRoute
    data object Notifications : SettingsRoute
    data object Advanced : SettingsRoute
    data object Support : SettingsRoute
    data object Extras : SettingsRoute
    data class Tab(val key: String, val index: Int, val titleRes: Int) : SettingsRoute

    fun title(context: Context): String = when (this) {
        Home -> context.getString(R.string.settings_name)
        Features -> context.getString(R.string.settings_home_title)
        Drawer -> context.getString(R.string.app_drawer)
        LookFeel -> context.getString(R.string.look_feel_settings_title)
        Gestures -> context.getString(R.string.gestures_settings_title)
        DpadKeypad -> context.getString(R.string.dpad_keypad_settings_title)
        Fonts -> context.getString(R.string.fonts_settings_title)
        Notifications -> context.getString(R.string.notification_section)
        Advanced -> context.getString(R.string.advanced_settings_title)
        Support -> context.getString(R.string.settings_support_title)
        Extras -> context.getString(R.string.extra_features)
        is Tab -> context.getString(titleRes)
    }
}

// ---------------------------------------------------------------------------
// Fragment
// ---------------------------------------------------------------------------

class SettingsFragment : Fragment() {

    private lateinit var prefs: Prefs
    private lateinit var viewModel: MainViewModel
    private lateinit var deviceManager: DevicePolicyManager
    private lateinit var componentName: ComponentName
    private lateinit var dialogBuilder: ComposeDialogManager

    private var currentRoute by mutableStateOf<SettingsRoute>(SettingsRoute.Home)
    private val backStack = mutableListOf<SettingsRoute>()
    private val scrollStack = mutableListOf<Int>()
    private var lastScroll = 0
    private var restoreScroll = 0

    // Page indicator state
    private var currentPage by mutableStateOf(0)
    private var pageCount by mutableStateOf(1)

    // Scroll infrastructure
    private lateinit var contentComposeView: ComposeView

    private var onCustomFontSelected: ((Typeface, String) -> Unit)? = null
    private val fontPickerLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val fontFile = copyFontToInternalStorage(uri)
            if (fontFile != null) {
                try {
                    val typeface = Typeface.createFromFile(fontFile)
                    typeface.style
                    onCustomFontSelected?.invoke(typeface, fontFile.absolutePath)
                } catch (e: Exception) {
                    e.printStackTrace()
                    dialogBuilder.showErrorDialog(
                        requireContext(),
                        title = getString(R.string.error_invalid_font_title),
                        message = getString(R.string.error_invalid_font_message)
                    )
                }
            } else {
                dialogBuilder.showErrorDialog(
                    requireContext(),
                    title = getString(R.string.error_file_copy_title),
                    message = getString(R.string.error_file_copy_message)
                )
            }
        }
    }

    // Calendar permission
    private val calendarPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.refreshEvents(requireContext())
        }
    }

    // Contacts permission
    private val contactsPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.setAppDrawerSearchContactsEnabled(true)
        }
    }

    // Audio/music permission
    private val audioPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.setAppDrawerSearchMusicEnabled(true)
        }
    }

    // File search folder picker
    private val settingsFolderPickerLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        uri?.let {
            requireContext().contentResolver.takePersistableUriPermission(
                it, Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
    }

    // ------------------------------------------------------------------
    // Navigation helpers
    // ------------------------------------------------------------------

    fun openClockFunction() = navigateTo(SettingsRoute.Tab("clock", 1, R.string.row_clock_function))

    private fun navigateTo(route: SettingsRoute) {
        backStack.add(currentRoute)
        scrollStack.add(lastScroll)
        restoreScroll = 0
        currentRoute = route
        resetScroll()
    }

    private fun routeFor(name: String): SettingsRoute? = when (name) {
        "Notifications" -> SettingsRoute.Notifications
        "LookFeel" -> SettingsRoute.LookFeel
        "Drawer" -> SettingsRoute.Drawer
        "Gestures" -> SettingsRoute.Gestures
        "DpadKeypad" -> SettingsRoute.DpadKeypad
        "Fonts" -> SettingsRoute.Fonts
        "Advanced" -> SettingsRoute.Advanced
        "Extras" -> SettingsRoute.Extras
        "Support" -> SettingsRoute.Support
        else -> null
    }

    fun openRoute(name: String) {
        val route = routeFor(name) ?: return
        if (route != currentRoute) navigateTo(route)
    }

    private fun navigateBack(): Boolean {
        if (backStack.isNotEmpty()) {
            currentRoute = backStack.removeAt(backStack.lastIndex)
            restoreScroll = scrollStack.removeLastOrNull() ?: 0
            resetScroll()
            return true
        }
        return false
    }

    // Signal to Compose to reset scroll position
    private var scrollResetTrigger by mutableStateOf(0)

    private fun resetScroll() {
        currentPage = 0
        pageCount = 1
        scrollResetTrigger++
    }

    // ------------------------------------------------------------------
    // onCreateView
    // ------------------------------------------------------------------

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewModel = ViewModelProvider(requireActivity())[MainViewModel::class.java]
        prefs = viewModel.getPrefs()
        viewModel.isinkosDefault()
        arguments?.getString("initialRoute")?.let { routeName ->
            val route = routeFor(routeName)
            if (route != null) {
                backStack.add(SettingsRoute.Home)
                scrollStack.add(0)
                currentRoute = route
            }
        }
        val context = requireContext()
        deviceManager = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        componentName = ComponentName(context, DeviceAdmin::class.java)
        checkAdminPermission()
        dialogBuilder = ComposeDialogManager(context, requireActivity())

        val backgroundColor = getHexForOpacity(context)
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(backgroundColor)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, bars.top, 0, bars.bottom)
            insets
        }

        // Back handling
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (!navigateBack()) {
                        try { findNavController().popBackStack() } catch (_: Exception) {}
                    }
                }
            }
        )

        // --- Sticky header ---
        val headerView = ComposeView(context)
        fun updateHeader() {
            headerView.setContent {
                val uiState by viewModel.homeUiState.collectAsState()
                val isDark = uiState.appTheme == Dark
                val settingsSize = (uiState.settingsSize - 3)
                val route = currentRoute
                val navController = findNavController()

                SettingsTheme(isDark) {
                    Column(Modifier.fillMaxWidth()) {
                        if (route is SettingsRoute.Home) {
                            val textIslandsShape = uiState.textIslandsShape
                            val supportButtonShape = remember(textIslandsShape) {
                                ShapeHelper.getRoundedCornerShape(
                                    textIslandsShape = textIslandsShape,
                                    pillRadius = 50.dp
                                )
                            }
                            PageHeader(
                                iconRes = R.drawable.ic_inkos,
                                title = stringResource(R.string.settings_name),
                                onClick = {
                                    val popped = try {
                                        navController.popBackStack(R.id.mainFragment, false)
                                    } catch (_: Exception) { false }
                                    if (!popped) {
                                        try {
                                            val navOptions = androidx.navigation.NavOptions.Builder()
                                                .setPopUpTo(navController.graph.startDestinationId, true)
                                                .build()
                                            navController.navigate(R.id.mainFragment, null, navOptions)
                                        } catch (_: Exception) {
                                            navController.navigate(R.id.mainFragment)
                                        }
                                    }
                                },
                                showStatusBar = uiState.showStatusBar,
                                pageIndicator = {
                                    val interactionSource = remember { MutableInteractionSource() }
                                    val isFocused = interactionSource.collectIsFocusedAsState().value
                                    val textColor = Theme.colors.text
                                    val bgColor = Theme.colors.background
                                    Text(
                                        text = stringResource(R.string.buy_me_a_coffee),
                                        style = SettingsTheme.typography.title,
                                        fontSize = if (settingsSize > 0) (settingsSize * 1.2).sp else TextUnit.Unspecified,
                                        color = if (isFocused) bgColor else textColor,
                                        modifier = Modifier
                                            .padding(start = 8.dp)
                                            .clip(supportButtonShape)
                                            .background(if (isFocused) textColor else Color.Transparent)
                                            .border(
                                                width = 2.dp,
                                                color = textColor,
                                                shape = supportButtonShape
                                            )
                                            .clickable(
                                                interactionSource = interactionSource,
                                                indication = null
                                            ) {
                                                try { context.startActivity(Intent(Intent.ACTION_VIEW, "https://buymeacoffee.com/gezimos".toUri())) } catch (_: Exception) {}
                                            }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                },
                                titleFontSize = if (settingsSize > 0) (settingsSize * 1.5).sp else TextUnit.Unspecified
                            )
                        } else {
                            PageHeader(
                                iconRes = R.drawable.ic_back,
                                title = route.title(requireContext()),
                                onClick = { navigateBack() },
                                showStatusBar = uiState.showStatusBar,
                                pageIndicator = {
                                    PageIndicator(currentPage = currentPage, pageCount = pageCount)
                                },
                                titleFontSize = if (settingsSize > 0) (settingsSize * 1.5).sp else TextUnit.Unspecified
                            )
                        }
                    }
                }
            }
        }
        updateHeader()
        root.addView(headerView)

        // --- Scrollable content (Compose-level paged scrolling via gestureHelper) ---
        contentComposeView = ComposeView(context).apply {
            setContent {
                val uiState by viewModel.homeUiState.collectAsState()
                val isDark = if (currentRoute is SettingsRoute.LookFeel || (currentRoute as? SettingsRoute.Tab)?.key == "background")
                    prefs.getResolvedTheme() == Dark
                else uiState.appTheme == Dark
                val settingsSize = (uiState.settingsSize - 3)

                SettingsTheme(isDark) {
                    val scrollState = rememberScrollState()
                    val scope = rememberCoroutineScope()
                    val overlapFraction = 0.2f

                    // Reset scroll when route changes
                    val resetTrigger = scrollResetTrigger
                    LaunchedEffect(scrollState) {
                        androidx.compose.runtime.snapshotFlow { scrollState.value }.collect { lastScroll = it }
                    }
                    LaunchedEffect(resetTrigger) {
                        val target = restoreScroll
                        if (target > 0) {
                            kotlinx.coroutines.withTimeoutOrNull(500) {
                                androidx.compose.runtime.snapshotFlow { scrollState.maxValue }.first { it >= target }
                            }
                        }
                        scrollState.scrollTo(target)
                    }

                    // Page calculation from scroll state
                    val viewportHeightPx = remember { mutableIntStateOf(0) }
                    LaunchedEffect(scrollState.value, scrollState.maxValue, viewportHeightPx.intValue) {
                        val vp = viewportHeightPx.intValue
                        if (vp <= 0) return@LaunchedEffect
                        val overlap = (vp * overlapFraction).toInt()
                        val step = (vp - overlap).coerceAtLeast(1)
                        val maxScroll = scrollState.maxValue.coerceAtLeast(0)
                        val pages = if (maxScroll <= 0) 1 else (1 + ((maxScroll + step - 1) / step))
                        var bestPage = 0
                        var bestDist = kotlin.math.abs(scrollState.value)
                        for (i in 1 until pages) {
                            val pageStart = (i * step).coerceAtMost(maxScroll)
                            val dist = kotlin.math.abs(scrollState.value - pageStart)
                            if (dist < bestDist) { bestPage = i; bestDist = dist }
                        }
                        if (bestPage != currentPage || pages != pageCount) {
                            currentPage = bestPage
                            pageCount = pages
                            updateHeader()
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .onSizeChanged { viewportHeightPx.intValue = it.height }
                            .gestureHelper(
                                onVerticalPageMove = { delta ->
                                    val vp = viewportHeightPx.intValue
                                    if (vp <= 0) return@gestureHelper
                                    val overlap = (vp * overlapFraction).toInt()
                                    val step = (vp - overlap).coerceAtLeast(1)
                                    val maxScroll = scrollState.maxValue.coerceAtLeast(0)
                                    val pages = if (maxScroll <= 0) 1 else (1 + ((maxScroll + step - 1) / step))
                                    val targetPage = (currentPage + delta).coerceIn(0, pages - 1)
                                    if (targetPage != currentPage) {
                                        val targetScroll = (targetPage * step).coerceAtMost(maxScroll)
                                        scope.launch { scrollState.scrollTo(targetScroll) }
                                    }
                                }
                            )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .bottomFade(scrollState)
                                .verticalScroll(scrollState, enabled = false)
                        ) {
                            SettingsRouteContent(settingsSize.sp)
                        }
                    }
                }
            }
        }

        root.addView(
            contentComposeView,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        root.post {
            root.clipToPadding = false
        }

        return root
    }

    // ------------------------------------------------------------------
    // Content router
    // ------------------------------------------------------------------

    @Composable
    private fun SettingsRouteContent(fontSize: TextUnit) {
        when (val route = currentRoute) {
            is SettingsRoute.Tab -> TabContent(route)
            SettingsRoute.Home -> SettingsHomeContent(fontSize)
            SettingsRoute.Features -> FeaturesContent(fontSize)
            SettingsRoute.Drawer -> DrawerContent(fontSize)
            SettingsRoute.LookFeel -> LookFeelContent(fontSize)
            SettingsRoute.Gestures -> GesturesContent(fontSize)
            SettingsRoute.DpadKeypad -> DpadKeypadContent(fontSize)
            SettingsRoute.Fonts -> FontsContent(fontSize)
            SettingsRoute.Notifications -> NotificationsContent(fontSize)
            SettingsRoute.Advanced -> AdvancedContent(fontSize)
            SettingsRoute.Support -> SupportContent(fontSize)
            SettingsRoute.Extras -> ExtrasContent(fontSize)
        }
    }

    private fun checkAdminPermission() {
        val isAdmin: Boolean = deviceManager.isAdminActive(componentName)
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P)
            viewModel.setLockModeOn(isAdmin)
    }

    // ==================================================================
    // HOME
    // ==================================================================

    @Composable
    private fun SettingsHomeContent(fontSize: TextUnit) {
        val titleFontSize = if (fontSize.isSpecified) (fontSize.value * 1.5).sp else fontSize
        val privateSpaceManager = remember { ProfileManager(requireContext()) }
        Column(modifier = Modifier.fillMaxWidth()) {
            SettingsHomeItem(
                title = stringResource(R.string.settings_home_title),
                imageVector = Icons.Rounded.Widgets,
                description = stringResource(R.string.desc_home_settings),
                titleFontSize = titleFontSize,
                onClick = { navigateTo(SettingsRoute.Features) },
            )
            SettingsHomeItem(
                title = stringResource(R.string.app_drawer),
                imageVector = Icons.Rounded.FilterList,
                description = stringResource(R.string.desc_drawer_settings),
                titleFontSize = titleFontSize,
                onClick = { navigateTo(SettingsRoute.Drawer) },
            )
            SettingsHomeItem(
                title = stringResource(R.string.fonts_settings_title),
                imageVector = Icons.Rounded.FormatSize,
                description = stringResource(R.string.desc_fonts_settings),
                titleFontSize = titleFontSize,
                onClick = { navigateTo(SettingsRoute.Fonts) },
            )
            SettingsHomeItem(
                title = stringResource(R.string.settings_look_feel_title),
                imageVector = Icons.Filled.InvertColors,
                description = stringResource(R.string.desc_look_feel_settings),
                titleFontSize = titleFontSize,
                onClick = { navigateTo(SettingsRoute.LookFeel) },
            )
            SettingsHomeItem(
                title = stringResource(R.string.settings_gestures_title),
                imageVector = Icons.Rounded.SwipeVertical,
                description = stringResource(R.string.desc_gestures_settings),
                titleFontSize = titleFontSize,
                onClick = { navigateTo(SettingsRoute.Gestures) },
            )
            SettingsHomeItem(
                title = stringResource(R.string.dpad_keypad_settings_title),
                imageVector = Icons.Rounded.Dialpad,
                description = stringResource(R.string.desc_dpad_keypad_settings),
                titleFontSize = titleFontSize,
                onClick = { navigateTo(SettingsRoute.DpadKeypad) },
            )
            SettingsHomeItem(
                title = stringResource(R.string.notification_section),
                imageVector = Icons.Rounded.Notifications,
                description = stringResource(R.string.desc_notifications_settings),
                titleFontSize = titleFontSize,
                onClick = { navigateTo(SettingsRoute.Notifications) },
            )
            if (privateSpaceManager.isPrivateSpaceSupported() &&
                privateSpaceManager.isPrivateSpaceSetUp(showToast = false, launchSettings = false)
            ) {
                SettingsHomeItem(
                    title = stringResource(R.string.private_space),
                    imageVector = Icons.Rounded.Lock,
                    description = stringResource(R.string.desc_private_space),
                    titleFontSize = titleFontSize,
                    onClick = {
                        privateSpaceManager.togglePrivateSpaceLock(
                            showToast = true,
                            launchSettings = true
                        )
                    }
                )
            }
            if (privateSpaceManager.hasWorkProfile()) {
                SettingsHomeItem(
                    title = stringResource(R.string.work_profile) +
                            if (privateSpaceManager.isWorkProfilePaused()) stringResource(R.string.work_profile_paused_suffix) else "",
                    imageVector = Icons.Rounded.Star,
                    description = stringResource(R.string.desc_work_profile),
                    titleFontSize = titleFontSize,
                    onClick = {
                        privateSpaceManager.toggleWorkProfile(showToast = true)
                    }
                )
            }
            SettingsHomeItem(
                title = stringResource(R.string.settings_advanced_title) +
                        if (!isinkosDefault(requireContext())) "*" else "",
                imageVector = Icons.Rounded.Settings,
                description = stringResource(R.string.desc_advanced_settings),
                titleFontSize = titleFontSize,
                onClick = { navigateTo(SettingsRoute.Advanced) },
            )
            SettingsHomeItem(
                title = stringResource(R.string.extra_features),
                imageVector = Icons.Rounded.OfflineBolt,
                description = stringResource(R.string.desc_extras_settings),
                titleFontSize = titleFontSize,
                onClick = { navigateTo(SettingsRoute.Extras) },
            )
            SettingsHomeItem(
                title = stringResource(R.string.about),
                imageVector = Icons.Rounded.Info,
                description = stringResource(R.string.desc_about),
                titleFontSize = titleFontSize,
                onClick = { navigateTo(SettingsRoute.Support) },
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // ==================================================================
    // SUPPORT
    // ==================================================================

    @Composable
    private fun SupportContent(fontSize: TextUnit) {
        val titleFontSize = if (fontSize.isSpecified) (fontSize.value * 1.5).sp else fontSize
        val context = androidx.compose.ui.platform.LocalContext.current

        Column(modifier = Modifier.fillMaxSize()) {
            SettingsTitle(text = stringResource(R.string.donate), fontSize = titleFontSize)
            SettingsHomeItem(
                title = stringResource(R.string.buy_me_a_coffee),
                imageVector = Icons.Rounded.Coffee,
                description = stringResource(R.string.desc_buy_coffee),
                titleFontSize = titleFontSize,
                onClick = {
                    try { context.startActivity(Intent(Intent.ACTION_VIEW, "https://buymeacoffee.com/gezimos".toUri())) } catch (_: Exception) {}
                }
            )
            SettingsHomeItem(
                title = stringResource(R.string.github_sponsors),
                imageVector = Icons.Rounded.Favorite,
                description = stringResource(R.string.desc_github_sponsor),
                titleFontSize = titleFontSize,
                onClick = {
                    try { context.startActivity(Intent(Intent.ACTION_VIEW, "https://github.com/sponsors/gezimos".toUri())) } catch (_: Exception) {}
                }
            )
            SettingsTitle(text = stringResource(R.string.community), fontSize = titleFontSize)
            SettingsHomeItem(
                title = stringResource(R.string.report_issues),
                imageVector = Icons.Rounded.BugReport,
                description = stringResource(R.string.desc_report_bugs),
                titleFontSize = titleFontSize,
                onClick = {
                    try { context.startActivity(Intent(Intent.ACTION_VIEW, "https://github.com/gezimos/inkOS/issues".toUri())) } catch (_: Exception) {}
                }
            )
            SettingsHomeItem(
                title = stringResource(R.string.reddit_inkos),
                imageVector = Icons.Rounded.Forum,
                description = stringResource(R.string.desc_reddit_community),
                titleFontSize = titleFontSize,
                onClick = {
                    try {
                        try { context.startActivity(Intent(Intent.ACTION_VIEW, "reddit://r/inkos".toUri())) }
                        catch (_: Exception) { context.startActivity(Intent(Intent.ACTION_VIEW, "https://reddit.com/r/inkos".toUri())) }
                    } catch (_: Exception) {}
                }
            )
            SettingsTitle(text = stringResource(R.string.about), fontSize = titleFontSize)
            SettingsHomeItem(
                title = "${stringResource(R.string.app_version)} v${BuildConfig.VERSION_NAME}",
                imageVector = Icons.Rounded.Info,
                description = stringResource(R.string.desc_app_version),
                titleFontSize = titleFontSize,
                onClick = { openAppInfo(context, android.os.Process.myUserHandle(), BuildConfig.APPLICATION_ID) }
            )
            SettingsHomeItem(
                title = stringResource(R.string.font_license_ofl),
                imageVector = Icons.Rounded.TextFields,
                description = stringResource(R.string.desc_font_license),
                titleFontSize = titleFontSize,
                onClick = { dialogBuilder.showFontLicenseSheet() }
            )
            SettingsHomeItem(
                title = stringResource(R.string.credits),
                imageVector = Icons.Rounded.Code,
                description = stringResource(R.string.desc_credits_open_source_prefix) + stringResource(R.string.desc_open_source),
                titleFontSize = titleFontSize,
                onClick = {}
            )
        }
    }

    // ==================================================================
    // EXTRAS
    // ==================================================================

    @Composable
    private fun ExtrasContent(fontSize: TextUnit) {
        val titleFontSize = if (fontSize.isSpecified) (fontSize.value * 1.5).sp else fontSize
        val uiState by viewModel.homeUiState.collectAsState()
        val isMuditaDevice = remember { EinkHelper.isMuditaKompakt() }
        Column(modifier = Modifier.fillMaxSize()) {
            if (isMuditaDevice) {
                SettingsTitle(text = stringResource(R.string.eink_auto_mode), fontSize = titleFontSize)
                SettingsSelect(icon = Icons.Rounded.AutoMode, 
                    title = stringResource(R.string.eink_auto_mode),
                    option = stringResource(EinkHelper.modeNameRes(uiState.einkHelperMode)),
                    fontSize = titleFontSize,
                    description = stringResource(R.string.desc_eink_mode),
                    onClick = {
                        val newMode = EinkHelper.nextMode(uiState.einkHelperMode)
                        viewModel.setEinkHelperMode(newMode)
                        (requireActivity() as? com.github.gezimos.inkos.MainActivity)?.setMeinkMode(newMode)
                    }
                )
            }
            SettingsTitle(text = stringResource(R.string.extra_features), fontSize = titleFontSize)
            SettingsSwitch(icon = Icons.Rounded.Refresh, 
                text = stringResource(R.string.auto_eink_refresh), fontSize = titleFontSize,
                description = stringResource(R.string.desc_eink_auto_refresh),
                defaultState = uiState.einkRefreshEnabled,
                onCheckedChange = { viewModel.setEinkRefreshEnabled(it) }
            )
            if (uiState.einkRefreshEnabled) {
                SettingsSwitch(icon = Icons.Rounded.Home, 
                    text = stringResource(R.string.auto_refresh_home_only), fontSize = titleFontSize,
                    description = stringResource(R.string.desc_eink_home_only),
                    defaultState = uiState.einkRefreshHomeButtonOnly,
                    onCheckedChange = { viewModel.setEinkRefreshHomeButtonOnly(it) }
                )
            }
            SettingsSelect(icon = Icons.Rounded.Timer, 
                title = stringResource(R.string.eink_refresh_delay), option = "${uiState.einkRefreshDelay} ms", fontSize = titleFontSize,
                description = stringResource(R.string.desc_eink_interval),
                onClick = {
                    dialogBuilder.showSliderDialog(
                        context = requireContext(), title = getString(R.string.eink_refresh_delay),
                        minValue = Constants.MIN_EINK_REFRESH_DELAY, maxValue = Constants.MAX_EINK_REFRESH_DELAY,
                        currentValue = uiState.einkRefreshDelay.toInt(),
                                defaultValue = Prefs.defaults(requireContext()).einkRefreshDelay,
                        onValueSelected = { newDelay -> viewModel.setEinkRefreshDelay(((newDelay + 12) / 25) * 25) }
                    )
                }
            )
            SettingsSelect(icon = Icons.Rounded.HourglassBottom, 
                title = stringResource(R.string.screen_time),
                option = if (uiState.screenTimeSplit > 0 || uiState.showUnlockCount) stringResource(R.string.enabled) else stringResource(R.string.disabled),
                fontSize = titleFontSize,
                description = stringResource(R.string.desc_screen_time),
                onClick = { com.github.gezimos.inkos.helper.ui.EditModeHelper.showScreenTimeSettings(requireContext(), this@SettingsFragment, prefs) }
            )
        }
    }

    // ==================================================================
    // ADVANCED
    // ==================================================================

    @Composable
    private fun AdvancedContent(fontSize: TextUnit) {
        val titleFontSize = if (fontSize.isSpecified) (fontSize.value * 1.5).sp else fontSize
        val changeLauncherText = if (!isinkosDefault(requireContext())) {
            R.string.advanced_settings_set_as_default_launcher
        } else {
            R.string.advanced_settings_change_default_launcher
        }
        val uiState by viewModel.homeUiState.collectAsState()
        Column(modifier = Modifier.fillMaxWidth()) {
            val languageTags = LanguageHelper.TAGS
            val languageLabels = languageTags.map { LanguageHelper.displayName(requireContext(), it) }
            val currentLanguageIndex = languageTags.indexOf(prefs.appLanguage).coerceAtLeast(0)
            SettingsSelect(icon = Icons.Rounded.Language, 
                title = stringResource(R.string.app_language),
                option = languageLabels[currentLanguageIndex],
                fontSize = titleFontSize,
                description = stringResource(R.string.desc_app_language),
                onClick = {
                    dialogBuilder.showSingleChoiceDialog(
                        context = requireContext(), options = languageLabels.toTypedArray(),
                        titleResId = R.string.app_language, selectedIndex = currentLanguageIndex,
                        onItemSelected = { selectedLabel ->
                            val idx = languageLabels.indexOf(selectedLabel)
                            if (idx >= 0 && languageTags[idx] != prefs.appLanguage) {
                                prefs.appLanguage = languageTags[idx]
                                LanguageHelper.apply(languageTags[idx])
                            }
                        }
                    )
                }
            )
            val biometricAvailable = requireContext().isBiometricEnabled()
            SettingsHomeItem(
                imageVector = Icons.Rounded.Lock,
                title = stringResource(R.string.locks_title),
                description = stringResource(R.string.desc_locks),
                titleFontSize = titleFontSize,
                onClick = { com.github.gezimos.inkos.helper.ui.EditModeHelper.showLockSettings(requireContext(), this@SettingsFragment, prefs, biometricAvailable) }
            )
            SettingsHomeItem(
                imageVector = Icons.Rounded.Backup,
                title = stringResource(R.string.advanced_settings_backup_restore_title),
                description = stringResource(R.string.desc_backup_restore),
                titleFontSize = titleFontSize,
                onClick = { dialogBuilder.showBackupRestoreDialog() }
            )
            SettingsHomeItem(
                imageVector = Icons.Rounded.IosShare,
                title = stringResource(R.string.theme_export_import),
                description = stringResource(R.string.desc_theme_export_import),
                titleFontSize = titleFontSize,
                onClick = { dialogBuilder.showThemeDialog() }
            )
            SettingsHomeItem(
                imageVector = Icons.Rounded.Home,
                title = stringResource(changeLauncherText) + if (!isinkosDefault(requireContext())) "*" else "",
                description = stringResource(R.string.desc_change_default_launcher),
                titleFontSize = titleFontSize,
                onClick = { requireContext().startActivity(Intent(android.provider.Settings.ACTION_HOME_SETTINGS)) }
            )
            SettingsHomeItem(
                imageVector = Icons.Rounded.School,
                title = stringResource(R.string.onboarding),
                description = stringResource(R.string.desc_onboarding),
                titleFontSize = titleFontSize,
                onClick = {
                    prefs.commitFirstOpen(true)
                    prefs.commitGuideShown(false)
                    prefs.commitThemePickerShown(false)
                    AppReloader.restartApp(requireContext())
                }
            )
            SettingsHomeItem(
                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                title = stringResource(R.string.guide),
                description = stringResource(R.string.desc_guide),
                titleFontSize = titleFontSize,
                onClick = { findNavController().navigate(R.id.guideFragment) }
            )
            SettingsHomeItem(
                imageVector = Icons.Rounded.NewReleases,
                title = stringResource(R.string.update_title),
                description = stringResource(R.string.desc_update),
                titleFontSize = titleFontSize,
                onClick = { findNavController().navigate(R.id.updateFragment) }
            )
            SettingsHomeItem(
                imageVector = Icons.Rounded.RestartAlt,
                title = stringResource(R.string.advanced_settings_restart_title),
                description = stringResource(R.string.desc_restart_inkos),
                titleFontSize = titleFontSize,
                onClick = { AppReloader.restartApp(requireContext()) }
            )
            SettingsHomeItem(
                imageVector = Icons.AutoMirrored.Rounded.ExitToApp,
                title = stringResource(R.string.settings_exit_inkos_title),
                description = stringResource(R.string.desc_exit_inkos),
                titleFontSize = titleFontSize,
                onClick = { exitLauncher() }
            )
        }
    }

    private fun exitLauncher() {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(Intent.createChooser(intent, getString(R.string.chooser_choose_launcher)))
    }

    // ==================================================================
    // FEATURES
    // ==================================================================

    @Composable
    private fun TabContent(route: SettingsRoute.Tab) {
        val context = requireContext()
        val fragment = this@SettingsFragment
        val dm = remember(route) { ComposeDialogManager(context, requireActivity()) }
        val onUpdate: () -> Unit = {}
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SettingsTheme.color.horizontalPadding)
        ) {
            when (route.key) {
                "gestures" -> EditModeHelper.GesturesTab(context, fragment, prefs, route.index, dm, onUpdate)
                "notifications" -> EditModeHelper.NotificationsTab(context, fragment, prefs, route.index, dm, onUpdate)
                "drawer" -> EditModeHelper.DrawerTab(context, fragment, prefs, route.index, dm, onUpdate, settingsFolderPickerLauncher, contactsPermissionLauncher, audioPermissionLauncher)
                "background" -> EditModeHelper.BackgroundTab(context, fragment, prefs, route.index, dm, onUpdate)
                "apps" -> EditModeHelper.AppsTab(context, fragment, prefs, route.index, dm, onUpdate)
                "clock" -> EditModeHelper.ClockTab(context, fragment, prefs, route.index, dm, onUpdate)
                "date" -> EditModeHelper.DateTab(context, fragment, prefs, route.index, dm, onUpdate)
                "bottomWidget" -> EditModeHelper.BottomWidgetTab(context, fragment, prefs, route.index, dm, onUpdate)
                "media" -> EditModeHelper.MediaWidgetTab(fragment, dm, onUpdate)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    @Composable
    private fun FeaturesContent(fontSize: TextUnit) {
        val titleFontSize = if (fontSize.isSpecified) (fontSize.value * 1.5).sp else fontSize
        val homeUiState by viewModel.homeUiState.collectAsState()

        @Composable
        fun row(titleRes: Int, descRes: Int, key: String, tab: Int, icon: androidx.compose.ui.graphics.vector.ImageVector, option: String = "") {
            SettingsSelect(
                icon = icon,
                title = stringResource(titleRes),
                option = option,
                fontSize = titleFontSize,
                description = stringResource(descRes),
                onClick = { navigateTo(SettingsRoute.Tab(key, tab, titleRes)) }
            )
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            SettingsTitle(text = stringResource(R.string.home_item_apps), fontSize = titleFontSize)
            row(R.string.row_app_style, R.string.desc_tab_style, "apps", 0, Icons.Rounded.Menu)
            row(R.string.row_app_icons, R.string.desc_icons_sheet, "apps", 1, Icons.Rounded.Apps)
            row(R.string.row_pages_other, R.string.desc_apps_sheet, "apps", 2, Icons.Rounded.Layers,
                "${homeUiState.homeAppsNum}/${if (homeUiState.homePagesNum > 0) homeUiState.homePagesNum.toString() else stringResource(R.string.pages_auto)}")

            val effectiveClockStyle = homeUiState.effectiveClockStyle
            val dateBuiltIn = homeUiState.hasClock && ClockStyles.hasBuiltInDate(effectiveClockStyle)
            val moduleName = stringResource(ClockModule.nameRes(homeUiState.clockModule))
            SettingsTitle(text = stringResource(R.string.clock_section), fontSize = titleFontSize)
            row(R.string.row_clock_style, R.string.desc_tab_style, "clock", 0, Icons.Rounded.Schedule, moduleName)
            row(R.string.row_clock_function, R.string.desc_tab_function, "clock", 1, Icons.Rounded.Checklist)
            row(R.string.row_clock_gestures, R.string.desc_tab_gestures, "clock", 2, Icons.Rounded.TouchApp)

            SettingsTitle(text = stringResource(R.string.date_section), fontSize = titleFontSize)
            row(R.string.row_date_style, R.string.desc_tab_style, "date", 0, Icons.Rounded.CalendarToday, if (dateBuiltIn) moduleName else stringResource(homeUiState.dateStyle.labelRes))
            row(R.string.row_date_function, R.string.desc_tab_function, "date", 1, Icons.Rounded.Checklist)
            row(R.string.row_date_gestures, R.string.desc_tab_gestures, "date", 2, Icons.Rounded.TouchApp)

            val bottomWidgetLabels = mapOf(
                Constants.BottomWidgetType.Disabled.value to stringResource(R.string.bottom_widget_disabled),
                Constants.BottomWidgetType.Quote.value to stringResource(R.string.bottom_widget_quote),
                Constants.BottomWidgetType.Events.value to stringResource(R.string.bottom_widget_events),
                Constants.BottomWidgetType.AndroidWidget.value to stringResource(R.string.bottom_widget_android),
                Constants.BottomWidgetType.Shortcuts.value to stringResource(R.string.bottom_widget_shortcuts),
                Constants.BottomWidgetType.TotalUsage.value to stringResource(R.string.bottom_widget_total_usage),
                Constants.BottomWidgetType.PageDots.value to stringResource(R.string.bottom_widget_page_dots),
                Constants.BottomWidgetType.Media.value to stringResource(R.string.bottom_widget_media)
            )
            SettingsTitle(text = stringResource(R.string.bottom_widget), fontSize = titleFontSize)
            row(R.string.choose_android_widget, R.string.desc_bottom_widget, "bottomWidget", 0, Icons.Rounded.Widgets, bottomWidgetLabels[homeUiState.bottomWidgetType] ?: stringResource(R.string.bottom_widget_disabled))
            row(R.string.row_widget_style, R.string.desc_tab_style, "bottomWidget", 1, Icons.Rounded.TextFields)
            row(R.string.row_widget_gestures, R.string.desc_tab_gestures, "bottomWidget", 2, Icons.Rounded.TouchApp)
            if (homeUiState.bottomWidgetType != Constants.BottomWidgetType.Media.value) {
                val styleLabels = listOf(stringResource(R.string.option_default), stringResource(R.string.audio_widget_style_minimal), stringResource(R.string.audio_widget_style_card), stringResource(R.string.audio_widget_style_cover))
                row(R.string.auto_media_widget_section, R.string.desc_audio_widget, "media", 0, Icons.Rounded.MusicNote,
                    if (homeUiState.showAudioWidget) styleLabels.getOrElse(homeUiState.audioWidgetStyle) { styleLabels[0] } else stringResource(R.string.disabled))
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // ==================================================================
    // DRAWER
    // ==================================================================

    @Composable
    private fun DrawerContent(fontSize: TextUnit) {
        val navController = findNavController()
        val titleFontSize = if (fontSize.isSpecified) (fontSize.value * 1.5).sp else fontSize
        val uiState by viewModel.homeUiState.collectAsState()
        val drawerState by viewModel.appsDrawerUiState.collectAsState()
        Column {
            SettingsSelect(icon = Icons.Rounded.Apps, 
                title = stringResource(R.string.app_drawer),
                option = if (drawerState.appList.isEmpty()) stringResource(R.string.option_none_widget) else "${drawerState.appList.size}" + stringResource(R.string.option_apps_count_suffix),
                fontSize = titleFontSize,
                description = stringResource(R.string.desc_all_apps),
                onClick = { navController.navigate(R.id.appsFragment, bundleOf("flag" to AppDrawerFlag.LaunchApp.toString())) }
            )
            SettingsSelect(icon = Icons.Rounded.VisibilityOff, 
                title = stringResource(R.string.settings_hidden_apps_title),
                option = if (drawerState.hiddenApps.isEmpty()) stringResource(R.string.option_none_widget) else "${drawerState.hiddenApps.size}" + stringResource(R.string.count_hidden_suffix),
                fontSize = titleFontSize,
                description = stringResource(R.string.desc_hidden_apps),
                onClick = {
                    viewModel.getHiddenApps()
                    navController.navigate(R.id.appsFragment, bundleOf("flag" to AppDrawerFlag.HiddenApps.toString()))
                }
            )
            val folderCount = remember(drawerState.appList) { AppFolders.all(requireContext()).size }
            SettingsSelect(icon = Icons.Rounded.Folder, 
                title = stringResource(R.string.tooltip_app_folders_title),
                option = if (folderCount == 0) stringResource(R.string.option_none_widget) else "$folderCount",
                fontSize = titleFontSize,
                description = stringResource(R.string.desc_app_folders),
                onClick = { showFoldersSheet() }
            )
            SettingsSelect(icon = Icons.Rounded.Bolt, 
                title = getString(R.string.app_shortcuts),
                description = stringResource(R.string.desc_app_shortcuts),
                option = run {
                    val allShortcuts = com.github.gezimos.inkos.helper.system.getAllAppShortcuts(requireContext())
                    val settingsPairs = com.github.gezimos.inkos.helper.search.SettingsSearchHelper.asShortcutItems(requireContext())
                    val validKeys = allShortcuts.map { it.key }.toSet() + settingsPairs.map { it.first }.toSet()
                    val selectedRaw = prefs.selectedAppShortcuts
                    val selectionBeenSet = prefs.hasSelectedAppShortcutsBeenSet()
                    val effectiveSelection = if (!selectionBeenSet) {
                        com.github.gezimos.inkos.helper.system.computeDefaultShortcutSelection(allShortcuts, BuildConfig.APPLICATION_ID)
                    } else {
                        selectedRaw.filter { validKeys.contains(it) }.toSet()
                    }
                    if (allShortcuts.isEmpty()) stringResource(R.string.option_none_widget)
                    else if (effectiveSelection.isEmpty()) stringResource(R.string.option_none_widget)
                    else "${effectiveSelection.size}"
                },
                fontSize = titleFontSize,
                onClick = {
                    val allShortcuts = com.github.gezimos.inkos.helper.system.getAllAppShortcuts(requireContext())
                    val settingsPairs = com.github.gezimos.inkos.helper.search.SettingsSearchHelper.asShortcutItems(requireContext())
                    if (allShortcuts.isEmpty() && settingsPairs.isEmpty()) {
                        android.widget.Toast.makeText(requireContext(), getString(R.string.no_app_shortcuts), android.widget.Toast.LENGTH_SHORT).show()
                        return@SettingsSelect
                    }
                    val systemItems = settingsPairs.map { com.github.gezimos.inkos.ui.dialogs.ShortcutItem(it.first, it.second) }
                    val inkosShortcuts = allShortcuts.filter { it.packageName == BuildConfig.APPLICATION_ID && it.shortcutId.startsWith("inkos_") }
                    val pinnedShortcuts = allShortcuts.filter { it.isPinned && it.packageName != BuildConfig.APPLICATION_ID }
                    val appShortcuts = allShortcuts.filter { !it.isPinned && it.packageName != BuildConfig.APPLICATION_ID }
                    val inkosItems = inkosShortcuts.map { com.github.gezimos.inkos.ui.dialogs.ShortcutItem(it.key, it.label) }
                    val pinnedItems = pinnedShortcuts.map { com.github.gezimos.inkos.ui.dialogs.ShortcutItem(it.key, it.label) }
                    val pm = requireContext().packageManager
                    val appGroups = appShortcuts.groupBy { it.packageName }.map { (pkg, shortcuts) ->
                        val appName = try { pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString() } catch (_: Exception) { pkg.substringAfterLast('.') }
                        com.github.gezimos.inkos.ui.dialogs.ShortcutGroup(
                            groupName = appName,
                            items = shortcuts.map { com.github.gezimos.inkos.ui.dialogs.ShortcutItem(it.key, it.label) }
                        )
                    }.sortedBy { it.groupName.lowercase() }
                    val validKeys = allShortcuts.map { it.key }.toSet() + settingsPairs.map { it.first }.toSet()
                    val selectedRaw = prefs.selectedAppShortcuts
                    val selectionBeenSet = prefs.hasSelectedAppShortcutsBeenSet()
                    val effectiveSelection = if (!selectionBeenSet) {
                        com.github.gezimos.inkos.helper.system.computeDefaultShortcutSelection(allShortcuts, BuildConfig.APPLICATION_ID)
                    } else {
                        selectedRaw.filter { validKeys.contains(it) }.toSet()
                    }
                    if (selectionBeenSet && effectiveSelection.size < selectedRaw.size) {
                        viewModel.setSelectedAppShortcuts(effectiveSelection)
                    }
                    dialogBuilder.showTabbedShortcutsDialog(
                        title = getString(R.string.app_shortcuts), appGroups = appGroups,
                        inkosItems = inkosItems, systemItems = systemItems, pinnedItems = pinnedItems,
                        selectedKeys = effectiveSelection,
                        onSelectionChanged = { selected -> viewModel.setSelectedAppShortcuts(selected) }
                    )
                }
            )
            SettingsTitle(text = stringResource(R.string.customizations), fontSize = titleFontSize)
            SettingsSelect(icon = Icons.Rounded.TextFields, 
                title = stringResource(R.string.tab_style),
                option = "${uiState.appDrawerGap} · ${uiState.appDrawerSize}",
                fontSize = titleFontSize,
                description = stringResource(R.string.desc_drawer_customizations),
                onClick = { openDrawerSheet(0) }
            )
            val sourcesOn = listOf(
                uiState.appDrawerSearchContactsEnabled, uiState.appDrawerSearchWebEnabled, uiState.appDrawerSearchSettingsEnabled,
                uiState.appDrawerSearchMusicEnabled, uiState.appDrawerSearchFilesEnabled, uiState.appDrawerSearchHiddenAppsEnabled
            ).count { it }
            SettingsSelect(icon = Icons.Rounded.Search, 
                title = stringResource(R.string.search_sources),
                option = if (uiState.appDrawerSearchEnabled) "$sourcesOn/6" else stringResource(R.string.disabled),
                fontSize = titleFontSize,
                description = stringResource(R.string.desc_search_sources),
                onClick = { openDrawerSheet(1) }
            )
            val sortOrderLabels = listOf(stringResource(R.string.option_az), stringResource(R.string.option_most_used), stringResource(R.string.option_last_used))
            SettingsSelect(icon = Icons.Rounded.FilterList, 
                title = stringResource(R.string.filtering),
                option = sortOrderLabels.getOrElse(drawerState.appDrawerSortOrder.coerceIn(0, 2)) { sortOrderLabels[0] },
                fontSize = titleFontSize,
                description = stringResource(R.string.desc_filtering_sheet),
                onClick = { openDrawerSheet(2) }
            )
        }
    }

    private fun showFoldersSheet() {
        if (!isAdded) return
        val context = requireContext()
        val folders = AppFolders.all(context)
        dialogBuilder.showSheet {
            Column(modifier = Modifier.fillMaxWidth()) {
                SheetTitle(stringResource(R.string.tooltip_app_folders_title))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 520.dp)
                        .fadingScroll()
                ) {
                    folders.forEach { folder ->
                        val name = prefs.getAppAlias("app_alias_${folder.packageName}").ifEmpty { folder.name }
                        SettingRow(name, getString(R.string.app_folder_count_fmt, folder.apps.size)) {
                            dialogBuilder.dismissAll()
                            openFolderEditor(folder.id)
                        }
                    }
                    SettingRow(stringResource(R.string.app_folder_new), "+") {
                        dialogBuilder.openChild({ if (isAdded) showFoldersSheet() }) {
                            dialogBuilder.showInputDialog(context, getString(R.string.app_folder_new), "", androidx.compose.ui.text.input.KeyboardCapitalization.Sentences) { name ->
                                if (name.isNotBlank()) {
                                    dialogBuilder.onAfterDismiss = null
                                    openFolderEditor(AppFolders.create(context, name))
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }

    private fun openFolderEditor(id: String) {
        if (!isAdded) return
        findNavController().navigate(
            R.id.appsFragment,
            bundleOf("flag" to AppDrawerFlag.EditAppFolder.toString(), "folderId" to id)
        )
    }

    private fun openDrawerSheet(tab: Int) {
        navigateTo(SettingsRoute.Tab("drawer", tab, listOf(R.string.tab_style, R.string.search_sources, R.string.filtering)[tab.coerceIn(0, 2)]))
    }

    // ==================================================================
    // LOOK & FEEL
    // ==================================================================

    @Composable
    private fun LookFeelContent(fontSize: TextUnit) {
        val titleFontSize = if (fontSize.isSpecified) (fontSize.value * 1.5).sp else fontSize
        val uiState by viewModel.homeUiState.collectAsState()
        val isDarkParam = prefs.getResolvedTheme() == Dark
        val navController = findNavController()

        Constants.updateMaxHomePages(requireContext())
        SettingsTheme(isDarkParam) {
            Column(modifier = Modifier.fillMaxSize()) {
                SettingsTitle(text = stringResource(R.string.visibility_display), fontSize = titleFontSize)
                SettingsSelect(icon = Icons.Rounded.Palette, 
                    title = stringResource(R.string.tab_theme),
                    option = remember(uiState.textColor, uiState.backgroundColor) { getChosenThemeDisplayName(requireContext()) },
                    fontSize = titleFontSize,
                    description = stringResource(R.string.desc_theme_sheet),
                    onClick = { navigateTo(SettingsRoute.Tab("background", 0, R.string.tab_theme)) }
                )
                val currentStyleName = when (uiState.iconSourceMode) {
                    0 -> stringResource(R.string.shortcut_letters_short); 2 -> stringResource(R.string.system_default)
                    3 -> { val packs = IconPackUtility.getInstalledIconPacks(requireContext()); packs.firstOrNull { it.first == uiState.selectedIconPackPackage }?.second ?: stringResource(R.string.icon_pack) }
                    4 -> stringResource(R.string.icon_inkos); 5 -> stringResource(R.string.icon_minimal); 6 -> stringResource(R.string.icon_filled); else -> stringResource(R.string.shortcut_letters_short)
                }
                SettingsSelect(icon = Icons.Rounded.Stars, 
                    title = stringResource(R.string.tab_icons),
                    option = if (uiState.showIcons) currentStyleName else stringResource(R.string.disabled),
                    fontSize = titleFontSize,
                    description = stringResource(R.string.desc_icons_sheet),
                    onClick = { navigateTo(SettingsRoute.Tab("apps", 1, R.string.row_app_icons)) }
                )
                val shapeLabels = listOf(stringResource(R.string.option_pill), stringResource(R.string.option_rounded), stringResource(R.string.option_square))
                SettingsSelect(icon = Icons.Rounded.RoundedCorner, 
                    title = stringResource(R.string.tab_islands_corners),
                    option = shapeLabels.getOrElse(uiState.textIslandsShape) { shapeLabels[0] },
                    fontSize = titleFontSize,
                    description = stringResource(R.string.desc_islands_sheet),
                    onClick = { navigateTo(SettingsRoute.Tab("background", 2, R.string.tab_islands_corners)) }
                )
                SettingsTitle(text = stringResource(R.string.system_section), fontSize = titleFontSize)
                SettingsSwitch(icon = Icons.Rounded.Vibration, text = stringResource(R.string.vibration_feedback), fontSize = titleFontSize, description = stringResource(R.string.desc_vibration), defaultState = uiState.hapticFeedback,
                    onCheckedChange = { checked -> viewModel.setHapticFeedback(checked); try { VibrationHelper.setEnabled(checked) } catch (_: Exception) {} })
                val vibrationFormatter: (Int) -> String = { v ->
                    if (v == 0) "0x" else {
                        val s = "%.2f".format(v / 100f).trimEnd('0').trimEnd('.')
                        "${s}x"
                    }
                }
                SettingsSelect(icon = Icons.Rounded.GraphicEq, 
                    title = stringResource(R.string.vibration_strength),
                    option = vibrationFormatter(uiState.vibrationScale),
                    fontSize = titleFontSize,
                    description = stringResource(R.string.desc_vibration_strength),
                    onClick = {
                        dialogBuilder.showSliderDialog(
                            requireContext(),
                            getString(R.string.vibration_strength),
                            0,
                            500,
                            uiState.vibrationScale,
                            liveUpdate = true,
                            step = 25,
                            valueFormatter = vibrationFormatter,
                        defaultValue = Prefs.defaults(requireContext()).vibrationScale
                        ) { value ->
                            viewModel.setVibrationScale(value)
                            try { VibrationHelper.trigger(VibrationHelper.Effect.SOFT) } catch (_: Exception) {}
                        }
                    }
                )
            }
        }
    }

    // ==================================================================
    // GESTURES
    // ==================================================================

    private fun getOpenAppLabel(label: String): String = label
    private fun openAppDisplay(label: String): String = if (label.isEmpty()) getString(R.string.open_app) else label

    private var permissionSheet: ComposeBottomSheetHost? = null
    private fun checkGesturePermission(action: Action) {
        val ctx = context ?: return
        when (action) {
            Action.LockScreen, Action.ShowRecents, Action.OpenNotificationShade,
            Action.OpenQuickSettings, Action.OpenPowerDialog -> {
                if (ActionService.instance() == null) {
                    showGesturePermissionSheet(
                        title = getString(R.string.accessibility_permission_title),
                        message = getString(R.string.accessibility_permission_message),
                        onContinue = { ctx.openAccessibilitySettings() }
                    )
                }
            }
            Action.Brightness -> {
                if (!android.provider.Settings.System.canWrite(ctx)) {
                    showGesturePermissionSheet(
                        title = getString(R.string.write_settings_permission_title),
                        message = getString(R.string.write_settings_permission_message),
                        onContinue = {
                            ctx.startActivity(android.content.Intent(android.provider.Settings.ACTION_MANAGE_WRITE_SETTINGS, android.net.Uri.parse("package:${ctx.packageName}")))
                        }
                    )
                }
            }
            else -> {}
        }
    }

    private fun showGesturePermissionSheet(title: String, message: String, onContinue: () -> Unit) {
        permissionSheet?.dismiss()
        val host = ComposeBottomSheetHost(requireActivity())
        permissionSheet = host
        host.show {
            val screenScale = rememberScreenScale()
            Column(verticalArrangement = Arrangement.spacedBy(12.dp.scaled(screenScale))) {
                SheetTitle(title)
                Text(text = message, style = SettingsTheme.typography.item, color = Theme.colors.text)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { host.dismiss() }) {
                        Text(text = getString(R.string.btn_deny), style = SettingsTheme.typography.button, color = Theme.colors.text)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(onClick = {
                        host.dismiss()
                        onContinue()
                    }) {
                        Text(text = getString(R.string.btn_allow), style = SettingsTheme.typography.button, color = Theme.colors.text)
                    }
                }
            }
        }
    }

    @Composable
    private fun GesturesContent(fontSize: TextUnit) {
        val titleFontSize = if (fontSize.isSpecified) (fontSize.value * 1.5).sp else fontSize
        Column(modifier = Modifier.fillMaxSize()) {
            SettingsTitle(text = stringResource(R.string.tab_gestures), fontSize = titleFontSize)
            listOf(
                Triple(R.string.swipe_movement, R.string.desc_gestures_swipes, 0),
                Triple(R.string.tap_click_actions, R.string.desc_gestures_taps, 1),
                Triple(R.string.other_functions, R.string.desc_gestures_other, 2)
            ).forEach { (title, desc, tab) ->
                SettingsSelect(
                    icon = listOf(Icons.Rounded.Swipe, Icons.Rounded.TouchApp, Icons.Rounded.Tune)[tab],
                    title = stringResource(title),
                    option = "",
                    fontSize = titleFontSize,
                    description = stringResource(desc),
                    onClick = { navigateTo(SettingsRoute.Tab("gestures", tab, title)) }
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // ==================================================================
    // D-PAD & KEYPAD
    // ==================================================================

    @Composable
    private fun DpadKeypadContent(fontSize: TextUnit) {
        val titleFontSize = if (fontSize.isSpecified) (fontSize.value * 1.5).sp else fontSize
        val uiState by viewModel.homeUiState.collectAsState()

        val psm = remember { ProfileManager(requireContext()) }
        val keyActions = Action.entries.filter {
            (psm.isPrivateSpaceSetUp() || it != Action.TogglePrivateSpace) &&
            (psm.hasWorkProfile() || it != Action.ToggleWorkProfile)
        }

        @Composable
        fun keyRow(slot: String, title: String, allowed: List<Action>, enabled: Boolean, description: String? = null) {
            @Suppress("UNUSED_VARIABLE") val appsRevision = uiState.gestureAppsRevision
            val current = uiState.keyActions[slot] ?: Action.Disabled
            val appLabel = getOpenAppLabel(prefs.getKeyApp(slot).activityLabel)
            SettingsSelect(
                icon = if (slot == Constants.KeySlot.VOLUME_DOWN) Icons.AutoMirrored.Rounded.VolumeDown else Icons.AutoMirrored.Rounded.VolumeUp,
                title = title,
                option = if (current == Action.OpenApp) openAppDisplay(appLabel) else current.string(),
                fontSize = titleFontSize,
                enabled = enabled,
                description = description,
                onClick = {
                    dialogBuilder.showGestureActionPicker(
                        requireContext(), R.string.dpad_keypad_settings_title,
                        AppDrawerFlag.LaunchApp, allowed, current, appLabel, viewModel,
                        resetAction = Prefs.defaults(requireContext()).getKeyAction(slot)
                    ) { action, app ->
                        if (action == Action.OpenApp && app != null) viewModel.setKeyApp(slot, app)
                        else viewModel.setKeyAction(slot, action)
                        view?.postDelayed({ checkGesturePermission(action) }, 300)
                    }
                }
            )
        }

        @Composable
        fun keypadCell(
            slot: String?,
            modifier: Modifier,
            label: String? = null,
            enabled: Boolean = true,
            cellHeight: Dp? = null,
            icon: androidx.compose.ui.graphics.vector.ImageVector? = null
        ) {
            @Suppress("UNUSED_VARIABLE") val appsRevision = uiState.gestureAppsRevision
            val current = if (slot != null) uiState.keyActions[slot] ?: Action.Disabled else Action.Disabled
            val appLabel = if (slot != null) getOpenAppLabel(prefs.getKeyApp(slot).activityLabel) else ""
            val screenScale = rememberScreenScale()
            val shape = remember(prefs.textIslandsShape) {
                ShapeHelper.getRoundedCornerShape(prefs.textIslandsShape, pillRadius = 12.dp, roundedRadius = 4.dp)
            }
            val interactionSource = remember { MutableInteractionSource() }
            val isFocused = interactionSource.collectIsFocusedAsState().value
            val textColor = Theme.colors.text
            val backgroundColor = Theme.colors.background
            val dimmed = textColor.copy(alpha = 0.4f)
            val contentColor = when {
                !enabled -> dimmed
                isFocused -> backgroundColor
                else -> textColor
            }
            Box(
                modifier = modifier
                    .height(cellHeight ?: 52.dp.scaled(screenScale))
                    .border(1.5.dp.scaled(screenScale), if (enabled) textColor else dimmed, shape)
                    .background(if (isFocused && enabled) textColor else Color.Transparent, shape)
                    .clip(shape)
                    .clickable(
                        enabled = enabled && slot != null,
                        interactionSource = interactionSource,
                        indication = null
                    ) {
                        if (slot == null) return@clickable
                        try { VibrationHelper.trigger(VibrationHelper.Effect.CLICK) } catch (_: Exception) {}
                        dialogBuilder.showGestureActionPicker(
                            requireContext(), R.string.dpad_keypad_settings_title,
                            AppDrawerFlag.LaunchApp, keyActions, current, appLabel, viewModel,
                            resetAction = Prefs.defaults(requireContext()).getKeyAction(slot)
                        ) { action, app ->
                            if (action == Action.OpenApp && app != null) viewModel.setKeyApp(slot, app)
                            else viewModel.setKeyAction(slot, action)
                            view?.postDelayed({ checkGesturePermission(action) }, 300)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    val labelFontSize = when {
                        !titleFontSize.isSpecified -> TextUnit.Unspecified
                        cellHeight != null -> (titleFontSize.value * 0.6f).sp
                        else -> titleFontSize
                    }
                    if (icon != null) {
                        androidx.compose.material3.Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(
                                if (cellHeight != null) 16.dp.scaled(screenScale) else 22.dp.scaled(screenScale)
                            )
                        )
                    } else {
                        Text(
                            text = label ?: slot?.let { Constants.KeySlot.label(it) } ?: "",
                            style = SettingsTheme.typography.title,
                            fontSize = labelFontSize,
                            color = contentColor
                        )
                    }
                    if (current != Action.Disabled) {
                        val optionFontSize = if (titleFontSize.isSpecified) {
                            (titleFontSize.value * 0.55f).sp
                        } else 10.sp
                        Text(
                            text = if (current == Action.OpenApp) appLabel else current.string(),
                            style = SettingsTheme.typography.item,
                            fontSize = optionFontSize,
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 2.dp)
                        )
                    }
                }
            }
        }

        @Composable
        fun keypadGrid() {
            val screenScale = rememberScreenScale()
            val gap = 6.dp.scaled(screenScale)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = SettingsTheme.color.horizontalPadding, vertical = gap),
                verticalArrangement = Arrangement.spacedBy(gap)
            ) {
                val cellHeight = 52.dp.scaled(screenScale)
                val halfHeight = (cellHeight - gap) / 2
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    keypadCell(Constants.KeySlot.DPAD_LEFT, Modifier.weight(1f), icon = Icons.Rounded.KeyboardArrowLeft)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(gap)
                    ) {
                        keypadCell(null, Modifier.fillMaxWidth(), enabled = false, cellHeight = halfHeight, icon = Icons.Rounded.KeyboardArrowUp)
                        keypadCell(null, Modifier.fillMaxWidth(), enabled = false, cellHeight = halfHeight, icon = Icons.Rounded.KeyboardArrowDown)
                    }
                    keypadCell(Constants.KeySlot.DPAD_RIGHT, Modifier.weight(1f), icon = Icons.Rounded.KeyboardArrowRight)
                }
                Constants.KeySlot.KEYPAD_ROWS.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(gap)
                    ) {
                        row.forEach { slot ->
                            keypadCell(slot, Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        @Composable
        fun tapExample(fontSize: TextUnit, matchNumbers: Boolean, matchNames: Boolean) {
            if (!matchNumbers && !matchNames) return
            val screenScale = rememberScreenScale()
            val shape = remember(prefs.textIslandsShape) {
                ShapeHelper.getRoundedCornerShape(prefs.textIslandsShape, pillRadius = 12.dp, roundedRadius = 4.dp)
            }
            val textColor = Theme.colors.text
            val smallSize = if (fontSize.isSpecified) (fontSize.value * 0.65f).sp else 12.sp
            val digits = stringResource(R.string.keys_tap_example_query)
            val numberResult = stringResource(R.string.keys_tap_example_number)
            val nameResult = stringResource(R.string.keys_tap_example_name)
            val results = buildList {
                if (matchNumbers) add(numberResult)
                if (matchNames) add(nameResult)
            }

            // Types the digits one by one and reveals the matches alongside them, then starts over.
            var typed by remember(results) { mutableIntStateOf(0) }
            LaunchedEffect(results) {
                while (true) {
                    typed = 0
                    kotlinx.coroutines.delay(900)
                    while (typed < digits.length) {
                        kotlinx.coroutines.delay(450)
                        typed++
                    }
                    kotlinx.coroutines.delay(2200)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = SettingsTheme.color.horizontalPadding, vertical = 6.dp.scaled(screenScale))
                    .border(1.5.dp.scaled(screenScale), textColor, shape)
                    .clip(shape)
                    .padding(horizontal = 12.dp.scaled(screenScale), vertical = 10.dp.scaled(screenScale)),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(6.dp.scaled(screenScale))
            ) {
                Text(
                    text = digits.take(typed).ifEmpty { "_" },
                    style = SettingsTheme.typography.title,
                    fontSize = fontSize,
                    color = textColor,
                    textAlign = TextAlign.Start
                )
                val showResults = typed >= digits.length
                results.forEach { result ->
                    Text(
                        text = if (showResults) result else "",
                        style = SettingsTheme.typography.item,
                        fontSize = smallSize,
                        color = textColor,
                        maxLines = 1,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.height(with(LocalDensity.current) { smallSize.toDp() * 1.4f })
                    )
                }
            }
        }

        val selectedTab = remember { mutableIntStateOf(0) }

        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.padding(horizontal = SettingsTheme.color.horizontalPadding)) {
                SheetTabRow(
                    selectedIndex = selectedTab.intValue,
                    tabs = listOf(
                        { Text(text = stringResource(R.string.keys_tab_hold), style = SettingsTheme.typography.item, fontSize = titleFontSize, color = LocalContentColor.current) },
                        { Text(text = stringResource(R.string.keys_tab_tap), style = SettingsTheme.typography.item, fontSize = titleFontSize, color = LocalContentColor.current) }
                    ),
                    onTabSelected = { selectedTab.intValue = it }
                )
            }

            when (selectedTab.intValue) {
                0 -> {
                    SettingsTitle(text = stringResource(R.string.keys_section), fontSize = titleFontSize)
                    SettingsBody(text = stringResource(R.string.keys_hold_intro), fontSize = titleFontSize)
                    keypadGrid()

                    SettingsTitle(text = stringResource(R.string.volume_section), fontSize = titleFontSize)
                    keyRow(Constants.KeySlot.VOLUME_UP, stringResource(R.string.volume_up_key), keyActions, true)
                    keyRow(Constants.KeySlot.VOLUME_DOWN, stringResource(R.string.volume_down_key), keyActions, true)
                }

                else -> {
                    var tapDial by remember { mutableStateOf(prefs.numberKeyTapDial) }
                    var matchNumbers by remember { mutableStateOf(prefs.dialMatchNumbers) }
                    var matchNames by remember { mutableStateOf(prefs.dialMatchNames) }

                    SettingsTitle(text = stringResource(R.string.number_keys_section), fontSize = titleFontSize)
                    SettingsBody(text = stringResource(R.string.keys_tap_intro), fontSize = titleFontSize)
                    tapExample(titleFontSize, matchNumbers, matchNames)
                    SettingsSwitch(icon = Icons.Rounded.Dialpad, 
                        text = stringResource(R.string.keys_tap_dial),
                        fontSize = titleFontSize,
                        description = stringResource(R.string.desc_keys_tap_dial),
                        defaultState = tapDial,
                        onCheckedChange = { enabled ->
                            tapDial = enabled
                            prefs.numberKeyTapDial = enabled
                        }
                    )

                    SettingsTitle(text = stringResource(R.string.dial_matching_section), fontSize = titleFontSize)
                    if (!com.github.gezimos.inkos.helper.search.ContactsHelper.hasContactsPermission(requireContext())) {
                        SettingsSelect(icon = Icons.Rounded.Contacts, 
                            title = stringResource(R.string.events_grant_permission),
                            option = "",
                            fontSize = titleFontSize,
                            description = stringResource(R.string.desc_dial_contacts_permission),
                            onClick = { contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS) }
                        )
                    }
                    SettingsSwitch(icon = Icons.Rounded.Pin, 
                        text = stringResource(R.string.dial_match_numbers),
                        fontSize = titleFontSize,
                        description = stringResource(R.string.desc_dial_match_numbers),
                        defaultState = matchNumbers,
                        onCheckedChange = { enabled ->
                            matchNumbers = enabled
                            prefs.dialMatchNumbers = enabled
                        }
                    )
                    SettingsSwitch(icon = Icons.Rounded.SortByAlpha, 
                        text = stringResource(R.string.dial_match_names),
                        fontSize = titleFontSize,
                        description = stringResource(R.string.desc_dial_match_names),
                        defaultState = matchNames,
                        onCheckedChange = { enabled ->
                            matchNames = enabled
                            prefs.dialMatchNames = enabled
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // ==================================================================
    // FONTS
    // ==================================================================

    @Composable
    private fun FontsContent(fontSize: TextUnit) {
        val titleFontSize = if (fontSize.isSpecified) (fontSize.value * 1.5).sp else fontSize
        val homeUiState by viewModel.homeUiState.collectAsState()
        var universalFontState by remember { mutableStateOf(prefs.universalFont) }
        var universalFontEnabledState by remember(typoRevision.intValue) { mutableStateOf(prefs.universalFontEnabled) }
        val defaultLettersTitle = stringResource(R.string.shortcut_letters_short)
        @Suppress("UNUSED_VARIABLE") val revision = typoRevision.intValue
        @Suppress("UNUSED_VARIABLE") val weights = homeUiState.fontWeights

        Column(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                SettingsTitle(text = stringResource(R.string.universal_custom_font), fontSize = titleFontSize, modifier = Modifier.weight(1f))
                Text(
                    text = stringResource(R.string.reset_all),
                    style = SettingsTheme.typography.button,
                    fontSize = if (titleFontSize.isSpecified) (titleFontSize.value * 0.7).sp else 14.sp,
                    modifier = Modifier.padding(end = SettingsTheme.color.horizontalPadding).clickable {
                        viewModel.resetFontsToDefault()
                        viewModel.setSettingsSize(16); viewModel.setAppSize(27); viewModel.setClockSize(48)
                        viewModel.setLabelNotificationsTextSize(16); viewModel.setDateSize(18); viewModel.setQuoteSize(18)
                        viewModel.setLettersTextSize(18); viewModel.setLettersTitleSize(36); viewModel.setNotificationsTextSize(18)
                        viewModel.setLettersTitle(defaultLettersTitle)
                        universalFontState = Constants.FontFamily.PublicSans; universalFontEnabledState = false
                        typoRevision.intValue++
                    }
                )
            }
            SettingsSwitch(icon = Icons.Rounded.FontDownload, text = stringResource(R.string.universal_custom_font), fontSize = titleFontSize,
                description = stringResource(R.string.desc_universal_font),
                defaultState = universalFontEnabledState,
                onCheckedChange = { enabled ->
                    viewModel.setUniversalFontEnabled(enabled); universalFontEnabledState = enabled
                    if (enabled) {
                        val font = prefs.universalFont
                        val fontPath = if (font == Constants.FontFamily.Custom) prefs.getCustomFontPath("universal") else null
                        viewModel.setFontFamily(font); viewModel.setAppsFont(font); viewModel.setClockFont(font)
                        viewModel.setStatusFont(font); viewModel.setLabelNotificationsFont(font); viewModel.setNotificationsFont(font)
                        viewModel.setLettersTitleFont(font); viewModel.setDateFont(font); viewModel.setQuoteFont(font); viewModel.setLettersFont(font)
                        if (font == Constants.FontFamily.Custom && fontPath != null) {
                            for (key in listOf("universal","settings","apps","clock","status","notification","notifications","lettersTitle","date","quote","letters")) viewModel.setCustomFontPath(key, fontPath)
                        }
                    }
                    typoRevision.intValue++
                })
            SettingsSelect(icon = Icons.Rounded.FontDownload, title = stringResource(R.string.universal_custom_font),
                option = TypographyEditor.fontDisplayName(prefs, universalFontState, "universal"), fontSize = titleFontSize,
                description = stringResource(R.string.desc_universal_font_select),
                onClick = {
                    showFontSelectionDialogWithCustoms(R.string.universal_custom_font, "universal") { newFont, customPath ->
                        viewModel.setUniversalFont(newFont); universalFontState = newFont
                        val fontPath = if (newFont == Constants.FontFamily.Custom) customPath else null
                        if (prefs.universalFontEnabled) {
                            viewModel.setFontFamily(newFont); viewModel.setAppsFont(newFont); viewModel.setClockFont(newFont)
                            viewModel.setStatusFont(newFont); viewModel.setLabelNotificationsFont(newFont); viewModel.setNotificationsFont(newFont)
                            viewModel.setLettersTitleFont(newFont); viewModel.setDateFont(newFont); viewModel.setQuoteFont(newFont); viewModel.setLettersFont(newFont)
                            if (newFont == Constants.FontFamily.Custom && fontPath != null) {
                                for (key in listOf("universal","settings","apps","clock","status","notification","notifications","lettersTitle","date","quote","letters")) viewModel.setCustomFontPath(key, fontPath)
                            }
                        }
                        activity?.recreate()
                    }
                }, enabled = prefs.universalFontEnabled)
            TypeElementRow(TypeElement.Settings, titleFontSize)
            SettingsTitle(text = stringResource(R.string.home_fonts), fontSize = titleFontSize)
            TypeElementRow(TypeElement.Apps, titleFontSize)
            TypeElementRow(TypeElement.Clock, titleFontSize)
            TypeElementRow(TypeElement.Date, titleFontSize)
            TypeElementRow(TypeElement.Quote, titleFontSize)
            SettingsTitle(text = stringResource(R.string.cd_notifications), fontSize = titleFontSize)
            TypeElementRow(TypeElement.Labels, titleFontSize)
            TypeElementRow(TypeElement.LettersTitle, titleFontSize)
            TypeElementRow(TypeElement.LettersBody, titleFontSize)
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    private val typoRevision = androidx.compose.runtime.mutableIntStateOf(0)

    @Composable
    private fun TypeElementRow(el: TypeElement, titleFontSize: TextUnit) {
        SettingsSelect(
            icon = when (el) {
                TypeElement.Settings -> Icons.Rounded.Settings
                TypeElement.Apps -> Icons.Rounded.Menu
                TypeElement.Clock -> Icons.Rounded.Schedule
                TypeElement.Date -> Icons.Rounded.CalendarToday
                TypeElement.Quote -> Icons.Rounded.FormatQuote
                TypeElement.Labels -> Icons.Rounded.Notifications
                TypeElement.LettersTitle -> Icons.Rounded.Title
                TypeElement.LettersBody -> Icons.AutoMirrored.Rounded.Notes
            },
            title = stringResource(el.labelRes),
            option = TypographyEditor.summary(requireContext(), prefs, viewModel, el),
            fontSize = titleFontSize,
            description = TypographyEditor.fontNote(requireContext(), prefs, el),
            onClick = { showTypographySheet(el) }
        )
    }

    private fun showTypographySheet(el: TypeElement) {
        if (!isAdded) return
        TypographyEditor.show(
            context = requireContext(),
            dialogManager = dialogBuilder,
            vm = viewModel,
            prefs = prefs,
            el = el,
            pickFont = { done ->
                showFontSelectionDialogWithCustoms(el.pickerRes, el.ctx) { newFont, customPath ->
                    if (prefs.universalFontEnabled) {
                        val differs = newFont != prefs.universalFont ||
                            (newFont == Constants.FontFamily.Custom && customPath != prefs.getCustomFontPath("universal"))
                        if (differs) viewModel.setUniversalFontEnabled(false)
                    }
                    TypographyEditor.setFont(viewModel, el, newFont, customPath)
                    typoRevision.intValue++
                    done()
                }
            },
            onChanged = { typoRevision.intValue++ }
        )
    }

    // --- Font helpers ---

    private fun showFontSelectionDialogWithCustoms(titleResId: Int, contextKey: String, onFontSelected: (Constants.FontFamily, String?) -> Unit) {
        val fontFamilyEntries = com.github.gezimos.inkos.helper.font.FontCoverage.selectable()
            .filter { it != Constants.FontFamily.Custom }
        val context = requireContext()
        val prefs = Prefs(context)
        val builtInFontOptions = fontFamilyEntries.map { it.getString(context) }
        val builtInFonts = fontFamilyEntries.map { it.getFont(context) ?: getTrueSystemFont() }
        val oflFontOptions = fontFamilyEntries.filter { it != Constants.FontFamily.System }.map { it.getString(context) }
        val customFonts = Constants.FontFamily.getAllCustomFonts(context)
        val customFontOptions = customFonts.map { it.first }
        val customFontPaths = customFonts.map { it.second }
        val customFontTypefaces = customFontPaths.map { path -> Constants.FontFamily.Custom.getFont(context, path) ?: getTrueSystemFont() }
        var selectedIndex: Int? = null
        try {
            val currentFont = when (contextKey) { "universal" -> prefs.universalFont; else -> prefs.getFontForContext(contextKey) }
            if (currentFont == Constants.FontFamily.Custom) {
                val path = if (contextKey == "notifications") prefs.getCustomFontPath("notifications") ?: prefs.getCustomFontPath("universal") else prefs.getCustomFontPathForContext(contextKey)
                if (path != null) { val idx = customFontPaths.indexOf(path); if (idx != -1) selectedIndex = builtInFontOptions.size + idx }
            } else { val idx = fontFamilyEntries.indexOf(currentFont); if (idx != -1) selectedIndex = idx }
        } catch (_: Exception) {}
        dialogBuilder.showTabbedFontPicker(
            context = context, titleResId = titleResId,
            builtInOptions = builtInFontOptions, builtInFonts = builtInFonts,
            customOptions = customFontOptions, customFonts = customFontTypefaces,
            selectedIndex = selectedIndex,
            isBuiltInFont = { option -> oflFontOptions.contains(option) },
            onInfoClick = { dialogBuilder.swapSheet { dialogBuilder.showFontLicenseSheet() } },
            addCustomFontLabel = context.getString(R.string.add_custom_font),
            onAddCustomFont = {
                pickCustomFontFile { _, path ->
                    viewModel.setCustomFontPath(contextKey, path); viewModel.addCustomFontPath(path)
                    onFontSelected(Constants.FontFamily.Custom, path); dialogBuilder.dismissAll(); activity?.recreate()
                }
            },
            onItemSelected = { selectedName, isCustom ->
                if (!isCustom) {
                    val builtInIndex = builtInFontOptions.indexOf(selectedName)
                    if (builtInIndex != -1) { onFontSelected(fontFamilyEntries[builtInIndex], null) }
                } else {
                    val customIndex = customFontOptions.indexOf(selectedName)
                    if (customIndex != -1) { val path = customFontPaths[customIndex]; viewModel.setCustomFontPath(contextKey, path); onFontSelected(Constants.FontFamily.Custom, path) }
                }
            },
            onItemDeleted = { deletedName, dismiss ->
                val customIndex = customFontOptions.indexOf(deletedName)
                if (customIndex != -1) {
                    val path = customFontPaths[customIndex]
                    viewModel.removeCustomFontPathByPath(path)
                    val allKeys = prefs.customFontPathMap.filterValues { it == path }.keys
                    for (key in allKeys) {
                        viewModel.setCustomFontPath(key, null)
                        when (key) {
                            "universal" -> viewModel.setUniversalFont(Constants.FontFamily.System)
                            "settings" -> viewModel.setFontFamily(Constants.FontFamily.System)
                            "apps" -> viewModel.setAppsFont(Constants.FontFamily.System)
                            "clock" -> viewModel.setClockFont(Constants.FontFamily.System)
                            "date" -> viewModel.setDateFont(Constants.FontFamily.System)
                            "quote" -> viewModel.setQuoteFont(Constants.FontFamily.System)
                            "notification" -> viewModel.setLabelNotificationsFont(Constants.FontFamily.System)
                            "notifications" -> viewModel.setNotificationsFont(Constants.FontFamily.System)
                            "lettersTitle" -> viewModel.setLettersTitleFont(Constants.FontFamily.System)
                        }
                    }
                    dismiss()
                    showFontSelectionDialogWithCustoms(titleResId, contextKey, onFontSelected)
                }
            }
        )
    }

    private fun pickCustomFontFile(onFontPicked: (Typeface, String) -> Unit) {
        onCustomFontSelected = onFontPicked
        fontPickerLauncher.launch(arrayOf(
            "font/ttf", "font/otf", "application/x-font-ttf",
            "application/x-font-opentype", "application/octet-stream"
        ))
    }

    private fun copyFontToInternalStorage(uri: Uri): File? {
        val fileName = getFileName(uri) ?: "custom_font.ttf"
        val file = File(requireContext().filesDir, fileName)
        try {
            val inputStream: InputStream? = requireContext().contentResolver.openInputStream(uri)
            val outputStream = FileOutputStream(file)
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()
            return file
        } catch (e: Exception) { e.printStackTrace() }
        return null
    }

    private fun getFileName(uri: Uri): String? {
        var name: String? = null
        val cursor = requireContext().contentResolver.query(uri, null, null, null, null)
        cursor?.use { if (it.moveToFirst()) { val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME); if (index >= 0) name = it.getString(index) } }
        return name
    }

    // ==================================================================
    // NOTIFICATIONS
    // ==================================================================


    private fun isNotificationListenerEnabled(context: Context): Boolean {
        return NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)
    }

    @Composable
    private fun NotificationsContent(fontSize: TextUnit) {
        val context = requireContext()
        val titleFontSize = if (fontSize != TextUnit.Unspecified) (fontSize.value * 1.5).sp else fontSize
        val uiState by viewModel.homeUiState.collectAsState()
        val hasNotificationListener = remember(context) { isNotificationListenerEnabled(context) }
        var pushNotificationsEnabled by remember { mutableStateOf(hasNotificationListener) }

        LaunchedEffect(context) {
            val initialListener = isNotificationListenerEnabled(context)
            pushNotificationsEnabled = initialListener
            viewModel.setPushNotificationsEnabled(initialListener)
            while (true) {
                kotlinx.coroutines.delay(1000)
                val hasListener = isNotificationListenerEnabled(context)
                if (pushNotificationsEnabled != hasListener) {
                    pushNotificationsEnabled = hasListener
                    viewModel.setPushNotificationsEnabled(hasListener)
                }
            }
        }

        fun openNotificationListenerSettings() {
            val intent = Intent(android.provider.Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
            try { context.startActivity(intent) }
            catch (_: Exception) {
                try {
                    context.startActivity(Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", context.packageName, null)
                    })
                } catch (_: Exception) {
                    android.widget.Toast.makeText(context, context.getString(R.string.toast_unable_to_open_settings), android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        }

        fun onPushNotificationsToggle(requestedState: Boolean) {
            if (requestedState) {
                val hasListener = isNotificationListenerEnabled(context)
                if (hasListener) { pushNotificationsEnabled = true; viewModel.setPushNotificationsEnabled(true); return }
                openNotificationListenerSettings(); pushNotificationsEnabled = false
            } else { openNotificationListenerSettings() }
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            SettingsSwitch(icon = Icons.Rounded.NotificationsActive, text = stringResource(R.string.push_notifications), fontSize = titleFontSize,
                description = stringResource(R.string.desc_noti_access),
                defaultState = pushNotificationsEnabled, onCheckedChange = { onPushNotificationsToggle(it) })
            SettingsTitle(text = stringResource(R.string.cd_notifications), fontSize = titleFontSize)
            val tabs = listOf(
                Triple(R.string.notification_home, R.string.desc_notif_home, ""),
                Triple(R.string.chat_notifications_section, R.string.desc_notif_chat, ""),
                Triple(R.string.letters_window, R.string.desc_notif_letters, ""),
                Triple(R.string.simple_tray_hub, R.string.desc_notif_tray, "")
            )
            tabs.forEachIndexed { index, (title, desc, option) ->
                SettingsSelect(
                    icon = listOf(Icons.Rounded.Home, Icons.Rounded.Forum, Icons.Rounded.Mail, Icons.Rounded.Inbox)[index],
                    title = stringResource(title),
                    option = option,
                    fontSize = titleFontSize,
                    description = stringResource(desc),
                    enabled = pushNotificationsEnabled,
                    onClick = {
                        navigateTo(SettingsRoute.Tab("notifications", index, title))
                    }
                )
            }
        }
    }
}
