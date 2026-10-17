# Changelog

## v0.7 - June 2026

### D-pad / Keypad Navigation
- **Bottom widgets are now keyboard navigable.** On devices with a D-pad or keypad you can move through the bottom widgets: Shortcuts (left/right selects between the two icons), Media (left/right moves across the playback buttons), and Events (left/right steps through upcoming events). Press center to activate the focused item.
- **No more swipe gesture conflict.** While a widget is focused, left/right move within the widget instead of triggering your home swipe gestures.
- **Focus rendering fixes.** The Events calendar icon stays visible when focused, the focus highlight padding is balanced, and the Media widget's selection highlight now matches your chosen icon shape (pill, rounded, or square) instead of always being a circle.
- **Recents D-pad selection fixed.** Pressing down in Recents was stuck on the first item and never moved the selection.
- **First Down press selects the first item.** In the app drawer and the home app list, the first D-pad down press no longer skips to the second item; it now highlights the first.
- **Center opens the selected app.** When navigating the app drawer by D-pad with the keyboard showing, pressing center now opens the highlighted app instead of the first one on screen.
- **Exit app drawer search in one back press.** Leaving search used to take several back presses (dismiss keyboard, clear query, unfocus, then close). Now a single back press fully exits search (clears the query, hides the keyboard, and removes focus), and a second back press closes the drawer.

### Key Mapper Page
- **Hold a number key to run an action, tap it to dial.** New Settings > Key Mapper page. Number keys 0-9, `*` and `#` each get their own action slot on a long press, chosen from the same picker as the swipe gestures (Open App / inkOS / System). A short press starts typing a phone number instead, so shortcuts and dialling no longer compete for the same key. Previously these keys were invisible aliases onto the tap and swipe settings, and 0, 4, 5, `*` and `#` did nothing at all.
- **The page is laid out as a keypad.** Hold and Tap are separate tabs. The Hold tab draws the keys as a grid you tap to assign, with the d-pad above it (left and right assignable, up and down shown but kept for navigation) and volume as its own section below.
- **Tap to dial can be turned off.** On the Tap tab. With it off, a tap does nothing and only holding runs the assigned action.
- **Contact matching is configurable.** Separate switches for matching by phone number and by keypad letters, both on by default, so 5646 can find a number starting 5646, a contact called John, or both.
- **Nothing changes on upgrade.** Existing behaviour is copied into the new slots: key 2 keeps the double tap action, 6 the clock action, 7 the date action, 8 the quote action, and D-pad left/right keep their swipe actions.
- **Quick Menu and Search are ordinary actions now.** Holding 9 still opens the Quick Menu and holding 1 opens Search, but both are assignable, so you can move them to any key. The Quick Menu was previously hardwired to key 9.
- **D-pad left/right are assignable**; up/down stay navigation only, and still run a long swipe action past the ends of the list: up above the clock runs long swipe down, down below the last widget runs long swipe up. Bottom widgets keep left/right while focused.
- **Keypad devices are detected automatically** using the D-pad Android reports, with a name list covering phones that misreport it (Qin, Doov, Sonim, Kyocera, TTfone, Sharp Keitai, Korean folder phones and more). A one-time home tip explains the number keys.
- **Volume keys are assignable too.** The old VolumeKey Navigation switch is now two ordinary slots. If you had it on, volume up and down become Previous Page and Next Page and can be changed to anything else. If you had it off they stay as volume. Page turning is the one binding that also works off the home screen, and a bound volume key still yields to media playback.
- **Key hints removed from the Gestures page.** The `(2)`, `(6)`, `(7)`, `(8)` and chevron suffixes are gone, since those keys are no longer tied to those gestures.

