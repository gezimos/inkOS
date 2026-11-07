package com.github.gezimos.inkos

import android.app.Application
import android.app.Notification
import android.os.Process
import androidx.test.platform.app.InstrumentationRegistry
import com.github.gezimos.inkos.data.Constants
import com.github.gezimos.inkos.data.ThemePresets
import com.github.gezimos.inkos.helper.AudioWidgetHelper
import com.github.gezimos.inkos.helper.IconOverrides
import com.github.gezimos.inkos.helper.IconPackUtility
import com.github.gezimos.inkos.helper.IconShapeUtility
import com.github.gezimos.inkos.helper.IconUtility
import com.github.gezimos.inkos.services.NotificationManager
import com.github.gezimos.inkos.ui.compose.DateRowItem
import com.github.gezimos.inkos.ui.compose.HomeUiRenderState
import com.github.gezimos.inkos.ui.compose.NotificationBadgeConfig
import com.github.gezimos.inkos.ui.compose.buildNotificationBadgeDisplay
import com.github.gezimos.inkos.ui.compose.dateRowItems
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UiLogicTest : PrefsSafeTest() {

    private fun renderState(): HomeUiRenderState {
        var state: HomeUiRenderState? = null
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            state = MainViewModel(context.applicationContext as Application).homeRenderState.value
        }
        return state!!
    }

    @Test
    fun dateRowItemsFollowSettings() {
        val base = renderState()
        val all = base.copy(showDate = true, showBattery = true, showWeather = true, weatherText = "21°C", showNotificationCount = true)
        assertEquals(listOf(DateRowItem.Date, DateRowItem.Battery, DateRowItem.Weather, DateRowItem.Notifications), dateRowItems(all, false))
        val none = all.copy(showDate = false, showBattery = false, showWeather = false, showNotificationCount = false)
        assertEquals(emptyList<DateRowItem>(), dateRowItems(none, false))
        assertEquals(listOf(DateRowItem.Date, DateRowItem.Battery, DateRowItem.Notifications), dateRowItems(none, true))
        assertEquals(listOf(DateRowItem.Date), dateRowItems(none.copy(showDate = true, showWeather = true, weatherText = null), false))
    }

    private fun config(allCaps: Boolean = false, charLimit: Int = 30, showBadge: Boolean = true) = NotificationBadgeConfig(
        showBadge = showBadge,
        showMediaIndicator = true,
        showMediaName = true,
        showNotificationText = true,
        showNotificationSenderName = true,
        showNotificationGroupName = true,
        showNotificationMessage = true,
        allCapsApps = allCaps,
        smallCapsApps = false,
        homeAppCharLimit = charLimit
    )

    @Test
    fun notificationBadgeDisplay() {
        val plain = buildNotificationBadgeDisplay("  My\nApp ", "com.foo", null, null, config(), "New")
        assertEquals("My App", plain.label)
        assertFalse(plain.showIndicator)
        assertNull(plain.subtitle)
        assertEquals("MY APP", buildNotificationBadgeDisplay("my app", "com.foo", null, null, config(allCaps = true), "New").label)

        val info = NotificationManager.NotificationInfo(2, "Alice: Family", "Hi\nthere", null, 0)
        val hidden = buildNotificationBadgeDisplay("WhatsApp", "com.whatsapp", info, null, config(showBadge = false), "New")
        assertFalse(hidden.showIndicator)
        assertNull(hidden.subtitle)

        val shown = buildNotificationBadgeDisplay("WhatsApp", "com.whatsapp", info, null, config(), "New")
        assertTrue(shown.showIndicator)
        assertEquals("Alice: Family: Hi there", shown.subtitle)

        val fallback = NotificationManager.NotificationInfo(1, null, null, null, 0)
        assertEquals("WhatsApp: New message", buildNotificationBadgeDisplay("WhatsApp", "com.whatsapp", fallback, null, config(), "New message").subtitle)

        val media = AudioWidgetHelper.MediaPlayerInfo("com.music", true, "Song - Artist", "X", null)
        val playing = buildNotificationBadgeDisplay("Music", "com.music", NotificationManager.NotificationInfo(1, "a", "b", null, 0), media, config(), "New")
        assertTrue(playing.showIndicator)

        val transport = NotificationManager.NotificationInfo(1, "a", "b", Notification.CATEGORY_TRANSPORT, 0)
        val paused = buildNotificationBadgeDisplay("Music", "com.music", transport, null, config(), "New")
        assertFalse(paused.showIndicator)
    }

    @Test
    fun themePresets() {
        val presets = ThemePresets.PRESETS
        assertEquals(presets.size, presets.map { it.name }.toSet().size)
        val morph = presets.last()
        assertEquals("Morph", morph.name)
        assertEquals(0, morph.backgroundOpacityFor(true))
        assertEquals(230, morph.backgroundOpacityFor(false))
        assertEquals(0, morph.pageOpacityFor(true))
        assertEquals(230, morph.pageOpacityFor(false))
        assertTrue(morph.textShadow)
        assertEquals(11, morph.clockStyle)
        assertEquals(R.drawable.morph, morph.wallpaperResourceId)
        val journal = presets.first { it.name == "Journal" }
        assertTrue(journal.showSecondClock)
        assertEquals("America/Los_Angeles", journal.secondClockZone)
        presets.forEach { preset ->
            preset.secondClockZone?.let { assertTrue(java.util.TimeZone.getAvailableIDs().contains(it)) }
        }
    }

    @Test
    fun syntheticEntries() {
        assertTrue(IconUtility.isSyntheticPackage("com.inkos.music"))
        assertTrue(IconUtility.isSyntheticPackage("app.inkos"))
        assertFalse(IconUtility.isSyntheticPackage("com.github.gezimos.inkos"))
        assertFalse(IconUtility.isSyntheticPackage("com.inkosfoo"))
        assertTrue(IconUtility.isSyntheticEntry("com.inkos.music", null))
        assertTrue(IconUtility.isSyntheticEntry("app.inkos", "inkos_hub"))
        assertFalse(IconUtility.isSyntheticEntry("app.inkos", "custom"))
        assertTrue(IconUtility.isSyntheticEntry(Constants.INTERNAL_SETTINGS, "system_wifi"))
        assertTrue(IconUtility.isSyntheticEntry(Constants.INTERNAL_APP_FOLDER_PREFIX + "abc", null))
        assertFalse(IconUtility.isSyntheticEntry("com.android.chrome", null))
    }

    @Test
    fun iconCacheKeys() {
        assertEquals("pack:p.x:com.foo:48", IconUtility.buildCacheKey("com.foo", 3, 48, false, "p.x"))
        assertEquals("pack:p.x:com.foo:48:glyph5", IconUtility.buildCacheKey("com.foo", 3, 48, false, "p.x", tintArgb = 5))
        val lawnicons = "app.lawnchair.lawnicons"
        assertEquals(
            "synthetic:line:$lawnicons:7:com.inkos.music:48:generic_player",
            IconUtility.buildCacheKey("com.inkos.music", 3, 48, true, lawnicons, tintArgb = 7)
        )
        assertTrue(IconUtility.buildCacheKey(Constants.INTERNAL_APP_FOLDER_PREFIX + "x", 3, 48, true, lawnicons, tintArgb = 7).endsWith(":generic_files"))
        assertEquals("synthetic:line:other.pack:7:com.inkos.music:48", IconUtility.buildCacheKey("com.inkos.music", 3, 48, true, "other.pack", tintArgb = 7))
        assertEquals("synthetic:pack:other.pack:com.inkos.music:48", IconUtility.buildCacheKey("com.inkos.music", 3, 48, true, "other.pack"))
        assertTrue(IconUtility.buildCacheKey("app.inkos", 3, 48, true, "a").contains("a:"))
        assertTrue(IconUtility.buildCacheKey("app.inkos", 3, 48, true, "a") != IconUtility.buildCacheKey("app.inkos", 3, 48, true, "b"))
    }

    @Test
    fun iconCodes() {
        assertEquals("", IconUtility.generateCodeForLabel("  "))
        assertEquals("Ca", IconUtility.generateCodeForLabel("Camera"))
        assertEquals("Gm", IconUtility.generateCodeForLabel("Google Maps"))
        assertEquals("Cl", IconUtility.generateCodeForLabel("Calendar", setOf("Ca")))
        val codes = IconUtility.generateIconCodes(listOf("Camera", "Calendar", "Calculator"))
        assertEquals(3, codes.values.toSet().size)
    }

    @Test
    fun iconPacks() {
        assertTrue(IconPackUtility.isLawnicons("app.lawnchair.lawnicons"))
        assertTrue(IconPackUtility.isLawnicons("app.lawnchair.lawnicons.play"))
        assertFalse(IconPackUtility.isLawnicons("com.foo"))
        assertFalse(IconPackUtility.isThemedPack(context, ""))
        assertFalse(IconPackUtility.isThemedPack(context, "not.installed.${System.nanoTime()}"))
        assertTrue(IconShapeUtility.isTintedMode(4))
        assertTrue(IconShapeUtility.isTintedMode(5))
        assertTrue(IconShapeUtility.isTintedMode(6))
        assertFalse(IconShapeUtility.isTintedMode(2))
    }

    @Test
    fun iconOverrides() {
        val pkg = "test.override.${System.nanoTime()}"
        val before = IconOverrides.version
        try {
            IconOverrides.set(context, pkg, IconOverrides.Override("pack", "ic_x"))
            assertEquals(IconOverrides.Override("pack", "ic_x"), IconOverrides.get(pkg))
            assertEquals("pack/ic_x", prefs.getIconOverrides()[pkg])
            assertTrue(IconOverrides.version > before)
            prefs.sharedPrefs.edit()
                .putString("icon_override_$pkg.a", "noslash")
                .putString("icon_override_$pkg.b", "p/b/c")
                .commit()
            IconOverrides.load(context)
            assertNull(IconOverrides.get("$pkg.a"))
            assertEquals(IconOverrides.Override("p", "b/c"), IconOverrides.get("$pkg.b"))
        } finally {
            IconOverrides.set(context, pkg, null)
            prefs.sharedPrefs.edit().remove("icon_override_$pkg.a").remove("icon_override_$pkg.b").commit()
            IconOverrides.load(context)
        }
        assertNull(IconOverrides.get(pkg))
    }

    @Test
    fun pageOpacity() {
        Constants.Page.entries.forEach { page ->
            assertEquals("PAGE_OPACITY_${page.name}", prefs.pageOpacityKey(page))
        }
        prefs.sharedPrefs.edit().remove(prefs.pageOpacityKey(Constants.Page.Hub)).commit()
        assertEquals(255, prefs.getPageOpacity(Constants.Page.Hub))
        prefs.setPageOpacity(Constants.Page.Hub, 300)
        assertEquals(255, prefs.getPageOpacity(Constants.Page.Hub))
        prefs.setPageOpacity(Constants.Page.Hub, -5)
        assertEquals(0, prefs.getPageOpacity(Constants.Page.Hub))
        prefs.setPageOpacity(Constants.Page.Hub, 120)
        assertEquals(120, prefs.getPageOpacity(Constants.Page.Hub))
    }

    @Test
    fun hideRowIconsSetting() {
        prefs.hideDateRowIcons = true
        assertTrue(prefs.hideDateRowIcons)
        assertTrue(Constants.PrefKeys.HIDE_DATE_ROW_ICONS in prefs.themeExportKeys)
        assertTrue("SECOND_CLOCK_ZONE" in prefs.themeExportKeys)
        prefs.hideDateRowIcons = false
        assertFalse(prefs.hideDateRowIcons)
    }

    @Test
    fun profileHelpers() {
        val profiles = com.github.gezimos.inkos.helper.utils.ProfileManager(context)
        assertEquals(android.os.Build.VERSION.SDK_INT >= 28, profiles.isWorkProfileSupported())
        assertEquals(android.os.Build.VERSION.SDK_INT >= 35, profiles.isPrivateSpaceSupported())
        assertTrue(Process.myUserHandle() != profiles.getPrivateSpaceUser())
    }
}
