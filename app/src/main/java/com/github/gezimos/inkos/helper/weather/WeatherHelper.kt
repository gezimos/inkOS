package com.github.gezimos.inkos.helper.weather

import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.net.Uri
import com.github.gezimos.inkos.R

object WeatherHelper {

    const val PACKAGE = "com.mudita.weather"

    val WidgetUri: Uri = Uri.parse("content://$PACKAGE/widget_weather")

    private val TEMPERATURE = Regex("-?\\d{1,3}\\s*°\\s*(?:[CF](?![A-Za-z]))?")

    // The Kompakt only carries the weather app on MuditaOS; a custom ROM has the hardware but
    // not the app, so availability has to be read from the provider rather than the model.
    fun isInstalled(context: Context): Boolean = try {
        context.packageManager.resolveContentProvider(PACKAGE, 0) != null
    } catch (_: Exception) {
        false
    }

    fun parseTemperature(texts: List<String>): String? {
        for (text in texts.asReversed()) {
            val match = TEMPERATURE.find(text) ?: continue
            return match.value.replace(" ", "")
        }
        return null
    }

    data class Reading(val text: String, val condition: WeatherCondition?)

    fun read(context: Context): Reading? = try {
        context.contentResolver.query(WidgetUri, null, null, null, null)?.use { cursor ->
            if (!cursor.moveToFirst()) {
                null
            } else if (intOrNull(cursor, "is_error") != 0) {
                null
            } else {
                val temperature = intOrNull(cursor, "temperature")
                if (temperature == null) {
                    null
                } else {
                    val unit = strOrNull(cursor, "measurement_unit").orEmpty()
                    Reading(
                        context.getString(R.string.weather_temp, temperature, unit),
                        WeatherCondition.fromOpenWeather(intOrNull(cursor, "weather_icon_id"), strOrNull(cursor, "weather_icon_info"))
                    )
                }
            }
        }
    } catch (_: Exception) {
        null
    }

    fun openApp(context: Context): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(PACKAGE)
            ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) ?: return false
        return try {
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun intOrNull(cursor: Cursor, name: String): Int? {
        val index = cursor.getColumnIndex(name)
        return if (index < 0 || cursor.isNull(index)) null else cursor.getInt(index)
    }

    private fun strOrNull(cursor: Cursor, name: String): String? {
        val index = cursor.getColumnIndex(name)
        return if (index < 0 || cursor.isNull(index)) null else cursor.getString(index)
    }
}