### Call Screen
- **Type a number from the home screen.** Tapping a number key opens a new Call screen with what you typed, the same way letters already open app drawer search. It uses the app drawer's layout, so it matches the rest of the launcher.
- **Contact lookup while you type.** Matching contacts are listed by name. Matching is by phone number and by keypad letters at the same time, so 5646 finds John. Number matching starts at three digits and matches from the start of the number, so a partial dial does not pull in half the phonebook. If nothing matches the list stays empty and the call button dials what you typed.
- **Hands off to your dialer.** inkOS opens the system dialer with the number filled in. It never places the call and requests no calling permission.
- **Assignable anywhere.** A new Call Screen action is available for any gesture or key slot.

### App Drawer
- **T9 matching in search.** A digits-only query is also matched by keypad letters, so 5646 finds John. The number keys type into the search field once the drawer is open.
- **Search Files now shows the folder picker.** Turning it on opens the Search Folders sheet so you can see and choose which folders are searched, and scrolls the new row into view. Previously it jumped straight into the bare system picker, and only when no folder was set, so the new row could appear off-screen unnoticed.

- **Settings pages as App Shortcuts.** The Device Settings entries can also be picked in the Android tab of App Shortcuts, so a settings page can sit in the drawer or be assigned to a gesture or key.
- **Edit icon on the favorites count.** Edit Favorites shows a pencil next to the 5/5 count, so it is clear the count opens the home apps and pages settings.

### Setup
- **Favorites are filled in on a fresh install.** Instead of an empty home screen, inkOS picks a starting set from what you have installed: phone, messages, camera, messengers, browser, maps, music, calendar, clock, files and gallery. They come pre-ticked in onboarding so they are easy to change. Never runs on upgrade.

### Gestures
- **Short and long swipes are now separate gestures.** Each direction has two slots, so a short swipe and a long swipe can do different things. Previously swipe length only mattered vertically, and what a short swipe did depended on how many home pages you had. Existing setups are migrated: short swipe up/down turn pages, your old swipe actions move to the long swipes.
- **Next Page / Previous Page gesture actions.** Two new actions in the gesture picker, so you can put home page turning on a swipe (e.g. swipe left and right) instead of only the vertical swipe. Available for the four swipe gestures.
- **Bottom Swipe Deadzone.** New toggle under Settings > Gestures (off by default). On devices with gesture navigation, the system's swipe-up-from-bottom "home" gesture was also being read as a home page turn, which defeated Home Page Reset. When enabled, page-turn swipes that start within a small band at the bottom of the screen are ignored.
- **Screensaver action.** New action in the Android tab of every gesture and key picker. It starts the screensaver you have set in Android's settings, and does nothing if that is turned off.
- **Double tap can open an app**, the one gesture that was missing the option.

### Notifications
- **Notifications recover after the listener is disconnected.** On some e-ink devices (e.g. HiBreak) the system would drop inkOS's notification access, silently stopping notifications. inkOS now automatically requests to re-bind the notification service, so notifications keep working.
- **Phone notifications on Mudita Kompakt.** Added a dialer helper that surfaces missed-call and phone notifications on the Mudita Kompakt, which does not post them normally.
- **Hide the SimpleTray brightness slider.** New toggle in Notification settings and SimpleTray Edit Mode to remove the brightness slider for devices where it does not work. On by default. When hidden, D-pad navigation skips the slider. The SimpleTray edit sheet now also holds the Bottom Buttons toggle, so every edit-mode tap opens the same settings sheet.

- **Android as a notification count source.** Alongside SimpleTray, Letters and Hub. It counts every notification the system shade lists, ignoring your app filters, and tapping the count pulls down the notification shade.

### Home Screen
- **Show Weather.** Current temperature on the date row, next to the battery. Reads from the Mudita Weather app when it is installed, otherwise from Google's At a Glance widget, and the setting is hidden when neither is there. inkOS has no weather service of its own and sends nothing anywhere. Tapping the temperature opens whichever app it came from, and the last reading is shown while a fresh one is fetched. The unit is always shown, following your regional temperature setting when the source leaves it out.
- **Calendar events from several calendars, up to 3 months ahead.** Pick any number of calendars, and a new 3 months option joins the time range filter.
- **Media Controls bottom widget.** The audio widget's controls as a permanent bottom widget that stays on screen when nothing is playing. Play resumes the last player and the cover opens your music app. While it is selected, the separate auto-hiding audio widget setting is hidden.

