package com.github.gezimos.inkos

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle

class PageShortcutActivity : Activity() {
    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val info = packageManager.getActivityInfo(componentName, PackageManager.GET_META_DATA)
        val action = info.metaData?.getString("page_action")
        if (action != null && intent.action == Intent.ACTION_CREATE_SHORTCUT) {
            val target = Intent(action)
                .setClass(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            setResult(
                RESULT_OK,
                Intent()
                    .putExtra(Intent.EXTRA_SHORTCUT_INTENT, target)
                    .putExtra(Intent.EXTRA_SHORTCUT_NAME, getString(info.labelRes))
                    .putExtra(
                        Intent.EXTRA_SHORTCUT_ICON_RESOURCE,
                        Intent.ShortcutIconResource.fromContext(this, R.mipmap.ic_launcher)
                    )
            )
        }
        finish()
    }
}
