package com.github.gezimos.inkos

import com.github.gezimos.inkos.helper.TimeZones
import com.github.gezimos.inkos.helper.WeatherCondition
import com.github.gezimos.inkos.helper.WeatherHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.TimeZone

class WeatherClockTest : PrefsSafeTest() {

    @Test
    fun temperatureUsesLastReading() {
        assertEquals("6°C", WeatherHelper.parseTemperature(listOf("High 9° Low 2°", "6°C")))
        assertEquals("-3°", WeatherHelper.parseTemperature(listOf("-3 °")))
        assertNull(WeatherHelper.parseTemperature(listOf("Saturday, Nov 7")))
    }

    @Test
    fun openWeatherCodes() {
        assertEquals(WeatherCondition.Thunderstorm, WeatherCondition.fromOpenWeather(211, "11d"))
        assertEquals(WeatherCondition.RainyLight, WeatherCondition.fromOpenWeather(300, "09d"))
        assertEquals(WeatherCondition.Mix, WeatherCondition.fromOpenWeather(511, "13d"))
        assertEquals(WeatherCondition.Rainy, WeatherCondition.fromOpenWeather(501, "10d"))
        assertEquals(WeatherCondition.Snowy, WeatherCondition.fromOpenWeather(601, "13d"))
        assertEquals(WeatherCondition.Foggy, WeatherCondition.fromOpenWeather(741, "50d"))
        assertEquals(WeatherCondition.ClearDay, WeatherCondition.fromOpenWeather(800, "01d"))
        assertEquals(WeatherCondition.ClearNight, WeatherCondition.fromOpenWeather(800, "01n"))
        assertEquals(WeatherCondition.PartlyCloudyNight, WeatherCondition.fromOpenWeather(802, "03n"))
        assertEquals(WeatherCondition.Cloudy, WeatherCondition.fromOpenWeather(804, "04d"))
        assertNull(WeatherCondition.fromOpenWeather(0, null))
        assertNull(WeatherCondition.fromOpenWeather(null, null))
    }

    @Test
    fun glanceLabels() {
        assertEquals(WeatherCondition.Cloudy, WeatherCondition.fromDescription("Cloudy", false))
        assertEquals(WeatherCondition.Cloudy, WeatherCondition.fromDescription("Mostly cloudy", false))
        assertEquals(WeatherCondition.PartlyCloudyDay, WeatherCondition.fromDescription("Partly cloudy", false))
        assertEquals(WeatherCondition.PartlyCloudyNight, WeatherCondition.fromDescription("Partly cloudy", true))
        assertEquals(WeatherCondition.ClearDay, WeatherCondition.fromDescription("Sunny", false))
        assertEquals(WeatherCondition.ClearNight, WeatherCondition.fromDescription("Clear", true))
        assertEquals(WeatherCondition.RainyLight, WeatherCondition.fromDescription("Light rain", false))
        assertEquals(WeatherCondition.Rainy, WeatherCondition.fromDescription("Showers", false))
        assertEquals(WeatherCondition.Thunderstorm, WeatherCondition.fromDescription("Thunderstorms", false))
        assertEquals(WeatherCondition.Snowy, WeatherCondition.fromDescription("Light snow", false))
        assertEquals(WeatherCondition.Mix, WeatherCondition.fromDescription("Rain and snow", false))
        assertEquals(WeatherCondition.Foggy, WeatherCondition.fromDescription("Haze", false))
        assertNull(WeatherCondition.fromDescription("Bewölkt", false))
        assertNull(WeatherCondition.fromDescription(null, false))
    }

    @Test
    fun conditionNamesRoundTrip() {
        WeatherCondition.entries.forEach { assertEquals(it, WeatherCondition.fromName(it.name)) }
        assertNull(WeatherCondition.fromName("Nope"))
    }

