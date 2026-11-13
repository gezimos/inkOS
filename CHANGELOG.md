# Changelog

## v0.7 - June 2026

### Key Mapper
- **New Key Mapper page.** Hold a number key, `*`, `#`, D-pad left/right or a volume key to run any action from the gesture picker. Your existing key setup carries over on upgrade.
- **Tap a number key to dial.** Can be turned off on the Tap tab, so only holding runs an action.
- **Quick Menu and Search are assignable.** Holding 9 and 1 still open them by default, but they can be moved to any key.
- **Contact matching options.** Match by phone number, by keypad letters, or both.
- **Keypad devices are detected automatically**, including phones that misreport their D-pad.

### Widgets Page
- **New Widgets page.** Stack several Android widgets on their own page, opened from a gesture or key action, or from the Widgets entry in the drawer. Widgets that don't fit move to the next page.
- **Manage widgets from the settings icon.** Add widgets, then replace, resize, reorder or remove each one. In Edit Mode, drag the top or bottom edge to resize, as on home.
- **Widget Colors.** Widgets can be redrawn in your theme's background and text colors and follow its light or dark mode, or be shown in grayscale, high contrast or inverted high contrast. A Widget Borders switch draws a border around each widget. Both apply to the Widgets page and the home Android widget. Edit Mode can be turned on from the Widgets settings to drag widget heights.

### Screen Time
- **Online / Offline split.** A new Screen Time section in Extras splits your time into online apps (the phone pulling you in) and offline apps (the phone as a tool: calls, maps, notes, reader). Pick your online apps from a checklist; every other app counts as offline. Shown with icons on the Total Usage widget and in a row under Most Used in Recents. Thanks to Andrei Gladkov.
- **Breakdown option.** Choose Total, Total + Online, or Online + Offline. Existing split users get Online + Offline.
- **Recents settings in tabs.** The settings sheet is split into Recents, Most Used and Screen Time tabs and opens on the tab you are viewing. The usage period is set from there.
- **No jump between Recents and Most Used.** The usage row under Most Used takes the place of one app, so rows stay in the same positions when switching.
- Times are written as 2h 15m instead of 2h 15min.
- **Unlock count.** Show Unlocks adds how many times the phone was unlocked. Android 9 and later.
- **Usage period.** The Total Usage widget can show Today, Week, Month or All Time, set from its settings.
- The usage line shrinks to stay on one line when it gets too long.

### Dialer
- **Type a number on the home screen to call.** Matching contacts are listed as you type, and the call is handed to your dialer. Also available as a gesture or key action.
- Numbers stored with + now match when typed with 00, and the other way round.

### D-pad / Keypad Navigation
- **Bottom widgets are navigable.** Left/right moves through Shortcuts, Media buttons and Events, without triggering swipe gestures.
- **Date row items are navigable one by one.** Left/right moves between date, battery, weather and notifications; on the Combo clock, down reaches the line under the date.
- **Media widget highlight follows your icon shape** instead of always being a circle.
- **Down in Recents moves the selection again**, and the first Down press in lists selects the first item.
- **Center opens the highlighted app** in the drawer while the keyboard is open, not the first one on screen.
- **One back press exits drawer search.**

