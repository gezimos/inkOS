package com.github.gezimos.inkos.helper.font

import com.github.gezimos.inkos.data.Constants.FontFamily
import java.util.Locale

object FontCoverage {

    private val CYRILLIC = setOf(
        FontFamily.Iosevka,
        FontFamily.Lato,
        FontFamily.Manrope,
        FontFamily.Merriweather,
        FontFamily.Oswald,
        FontFamily.Vollkorn
    )

    private val LATIN_EXTENDED = FontFamily.entries - setOf(FontFamily.Hoog, FontFamily.Shortstack)

    private val NONE = emptySet<FontFamily>()

    private fun requiredSet(language: String): Set<FontFamily>? = when (language) {
        "pl", "tr", "cs", "sk", "hu", "ro", "hr", "sl", "lt", "lv" -> LATIN_EXTENDED.toSet()
        "ru", "uk", "be", "bg", "sr", "mk", "kk" -> CYRILLIC
        "ar", "fa", "ur", "he", "iw", "zh", "ja", "ko" -> NONE
        else -> null
    }

    private fun alwaysAllowed(font: FontFamily) =
        font == FontFamily.System || font == FontFamily.Custom

    fun supports(font: FontFamily, locale: Locale = Locale.getDefault()): Boolean {
        val required = requiredSet(locale.language) ?: return true
        return alwaysAllowed(font) || font in required
    }

    fun resolve(font: FontFamily, locale: Locale = Locale.getDefault()): FontFamily =
        if (supports(font, locale)) font else FontFamily.System

    fun selectable(locale: Locale = Locale.getDefault()): List<FontFamily> =
        FontFamily.entries.filter { supports(it, locale) }
}
