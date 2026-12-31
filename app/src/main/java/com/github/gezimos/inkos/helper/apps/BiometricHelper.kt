package com.github.gezimos.inkos.helper.apps

import android.content.Context
import android.widget.Toast
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.github.gezimos.inkos.R
import com.github.gezimos.inkos.data.AppListItem

class BiometricHelper(private val fragment: Fragment) {
    interface CallbackApp {
        fun onAuthenticationSucceeded(appListItem: AppListItem)
        fun onAuthenticationFailed()
        fun onAuthenticationError(errorCode: Int, errorMessage: CharSequence?)
    }

    interface CallbackSettings {
        fun onAuthenticationSucceeded()
        fun onAuthenticationFailed()
        fun onAuthenticationError(errorCode: Int, errorMessage: CharSequence?)
    }

    fun startBiometricAuth(appListItem: AppListItem, callbackApp: CallbackApp) {
        authenticate(
            title = fragment.getString(R.string.text_biometric_login),
            subtitle = fragment.getString(R.string.text_biometric_login_app, appListItem.activityLabel),
            onFailed = { callbackApp.onAuthenticationFailed() },
            onError = { code, message -> callbackApp.onAuthenticationError(code, message) },
            onSuccess = { callbackApp.onAuthenticationSucceeded(appListItem) }
        )
    }

    fun startBiometricSettingsAuth(callbackSettings: CallbackSettings) {
        authenticate(
            title = fragment.getString(R.string.text_biometric_login),
            subtitle = fragment.getString(R.string.text_biometric_login_sub),
            onFailed = { callbackSettings.onAuthenticationFailed() },
            onError = { code, message -> callbackSettings.onAuthenticationError(code, message) },
            onSuccess = { callbackSettings.onAuthenticationSucceeded() }
        )
    }

    fun authenticate(
        title: String,
        subtitle: String? = null,
        onFailed: () -> Unit = {},
        onError: (Int, CharSequence) -> Unit = { _, _ -> },
        onSuccess: () -> Unit
    ) {
        val context = fragment.requireContext()
        if (!canAuthenticate(context)) {
            Toast.makeText(context, R.string.toast_biometric_unavailable, Toast.LENGTH_SHORT).show()
            return
        }

        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                onSuccess()
            }

            override fun onAuthenticationFailed() {
                onFailed()
            }

            override fun onAuthenticationError(errorCode: Int, errorMessage: CharSequence) {
                if (errorCode !in CANCEL_CODES) {
                    Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
                }
                onError(errorCode, errorMessage)
            }
        }

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setAllowedAuthenticators(AUTHENTICATORS)
            .setConfirmationRequired(false)
            .build()

        BiometricPrompt(fragment, ContextCompat.getMainExecutor(context), callback).authenticate(promptInfo)
    }

    companion object {
        private const val AUTHENTICATORS =
            BiometricManager.Authenticators.BIOMETRIC_WEAK or BiometricManager.Authenticators.DEVICE_CREDENTIAL

        private val CANCEL_CODES = setOf(
            BiometricPrompt.ERROR_CANCELED,
            BiometricPrompt.ERROR_USER_CANCELED,
            BiometricPrompt.ERROR_NEGATIVE_BUTTON
        )

        fun canAuthenticate(context: Context): Boolean =
            BiometricManager.from(context).canAuthenticate(AUTHENTICATORS) == BiometricManager.BIOMETRIC_SUCCESS
    }
}
