package com.github.gezimos.inkos.ui.home

import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import com.github.gezimos.inkos.data.Prefs
import com.github.gezimos.inkos.helper.weather.SmartspaceWeather
import com.github.gezimos.inkos.helper.weather.WeatherCondition
import com.github.gezimos.inkos.helper.weather.WeatherHelper
import com.github.gezimos.inkos.helper.system.DeviceHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal class HomeWeatherUpdater(
    private val context: Context,
    private val prefs: Prefs,
    private val onWeather: (text: String?, icon: Int?) -> Unit
) {
    private var observer: ContentObserver? = null
    private var job: Job? = null
    private var scope: CoroutineScope? = null

    fun start(scope: CoroutineScope) {
        if (!DeviceHelper.hasWeatherSource(context)) return
        this.scope = scope
        val stored = prefs.lastWeatherText
        if (stored != null && System.currentTimeMillis() - prefs.lastWeatherAt < CACHE_MAX_AGE_MS) {
            onWeather(stored, storedIcon())
        }
        if (!WeatherHelper.isInstalled(context)) {
            SmartspaceWeather.start(context)
            job?.cancel()
            job = scope.launch {
                combine(SmartspaceWeather.temperature, SmartspaceWeather.condition) { temperature, condition ->
                    temperature to condition
                }.collect { (temperature, condition) ->
                    if (temperature != null) {
                        store(temperature, condition)
                        onWeather(temperature, condition?.icon)
                    }
                }
            }
            return
        }
        refresh()
        if (observer != null) return
        try {
            val contentObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
                override fun onChange(selfChange: Boolean) {
                    refresh()
                }
            }
            observer = contentObserver
            context.contentResolver.registerContentObserver(WeatherHelper.WidgetUri, false, contentObserver)
        } catch (_: Exception) {
            observer = null
        }
    }

    fun stop() {
        job?.cancel()
        job = null
        SmartspaceWeather.stop()
        val registered = observer ?: return
        observer = null
        try {
            context.contentResolver.unregisterContentObserver(registered)
        } catch (_: Exception) {
        }
    }

    private fun refresh() {
        val scope = scope ?: return
        scope.launch {
            val weather = withContext(Dispatchers.IO) { WeatherHelper.read(context) }
            if (weather != null) {
                store(weather.text, weather.condition)
                onWeather(weather.text, weather.condition?.icon)
            } else {
                val fresh = freshStored()
                onWeather(fresh, if (fresh != null) storedIcon() else null)
            }
        }
    }

    private fun store(weather: String, condition: WeatherCondition?) {
        prefs.lastWeatherText = weather
        prefs.lastWeatherCondition = condition?.name
        prefs.lastWeatherAt = System.currentTimeMillis()
    }

    private fun storedIcon(): Int? = WeatherCondition.fromName(prefs.lastWeatherCondition)?.icon

    private fun freshStored(): String? {
        val stored = prefs.lastWeatherText ?: return null
        return if (System.currentTimeMillis() - prefs.lastWeatherAt < CACHE_MAX_AGE_MS) stored else null
    }

    private companion object {
        const val CACHE_MAX_AGE_MS = 6L * 60 * 60 * 1000
    }
}
