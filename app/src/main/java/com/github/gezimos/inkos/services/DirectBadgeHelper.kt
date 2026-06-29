package com.github.gezimos.inkos.services

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.os.Handler
import android.os.HandlerThread
import android.provider.CallLog
import androidx.core.content.ContextCompat
import com.github.gezimos.inkos.R
import com.github.gezimos.inkos.helper.device.DeviceHelper

class DirectBadgeHelper private constructor(private val context: Context) {

    companion object {
        const val MUDITA_DIAL = "com.mudita.dial"

        @Volatile
        private var INSTANCE: DirectBadgeHelper? = null

        fun getInstance(context: Context): DirectBadgeHelper {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: DirectBadgeHelper(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    private var observerThread: HandlerThread? = null
    private var callLogObserver: ContentObserver? = null

    private fun enabled(): Boolean =
        DeviceHelper.isMuditaKompakt() && hasPermission()

    private fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALL_LOG) ==
            PackageManager.PERMISSION_GRANTED

    fun start() {
        if (!enabled()) return
        refresh()
        if (callLogObserver != null) return
        val thread = HandlerThread("MuditaCallLog").apply { start() }
        observerThread = thread
        val observer = object : ContentObserver(Handler(thread.looper)) {
            override fun onChange(selfChange: Boolean) {
                refresh()
            }
        }
        callLogObserver = observer
        try {
            context.contentResolver.registerContentObserver(
                CallLog.Calls.CONTENT_URI, true, observer
            )
        } catch (_: Exception) {
        }
    }

    fun stop() {
        callLogObserver?.let {
            try { context.contentResolver.unregisterContentObserver(it) } catch (_: Exception) {}
        }
        observerThread?.quitSafely()
        callLogObserver = null
        observerThread = null
    }

    private fun refresh() {
        if (!hasPermission()) return
        val nm = NotificationManager.getInstance(context)
        var count = 0
        var latestName: String? = null
        var latestTime = 0L
        try {
            context.contentResolver.query(
                CallLog.Calls.CONTENT_URI,
                arrayOf(CallLog.Calls.CACHED_NAME, CallLog.Calls.NUMBER, CallLog.Calls.DATE),
                "${CallLog.Calls.TYPE} = ? AND ${CallLog.Calls.NEW} = ?",
                arrayOf(CallLog.Calls.MISSED_TYPE.toString(), "1"),
                "${CallLog.Calls.DATE} DESC"
            )?.use { c ->
                count = c.count
                if (c.moveToFirst()) {
                    val name = c.getString(0)
                    val number = c.getString(1)
                    latestName = if (!name.isNullOrBlank()) name else number
                    latestTime = c.getLong(2)
                }
            }
        } catch (_: Exception) {
            return
        }

        if (count > 0) {
            nm.updateBadgeNotification(
                MUDITA_DIAL,
                NotificationManager.NotificationInfo(
                    count = count,
                    title = latestName,
                    text = context.getString(R.string.notif_missed_call),
                    category = null,
                    timestamp = if (latestTime > 0) latestTime else System.currentTimeMillis()
                )
            )
        } else {
            nm.updateBadgeNotification(MUDITA_DIAL, null)
        }
    }
}
