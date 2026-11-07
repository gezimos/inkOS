package com.github.gezimos.inkos

import android.app.Application
import android.content.Intent
import android.os.Process
import com.github.gezimos.inkos.data.AppListItem
import com.github.gezimos.inkos.data.Constants
import com.github.gezimos.inkos.data.repository.AppsRepository
import com.github.gezimos.inkos.helper.AppFolders
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AppFoldersTest : PrefsSafeTest() {

    private val user = Process.myUserHandle()

    @Before
    fun setUp() {
        prefs.sharedPrefs.edit()
            .remove("APP_FOLDERS")
            .putStringSet("HIDDEN_APPS", emptySet())
            .putBoolean("HIDE_HOME_APPS", false)
            .commit()
    }

    private fun repo() = AppsRepository.getInstance(context.applicationContext as Application)

    private fun launchablePackages(): List<String> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return context.packageManager.queryIntentActivities(intent, 0)
            .map { it.activityInfo.packageName }
            .filterNot { it.startsWith("app.inkos") }
            .distinct()
            .sorted()
    }

    private fun appKey(pkg: String) = "$pkg|$user"

    @Test
    fun keyFormatsMatchHiddenAppsFormat() {
        val app = AppListItem("A", "com.example.a", "Main", user, "")
        val shortcut = AppListItem("S", "com.example.a", "", user, "", shortcutId = "sc1")
        assertEquals("com.example.a|$user", AppFolders.keyOf(app))
        assertEquals("com.example.a|sc1|$user", AppFolders.keyOf(shortcut))
    }

    @Test
    fun eligibilityExcludesFoldersSeparatorsAndSearchResults() {
        fun item(pkg: String) = AppListItem("x", pkg, "", user, "")
        assertTrue(AppFolders.isEligible(item("com.example.a")))
        assertTrue(AppFolders.isEligible(item(Constants.INTERNAL_SETTINGS)))
        assertFalse(AppFolders.isEligible(item(Constants.INTERNAL_APP_FOLDER_PREFIX + "abc")))
        assertFalse(AppFolders.isEligible(item(Constants.SEPARATOR_DOTS)))
        assertFalse(AppFolders.isEligible(item(Constants.INTERNAL_CONTACT_PREFIX + "1")))
        assertFalse(AppFolders.isEligible(item(Constants.INTERNAL_WEB_SEARCH)))
        assertFalse(AppFolders.isEligible(item(Constants.INTERNAL_MUSIC)))
        assertFalse(AppFolders.isEligible(item(Constants.INTERNAL_FILES)))
    }

    @Test
    fun createAndAddApp() {
        val id = AppFolders.create(context, "Work")
        AppFolders.addApp(context, id, "com.example.a|$user")
        val folder = AppFolders.get(context, id)
        assertNotNull(folder)
        assertEquals("Work", folder!!.name)
        assertEquals(listOf("com.example.a|$user"), folder.apps)
        assertEquals(id, AppFolders.folderOf(context, "com.example.a|$user")?.id)
    }

    @Test
    fun addingToAnotherFolderMovesTheApp() {
        val first = AppFolders.create(context, "One")
        val second = AppFolders.create(context, "Two")
        AppFolders.addApp(context, first, "com.example.a|$user")
        AppFolders.addApp(context, first, "com.example.b|$user")
        AppFolders.addApp(context, second, "com.example.a|$user")
        assertEquals(listOf("com.example.b|$user"), AppFolders.get(context, first)!!.apps)
        assertEquals(listOf("com.example.a|$user"), AppFolders.get(context, second)!!.apps)
    }

    @Test
    fun addingTwiceDoesNotDuplicate() {
        val id = AppFolders.create(context, "One")
        AppFolders.addApp(context, id, "com.example.a|$user")
        AppFolders.addApp(context, id, "com.example.a|$user")
        assertEquals(1, AppFolders.get(context, id)!!.apps.size)
    }

    @Test
    fun movingTheOnlyAppDeletesTheEmptyFolder() {
        val first = AppFolders.create(context, "One")
        val second = AppFolders.create(context, "Two")
        AppFolders.addApp(context, first, "com.example.a|$user")
        AppFolders.addApp(context, second, "com.example.a|$user")
        assertNull(AppFolders.get(context, first))
    }

    @Test
    fun removingLastAppDeletesFolderAndCleansUp() {
        val id = AppFolders.create(context, "One")
        val pkg = Constants.INTERNAL_APP_FOLDER_PREFIX + id
        AppFolders.addApp(context, id, "com.example.a|$user")
        prefs.setAppAlias(pkg, "Renamed")
        prefs.lockedApps = prefs.lockedApps.toMutableSet().apply { add(pkg) }
        AppFolders.removeApp(context, "com.example.a|$user")
        assertNull(AppFolders.get(context, id))
        assertEquals("", prefs.getAppAlias("app_alias_$pkg"))
        assertFalse(prefs.lockedApps.contains(pkg))
    }

    @Test
    fun setAppsReplacesMembersAndStealsFromOtherFolders() {
        val first = AppFolders.create(context, "One")
        val second = AppFolders.create(context, "Two")
        AppFolders.addApp(context, first, "com.example.a|$user")
        AppFolders.addApp(context, first, "com.example.b|$user")
        AppFolders.addApp(context, second, "com.example.c|$user")
        AppFolders.setApps(context, second, listOf("com.example.b|$user", "com.example.c|$user"))
        assertEquals(listOf("com.example.a|$user"), AppFolders.get(context, first)!!.apps)
        assertEquals(listOf("com.example.b|$user", "com.example.c|$user"), AppFolders.get(context, second)!!.apps)
    }

    @Test
    fun setAppsEmptyDeletesFolder() {
        val id = AppFolders.create(context, "One")
        AppFolders.addApp(context, id, "com.example.a|$user")
        AppFolders.setApps(context, id, emptyList())
        assertNull(AppFolders.get(context, id))
    }

    @Test
    fun removePackageDropsAppAndItsShortcutsOnly() {
        val id = AppFolders.create(context, "One")
        AppFolders.setApps(
            context, id,
            listOf("com.example.a|$user", "com.example.a|sc1|$user", "com.example.ab|$user")
        )
        AppFolders.removePackage(context, "com.example.a")
        assertEquals(listOf("com.example.ab|$user"), AppFolders.get(context, id)!!.apps)
    }

    @Test
    fun deleteRestoresMembersAndClearsHomeSlot() {
        val id = AppFolders.create(context, "One")
        val pkg = Constants.INTERNAL_APP_FOLDER_PREFIX + id
        AppFolders.addApp(context, id, "com.example.a|$user")
        prefs.setHomeAppModel(0, AppListItem("One", pkg, "", user, ""))
        AppFolders.delete(context, id)
        assertNull(AppFolders.get(context, id))
        assertNull(AppFolders.folderOf(context, "com.example.a|$user"))
        assertEquals("", prefs.getHomeAppModel(0).activityPackage)
    }

    @Test
    fun corruptJsonReadsAsNoFolders() {
        prefs.appFoldersJson = "{not json"
        assertTrue(AppFolders.all(context).isEmpty())
    }

    @Test
    fun seedRunsOnceAndOnlyWithoutFolders() {
        prefs.sharedPrefs.edit().remove("app_folders_seeded").commit()
        AppFolders.seedInkosFolderIfNeeded(context)
        val seeded = AppFolders.all(context)
        assertEquals(1, seeded.size)
        assertEquals("inkOS", seeded[0].name)
        assertTrue(seeded[0].apps.contains("${BuildConfig.APPLICATION_ID}|${Constants.INKOS_SHORTCUT_HUB}|$user"))
        AppFolders.delete(context, seeded[0].id)
        AppFolders.seedInkosFolderIfNeeded(context)
        assertTrue(AppFolders.all(context).isEmpty())

        prefs.sharedPrefs.edit().remove("app_folders_seeded").commit()
        val existing = AppFolders.create(context, "Mine")
        AppFolders.addApp(context, existing, "com.example.a|$user")
        AppFolders.seedInkosFolderIfNeeded(context)
        assertEquals(listOf("Mine"), AppFolders.all(context).map { it.name })
    }

    @Test
    fun drawerHidesMembersAndShowsFolderRow() = runBlocking {
        val (a, b) = launchablePackages().take(2).also { assertEquals(2, it.size) }
        val id = AppFolders.create(context, "Group")
        val folderPkg = Constants.INTERNAL_APP_FOLDER_PREFIX + id
        AppFolders.setApps(context, id, listOf(appKey(a), appKey(b)))
        repo().refreshAppList()
        val list = withTimeout(15_000) {
            repo().appList.first { list -> list.any { it.activityPackage == folderPkg } }
        }
        assertFalse(list.any { it.activityPackage == a && it.shortcutId == null && it.user == user })
        assertFalse(list.any { it.activityPackage == b && it.shortcutId == null && it.user == user })
        val members = repo().folderedApps.value.filter { it.user == user && it.shortcutId == null }.map { it.activityPackage }
        assertTrue(members.containsAll(listOf(a, b)))
    }

    @Test
    fun renamedFolderRowUsesAlias() = runBlocking {
        val a = launchablePackages().first()
        val id = AppFolders.create(context, "Group")
        val folderPkg = Constants.INTERNAL_APP_FOLDER_PREFIX + id
        AppFolders.addApp(context, id, appKey(a))
        prefs.setAppAlias(folderPkg, "Renamed")
        repo().refreshAppList()
        val row = withTimeout(15_000) {
            repo().appList.first { list -> list.any { it.activityPackage == folderPkg && it.label == "Renamed" } }
        }.first { it.activityPackage == folderPkg }
        assertEquals("Renamed", row.label)
    }

    @Test
    fun folderWithOnlyHiddenAppsIsNotShown() = runBlocking {
        val (a, b) = launchablePackages().take(2)
        val hiddenOnly = AppFolders.create(context, "Hidden")
        val visible = AppFolders.create(context, "Visible")
        AppFolders.addApp(context, hiddenOnly, appKey(a))
        AppFolders.addApp(context, visible, appKey(b))
        prefs.hiddenApps = mutableSetOf(appKey(a))
        repo().refreshAppList()
        val list = withTimeout(15_000) {
            repo().appList.first { list ->
                list.any { it.activityPackage == Constants.INTERNAL_APP_FOLDER_PREFIX + visible } &&
                    list.none { it.activityPackage == Constants.INTERNAL_APP_FOLDER_PREFIX + hiddenOnly } &&
                    list.none { it.activityPackage == a && it.user == user && it.shortcutId == null } &&
                    repo().folderedApps.value.none { it.activityPackage == a && it.user == user && it.shortcutId == null }
            }
        }
        assertFalse(list.any { it.activityPackage == Constants.INTERNAL_APP_FOLDER_PREFIX + hiddenOnly })
        assertFalse(list.any { it.activityPackage == a && it.user == user && it.shortcutId == null })
    }

    @Test
    fun emptyingFolderPutsAppsBackInDrawer() = runBlocking {
        val a = launchablePackages().first()
        val id = AppFolders.create(context, "Group")
        val folderPkg = Constants.INTERNAL_APP_FOLDER_PREFIX + id
        AppFolders.addApp(context, id, appKey(a))
        repo().refreshAppList()
        withTimeout(15_000) { repo().appList.first { list -> list.any { it.activityPackage == folderPkg } } }
        AppFolders.removeApp(context, appKey(a))
        repo().refreshAppList()
        val list = withTimeout(15_000) {
            repo().appList.first { list ->
                list.none { it.activityPackage == folderPkg } &&
                    list.any { it.activityPackage == a && it.user == user && it.shortcutId == null }
            }
        }
        assertTrue(list.any { it.activityPackage == a })
    }
}