### Clock
- **Show seconds.** New toggle in Clock settings and Edit Mode to display seconds on the clock, available on the Default, Box, and Horizontal styles. Off by default and intended for OLED/LCD screens, since showing seconds refreshes the clock every second.

- **Combo clock style.** The date sits on its own line and battery, weather and notifications move to a smaller row beneath it, at half the date size.

### Look & Feel
- **Underline highlight style.** New Highlight Style setting under Settings > Look & Feel and in home Edit Mode, with Filled or Underline. Underline replaces the solid selection shape with a thin line under the text and leaves the text in its normal color. Icon-only controls, buttons, and Text Islands keep the filled look.

- **Wallpaper on every page.** App Drawer, Recents, SimpleTray, Hub and Letters can each show the wallpaper, with their own visibility setting like home. All six live in one Wallpaper Visibility sheet under Look & Feel, and each page's Edit Mode has its own. Universal Visibility syncs them to one slider, the way Universal Font does for fonts. Nothing changes until you move a slider.
- **Text Shadow.** A soft drop shadow behind text and icons, for light text over a wallpaper. It only applies when the text color is light, so in dark mode, and needs Android 12 or newer. Off by default.
- **Morph theme.** A new theme, second in the list, with a blue, violet and magenta grain wallpaper, Lato Medium, the Combo clock and the wallpaper fully visible on every page with Text Shadow on. The Morph wallpaper is also in the wallpaper picker, and keeps its colors instead of being recolored to the theme like the black and white wallpapers.
- **Lato Medium font.** Added to the font presets, with Latin and Cyrillic coverage.
- **Themes can set more.** A theme can now also set the date size and format, Show Weather, page wallpaper visibility and Text Shadow. The theme preview places apps and widgets where the theme puts them.

### Startup
- **Home is drawn properly on the first frame.** The home screen used to appear with no apps, no clock and default colours for a moment, then redraw once the real values arrived, which on e-ink meant a second full refresh every launch. It is now built from your actual settings straight away.
- **The app drawer is no longer empty on launch.** The app list is stored on disk and loaded at startup, so the drawer opens populated instead of showing "No apps available" for about a second while Android lists every installed app. The fresh list replaces it as soon as it is ready.
- **Icons are cached on disk.** Finished icons are stored and read back into memory before the first frame, so they appear with the apps rather than filling in afterwards. Previously every icon was rebuilt from scratch on each launch, including the per-pixel work behind the tinted and minimal styles. The cache is cleared when the icon mode, pack or tint changes, and per app when that app is updated.

- **The wallpaper is loaded once.** inkOS's own wallpaper was decoded again every time you returned home. It is now kept in memory and shared with the other pages.

