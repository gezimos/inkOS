package com.github.gezimos.inkos

import android.app.Notification
import android.os.Process
import android.service.notification.StatusBarNotification
import com.github.gezimos.inkos.data.AppListItem
import com.github.gezimos.inkos.services.DirectBadgeHelper
import com.github.gezimos.inkos.services.NotificationManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SetupNotificationsTest : PrefsSafeTest() {

    private val user = Process.myUserHandle()

    private fun homePackages() = (0 until prefs.homeAppsNum).map { prefs.getHomeAppModel(it).activityPackage }

    private fun clearHome() {
        for (i in 0 until prefs.homeAppsNum) prefs.setHomeAppModel(i, AppListItem("", "", "", user, ""))
    }

    @Test
    fun suppressedFavoritesAreNotFilled() {
        clearHome()
        prefs.suppressInitialFavorites()
        prefs.populateInitialFavorites()
        assertTrue(homePackages().all { it.isBlank() })
    }

    @Test
    fun existingFavoritesAreKept() {
        prefs.sharedPrefs.edit().remove("DEFAULT_FAVORITES_SET").commit()
        clearHome()
        prefs.setHomeAppModel(0, AppListItem("Foo", "com.foo", "com.foo.Main", user, ""))
        prefs.populateInitialFavorites()
        assertEquals("com.foo", homePackages()[0])
        assertTrue(homePackages().drop(1).all { it.isBlank() })
        assertTrue(prefs.sharedPrefs.getBoolean("DEFAULT_FAVORITES_SET", false))
    }

    @Test
    fun freshInstallFillsDistinctFavoritesOnce() {
        prefs.sharedPrefs.edit().remove("DEFAULT_FAVORITES_SET").commit()
        clearHome()
        prefs.populateInitialFavorites()
        val filled = homePackages().takeWhile { it.isNotBlank() }
        assertTrue(homePackages().drop(filled.size).all { it.isBlank() })
        assertEquals(filled.size, filled.toSet().size)
        assertFalse(filled.contains("android"))
        assertTrue(filled.size <= prefs.homeAppsNum)
        val first = homePackages()
        prefs.populateInitialFavorites()
        assertEquals(first, homePackages())
    }

    @Suppress("DEPRECATION")
    private fun sbn(pkg: String, id: Int, postTime: Long, summary: Boolean): StatusBarNotification {
        val notification = Notification().apply {
            if (summary) flags = flags or Notification.FLAG_GROUP_SUMMARY
            extras.putString(Notification.EXTRA_TITLE, "t$id")
        }
        return StatusBarNotification(pkg, pkg, id, null, 0, 0, 0, notification, user, postTime)
    }

    @Test
    fun summaryDetection() {
        val manager = NotificationManager.getInstance(context)
        assertTrue(manager.isNotificationSummary(sbn("test.a", 1, 1_000L, true)))
        assertFalse(manager.isNotificationSummary(sbn("test.a", 2, 2_000L, false)))
    }

    @Test
    fun remainingNotificationInfo() {
        val manager = NotificationManager.getInstance(context)
        val pkg = "test.remaining.${System.nanoTime()}"
        assertNull(manager.buildNotificationInfoForRemaining(pkg, prefs, arrayOf(sbn("other.pkg", 1, 1L, false))))
        val info = manager.buildNotificationInfoForRemaining(
            pkg, prefs,
            arrayOf(sbn(pkg, 1, 10L, false), sbn(pkg, 2, 20L, false), sbn(pkg, 3, 30L, true))
        )
        assertEquals(3, info?.count)
    }

    @Test
    fun badgeStateRespectsAllowList() {
        val manager = NotificationManager.getInstance(context)
        val a = "test.badge.a.${System.nanoTime()}"
        val b = "test.badge.b.${System.nanoTime()}"
        val original = prefs.allowedBadgeNotificationApps
        prefs.allowedBadgeNotificationApps = mutableSetOf(a)
        try {
            val info = NotificationManager.NotificationInfo(1, "t", "x", null, 1L)
            manager.updateBadgeNotification(a, info)
            manager.updateBadgeNotification(b, info)
            val state = manager.notificationInfoState.value
            assertTrue(state.containsKey(a))
            assertFalse(state.containsKey(b))
            manager.updateBadgeNotification(a, null)
            assertFalse(manager.notificationInfoState.value.containsKey(a))
        } finally {
            manager.updateBadgeNotification(a, null)
            manager.updateBadgeNotification(b, null)
            prefs.allowedBadgeNotificationApps = original
            manager.refreshBadgeNotificationState()
        }
    }

    @Test
    fun directBadgePackages() {
        assertEquals(setOf("com.mudita.dial", "com.mudita.messages"), DirectBadgeHelper.DIRECT_PACKAGES.toSet())
    }
}
