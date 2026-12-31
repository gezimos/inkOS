package com.github.gezimos.inkos.helper.system

import android.content.Context
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.github.gezimos.inkos.R
import com.github.gezimos.inkos.data.Prefs

object LanguageHelper {
    private const val TAG = "LanguageHelper"

    // Keep in sync with res/xml/locales_config.xml. Names stay in their own language.
    val TAGS: List<String> =
        listOf(
            "", "en", "de", "es", "fr", "it", "nl", "pl", "pt-BR",
            "ru", "uk", "ar", "he", "zh-CN", "ja", "ko"
        )

    fun displayName(context: Context, tag: String): String = when (tag) {
        "" -> context.getString(R.string.language_system)
        "en" -> "English"
        "de" -> "Deutsch (German)"
        "es" -> "Español (Spanish)"
        "fr" -> "Français (French)"
        "it" -> "Italiano (Italian)"
        "nl" -> "Nederlands (Dutch)"
        "pl" -> "Polski (Polish)"
        "pt-BR" -> "Português (Brazilian Portuguese)"
        "ru" -> "Русский (Russian)"
        "uk" -> "Українська (Ukrainian)"
        "ar" -> "العربية (Arabic)"
        "he" -> "עברית (Hebrew)"
        "zh-CN" -> "简体中文 (Simplified Chinese)"
        "ja" -> "日本語 (Japanese)"
        "ko" -> "한국어 (Korean)"
        else -> tag
    }

    fun apply(tag: String) {
        try {
            val locales = if (tag.isEmpty()) {
                LocaleListCompat.getEmptyLocaleList()
            } else {
                LocaleListCompat.forLanguageTags(tag)
            }
            if (AppCompatDelegate.getApplicationLocales() != locales) {
                AppCompatDelegate.setApplicationLocales(locales)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to apply language '$tag'", e)
        }
    }

    // Devices below API 33 have no system store, so the choice is re-applied on launch
    fun restore(prefs: Prefs) {
        val tag = prefs.appLanguage
        if (tag.isNotEmpty()) apply(tag)
    }
}