### Fixes
- **Theme and font changes apply immediately.** Changing a font, including going back to the System font, or switching the system between light and dark with the theme set to System, only took effect after restarting the launcher.
- **Date row icons match.** The charging bolt and notification bell were drawn at different sizes, and scaled wrongly on very small and very large screens. They are now the same size as each other and follow the text size on every screen.
- **No stray dot when the battery is hidden.** The date row put a separator in front of the weather even with the battery turned off.
- **Edit Mode sheets no longer crash after leaving the page.** Closing a slider after its page had already closed reopened the sheet on a page that no longer existed.
- **System dark mode now switches both ways.** With the theme set to System, the first switch was followed correctly and every switch after it was ignored, because inkOS pinned itself to that mode.
- **Unhiding an app shows it in the drawer again.** An unhidden app stayed missing until the launcher or phone was restarted.
- **Music controls work with apps on the newer media API.** Play, pause, next and previous did nothing in players such as Transistor.
- **Page gestures stop vibrating when there is no page to turn to.** A short swipe bound to page up or down buzzed on a single-page home screen, and at the first and last page.
- **Phone and Messages badges on Mudita Kompakt** are only read from the call and SMS logs when the Mudita apps are the defaults, so another dialer or SMS app no longer produces a doubled count alongside its own notification.
- **Work profile toggle no longer crashes.** Toggling the work profile or private space while inkOS was not the default launcher could crash the app. It now shows a prompt to set inkOS as the default home screen instead. On Samsung phones, an extra profile such as Dual Messenger or Secure Folder could be mistaken for the work profile and crash the toggle; inkOS now skips profiles that can't be paused and uses the real work profile.
- **Notification crash on some Samsung phones fixed.** A system bug in how some Samsung builds on Android 16 hand over notifications could crash inkOS when a notification arrived or was cleared. inkOS now skips the unreadable update instead.
- **Fixed Hide Nav Bar on older Android versions.** On Android versions below 11, the status bar setting could override the nav bar setting, so the navigation bar could stay visible on the home screen even with Hide Nav Bar enabled. The two bars are now applied independently.
- **Widget picker no longer crashes on older Android.** Browsing the list of widgets to add could crash on Android 11 and below. It now works on all supported versions.
- **Permission requests from the notification tray no longer crash.** Granting Bluetooth, camera, phone, or modify-system-settings access from the SimpleTray quick settings could crash the app in some cases. Those requests are now handled reliably.
- **Home-screen widget crash fixed.** The embedded Android widget could crash the launcher while redrawing, most often on foldables (folding/unfolding) or when returning to the app. The widget now stays stable across those events.
- **Clock no longer lags behind the system time.** The home-screen clock could trail real time by up to a minute because it refreshed on a fixed timer from launch instead of on the actual minute. It now updates exactly on the minute, in step with the system clock.
- **Fixed random crash when switching to another app.** On devices with many apps installed, the UI state Android saves when leaving the launcher could exceed the system size limit and crash inkOS (TransactionTooLargeException). inkOS rebuilds its screens from its own settings and never uses that saved state, so it is no longer sent to the system.
- **Wallpaper Browse no longer crashes without a gallery app.** Tapping Browse on the wallpaper screen crashed on devices with no gallery app installed. It now falls back to the system file picker, and shows a message if no picker exists at all.
- **"Search settings" toggle now respected in the app drawer.** With the Search settings option turned off, system settings entries (e.g. "wifi") no longer appeared in app drawer search results because that toggle was ignored. Settings results are now hidden when the option is off, matching the other search sources.
- **HiBreak brightness slider (experimental).** On HiBreak e-ink phones the brightness slider did nothing, because those panels light the screen with a separate two-channel frontlight that Android's brightness setting does not control. inkOS now sends brightness to the HiBreak frontlight directly, so the slider and dim toggle work on those devices. Experimental: it requires the HiBreak patching service to be installed and running, and is untested on hardware. All other devices are unaffected.
- **SimpleTray brightness slider no longer sticks at zero on D-pad.** Lowering brightness to zero with the D-pad left the slider unable to raise it again, because each step rounded back down to zero. The slider now always moves at least one step in the pressed direction.
- **Underline highlight no longer cut off on the bottom row.** D-pad focus on the last visible row in settings pages and bottom sheets left no room for the line beneath it.
- **Even highlight padding in bottom sheets.** The app allowlist had none at all, and the font list clipped the highlight on its first row.
- **Android widgets are told their size.** The home-screen widget host never reported its dimensions, so widgets that lay themselves out responsively rendered at a fixed default and ignored resizing. The host now reports the widget's size when it is placed and whenever you resize it, matching standard launcher behaviour.

