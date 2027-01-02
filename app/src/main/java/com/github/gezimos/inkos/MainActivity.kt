package com.github.gezimos.inkos

import android.Manifest
import android.annotation.SuppressLint
import android.app.WallpaperManager
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.WindowManager.LayoutParams
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresPermission
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.app.NotificationManagerCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import androidx.navigation.findNavController
import com.github.gezimos.common.CrashHandler
import com.github.gezimos.inkos.data.Constants
import com.github.gezimos.inkos.data.Migration
import com.github.gezimos.inkos.data.Prefs
import com.github.gezimos.inkos.databinding.ActivityMainBinding
import com.github.gezimos.inkos.helper.widget.AudioWidgetHelper
import com.github.gezimos.inkos.helper.ui.EditModeHelper
import com.github.gezimos.inkos.helper.system.hideNavigationBar
import com.github.gezimos.inkos.helper.system.isTablet
import com.github.gezimos.inkos.helper.system.showNavigationBar
import com.github.gezimos.inkos.ui.dialogs.ComposeDialogManager
import java.io.BufferedReader
import java.io.FileOutputStream
import java.io.InputStreamReader
import com.github.gezimos.inkos.helper.system.VibrationHelper as VH

class MainActivity : AppCompatActivity() {

    private lateinit var prefs: Prefs
    private lateinit var migration: Migration
    private lateinit var navController: NavController
    private lateinit var viewModel: MainViewModel
    private lateinit var binding: ActivityMainBinding
    private var einkHelper: EinkHelper? = null
    private var wasInBackground: Boolean = false
    var allowEdgeSwipeBack: Boolean = true
    private var backGesture: com.github.gezimos.inkos.helper.input.BackGesture? = null

    // Set when a number key's long press fired, so its key-up does not also run the short press
    @Volatile
    private var digitLongPressKeyCode: Int? = null

    // Don't focus a text field while this is true: the IME would multi-tap the held key
    val isNumberKeyHeld: Boolean get() = digitLongPressKeyCode != null

    // --- Activity Result Launchers ---