### App Drawer
- **App folders.** Long-press an app and choose Add to folder. Folders can be renamed, locked, given an icon, placed on home or assigned to gestures. Apps inside stay searchable. Starts with an inkOS folder.
- **Notification indicator in the drawer.** Apps and folders with notifications show the indicator.
- **T9 matching in search.** Typing digits also matches keypad letters, so 5646 finds John.
- **Device settings as App Shortcuts.** Settings pages like Wi-Fi or Bluetooth can be added to the drawer or assigned to a gesture.
- **Search Files opens the Search Folders sheet** so you can choose which folders are searched.
- **Home Apps, Clock, Date Row, Auto Media Widget and Bottom Widget settings use the Edit Mode sheets.** On the Home settings page, each one is a single row that opens the same sheet as tapping it in Edit Mode. Shortcuts in those sheets to Fonts, Gestures or D-pad now open that settings page in place.
- **Folders in drawer settings.** A Folders row lists your folders with their app counts. Tap one to choose its apps, or tap New folder to name one and pick its apps.
- **Notifications settings open the Edit Mode Notifications sheet.** The page keeps the push notifications switch, then Home Notifications, Chat Notifications, Letters and SimpleTray each open their tab. The badge app filter moved into the Home tab.
- **Settings pages fade at the bottom** when there is more to scroll, like the sheets.
- **Replace App stands out in the Quick Menu.** Long-pressing a home app shows Replace App (or Select App) outlined above the other entries.
- **Look & Feel opens the Edit Mode sheets.** Theme, Icons and Islands/Corners are one row each, opening the Theme tab of the Background sheet, the Icons tab of the Apps sheet, or the Islands/Corners tab. System keeps vibration. The navigation bar switch moved next to the status bar in the Theme tab.
- **Gestures sheet.** Opened from the Functions button in Edit Mode, with tabs for Swipes, Taps (double tap, clock, date, quote) and Other (swipe sensitivity, edge back, bottom deadzone, keys). It left the Background sheet. The Gestures settings page has one row per tab, and picking an action that needs a permission still asks for it.
- **Drawer settings open the Edit Mode drawer sheet.** Style, Search Options and Filtering are one row each under Customizations, opening the Style, Search or Filtering tab. Size/Gap in the Style tab opens its own sheet.
- **Edit icon on the favorites count**, showing that it opens the home apps settings.

### Home Screen
- **Apps never overlap widgets.** Home apps now fit between the top and bottom widgets. Apps that don't fit move to the next page. Pages can be set to Auto to fit as many apps per page as the screen allows.
- **Settings sections open as pages.** Home, App Drawer, Look & Feel, Gestures and Notifications entries now open full Settings pages with the same options as the Edit Mode sheets. Edit Mode keeps its sheets.
- **Icons on every setting.** Rows on Settings pages and in Edit Mode sheets now have an icon, and rows without a value show a chevron.
- **Bigger choice cards.** Icon Style, Shortcut Icon, Badge Indicator and theme apply options show as a grid, four per row on large screens and two on small ones, instead of a swipe carousel.
- **Shorter setting names.** Widget, Calendar, All, Hide Icons, Clock & Date and Apps, with shorter descriptions. The Edit Mode Functions button has a new icon, and its rows use the same icons as Settings.
- **Edit Mode shows every frame.** The dashed outline around the clock, apps, media widget and bottom widget is always visible in Edit Mode, so it's clear where to tap.
- **Letters is always available.** The Letters window switch is gone. If you had it turned off, gestures, keys and shortcuts that opened Letters are set to Disabled and Letters is hidden in the app drawer, so nothing changes for you.
- **New pattern wallpapers with Generate.** Patterns now has Arcs, Stripes, Polka, Rays, Ripples and Chevron, and a Generate button for new variations. Some variations use just two colors, stripes fade out at a random angle, and Polka dots are softer. Confetti, Tiles and Hills were replaced.
- **Letters alignment.** Letters can be aligned left or right from its settings sheet.
- **Menu buttons on Recents and Letters.** Recents shows a three dots menu instead of the cog, and Letters gets the same button at the top right to open its settings.
- **Reset moved to the sheet title.** Sliders no longer have their own reset icon, so values can't be reset by a stray tap. The reset button in a sheet's title restores all of its sliders, and is greyed out when they are already at their defaults.
- **Tap the Android widget to edit it.** In Edit Mode, tapping the home Android widget opens its settings instead of interacting with it; the floating edit button is gone.
- **Hold Back to leave Edit Mode.** Long-pressing the Back key exits Edit Mode.
- **Descriptions in Edit Mode sheets.** Every row in the Edit Mode sheets has a short line under it saying what it does. Font rows show the font name there, with size and weight on the right.
- **Sheets fade at the bottom when there is more to scroll.** The last visible row fades into the background so it is clear the sheet continues.
- **Edit Mode help.** "How Edit Mode works" is now in the Show on Home sheet (the eye button).
- **Functions button in Edit Mode.** Replaces the info button. It opens shortcuts to Gestures, Notifications, Advanced and Extras, for parts of home that are hard to tap.
- **Notifications sheet in Edit Mode.** Opened from the Functions button, with tabs for Home, Chat, Letters and Simple Tray. Chat adds sender name, group name and message preview, which were only in Settings before. The Notifications tab left the Apps sheet.
- **Edit Mode sheets scroll.** Sheets with many rows no longer cut off the last description.
- **Two columns of home apps.** A Dual Columns switch next to the number of apps and pages, in Settings and the Edit Mode sheets. Each column sizes to its longest name and the pair follows the apps alignment, with a Column Gap slider for the space between them.
- **Long-pressing a home app opens the Quick Menu.** Replace App (or Select App on an empty slot) is the first entry, followed by settings, Edit Mode and the rest. Long-pressing the bottom widget or the Clock & Date opens the Quick Menu too.
- **Show Weather.** Temperature and condition icon on the date row, read from Mudita Weather or Google's At a Glance. Tapping it opens the weather app.
- **Media Controls bottom widget.** Playback controls that stay on screen even when nothing is playing.
- **Auto Media Widget on by default, with position and style.** New installs show media controls on playback. They can sit at the Top (under the date) or Bottom (above the bottom widget), in a Default, Minimal, Card or Cover style.
- **Events from several calendars, up to 3 months ahead.**
- **Starting favorites on a fresh install.** inkOS picks home apps from what is installed (phone, messages, camera and so on) instead of showing an empty home screen.
- **Home Layout.** Pick how the clock, apps and widget sit from previews: Classic, Top, Low, All Top, Center or Bottom. Page dots sit beside the apps in Classic and Center, and in a row under them otherwise.
- **Reset to default.** Size and spacing sliders have a reset button in the top right.
- **Status bar switch in Edit Mode**, under Wallpaper in the background sheet.
- **Show on Home button in Edit Mode.** Turns the clock, date, apps, bottom widget and auto media widget on or off. Turning one back on restores the style it had. Hidden items are no longer drawn faded in Edit Mode.
- **Edit Mode outlines what you are editing.** The clock or date row gets a dashed outline while its sheet is open.
- **Easier editing for clocks with the date built in.** With Round, Split and Horizontal, tapping anywhere on the clock in Edit Mode opens one sheet with a Date tab.

