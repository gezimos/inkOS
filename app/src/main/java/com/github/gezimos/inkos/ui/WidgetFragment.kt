package com.github.gezimos.inkos.ui

import android.appwidget.AppWidgetProviderInfo
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.unit.dp
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import androidx.navigation.fragment.findNavController
import com.github.gezimos.common.showShortToast
import com.github.gezimos.inkos.MainActivity
import com.github.gezimos.inkos.MainViewModel
import com.github.gezimos.inkos.R
import com.github.gezimos.inkos.data.Constants
import com.github.gezimos.inkos.data.Prefs
import com.github.gezimos.inkos.helper.widget.AppWidgetHelper
import com.github.gezimos.inkos.helper.ui.EditModeHelper
import com.github.gezimos.inkos.helper.system.getHexForOpacity
import com.github.gezimos.inkos.helper.system.VibrationHelper
import com.github.gezimos.inkos.style.SettingsTheme
import com.github.gezimos.inkos.style.rememberScreenScale
import com.github.gezimos.inkos.style.scaled
import com.github.gezimos.inkos.ui.compose.EditModeOverlay
import com.github.gezimos.inkos.ui.compose.TranslucentPage
import com.github.gezimos.inkos.ui.compose.WidgetsLayout
import com.github.gezimos.inkos.ui.compose.gestureHelper
import com.github.gezimos.inkos.ui.compose.inkOsSafeDrawingPadding
import com.github.gezimos.inkos.ui.compose.pageBackground
import com.github.gezimos.inkos.ui.compose.rememberPageOpacity
import com.github.gezimos.inkos.ui.compose.textShadow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class WidgetFragment : Fragment(), TranslucentPage {

    override fun isTranslucent(): Boolean = true

    private lateinit var prefs: Prefs
    private lateinit var viewModel: MainViewModel
    private val appWidgetHelper: AppWidgetHelper by lazy { AppWidgetHelper.getInstance(requireContext()) }

    private val _pageWidgets = MutableStateFlow<List<Prefs.PageWidget>>(emptyList())
    val pageWidgets: StateFlow<List<Prefs.PageWidget>> = _pageWidgets

    private var pendingWidgetId = -1
    private var pendingReplaceId = -1
    private lateinit var bindLauncher: ActivityResultLauncher<Intent>
    private lateinit var configureLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel = ViewModelProvider(requireActivity())[MainViewModel::class.java]
        prefs = viewModel.getPrefs()
        pendingWidgetId = savedInstanceState?.getInt(KEY_PENDING_ID, -1) ?: -1
        pendingReplaceId = savedInstanceState?.getInt(KEY_PENDING_REPLACE, -1) ?: -1
        _pageWidgets.value = prefs.widgetPageWidgets

        bindLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == android.app.Activity.RESULT_OK && pendingWidgetId != -1) {
                val configIntent = appWidgetHelper.getConfigureIntent(pendingWidgetId)
                if (configIntent != null) launchConfigure(configIntent) else commitPending()
            } else {
                cancelPending()
            }
        }
        configureLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == android.app.Activity.RESULT_OK && pendingWidgetId != -1) commitPending() else cancelPending()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_PENDING_ID, pendingWidgetId)
        outState.putInt(KEY_PENDING_REPLACE, pendingReplaceId)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                val appsDrawer by viewModel.appsDrawerUiState.collectAsState()
                val widgets by pageWidgets.collectAsState()
                val views by appWidgetHelper.pageWidgetViews.collectAsState()
                val isEditMode by EditModeHelper.isEditModeFlow.collectAsState()
                var currentPage by remember { mutableIntStateOf(0) }
                var totalPages by remember { mutableIntStateOf(1) }
                var headerFocused by remember { mutableStateOf(false) }
                val focusRequester = remember { FocusRequester() }
                val screenScale = rememberScreenScale()

                fun goToPage(page: Int) {
                    val clamped = page.coerceIn(0, (totalPages - 1).coerceAtLeast(0))
                    if (clamped != currentPage) {
                        currentPage = clamped
                        VibrationHelper.trigger(VibrationHelper.Effect.PAGE)
                    }
                }

                LaunchedEffect(totalPages) {
                    if (currentPage > totalPages - 1) currentPage = (totalPages - 1).coerceAtLeast(0)
                }
                LaunchedEffect(viewModel) {
                    viewModel.appDrawerPageRequests.collect { delta ->
                        if (delta > 0) goToPage(currentPage - 1) else goToPage(currentPage + 1)
                    }
                }
                LaunchedEffect(Unit) {
                    try { focusRequester.requestFocus() } catch (_: Exception) {}
                }

                SettingsTheme(isDark = appsDrawer.appTheme == Constants.Theme.Dark) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pageBackground(Color(getHexForOpacity(requireContext())), rememberPageOpacity(Constants.Page.Widgets))
                            .textShadow()
                            .inkOsSafeDrawingPadding()
                    ) {
                        if (isEditMode) EditModeOverlay()
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp.scaled(screenScale))
                                .focusRequester(focusRequester)
                                .focusable()
                                .onPreviewKeyEvent { event ->
                                    if (event.type != KeyEventType.KeyDown) {
                                        return@onPreviewKeyEvent headerFocused && event.key != Key.Back
                                    }
                                    when (event.key) {
                                        Key.DirectionUp -> {
                                            if (currentPage > 0) goToPage(currentPage - 1) else headerFocused = true
                                            true
                                        }
                                        Key.DirectionDown -> {
                                            if (headerFocused) headerFocused = false else goToPage(currentPage + 1)
                                            true
                                        }
                                        Key.Enter, Key.NumPadEnter, Key.DirectionCenter -> {
                                            if (headerFocused) {
                                                showSettings()
                                                true
                                            } else false
                                        }
                                        Key.Back, Key.Escape -> {
                                            if (isEditMode) {
                                                EditModeHelper.exitEditMode()
                                                true
                                            } else if (headerFocused) {
                                                headerFocused = false
                                                true
                                            } else false
                                        }
                                        else -> false
                                    }
                                }
                                .gestureHelper(
                                    shortSwipeRatio = prefs.shortSwipeThresholdRatio,
                                    longSwipeRatio = prefs.longSwipeThresholdRatio,
                                    onVerticalPageMove = { delta -> goToPage(currentPage + delta) },
                                    onLongSwipeDown = {
                                        if (currentPage == 0) {
                                            VibrationHelper.trigger(VibrationHelper.Effect.PAGE)
                                            findNavController().popBackStack()
                                        }
                                    }
                                )
                        ) {
                            WidgetsLayout(
                                uiState = appsDrawer,
                                widgets = widgets,
                                views = views,
                                currentPage = currentPage,
                                onTotalPages = { totalPages = it },
                                headerFocused = headerFocused,
                                isEditMode = isEditMode,
                                onSettingsClick = { showSettings() },
                                onEmptyClick = {
                                    if (isEditMode) showSettings()
                                    else EditModeHelper.showPageWidgetPicker(requireContext(), this@WidgetFragment, prefs) { addWidget(it) }
                                },
                                onWidgetEditClick = { id ->
                                    EditModeHelper.showPageWidgetSettings(requireContext(), this@WidgetFragment, prefs, id)
                                },
                                onWidgetHeightChange = { id, height -> setWidgetHeight(id, height) },
                                onWidgetMove = { id, delta -> moveWidget(id, delta) }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val backCallback = object : OnBackPressedCallback(EditModeHelper.isEditMode()) {
            override fun handleOnBackPressed() {
                EditModeHelper.exitEditMode()
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, backCallback)
        viewLifecycleOwner.lifecycleScope.launch {
            EditModeHelper.isEditModeFlow.collect { backCallback.isEnabled = it }
        }
    }

    override fun onStart() {
        super.onStart()
        appWidgetHelper.acquireListening()
    }

    override fun onStop() {
        EditModeHelper.exitEditMode()
        appWidgetHelper.releaseListening()
        super.onStop()
    }

    override fun onResume() {
        super.onResume()
        val stored = prefs.widgetPageWidgets
        val valid = save(stored)
        stored.filter { w -> valid.none { it.id == w.id } && w.id != pendingWidgetId }
            .forEach { appWidgetHelper.releasePageWidget(it.id) }

        val act = activity as? MainActivity ?: return
        act.pageNavigationHandler = object : MainActivity.PageNavigationHandler {
            override val handleDpadAsPage: Boolean = false
            override fun pageUp() {
                try { viewModel.requestAppDrawerPageUp() } catch (_: Exception) {}
            }
            override fun pageDown() {
                try { viewModel.requestAppDrawerPageDown() } catch (_: Exception) {}
            }
        }
    }

    override fun onPause() {
        super.onPause()
        val act = activity as? MainActivity ?: return
        if (act.pageNavigationHandler != null) act.pageNavigationHandler = null
    }

    private fun showSettings() {
        EditModeHelper.showWidgetsSettings(requireContext(), this, prefs)
    }

    fun widgetLabel(widgetId: Int): String =
        appWidgetHelper.widgetLabel(widgetId) ?: getString(R.string.option_none_widget)

    fun defaultWidgetHeight(widgetId: Int): Int = appWidgetHelper.defaultPageWidgetHeight(widgetId)

    fun addWidget(info: AppWidgetProviderInfo) {
        pendingReplaceId = -1
        bind(info)
    }

    fun replaceWidget(oldId: Int, info: AppWidgetProviderInfo) {
        pendingReplaceId = oldId
        bind(info)
    }

    fun setWidgetHeight(widgetId: Int, height: Int) {
        val h = height.coerceIn(Constants.MIN_ANDROID_WIDGET_HEIGHT, Constants.MAX_ANDROID_WIDGET_HEIGHT)
        save(_pageWidgets.value.map { if (it.id == widgetId) it.copy(height = h) else it })
    }

    fun moveWidget(widgetId: Int, delta: Int) {
        val list = _pageWidgets.value.toMutableList()
        val from = list.indexOfFirst { it.id == widgetId }
        val to = from + delta
        if (from < 0 || to !in list.indices) return
        list.add(to, list.removeAt(from))
        save(list)
    }

    fun removeWidget(widgetId: Int) {
        save(_pageWidgets.value.filterNot { it.id == widgetId })
        appWidgetHelper.releasePageWidget(widgetId)
    }

    private fun save(list: List<Prefs.PageWidget>): List<Prefs.PageWidget> {
        val valid = appWidgetHelper.loadPageWidgets(list)
        if (valid != prefs.widgetPageWidgets) prefs.widgetPageWidgets = valid
        _pageWidgets.value = valid
        return valid
    }

    private fun bind(info: AppWidgetProviderInfo) {
        appWidgetHelper.bindProvider(
            providerInfo = info,
            onSuccess = { id ->
                pendingWidgetId = id
                commitPending()
            },
            onNeedsPermission = { id, intent ->
                pendingWidgetId = id
                try {
                    bindLauncher.launch(intent)
                } catch (_: Exception) {
                    cancelPending()
                }
            },
            onNeedsConfigure = { id, intent ->
                pendingWidgetId = id
                launchConfigure(intent)
            }
        )
    }

    private fun launchConfigure(intent: Intent) {
        try {
            configureLauncher.launch(intent)
        } catch (_: Exception) {
            cancelPending()
            requireContext().showShortToast(getString(R.string.toast_widget_config_unavailable))
        }
    }

    private fun commitPending() {
        val id = pendingWidgetId
        val replaced = pendingReplaceId
        pendingWidgetId = -1
        pendingReplaceId = -1
        if (id == -1) return
        val list = _pageWidgets.value
        val updated = if (replaced != -1 && list.any { it.id == replaced }) {
            list.map { if (it.id == replaced) it.copy(id = id) else it }
        } else {
            list + Prefs.PageWidget(id, appWidgetHelper.defaultPageWidgetHeight(id))
        }
        save(updated)
        if (replaced != -1) appWidgetHelper.releasePageWidget(replaced)
    }

    private fun cancelPending() {
        if (pendingWidgetId != -1) appWidgetHelper.deallocateWidgetId(pendingWidgetId)
        pendingWidgetId = -1
        pendingReplaceId = -1
    }

    private companion object {
        const val KEY_PENDING_ID = "pending_widget_id"
        const val KEY_PENDING_REPLACE = "pending_replace_id"
    }
}
