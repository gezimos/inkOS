package com.github.gezimos.inkos.helper.icon

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import com.github.gezimos.inkos.data.Prefs

object IconOverrides {

    data class Override(val packPackage: String, val drawableName: String) {
        fun encode() = "$packPackage/$drawableName"
    }

    @Volatile
    private var overrides: Map<String, Override> = emptyMap()

    var version by mutableIntStateOf(0)
        private set

    fun load(context: Context) {
        overrides = Prefs(context).getIconOverrides().mapNotNull { (pkg, value) ->
            val pack = value.substringBefore('/', "")
            val name = value.substringAfter('/', "")
            if (pack.isBlank() || name.isBlank()) null else pkg to Override(pack, name)
        }.toMap()
    }

    private fun keyOf(packageName: String, shortcutId: String?): String =
        if (shortcutId == null) packageName else "$packageName|$shortcutId"

    fun get(packageName: String, shortcutId: String? = null): Override? = overrides[keyOf(packageName, shortcutId)]

    fun set(context: Context, packageName: String, override: Override?, shortcutId: String? = null) {
        val key = keyOf(packageName, shortcutId)
        Prefs(context).setIconOverride(key, override?.encode())
        overrides = if (override == null) overrides - key else overrides + (key to override)
        IconUtility.evictPackage(context, packageName)
        version++
    }
}