### Clock
- **Screen Time date row.** A new date style next to Next Event shows your screen time under the date, using the same breakdown, period and unlocks as the Total Usage widget. Tap it to open Recents.
- **Android widget in place of the clock.** Pick Android Widget in Clock & Date Style to show any Android widget at the top of the home screen. Choose it and set its height from the clock's Function tab, or drag it taller or shorter in Edit Mode. The date row stays below it. Thanks to Hanspeter Jochmann (#120).
- **Clock and date styles in one sheet.** A single Clock/Date Style row opens Clock and Date tabs side by side; picking a style keeps the sheet open so you can set the other right away.
- **Date Row tab.** In Edit Mode, the date row options (date, battery, weather, notifications, notification origin, icons) moved to their own tab, and Date Format sits next to Clock Format.
- Clock Format, Date Format and Notification Origin now open a list to choose from, with an explanation for the notification origin. Row icons is now a switch.
- **Clock & Date styles.** Pick the clock and date together from previews. In Edit Mode they are one item with one sheet and one alignment. Existing clock and date settings convert automatically, keeping date format, battery, weather and notifications.
- **Date row switches.** Show Date, Show Battery, Show Weather and Show Notifications each have their own switch.
- **Date Style.** None, One line, Two lines (the date on its own line, the rest smaller underneath) or Next Event, for any plain clock.
- **Hide the clock or date.** No clock shows only the date. Date Style None hides the date.
- **Next Event date style.** Shows your next calendar event under the date instead of battery, weather and notifications.
- **Alignment in every Edit Mode sheet.** The clock and date, apps and bottom widget sheets each have their own alignment row.
- **Options explain why they are off.** Seconds, Second clock, Date Style and Date Alignment stay visible and say which clock styles they need.
- **Matrix clock shows only the time**, with the date row underneath like the other plain clocks.
- **Clock sizes that fit.** Picking a clock style or a theme sets a size that stays clear of your home apps. You can still make it bigger.
- **Second clock uses real time zones.** Pick a city instead of an hour offset. Existing offsets move to the closest city.
- **Show seconds** on the Default, Box and Horizontal clocks, meant for OLED/LCD screens.
- **Hide Icons** removes the charging, weather and notification icons from the date row.

