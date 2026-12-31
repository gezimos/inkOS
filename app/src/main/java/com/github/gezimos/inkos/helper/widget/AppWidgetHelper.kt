package com.github.gezimos.inkos.helper.widget

import android.annotation.SuppressLint
import android.app.Activity
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ApplicationInfo
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.content.res.Configuration
import android.content.res.Resources
import android.util.SparseIntArray
import androidx.core.graphics.ColorUtils
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.util.SizeF
import android.view.LayoutInflater
import android.view.View
import com.github.gezimos.inkos.data.Constants
import com.github.gezimos.inkos.data.Prefs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
@SuppressLint("StaticFieldLeak")
class AppWidgetHelper private constructor(private val context: Context) {

    companion object {
        private const val TAG = "AppWidgetHelper"
        const val REQUEST_CONFIGURE = 0x1F07
        const val COLORS_ORIGINAL = 0
        const val COLORS_THEME = 1
        const val COLORS_GRAYSCALE = 2
        const val COLORS_HIGH_CONTRAST = 3
        const val COLORS_INVERTED = 4
        private val PALETTES = listOf("accent1", "accent2", "accent3", "neutral1", "neutral2")
        private val TONES = listOf(0, 10, 50, 100, 200, 300, 400, 500, 600, 700, 800, 900, 1000)

        @Volatile
        private var INSTANCE: AppWidgetHelper? = null

        fun getInstance(context: Context): AppWidgetHelper {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: AppWidgetHelper(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    private val appWidgetHost = AppWidgetHost(context, Constants.APPWIDGET_HOST_ID)
    private val appWidgetManager = AppWidgetManager.getInstance(context)
    private val prefs = Prefs(context)

    private val _widgetView = MutableStateFlow<AppWidgetHostView?>(null)
    val widgetViewState: StateFlow<AppWidgetHostView?> = _widgetView
    private val _topWidgetView = MutableStateFlow<AppWidgetHostView?>(null)
    val topWidgetViewState: StateFlow<AppWidgetHostView?> = _topWidgetView
    fun viewState(top: Boolean): StateFlow<AppWidgetHostView?> = if (top) topWidgetViewState else widgetViewState

    private val _showBorders = MutableStateFlow(prefs.widgetBorders)
    val showBorders: StateFlow<Boolean> = _showBorders
    private val _pageShowBorders = MutableStateFlow(prefs.pageWidgetBorders)
    val pageShowBorders: StateFlow<Boolean> = _pageShowBorders

    fun bordersFlow(page: Boolean): StateFlow<Boolean> = if (page) pageShowBorders else showBorders

    fun setShowBorders(page: Boolean, show: Boolean) {
        if (page) {
            prefs.pageWidgetBorders = show
            _pageShowBorders.value = show
        } else {
            prefs.widgetBorders = show
            _showBorders.value = show
        }
    }

    fun colorMode(page: Boolean): Int = if (page) prefs.pageWidgetColorMode else prefs.widgetColorMode

    fun setColorMode(page: Boolean, mode: Int) {
        if (page) prefs.pageWidgetColorMode = mode else prefs.widgetColorMode = mode
        refreshColors()
    }

    private val pageViews = java.util.WeakHashMap<AppWidgetHostView, Boolean>()
    private fun isPage(view: AppWidgetHostView): Boolean = pageViews[view] == true

    private val _pageWidgetViews = MutableStateFlow<Map<Int, AppWidgetHostView>>(emptyMap())
    val pageWidgetViews: StateFlow<Map<Int, AppWidgetHostView>> = _pageWidgetViews

    private var listeners = 0
    private val appliedColors = java.util.WeakHashMap<AppWidgetHostView, Triple<Int, Int, Int>>()
    private val viewNight = java.util.WeakHashMap<AppWidgetHostView, Boolean>()

    private class WidgetContext(base: Context, private val night: Boolean) : ContextWrapper(base) {
        @Suppress("unused")
        fun createApplicationContext(application: ApplicationInfo, flags: Int): Context {
            val packageContext = baseContext.createPackageContext(application.packageName, flags)
            val config = Configuration(packageContext.resources.configuration)
            config.uiMode = (config.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
                if (night) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO
            return packageContext.createConfigurationContext(config)
        }
    }

    private fun systemNight(): Boolean =
        (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

    private fun widgetNight(page: Boolean): Boolean =
        if (colorMode(page) == COLORS_ORIGINAL) systemNight()
        else prefs.getResolvedTheme() == Constants.Theme.Dark

    private fun isCurrent(view: AppWidgetHostView): Boolean = viewNight[view] == widgetNight(isPage(view))

    private val lastReportedSizes = mutableMapOf<Int, Pair<Int, Int>>()

    fun startListening() {
        acquireListening()
        restoreWidget()
        restoreTopWidget()
    }
    fun stopListening() {
        releaseListening()
    }
    fun acquireListening() {
        if (listeners++ == 0) {
            try {
                appWidgetHost.startListening()
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start AppWidgetHost listening", e)
            }
        }
    }
    fun releaseListening() {
        if (listeners == 0) return
        if (--listeners == 0) {
            try {
                appWidgetHost.stopListening()
            } catch (e: Exception) {
                Log.e(TAG, "Failed to stop AppWidgetHost listening", e)
            }
        }
    }
    fun allocateWidgetId(): Int {
        return appWidgetHost.allocateAppWidgetId()
    }
    fun deallocateWidgetId(widgetId: Int) {
        try {
            appWidgetHost.deleteAppWidgetId(widgetId)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to deallocate widget ID $widgetId", e)
        }
    }
    fun deleteOrphanWidgets() {
        val used = prefs.widgetPageWidgets.map { it.id } + prefs.androidWidgetId + prefs.topWidgetId
        try {
            appWidgetHost.appWidgetIds.filterNot { it in used }.forEach { deallocateWidgetId(it) }
        } catch (e: Exception) {
            Log.w(TAG, "Orphan cleanup failed", e)
        }
    }
    fun buildPickerIntent(widgetId: Int): Intent {
        return Intent(AppWidgetManager.ACTION_APPWIDGET_PICK).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
        }
    }
    fun getWidgetInfo(widgetId: Int): AppWidgetProviderInfo? {
        return try {
            appWidgetManager.getAppWidgetInfo(widgetId)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get widget info for ID $widgetId", e)
            null
        }
    }
    fun isWidgetBound(widgetId: Int): Boolean {
        return getWidgetInfo(widgetId) != null
    }
    fun bindWidget(widgetId: Int, providerInfo: AppWidgetProviderInfo): Boolean {
        return try {
            appWidgetManager.bindAppWidgetIdIfAllowed(
                widgetId,
                providerInfo.provider
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to bind widget", e)
            false
        }
    }
    fun createWidgetView(widgetId: Int): AppWidgetHostView? =
        createWidgetView(widgetId, prefs.androidWidgetWidthDp, prefs.androidWidgetHeight, false)
    private fun createWidgetView(widgetId: Int, widthDp: Int, heightDp: Int, page: Boolean): AppWidgetHostView? {
        val info = getWidgetInfo(widgetId) ?: return null
        val night = widgetNight(page)
        val hostContext = if (colorMode(page) == COLORS_ORIGINAL) context else WidgetContext(context, night)
        return try {
            appWidgetHost.createView(hostContext, widgetId, info).also {
                pageViews[it] = page
                viewNight[it] = night
                it.setAppWidget(widgetId, info)
                it.setPadding(0, 0, 0, 0)
                applyColors(it)
                applyWidgetSize(it, widthDp, heightDp)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create widget view for ID $widgetId", e)
            null
        }
    }
    fun updateWidgetSize(widthDp: Int, heightDp: Int, top: Boolean = false) {
        val view = (if (top) _topWidgetView else _widgetView).value ?: return
        applyWidgetSize(view, widthDp, heightDp)
        if (widthDp > 0 && !top) prefs.androidWidgetWidthDp = widthDp
    }
    fun applyWidgetSize(view: AppWidgetHostView, widthDp: Int, heightDp: Int) {
        if (widthDp <= 0 || heightDp <= 0) return
        val size = widthDp to heightDp
        if (lastReportedSizes[view.appWidgetId] == size) return
        lastReportedSizes[view.appWidgetId] = size
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                view.updateAppWidgetSize(
                    Bundle(),
                    listOf(SizeF(widthDp.toFloat(), heightDp.toFloat()))
                )
            } else {
                @Suppress("DEPRECATION")
                view.updateAppWidgetSize(Bundle(), widthDp, heightDp, widthDp, heightDp)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to report widget size for ID ${view.appWidgetId}", e)
        }
    }
    fun onWidgetPicked(widgetId: Int, top: Boolean = false) {
        if (top) {
            prefs.topWidgetId = widgetId
            _topWidgetView.value = createWidgetView(widgetId, 0, prefs.topWidgetHeight, false)
            return
        }
        prefs.androidWidgetId = widgetId
        val view = createWidgetView(widgetId)
        _widgetView.value = view
    }
    fun removeWidget(top: Boolean = false) {
        val currentId = if (top) prefs.topWidgetId else prefs.androidWidgetId
        if (currentId != -1) {
            deallocateWidgetId(currentId)
            lastReportedSizes.remove(currentId)
            if (top) prefs.topWidgetId = -1 else prefs.androidWidgetId = -1
        }
        (if (top) _topWidgetView else _widgetView).value = null
    }
    fun needsConfigure(widgetId: Int): Boolean = getWidgetInfo(widgetId)?.configure != null

    fun startConfigure(activity: Activity, widgetId: Int): Boolean = try {
        appWidgetHost.startAppWidgetConfigureActivityForResult(activity, widgetId, 0, REQUEST_CONFIGURE, null)
        true
    } catch (e: Exception) {
        Log.w(TAG, "Configure failed", e)
        false
    }
    private fun restoreWidget() {
        val widgetId = prefs.androidWidgetId
        if (widgetId != -1 && prefs.showAndroidWidget) {
            val existing = _widgetView.value
            if (existing != null && existing.appWidgetId == widgetId && isCurrent(existing)) {
                applyColors(existing)
                return
            }
            val view = createWidgetView(widgetId)
            if (view != null) {
                _widgetView.value = view
            } else {
                // Widget no longer valid — clean up
                Log.w(TAG, "Stored widget ID $widgetId is no longer valid, clearing")
                prefs.androidWidgetId = -1
                _widgetView.value = null
            }
        } else {
            _widgetView.value = null
        }
    }
    private fun restoreTopWidget() {
        val widgetId = prefs.topWidgetId
        if (widgetId == -1 || prefs.clockModule != com.github.gezimos.inkos.data.ClockModule.WIDGET) {
            _topWidgetView.value = null
            return
        }
        val existing = _topWidgetView.value
        if (existing != null && existing.appWidgetId == widgetId && isCurrent(existing)) {
            applyColors(existing)
            return
        }
        val view = createWidgetView(widgetId, 0, prefs.topWidgetHeight, false)
        if (view == null) prefs.topWidgetId = -1
        _topWidgetView.value = view
    }
    fun getCurrentWidgetLabel(top: Boolean = false): String? = widgetLabel(if (top) prefs.topWidgetId else prefs.androidWidgetId)
    fun widgetLabel(widgetId: Int): String? {
        if (widgetId == -1) return null
        val info = getWidgetInfo(widgetId) ?: return null
        return try {
            info.loadLabel(context.packageManager)
        } catch (_: Exception) {
            info.provider.shortClassName
        }
    }
    fun getInstalledWidgets(): List<Pair<String, AppWidgetProviderInfo>> {
        return try {
            appWidgetManager.installedProviders
                .map { info ->
                    val label = try {
                        info.loadLabel(context.packageManager)
                    } catch (_: Exception) {
                        info.provider.shortClassName
                    }
                    label to info
                }
                .sortedBy { it.first.lowercase() }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get installed widgets", e)
            emptyList()
        }
    }
    data class WidgetApp(
        val packageName: String,
        val appLabel: String,
        val widgets: List<Pair<String, AppWidgetProviderInfo>>
    )
    fun getInstalledWidgetsByApp(): List<WidgetApp> {
        return try {
            val pm = context.packageManager
            appWidgetManager.installedProviders
                .groupBy { it.provider.packageName }
                .map { (packageName, providers) ->
                    val appLabel = try {
                        pm.getApplicationLabel(pm.getApplicationInfo(packageName, 0)).toString()
                    } catch (_: Exception) {
                        packageName
                    }
                    val widgets = providers.map { info ->
                        val label = try {
                            info.loadLabel(pm)
                        } catch (_: Exception) {
                            info.provider.shortClassName
                        }
                        label to info
                    }.sortedBy { it.first.lowercase() }
                    WidgetApp(packageName, appLabel, widgets)
                }
                .sortedBy { it.appLabel.lowercase() }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get installed widgets by app", e)
            emptyList()
        }
    }
    fun loadWidgetPreview(info: AppWidgetProviderInfo): android.graphics.drawable.Drawable? {
        return try {
            val pm = context.packageManager
            info.loadPreviewImage(context, 0)
                ?: inflatePreviewLayout(info)
                ?: info.loadIcon(context, 0)
                ?: pm.getApplicationIcon(info.provider.packageName)
        } catch (_: Throwable) {
            null
        }
    }
    private fun inflatePreviewLayout(info: AppWidgetProviderInfo): android.graphics.drawable.Drawable? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
        val layoutId = info.previewLayout
        if (layoutId == 0 || info.provider.packageName != context.packageName) return null
        return try {
            val view = LayoutInflater.from(context).inflate(layoutId, null)
            val density = context.resources.displayMetrics.density
            val widthPx = (info.minWidth * density).toInt().coerceAtLeast(1)
            val heightPx = (info.minHeight * density).toInt().coerceAtLeast(1)
            view.measure(
                View.MeasureSpec.makeMeasureSpec(widthPx, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(heightPx, View.MeasureSpec.EXACTLY)
            )
            view.layout(0, 0, view.measuredWidth, view.measuredHeight)
            val bitmap = Bitmap.createBitmap(view.measuredWidth, view.measuredHeight, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            view.draw(canvas)
            BitmapDrawable(context.resources, bitmap)
        } catch (e: Exception) {
            Log.w(TAG, "Failed to inflate preview layout", e)
            null
        }
    }
    fun pickWidgetFromProvider(
        providerInfo: AppWidgetProviderInfo,
        onSuccess: (widgetId: Int) -> Unit,
        onNeedsPermission: (widgetId: Int, intent: Intent) -> Unit,
        onNeedsConfigure: (widgetId: Int) -> Unit,
        top: Boolean = false
    ) {
        if ((if (top) prefs.topWidgetId else prefs.androidWidgetId) != -1) removeWidget(top)
        bindProvider(
            providerInfo = providerInfo,
            onSuccess = { widgetId ->
                onWidgetPicked(widgetId, top)
                onSuccess(widgetId)
            },
            onNeedsPermission = onNeedsPermission,
            onNeedsConfigure = onNeedsConfigure
        )
    }
    fun bindProvider(
        providerInfo: AppWidgetProviderInfo,
        onSuccess: (widgetId: Int) -> Unit,
        onNeedsPermission: (widgetId: Int, intent: Intent) -> Unit,
        onNeedsConfigure: (widgetId: Int) -> Unit
    ) {
        val widgetId = allocateWidgetId()
        val bound = bindWidget(widgetId, providerInfo)
        if (!bound) {
            val bindIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, providerInfo.provider)
            }
            onNeedsPermission(widgetId, bindIntent)
            return
        }

        if (providerInfo.configure != null) {
            onNeedsConfigure(widgetId)
            return
        }

        onSuccess(widgetId)
    }
    fun defaultPageWidgetHeight(widgetId: Int): Int {
        val minHeight = getWidgetInfo(widgetId)?.minHeight ?: 0
        val dp = (minHeight / context.resources.displayMetrics.density).toInt()
        return dp.coerceIn(Constants.MIN_ANDROID_WIDGET_HEIGHT, Constants.MAX_ANDROID_WIDGET_HEIGHT)
    }
    fun loadPageWidgets(widgets: List<Prefs.PageWidget>): List<Prefs.PageWidget> {
        val valid = widgets.filter { getWidgetInfo(it.id) != null }
        val current = _pageWidgetViews.value
        val reusable = current.filterValues { isCurrent(it) }
        reusable.values.forEach { applyColors(it) }
        val views = valid.associate { w -> w.id to (reusable[w.id] ?: createWidgetView(w.id, 0, w.height, true)) }
            .filterValues { it != null }
            .mapValues { it.value!! }
        if (views != current) _pageWidgetViews.value = views
        return valid.filter { it.id in views }
    }
    fun refreshColors() {
        _showBorders.value = prefs.widgetBorders
        _pageShowBorders.value = prefs.pageWidgetBorders
        _widgetView.value?.let { view ->
            if (isCurrent(view)) applyColors(view)
            else createWidgetView(view.appWidgetId)?.let { _widgetView.value = it }
        }
        _topWidgetView.value?.let { view ->
            if (isCurrent(view)) applyColors(view)
            else createWidgetView(view.appWidgetId, 0, prefs.topWidgetHeight, false)?.let { _topWidgetView.value = it }
        }
        val pages = _pageWidgetViews.value
        if (pages.values.all { isCurrent(it) }) {
            pages.values.forEach { applyColors(it) }
        } else {
            _pageWidgetViews.value = pages.mapValues { (id, view) ->
                if (isCurrent(view)) view.also { applyColors(it) }
                else createWidgetView(id, lastReportedSizes[id]?.first ?: 0, lastReportedSizes[id]?.second ?: 0, true) ?: view
            }
        }
    }
    private fun applyColors(view: AppWidgetHostView) {
        val page = isPage(view)
        val mode = colorMode(page)
        val text = prefs.textColor
        val background = prefs.backgroundColor
        val key = Triple(mode, text, background)
        if (appliedColors[view] == key) return
        appliedColors[view] = key
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (mode == COLORS_ORIGINAL) {
                    view.resetColorResources()
                    view.setOnLightBackground(false)
                } else {
                    view.setColorResources(themePalette(text, background, page))
                    view.setOnLightBackground(ColorUtils.calculateLuminance(background) > 0.5)
                }
            }
            val outer = when (mode) {
                COLORS_THEME -> duotone(text, background)
                COLORS_GRAYSCALE -> ColorMatrix().apply { setSaturation(0f) }
                COLORS_HIGH_CONTRAST -> contrast(1.8f)
                COLORS_INVERTED -> contrast(-1.8f)
                else -> null
            }
            setLayerFilter(view, outer)
            view.setOnHierarchyChangeListener(object : android.view.ViewGroup.OnHierarchyChangeListener {
                override fun onChildViewAdded(parent: View?, child: View?) {
                    child?.let { setLayerFilter(it, innerFilter(page)) }
                }
                override fun onChildViewRemoved(parent: View?, child: View?) {}
            })
            val inner = innerFilter(page)
            for (i in 0 until view.childCount) setLayerFilter(view.getChildAt(i), inner)
        } catch (e: Exception) {
            Log.w(TAG, "Failed to apply widget colors for ID ${view.appWidgetId}", e)
        }
    }
    private fun innerFilter(page: Boolean): ColorMatrix? =
        if (colorMode(page) == COLORS_THEME) contrast(1.6f) else null
    private fun setLayerFilter(view: View, matrix: ColorMatrix?) {
        if (matrix == null) view.setLayerType(View.LAYER_TYPE_NONE, null)
        else view.setLayerType(View.LAYER_TYPE_SOFTWARE, Paint().apply { colorFilter = ColorMatrixColorFilter(matrix) })
    }
    private fun contrast(c: Float): ColorMatrix = ColorMatrix().apply {
        setSaturation(0f)
        val t = 128f * (1f - c)
        postConcat(ColorMatrix(floatArrayOf(c, 0f, 0f, 0f, t, 0f, c, 0f, 0f, t, 0f, 0f, c, 0f, t, 0f, 0f, 0f, 1f, 0f)))
    }
    private fun duotone(text: Int, background: Int): ColorMatrix {
        val bgLighter = ColorUtils.calculateLuminance(background) >= ColorUtils.calculateLuminance(text)
        val dark = if (bgLighter) text else background
        val light = if (bgLighter) background else text
        fun row(shift: Int): FloatArray {
            val d = (dark shr shift) and 0xFF
            val k = (((light shr shift) and 0xFF) - d) / 255f
            return floatArrayOf(0.299f * k, 0.587f * k, 0.114f * k, 0f, d.toFloat())
        }
        return ColorMatrix(row(16) + row(8) + row(0) + floatArrayOf(0f, 0f, 0f, 1f, 0f))
    }
    private fun themePalette(text: Int, background: Int, page: Boolean): SparseIntArray {
        val widgetDark = widgetNight(page)
        val res = Resources.getSystem()
        val palette = SparseIntArray()
        for (name in PALETTES) {
            for (tone in TONES) {
                @Suppress("DiscouragedApi")
                val id = res.getIdentifier("system_${name}_$tone", "color", "android")
                if (id == 0) continue
                val fraction = tone / 1000f
                palette.put(id, ColorUtils.blendARGB(background, text, if (widgetDark) 1f - fraction else fraction))
            }
        }
        return palette
    }
    fun releasePageWidget(widgetId: Int) {
        deallocateWidgetId(widgetId)
        lastReportedSizes.remove(widgetId)
        _pageWidgetViews.value = _pageWidgetViews.value - widgetId
    }
}
