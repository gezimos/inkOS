package com.github.gezimos.inkos.helper.weather

import android.annotation.SuppressLint
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.util.SizeF
import android.view.View
import android.view.ViewGroup
import android.widget.RemoteViews
import android.widget.TextView
import com.github.gezimos.inkos.data.Constants
import com.github.gezimos.inkos.data.Prefs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object SmartspaceWeather {

    private const val TAG = "SmartspaceWeather"
    private const val HOST_ID = 2048
    private const val PACKAGE = "com.google.android.googlequicksearchbox"
    private const val CLASS_HINT = "SmartspaceWidgetProvider"
    private const val HEIGHT_DP = 100

    private val _temperature = MutableStateFlow<String?>(null)
    val temperature: StateFlow<String?> = _temperature.asStateFlow()

    private val _condition = MutableStateFlow<WeatherCondition?>(null)
    val condition: StateFlow<WeatherCondition?> = _condition.asStateFlow()

    @SuppressLint("StaticFieldLeak")
    private var host: AppWidgetHost? = null

    @SuppressLint("StaticFieldLeak")
    private var view: ReaderView? = null

    fun isAvailable(context: Context): Boolean = provider(context) != null

    fun start(context: Context) {
        host?.let { existing ->
            try {
                existing.startListening()
            } catch (e: Exception) {
                Log.w(TAG, "Listening failed", e)
            }
            return
        }
        val appContext = context.applicationContext
        val info = provider(appContext) ?: return
        val prefs = Prefs(appContext)
        releaseLegacyWidget(appContext, prefs)

        val widgetHost = ReaderHost(appContext)
        val manager = AppWidgetManager.getInstance(appContext)
        var widgetId = prefs.smartspaceWeatherWidgetId
        if (widgetId == -1 || manager.getAppWidgetInfo(widgetId)?.provider != info.provider) {
            if (widgetId != -1) widgetHost.deleteAppWidgetId(widgetId)
            widgetId = widgetHost.allocateAppWidgetId()
            val bound = try {
                manager.bindAppWidgetIdIfAllowed(widgetId, info.provider)
            } catch (e: Exception) {
                Log.w(TAG, "Bind failed", e)
                false
            }
            if (!bound) {
                widgetHost.deleteAppWidgetId(widgetId)
                prefs.smartspaceWeatherWidgetId = -1
                return
            }
            prefs.smartspaceWeatherWidgetId = widgetId
        }
        try {
            widgetHost.appWidgetIds.filter { it != widgetId }.forEach { widgetHost.deleteAppWidgetId(it) }
        } catch (e: Exception) {
            Log.w(TAG, "Cleanup failed", e)
        }

        try {
            widgetHost.startListening()
        } catch (e: Exception) {
            Log.w(TAG, "Listening failed", e)
            return
        }
        host = widgetHost
        val readerView = widgetHost.createView(appContext, widgetId, info) as ReaderView
        view = readerView
        reportSize(appContext, readerView)
        readerView.onUpdate = { read(it) }
        read(readerView)
    }

    fun stop() {
        try {
            host?.stopListening()
        } catch (e: Exception) {
            Log.w(TAG, "Stop failed", e)
        }
    }

    fun click(): Boolean {
        val target = view?.let { findWeatherClickTarget(it) } ?: return false
        return try {
            target.performClick()
        } catch (e: Exception) {
            Log.w(TAG, "Click failed", e)
            false
        }
    }

    private fun provider(context: Context): AppWidgetProviderInfo? = try {
        AppWidgetManager.getInstance(context).installedProviders.firstOrNull {
            it.provider.packageName == PACKAGE && it.provider.className.contains(CLASS_HINT)
        }
    } catch (_: Exception) {
        null
    }

    private fun releaseLegacyWidget(context: Context, prefs: Prefs) {
        val legacyId = prefs.smartspaceWidgetId
        if (legacyId == -1) return
        try {
            AppWidgetHost(context, Constants.APPWIDGET_HOST_ID).deleteAppWidgetId(legacyId)
        } catch (_: Exception) {
        }
        prefs.smartspaceWidgetId = -1
    }

    private fun reportSize(context: Context, widgetView: AppWidgetHostView) {
        val metrics = context.resources.displayMetrics
        val widthDp = (metrics.widthPixels / metrics.density).toInt()
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                widgetView.updateAppWidgetSize(Bundle(), listOf(SizeF(widthDp.toFloat(), HEIGHT_DP.toFloat())))
            } else {
                @Suppress("DEPRECATION")
                widgetView.updateAppWidgetSize(Bundle(), widthDp, HEIGHT_DP, widthDp, HEIGHT_DP)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Size report failed", e)
        }
    }

    private fun read(widgetView: AppWidgetHostView) {
        try {
            val metrics = widgetView.context.resources.displayMetrics
            widgetView.measure(
                View.MeasureSpec.makeMeasureSpec(metrics.widthPixels.coerceAtLeast(1), View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec((HEIGHT_DP * metrics.density).toInt(), View.MeasureSpec.AT_MOST)
            )
            widgetView.layout(0, 0, widgetView.measuredWidth, widgetView.measuredHeight)
            val texts = mutableListOf<String>()
            collectTexts(widgetView, texts)
            WeatherHelper.parseTemperature(texts)?.let { temperature ->
                val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
                _condition.value = WeatherCondition.fromDescription(findConditionLabel(widgetView), hour < 6 || hour >= 19)
                _temperature.value = temperature
            }
        } catch (e: Exception) {
            Log.w(TAG, "Read failed", e)
        }
    }

    private fun collectTexts(view: View, out: MutableList<String>) {
        if (view is TextView) {
            view.text?.toString()?.trim()?.takeIf { it.isNotEmpty() }?.let { out.add(it) }
        }
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) collectTexts(view.getChildAt(i), out)
        }
    }

    private fun findConditionLabel(view: View): String? {
        if (view !is ViewGroup) return null
        var found: String? = null
        for (i in 0 until view.childCount) {
            findConditionLabel(view.getChildAt(i))?.let { found = it }
        }
        if (found != null) return found
        val children = (0 until view.childCount).map { view.getChildAt(it) }
        val hasTemperature = children.any { it is TextView && it.text?.contains('°') == true }
        if (!hasTemperature) return null
        return children.firstOrNull { it is android.widget.ImageView && !it.contentDescription.isNullOrBlank() }
            ?.contentDescription?.toString()
    }

    private fun findWeatherClickTarget(view: View): View? {
        if (view is TextView && view.text?.contains('°') == true) {
            var current: View? = view
            while (current != null) {
                if (current.hasOnClickListeners()) return current
                current = current.parent as? View
            }
        }
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                findWeatherClickTarget(view.getChildAt(i))?.let { return it }
            }
        }
        return null
    }

    private class ReaderHost(context: Context) : AppWidgetHost(context, HOST_ID) {
        override fun onCreateView(
            context: Context,
            appWidgetId: Int,
            appWidget: AppWidgetProviderInfo?
        ): AppWidgetHostView = ReaderView(context)
    }

    private class ReaderView(context: Context) : AppWidgetHostView(context) {
        var onUpdate: ((AppWidgetHostView) -> Unit)? = null

        override fun updateAppWidget(remoteViews: RemoteViews?) {
            super.updateAppWidget(remoteViews)
            onUpdate?.invoke(this)
        }
    }
}