### Gestures
- **Gesture actions split.** inkOS screens and inkOS functions (Search, E-ink Refresh, Brightness, Previous/Next Page) now have separate tabs in the action picker.
- **Gesture cards.** The Gestures page shows cards instead of text rows: one chevron for a short swipe and two for a long swipe, and icons for double tap, clock, date and quote taps, with the assigned action under each. Tap a card to change it.
- **Short Swipe Zone.** When short swipe up or down turns pages, page turns can be limited to swipes that start in the apps area, so swipes on the clock, widgets or near the screen edges don't flip pages. Whole Screen stays the default.
- **Short and long swipes are separate gestures.** Each direction has its own short and long swipe action. Existing setups are migrated.
- **New actions:** Next Page, Previous Page and Screensaver. Double tap can now open an app.
- **Bottom Swipe Deadzone.** Ignores page swipes that start at the bottom edge, so the system home gesture no longer turns pages.

### Notifications
- **Android as a notification count source.** The home count can use everything in the system notification shade, alongside SimpleTray, Letters and Hub.
- **Notification access recovers** when the system drops it, as happens on some e-ink phones like HiBreak.
- **Missed call notifications on Mudita Kompakt**, which does not post them itself.
- **Hide the SimpleTray brightness slider**, for devices where it does not work.

### Look & Feel
- **Simpler Fonts page.** One row per element (Settings, Apps, Clock, Date, Quote, Label Notifications, Letters title and body) shows its font, size and weight. Tapping it opens one sheet with all of them, plus drawer size and app name type for Apps.
- **Reset to default on every slider.** Sliders inside Edit Mode sheets (app size and gap, column gap, apps and pages, widget height and margins, offsets) now have the same reset button as the slider dialogs. Gesture and Key Mapper action pickers also have a reset button that restores that slot's default action.
- **Wallpaper on every page.** App Drawer, Recents, SimpleTray, Hub and Letters can show the wallpaper, each with its own visibility.
- **Text Shadow.** A soft shadow in your background colour behind text, for readability over a wallpaper. Works with any text colour, in light and dark mode.
- **Underline highlight style.** Draws a line under the selected item instead of a filled shape.
- **Mesh theme** with a generated colour wallpaper in both light and dark mode, and the **Lato Medium** font.
- **Wallpaper categories.** The wallpaper page opens on square previews of Your photos, Halftone, Geometric, Mesh, Patterns and Others. Halftone has a single Halfdots wallpaper that follows the theme in light and dark mode.
- **The color editor opens on the tab for the current mode**, Dark in dark mode and Light in light mode.
- The Building, Liberty, SF and Urban wallpapers were removed. The Journal theme now uses Japan.
- **Patterns.** Six colourful wallpapers (Confetti, Tiles, Hills, Arcs, Stripes and Polka) in colours matched to your theme, dark enough for white text in dark mode and pastel in light mode.
- **UI Scale in Edit Mode**, above Presets and Theme mode, in the same order as Settings. The Edit Mode row is now called Presets, as in Settings, and Home Layout sits under the widget alignment.
- **Mesh wallpaper generator.** Soft mesh gradients of neighbouring colours, such as violet, indigo and blue, matched to your theme colour, dark over a near-black base and pastel in light mode. Generate makes six new variations, and Apply lets you add light grain.
- **Your photos.** The last 8 photos you picked are kept for reuse. Long-press one to delete it.
- **Pill shape on more themes**, including Classic. Terminal and Typer stay rounded.
- **Indigo and Coast use Archivo.**
- **Archivo font**, a variable font with weights from 100 to 900. **Public Sans**, **Zalando Sans Expanded**, **Vollkorn**, **Manrope** and **Space Grotesk** are now variable too.
- **Font weight for variable fonts.** Apps, clock, date, widget, label notifications and Letters each get a Weight setting in Typography when their font is variable, including variable fonts you import.
- **Text hierarchy with variable fonts.** Titles in sheets, settings, Recents, Widgets, the drawer and Letters are drawn heavier, settings labels and notification titles a step heavier, and descriptions and artist names lighter. Song titles stand out from artists in the music widgets. Fonts with a single weight stay at that weight, with no fake bold.
- **Themes can set more**, including date size and format, weather, wallpaper visibility and Text Shadow. Every theme now uses a bold clock when its font has weights.
- **Guide in the Quick Menu**, and an updated Guide: long swipes, double tap, holding 1 for Search, tapping a number key to dial, keypad search, all bottom widgets, Edit Mode, presets and wallpapers, folders, the Widgets page and screen time.

