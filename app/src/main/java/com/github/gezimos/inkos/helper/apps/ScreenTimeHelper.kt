package com.github.gezimos.inkos.helper.apps

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Build
import com.github.gezimos.inkos.R

object ScreenTimeHelper {

    data class UsageLine(
        val total: String? = "0m",
        val online: String? = null,
        val offline: String? = null,
        val unlocks: String? = null
    )

    fun hasUsageAccess(context: Context): Boolean = try {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as android.app.AppOpsManager
        appOps.checkOpNoThrow(
            android.app.AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            context.packageName
        ) == android.app.AppOpsManager.MODE_ALLOWED
    } catch (_: Exception) {
        false
    }

    val unlocksSupported: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P

    private const val RAW_EVENTS_MAX_MS = 9L * 24 * 60 * 60 * 1000

    fun periodStart(period: Int, endTime: Long): Long = when (period) {
        0 -> java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }.timeInMillis
        1 -> endTime - 7L * 24 * 60 * 60 * 1000
        2 -> endTime - 30L * 24 * 60 * 60 * 1000
        else -> endTime - 365L * 24 * 60 * 60 * 1000
    }

    fun formatDuration(context: Context, ms: Long, format: Int = 0): String {
        val totalMinutes = (ms / 60_000).toInt()
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return when {
            format == 2 -> context.getString(R.string.usage_minutes, totalMinutes)
            format == 1 && totalMinutes >= 30 -> context.getString(R.string.usage_hours, (totalMinutes + 30) / 60)
            hours > 0 && minutes > 0 -> context.getString(R.string.usage_hours_minutes, hours, minutes)
            hours > 0 -> context.getString(R.string.usage_hours, hours)
            else -> context.getString(R.string.usage_minutes, minutes)
        }
    }

    fun countUnlocks(usm: UsageStatsManager, startTime: Long, endTime: Long): Int {
        if (!unlocksSupported) return 0
        if (endTime - startTime > RAW_EVENTS_MAX_MS) {
            return usm.queryEventStats(UsageStatsManager.INTERVAL_BEST, startTime, endTime)
                .filter { it.eventType == UsageEvents.Event.KEYGUARD_HIDDEN }
                .sumOf { it.count }
        }
        val events = usm.queryEvents(startTime, endTime)
        val event = UsageEvents.Event()
        var count = 0
        while (events.getNextEvent(event)) {
            if (event.eventType == UsageEvents.Event.KEYGUARD_HIDDEN) count++
        }
        return count
    }

    fun usageLine(context: Context, totalMs: Long, offlineMs: Long, unlocks: Int, split: Int, showUnlocks: Boolean, format: Int = 0) = UsageLine(
        total = if (split == 2) null else formatDuration(context, totalMs, format),
        online = if (split >= 1) formatDuration(context, totalMs - offlineMs, format) else null,
        offline = if (split >= 2) formatDuration(context, offlineMs, format) else null,
        unlocks = if (showUnlocks && unlocksSupported) unlocks.toString() else null
    )
}
