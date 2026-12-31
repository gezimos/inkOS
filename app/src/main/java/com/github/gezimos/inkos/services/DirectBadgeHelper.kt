package com.github.gezimos.inkos.services

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.HandlerThread
import android.provider.CallLog
import android.provider.ContactsContract
import android.provider.Telephony
import android.telecom.TelecomManager
import androidx.core.content.ContextCompat
import com.github.gezimos.inkos.R
import com.github.gezimos.inkos.helper.system.DeviceHelper

class DirectBadgeHelper private constructor(private val context: Context) {

    companion object {
        const val MUDITA_DIAL = "com.mudita.dial"
        const val MUDITA_MESSAGES = "com.mudita.messages"

        // Packages whose notifications inkOS builds from the call log / SMS providers
        // instead of the system tray, because these apps post no useful notifications.
        val DIRECT_PACKAGES = setOf(MUDITA_DIAL, MUDITA_MESSAGES)

        private const val CONV_MISSED_CALLS = "mudita_missed_calls"
        private const val CONV_UNREAD_SMS = "mudita_unread_sms"

        private const val MISSED_SELECTION =
            "((${CallLog.Calls.TYPE} IN (?, ?) AND ${CallLog.Calls.NEW} = 1) OR " +
                "(${CallLog.Calls.TYPE} = ? AND ${CallLog.Calls.IS_READ} = 0))"

        private val MISSED_ARGS = arrayOf(
            CallLog.Calls.MISSED_TYPE.toString(),
            CallLog.Calls.REJECTED_TYPE.toString(),
            CallLog.Calls.MISSED_TYPE.toString()
        )

        // Only when the Mudita app is the one handling calls or SMS; on another ROM the
        // default dialer or SMS app posts its own notification and this would double it.
        fun handlesCalls(context: Context): Boolean =
            context.getSystemService(TelecomManager::class.java)?.defaultDialerPackage == MUDITA_DIAL

        fun handlesSms(context: Context): Boolean =
            Telephony.Sms.getDefaultSmsPackage(context) == MUDITA_MESSAGES

        @Volatile
        private var INSTANCE: DirectBadgeHelper? = null

        fun getInstance(context: Context): DirectBadgeHelper {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: DirectBadgeHelper(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    private var callLogThread: HandlerThread? = null
    private var smsThread: HandlerThread? = null
    private var callLogObserver: ContentObserver? = null
    private var smsObserver: ContentObserver? = null

    private fun hasCallLogPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALL_LOG) ==
            PackageManager.PERMISSION_GRANTED

    private fun hasSmsPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS) ==
            PackageManager.PERMISSION_GRANTED

    fun start() {
        if (!DeviceHelper.isMuditaKompakt()) return
        if (handlesCalls(context)) startCallLog()
        if (handlesSms(context)) startSms()
    }

    private fun startCallLog() {
        if (!hasCallLogPermission()) return
        refreshCallLog()
        if (callLogObserver != null) return
        val thread = HandlerThread("MuditaCallLog").apply { start() }
        callLogThread = thread
        val observer = object : ContentObserver(Handler(thread.looper)) {
            override fun onChange(selfChange: Boolean) {
                refreshCallLog()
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

    private fun startSms() {
        if (!hasSmsPermission()) return
        refreshSms()
        if (smsObserver != null) return
        val thread = HandlerThread("MuditaSms").apply { start() }
        smsThread = thread
        val observer = object : ContentObserver(Handler(thread.looper)) {
            override fun onChange(selfChange: Boolean) {
                refreshSms()
            }
        }
        smsObserver = observer
        try {
            context.contentResolver.registerContentObserver(
                Telephony.MmsSms.CONTENT_URI, true, observer
            )
        } catch (_: Exception) {
        }
    }

    fun stop() {
        callLogObserver?.let {
            try { context.contentResolver.unregisterContentObserver(it) } catch (_: Exception) {}
        }
        smsObserver?.let {
            try { context.contentResolver.unregisterContentObserver(it) } catch (_: Exception) {}
        }
        callLogThread?.quitSafely()
        smsThread?.quitSafely()
        callLogObserver = null
        smsObserver = null
        callLogThread = null
        smsThread = null
    }

    private fun refreshCallLog() {
        if (!hasCallLogPermission()) return
        val nm = NotificationManager.getInstance(context)
        var count = 0
        var latestName: String? = null
        var latestTime = 0L
        try {
            context.contentResolver.query(
                CallLog.Calls.CONTENT_URI,
                arrayOf(CallLog.Calls.CACHED_NAME, CallLog.Calls.NUMBER, CallLog.Calls.DATE),
                MISSED_SELECTION,
                MISSED_ARGS,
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
            val timestamp = if (latestTime > 0) latestTime else System.currentTimeMillis()
            nm.updateBadgeNotification(
                MUDITA_DIAL,
                NotificationManager.NotificationInfo(
                    count = count,
                    title = latestName,
                    text = context.getString(R.string.notif_missed_call),
                    category = null,
                    timestamp = timestamp
                )
            )
            nm.updateConversationNotification(
                MUDITA_DIAL,
                NotificationManager.ConversationNotification(
                    conversationId = CONV_MISSED_CALLS,
                    conversationTitle = null,
                    sender = latestName,
                    message = context.getString(R.string.notif_missed_call),
                    timestamp = timestamp,
                    category = android.app.Notification.CATEGORY_CALL,
                    notificationKey = CONV_MISSED_CALLS
                )
            )
        } else {
            nm.updateBadgeNotification(MUDITA_DIAL, null)
            nm.removeConversationNotification(MUDITA_DIAL, CONV_MISSED_CALLS)
        }
    }

    private fun refreshSms() {
        if (!hasSmsPermission()) return
        val nm = NotificationManager.getInstance(context)
        var smsCount = 0
        var latestSender: String? = null
        var latestBody: String? = null
        var latestTime = 0L
        try {
            context.contentResolver.query(
                Telephony.Sms.Inbox.CONTENT_URI,
                arrayOf(Telephony.Sms.ADDRESS, Telephony.Sms.BODY, Telephony.Sms.DATE),
                "${Telephony.Sms.READ} = ?",
                arrayOf("0"),
                "${Telephony.Sms.DATE} DESC"
            )?.use { c ->
                smsCount = c.count
                if (c.moveToFirst()) {
                    val address = c.getString(0)
                    latestSender = resolveContactName(address) ?: address
                    latestBody = c.getString(1)
                        ?.replace("\n", " ")?.replace("\r", " ")
                        ?.trim()?.replace(Regex("\\s+"), " ")?.take(300)
                    latestTime = c.getLong(2)
                }
            }
        } catch (_: Exception) {
            return
        }

        val mmsCount = try {
            context.contentResolver.query(
                Telephony.Mms.Inbox.CONTENT_URI,
                arrayOf(Telephony.Mms._ID),
                "${Telephony.Mms.READ} = ?",
                arrayOf("0"),
                null
            )?.use { it.count } ?: 0
        } catch (_: Exception) {
            0
        }

        val total = smsCount + mmsCount
        if (total > 0) {
            val timestamp = if (latestTime > 0) latestTime else System.currentTimeMillis()
            val messageText = latestBody?.takeIf { it.isNotBlank() }
                ?: context.getString(R.string.notif_new_message)
            nm.updateBadgeNotification(
                MUDITA_MESSAGES,
                NotificationManager.NotificationInfo(
                    count = total,
                    title = latestSender,
                    text = messageText,
                    category = null,
                    timestamp = timestamp
                )
            )
            nm.updateConversationNotification(
                MUDITA_MESSAGES,
                NotificationManager.ConversationNotification(
                    conversationId = CONV_UNREAD_SMS,
                    conversationTitle = null,
                    sender = latestSender,
                    message = messageText,
                    timestamp = timestamp,
                    category = android.app.Notification.CATEGORY_MESSAGE,
                    notificationKey = CONV_UNREAD_SMS
                )
            )
        } else {
            nm.updateBadgeNotification(MUDITA_MESSAGES, null)
            nm.removeConversationNotification(MUDITA_MESSAGES, CONV_UNREAD_SMS)
        }
    }

    private fun resolveContactName(address: String?): String? {
        if (address.isNullOrBlank()) return null
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) !=
            PackageManager.PERMISSION_GRANTED) return null
        return try {
            val uri = Uri.withAppendedPath(
                ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(address)
            )
            context.contentResolver.query(
                uri, arrayOf(ContactsContract.PhoneLookup.DISPLAY_NAME), null, null, null
            )?.use { c ->
                if (c.moveToFirst()) c.getString(0)?.takeIf { it.isNotBlank() } else null
            }
        } catch (_: Exception) {
            null
        }
    }
}
