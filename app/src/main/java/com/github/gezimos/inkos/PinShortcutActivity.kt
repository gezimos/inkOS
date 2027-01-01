package com.github.gezimos.inkos

import android.content.Intent
import android.content.pm.LauncherApps
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.github.gezimos.common.showShortToast
import com.github.gezimos.inkos.helper.apps.PinnedShortcutUtility

/**
 * Activity that handles incoming shortcut pin requests from other apps.
 * 
 * This handles two types of requests:
 * 1. Legacy INSTALL_SHORTCUT intents (deprecated but still used)
 * 2. LauncherApps.PinItemRequest (API 26+) for modern pinning
 */
class PinShortcutActivity : AppCompatActivity() {
    
    companion object {
        private const val TAG = "PinShortcutActivity"
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Process the intent and finish immediately
        handleIntent(intent)
    }
    
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }
    
    private fun handleIntent(intent: Intent?) {
        if (intent == null) {
            finish()
            return
        }
        
        Log.d(TAG, "Received intent: ${intent.action}")
        
        when {
            // Handle modern pin request (API 26+)
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            intent.action == LauncherApps.ACTION_CONFIRM_PIN_SHORTCUT -> {
                handlePinShortcutRequest()
            }
            
            intent.action == "com.android.launcher.action.INSTALL_SHORTCUT" -> {
                handleInstallShortcut(intent)
            }
            
            else -> {
                Log.w(TAG, "Unknown intent action: ${intent.action}")
                finish()
            }
        }
    }
    
    /**
     * Handle modern pin shortcut request (API 26+).
     * The system provides a PinItemRequest that we can accept or reject.
     */
    private fun handlePinShortcutRequest() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            finish()
            return
        }
        
        try {
            val launcherApps = getSystemService(LAUNCHER_APPS_SERVICE) as LauncherApps
            val request = launcherApps.getPinItemRequest(intent)
            
            if (request == null) {
                Log.e(TAG, "No pin request found in intent")
                finish()
                return
            }
            
            when (request.requestType) {
                LauncherApps.PinItemRequest.REQUEST_TYPE_SHORTCUT -> {
                    val shortcutInfo = request.shortcutInfo
                    if (shortcutInfo != null) {
                        val label = shortcutInfo.shortLabel?.toString()
                            ?: shortcutInfo.longLabel?.toString()
                            ?: shortcutInfo.id
                        
                        Log.d(TAG, "Pin request for shortcut: ${shortcutInfo.`package`}/${shortcutInfo.id} ($label)")
                        
                        // Accept the pin request
                        val accepted = PinnedShortcutUtility.acceptPinRequest(this, request)
                        
                        if (accepted) {
                            showShortToast(getString(R.string.toast_shortcut_pinned, label))
                            
                            // Notify the apps repository to refresh
                            try {
                                val appsRepo = com.github.gezimos.inkos.data.repository.AppsRepository.getInstance(application)
                                appsRepo.onPackageChanged()
                            } catch (e: Exception) {
                                Log.e(TAG, "Failed to refresh app list", e)
                            }
                        } else {
                            showShortToast(getString(R.string.toast_shortcut_pin_failed))
                        }
                    } else {
                        Log.e(TAG, "ShortcutInfo is null in pin request")
                    }
                }
                
                LauncherApps.PinItemRequest.REQUEST_TYPE_APPWIDGET -> {
                    // We don't support widget pinning yet
                    Log.d(TAG, "Widget pin request - not supported")
                    showShortToast(getString(R.string.toast_widget_pin_unsupported))
                }
                
                else -> {
                    Log.w(TAG, "Unknown pin request type: ${request.requestType}")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error handling pin shortcut request", e)
            showShortToast(getString(R.string.toast_shortcut_pin_error))
        }
        
        finish()
    }
    
    /**
     * Handle INSTALL_SHORTCUT broadcast (converted to activity start).
     * This is another legacy mechanism for shortcut installation.
     */
    private fun handleInstallShortcut(intent: Intent) {
        try {
            val shortcutIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra(Intent.EXTRA_SHORTCUT_INTENT, Intent::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(Intent.EXTRA_SHORTCUT_INTENT)
            }
            
            val shortcutName = intent.getStringExtra(Intent.EXTRA_SHORTCUT_NAME) ?: getString(R.string.default_shortcut_name)

            if (shortcutIntent != null) {
                val packageName = shortcutIntent.`package`
                    ?: shortcutIntent.component?.packageName
                    ?: "unknown"

                val shortcutId = "install_${System.currentTimeMillis()}"
                
                Log.d(TAG, "Install shortcut: $packageName/$shortcutId ($shortcutName)")
                
                val added = PinnedShortcutUtility.addPinnedShortcut(
                    context = this,
                    packageName = packageName,
                    shortcutId = shortcutId,
                    label = shortcutName
                )
                
                if (added) {
                    showShortToast(getString(R.string.toast_shortcut_installed, shortcutName))
                    
                    try {
                        val appsRepo = com.github.gezimos.inkos.data.repository.AppsRepository.getInstance(application)
                        appsRepo.onPackageChanged()
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to refresh app list", e)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error handling install shortcut", e)
        }
        
        finish()
    }
}
