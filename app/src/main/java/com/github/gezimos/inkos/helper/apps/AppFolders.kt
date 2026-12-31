package com.github.gezimos.inkos.helper.apps

import com.github.gezimos.inkos.helper.icon.IconOverrides
import com.github.gezimos.inkos.helper.icon.IconUtility

import android.content.Context
import android.os.Process
import com.github.gezimos.inkos.BuildConfig
import com.github.gezimos.inkos.data.AppListItem
import com.github.gezimos.inkos.data.Constants
import com.github.gezimos.inkos.data.Prefs
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object AppFolders {

    data class AppFolder(val id: String, val name: String, val apps: List<String>) {
        val packageName: String get() = Constants.INTERNAL_APP_FOLDER_PREFIX + id
    }

    private const val SEEDED_KEY = "app_folders_seeded"
    private const val WIDGETS_ADDED_KEY = "app_folders_widgets_added"
    private const val INKOS_APP_ADDED_KEY = "app_folders_inkos_app_added"

    private val gson = Gson()
    private val listType = object : TypeToken<List<AppFolder>>() {}.type

    @Volatile
    private var cachedJson: String? = null

    @Volatile
    private var cached: List<AppFolder> = emptyList()

    fun keyOf(app: AppListItem): String =
        if (app.shortcutId != null) "${app.activityPackage}|${app.shortcutId}|${app.user}"
        else "${app.activityPackage}|${app.user}"

    fun idOf(packageName: String): String? =
        if (Constants.isAppFolder(packageName)) packageName.removePrefix(Constants.INTERNAL_APP_FOLDER_PREFIX) else null

    fun isEligible(app: AppListItem): Boolean {
        val pkg = app.activityPackage
        return pkg.isNotBlank() &&
            !Constants.isAppFolder(pkg) &&
            !Constants.isSeparator(pkg) &&
            !pkg.startsWith(Constants.INTERNAL_CONTACT_PREFIX) &&
            pkg != Constants.INTERNAL_WEB_SEARCH &&
            pkg != Constants.INTERNAL_MUSIC &&
            pkg != Constants.INTERNAL_FILES
    }

    fun all(context: Context): List<AppFolder> {
        val json = Prefs(context).appFoldersJson
        if (json == cachedJson) return cached
        val parsed = try {
            if (json.isBlank()) emptyList() else gson.fromJson<List<AppFolder>>(json, listType).orEmpty()
        } catch (_: Exception) {
            emptyList()
        }
        cachedJson = json
        cached = parsed
        return parsed
    }

    fun get(context: Context, id: String): AppFolder? = all(context).firstOrNull { it.id == id }

    fun seedInkosFolderIfNeeded(context: Context) {
        val prefs = Prefs(context)
        if (prefs.isTooltipShown(SEEDED_KEY)) return
        prefs.markTooltipShown(SEEDED_KEY)
        if (all(context).isNotEmpty()) return
        val user = Process.myUserHandle()
        val keys = listOf(
            Constants.INKOS_SHORTCUT_HUB,
            Constants.INKOS_SHORTCUT_NOTIFICATIONS,
            Constants.INKOS_SHORTCUT_SIMPLE_TRAY,
            Constants.INKOS_SHORTCUT_RECENTS,
            Constants.INKOS_SHORTCUT_WIDGETS,
            Constants.INKOS_SHORTCUT_SETTINGS,
            Constants.INKOS_SHORTCUT_APP_DRAWER
        ).map { "${BuildConfig.APPLICATION_ID}|$it|$user" } + "${BuildConfig.APPLICATION_ID}|$user"
        val id = create(context, "inkOS")
        setApps(context, id, keys)
    }

    fun addWidgetsToInkosFolderIfNeeded(context: Context) {
        val prefs = Prefs(context)
        if (prefs.isTooltipShown(WIDGETS_ADDED_KEY)) return
        prefs.markTooltipShown(WIDGETS_ADDED_KEY)
        val user = Process.myUserHandle()
        val widgetsKey = "${BuildConfig.APPLICATION_ID}|${Constants.INKOS_SHORTCUT_WIDGETS}|$user"
        if (folderOf(context, widgetsKey) != null) return
        val recentsKey = "${BuildConfig.APPLICATION_ID}|${Constants.INKOS_SHORTCUT_RECENTS}|$user"
        val folder = folderOf(context, recentsKey) ?: return
        addApp(context, folder.id, widgetsKey)
    }

    fun addInkosAppToInkosFolderIfNeeded(context: Context) {
        val prefs = Prefs(context)
        if (prefs.isTooltipShown(INKOS_APP_ADDED_KEY)) return
        prefs.markTooltipShown(INKOS_APP_ADDED_KEY)
        val user = Process.myUserHandle()
        val appKey = "${BuildConfig.APPLICATION_ID}|$user"
        if (folderOf(context, appKey) != null) return
        val settingsKey = "${BuildConfig.APPLICATION_ID}|${Constants.INKOS_SHORTCUT_SETTINGS}|$user"
        val recentsKey = "${BuildConfig.APPLICATION_ID}|${Constants.INKOS_SHORTCUT_RECENTS}|$user"
        val folder = folderOf(context, settingsKey) ?: folderOf(context, recentsKey) ?: return
        addApp(context, folder.id, appKey)
    }

    fun folderOf(context: Context, key: String): AppFolder? = all(context).firstOrNull { key in it.apps }

    fun create(context: Context, name: String): String {
        val existing = all(context)
        var id: String
        do {
            id = java.util.UUID.randomUUID().toString().take(8)
        } while (existing.any { it.id == id })
        save(context, existing + AppFolder(id, name.trim(), emptyList()))
        return id
    }

    fun addApp(context: Context, id: String, key: String) {
        val updated = all(context).map { folder ->
            when {
                folder.id == id -> if (key in folder.apps) folder else folder.copy(apps = folder.apps + key)
                key in folder.apps -> folder.copy(apps = folder.apps - key)
                else -> folder
            }
        }
        saveDroppingEmpty(context, updated)
    }

    fun removeApp(context: Context, key: String) {
        val folders = all(context)
        if (folders.none { key in it.apps }) return
        saveDroppingEmpty(context, folders.map { it.copy(apps = it.apps - key) })
    }

    fun setApps(context: Context, id: String, keys: List<String>) {
        if (keys.isEmpty()) {
            delete(context, id)
            return
        }
        val keySet = keys.toSet()
        val updated = all(context).map { folder ->
            if (folder.id == id) folder.copy(apps = keys.distinct())
            else folder.copy(apps = folder.apps.filterNot { it in keySet })
        }
        saveDroppingEmpty(context, updated)
    }

    fun removePackage(context: Context, packageName: String) {
        val prefix = "$packageName|"
        val folders = all(context)
        if (folders.none { folder -> folder.apps.any { it.startsWith(prefix) } }) return
        saveDroppingEmpty(context, folders.map { folder -> folder.copy(apps = folder.apps.filterNot { it.startsWith(prefix) }) })
    }

    fun delete(context: Context, id: String) {
        val folders = all(context)
        val folder = folders.firstOrNull { it.id == id } ?: return
        cleanup(context, folder)
        save(context, folders - folder)
    }

    private fun saveDroppingEmpty(context: Context, folders: List<AppFolder>) {
        val before = all(context).associateBy { it.id }
        val (emptied, kept) = folders.partition { it.apps.isEmpty() && before[it.id]?.apps?.isNotEmpty() == true }
        emptied.forEach { cleanup(context, it) }
        save(context, kept)
    }

    private fun save(context: Context, folders: List<AppFolder>) {
        val json = gson.toJson(folders)
        Prefs(context).appFoldersJson = json
        cachedJson = json
        cached = folders
    }

    private fun cleanup(context: Context, folder: AppFolder) {
        val prefs = Prefs(context)
        val pkg = folder.packageName
        for (i in 0 until prefs.homeAppsNum) {
            if (prefs.getHomeAppModel(i).activityPackage == pkg) {
                prefs.setHomeAppModel(i, AppListItem("", "", "", Process.myUserHandle(), ""))
            }
        }
        prefs.removeAppAlias(pkg)
        if (IconOverrides.get(pkg) != null) IconOverrides.set(context, pkg, null)
        prefs.lockedApps = prefs.lockedApps.toMutableSet().apply { remove(pkg) }
        IconUtility.evictPackage(context, pkg)
    }
}
