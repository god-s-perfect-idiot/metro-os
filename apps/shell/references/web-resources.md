# Shell — web resources

Curated links for how this app should look and behave on Windows Phone 8.1.

One `##` section per screen or feature. Use archive.org / Wikimedia mirrors when originals disappear.

## Shell root and permissions

| Resource | URL | Notes |
|----------|-----|-------|
| Settings app captures | [`apps/settings/references/`](../../settings/references/README.md) | The shell root reuses the Settings system list (76dp rows, title + value subtitle, staggered pivot) — no separate WP8.1 capture exists for the Shell app, which is a metro-os construct |
| WP8.1 UI Design and Interaction Guide | https://learn.microsoft.com/en-us/previous-versions/windows/apps/hh202915(v=win.10) | Pivot, list, and toggle-switch behavior |
| scope.md — this app | [`scope.md`](../../../scope.md) | Repo source of truth |

## Status bar

### General

| Resource | URL | Notes |
|----------|-----|-------|
| WP8.1 UI Design and Interaction Guide | https://learn.microsoft.com/en-us/previous-versions/windows/apps/hh202915(v=win.10) | System tray and status indicators |
| First look at Windows Phone — Status bar | https://learn.microsoft.com/en-us/previous-versions/windows/apps/hh202905(v=vs.105) | Authoritative status-bar behavior + indicator order |
| Essential graphics, visual indicators, and notifications | https://learn.microsoft.com/en-us/previous-versions/windows/apps/hh202884(v=vs.105) | Progress indicators + status bar |
| scope.md — this app | [`scope.md`](../../../scope.md) | Repo source of truth |

### Collapsed tray (resting state)

| Resource | URL | Notes |
|----------|-----|-------|
| First look at Windows Phone | https://learn.microsoft.com/en-us/previous-versions/windows/apps/hh202905(v=vs.105) | "By default, only the system clock is always visible." Clock is right-aligned. |
| WP8.1 Settings (Einstellungen) capture | https://commons.wikimedia.org/wiki/File:Windows_Phone_8.1_Update_2_Einstellungen.png | Dark theme page with clock-only resting tray (public domain, Armin2208) |

### Expanded tray (tap to reveal indicators)

| Resource | URL | Notes |
|----------|-----|-------|
| First look at Windows Phone | https://learn.microsoft.com/en-us/previous-versions/windows/apps/hh202905(v=vs.105) | "If a user taps in the Status Bar area, all other relevant indicators slide into view for approximately eight seconds before sliding out of view." |
| WP8.1 Action Center (Benachrichtigungszentrale) capture | https://commons.wikimedia.org/wiki/File:Windows_Phone_8.1_Benachrichtigungszentrale.png | Full expanded tray: L→R signal/data/Wi-Fi, R battery glyph + clock with battery % below (public domain, Armin2208) |

#### Authoritative WP8.1 indicator order (left → right)

Per Microsoft (`hh202905`): signal strength, data connection, call forwarding, roaming,
wireless-network (Wi-Fi) signal, Bluetooth, ringer mode, input status, battery power level,
system clock. This project's `blueprint.md` uses the simplified v1 subset
(cellular + data label, Wi-Fi; battery + clock on the right) — blueprint is authoritative here.

### Progress tray state

| Resource | URL | Notes |
|----------|-----|-------|
| Essential graphics & indicators (Progress) | https://learn.microsoft.com/en-us/previous-versions/windows/apps/hh202884(v=vs.105) | Indeterminate `StatusBarProgressIndicator` (sweeping accent dots) sits in the tray during long ops |
| StatusBar / ProgressIndicator API | https://learn.microsoft.com/en-us/uwp/api/windows.ui.viewmanagement.statusbar | `ProgressIndicator.ShowAsync()` — indeterminate accent affordance |

### Background / opacity behavior

| Resource | URL | Notes |
|----------|-----|-------|
| Differences between StatusBar and SystemTray | https://visuallylocated.azurewebsites.net/post/2014/04/07/Differences-between-the-new-StatusBar-in-Windows-Phone-XAML-Apps-and-the-SystemTray.aspx | Opaque vs translucent; `BackgroundOpacity`; foreground/background color control |


