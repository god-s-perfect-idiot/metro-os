# Shell

**Package:** `com.metro.shell`  
**Tier:** 0

One app for every always-on WP8.1 shell overlay: **status bar** (system tray), **navigation bar**
(soft keys), **notifications** (toast banners) and **volume** (rocker HUD). The lock screen stays
its own app (`com.metro.lockscreen`).

This app replaces the four former packages `com.metro.statusbar`, `com.metro.navbar`,
`com.metro.notifications` and `com.metro.volume`. Their intent actions
(`com.metro.statusbar.action.*`, `com.metro.navbar.action.*`) are unchanged, but the receivers now
live in `com.metro.shell`, so `MetroStatusBar.PACKAGE` / `MetroNavBar.PACKAGE` point here.

## Status

**Implemented.** One accessibility service and one notification listener power all four overlays,
so the user grants each permission once.

### UX

The root is a Settings-style pivot (`MetroPivot`, app title `shell`):

| Pivot | Content |
|-------|---------|
| `settings` | Four `MetroListItem` rows — **status bar**, **navigation bar**, **notifications**, **volume** — each with an on/off subtitle (navigation bar shows *needs 3-button navigation* in gesture mode). Tapping a row staggers the list out and drills into that module's settings page via `MetroSubpageHost`. The status bar page keeps its own `customise \| icons` pivot and **configure statusbar** drill-in. |
| `permissions` | Combined permissions menu: one `MetroToggleSwitch` row per grant with a one-line explanation, a *N of M permissions granted* summary, and the optional extras (`WRITE_SECURE_SETTINGS`, Shizuku). |

Permission toggles mirror the real grant. Switching one on opens the matching Android page
(overlay, accessibility, notification access) or runtime prompt (phone state, Bluetooth;
permanently denied → app details). `WRITE_SECURE_SETTINGS` is granted through Shizuku (`pm grant`); without Shizuku a dialog explains why. Shizuku
walks install → start → allow.

**Missing-permission toast.** Every settings change on every module page calls
`LocalShellSettingChanged`. While any *required* permission is missing, the shell shows a WP toast
(`MetroToastController`): *Permissions missing. Settings may not work.* The change itself is still
saved; overlays whose master toggle is on start as soon as the grants land
(`ShellOverlays.syncEnabled` runs on activity resume, accessibility connect and boot).

Required: overlay, accessibility, notification access, phone state, Bluetooth (API 31+).
Optional (never trigger the toast): `WRITE_SECURE_SETTINGS`, Shizuku.

### Deep links

Other apps open a page with `Intent(...)` for `com.metro.shell` and the string extra
`com.metro.shell.extra.PAGE` = `statusbar` \| `navbar` \| `notifications` \| `volume` \|
`permissions`. Settings → status bar / navigation bar / notifications / volume use this.

### Architecture

| Piece | Role |
|-------|------|
| `ShellAccessibilityService` | The only accessibility service. Delegates to `StatusBarChromeHost`, `NavbarChromeHost`, `VolumeKeyHost`; hosts toast overlay windows through `TYPE_ACCESSIBILITY_OVERLAY`. |
| `ShellNotificationListenerService` | The only notification listener: toast source, tray notification glyphs, media sessions for volume transport, heads-up suppression. |
| `StatusBarOverlayService`, `NavbarOverlayService`, `NotificationsOverlayService`, `VolumeOverlayService` | Foreground (`specialUse`) services, one per module, each gated by its own master toggle. |
| `ShellOverlays.syncEnabled` | Starts every enabled overlay once overlay + accessibility are granted. |
| `ShellBootReceiver`, `ShellThemeChangeReceiver` | Boot restart and `THEME_CHANGED`. |
| `ShellPermissions` | Single source for every grant: state, system page, runtime permission. |
| `ui/` (`ShellApp`, `ShellRootScreen`, `ShellPermissionsPage`) | Root pivot, routing, toast guard. Module pages live next to their module (`statusbar/StatusBarSettingsPage`, `navbar/NavbarSettingsPage`, …). |

