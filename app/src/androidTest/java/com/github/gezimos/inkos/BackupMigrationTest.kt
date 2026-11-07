package com.github.gezimos.inkos

import com.github.gezimos.inkos.data.Migration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupMigrationTest : PrefsSafeTest() {

    private val sp get() = prefs.sharedPrefs

    @Test
    fun backupSkipsDeprecatedKeysAndKeepsTypes() {
        sp.edit().remove("SHOW_BATTERY").commit()
        prefs.loadFromString("""{"SHOW_BATTERY":true,"BRIGHTNESS_LEVEL":77,"SHORT_SWIPE_THRESHOLD_RATIO":1,"QUOTE_TEXT":"hi"}""")
        assertFalse(sp.contains("SHOW_BATTERY"))
        assertEquals(77, sp.all["BRIGHTNESS_LEVEL"])
        assertEquals(1f, sp.getFloat("SHORT_SWIPE_THRESHOLD_RATIO", 0f))
        assertEquals("hi", sp.getString("QUOTE_TEXT", null))
    }

    @Test
    fun backupDropsHiddenAppsThatAreNotInstalled() {
        val own = context.packageName
        prefs.loadFromString("""{"HIDDEN_APPS":["com.not.installed.x|UserHandle{0}","com.inkos.internal.x|0","$own|0"]}""")
        assertEquals(setOf("com.inkos.internal.x|0", "$own|0"), sp.getStringSet("HIDDEN_APPS", emptySet()))
    }

    @Test
    fun backupRoundTrip() {
        sp.edit().putInt("BRIGHTNESS_LEVEL", 42).putBoolean("SHOW_WEATHER", true).putString("QUOTE_TEXT", "q").commit()
        val json = prefs.saveToString()
        assertFalse(json.contains("EVENTS_CALENDAR_IDS"))
        sp.edit().putInt("BRIGHTNESS_LEVEL", 1).putBoolean("SHOW_WEATHER", false).putString("QUOTE_TEXT", "x").commit()
        prefs.loadFromString(json)
        assertEquals(42, sp.getInt("BRIGHTNESS_LEVEL", 0))
        assertTrue(sp.getBoolean("SHOW_WEATHER", false))
        assertEquals("q", sp.getString("QUOTE_TEXT", null))
    }

    @Test
    fun themeImportOnlyTakesThemeKeys() {
        sp.edit().putInt("BRIGHTNESS_LEVEL", 5).putBoolean("TEXT_SHADOW_ENABLED", false).commit()
        prefs.loadThemeFromJson("""{"type":"inkos_theme","prefs":{"BRIGHTNESS_LEVEL":10,"TEXT_SHADOW_ENABLED":true}}""")
        assertEquals(5, sp.getInt("BRIGHTNESS_LEVEL", 0))
        assertTrue(sp.getBoolean("TEXT_SHADOW_ENABLED", false))
    }

    @Test
    fun themeExportCoversNewSettings() {
        val keys = prefs.themeExportKeys
        listOf("PAGE_OPACITY_Drawer", "PAGE_OPACITY_Hub", "UNIVERSAL_OPACITY_ENABLED", "TEXT_SHADOW_ENABLED", "SHOW_WEATHER")
            .forEach { assertTrue(it, it in keys) }
        assertFalse("HIDDEN_APPS" in keys)
    }

    private fun migrateFrom(version: Int) {
        prefs.appVersion = version
        Migration(context).migratePreferencesOnVersionUpdate(prefs)
    }

    @Test
    fun migrationConvertsLegacySettings() {
        sp.edit()
            .putBoolean("use_vibration_for_paging", true)
            .putBoolean("eink_helper_enabled", true).remove("eink_helper_mode")
            .remove("BOTTOM_WIDGET_TYPE").putBoolean("SHOW_ANDROID_WIDGET", true)
            .remove("migration_letters_rename_done").putString("DOUBLE_TAP_ACTION", "OpenNotificationsScreen")
            .putInt("BRIGHTNESS_LEVEL", 20)
            .commit()
        migrateFrom(101014)
        assertFalse(sp.contains("use_vibration_for_paging"))
        assertTrue(prefs.hapticFeedback)
        assertEquals(3, sp.getInt("eink_helper_mode", -1))
        assertEquals("android_widget", sp.getString("BOTTOM_WIDGET_TYPE", null))
        assertEquals("OpenLettersScreen", sp.getString("DOUBLE_TAP_ACTION", null))
        assertFalse(sp.contains("BRIGHTNESS_LEVEL"))
        assertEquals(BuildConfig.VERSION_CODE, prefs.appVersion)
        assertTrue(sp.getBoolean("DEFAULT_FAVORITES_SET", false))
    }

    @Test
    fun migrationKeepsCustomBrightness() {
        sp.edit().putInt("BRIGHTNESS_LEVEL", 21).commit()
        migrateFrom(101014)
        assertEquals(21, sp.getInt("BRIGHTNESS_LEVEL", 0))
    }

    @Test
    fun migrationMovesOldHubShortcut() {
        sp.edit()
            .putString("APP_PACKAGE_0", "com.inkos.internal.hub")
            .putString("APP_NAME_0", "Hub")
            .commit()
        migrateFrom(101004)
        assertEquals("app.inkos", sp.getString("APP_PACKAGE_0", null))
        assertEquals("inkos_hub", sp.getString("APP_SHORTCUT_ID_0", null))
    }

    @Test
    fun migrationRunsKeypadDefaultsOnUpgrade() {
        sp.edit().remove("DEFAULT_KEYS_MIGRATED_2").remove("KEY_ACTION_9").remove("KEY_ACTION_1").remove("KEY_ACTION_0").commit()
        migrateFrom(101014)
        assertEquals("OpenQuickMenu", sp.getString("KEY_ACTION_9", null))
        assertEquals("Search", sp.getString("KEY_ACTION_1", null))
    }
}