### Localization
- **Translation ready.** Moved hardcoded text throughout the app into string resources, so inkOS can now be translated into other languages.
- **13 languages added**, with a language picker in Settings: German, Spanish, French, Italian, Polish, Portuguese (Brazil), Russian, Ukrainian, Arabic, Hebrew, Simplified Chinese, Japanese and Korean.
- **App names follow your phone, not inkOS.** Changing the inkOS language no longer translates other apps' names or leaves them stuck in the previous language.
- **A-Z filter works in every script.** Non-Latin app names are romanized so they file under a Latin letter and sort in place, putting 카메라 under K and Настройки under N. A `#` entry collects the rest.
- **Right-to-left D-pad navigation.** In Arabic and Hebrew, left and right now follow what you see instead of moving the opposite way.
- **Fixed clipped Arabic text** in the app drawer, home screen and Recents.
- **Recents header follows the app drawer alignment**, so the title sits on the same side as your app names.
- **Language list no longer fills the screen.**

## v0.6 - June 2026

### Fixes
- **Fixed crash when tapping apps on the home screen.** Apps with saved message notifications (Signal, WhatsApp, Phone, etc.) could crash the launcher when opened from the home screen. Corrupted leftover notification data is now cleaned up automatically.
- **Fixed crash opening Settings on Android 12-14.** Work-profile detection used an API that only exists on Android 15+, crashing Settings on older versions. It now falls back to the older detection method below Android 15.

## v0.5 - April 2026

### IMPORTANT: How to Access Settings
- **Long-press replaced with pinch.** Long-press was conflicting with page swipes and app opening, so it has been replaced. **Pinch on any empty area of the home screen** to open the quick menu. From there you can access inkOS Settings, Edit Mode, Edit Favorites, System Settings, Wallpaper, and About.

### Settings
- **Redesigned settings menu.** The main settings page has been redesigned with icons.
- **Setting descriptions.** Every setting across all sections now has a description explaining what it does. Edit Mode keeps shorter rows without descriptions to save space.
- **Settings page swiping optimized.** You can now drag to move across multiple settings pages at once.
- **UI scale.** 8 scale modes (Auto, Tiny, Small, Medium, Normal, Big, Large, Extra Large) so inkOS adapts to any screen size and preference.
- **New fonts.** Iosevka and Zalando Sans Expanded added to the font picker.
- **Reworked onboarding.** New users now pick a theme preset during setup, so the launcher looks good from the first launch.
- **Vibration Strength.** New slider under Vibration Feedback to adjust how strong all vibrations feel, so haptics can be tuned to taste.

### Edit Mode
- **Live editing.** Edit Mode lets you change the look and settings of inkOS while seeing the changes in real time. When you enter Edit Mode, a dashed border appears around the screen to indicate you're editing.
- **Tap to edit.** Tap directly on the clock, date row, quote, apps, or background and a bottom sheet with the relevant settings will appear. No need to hunt through settings menus.
- **Works across screens.** You can swipe to other screens like Letters, SimpleTray, Recents, or App Drawer and Edit Mode stays active. Tap on elements or the background to open their settings from any screen.
- **Exiting Edit Mode.** Press the home button or pinch again to open the quick menu and select Exit Edit Mode.

### Home Screen
- **New clock designs.** 11 styles to choose from - Default, Flip, Boxed, Round, Split, Horizontal, Box Outline, Analog, Stacked, Digital, and Matrix.
- **Configurable Notification count indicator.** 5 indicator styles to show unread counts next to app names. Choose the notification source: SimpleTray, Letters, or Hub.
- **Per-element alignment.** Clock, date, apps, and quote can each be aligned independently (left, center, or right), so you can create asymmetrical layouts - for example, clock on the left, apps centered, quote on the right.
- **Bottom widgets.** The area below your apps now supports 7 widget types: Quote, Calendar Events, Android Widget, Shortcuts, Total Usage, Page Dots, or Disabled. Each one might have configurable settings. Only One widget allowed.
- **Shortcuts widget.** Two customizable buttons (left and right) with 11 icon options and configurable tap actions. Quick access to anything without leaving the home screen.
- **Calendar events widget.** Shows upcoming events from selected calendars with a time range filter (next 24 hours, 1 week, 2 weeks, or 1 month).
- **Android widget embedding.** Place any standard Android widget directly on your home screen with adjustable height and margins.
- **Separators.** Empty Space returns from v0.2 with two new options - Em Dash and Dots. Assign separators to any home slot to visually group your apps.