    @Test
    fun offsetLabels() {
        assertEquals("UTC+0", TimeZones.offsetLabel(0))
        assertEquals("UTC-6", TimeZones.offsetLabel(-6 * 3_600_000))
        assertEquals("UTC+5:30", TimeZones.offsetLabel(5 * 3_600_000 + 30 * 60_000))
    }

    @Test
    fun zoneListComesFromThePhone() {
        val zones = TimeZones.all()
        assertTrue(zones.size > 300)
        assertEquals(zones.size, zones.map { it.id }.toSet().size)
        assertEquals(zones.sortedWith(compareBy<TimeZones.Zone> { it.offsetMs }.thenBy { it.city }), zones)
        val chicago = zones.first { it.id == "America/Chicago" }
        assertTrue(chicago.matches("central"))
        assertTrue(chicago.matches("chicago"))
        assertTrue(zones.any { it.matches("india") || it.id == "Asia/Kolkata" })
    }

    @Test
    fun closestCityForOffset() {
        val now = System.currentTimeMillis()
        listOf(-8, -6, -5, 0, 1, 2, 9).forEach { hours ->
            val target = hours * 3_600_000
            val id = TimeZones.closestToOffset(target, now)
            assertEquals("offset $hours picked $id", target, TimeZone.getTimeZone(id).getOffset(now))
        }
        val halfHour = TimeZones.closestToOffset(5 * 3_600_000 + 30 * 60_000, now)
        assertEquals(5 * 3_600_000 + 30 * 60_000, TimeZone.getTimeZone(halfHour).getOffset(now))
    }

    @Test
    fun secondClockMigratesFromOffset() {
        prefs.sharedPrefs.edit().remove("SECOND_CLOCK_ZONE").putInt("SECOND_CLOCK_OFFSET_HOURS", 0).commit()
        assertEquals(TimeZone.getDefault().id, prefs.secondClockZone)

        val now = System.currentTimeMillis()
        prefs.sharedPrefs.edit().remove("SECOND_CLOCK_ZONE").putInt("SECOND_CLOCK_OFFSET_HOURS", -8).commit()
        val migrated = prefs.secondClockZone
        assertEquals(
            TimeZone.getDefault().getOffset(now) - 8 * 3_600_000,
            TimeZone.getTimeZone(migrated).getOffset(now)
        )
        assertEquals(migrated, prefs.sharedPrefs.getString("SECOND_CLOCK_ZONE", null))

        prefs.secondClockZone = "Asia/Tokyo"
        assertEquals("Asia/Tokyo", prefs.secondClockZone)
    }

    @Test
    fun oldBackupResetsZoneOnRestore() {
        prefs.secondClockZone = "Asia/Tokyo"
        val backup = """{"SECOND_CLOCK_OFFSET_HOURS":3}"""
        prefs.loadFromString(backup)
        assertNull(prefs.sharedPrefs.getString("SECOND_CLOCK_ZONE", null))
        assertNotNull(prefs.secondClockZone)
    }

    @Test
    fun backupKeepsLongsWhole() {
        prefs.lastWeatherAt = 1_793_000_000_000L
        val json = prefs.saveToString()
        prefs.sharedPrefs.edit().putFloat("LAST_WEATHER_AT", 1f).commit()
        prefs.loadFromString(json)
        assertEquals(1_793_000_000_000L, prefs.sharedPrefs.all["LAST_WEATHER_AT"])
        assertEquals(1_793_000_000_000L, prefs.lastWeatherAt)
    }

    @Test
    fun weatherTimestampReadsLegacyFloat() {
        prefs.sharedPrefs.edit().putFloat("LAST_WEATHER_AT", 1.5e12f).commit()
        assertTrue(prefs.lastWeatherAt > 0L)
    }

    @Test
    fun cachedWeatherCondition() {
        prefs.lastWeatherCondition = WeatherCondition.Snowy.name
        assertEquals(WeatherCondition.Snowy, WeatherCondition.fromName(prefs.lastWeatherCondition))
        prefs.lastWeatherCondition = null
        assertNull(prefs.lastWeatherCondition)
    }
}