    val defaultHomeLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        }

    // Mudita Kompakt only: missed-call and unread-SMS badges for the Mudita Phone/Messages apps.
    private val muditaBadgePermissionsLauncher: ActivityResultLauncher<Array<String>> =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            try {
                com.github.gezimos.inkos.services.DirectBadgeHelper.getInstance(this).start()
            } catch (_: Exception) {}
        }


    private var pendingPermissionResult: ((Boolean) -> Unit)? = null
    private val permissionLauncher: ActivityResultLauncher<String> =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            val cb = pendingPermissionResult
            pendingPermissionResult = null
            cb?.invoke(granted)
        }

    private var pendingMultiPermissionResult: ((Map<String, Boolean>) -> Unit)? = null
    private val multiPermissionLauncher: ActivityResultLauncher<Array<String>> =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
            val cb = pendingMultiPermissionResult
            pendingMultiPermissionResult = null
            cb?.invoke(result)
        }

    fun requestAppPermission(permission: String, onResult: (Boolean) -> Unit) {
        pendingPermissionResult = onResult
        permissionLauncher.launch(permission)
    }

    fun requestAppPermissions(permissions: Array<String>, onResult: (Map<String, Boolean>) -> Unit) {
        pendingMultiPermissionResult = onResult
        multiPermissionLauncher.launch(permissions)
    }

    val backupWriteLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                result.data?.data?.also { uri ->
                    applicationContext.contentResolver.openFileDescriptor(uri, "w")?.use { file ->
                        FileOutputStream(file.fileDescriptor).use { stream ->
                            val prefs = Prefs(applicationContext).saveToString()
                            stream.channel.truncate(0)
                            stream.write(prefs.toByteArray())
                        }
                    }
                }
            }
        }

    val backupReadLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                result.data?.data?.also { uri ->
                    val fileName = uri.lastPathSegment ?: ""
                    val isJsonExtension = fileName.endsWith(".json", ignoreCase = true) ||
                            applicationContext.contentResolver.getType(uri)
                                ?.contains("json") == true
                    if (!isJsonExtension) {
                        ComposeDialogManager(this, this).showErrorDialog(
                            this,
                            getString(R.string.error_invalid_file_title),
                            getString(R.string.error_invalid_file_message)
                        )
                        return@registerForActivityResult
                    }
                    applicationContext.contentResolver.openInputStream(uri).use { inputStream ->
                        val stringBuilder = StringBuilder()
                        BufferedReader(InputStreamReader(inputStream)).use { reader ->
                            var line: String? = reader.readLine()
                            while (line != null) {
                                stringBuilder.append(line)
                                line = reader.readLine()
                            }
                        }
                        val string = stringBuilder.toString()
                        val jsonObj = try {
                            org.json.JSONObject(string)
                        } catch (_: Exception) {
                            ComposeDialogManager(this, this).showErrorDialog(
                                this,
                                getString(R.string.error_invalid_file_title),
                                getString(R.string.error_invalid_file_message)
                            )
                            return@registerForActivityResult
                        }
                        val prefs = Prefs(applicationContext)
                        if (jsonObj.optString("type") == "inkos_theme") {
                            try {
                                prefs.loadThemeFromJson(string)
                                android.widget.Toast.makeText(this, getString(R.string.theme_imported), android.widget.Toast.LENGTH_SHORT).show()
                            } catch (e: Exception) {
                                Log.e("ThemeImport", "Import failed", e)
                                ComposeDialogManager(this, this).showErrorDialog(this, getString(R.string.error_import_failed_title), e.message ?: getString(R.string.error_unknown))
                                return@registerForActivityResult
                            }
                        } else {
                            prefs.clear(deleteFiles = false)
                            prefs.loadFromString(string)
                        }
                    }
                    startActivity(Intent.makeRestartActivityTask(this.intent?.component))
                }
            }
        }

    val themeBackupWriteLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                result.data?.data?.also { uri ->
                    try {
                        val prefs = Prefs(applicationContext)
                        val json = prefs.saveThemeToJson()
                        applicationContext.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray(Charsets.UTF_8))
                        }
                        android.widget.Toast.makeText(this, getString(R.string.theme_exported), android.widget.Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        Log.e("ThemeExport", "Export failed", e)
                        ComposeDialogManager(this, this).showErrorDialog(this, getString(R.string.error_export_failed_title), e.message ?: getString(R.string.error_unknown))
                    }
                }
            }
        }

    val themeBackupReadLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                result.data?.data?.also { uri ->
                    try {
                        val prefs = Prefs(applicationContext)
                        val json = applicationContext.contentResolver.openInputStream(uri)?.use { input ->
                            BufferedReader(InputStreamReader(input)).use { it.readText() }
                        } ?: throw IllegalArgumentException(getString(R.string.error_cannot_read_file))
                        prefs.loadThemeFromJson(json)
                        android.widget.Toast.makeText(this, getString(R.string.theme_imported), android.widget.Toast.LENGTH_SHORT).show()
                        startActivity(Intent.makeRestartActivityTask(this.intent?.component))
                    } catch (e: Exception) {
                        Log.e("ThemeImport", "Import failed", e)
                        ComposeDialogManager(this, this).showErrorDialog(this, getString(R.string.error_import_failed_title), e.message ?: getString(R.string.error_unknown))
                    }
                }
            }
        }

    companion object {
        private const val TAG = "MainActivity"
    }

    private fun isOnboarding(): Boolean {
        if (!::navController.isInitialized) return false
        val destId = navController.currentDestination?.id
        return destId == R.id.onboardingFragment
    }

    private val onBackPressedCallback = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            if (!::navController.isInitialized) return
            val destId = navController.currentDestination?.id
            if (destId == R.id.onboardingFragment) return
            if (destId != R.id.mainFragment) {
                navController.popBackStack()
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (isOnboarding()) return true
        return when (keyCode) {
            KeyEvent.KEYCODE_MENU -> {
                when (navController.currentDestination?.id) {
                    R.id.mainFragment -> {
                        this.findNavController(R.id.nav_host_fragment)
                            .navigate(R.id.action_mainFragment_to_appListFragment)
                        true
                    }

                    else -> false
                }
            }

            KeyEvent.KEYCODE_ESCAPE -> {
                backToHomeScreen()
                true
            }

            KeyEvent.KEYCODE_HOME -> {
                com.github.gezimos.inkos.ui.home.HomeFragmentCompose.sendGoToFirstPageSignal()
                backToHomeScreen()
                true
            }

            KeyEvent.KEYCODE_VOLUME_UP, KeyEvent.KEYCODE_VOLUME_DOWN -> {
                return super.onKeyDown(keyCode, event)
            }

            else -> {
                return super.onKeyDown(keyCode, event)
            }
        }
    }

    interface PageNavigationHandler {
        val handleDpadAsPage: Boolean
        val handlePageKeys: Boolean get() = handleDpadAsPage
        fun pageUp()
        fun pageDown()
    }

    var pageNavigationHandler: PageNavigationHandler? = null

    interface FragmentKeyHandler {
        fun handleKeyEvent(keyCode: Int, event: KeyEvent): Boolean
    }

    var fragmentKeyHandler: FragmentKeyHandler? = null

    var suppressKeyForwarding: Boolean = false

    private var backLongPressHandled = false

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (isOnboarding()) return super.dispatchKeyEvent(event)

        if (event.keyCode == KeyEvent.KEYCODE_BACK) {
            if (backLongPressHandled) {
                if (event.action == KeyEvent.ACTION_UP) backLongPressHandled = false
                return true
            }
            if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount > 0 && EditModeHelper.isEditMode()) {
                backLongPressHandled = true
                EditModeHelper.exitEditMode()
                VH.trigger(VH.Effect.CLICK)
                return true
            }
        }

        // --- Number keys on home: hold runs the assigned action, tap types a phone number ---
        val isDigitKey = com.github.gezimos.inkos.helper.search.SearchHelper.keyEventToDigit(event) != null
        if (isDigitKey) {
            if (event.action == KeyEvent.ACTION_DOWN) {
                if (event.repeatCount == 0) {
                    // Heal a flag left behind by a release that never arrived
                    digitLongPressKeyCode = null
                } else if (digitLongPressKeyCode == event.keyCode) {
                    // Already acted; eat the auto-repeat so it can't type into the new screen
                    return true
                } else if (::navController.isInitialized &&
                    navController.currentDestination?.id == R.id.mainFragment
                ) {
                    // Home only, so digits still auto-repeat in search and the Call screen
                    digitLongPressKeyCode = event.keyCode
                    try {
                        fragmentKeyHandler?.handleKeyEvent(event.keyCode, event)
                    } catch (_: Exception) {}
                    return true
                }
            } else if (event.action == KeyEvent.ACTION_UP &&
                digitLongPressKeyCode == event.keyCode
            ) {
                // The hold already acted, so the release must not also type the digit
                digitLongPressKeyCode = null
                try { viewModel.emitKeyboardPoke() } catch (_: Exception) {}
                return true
            }
        }

        // --- Fragment key handler ---
        val fragHandler = fragmentKeyHandler
        if (event.action == KeyEvent.ACTION_DOWN && fragHandler != null) {
            try {
                if (fragHandler.handleKeyEvent(event.keyCode, event)) return true
            } catch (_: Exception) {}
        }

        val handler = pageNavigationHandler
        if (handler != null) {
            // --- Volume keys for page navigation ---
            // Only the page actions carry off the home screen. Any other binding is a home slot and
            // is left to HomeFragment, so a volume key bound to Search does not hijack this list.
            val volumeSlot = com.github.gezimos.inkos.helper.input.KeyMapperHelper.slotForKeyCode(event.keyCode)
            if (volumeSlot != null && com.github.gezimos.inkos.helper.input.KeyMapperHelper.isVolumeKey(event.keyCode)) {
                val action = prefs.getKeyAction(volumeSlot)
                if (action == Constants.Action.NextPage || action == Constants.Action.PreviousPage) {
                    val audioWidgetHelper = AudioWidgetHelper.getInstance(this)
                    val currentMediaPlayer = audioWidgetHelper.getCurrentMediaPlayer()
                    val isAudioPlaying = currentMediaPlayer?.isPlaying == true
                    if (isAudioPlaying) return super.dispatchKeyEvent(event)
                    if (event.action == KeyEvent.ACTION_DOWN) {
                        if (action == Constants.Action.PreviousPage) handler.pageUp() else handler.pageDown()
                    }
                    return true
                }
            }

            // --- DPAD / PAGE keys ---
            if (event.action == KeyEvent.ACTION_DOWN) {
                val delta = when (event.keyCode) {
                    KeyEvent.KEYCODE_DPAD_UP -> if (handler.handleDpadAsPage) -1 else 0
                    KeyEvent.KEYCODE_DPAD_DOWN -> if (handler.handleDpadAsPage) 1 else 0
                    KeyEvent.KEYCODE_PAGE_UP -> if (handler.handlePageKeys) -1 else 0
                    KeyEvent.KEYCODE_PAGE_DOWN -> if (handler.handlePageKeys) 1 else 0
                    else -> 0
                }
                if (delta != 0) {
                    if (delta < 0) handler.pageUp() else handler.pageDown()
                    return true
                }
            }
        }

        val superHandled = super.dispatchKeyEvent(event)
        if (superHandled) return true

        // --- Number keys: a tap types a phone number, a hold already ran the assigned action ---
        // Acting on key-up is what lets a tap be told apart from a hold. The long press has
        // already been handled by fragmentKeyHandler on an earlier ACTION_DOWN.
        try {
            if (event.action == KeyEvent.ACTION_UP && !suppressKeyForwarding) {
                val digit = com.github.gezimos.inkos.helper.search.SearchHelper.keyEventToDigit(event)
                if (digit != null) {
                    val onHome = ::navController.isInitialized &&
                            navController.currentDestination?.id == R.id.mainFragment
                    // Only claim digits on home. Swallowing them elsewhere would queue them into
                    // the replay buffer and pre-fill the next screen that opens with stale input.
                    if (!onHome) return false
                    if (!prefs.numberKeyTapDial) return true
                    try { viewModel.emitTypedDigit(digit) } catch (_: Exception) {}
                    try {
                        navController.navigate(
                            R.id.callFragment,
                            androidx.core.os.bundleOf("fromKeypad" to true)
                        )
                    } catch (_: Exception) {}
                    return true
                }
            }
        } catch (_: Exception) {}

        // --- Forward unhandled keys to app drawer search ---
        try {
            if (event.action == KeyEvent.ACTION_DOWN && !suppressKeyForwarding && prefs.appDrawerSearchEnabled) {
                try {
                    val ch = com.github.gezimos.inkos.helper.search.SearchHelper.keyEventToChar(event)
                    if (ch != null) {
                        try { viewModel.emitTypedChar(ch) } catch (_: Exception) {}
                        try {
                            if (::navController.isInitialized && navController.currentDestination?.id == R.id.mainFragment) {
                                navController.navigate(
                                    R.id.action_mainFragment_to_appListFragment,
                                    androidx.core.os.bundleOf("searchMode" to 0)
                                )
                            }
                        } catch (_: Exception) {}
                        return true
                    }
                } catch (_: Exception) {}

                if (event.keyCode == KeyEvent.KEYCODE_DEL) {
                    try { viewModel.emitBackspaceEvent() } catch (_: Exception) {}
                    try {
                        if (::navController.isInitialized && navController.currentDestination?.id == R.id.mainFragment) {
                            navController.navigate(R.id.action_mainFragment_to_appListFragment)
                        }
                    } catch (_: Exception) {}
                    return true
                }
            }
        } catch (_: Exception) {}

        return false
    }

    @Suppress("OVERRIDE_DEPRECATION", "DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != com.github.gezimos.inkos.helper.widget.AppWidgetHelper.REQUEST_CONFIGURE) return
        val ok = resultCode == RESULT_OK
        val navHost = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) ?: return
        for (fragment in navHost.childFragmentManager.fragments) {
            when (fragment) {
                is com.github.gezimos.inkos.ui.home.HomeFragmentCompose -> fragment.onWidgetConfigureResult(ok)
                is com.github.gezimos.inkos.ui.widgets.WidgetFragment -> fragment.onWidgetConfigureResult(ok)
            }
        }
    }

    private fun pageFor(intent: Intent?): Int? {
        if (com.github.gezimos.inkos.helper.apps.RecentsEntry.isLaunch(intent)) return R.id.recentsFragment
        return when (intent?.action) {
            Constants.ACTION_OPEN_APP_DRAWER -> R.id.appListFragment
            Constants.ACTION_OPEN_NOTIFICATIONS -> R.id.lettersFragment
            Constants.ACTION_OPEN_SIMPLE_TRAY -> R.id.simpleTrayFragment
            Constants.ACTION_OPEN_HUB -> R.id.hubFragment
            Constants.ACTION_OPEN_RECENTS -> R.id.recentsFragment
            Constants.ACTION_OPEN_WIDGETS -> R.id.widgetsFragment
            Constants.ACTION_OPEN_SETTINGS -> R.id.settingsFragment
            else -> null
        }
    }

    private fun openPage(page: Int) {
        if (navController.currentDestination?.id == page) return
        try { navController.navigate(page) } catch (_: Exception) {}
    }

    override fun onNewIntent(intent: Intent) {
        if (isOnboarding()) return
        super.onNewIntent(intent)
        if (intent.getBooleanExtra("OPEN_SIMPLE_TRAY", false)) {
            navigateToSimpleTray()
            return
        }
        if (!::navController.isInitialized) return
        pageFor(intent)?.let {
            openPage(it)
            return
        }
        if (intent.action == Intent.ACTION_MAIN) {
            backToHomeScreen()
        }
    }

    private fun navigateToSimpleTray() {
        if (!::navController.isInitialized) return
        try {
            navController.popBackStack(R.id.mainFragment, false)
            navController.navigate(R.id.simpleTrayFragment)
        } catch (_: Exception) {}
    }

    private fun backToHomeScreen() {
        if (!::navController.isInitialized) return
        navController.popBackStack(R.id.mainFragment, false)
        try {
            com.github.gezimos.inkos.helper.display.EinkRefreshHelper.refreshEink(
                this,
                prefs,
                null,
                prefs.einkRefreshDelay,
                useActivityRoot = true
            )
        } catch (_: Exception) {}
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.clear()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // --- Crash loop detection ---
        try {
            val crashPrefs = getSharedPreferences(CrashHandler.CRASH_LOOP_PREFS, MODE_PRIVATE)
            if (crashPrefs.getBoolean(CrashHandler.KEY_SAFE_MODE, false)) {
                crashPrefs.edit().remove(CrashHandler.KEY_SAFE_MODE).remove(CrashHandler.KEY_CRASH_TIMESTAMPS).apply()
                val intent = Intent(this, CrashReportActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                }
                startActivity(intent)
                finish()
                return
            }
        } catch (_: Exception) {}

        // Register back pressed callback
        onBackPressedDispatcher.addCallback(this, onBackPressedCallback)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        // Must run before setContentView: inflating the nav host builds the fragments, which build
        // MainViewModel, which seeds its state from prefs. Migrating after that would leave the
        // whole session reading pre-migration values.
        prefs = Prefs(this)
        // Started here so the stored icons are in memory by the time the home screen composes,
        // instead of each one being fetched after the first frame is already on screen.
        com.github.gezimos.inkos.helper.icon.IconOverrides.load(this)
        com.github.gezimos.inkos.helper.icon.IconPackUtility.refreshThemedPackActive(this, prefs.iconSourceMode, prefs.selectedIconPackPackage)
        com.github.gezimos.inkos.helper.icon.IconUtility.warmMemoryCache(this)

        try {
            VH.init(applicationContext, prefs)
        } catch (_: Exception) {}
        migration = Migration(this)
        migration.migratePreferencesOnVersionUpdate(prefs)

        val themeMode = when (prefs.appTheme) {
            Constants.Theme.Light -> AppCompatDelegate.MODE_NIGHT_NO
            Constants.Theme.Dark -> AppCompatDelegate.MODE_NIGHT_YES
            Constants.Theme.System -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        AppCompatDelegate.setDefaultNightMode(themeMode)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (EinkHelper.isMuditaKompakt()) {
            einkHelper = EinkHelper(packageName)
            lifecycle.addObserver(einkHelper!!)
            if (prefs.einkHelperMode != EinkHelper.MEINK_MODE_DISABLED) {
                einkHelper!!.setMeinkMode(prefs.einkHelperMode)
            }
        }

        // --- Centralized insets listener ---
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            if (EinkHelper.isMuditaKompakt()) {
                val imeVisible = insets.isVisible(androidx.core.view.WindowInsetsCompat.Type.ime())
                einkHelper?.let { helper ->
                    val userMode = prefs.einkHelperMode
                    if (imeVisible && userMode != EinkHelper.MEINK_MODE_DISABLED && userMode != EinkHelper.MEINK_MODE_CONTRAST) {
                        helper.setMeinkMode(EinkHelper.MEINK_MODE_CONTRAST)
                    } else if (!imeVisible) {
                        helper.setMeinkMode(userMode)
                    }
                }
            }

            androidx.core.view.WindowInsetsCompat.Builder(insets).apply {
                if (!prefs.showStatusBar) {
                    setInsets(androidx.core.view.WindowInsetsCompat.Type.statusBars(), androidx.core.graphics.Insets.NONE)
                }
                if (!prefs.showNavigationBar) {
                    setInsets(androidx.core.view.WindowInsetsCompat.Type.navigationBars(), androidx.core.graphics.Insets.NONE)
                }
            }.build()
        }

        viewModel = ViewModelProvider(this)[MainViewModel::class.java]
        if (savedInstanceState == null) {
            val appContext = applicationContext
            Thread {
                try {
                    com.github.gezimos.inkos.helper.widget.AppWidgetHelper.getInstance(appContext).deleteOrphanWidgets()
                } catch (_: Exception) {}
            }.start()
        }

        Thread.setDefaultUncaughtExceptionHandler(CrashHandler(applicationContext))

        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
        val isDarkTheme = prefs.getResolvedTheme() == Constants.Theme.Dark
        windowInsetsController.isAppearanceLightNavigationBars = !isDarkTheme
        windowInsetsController.isAppearanceLightStatusBars = !isDarkTheme

        // --- System bar colors ---
        try {
            val rawBg = try { com.github.gezimos.inkos.style.resolveThemeColors(this).second } catch (_: Exception) { prefs.backgroundColor }
            val opaqueBg = if ((rawBg ushr 24) == 0) rawBg or (0xFF shl 24) else rawBg

            try {
                @Suppress("DEPRECATION")
                try {
                    window.statusBarColor = opaqueBg
                    window.navigationBarColor = opaqueBg
                } catch (_: Exception) {}

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    @Suppress("DEPRECATION")
                    try { window.navigationBarDividerColor = opaqueBg } catch (_: Exception) {}
                }

            } catch (_: Exception) {}
        } catch (_: Exception) {}

        if (prefs.showNavigationBar) {
            showNavigationBar(this)
        } else {
            hideNavigationBar(this)
        }

        if (prefs.showStatusBar) {
            com.github.gezimos.inkos.helper.system.showStatusBar(this)
        } else {
            com.github.gezimos.inkos.helper.system.hideStatusBar(this)
        }


        navController = this.findNavController(R.id.nav_host_fragment)

        if (prefs.firstOpen) {
            if (com.github.gezimos.inkos.helper.system.DeviceHelper.isEinkDevice()) {
                prefs.appTheme = Constants.Theme.Light
            }
            prefs.populateInitialFavorites()
            navController.navigate(R.id.onboardingFragment)
        } else if (prefs.updateNoticePending) {
            prefs.updateNoticePending = false
            navController.navigate(R.id.updateFragment)
        } else if (savedInstanceState == null) {
            pageFor(intent)?.let { openPage(it) }
        }



        try {
            backGesture = com.github.gezimos.inkos.helper.input.BackGesture(
                binding.root,
                navController,
                prefs
            ) { allowEdgeSwipeBack && prefs.edgeSwipeBackEnabled }
        } catch (_: Exception) {}
        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        try {
            val appsRepository = com.github.gezimos.inkos.data.repository.AppsRepository.getInstance(application)
            appsRepository.registerPackageReceiver(this)
        } catch (_: Exception) {
            // Silently ignore registration errors
        }
        
        setupOrientation()
        // --- E-Ink refresh on navigation ---
        try {
            val skipIds = emptySet<Int>()
            navController.addOnDestinationChangedListener { _: NavController, destination: androidx.navigation.NavDestination, _: Bundle? ->
                try {
                    if (destination.id in skipIds) return@addOnDestinationChangedListener
                    if (prefs.einkRefreshEnabled && !prefs.einkRefreshHomeButtonOnly) {
                        com.github.gezimos.inkos.helper.display.EinkRefreshHelper.refreshEink(
                            this,
                            prefs,
                            null,
                            prefs.einkRefreshDelay,
                            useActivityRoot = true
                        )
                    }
                } catch (_: Exception) {}
            }
        } catch (_: Exception) {}

    }

    // Same cleanup as setting an Android wallpaper from inside inkOS, for wallpapers set elsewhere
    // (e.g. live wallpapers, which can only be set through the system picker).
    private fun revealExternallySetWallpaper() {
        val wm = WallpaperManager.getInstance(this)
        val id = wm.getWallpaperId(WallpaperManager.FLAG_SYSTEM)
        val last = prefs.lastSystemWallpaperId
        prefs.lastSystemWallpaperId = id
        // A new id means it was changed outside inkOS; the first run only records it
        if (last == -1 || id == last) return
        prefs.apply { inkosWallpaperPath = null; inkosWallpaperResourceId = 0; if (backgroundOpacity == 255) backgroundOpacity = 0 }
    }

    override fun onResume() {
        super.onResume()

        // --- Home-only E-Ink refresh on resume ---
        try {
            if (wasInBackground) {
                wasInBackground = false
                try {
                    if (prefs.einkRefreshHomeButtonOnly) {
                        if (::navController.isInitialized && navController.currentDestination?.id == R.id.mainFragment) {
                            com.github.gezimos.inkos.helper.display.EinkRefreshHelper.refreshEink(
                                this,
                                prefs,
                                null,
                                prefs.einkRefreshDelay,
                                useActivityRoot = true
                            )
                        }
                    }
                } catch (_: Exception) {}

                try {
                    if (!com.github.gezimos.inkos.services.NotificationService.isConnected) {
                        com.github.gezimos.inkos.services.NotificationService
                            .requestRebindThrottled(this)
                    }
                } catch (_: Exception) {}
            }

            try {
                com.github.gezimos.inkos.services.DirectBadgeHelper.getInstance(this).start()
            } catch (_: Exception) {}

            try { maybeRequestMuditaBadgePermissions() } catch (_: Exception) {}

            try { revealExternallySetWallpaper() } catch (_: Exception) {}
        } catch (_: Exception) {}

        if (prefs.showNavigationBar) {
            showNavigationBar(this)
        } else {
            hideNavigationBar(this)
        }

        if (prefs.showStatusBar) {
            com.github.gezimos.inkos.helper.system.showStatusBar(this)
        } else {
            com.github.gezimos.inkos.helper.system.hideStatusBar(this)
        }

        window.decorView.postDelayed({
            if (isFinishing || isDestroyed) return@postDelayed
            try {
                window.decorView.requestFocus()
                val imm =
                    getSystemService(INPUT_METHOD_SERVICE) as? android.view.inputmethod.InputMethodManager
                imm?.hideSoftInputFromWindow(window.decorView.windowToken, 0)
                currentFocus?.let { view ->
                    imm?.hideSoftInputFromWindow(view.windowToken, 0)
                }
            } catch (e: Exception) {
                Log.w(TAG, "Ignored exception during onResume UI operations", e)
            }

            einkHelper?.let {
                val currentMode = it.getCurrentMeinkMode()
                if (currentMode != -1) {
                    it.setMeinkMode(currentMode)
                }
            }
        }, 100)
    }

    override fun onPause() {
        super.onPause()
        try {
            wasInBackground = true
                EditModeHelper.exitEditMode()
        } catch (_: Exception) {}
        try {
            com.github.gezimos.inkos.services.DirectBadgeHelper.getInstance(this).stop()
        } catch (_: Exception) {}
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        try {
            if (backGesture?.onTouchEvent(ev) == true) return true
        } catch (_: Exception) {}
        return super.dispatchTouchEvent(ev)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        Log.d(TAG, "Configuration changed, reinitializing MeInk service")
        einkHelper?.reinitializeMeinkService()

        prefs.onSystemThemeChanged()

        if (::viewModel.isInitialized) {
            try { viewModel.refreshThemeColors(this) } catch (_: Exception) {}
        }

        // --- Update AppCompat night mode for System theme ---
        if (prefs.appTheme == Constants.Theme.System) {
            val resolvedTheme = prefs.getResolvedTheme()
            // Pinning the mode to yes or no here stops the app following the system afterwards,
            // so the first switch would stick and the way back would be ignored.
            if (AppCompatDelegate.getDefaultNightMode() != AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
            }

            val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
            val isDarkTheme = resolvedTheme == Constants.Theme.Dark
            windowInsetsController.isAppearanceLightNavigationBars = !isDarkTheme
            windowInsetsController.isAppearanceLightStatusBars = !isDarkTheme
            
            try {
                val rawBg = try { com.github.gezimos.inkos.style.resolveThemeColors(this).second } catch (_: Exception) { prefs.backgroundColor }
                val opaqueBg = if ((rawBg ushr 24) == 0) rawBg or (0xFF shl 24) else rawBg
                window.statusBarColor = opaqueBg
                window.navigationBarColor = opaqueBg
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    @Suppress("DEPRECATION")
                    try { window.navigationBarDividerColor = opaqueBg } catch (_: Exception) {}
                }
            } catch (_: Exception) {}
        }

        // --- Update fragment backgrounds ---
        try {
            val fragments = supportFragmentManager.fragments
            for (frag in fragments) {
                if (frag is com.github.gezimos.inkos.ui.home.HomeFragmentCompose) continue
                if (frag is com.github.gezimos.inkos.ui.common.TranslucentPage && frag.isTranslucent()) continue

                if (frag !is androidx.navigation.fragment.NavHostFragment) {
                    try {
                        val fview = frag.view
                        if (fview != null) {
                            val bg = try { com.github.gezimos.inkos.style.resolveThemeColors(frag.requireContext()).second } catch (_: Exception) { null }
                            if (bg != null) {
                                try { fview.setBackgroundColor(bg) } catch (_: Exception) {}
                            }
                        }
                    } catch (_: Exception) {}
                }

                // Also update any child fragments
                try {
                    val childFrags = frag.childFragmentManager.fragments
                    for (cf in childFrags) {
                        if (cf is com.github.gezimos.inkos.ui.home.HomeFragmentCompose) continue
                        if (cf is com.github.gezimos.inkos.ui.common.TranslucentPage && cf.isTranslucent()) continue

                        val cv = cf.view
                        if (cv != null) {
                            val cbg = try { com.github.gezimos.inkos.style.resolveThemeColors(cf.requireContext()).second } catch (_: Exception) { null }
                            if (cbg != null) try { cv.setBackgroundColor(cbg) } catch (_: Exception) {}
                        }
                    }
                } catch (_: Exception) {}
            }
        } catch (_: Exception) {}
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)

        if (hasFocus) {
            val fragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment)
            val homeFragment =
                fragment?.childFragmentManager?.fragments?.find { it is com.github.gezimos.inkos.ui.home.HomeFragmentCompose } as? com.github.gezimos.inkos.ui.home.HomeFragmentCompose
            if (homeFragment != null && com.github.gezimos.inkos.ui.home.HomeFragmentCompose.isHomeVisible) {
                homeFragment.onWindowFocusGained()
            }
            einkHelper?.let {
                val currentMode = it.getCurrentMeinkMode()
                if (currentMode != -1) {
                    window.decorView.postDelayed({
                        it.setMeinkMode(currentMode)
                    }, 200)
                }
            }

            // --- Re-apply bar visibility ---
            window.decorView.postDelayed({
                try {
                    if (prefs.showNavigationBar) {
                        showNavigationBar(this)
                    } else {
                        hideNavigationBar(this)
                    }

                    if (prefs.showStatusBar) {
                        com.github.gezimos.inkos.helper.system.showStatusBar(this)
                    } else {
                        com.github.gezimos.inkos.helper.system.hideStatusBar(this)
                    }
                } catch (_: Exception) {}
            }, 150)
            
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        einkHelper?.let {
            lifecycle.removeObserver(it)
        }
        try {
            val appsRepository = com.github.gezimos.inkos.data.repository.AppsRepository.getInstance(application)
            appsRepository.unregisterPackageReceiver(this)
        } catch (_: Exception) {
            // Silently ignore unregistration errors
        }
    }

    @Suppress("unused")
    fun setMeinkMode(mode: Int) {
        einkHelper?.setMeinkMode(mode)
    }

    private fun isNotificationServiceEnabled(): Boolean {
        return NotificationManagerCompat.getEnabledListenerPackages(this)
            .contains(packageName)
    }

    // Mudita Kompakt only: ask for call log / SMS access for the missed-call and unread-SMS
    // badges. Waits for notification access (onboarding page 2) so it never covers earlier pages.
    private var muditaBadgeSheetShown = false
    private fun maybeRequestMuditaBadgePermissions() {
        if (muditaBadgeSheetShown) return
        if (!com.github.gezimos.inkos.helper.system.DeviceHelper.isMuditaKompakt()) return
        if (!com.github.gezimos.inkos.services.DirectBadgeHelper.handlesCalls(this) &&
            !com.github.gezimos.inkos.services.DirectBadgeHelper.handlesSms(this)) return
        if (!isNotificationServiceEnabled()) return
        if (isOnboarding() && prefs.onboardingPage < 2) return
        val needed = arrayOf(
            Manifest.permission.READ_CALL_LOG,
            Manifest.permission.READ_SMS,
            Manifest.permission.READ_CONTACTS
        ).filter { checkSelfPermission(it) != android.content.pm.PackageManager.PERMISSION_GRANTED }
        if (needed.isEmpty()) return
        muditaBadgeSheetShown = true
        ComposeDialogManager(this, this).showConfirmSheet(
            title = getString(R.string.perm_mudita_badge_title),
            message = getString(R.string.perm_mudita_badge_body),
            confirmText = getString(R.string.okay),
            cancelText = getString(R.string.cancel)
        ) {
            try { muditaBadgePermissionsLauncher.launch(needed.toTypedArray()) } catch (_: Exception) {}
        }
    }


    @SuppressLint("SourceLockedOrientationActivity")
    private fun setupOrientation() {
        if (isTablet(this)) return
        if (Build.VERSION.SDK_INT != Build.VERSION_CODES.O)
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    }
}