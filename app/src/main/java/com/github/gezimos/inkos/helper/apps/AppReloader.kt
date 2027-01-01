package com.github.gezimos.inkos.helper.apps

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.github.gezimos.inkos.MainActivity
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object AppReloader {
    @OptIn(DelicateCoroutinesApi::class)
    fun restartApp(context: Context) {
        val componentName = ComponentName(context, MainActivity::class.java)
        val mainIntent = Intent.makeRestartActivityTask(componentName)

        GlobalScope.launch(Dispatchers.Main) {
            delay(500) // Suspend function, avoids `Handler`
            context.startActivity(mainIntent)
            Runtime.getRuntime().exit(0)
        }
    }
}