Resources are prefixed per module (`sb_`, `nav_`, `ntf_`, `vol_`) to avoid collisions.

## Reference and golden expectations

- `references/guides/blueprint.md` is authoritative; images are in `references/images/` (prefixed
  per module); gaps in `references/known-gaps.md`.
- Golden screenshots: `screenshots/golden/` (do not update without human approval).

## Commands

```bash
cd apps/shell

./gradlew :app:assembleDebug
./gradlew :app:installDebug
./gradlew :app:test

# From repo root
../../scripts/verify-app.sh shell
../../scripts/run-app.sh shell --verify
```

## Agent entrypoint

[`AGENTS.md`](AGENTS.md)

---

The sections below are the per-module implementation briefs carried over from the four former
apps. "Setup screen" there means that module's page inside the Shell.

## Module — Status bar

### Status

**Implemented** — renders the WP8.1 system tray on top of the Android status bar: collapsed
rightmost-icon only (usually clock), tap/home staggered indicator reveal (drop from above L→R,
3/5/10s hold or Never, exit upward until only the rightmost remains), freely justified icon groups
across the full tray width, minute-boundary clock ticks (`ACTION_TIME_TICK` / time / timezone /
screen-on, with a Handler backup realigned on those events), indeterminate progress affordance, and
per-app opaque/translucent/hidden modes. Battery is real device telemetry (`ACTION_BATTERY_CHANGED`)
with proportional fill (red at ≤20%, foreground above). While charging, a solid two-prong plug with
a black edge stroke interrupts the casing (head at the top gap, cord ending at the bottom line).
Cellular bars use `SignalStrength` (`0..4` → four filled bars); the data label uses telephony
display info; Wi-Fi arcs use `WifiManager` RSSI (`0..3` bands, icon hidden when disconnected). When
ringer volume (`STREAM_RING`) is 0, a mute glyph (speaker + X) appears after Wi-Fi and joins the
expand/collapse stagger.

