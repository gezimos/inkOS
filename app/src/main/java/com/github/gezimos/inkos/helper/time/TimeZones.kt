package com.github.gezimos.inkos.helper.time

import android.icu.text.TimeZoneNames
import android.icu.util.ULocale
import java.util.Locale
import java.util.TimeZone

object TimeZones {

    data class Zone(
        val id: String,
        val city: String,
        val offsetMs: Int,
        val country: String = "",
        val zoneName: String = ""
    ) {
        val label: String get() = "$city (${offsetLabel(offsetMs)})"
        val title: String get() = if (country.isNotBlank() && country != city) "$city, $country" else city
        val detail: String get() = listOf(zoneName, offsetLabel(offsetMs)).filter { it.isNotBlank() }.joinToString(" · ")

        fun matches(query: String): Boolean =
            listOf(city, country, zoneName, id, offsetLabel(offsetMs)).any { it.lowercase().contains(query) }
    }

    @Volatile
    private var cachedKey: String? = null

    @Volatile
    private var cached: List<Zone> = emptyList()

    private fun names(locale: Locale): TimeZoneNames = TimeZoneNames.getInstance(ULocale.forLocale(locale))

    private fun canonicalIds(): Set<String> =
        android.icu.util.TimeZone.getAvailableIDs(
            android.icu.util.TimeZone.SystemTimeZoneType.CANONICAL_LOCATION, null, null
        )

    fun all(locale: Locale = Locale.getDefault()): List<Zone> {
        val now = System.currentTimeMillis()
        val key = "$locale:${now / 3_600_000}"
        if (key == cachedKey) return cached
        val tzNames = names(locale)
        val zones = canonicalIds().map { id ->
            val region = try { android.icu.util.TimeZone.getRegion(id) } catch (_: Exception) { null }
            val country = region?.takeIf { it.length == 2 }?.let { Locale("", it).getDisplayCountry(locale) }.orEmpty()
            val zoneName = tzNames.getDisplayName(id, TimeZoneNames.NameType.LONG_GENERIC, now)
                ?: tzNames.getDisplayName(id, TimeZoneNames.NameType.LONG_STANDARD, now)
                ?: ""
            Zone(id, cityName(tzNames, id), TimeZone.getTimeZone(id).getOffset(now), country, zoneName)
        }.sortedWith(compareBy<Zone> { it.offsetMs }.thenBy { it.city })
        cachedKey = key
        cached = zones
        return zones
    }

    fun city(id: String, locale: Locale = Locale.getDefault()): String = cityName(names(locale), id)

    fun label(id: String, locale: Locale = Locale.getDefault()): String =
        Zone(id, city(id, locale), TimeZone.getTimeZone(id).getOffset(System.currentTimeMillis())).label

    fun offsetLabel(offsetMs: Int): String {
        val totalMinutes = offsetMs / 60_000
        val sign = if (totalMinutes < 0) "-" else "+"
        val hours = kotlin.math.abs(totalMinutes) / 60
        val minutes = kotlin.math.abs(totalMinutes) % 60
        return if (minutes == 0) "UTC$sign$hours" else "UTC$sign$hours:${minutes.toString().padStart(2, '0')}"
    }

    fun closestToOffset(targetOffsetMs: Int, now: Long = System.currentTimeMillis()): String {
        val ids = canonicalIds()
        val matching = ids.filter { TimeZone.getTimeZone(it).getOffset(now) == targetOffsetMs }
        if (matching.isEmpty()) {
            return ids.minByOrNull { kotlin.math.abs(TimeZone.getTimeZone(it).getOffset(now) - targetOffsetMs) }
                ?: TimeZone.getDefault().id
        }
        val tzNames = names(Locale.ROOT)
        val byMetaZone = matching.groupBy { tzNames.getMetaZoneID(it, now) }
        val metaZone = byMetaZone.keys.filterNotNull().maxByOrNull { byMetaZone[it]?.size ?: 0 }
        if (metaZone != null) {
            val reference = tzNames.getReferenceZoneID(metaZone, "001")
            if (reference != null && reference in matching) return reference
            return byMetaZone[metaZone].orEmpty().minOrNull() ?: matching.min()
        }
        return matching.min()
    }

    private fun cityName(tzNames: TimeZoneNames, id: String): String =
        tzNames.getExemplarLocationName(id)?.takeIf { it.isNotBlank() }
            ?: id.substringAfterLast('/').replace('_', ' ')
}
