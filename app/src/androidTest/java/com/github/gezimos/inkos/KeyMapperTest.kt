package com.github.gezimos.inkos

import android.os.Process
import com.github.gezimos.inkos.data.AppListItem
import com.github.gezimos.inkos.data.Constants
import com.github.gezimos.inkos.data.Constants.Action
import com.github.gezimos.inkos.data.Constants.KeySlot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KeyMapperTest : PrefsSafeTest() {

    private val user = Process.myUserHandle()

    private fun clear(vararg keys: String) {
        val editor = prefs.sharedPrefs.edit()
        keys.forEach { editor.remove(it) }
        editor.commit()
    }

    @Test
    fun keyActionRoundTripAndFallbacks() {
        prefs.setKeyAction("5", Action.OpenHub)
        assertEquals(Action.OpenHub, prefs.getKeyAction("5"))
        assertEquals("OpenHub", prefs.sharedPrefs.getString("KEY_ACTION_5", null))
        prefs.sharedPrefs.edit().putString("KEY_ACTION_5", "Bogus").commit()
        assertEquals(Action.Disabled, prefs.getKeyAction("5"))
        clear("KEY_ACTION_4")
        assertEquals(Action.Disabled, prefs.getKeyAction("4"))
    }

    @Test
    fun keyAppRoundTrip() {
        prefs.setKeyApp(KeySlot.STAR, AppListItem("Foo", "com.foo", "com.foo.Main", user, ""))
        assertEquals("com.foo", prefs.getKeyApp(KeySlot.STAR).activityPackage)
    }

    @Test
    fun keySlotsAreConsistent() {
        assertEquals("*", KeySlot.label(KeySlot.STAR))
        assertEquals("#", KeySlot.label(KeySlot.POUND))
        assertEquals("5", KeySlot.label("5"))
        assertEquals(16, KeySlot.ALL.size)
        assertEquals(16, KeySlot.ALL.toSet().size)
        assertEquals(KeySlot.NUMBER_KEYS.toSet(), KeySlot.KEYPAD_ROWS.flatten().toSet())
        assertEquals(listOf(KeySlot.STAR, "0", KeySlot.POUND), KeySlot.KEYPAD_ROWS[3])
    }

    @Test
    fun actionPickerTabsCoverEveryActionOnce() {
        val inkos = Action.INKOS_ACTIONS.toSet()
        val system = Action.SYSTEM_ACTIONS.toSet()
        assertTrue((inkos intersect system).isEmpty())
        assertEquals(Action.entries.toSet(), inkos + system + Action.OpenApp)
        Action.entries.forEach { assertTrue(it.getString(context).isNotBlank()) }
    }

    @Test
    fun gestureSplitMigrationOnlyForExistingSwipeSettings() {
        clear("GESTURE_SPLIT_MIGRATED", "SWIPE_UP_ACTION", "SWIPE_DOWN_ACTION", "SWIPE_LEFT_ACTION", "SWIPE_RIGHT_ACTION",
            "SHORT_SWIPE_UP_ACTION", "SHORT_SWIPE_DOWN_ACTION", "GESTURE_SPLIT_NOTICE")
        prefs.migrateGestureSplitIfNeeded()
        assertTrue(prefs.gestureSplitMigrated)
        assertFalse(prefs.sharedPrefs.contains("SHORT_SWIPE_UP_ACTION"))
        assertFalse(prefs.gestureSplitNoticePending)

        clear("GESTURE_SPLIT_MIGRATED")
        prefs.sharedPrefs.edit().putString("SWIPE_LEFT_ACTION", "OpenHub").commit()
        prefs.migrateGestureSplitIfNeeded()
        assertEquals(Action.NextPage, prefs.shortSwipeUpAction)
        assertEquals(Action.PreviousPage, prefs.shortSwipeDownAction)
        assertTrue(prefs.gestureSplitNoticePending)

        prefs.sharedPrefs.edit().putString("SHORT_SWIPE_UP_ACTION", "OpenHub").commit()
        prefs.migrateGestureSplitIfNeeded()
        assertEquals(Action.OpenHub, prefs.shortSwipeUpAction)
    }

    @Test
    fun keypadMigrationCopiesDefaults() {
        clear("KEYPAD_MIGRATED_3", "KEYPAD_NOTICE", "DOUBLE_TAP_ACTION", "CLICK_CLOCK_ACTION", "CLICK_DATE_ACTION",
            "QUOTE_ACTION", "SWIPE_LEFT_ACTION", "SWIPE_RIGHT_ACTION",
            "KEY_ACTION_2", "KEY_ACTION_6", "KEY_ACTION_7", "KEY_ACTION_8", "KEY_ACTION_DPAD_LEFT", "KEY_ACTION_DPAD_RIGHT")
        prefs.migrateKeypadBindingsIfNeeded()
        assertEquals(Action.EinkRefresh, prefs.getKeyAction("2"))
        assertEquals(Action.Disabled, prefs.getKeyAction("8"))
        assertEquals(Action.OpenRecentsScreen, prefs.getKeyAction(KeySlot.DPAD_LEFT))
        assertEquals(Action.OpenLettersScreen, prefs.getKeyAction(KeySlot.DPAD_RIGHT))
        assertTrue(prefs.getKeyAction("6") in setOf(Action.OpenApp, Action.Disabled))
        assertFalse(prefs.keypadNoticePending)
        assertTrue(prefs.keypadMigrated)
    }

    @Test
    fun keypadMigrationCarriesUserApps() {
        clear("KEYPAD_MIGRATED_3", "KEYPAD_NOTICE")
        prefs.doubleTapAction = Action.OpenApp
        prefs.appDoubleTap = AppListItem("Foo", "com.foo", "com.foo.Main", user, "")
        prefs.longSwipeLeftAction = Action.OpenHub
        prefs.migrateKeypadBindingsIfNeeded()
        assertEquals(Action.OpenApp, prefs.getKeyAction("2"))
        assertEquals("com.foo", prefs.getKeyApp("2").activityPackage)
        assertEquals(Action.OpenHub, prefs.getKeyAction(KeySlot.DPAD_RIGHT))
        assertTrue(prefs.keypadNoticePending)

        prefs.setKeyAction("2", Action.LockScreen)
        prefs.migrateKeypadBindingsIfNeeded()
        assertEquals(Action.LockScreen, prefs.getKeyAction("2"))
    }

    @Test
    fun keypadMigrationDisablesOpenAppWithoutApp() {
        clear("KEYPAD_MIGRATED_3")
        prefs.doubleTapAction = Action.OpenApp
        prefs.appDoubleTap = AppListItem("", "", "", user, "")
        prefs.migrateKeypadBindingsIfNeeded()
        assertEquals(Action.Disabled, prefs.getKeyAction("2"))
    }

    @Test
    fun defaultKeysMigration() {
        clear("DEFAULT_KEYS_MIGRATED_2", "KEY_ACTION_9", "KEY_ACTION_0", "KEY_ACTION_1")
        prefs.migrateDefaultKeysIfNeeded()
        assertEquals(Action.OpenQuickMenu, prefs.getKeyAction("9"))
        assertEquals(Action.Disabled, prefs.getKeyAction("0"))
        assertEquals(Action.Search, prefs.getKeyAction("1"))

        clear("DEFAULT_KEYS_MIGRATED_2")
        prefs.setKeyAction("9", Action.OpenHub)
        prefs.setKeyAction("0", Action.Search)
        prefs.setKeyAction("1", Action.OpenHub)
        prefs.migrateDefaultKeysIfNeeded()
        assertEquals(Action.OpenHub, prefs.getKeyAction("9"))
        assertEquals(Action.Disabled, prefs.getKeyAction("0"))
        assertEquals(Action.OpenHub, prefs.getKeyAction("1"))
    }

    @Test
    fun volumeKeysMigration() {
        clear("VOLUME_KEYS_MIGRATED", "KEY_ACTION_VOLUME_UP", "KEY_ACTION_VOLUME_DOWN")
        prefs.sharedPrefs.edit().putBoolean("use_volume_keys_for_pages", true).commit()
        prefs.migrateVolumeKeysIfNeeded()
        assertEquals(Action.PreviousPage, prefs.getKeyAction(KeySlot.VOLUME_UP))
        assertEquals(Action.NextPage, prefs.getKeyAction(KeySlot.VOLUME_DOWN))

        clear("VOLUME_KEYS_MIGRATED", "KEY_ACTION_VOLUME_UP", "KEY_ACTION_VOLUME_DOWN")
        prefs.sharedPrefs.edit().putBoolean("use_volume_keys_for_pages", false).commit()
        prefs.migrateVolumeKeysIfNeeded()
        assertEquals(Action.Disabled, prefs.getKeyAction(KeySlot.VOLUME_UP))
        assertEquals(Action.Disabled, prefs.getKeyAction(KeySlot.VOLUME_DOWN))
    }

    @Test
    fun dpadDetectionIsConsistent() {
        val dpadConfig = context.resources.configuration.navigation == android.content.res.Configuration.NAVIGATION_DPAD
        assertEquals(
            dpadConfig || com.github.gezimos.inkos.helper.device.DeviceHelper.isDpadDevice(),
            com.github.gezimos.inkos.helper.device.DeviceHelper.isDpadDevice(context)
        )
    }

    @Test
    fun dialPrefsDefaultOn() {
        clear("NUMBER_KEY_TAP_DIAL", "DIAL_MATCH_NUMBERS", "DIAL_MATCH_NAMES")
        assertTrue(prefs.numberKeyTapDial)
        assertTrue(prefs.dialMatchNumbers)
        assertTrue(prefs.dialMatchNames)
        assertEquals(Constants.KeySlot.DIGITS.size, 10)
    }
}
