package com.github.gezimos.inkos.data

import android.graphics.Typeface
import android.os.UserHandle
data class HomeAppUiState(
    val id: Int,
    val label: String,
    val font: Typeface?,
    val activityPackage: String,
    val activityClass: String = "",
    val user: UserHandle? = null,
    val shortcutId: String? = null,
    val showsCloneMark: Boolean = false
)