### Startup
- **No blank home screen on launch.** Home is drawn with your settings on the first frame instead of redrawing a moment later.
- **The drawer opens populated.** The app list and icons are cached on disk instead of rebuilt on every launch.
- **The wallpaper is kept in memory** instead of being decoded every time you return home.

### Localization
- **14 languages** with a language picker in Settings.
- **Dutch.** New Nederlands translation, started by Rudi Timmermans.
- **App names follow your phone's language**, not inkOS's.
- **A-Z filter works in every script.** Non-Latin app names are filed under a Latin letter.
- **Right-to-left support.** In Arabic and Hebrew, D-pad left/right follows the screen, and clipped Arabic text is fixed.
- **Recents header follows the drawer alignment**, and the language list no longer fills the screen.

### Fixes
- **Auto media widget no longer appears for old paused players** after install or restart. It shows once something plays, and stays while paused after that. Swiping on it to skip only works while music is playing, so a swipe can't stop a paused player and hide the widget.
- D-pad left and right now keep opening the dialer and camera after upgrading, when the long swipes were set to Open App with no app picked.
- Clocks no longer shift sideways as digits change, including the dual clock with seconds. Digits keep a fixed width in every font.
- Media widget cover now updates when the track changes, without leaving the home screen.
- Theme presets now reset dual columns, the home layout, weather, date size and format, and the media widget style, instead of keeping your previous choice.
- The last app in the drawer could be cut in half, after a theme preset or in Edit Favorites, Hidden Apps and folders.
- Edit Mode sliders, permission prompts and links now match Settings.
- The drawer could show an outdated list after several quick changes.
- Restoring a backup could crash the home screen.
- The Split, Horizontal and Round clocks showed the battery and date even when they were turned off.
- Theme and font changes apply without restarting the launcher.
- With the theme set to System, every light/dark switch is followed, not only the first.
- Unhiding an app shows it in the drawer again without a restart.
- The charging and notification icons are the same size, and no stray dot appears when the battery is hidden.
- Music controls work with players like Transistor.
- Page gestures no longer vibrate when there is no page to turn to.
- No doubled Phone and Messages badges on Mudita Kompakt when another dialer or SMS app is the default.
- Crash fixes: work profile toggle, Samsung notifications on Android 16, Edit Mode sheets, the widget picker, the home screen widget, tray permission requests, Wallpaper Browse without a gallery app, and switching apps with many apps installed.
- Hide Nav Bar works on Android 10 and below.
- The clock updates exactly on the minute instead of lagging up to a minute behind.
- Turning off Search settings hides settings results in drawer search.
- The brightness slider controls the HiBreak frontlight (experimental, needs the HiBreak patching service).
- The SimpleTray brightness slider no longer sticks at zero on D-pad.
- The underline highlight is no longer cut off on the last row, and bottom sheets have even highlight padding.
- Android widgets resize properly, since inkOS now reports their size.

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
