# Shell — blueprint

**Authoritative spec for this app.** Read this before `images/` or `web-resources.md`.

Agents implement pages, layout, and interactions exactly as described here. Screenshots in `images/` are visual aids only — they do not override this file.

The shell combines four always-on overlays (status bar, navigation bar, toast notifications, volume HUD) behind one Settings-style app. Overlay *behavior* (tray, bars, toasts, HUD) is specified per module in Pages 3–6; Pages 1–2 are the app chrome around them.

## Pages

### Page 1 — Root `settings` pivot

- Layout: `MetroPivot` with app title `shell`, pivots `settings` | `permissions`. Page 1 is a list of `MetroListItem` rows (76dp, title + value subtitle): **status bar**, **navigation bar**, **notifications**, **volume**
- Row subtitle: `on` / `off` from the module's master toggle; **navigation bar** shows `needs 3-button navigation` when Android is in gesture / 2-button mode
- Interactions: tap a row → list staggers out (`MetroListPivotController.requestExit`), then the module page opens via `MetroSubpageHost` (page pivot enter / exit). Back returns to the root pivot
- Same row height, stagger, and typography as the Settings app system list

### Page 2 — Root `permissions` pivot

- Layout: intro paragraph, accent summary (`All permissions granted.` / `N of M permissions granted.`), accent section label **required**, then one block per permission: `MetroToggleSwitch` with the permission title and a secondary-colour one-line explanation; accent section label **optional** for the extras
- Required rows: **Display over other apps**, **Accessibility service**, **Notification access**, **Phone state**, **Bluetooth** (API 31+ only)
- Optional rows: **Write secure settings** (tapping while off runs `pm grant` through Shizuku; if Shizuku isn't ready it asks for permission or shows a `MetroMessageDialog` pointing at the Shizuku row), **Shizuku** (text reflects not installed / not running / needs permission / ready)
- Toggle state mirrors the real grant. Toggling on opens the matching Android page or runtime prompt; toggling an already-granted system permission opens the page where it can be revoked. Runtime permissions the user permanently denied fall back to the app-details page
- Grants refresh on activity resume and on Shizuku binder / permission callbacks

### Missing-permission toast (all module pages)

- Any settings change on any module page — toggle, ListPicker, button — shows a `MetroToastHost` toast `Permissions missing. Settings may not work.` while **any required permission is not granted**. Optional permissions never trigger it
- The change is still saved. Overlays turn on later through `ShellOverlays.syncEnabled` once overlay + accessibility are granted (activity resume, accessibility connect, boot)

### Page 3 — Status bar page

Overlay surfaces (tray states) and the status bar settings page:

#### Status bar — Collapsed tray

- Layout: WP **32dp** content band across the top; **rightmost layout icon** (usually clock) trailing-aligned, plus any **spacers after that icon** (with their group padding); every other group hidden
- Coverage: the overlay window is sized to the **full system status-bar inset height** (status bar / notch / hole-punch), so no part of the Android bar peeks through below the WP band. Content is vertically centered within that height; the WP band is never shorter than 32dp.
- Background: opaque theme color (or translucent/hidden per app request)
- Interactions: tap anywhere on tray, or going home / Start, expands the indicator row; **swipe down** opens the Android notification shade and hides the Metro tray while that shade is open

#### Status bar — Expanded tray

- Layout: same height; all enabled layout groups **freely justified** across the tray (`SpaceBetween`). Network cluster, Wi-Fi, mute, … stay as fixed groups
- Indicator order L→R (default): cellular + data label, Wi-Fi, mute (when ringer volume is 0), notification app (cycles), Wi-Fi hotspot, Bluetooth audio (headset/speaker), battery, clock
- Interactions: icons drop in one-by-one from above (**200ms**/icon, **90ms** stagger, **left → right**); hold **3s / 5s / 10s** or **Never** (setup **Hide icons after** ListPicker; WP default **5000ms**); timed options exit upward one-by-one (same L→R order) until only the rightmost icon remains
- Cellular bars, data label, Wi-Fi arcs, mute (ringer volume 0), hotspot, Bluetooth audio, notification apps, and battery use live device telemetry when their icons-tab toggle is on

#### Status bar — Progress tray state

- Layout: collapsed or expanded tray with accent indeterminate spinner left of clock row
- Interactions: shell or app requests progress via service intent; clears when operation completes

#### Status bar — Settings page

- **Layout:** Fixed `STATUS BAR` app overline + pivot tabs `customise` | `icons` (do not scroll). **customise** scrollable body: master **Show status bar** toggle + **Statusbar background** / **Hide icons after** ListPickers + **24-hour clock** / **Show battery percentage** toggles + **configure statusbar** border button (subtitle: Add spacers, move icons around.) + **preview** tray **icons** scrollable body: toggles for Network, Wi-Fi, Silent, Notification icons, Wi-Fi hotspot, Bluetooth audio, Battery + bottom **preview** glyph strip (order: network bars, network type, Wi-Fi, silent, notification app, hotspot, Bluetooth audio, battery, clock). **configure** subpage: centered tray preview with accent drag thumbs sticking out under each enabled icon / spacer; drag thumbs to reorder; **add spacer** / **add tiny spacer** border buttons at the bottom (subtitle: You can use spacers to cover the notch and active mic areas.; spacers after the last icon stay after auto-hide; only blocked when another spacer would fold the tray); tap a spacer thumb to remove it. Multiple spacers allowed.
- **Navigation:** Shell root → `status bar` row.
- **Interactions:** The master toggle starts/stops the overlay FGS once overlay + accessibility are granted (permissions pivot). Boot respects the same flag. Phone state enables the mobile network label, notification access cycles active notification app icons, Bluetooth connect picks headset vs speaker glyph — all granted from the shell `permissions` pivot.

### Page 4 — Navigation bar page

- Layout: `MetroSettingsHeader` (`navigation bar`), master **Navigation bar** `MetroToggleSwitch` (disabled unless Android is in 3-button navigation), a `Navbar background` `MetroListPicker` (Default black background / Match app background / Show accent color), then a live **preview** of the bar (`NavbarWithSystemChrome`)
- When Android is not in 3-button mode: section title + body explaining that the bar only works with 3-button navigation, and an **open system navigation settings** `MetroBorderButton`
- Master toggle starts / stops the overlay; the preference sticks even while permissions are missing

Overlay surfaces:

#### Navigation bar — Default navigation bar

- Layout: full-width bottom strip, **48dp** tall, theme-colored background
- Keys left → center → right: **Back** (chevron), **Start** (four-pane Windows logo), **Search** (magnifier)
- Icons monochrome: white on dark bar, black on light bar; no circular outlines on soft keys
- Background from setup **Navbar background** ListPicker (default black / match app / accent)
- Navigation: overlay service draws above all apps; setup activity grants overlay + accessibility permissions
- Immersive / fullscreen: hide via `MetroNavBar.requestFullscreen` or when Android navigation bars are hidden; rotate slides the bar out and back in from the new bottom

#### Navigation bar — Hidden bar (swipe reveal)

- Layout: **6dp** reveal strip at bottom edge when bar is hidden
- Interactions: swipe up on strip or tap strip to restore full 48dp bar; swipe up on visible bar hides it
- Background: same theme color at ~85% opacity on reveal strip

### Page 5 — Notifications page

- Layout: `MetroSettingsHeader` (`notifications`), master **Show notifications** toggle, **toast timeout** `MetroListPicker` (3 / 5 / 10 seconds, default 5), **Two-row view** toggle, **Dynamic toast background color** toggle, **show test toast** `MetroBorderButton` (enabled when the toggle is on and overlay + accessibility + notification access are granted)

Overlay surfaces:

#### Notifications — Toast banner

- Layout: full-width fill band from the top of the screen (tray inset + banner) — **system accent** by default, or the notifying app’s Start tile / icon background when setup **Dynamic toast background color** is on. The whole band flips as one tile behind an opaque matching Metro tray so the pivot is not offset to the safe inset; icon/text sit only in the banner below the tray. Reference: `images/toast.png`.
  - **Square app logo** on the left (manifest / package icon, never a payload image)
  - **Message copy** contrast text next to the icon (`MetroColors.tileContentColor` on the fill):
    - Group chats: **conversation / group name on the top row always** (from MessagingStyle `EXTRA_CONVERSATION_TITLE` when distinct from the sender). Below that:
      - Default: single-line `sender: message`
      - Optional **Two-row view**: `title` then `description`
    - Non-group: default single-line `sender: message`; optional two-row stacks title over description. Each line ellipsizes; banner height grows with row count (1–3).
- Navigation: tap launches the notifying app via the notification content intent.
- Interactions: auto-dismiss after the setup **toast timeout** (3 / 5 / 10 seconds, default **5 seconds**); **swipe right** dismisses the banner. One toast at a time; a new peek replaces the current banner.
- Do not show for ongoing/FGS, shell packages, or active-call notifications.
- Android notification **groups**: allow the alerting post (often the group summary). Debounce identical copy in the same group burst so child + summary do not double-peek; newer content replaces the banner.
- Listener connect re-delivers every shade notification — mark actives as seen so past posts do not replay as toasts; only new / updated peeks raise a banner.
- Motion: **perspective 3D tile flip** enter (`rotationX` 90° → 0°, `JumpListFlipMs` 300ms ease-out, camera distance from banner width so the bar reads as a trapezoid not a squash). Exit is the same flip in reverse (0° → 90°), then the overlay window is removed. Timeout, tap, and swipe-right all use that reverse flip.

#### Notifications — Settings page notes

- Opened from the shell root or from Settings → `notifications` (deep link). Does not live inside Settings.
- Master **Show notifications** toggle (grants live on the `permissions` pivot)
- Overlay FGS runs when the toggle is on; the WindowManager view is attached only while a toast is visible
- Metro status tray stays visible over the shell activity (normal app window; not ignored as foreground)
- **toast timeout** ListPicker — 3 seconds / 5 seconds / 10 seconds (default 5). Uses `MetroListPicker`, not a Material menu
- **Two-row view** toggle — off by default (`title: description` on one line); when on, distinct title/body stack on two rows
- **Dynamic toast background color** toggle — off by default (system accent); when on, toast + tray shell fill use the notifying app’s tile / icon background
- **show test toast** (enabled when the toggle is on and grants are in place) raises a sample banner so the overlay can be checked without a real notification

### Page 6 — Volume page

- Layout: `MetroSettingsHeader` (`volume`), master **Show volume controls** `MetroToggleSwitch`, explanatory body copy, and — when on — a `Ready. Press Volume Up or Down…` line

Overlay surfaces:

#### Volume — Volume HUD collapsed

- Trigger: hardware Volume Up / Down (consumed by this app’s accessibility key filter)
- Placement: overlay window pinned at y=0; charcoal panel sits below the status-bar / cutout inset. Metro tray tints opaque charcoal (not transparent) so tray + HUD read as one band without exposing the system status bar.
- Layout (L→R): large white zero-padded level `NN`, muted gray `/max`, stream label, far-right **down** chevron
- Stream labels (exact): `Ringer + Notifications` (max **10**), `Media + Apps` (max **30**), or `Call volume` (max **10**) while in-call
- Default stream: in-call → call; else if media is active → media; else → ringer
- Auto-dismiss: **2500ms** after last rocker / touch
- Interactions: rockers adjust the active stream (hold continues stepping after ~400ms); tap strip or chevron → expand
- Show / hide motion: top-anchored height wipe creeping in from 0 and out to 0, **200ms** ease-out (`VolumeHudSpec.SHOW_HIDE_MS` / `MetroTransitions.PageEasing`); overlay window is removed only after the hide wipe finishes
- Expand / collapse motion: top-anchored height wipe, **200ms** ease-out (`VolumeHudSpec.EXPAND_COLLAPSE_MS` / `MetroTransitions.PageEasing`); overlay window height snaps at boundaries (not per-frame)

#### Volume — Volume HUD music transport (default while playing)

- When an active music session is present (not in-call, not expanded), the **default** rocker view is the WP8.1 Universal Volume Control instead of the thin strip
- Layout (top → bottom):
  1. Same volume header as collapsed: `NN/30 Media + Apps` + down chevron (tap expands to dual sliders)
  2. Left-aligned circular **Previous / Play-Pause / Next** (`MetroMediaTransportButton`, white ring)
  3. Track **title** (white SemiBold 18sp) + **artist** (same size/color, Light weight), left-aligned
- Transport actions reset the auto-dismiss timer; play shows when paused
- Session sources: suite Music via Media3 `SessionToken` (no extra grant); other music apps via optional notification-listener → `MediaSessionManager`
- Height: `VolumeHudSpec.MUSIC_TRANSPORT_HEIGHT_DP` (168); expand still opens Page 2 dual sliders

#### Volume — Volume HUD expanded

- Dual rows (non-call), **fixed order** (never swap when the other stream becomes active):
  1. **Ringer + Notifications** — header `NN` (large white) `/10` (muted) + gray label; next row: **bell** mute icon **left of** continuous accent slider (0–10)
  2. **Media + Apps** — same pattern with note icon + slider (0–30)
- Actions row: muted-speaker glyph + **SILENT MODE ON** (accent) / **SILENT MODE OFF** (white); gear + **SOUND SETTINGS** (white, opens system sound settings)
- Silent mode ON (one tap): accent highlight + set **all** stream levels to 0 (ringer / media / call); OFF restores prior levels
- Smaller **up** chevron below the actions row, right-aligned (not inline with the actions)
- In-call expanded: single **Call volume** slider only (0–10)
- Mute: tapping the stream icon sets that stream to 0 (or restores the previous level)
- Always dark charcoal chrome, independent of light Start
- Sliders use `MetroBarStepSlider` (solid fill, no tick notches)
- Collapse motion: same 200ms top-anchored height wipe as expand

## System behavior

### Status bar

| Signal | Behavior |
|--------|----------|
| Clock | Updates on minute boundary without layout jump. Default `h:mm` (12-hour, no AM/PM); customise **24-hour clock** switches to `H:mm` |
| Battery percent | Customise **Show battery percentage** draws `N%` right of the battery glyph (off by default; WP kept percent in Action Center) |
| Theme | Observe `com.metro.system.THEME_CHANGED` |
| Visibility | Apps request opaque / translucent (0.5) / hidden modes via `metro-system-sdk` API; fullscreen surfaces use `MetroStatusBarFullscreenEffect` / `requestFullscreen` |
| Immersive | When Android status bars are hidden (API 30+), the Metro tray creeps out like `MODE_HIDDEN` |
| Overlay | `SYSTEM_ALERT_WINDOW` foreground service, hosted as a `TYPE_ACCESSIBILITY_OVERLAY` so it draws above the native status bar |
| Battery | Real `ACTION_BATTERY_CHANGED` telemetry; glyph fills proportionally (red ≤20%, foreground above). While charging: solid two-prong plug with a black edge stroke interrupts the casing — head at the top gap, cord ending at the bottom casing line |
| Cellular | Real `SignalStrength` level (`0..4`) mapped to four filled bars; data label from telephony display info |
| Wi-Fi | Real `WifiManager` RSSI mapped to three arcs (`0..3`); icon hidden when Wi-Fi is off/disconnected |
| Mute | Shown after Wi-Fi when `STREAM_RING` volume is 0 (speaker + X glyph); participates in expand/collapse stagger |
| Notification app | Cycles active notification package icons (notification listener); icons-tab toggle |
| Wi-Fi hotspot | Soft-AP / tethered hotspot glyph when active; icons-tab toggle |
| Bluetooth audio | Headset or speaker glyph when BT A2DP/SCO is connected; icons-tab toggle |
| Coverage | Window height = system status-bar inset (incl. cutout), so the Android bar is fully covered |
| Side insets | Physical left/right padding from cutout + waterfall + top rounded-corner chords; when Android privacy dots appear near the clock, the clock animates a small end nudge left (200ms, opaque tray — dots paint on top) |
| Notification shade | Swipe down on the tray opens the Android notification shade; the Metro overlay hides while the shade is open (accessibility overlay would otherwise paint on top of SystemUI) |

### Navigation bar

| Key | Action |
|-----|--------|
| Back (tap) | `AccessibilityService.performGlobalAction(BACK)` when enabled; never backspace in text fields |
| Back (long press) | `AccessibilityService.performGlobalAction(RECENTS)` — recent apps |
| Start | Launch `com.metro.launcher` Start/home activity |
| Search (tap) | Open Google Search (`android.search.action.GLOBAL_SEARCH` on Google app, then web-search fallbacks) |
| Search (long press) | Launch Google Gemini (`com.google.android.apps.bard`) |
| Theme | Observe `com.metro.system.THEME_CHANGED`; redraw within one frame |

### Notifications

| Signal | Behavior |
|--------|----------|
| Overlay | `SYSTEM_ALERT_WINDOW` FGS, hosted as `TYPE_ACCESSIBILITY_OVERLAY` when a11y connected |
| Window lifetime | Attach only while a toast is visible; never an always-on hit target |
| Heads-up | While FGS is running, set `heads_up_notifications_enabled=0` (restore on stop) |
| Theme | Observe `THEME_CHANGED` |
| Tray | Setup keeps the Metro tray visible. Toast attaches at y=0 first; then Metro tray tints opaque fill (accent or dynamic tile bg) + rehosts above so the full band flips behind the glyphs. Tray fill morphs away with the exit flip. |

### Volume

| Signal | Behavior |
|--------|----------|
| Master toggle | Setup **Show volume controls** starts/stops the overlay FGS; boot respects the same flag |
| Overlay | `SYSTEM_ALERT_WINDOW` FGS, hosted as `TYPE_ACCESSIBILITY_OVERLAY` when a11y connected |
| Keys | When enabled, `FLAG_REQUEST_FILTER_KEY_EVENTS` consumes volume rockers (suppresses Android stock HUD); when off, rockers fall through |
| Lock / AOD | May present over an awake lock screen; never over display-off or AOD/doze — rockers fall through and any attached overlay is removed on screen-off |
| Theme | Observe `THEME_CHANGED` for accent on sliders / silent-mode ON |
| Scales | WP display scales map proportionally onto `STREAM_RING` / `STREAM_MUSIC` / `STREAM_VOICE_CALL`; WP ticks stay source of truth across coarse Android maxima |

## Images

| Image | Page | Notes |
|-------|------|-------|
| `statusbar_collapsed_dark.png` | Status bar — collapsed tray | Clock-only resting state |
| `statusbar_expanded_dark.png` | Status bar — expanded tray | Full indicator row |
| `statusbar_progress_dark.png` | Status bar — progress tray | Missing, see known-gaps |
| `navbar_default_dark.png` | Navigation bar — default | Three-key black bar |
| `navbar_hidden_dark.png` | Navigation bar — hidden | Missing, see known-gaps |
| `notifications_toast_dark_magenta.png` | Notifications — toast | Icon + one truncated line |
| `notifications_logo_tile_dark_cyan.png` | Notifications — logo tile workaround | App glyph treatment only |
| `volume_collapsed_ringer_dark_cyan.jpg` | Volume — collapsed | `07/10 Ringer + Notifications` |
| `volume_collapsed_media_dark_cyan.jpg` | Volume — collapsed | `15/30 Media + Apps` |
| `volume_music_transport_dark.png` | Volume — music transport | Media volume + prev/pause/next + title/artist |
| _Shell root_ / _permissions_ | Pages 1–2 | Missing, see known-gaps (use the Settings app captures) |

## Out of scope (v1)

- Privileged OEM carrier internals beyond app-level `SignalStrength` / Wi-Fi RSSI
- Action Center / notification shade / toast banners
- Quick settings metaphors
- Per-app custom key layouts
- Haptic profiles beyond default Android feedback
- Action Center / notification shade / quick actions
- Driving or hiding the status tray (beyond toast shell-fill)
- Lock-screen toast
- OEM skins that ignore `heads_up_notifications_enabled`
- Headphone / Bluetooth accessory-specific volume rows
- Metro Settings → ringtones+sounds deep-link (SOUND SETTINGS opens Android sound settings for now)
