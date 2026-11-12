package com.github.gezimos.inkos.helper.apps

import android.content.Context
import android.content.pm.LauncherApps
import android.os.Build
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import com.github.gezimos.common.showLongToast
import com.github.gezimos.inkos.R
import com.github.gezimos.inkos.helper.system.isinkosDefault
import com.github.gezimos.inkos.helper.system.setDefaultHomeScreen

class ProfileManager(private val context: Context) {


    fun isPrivateSpaceSupported(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM
    }

    fun getPrivateSpaceUser(): UserHandle? {
        if (!isPrivateSpaceSupported()) return null
        val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
        return launcherApps.profiles.firstOrNull { u ->
            launcherApps.getLauncherUserInfo(u)?.userType == UserManager.USER_TYPE_PROFILE_PRIVATE
        }
    }

    fun isPrivateSpaceSetUp(
        showToast: Boolean = false,
        launchSettings: Boolean = false
    ): Boolean {
        if (!isPrivateSpaceSupported()) {
            if (showToast) {
                context.showLongToast(context.getString(R.string.alert_requires_android_v))
            }
            return false
        }
        val privateSpaceUser = getPrivateSpaceUser()
        if (privateSpaceUser != null) {
            return true
        }
        if (!isinkosDefault(context)) {
            if (showToast) {
                context.showLongToast(context.getString(R.string.toast_private_space_default_home_screen))
            }
            if (launchSettings) {
                setDefaultHomeScreen(context)
            }
        } else {
            if (showToast) {
                context.showLongToast(context.getString(R.string.toast_private_space_not_available))
            }
        }
        return false
    }

    fun isPrivateSpaceLocked(): Boolean {
        if (!isPrivateSpaceSupported()) return false
        val userManager = context.getSystemService(Context.USER_SERVICE) as UserManager
        val privateSpaceUser = getPrivateSpaceUser() ?: return false
        return userManager.isQuietModeEnabled(privateSpaceUser)
    }

    private fun lockPrivateSpace(lock: Boolean): Boolean {
        if (!isPrivateSpaceSupported()) return false
        val userManager = context.getSystemService(Context.USER_SERVICE) as UserManager
        val privateSpaceUser = getPrivateSpaceUser() ?: return false
        return try {
            userManager.requestQuietModeEnabled(lock, privateSpaceUser)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun togglePrivateSpaceLock(showToast: Boolean, launchSettings: Boolean) {
        if (!isPrivateSpaceSetUp(showToast, launchSettings)) return
        if (!isinkosDefault(context)) {
            context.showLongToast(context.getString(R.string.toast_private_space_default_home_screen))
            return
        }

        val wasLocked = isPrivateSpaceLocked()
        if (!lockPrivateSpace(!wasLocked)) {
            context.showLongToast(context.getString(R.string.toast_private_space_default_home_screen))
            return
        }

        if (showToast) {
            val msgRes = if (wasLocked) R.string.toast_private_space_unlocked
                         else R.string.toast_private_space_locked
            context.showLongToast(context.getString(msgRes))
        }
    }


    fun isWorkProfileSupported(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
    }

    private fun workProfileCandidates(): List<UserHandle> {
        if (!isWorkProfileSupported()) return emptyList()
        val userManager = context.getSystemService(Context.USER_SERVICE) as UserManager
        val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
        return userManager.userProfiles.filter { u ->
            if (u == Process.myUserHandle()) return@filter false
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
                launcherApps.getLauncherUserInfo(u)?.userType == UserManager.USER_TYPE_PROFILE_MANAGED
            } else {
                true
            }
        }
    }

    private fun getWorkProfileUser(): UserHandle? {
        val candidates = workProfileCandidates()
        return confirmedWorkUser?.takeIf { it in candidates } ?: candidates.firstOrNull()
    }

    fun hasWorkProfile(): Boolean {
        return getWorkProfileUser() != null
    }

    fun isWorkProfilePaused(): Boolean {
        val userManager = context.getSystemService(Context.USER_SERVICE) as UserManager
        val workUser = getWorkProfileUser() ?: return false
        return try {
            userManager.isQuietModeEnabled(workUser)
        } catch (_: Exception) {
            false
        }
    }

    fun toggleWorkProfile(showToast: Boolean) {
        val candidates = workProfileCandidates().sortedByDescending { it == confirmedWorkUser }
        if (candidates.isEmpty()) {
            if (showToast) {
                context.showLongToast(context.getString(R.string.toast_work_profile_not_available))
            }
            return
        }
        if (!isinkosDefault(context)) {
            if (showToast) {
                context.showLongToast(context.getString(R.string.toast_work_profile_default_home_screen))
            }
            return
        }

        val userManager = context.getSystemService(Context.USER_SERVICE) as UserManager
        for (user in candidates) {
            val wasPaused = try {
                userManager.isQuietModeEnabled(user)
            } catch (_: Exception) {
                continue
            }
            try {
                userManager.requestQuietModeEnabled(!wasPaused, user)
            } catch (_: SecurityException) {
                if (showToast) {
                    context.showLongToast(context.getString(R.string.toast_work_profile_default_home_screen))
                }
                return
            } catch (_: IllegalArgumentException) {
                continue
            }
            confirmedWorkUser = user
            if (showToast) {
                val msgRes = if (wasPaused) R.string.toast_work_profile_resumed
                             else R.string.toast_work_profile_paused
                context.showLongToast(context.getString(msgRes))
            }
            return
        }
        if (showToast) {
            context.showLongToast(context.getString(R.string.toast_work_profile_not_available))
        }
    }

    companion object {
        @Volatile
        private var confirmedWorkUser: UserHandle? = null
    }
}