The status bar page is a two-tab pivot (**customise** | **icons**). **customise** holds the
master toggle, a **system status bar** Shizuku section, ListPickers, **24-hour clock** and
**Show battery percentage** toggles, then a live **preview**; **icons** holds per-glyph toggles (Network, Wi-Fi, Silent, Notification icons, Wi-Fi
hotspot, Bluetooth audio, Battery) and a static **preview** strip in tray order. **Show status bar** starts and stops the overlay. **system status bar** nudges the user to
install / start / authorize [Shizuku](https://shizuku.rikka.app/download/); when Shizuku is ready,
**Hide system status bar** clears Android SystemUI icons under the Metro tray via a privileged
UserService (`cmd statusbar send-disable-flag system-icons clock notification-icons`). Turning that
toggle off (or turning **Show status bar** off) restores SystemUI with `send-disable-flag none` —
the preference is not cleared until restore succeeds so a failed restore can be retried. Boot and
overlay start re-apply hide when the preference is on and Shizuku is already running. Do **not** use
`policy_control immersive.status=*` (that would report status bars hidden and creep the Metro tray
away). **Statusbar background** (`MetroListPicker`) chooses **Default black background** (solid
black tray; default), **Match app background** (Metro suite apps stay black; other apps use the
launcher icon’s tile brand color — adaptive background — with glyphs flipped for contrast), **Show
accent color** (always the system accent), or **Transparent** (no tray fill; glyphs float over the
content behind the status bar, with light/dark glyph contrast from the system theme). **Hide icons
after** (`MetroListPicker`) chooses the expanded-indicator hold: 3, 5, or 10 seconds, or **Never**
(stay expanded; WP default 5s). **24-hour clock** (`MetroToggleSwitch`) switches tray digits from
`h:mm` to `H:mm`. **Show battery percentage** (`MetroToggleSwitch`) draws a whole-number `N%`
label right of the battery glyph (off by default). **configure statusbar** opens **configure**: a
centered live-looking tray preview with accent drag thumbs sticking out under each enabled icon
(and any spacers).
Drag thumbs to rearrange; **add spacer** / **add tiny spacer** at the bottom insert blank slots
(40dp / 16dp; multiple allowed; tap a spacer thumb to remove). Spacers after the last icon stay
visible when icons auto-hide. Subtext: *You can use spacers to cover the notch and active mic
areas.* Layout order and spacers persist and drive the live overlay.
Boot
auto-starts only when that toggle is on and permissions are granted. Per-app tray styling goes
through `MetroStatusBar` in `metro-system-sdk`.

#### Permissions

Grants live on the Shell **permissions** pivot (overlay, accessibility, phone state, notification
access, Bluetooth, optional Shizuku). The **Show status bar** master toggle starts/stops the
overlay; Off restores SystemUI icons if they were hidden via Shizuku and blocks boot / contract
revive. **Shizuku** (optional): install / start / allow from the permissions pivot, then **Hide
system status bar** on the status bar page clears SystemUI icons. Toggle Off restores them
(requires Shizuku still running). Re-enable SystemUI before uninstalling the shell if icons were
hidden.

The accessibility service is **mandatory for visibility**: a plain `TYPE_APPLICATION_OVERLAY` window
is always layered *below* the system status bar (window layer ~111000 vs the system bar's ~151000),
so the tray would be painted behind it and stay invisible. The tray is therefore hosted as a
`TYPE_ACCESSIBILITY_OVERLAY` (layer ~311000) when the accessibility service is connected, which is
the only non-root way to draw the Metro tray *over* the Android status bar. This mirrors how the
navbar covers the system navigation bar. Without the accessibility service the overlay falls back to
the app-overlay layer and is hidden behind the system status bar (the historical "Start does
nothing" symptom).

#### Inter-app contract (`metro-system-sdk`)

Other Metro apps drive the tray through `com.metro.system.MetroStatusBar` — no classpath dependency
on this module. Requests are broadcasts targeted at the tray's exported `StatusBarRequestReceiver`:

```kotlin
MetroStatusBar.requestProgress(context, visible = true)        // show the indeterminate affordance
MetroStatusBar.requestVisibility(context, MetroStatusBar.MODE_TRANSLUCENT) // 0.5 opacity
MetroStatusBar.requestFullscreen(context, fullscreen = true)  // hide for fullscreen surfaces
MetroStatusBar.requestExpand(context)                           // reveal indicators (home / Start)
MetroStatusBar.requestRefresh(context)                          // re-read theme/accent
```

Fullscreen Compose surfaces should call `MetroStatusBarFullscreenEffect(active = true)` from
`metro-ui-android` (hides Metro tray + Android status bars; restores on dispose). Going home /
Start also restores a hidden tray via `requestExpand`.

### App role

This module recreates the WP8.1 **system tray** on Android: the compact tray line, tap-to-expand
indicator reveal, clock surface, temporary progress indication, and per-app tray visibility.
It does not host Action Center, toasts, or a notification shade.

### Surface inventory


#### 1. Collapsed tray

- Default resting state
- Rightmost layout icon (usually clock) trailing-aligned, plus any spacers after that icon (with group padding); all other groups hidden
- Overlay window is sized to the full system status-bar inset (incl. notch/cutout) so the Android bar is fully covered
- Horizontal padding uses physical safe edges: display-cutout / waterfall insets and top rounded-corner chords (API 31+) — so icons are not clipped on heavily rounded screens
- When Android privacy dots (camera / mic / location) appear near the trailing edge, content animates a small end nudge left (200ms); the tray stays opaque and the system dots paint on top
- Expected reference: `references/images/statusbar_collapsed_dark.png`

#### 2. Expanded tray

- Triggered by tap on tray or returning home / Start
- All enabled groups freely justify across the tray (`SpaceBetween`)
- Indicators drop in one-by-one from above, left → right
- Hold fully visible for 3, 5, or 10 seconds (setup ListPicker; default 5s), or **Never** (stay expanded); timed options then exit upward one-by-one (same L→R order) until only the rightmost remains
- Expected reference: `references/images/statusbar_expanded_dark.png`

#### 3. Progress tray state

- Used during longer-running shell-visible operations
- Shows indeterminate accent spinner/progress affordance in tray
- Should coexist with theme and indicator rules rather than replace the tray design entirely
- Expected reference: `references/images/statusbar_progress_dark.png`

### System functions and contracts


#### Overlay architecture

- Must be implemented as an always-available shell overlay/service, not embedded inside a consumer app
- Candidate Android strategies: overlay window with `SYSTEM_ALERT_WINDOW`, accessibility-driven shell overlay, or other documented shell-safe approach
- Pick one implementation path and record the reason in future architecture notes before deep implementation

#### Time and indicator state

- Clock updates every minute with zero visible layout jump
- Default layout order L→R: network (cellular + data), Wi-Fi, mute, notifications, hotspot, Bluetooth audio, battery, clock — freely justified across the tray
- Cellular bars, data label, Wi-Fi arcs, and battery use device telemetry

#### Theme and app integration

- Read foreground/background style from `MetroPreferences`
- Support opaque, translucent, or hidden tray request modes per app contract
- Observe `THEME_CHANGED` and redraw within one frame

#### Progress and app requests

- Long operations may request a tray progress state
- Any API for per-app tray styling should live in `metro-system-sdk`, not in direct app imports

### UI and interaction guardrails

- Height: `32dp`
- Default visual priority: rightmost layout icon stays; everything else tucked away until expand
- Expand animation: staggered drop from above, **200ms**/icon, **90ms** L→R stagger
- Collapse animation: staggered exit upward, same L→R timing, until only the rightmost remains
- Auto-collapse hold: **3s / 5s / 10s** after enter finishes, or **Never** (setup ListPicker; default **5000ms**)
- Device rotate: slide out, then slide in from the new top (200ms each)
- Swipe down opens the Android notification shade; Metro tray hides until the shade closes
- No Material status bar styling, dropdown shade affordances, cards, or quick settings metaphors
- Avoid oversized icons; keep glyphs minimal and monochrome per theme
- Respect WP8.1 chrome opacity behavior when translucent mode is requested

### Data and state model

- Maintain a small in-memory tray state object: visibility mode, expanded/collapsed state, theme snapshot, indicator snapshot, progress state, last interaction time
- Auto-collapse timer should be shell-owned and cancelable on repeated interactions
- Keep indicator logic decoupled from rendering so static-v1 and dynamic-future sources can swap cleanly

### Primary implementation order

1. Choose overlay/service architecture
2. Render collapsed tray with clock and theme support
3. Implement tap-to-expand and auto-collapse timing
4. Add indicator ordering and placeholder indicator sources
5. Add tray progress state
6. Add per-app visibility/translucency requests via `metro-system-sdk`

### Test-critical user flows

1. Tray renders at boot/app launch in collapsed state (rightmost icon only)
2. Tap or home expands indicators (staggered L→R drop) and auto-collapses after the configured hold (default 5s)
3. Theme change updates tray colors without restart
4. Minute boundary updates clock correctly
5. Progress request shows and clears progress state predictably
6. Hidden/translucent tray modes honor app requests; fullscreen surfaces creep the tray away
7. Swipe down opens the system notification shade and hides the Metro tray until the shade closes
8. Immersive system-bar hide (API 30+) creeps the Metro tray away until bars return

### Reference and golden expectations

- `references/images/statusbar_collapsed_dark.png`
- `references/images/statusbar_expanded_dark.png`
- `references/images/statusbar_progress_dark.png`
- `screenshots/golden/collapsed_dark_blue.png`
- `screenshots/golden/expanded_dark_blue.png`

If the underlying assets are absent in the repo, preserve these canonical filenames for future references and screenshot tests.

### Platform exceptions

| WP8.1 behavior | Android limitation | Compromise |
|----------------|-------------------|------------|
| Real carrier/radio signal behavior mirrors system internals | Android app-level access to all shell telemetry can be restricted or OEM-specific | Cellular bars (`SignalStrength` level), data label (telephony display info), Wi-Fi arcs (`WifiManager` RSSI), mute (`STREAM_RING` volume 0), hotspot (soft-AP reflection / tether), Bluetooth audio (`AudioManager` + optional `BLUETOOTH_CONNECT` class), notification apps (notification listener cycle), and battery (`ACTION_BATTERY_CHANGED`) use real telemetry when icons-tab toggles allow them. Unused stub glyphs (call forwarding, roaming, quiet hours, driving, location) remain out of the expanded row. Tray layout and timing are exact. |
| Status bar is a true system-reserved region | An installed app can only overlay via `SYSTEM_ALERT_WINDOW`, which is layered below the system status bar | The tray is hosted as a `TYPE_ACCESSIBILITY_OVERLAY` (via `ShellAccessibilityService`) so it draws above the system status bar; requires enabling the accessibility service. Falls back to `TYPE_APPLICATION_OVERLAY` (hidden behind the system bar) when not enabled. |
| System status bar icons fully removed | Normal apps cannot disable SystemUI; `policy_control immersive.status=*` would hide WindowInsets status bars and creep the Metro tray | Optional Shizuku UserService runs `cmd statusbar send-disable-flag system-icons clock notification-icons`; restore with `none`. Setup UI nudges install / start / allow. OEM may ignore flags; privacy dots can still paint on top. |
| Action Center owns the top chrome while open | Metro Action Center is out of scope; Android's notification shade still expands under the a11y overlay | Swipe-down opens the system shade via `GLOBAL_ACTION_NOTIFICATIONS`; the tray hides for the shade lifetime (detected via interactive windows / shade class names). |
| Fullscreen apps hide SystemTray | Accessibility overlay would stay above immersive content | Apps call `MetroStatusBarFullscreenEffect` / `requestFullscreen`; shell also creeps away when `WindowInsets` reports status bars hidden (API 30+). |
| Transparent tray glyphs match content under the bar | Metro theme dark/light is unrelated to third-party page fill; cannot read live pixels without screenshots | Transparent mode resolves contrast from the foreground app’s theme: `windowLightStatusBar`, opaque `statusBarColor` / page background, `isLightTheme`, then package night-mode config; falls back to Metro theme. No screenshots. Edge-to-edge apps that lie in theme attrs may still mismatch. |


## Module — Navigation bar

### Status

**Implemented** — overlay service, WP8.1 three-key navigation bar UI, theme/background modes,
fullscreen hide, rotation creep, back/start/search wiring, swipe hide/reveal. Requires overlay +
accessibility permissions on device and Android **3-button** navigation.

The navigation bar page’s **Navigation bar** master toggle starts and stops the overlay. **Navbar
background** (`MetroListPicker`) chooses **Default black background** (solid black bar; default),
**Match app background** (Metro suite apps stay black; other apps use the launcher icon’s tile
brand color — adaptive background — with glyphs flipped for contrast), or **Show accent color**
(always the system accent from Settings). On device rotate the bar slides out and back in from the
new bottom of the screen.

#### Inter-app contract (`metro-system-sdk`)

Other Metro apps drive the bar through `com.metro.system.MetroNavBar` — no classpath dependency on
this module:

```kotlin
MetroNavBar.requestFullscreen(context, fullscreen = true)  // hide for fullscreen surfaces
MetroNavBar.requestVisibility(context, MetroNavBar.MODE_HIDDEN)
MetroNavBar.requestRefresh(context)                        // re-read theme / background mode
```

Fullscreen Compose surfaces should call `MetroStatusBarFullscreenEffect(active = true)` from
`metro-ui-android` (hides Metro tray + soft keys + Android system bars; restores on dispose).

### App role

This module recreates the WP8.1 **navigation bar** on Android: Back, Start, and Search keys in a Metro-styled bottom bar with theme-driven color, hide/show gestures, and system-shell semantics.

The navbar must feel like Windows Phone navigation chrome, not Android gesture navigation with a themed skin. The app’s main responsibility is behavioral consistency across Metro apps, especially for Back and Start semantics.

### Surface inventory


#### 1. Default navigation bar

- Three keys: Back, Start, Search
- Theme-colored or preference-driven background
- White icons on dark backgrounds, black icons on light backgrounds
- Expected reference: `references/images/navbar_default_dark.png`

#### 2. Hidden bar state

- Swipe-up reveal / hide behavior where platform support allows
- Hidden state must be reversible and predictable
- Expected reference: `references/images/navbar_hidden_dark.png`

### System functions and contracts


#### Search behavior

- Search (tap) opens Google Search on the device
- Search (long press) launches Google Gemini when installed
- Falls back to web search / assist intent when Google apps are absent

#### Back behavior

- Back (tap) navigates within current app page stack first, then exits app
- Back (long press) opens recent apps via accessibility global action
- Must never turn into a text-field backspace affordance

#### Start behavior

- Start always returns to `com.metro.launcher`
- This should work as a shell action rather than merely launching a random activity

#### Theme / background behavior

- Setup ListPicker: default black / match app / show accent
- Show-accent mode reads `MetroPreferences.accent_color` (suite accent), not a separate nav override
- Observe `THEME_CHANGED` and redraw quickly

#### Fullscreen / rotation

- Contract `MODE_HIDDEN` or immersive navigation-bar hide creeps the bar off-screen
- Device rotate: slide out, then slide in from the new bottom (same creep tween as app bar)

#### Android implementation seam

- Candidate implementation paths called out by repo docs are overlay / accessibility-service style approaches
- Before implementation, explicitly choose and document:
  - how events are captured
  - how bar visibility is controlled
  - what OEM/device limitations apply

### UI and interaction guardrails

- Height: `48dp` by default unless a reference device profile justifies a taller chin
- Icons must be Metro glyphs, not Material icons
- No translucent gesture pill, no bottom sheet affordances, no nav rail behavior
- Pressed state should feel like WP chrome, not heavy Android ripple
- Hide/show gesture should be swipe-up based only where technically supported
- Keep the bar visually flat; no elevation cards or shadows

### Data and state model

- Persist user-selected background mode in app-local prefs
- Maintain current visibility mode, theme snapshot, and latest foreground app state if needed
- Do not let app-local code own global navbar state
- Require Android **3-button** system navigation before enabling the overlay; auto-disable (and clear `navBarEnabled`) if the user switches to gesture / 2-button navigation

### Primary implementation order

1. Choose overlay/accessibility architecture
2. Render static bar with correct theme and icons
3. Wire Start launch behavior
4. Wire Back dispatch semantics
5. Add Search contract stub
6. Add swipe hide/reveal behavior
7. Verify behavior across launcher and at least one Tier 1 app

### Test-critical user flows

1. Tap Start returns to launcher
2. Tap Back navigates correctly within an app and exits when stack ends
3. Tap Search opens Google Search
4. Long-press Back opens recent apps; long-press Search opens Gemini
5. Theme/nav color changes update the bar immediately
6. Swipe hide/reveal works or gracefully no-ops on unsupported profiles with documented exception
7. Fullscreen / immersive hide creeps the bar away; rotate slides out and back in

### Reference and golden expectations

- `references/images/navbar_hidden_dark.png`
- `screenshots/golden/bar_dark_blue.png`
- `screenshots/golden/bar_light_blue.png`

If reference files are not yet checked in, keep these filenames stable and document any temporary manual validation source.

### Platform exceptions

| WP8.1 behavior | Android limitation | Compromise |
|----------------|-------------------|------------|
| Soft keys always present as OS chrome | Android gesture / edge-to-edge navigation conflicts with a 48dp overlay and cuts off app content | Metro navbar activates only when system navigation is **3-button**; gesture / 2-button modes keep the overlay disabled and `navBarEnabled=false` so apps keep full height |
| System-level navbar injection behaves like OS chrome everywhere | Android implementations vary by OEM, permissions, and overlay capability | Ship the closest consistent shell overlay/accessibility implementation and document unsupported device classes |
| Cortana / Bing search | No Cortana on Android | Tap Search opens Google Search; long press opens Gemini |
| Fullscreen apps hide soft keys | Accessibility overlay would stay above immersive content | Apps call `MetroStatusBarFullscreenEffect` / `MetroNavBar.requestFullscreen`; shell also creeps away when `WindowInsets` reports navigation bars hidden (API 30+) |


## Module — Notifications

### Status

**Implemented** — WP8.1 toast overlay. High-importance Android notifications raise a
Metro toast banner instead of the stock heads-up. The overlay window is attached only while a
toast is visible (same attach/detach pattern as volume).

This module does **not** own the status tray, Action Center, or any shade. The tray belongs to
the status bar module and is not hidden, shown, or opened by the toast code.

### App role

Owns WP8.1 **toast banners** (replacing Android heads-up). Light shell overlay, like volume.

### Permissions

Overlay, accessibility and notification access come from the Shell **permissions** pivot.
`WRITE_SECURE_SETTINGS` (optional, granted via Shizuku or adb) suppresses AOSP heads-up via
`heads_up_notifications_enabled=0` (also granted by `install-shell.sh` / `deploy-suite.sh` /
`run-app.sh shell`).

The notifications page’s **Show notifications** master toggle starts and stops the overlay FGS and
immediately disables stock heads-up (`heads_up_notifications_enabled=0` + listener hints).
Boot auto-starts only when the toggle is on. Settings → **notifications** deep-links into this page. The Metro status tray stays visible over
the shell activity (it is a normal activity, not a toast overlay). **toast timeout** is a
ListPicker (3 / 5 / 10 seconds, default 5). **show test toast** raises a sample banner when
the toggle is on and overlay + accessibility are granted. **Two-row view** stacks title over
description instead of joining as `title: description`. **Dynamic toast background color**
(off by default) paints the toast band with the notifying app’s Start tile / icon background
instead of the system accent.

```bash
adb shell appops set com.metro.shell SYSTEM_ALERT_WINDOW allow
adb shell pm grant com.metro.shell android.permission.WRITE_SECURE_SETTINGS
```

### Surface inventory


#### 1. Toast

- Continuous fill band (system accent, or app tile bg when **Dynamic toast background color** is on): full tray-inset + banner flips behind an opaque matching Metro tray
- Square app logo + message copy with ellipsis; no clock (the tray already shows time)
  - Group chats: conversation name on top, then title/body
  - Default: single-line `sender: message`
  - Optional setup **Two-row view**: `title` over `description` on two rows (taller banner)
- Reference: `references/images/notifications_toast_dark_magenta.png`
- Auto-dismiss after 3 / 5 / 10 seconds (setup ListPicker; default 5s); swipe right dismisses the banner; tap opens the notifying app
- Enter/exit: perspective 3D tile flip (`rotationX` 90° → 0°, reverse on dismiss)

### Platform exceptions

| WP8.1 | Android | Compromise |
|-------|---------|------------|
| System toast peek | No public pre-peek API | `heads_up_notifications_enabled=0` + Metro toast overlay |
| Heads-up off on all OEMs | Samsung/MIUI may ignore the global setting | Documented; AOSP/emulator is the v1 target |
| Overlay vs Metro tray | Two a11y overlays have undefined z-order | Attach toast first, then raise Metro tray (opaque accent) above so the flip runs behind glyphs |
| VoIP / doorbell call UI | Cannot hijack WhatsApp/MyGate into Metro dialer | Detect call/alarm/FSI posts → briefly restore stock heads-up + fire `fullScreenIntent` |
| Group "N new messages" | Summary extras often lack body copy | Resolve MessagingStyle / newest group child / text lines before toasting |


## Module — Volume

### Status

**Implemented** — WP8.1 volume HUD overlay. Hardware Volume Up/Down (via
accessibility key filter) shows the charcoal collapsed strip; when music is playing the
default view is the Universal Volume Control (media level + prev/pause/next + title/artist).
Expand for dual sliders (ringer 0–10 / media 0–30), mute, silent mode, and sound settings.
In-call shows a single call volume slider.

### App role

Owns the WP8.1 **volume control overlay**. Volume key ownership and HUD lifecycle stay independent of the system tray (own overlay
service + `VolumeKeyHost` inside the shared accessibility service).

### Permissions

Overlay and accessibility come from the Shell **permissions** pivot (accessibility is required for
the volume key filter **and** `TYPE_ACCESSIBILITY_OVERLAY` hosting). Notification access is
optional for volume: it unlocks music transport for third-party players via
`MediaSessionManager`; suite Music works through a direct Media3 session bind without it.

The volume page’s **Show volume controls** master toggle starts and stops the overlay FGS.
Boot auto-starts only when the toggle is on. Off stops the overlay and lets volume rockers fall
through to Android’s stock HUD.

### Surface inventory


#### 1. Collapsed HUD

- `NN/max` + stream label + down chevron
- References: `references/images/volume_collapsed_ringer_dark_cyan.jpg`,
  `references/images/volume_collapsed_media_dark_cyan.jpg`

#### 1b. Music transport (default while playing)

- Media volume header + prev / play-pause / next + title / artist
- Reference: `references/images/volume_music_transport_dark.png`

#### 2. Expanded HUD

- Dual sliders + mute + silent mode / sound settings (or single call slider in-call)
- See `references/known-gaps.md` for missing expanded captures

### Platform exceptions

| WP8.1 | Android | Compromise |
|-------|---------|------------|
| System owns volume keys | Keys only filterable via a11y | Require Volume accessibility service |
| Native HUD never shows | Consuming keys suppresses it | Intentional **only while overlay FGS is running**; otherwise rockers fall through to the system so volume never bricks |
| Accessory-specific streams | Complex routing | v1: ringer / media / in-call only |
| Always-on system volume chrome | Empty overlay windows can steal input after crashes | HUD WindowManager view is attached only while visible |
| Accessibility overlay on AOD | `TYPE_ACCESSIBILITY_OVERLAY` can cover Always-On Display | Gate on fully awake display (`STATE_ON`); remove overlay on screen-off / doze; rockers fall through while asleep |
| Ringer/call UI is 0–10 | `AudioManager` maxima are often 5–7; some devices clamp absolute volume writes | Keep WP ticks as HUD source of truth while the rocker/HUD is driving; verify writes and nudge with `adjustStreamVolume` when needed |
| SMTC reads any music app | `MediaSessionManager` needs notification-listener in this package | Suite Music binds via Media3 `SessionToken`; optional Volume notification listener covers other players |


## Platform exceptions (shell-wide)

| WP8.1 behavior | Android limitation | Compromise |
|----------------|-------------------|------------|
| One shell, four overlays | Android asks each overlay-capable app for its own accessibility service and notification listener | A single `ShellAccessibilityService` / `ShellNotificationListenerService` powers all overlays; the permissions pivot is the only place the user grants anything |
| Settings change applies immediately | Overlays cannot start before overlay + accessibility are granted | The preference is saved; the overlay starts on the next sync and a toast warns while required permissions are missing |

(See each module's *Platform exceptions* above for module-specific compromises.)

## Agent postmortem

_None._
