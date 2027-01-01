package com.github.gezimos.inkos.helper.apps

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager

object RecentsEntry {
    const val CLASS_NAME = "com.github.gezimos.inkos.RecentsEntry"

    private fun component(context: Context) = ComponentName(context.packageName, CLASS_NAME)

    fun isLaunch(intent: Intent?): Boolean = intent?.component?.className == CLASS_NAME

    fun isEnabled(context: Context): Boolean =
        context.packageManager.getComponentEnabledSetting(component(context)) ==
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED

    fun setEnabled(context: Context, enabled: Boolean) {
        context.packageManager.setComponentEnabledSetting(
            component(context),
            if (enabled) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            else PackageManager.COMPONENT_ENABLED_STATE_DEFAULT,
            PackageManager.DONT_KILL_APP
        )
    }
}
