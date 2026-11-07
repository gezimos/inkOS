package com.github.gezimos.inkos

import com.github.gezimos.inkos.data.ClockModule
import com.github.gezimos.inkos.data.ClockStyles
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

    @Test
    fun comboClockBecomesDefaultWithTwoLines() {
        sp.edit().putInt("CLOCK_STYLE", 11).remove("DATE_ROW_TWO_LINES").commit()
        assertEquals(0, prefs.clockStyle)
        assertTrue(prefs.dateRowTwoLines)
        assertEquals(0, sp.getInt("CLOCK_STYLE", -1))
        assertEquals(0, prefs.clockStyle)
        assertTrue(prefs.dateRowTwoLines)
    }

    @Test
    fun otherClockStylesAreUnchanged() {
        for (style in 0..10) {
            sp.edit().putInt("CLOCK_STYLE", style).remove("DATE_ROW_TWO_LINES").commit()
            assertEquals(style, prefs.clockStyle)
            assertFalse(prefs.dateRowTwoLines)
            assertFalse(sp.contains("DATE_ROW_TWO_LINES"))
        }
    }

    @Test
    fun comboClockSurvivesUpgrade() {
        sp.edit().putInt("CLOCK_STYLE", 11).remove("DATE_ROW_TWO_LINES").commit()
        migrateFrom(101014)
        assertEquals(0, prefs.clockStyle)
        assertTrue(prefs.dateRowTwoLines)
    }

    @Test
    fun backupWithComboRestoresAsTwoLines() {
        sp.edit().putInt("CLOCK_STYLE", 4).putBoolean("DATE_ROW_TWO_LINES", false).commit()
        prefs.loadFromString("""{"CLOCK_STYLE":11}""")
        assertEquals(0, sp.getInt("CLOCK_STYLE", -1))
        assertTrue(sp.getBoolean("DATE_ROW_TWO_LINES", false))
    }

    @Test
    fun oldBackupWithoutLayoutRestoresOneLine() {
        sp.edit().putInt("CLOCK_STYLE", 0).putBoolean("DATE_ROW_TWO_LINES", true).commit()
        prefs.loadFromString("""{"CLOCK_STYLE":7}""")
        assertEquals(7, prefs.clockStyle)
        assertFalse(prefs.dateRowTwoLines)
    }

    @Test
    fun newBackupKeepsLayout() {
        prefs.loadFromString("""{"CLOCK_STYLE":1,"DATE_ROW_TWO_LINES":true}""")
        assertEquals(1, prefs.clockStyle)
        assertTrue(prefs.dateRowTwoLines)
        sp.edit().putBoolean("DATE_ROW_TWO_LINES", false).commit()
        val json = prefs.saveToString()
        prefs.loadFromString(json)
        assertFalse(prefs.dateRowTwoLines)
    }

    @Test
    fun backupWithoutClockStyleLeavesLayout() {
        sp.edit().putBoolean("DATE_ROW_TWO_LINES", true).commit()
        prefs.loadFromString("""{"QUOTE_TEXT":"x"}""")
        assertTrue(prefs.dateRowTwoLines)
    }

    @Test
    fun themeWithComboImportsAsTwoLines() {
        sp.edit().putInt("CLOCK_STYLE", 3).putBoolean("DATE_ROW_TWO_LINES", false).commit()
        prefs.loadThemeFromJson("""{"type":"inkos_theme","prefs":{"CLOCK_STYLE":11}}""")
        assertEquals(0, prefs.clockStyle)
        assertTrue(prefs.dateRowTwoLines)
        assertTrue("DATE_ROW_TWO_LINES" in prefs.themeExportKeys)
    }

    @Test
    fun clockStyleSetterRejectsCombo() {
        prefs.clockStyle = 11
        assertEquals(10, sp.getInt("CLOCK_STYLE", -1))
    }

    @Test
    fun clockStyleGroupsCoverEveryStyleOnce() {
        val all = ClockStyles.CLOCK_ONLY.toList() + ClockStyles.DATE_BUILT_IN.toList()
        assertEquals((0..10).toSet(), all.toSet())
        assertEquals(all.size, all.toSet().size)
        assertTrue(ClockStyles.hasBuiltInDate(4))
        assertFalse(ClockStyles.hasBuiltInDate(10))
        assertTrue(ClockStyles.SECOND_CLOCK.all { ClockStyles.supportsSeconds(it) })
    }

    private fun clearModule() = sp.edit().remove("CLOCK_MODULE").commit()

    @Test
    fun legacyClockConvertsToModule() {
        clearModule()
        sp.edit().putBoolean("SHOW_CLOCK", true).putInt("CLOCK_STYLE", 7).putInt("HOME_CLOCK_ALIGNMENT", 2).commit()
        assertEquals(7, prefs.clockModule)
        assertEquals(2, prefs.homeClockAlignment)
        assertEquals(7, sp.getInt("CLOCK_MODULE", -9))
    }

    @Test
    fun legacyDateOnlyBecomesNoClockWithDateAlignment() {
        clearModule()
        sp.edit().putBoolean("SHOW_CLOCK", false).putInt("HOME_CLOCK_ALIGNMENT", 0).putInt("HOME_DATE_ALIGNMENT", 2).putBoolean("SHOW_DATE_ROW", true).commit()
        assertEquals(ClockModule.NONE, prefs.clockModule)
        assertEquals(2, prefs.homeClockAlignment)
        assertTrue(prefs.showDateRow)
    }

    @Test
    fun legacyComboBecomesDefaultWithTwoLines() {
        clearModule()
        sp.edit().putBoolean("SHOW_CLOCK", true).putInt("CLOCK_STYLE", 11).remove("DATE_ROW_TWO_LINES").commit()
        assertEquals(0, prefs.clockModule)
        assertTrue(prefs.dateRowTwoLines)
    }

    @Test
    fun legacyConversionKeepsDateSettings() {
        clearModule()
        sp.edit().putBoolean("SHOW_CLOCK", true).putInt("CLOCK_STYLE", 2)
            .putBoolean("SHOW_DATE", true).putBoolean("SHOW_DATE_BATTERY_COMBO", false).putInt("DATE_FORMAT_STYLE", 3)
            .putBoolean("DATE_ROW_TWO_LINES", true).commit()
        assertEquals(2, prefs.clockModule)
        assertTrue(prefs.showDate)
        assertFalse(prefs.showDateBatteryCombo)
        assertEquals(3, prefs.dateFormatStyle)
        assertTrue(prefs.dateRowTwoLines)
    }

    @Test
    fun customValueFromDevBuildsConverts() {
        sp.edit().putInt("CLOCK_MODULE", -1).putBoolean("SHOW_CLOCK", true).putInt("CLOCK_STYLE", 4).commit()
        assertEquals(4, prefs.clockModule)
    }

    @Test
    fun freshInstallStartsOnDefault() {
        sp.edit().remove("CLOCK_MODULE").remove("SHOW_CLOCK").remove("CLOCK_STYLE").commit()
        assertEquals(0, prefs.clockModule)
    }

    @Test
    fun migrationKeepsChosenModule() {
        prefs.clockModule = 8
        migrateFrom(101014)
        assertEquals(8, prefs.clockModule)
    }

    @Test
    fun oldBackupConvertsFromItsClockSettings() {
        prefs.clockModule = 4
        prefs.loadFromString("""{"SHOW_CLOCK":true,"CLOCK_STYLE":8}""")
        assertEquals(8, prefs.clockModule)
        prefs.loadFromString("""{"SHOW_CLOCK":false,"HOME_DATE_ALIGNMENT":1}""")
        assertEquals(ClockModule.NONE, prefs.clockModule)
        assertEquals(1, prefs.homeClockAlignment)
    }

    @Test
    fun newBackupKeepsModule() {
        prefs.clockModule = 2
        val json = prefs.saveToString()
        prefs.clockModule = ClockModule.NONE
        prefs.loadFromString(json)
        assertEquals(2, prefs.clockModule)
    }

    @Test
    fun oldThemeWithClockSettingsConverts() {
        prefs.clockModule = 0
        prefs.loadThemeFromJson("""{"type":"inkos_theme","prefs":{"SHOW_CLOCK":true,"CLOCK_STYLE":1}}""")
        assertEquals(1, prefs.clockModule)
    }

    @Test
    fun themeWithoutClockSettingsKeepsModule() {
        prefs.clockModule = 2
        prefs.loadThemeFromJson("""{"type":"inkos_theme","prefs":{"TEXT_SHADOW_ENABLED":true}}""")
        assertEquals(2, prefs.clockModule)
    }

    @Test
    fun themeWithModuleImportsIt() {
        prefs.clockModule = ClockModule.NONE
        prefs.loadThemeFromJson("""{"type":"inkos_theme","prefs":{"CLOCK_STYLE":1,"CLOCK_MODULE":5}}""")
        assertEquals(5, prefs.clockModule)
        assertTrue("CLOCK_MODULE" in prefs.themeExportKeys)
    }

    @Test
    fun moduleSetterRejectsUnknownValues() {
        prefs.clockModule = 11
        assertEquals(0, prefs.clockModule)
        prefs.clockModule = ClockModule.NONE
        assertEquals(ClockModule.NONE, prefs.clockModule)
    }

    @Test
    fun oldDateRowPaddingIsNotImported() {
        sp.edit().remove("DATE_ROW_PADDING").commit()
        prefs.loadFromString("""{"DATE_ROW_PADDING":40}""")
        assertFalse(sp.contains("DATE_ROW_PADDING"))
    }

    @Test
    fun autoMediaWidgetOnForNewInstalls() {
        sp.edit().remove("SHOW_AUDIO_WIDGET").remove("FIRST_OPEN").commit()
        migrateFrom(-1)
        assertTrue(prefs.showAudioWidgetEnabled)
    }

    @Test
    fun autoMediaWidgetStaysOffOnUpgrade() {
        sp.edit().remove("SHOW_AUDIO_WIDGET").putBoolean("FIRST_OPEN", false).commit()
        migrateFrom(101014)
        assertFalse(prefs.showAudioWidgetEnabled)
        prefs.showAudioWidgetEnabled = true
        migrateFrom(101014)
        assertTrue(prefs.showAudioWidgetEnabled)
    }

    @Test
    fun oldBackupKeepsAutoMediaWidgetOff() {
        prefs.showAudioWidgetEnabled = true
        prefs.loadFromString("""{"QUOTE_TEXT":"x"}""")
        assertFalse(prefs.showAudioWidgetEnabled)
        prefs.loadFromString("""{"SHOW_AUDIO_WIDGET":true}""")
        assertTrue(prefs.showAudioWidgetEnabled)
    }
}
