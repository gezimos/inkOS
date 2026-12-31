package com.github.gezimos.inkos.helper.weather

import androidx.annotation.DrawableRes
import com.github.gezimos.inkos.R

enum class WeatherCondition(@param:DrawableRes val icon: Int) {
    ClearDay(R.drawable.ic_weather_clear_day),
    ClearNight(R.drawable.ic_weather_clear_night),
    PartlyCloudyDay(R.drawable.ic_weather_partly_cloudy_day),
    PartlyCloudyNight(R.drawable.ic_weather_partly_cloudy_night),
    Cloudy(R.drawable.ic_weather_cloudy),
    Foggy(R.drawable.ic_weather_foggy),
    Mix(R.drawable.ic_weather_mix),
    Rainy(R.drawable.ic_weather_rainy),
    RainyLight(R.drawable.ic_weather_rainy_light),
    Snowy(R.drawable.ic_weather_snowy),
    Thunderstorm(R.drawable.ic_weather_thunderstorm);

    companion object {
        fun fromName(name: String?): WeatherCondition? = entries.firstOrNull { it.name == name }

        fun fromOpenWeather(id: Int?, iconInfo: String?): WeatherCondition? {
            if (id == null || id <= 0) return null
            val day = iconInfo == null || iconInfo.endsWith("d")
            return when (id) {
                in 200..232 -> Thunderstorm
                in 300..321 -> RainyLight
                511 -> Mix
                in 500..531 -> Rainy
                in 611..616 -> Mix
                in 600..622 -> Snowy
                in 701..781 -> Foggy
                800, 801 -> if (day) ClearDay else ClearNight
                802, 803 -> if (day) PartlyCloudyDay else PartlyCloudyNight
                else -> Cloudy
            }
        }

        fun fromDescription(description: String?, isNight: Boolean): WeatherCondition? {
            val text = description?.lowercase()?.takeIf { it.isNotBlank() } ?: return null
            fun has(vararg words: String) = words.any { text.contains(it) }
            return when {
                has("thunder", "storm") -> Thunderstorm
                has("sleet", "freezing", "hail", "ice pellet", "wintry", "rain and snow", "snow and rain", "mix") -> Mix
                has("snow", "flurr", "blizzard") -> Snowy
                has("drizzle", "light rain", "light shower", "scattered shower", "sprinkle") -> RainyLight
                has("rain", "shower") -> Rainy
                has("fog", "mist", "haze", "smoke", "dust", "sand") -> Foggy
                has("partly", "mostly sunny", "mostly clear", "intermittent cloud") -> if (isNight) PartlyCloudyNight else PartlyCloudyDay
                has("cloud", "overcast") -> Cloudy
                has("sunny", "clear", "fair") -> if (isNight) ClearNight else ClearDay
                else -> null
            }
        }
    }
}
