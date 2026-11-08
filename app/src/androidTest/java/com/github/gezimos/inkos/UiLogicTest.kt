package com.github.gezimos.inkos

import android.app.Application
import android.app.Notification
import android.os.Process
import androidx.test.platform.app.InstrumentationRegistry
import com.github.gezimos.inkos.data.ClockModule
import com.github.gezimos.inkos.data.ClockStyles
import com.github.gezimos.inkos.data.DateRowMode
import com.github.gezimos.inkos.data.DateStyle
import com.github.gezimos.inkos.data.HomeLayout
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
            val store = androidx.lifecycle.ViewModelStore()
            val factory = androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.getInstance(context.applicationContext as Application)
            state = androidx.lifecycle.ViewModelProvider(store, factory)[MainViewModel::class.java].homeRenderState.value
            store.clear()
        }
        return state!!
    }

    private fun withViewModel(block: (MainViewModel) -> Unit) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val store = androidx.lifecycle.ViewModelStore()
            val factory = androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.getInstance(context.applicationContext as Application)
            block(androidx.lifecycle.ViewModelProvider(store, factory)[MainViewModel::class.java])
            store.clear()
        }
    }

    @Test
    fun showOnHomeTogglesRestorePreviousChoices() {
        withViewModel { vm ->
            vm.setClockModule(7)
            vm.setClockVisible(false)
            assertEquals(ClockModule.NONE, prefs.clockModule)
            vm.setClockVisible(true)
            assertEquals(7, prefs.clockModule)

            vm.setDateStyle(DateStyle.TWO_LINES)
            vm.setDateVisible(false)
            assertFalse(prefs.showDateRow)
            vm.setDateVisible(true)
            assertTrue(prefs.showDateRow)
            assertTrue(prefs.dateRowTwoLines)

            vm.setBottomWidgetType(Constants.BottomWidgetType.Events.value)
            vm.setBottomWidgetVisible(false)
            assertEquals(Constants.BottomWidgetType.Disabled.value, prefs.bottomWidgetType)
            vm.setBottomWidgetVisible(true)
            assertEquals(Constants.BottomWidgetType.Events.value, prefs.bottomWidgetType)

            vm.setShowHomeApps(false)
            assertFalse(prefs.showHomeApps)
            assertFalse(vm.homeUiState.value.showHomeApps)
        }
    }

    @Test
    fun showOnHomeDefaults() {
        prefs.sharedPrefs.edit().remove(Constants.PrefKeys.SHOW_HOME_APPS).remove(Constants.PrefKeys.LAST_BOTTOM_WIDGET_TYPE).remove(Constants.PrefKeys.LAST_CLOCK_STYLE).commit()
        assertTrue(prefs.showHomeApps)
        assertEquals(Constants.BottomWidgetType.Quote.value, prefs.lastBottomWidgetType)
        prefs.lastBottomWidgetType = Constants.BottomWidgetType.Disabled.value
        assertEquals(Constants.BottomWidgetType.Quote.value, prefs.lastBottomWidgetType)
        prefs.sharedPrefs.edit().putInt("CLOCK_STYLE", 6).commit()
        assertEquals(6, prefs.lastClockStyle)
        assertTrue(Constants.PrefKeys.SHOW_HOME_APPS in prefs.themeExportKeys)
    }

    @Test
    fun dateRowItemsFollowSettings() {
        val base = renderState()
        val all = base.copy(clockStyle = 0, clockModule = 0, showDateRow = true, dateRowMode = DateRowMode.ITEMS, showDate = true, showBattery = true, showWeather = true, weatherText = "21°C", showNotificationCount = true)
        assertEquals(listOf(DateRowItem.Date, DateRowItem.Battery, DateRowItem.Weather, DateRowItem.Notifications), dateRowItems(all))
        val none = all.copy(showDate = false, showBattery = false, showWeather = false, showNotificationCount = false)
        assertEquals(emptyList<DateRowItem>(), dateRowItems(none))
        assertEquals(listOf(DateRowItem.Date), dateRowItems(none.copy(showDate = true, showWeather = true, weatherText = null)))
        assertEquals(emptyList<DateRowItem>(), dateRowItems(all.copy(showDateRow = false)))
        assertEquals(listOf(DateRowItem.Date, DateRowItem.Event), dateRowItems(all.copy(dateRowMode = 1)))
        assertEquals(listOf(DateRowItem.Event), dateRowItems(all.copy(dateRowMode = 1, showDate = false)))
        assertFalse(DateRowItem.Event in dateRowItems(all.copy(dateRowMode = 1, clockStyle = 5)))
        assertEquals(DateStyle.NONE, DateStyle.of(false, true, 1))
        assertEquals(DateStyle.ONE_LINE, DateStyle.of(true, false, 0))
        assertEquals(DateStyle.TWO_LINES, DateStyle.of(true, true, 0))
        assertEquals(DateStyle.NEXT_EVENT, DateStyle.of(true, true, 1))
        assertEquals(DateStyle.NEXT_EVENT, HomeUiState(showDateRow = true, dateRowMode = 1).dateStyle)
        assertEquals(4, dateRowItems(all.copy(showDateRow = false, clockStyle = 4)).size)
        prefs.showDateRow = false
        assertFalse(prefs.showDateRow)
        prefs.sharedPrefs.edit().remove(Constants.PrefKeys.SHOW_DATE_ROW).commit()
        assertTrue(prefs.showDateRow)
        assertTrue(Constants.PrefKeys.SHOW_DATE_ROW in prefs.themeExportKeys)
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
        assertEquals(0, morph.backgroundOpacityFor(false))
        assertEquals(0, morph.pageOpacityFor(true))
        assertEquals(0, morph.pageOpacityFor(false))
        assertTrue(morph.textShadow)
        assertEquals(0, morph.clockStyle)
        assertTrue(morph.dateRowTwoLines)
        presets.forEach { assertTrue(it.name, it.clockStyle in 0..10) }
        assertEquals(com.github.gezimos.inkos.helper.WallpaperUtility.MORPH_NOISE_LOW, morph.wallpaperResourceId)
        assertTrue(com.github.gezimos.inkos.helper.WallpaperUtility.isMorph(morph.wallpaperResourceId!!))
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

    @Test
    fun suggestedClockSizeFitsAvailableSpace() {
        for (style in 0..10) {
            val fit = ClockStyles.fittingClockSize(style, 48, 150f, 1.08f, 1f, 24f)
            assertTrue("style $style", fit in Constants.MIN_CLOCK_SIZE..48)
            if (fit > Constants.MIN_CLOCK_SIZE) {
                assertTrue("style $style", ClockStyles.clockHeightDp(style, fit * 1.08f, 1f) + 10f + 24f <= 150f)
            }
            assertEquals(48, ClockStyles.fittingClockSize(style, 48, 2000f, 1.08f, 1f, 24f))
        }
        assertTrue(ClockStyles.fittingClockSize(8, 48, 150f, 1.08f, 1f, 0f) < ClockStyles.fittingClockSize(0, 48, 150f, 1.08f, 1f, 0f))
    }

    @Test
    fun audioWidgetSettings() {
        assertTrue(Constants.PrefKeys.AUDIO_WIDGET_POSITION in prefs.themeExportKeys)
        assertTrue(Constants.PrefKeys.AUDIO_WIDGET_STYLE in prefs.themeExportKeys)
        prefs.audioWidgetPosition = 7
        assertEquals(1, prefs.audioWidgetPosition)
        prefs.audioWidgetStyle = 9
        assertEquals(3, prefs.audioWidgetStyle)
        prefs.dateRowMode = 8
        assertEquals(1, prefs.dateRowMode)
        prefs.sharedPrefs.edit().putInt(Constants.PrefKeys.DATE_ROW_MODE, 2).commit()
        assertEquals(0, prefs.dateRowMode)
        assertFalse(Constants.PrefKeys.DATE_ROW_PADDING in prefs.themeExportKeys)
        prefs.sharedPrefs.edit().remove(Constants.PrefKeys.AUDIO_WIDGET_POSITION).remove(Constants.PrefKeys.AUDIO_WIDGET_STYLE).remove(Constants.PrefKeys.DATE_ROW_MODE).commit()
        assertEquals(0, prefs.audioWidgetPosition)
        assertEquals(0, prefs.audioWidgetStyle)
        assertEquals(0, prefs.dateRowMode)
    }

    @Test
    fun appsPositionSetting() {
        assertTrue(Constants.PrefKeys.HOME_APPS_POSITION in prefs.themeExportKeys)
        prefs.homeLayout = 9
        assertEquals(HomeLayout.ALL_BOTTOM, prefs.homeLayout)
        prefs.homeLayout = HomeLayout.CENTERED
        assertEquals(HomeLayout.CENTERED, prefs.homeLayout)
        prefs.homeLayout = HomeLayout.TOP
        assertEquals(HomeLayout.TOP, prefs.homeLayout)
        prefs.sharedPrefs.edit().remove(Constants.PrefKeys.HOME_APPS_POSITION).commit()
        assertEquals(HomeLayout.CLASSIC, prefs.homeLayout)
    }

    @Test
    fun stateDerivesClockFromModule() {
        val flip = HomeUiState(clockModule = 1)
        assertEquals(1, flip.effectiveClockStyle)
        assertTrue(flip.hasClock)
        val none = HomeUiState(clockModule = ClockModule.NONE)
        assertEquals(0, none.effectiveClockStyle)
        assertFalse(none.hasClock)
        assertEquals((0..10).toSet() + ClockModule.NONE, ClockModule.ORDER.toSet())
    }

    @Test
    fun renderStateFollowsModule() {
        prefs.clockModule = 2
        prefs.homeClockAlignment = 2
        prefs.showSecondClock = true
        val boxed = renderState()
        assertTrue(boxed.showClock)
        assertEquals(2, boxed.clockStyle)
        assertEquals(2, boxed.dateAlignment)
        assertTrue(boxed.showSecondClock)
        prefs.clockModule = 1
        assertFalse(renderState().showSecondClock)
        prefs.clockModule = ClockModule.NONE
        val noClock = renderState()
        assertFalse(noClock.showClock)
        assertEquals(0, noClock.clockStyle)
    }

    @Test
    fun presetsMapToModules() {
        val byName = ThemePresets.PRESETS.associateBy { it.name }
        fun module(name: String): Int = byName.getValue(name).let { ClockModule.fromLegacy(it.showClock, it.clockStyle) }
        assertEquals(0, module("Classic"))
        assertEquals(1, module("Graphite"))
        assertEquals(0, module("Morph"))
        assertEquals(ClockModule.NONE, module("Lite"))
    }

    @Test
    fun sliderDefaultsComeFromPrefsAndIgnoreUserValues() {
        val defaults = com.github.gezimos.inkos.data.Prefs.defaults(context)
        prefs.clockSize = 99
        prefs.homeAppsYOffset = 42
        assertEquals(prefs.defaultClockSize, defaults.clockSize)
        assertEquals(0, defaults.homeAppsYOffset)
        assertEquals(99, prefs.clockSize)
        assertEquals(HomeLayout.CLASSIC, defaults.homeLayout)
    }

    @Test
    fun homeLayoutsCoverEveryPosition() {
        assertEquals((0..5).toSet(), HomeLayout.ORDER.toSet())
        assertEquals(6, HomeLayout.ORDER.size)
        assertEquals(HomeLayout.CLASSIC, HomeLayout.ORDER.first())
        assertEquals(listOf(HomeLayout.CLASSIC), HomeLayout.ORDER.filter { HomeLayout.appsOffsetAdjustable(it) })
        assertEquals(setOf(HomeLayout.CENTERED, HomeLayout.ALL_TOP), HomeLayout.ORDER.filter { HomeLayout.widgetFollowsApps(it) }.toSet())
        assertEquals(setOf(HomeLayout.CENTERED, HomeLayout.ALL_BOTTOM), HomeLayout.ORDER.filterNot { HomeLayout.headerFixedTop(it) }.toSet())
        HomeLayout.ORDER.forEach { assertFalse(HomeLayout.appsAnchorTop(it) && HomeLayout.appsAnchorBottom(it)) }
        assertEquals(setOf(HomeLayout.CLASSIC, HomeLayout.CENTERED), HomeLayout.ORDER.filter { HomeLayout.pageDotsBeside(it) }.toSet())
    }

    private fun layoutAt(layout: Int, appsHeight: Float = 300f, homeHeight: Float = 1000f) = HomeLayout.positions(
        layout = layout, homeHeight = homeHeight, topOffset = 40f, headerHeight = 100f, appsHeight = appsHeight,
        appsGap = 16f, widgetHeight = 50f, widgetGap = 4f, widgetBottomPadding = 20f
    )

    @Test
    fun homeLayoutPositions() {
        assertEquals(40f, layoutAt(HomeLayout.CLASSIC).headerTop, 0.01f)
        assertNull(layoutAt(HomeLayout.CLASSIC).widgetTop)
        assertNull(layoutAt(HomeLayout.THUMB).widgetTop)
        val centered = layoutAt(HomeLayout.CENTERED)
        assertEquals(275f, centered.headerTop, 0.01f)
        assertEquals(695f, centered.widgetTop!!, 0.01f)
        val allTop = layoutAt(HomeLayout.ALL_TOP)
        assertEquals(40f, allTop.headerTop, 0.01f)
        assertEquals(460f, allTop.widgetTop!!, 0.01f)
        assertEquals(498f, layoutAt(HomeLayout.ALL_BOTTOM).headerTop, 0.01f)
        val overflow = layoutAt(HomeLayout.CENTERED, appsHeight = 2000f)
        assertEquals(40f, overflow.headerTop, 0.01f)
        assertEquals(930f, overflow.widgetTop!!, 0.01f)
        assertEquals(40f, layoutAt(HomeLayout.ALL_BOTTOM, appsHeight = 2000f).headerTop, 0.01f)
        assertEquals(40f, layoutAt(HomeLayout.CENTERED, homeHeight = 0f).headerTop, 0.01f)
    }

    @Test
    fun clockDateGapIsFixed() {
        assertEquals(10f, com.github.gezimos.inkos.ui.compose.CLOCK_DATE_GAP, 0.01f)
    }
}