### Shortcuts
- **Redesigned shortcut system.** The entire shortcut architecture has been rebuilt. Migration from v0.4 is automatic - your existing setup carries over.
- **Pinned shortcuts.** Third-party apps (like Activity Launcher) can now pin shortcuts directly into inkOS using Android's standard pin shortcut API.
- **App shortcuts.** Apps that define their own shortcuts (e.g., Signal conversations, WhatsApp contacts) can now be launched directly from the home screen or app drawer.
- **Web shortcuts.** Save any website to your home screen as a shortcut, complete with its favicon.
- **Progressive web app shortcuts.** PWA shortcuts are supported with automatic favicon detection.
- **Shortcut management.** All shortcuts are managed from Settings/Appdrawer or the App Drawer (via Edit mode).
- **System shortcuts removed from app list.** Device utilities like Default Apps, Accessibility, and Display Settings are no longer synthetic apps in the drawer. To find them, enable "Search Settings" in App Drawer settings - they'll appear in search results and launch directly to the right Android settings page.

### Icons
- **4 icon modes.** Choose how your apps look: Text (periodic-table style letter acronyms), System (default adaptive icons), inkOS Tinted (system icons with a luminance color filter based on your theme), or Icon Packs (any third-party pack from the Play Store).
- **Icon shapes.** 3 shape options for icon backgrounds: Pill, Rounded, and Square.

### Themes
- **15 one-tap theme presets.** Each preset configures your entire look in one tap - colors, font, icon mode, icon shape, clock style, layout alignment, app count, and more. Designed so you can get a polished setup without touching individual settings.
- **Custom themes.** Start from any preset and tweak it, or build your own from scratch. Every visual setting is exposed.
- **Theme export/import.** Share your setup or back it up via Settings > Advanced. Exports include layout, fonts, alignments, sizes - no private data.
- **Independent light and dark mode colors.** Light mode and dark mode now have completely separate color settings (no longer just inverted). The color editor has dedicated tabs for each.
- **System theme mode.** Automatically switches between light and dark based on your device's system setting.
- **Smart wallpaper opacity.** Background opacity automatically resets to 0 (fully transparent) when you set a wallpaper, so it's visible immediately.

### Notifications
- **Hub.** A new full notification center. Notifications are grouped into category tabs (Messages, Email, Events, Other) with per-notification actions and a Clear All button.
- **Letters.** Renamed from Notifications.
- **SimpleTray.**  Fixed brightness slider conflicting with the system brightness slider. Fixed an issue where quick setting toggles (Wi-Fi, Bluetooth, etc.) would not open their settings panels on some devices.
- **Bulk allowlist toggle.** Notification allowlist screens now have Select All and Deselect All buttons so you can flip every app at once instead of tapping each row.

### App Drawer
- **Sort order.** Sort your apps by A-Z (default), Most Used, or Last Used.
- **Drawer icons.** Optionally show icons next to app names in the drawer.
- **A-Z sidebar.** Now shows the currently active letter instead of the old `>_` cursor, so you always know where you are.
- **Updated context menu.** Long-press any app in the drawer for a redesigned context menu with options like rename, hide, uninstall, and app info.
- **Search hidden apps.** Toggle to include hidden apps in drawer search results.

