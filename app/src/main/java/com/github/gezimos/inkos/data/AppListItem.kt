package com.github.gezimos.inkos.data

import android.os.Process
import android.os.UserHandle
import java.text.Collator
import java.text.Normalizer
import java.util.Locale

private val DIACRITICS = Regex("\\p{InCombiningDiacriticalMarks}+")
private val PUNCTUATION = Regex("[-_+,. ]")

/** Lightweight normalization identical to SearchHelper.normalizeString — lives here to avoid
 *  a circular dependency and to keep AppListItem self-contained. */
internal fun normalizeLabel(input: String): String {
    return Normalizer.normalize(input.uppercase(Locale.getDefault()), Normalizer.Form.NFD)
        .replace(DIACRITICS, "")
        .replace(PUNCTUATION, "")
}

val collator: Collator = Collator.getInstance().apply {
    strength = Collator.PRIMARY
    decomposition = Collator.CANONICAL_DECOMPOSITION
}

object AppInitials {
    @Volatile
    private var hanIsPinyin = false

    private val transliterator by lazy {
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                android.icu.text.Transliterator.getInstance("Any-Latin; Latin-ASCII")
            } else null
        } catch (_: Exception) {
            null
        }
    }

    fun configure(locale: Locale) {
        hanIsPinyin = locale.language == "zh"
    }

    fun romanize(text: String): String? {
        if (text.isEmpty()) return null
        if (text.all { it.code < 128 }) return null

        val script = try {
            Character.UnicodeScript.of(text.trimStart().codePointAt(0))
        } catch (_: Exception) {
            null
        }
        if (script == Character.UnicodeScript.HAN && !hanIsPinyin) return null

        return try {
            transliterator?.transliterate(text)?.takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        }
    }

    fun initialOf(text: String): Char? =
        text.trimStart().firstOrNull()?.uppercaseChar()?.takeIf { it in 'A'..'Z' }
}

data class AppListItem(
    val activityLabel: String,
    val activityPackage: String,
    val activityClass: String,
    val user: UserHandle,
    var customLabel: String, // TODO make immutable by refining data flow
    val shortcutId: String? = null, // Non-null for app shortcuts, null for regular apps
    var hasProfileName: Boolean = false,
) : Comparable<AppListItem> {
    val label get() = customLabel.ifEmpty { activityLabel }

    val showsCloneMark: Boolean get() = !hasProfileName && user != Process.myUserHandle()

    val displayName: String get() = if (showsCloneMark) "$label^" else label

    /** Returns true if this item represents an app shortcut */
    val isShortcut: Boolean get() = shortcutId != null

    val identity: String get() = if (shortcutId != null) "$activityPackage|shortcut:$shortcutId|$user" else "$activityPackage|$activityClass|$user"

    /** Pre-computed normalized label for search/filter — avoids repeated Unicode normalization. */
    val normalizedLabel: String by lazy { normalizeLabel(label) }

    /** Normalized original app name (only differs from normalizedLabel when an alias is set). */
    val normalizedOriginalLabel: String? by lazy {
        if (customLabel.isNotEmpty() && customLabel != activityLabel) normalizeLabel(activityLabel) else null
    }

    private val sortText: String by lazy { AppInitials.romanize(label) ?: label }

    val normalizedFirstChar: Char? by lazy { AppInitials.initialOf(normalizeLabel(sortText)) }

    /** Speed up sort and search — lazy so getCollationKey() runs once, not per compareTo() call. */
    private val collationKey by lazy { collator.getCollationKey(sortText) }

    override fun compareTo(other: AppListItem): Int =
        collationKey.compareTo(other.collationKey)
}