## Navigation bar

| Resource | URL | Notes |
|----------|-----|-------|
| WP8.1 UI Design and Interaction Guide | https://learn.microsoft.com/en-us/previous-versions/windows/apps/hh202915(v=win.10) | System chrome and soft keys |

## Notifications (toast banner)


| Source | URL | What it specifies |
|--------|-----|-------------------|
| Toast notification overview (Windows Runtime) | https://learn.microsoft.com/en-us/previous-versions/windows/apps/hh779727(v=win.10) | Phone toast at top of screen; tap / dismiss / ignore; no buttons |
| Toast template catalog | https://learn.microsoft.com/en-us/previous-versions/windows/apps/hh761494(v=win.10) | Phone renders ToastText02 variant + Square 150 logo, no payload image |
| UX interactions — toast | https://learn.microsoft.com/en-us/previous-versions/windows/apps/hh202884(v=vs.105) | Opaque accent bar, app icon, bold title + subtitle, ~10s |
| Toast ↔ Action Center | https://nokiapoweruser.com/this-is-how-toast-notifications-action-centre-interact-in-windows-phone-8-1/ | Tap / ignore / swipe-right dismiss (Action Center itself is out of scope for this app) |


## Volume HUD


| Resource | URL | Notes |
|----------|-----|-------|
| Windows Experience Blog — personalize sounds | https://blogs.windows.com/windowsexperience/2014/06/19/4-ways-to-personalize-the-sounds-on-your-windows-phone/ | Separate ringer vs media; mute; vibrate |
| Thurrott — custom volume settings | https://www.thurrott.com/mobile/windows-phone/3675/windows-phone-tip-master-the-custom-volume-settings | Scales 0–10 / 0–30; VIBRATE; caret |
| Windows Central hands-on (archive) | https://web.archive.org/web/20141109073408/http://www.windowscentral.com/independent-volume-control-finally-comes-windows-phone-81-we-go-hands | Collapsed/expanded behavior |
| Collapsed ringer capture (archive) | https://web.archive.org/web/20160103233320im_/http://www.windowscentral.com/sites/wpcentral.com/files/styles/large/public/field/image/2014/04/wp81_volume_controls_lede.jpg | `07/10 Ringer + Notifications` |
| Collapsed media capture (archive) | https://web.archive.org/web/20160103233320im_/http://www.windowscentral.com/sites/wpcentral.com/files/styles/larger_wm_brw/public/field/image/2014/04/wp_81_volume.jpg | `15/30 Media + Apps` |
| SystemMediaTransportControls / UVC | https://blogs.windows.com/windowsdeveloper/2016/01/13/the-basics-of-background-audio/ | Volume rocker music transport + metadata |


## Reference images

| File | Source | License |
|------|--------|---------|
| `images/statusbar_expanded_dark.png` | Wikimedia Commons — Windows Phone 8.1 Benachrichtigungszentrale.png (Armin2208) | Public domain |
| `images/statusbar_collapsed_dark.png` | Wikimedia Commons — Windows Phone 8.1 Update 2 Einstellungen.png (Armin2208) | Public domain |
| `images/navbar_default_dark.png` | WP8.1 three-key navigation bar capture (carried over from the former navbar app) | Reference use |
| `images/notifications_toast_dark_magenta.png` | User-provided WP8.1 toast capture (Facebook, magenta accent). Clock in the capture is the system tray — do not duplicate it on the toast. | Reference use |
| `images/notifications_logo_tile_dark_cyan.png` | Microsoft WP8.1 Action Center marketing capture (user-provided); app-glyph treatment only | Reference use |
| `images/volume_collapsed_ringer_dark_cyan.jpg` | Windows Central WP8.1 volume lede (archive.org) | Reference use |
| `images/volume_collapsed_media_dark_cyan.jpg` | Windows Central WP8.1 volume media shot (archive.org) | Reference use |
| `images/volume_music_transport_dark.png` | Device capture — music transport default HUD | Reference use |
| `images/statusbar_example.png`, `images/statusbar_image.png` | Developer sketches carried over from the former status bar app | Reference use |