### Search
- **Search sources.** Each source can be individually toggled in App Drawer settings. All are off by default except app search.
- **Contacts.** Search your contact list directly from the drawer. Filter by account type (Google, SIM, etc.) if you have multiple accounts. Requires contact permission.
- **Device Settings.** Search Android settings like Wi-Fi, Bluetooth, Display, Battery, Accessibility, and more. Results launch directly to the right settings page.
- **Web.** Type a search query or enter a URL directly. If nothing matches on your device, a "Search web" option appears that opens your default browser.
- **Music.** Search by song title or artist name. Results open in your default music player. Requires media permission.
- **Files.** Search files inside folders you choose via a folder picker. Searches up to 3 levels deep.
- **Hidden apps.** Optionally include hidden apps in search results.
- **Contact photos.** Search results for contacts show their profile photos.
- **Search as a gesture.** Assign search to any gesture - opens the drawer with the keyboard ready.
- **Auto-launch.** When search narrows to a single result, it opens automatically.
- **Smarter ranking.** Results are ranked by frequency with time decay, so recent apps surface higher.

### Gestures
- **Multi-page home.** When using more than one home page, short swipes (up/down) navigate between pages, and long swipes trigger gesture actions like opening an app, search, or settings.
- **Single-page home.** When using only one home page, short swipes trigger gesture actions directly since there are no pages to navigate.
- **Configurable thresholds.** Short and long swipe threshold ratios are now adjustable, so you can fine-tune when a swipe becomes a gesture.
- **New gesture actions.** Search, Hub, Settings, Toggle Work Profile, and Toggle Private Space are now available as gesture targets.

### Recents
- **Two modes.** Toggle between a Recent Apps list and a Usage Statistics breakdown.
- **Usage filters.** Filter stats by Today, This Week, This Month, or All Time.
- **Usage units.** Display usage as Time, Money (with configurable currency), or Coffee equivalent.

### Private Space & Work Profile
- **Private Space.** Full support for Android 15+ Private Space. Requires inkOS as the default launcher. Private apps are completely separated from your main app list.
- **Toggle Private Space gesture.** Assign Toggle Private Space to any gesture to quickly activate or lock your private space. Once activated, your private apps and shortcuts become accessible.
- **Accessing private apps.** In the App Drawer, swipe down while on the first page or tap the shield icon in the A-Z sidebar to view your private apps.
- **Profile indicators.** Private and work profile apps are marked with `^` on the home screen and in the drawer, so you always know which profile an app belongs to.
- **Work Profile controls.** Pause and resume your Work Profile directly from inkOS.

### Other
- **E-ink modes.** Reworked from a simple toggle to 4 distinct modes: Disabled, Contrast, Clear, and Reading (Mudita Kompakt only). Thanks to [UndefinedProgrammer](https://github.com/UndefinedProgrammer/InkMaster) for the E-ink helper fix.
- **Wallpaper.** inkOS's own wallpaper system is back, running alongside Android's native wallpaper.
- **Audio widget.** Improved detection. Spotify's persistent notification is now ignored after pressing stop, so the widget properly hides.
- **Android widgets.** Two new widgets for your lockscreen or home: Notification (shows top 5 notification sources with counts) and Quote (displays your quote text).

---

## v0.4 - 24 December 2025

### Home
- **Home alignment.** Left, center, or right alignment for the entire home screen (left by default).
- **Dual clocks.** Optional second clock with 24/12hr toggle. The second clock uses a simple timezone offset.
- **Charging indicator.** A subtle indicator on the home screen when charging.
- Removed app reordering.

### App Drawer
- **A-Z filter** enabled by default with full diacritic support.
- Page indicator dots removed.
- **Hide home apps** option to avoid seeing duplicates in the drawer.
- **Search** with optional auto-show keyboard and auto-launch when only one result matches.

### Colors & Wallpaper
- Added a rule preventing identical background and text colors (avoids unreadable UIs).
- Merged text color preferences for simpler management.
- Removed System theme mode (was unreliable with scheduled theme changes).
- Wallpaper switched to Android's native wallpaper system with an editor and presets.
- Background opacity slider from 0 (fully transparent) to 255 (fully opaque).

### Fonts
- More font choices added. Default changed to PublicSans.

### Gestures
- Swipe up/down gestures with a configurable swipe threshold.

### Notifications
- **SimpleTray** now has configurable notifications per page and toggleable bottom buttons.
- Notification icons now link directly to the app's notification settings.

### Extras
- Removed Bluetooth fragment from Extra Settings.
- Added Default Apps shortcut in System Shortcuts.

### New Screens
- **SimpleTray.** Combines quick settings and notifications in one panel (long swipe down). Requires extra permissions.
- **Recents.** Shows recent and most-used apps. Requires usage access permission.

---

## v0.3 - 3 October 2025

### Home & App Drawer
- Performance improvements with better caching for faster page loading.

### Brightness
- Removed the minimum brightness threshold (was 25/255). Gestures can now set the front light to its true minimum.

### Clock/Date
- Fixed a bug where old preferences were saved when only alarm/calendar actions were available.

### Volume Navigation
- Fixed volume buttons stopping after adding a new app, swiping, or using keypad navigation.
- Volume navigation is now disabled during audio playback, so volume keys control media instead of navigating pages.

### Home Screen
- D-pad navigation can now move to the previous page.
- Widgets are no longer focusable (keypad shortcuts 2, 6, 7, 8 access widgets directly).
- Added vibration feedback for long-press and Set Home App actions.

### Notifications
- Long-pressing the Dismiss button now clears all notifications at once.
- Switched to dashed separators for less visual distraction.
- Notification titles are now limited to one line to prevent layout breakage.
- Hidden apps can now be added to notification allowlists.

### App Drawer
- Swiping left or right from the edges now goes back (avoids diagonal swipe conflicts).
- Page count now updates correctly after renaming, hiding, showing, or uninstalling an app.

### Settings
- Replaced full-line separators with dashed separators for cleaner focus on text.
- Added a donation link.

### Extras
- Added "Privacy" shortcut for quick camera access (Mudita Kompakt).
- Renamed "E-ink Quality Mode" to "E-ink Auto Mode".

---

## v0.2 - 1 September 2025

### Gestures
- You can now choose which app to launch for Swipe Left, Swipe Right, and Clock gestures.
- New gesture targets: Open Drawer, Click on Date, E-ink Refresh (double tap), Exit inkOS, Lockscreen, Screenshot, Power Dialog, Recents, Quick Settings.
- Removed Next/Previous Page from Swipe Left and Right gestures.

### Features
- **Home Page Reset.** Pressing the home button now returns to page 1.
- **Small Caps Apps.** Option to display app names in lowercase (e.g., "Camera" becomes "camera").

### Look & Feel
- Background image support with an opacity slider.
- Toggle to show or hide the gesture/navigation bar for a fullscreen look.
- Improved vibration feedback - now works for gestures, apps, and widgets, not just page scrolling.

### App Drawer
- Work Profile apps now show a briefcase icon.
- App Drawer itself can be added as an "app" to your home screen.

### Home
- **Simple Date Widget.** A minimal date display for the home screen.
- Configurable top margin for clock/date and bottom margin for battery/quote.
- **Empty Spaces.** Invisible home slots that let you create uneven layouts and custom spacing between apps.
- Fixed the page-indicator dot shift bug (dots shifted left with each added page).
- **Audio Widget.** Appears automatically when audio is playing, stays visible when paused, and can be dismissed by pressing Stop.

### Notifications
- Keypad 1 now dismisses notifications, keypad 3 opens them.
- Replaced the music note icon with `*` (fixed a padding issue from the Unicode character shape).

### Advanced
- Fixed Hidden Apps not importing correctly.

### Settings
- Improved paged scrolling with fewer accidental vertical swipes on touch devices.

### Other
- Updated the app icon.
- Fixed dynamic and legacy icon rendering.
