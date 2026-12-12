# Agent instructions — Shell (`com.metro.shell`)

**Tier 0 — Metro Shell** | Read [`scope.md`](../../scope.md) and root [`AGENTS.md`](../../AGENTS.md) first.

## App role

One app for all always-on WP8.1 shell overlays: **status bar** (system tray), **navigation bar**
(soft keys), **notifications** (toast banners) and **volume** (rocker HUD). The lock screen stays a
separate app. Read [`README.md`](README.md) for the page inventory, architecture and the per-module
briefs; [`references/guides/blueprint.md`](references/guides/blueprint.md) is the page spec.

## Build phase gate

| Prerequisite | Required |
|--------------|----------|
| Toolkits verified | Yes |
| Launcher installed | Recommended for integrated testing |

## Screens / surfaces

| Surface | Behavior | Reference |
|---------|----------|-----------|
| Root `settings` pivot | List of the four modules with on/off subtitles; drills into each module page via `MetroSubpageHost` | `blueprint.md` § Page 1 |
| Root `permissions` pivot | Combined grants: overlay, accessibility, notification access, phone state, Bluetooth, optional `WRITE_SECURE_SETTINGS` / Shizuku | `blueprint.md` § Page 2 |
| Status bar page | pivot `customise` \| `icons` + **configure** drill-in | `blueprint.md` § Page 3 |
| Navigation bar page | master toggle, background ListPicker, live preview | `blueprint.md` § Page 4 |
| Notifications page | master toggle, timeout, two-row, dynamic background, test toast | `blueprint.md` § Page 5 |
| Volume page | master toggle | `blueprint.md` § Page 6 |

## Shell rules

- **One accessibility service, one notification listener.** Never add per-module services back.
  New overlay behavior goes into a `*ChromeHost` / overlay service and is wired from
  `ShellAccessibilityService`.
- **Every settings change calls `LocalShellSettingChanged.current()`** so the missing-permission
  toast shows. Never block the change itself.
- **Permissions live on the `permissions` pivot only.** Module pages must not carry their own
  grant buttons; add new grants to `ShellPermission` / `ShellPermissions`.
- Use `ShellOverlays.syncEnabled` (not ad-hoc `start`) to bring overlays up after grants.
- Module pages use the toolkit (`MetroListItem`, `MetroToggleSwitch`, `MetroListPicker`,
  `MetroSettingsHeader`, `MetroSubpageHost`, `MetroPivot`). No Material.
- Resource names are prefixed per module (`sb_`, `nav_`, `ntf_`, `vol_`) and `shell_` for the root.
- Intent action strings (`com.metro.statusbar.action.*`, `com.metro.navbar.action.*`) are public
  contract strings in `metro-system-sdk`; do not rename them.
- Deep links: string extra `com.metro.shell.extra.PAGE` (`statusbar` \| `navbar` \| `notifications` \| `volume` \| `permissions`).

## Verify

```bash
../../scripts/verify-app.sh shell
```

---

Per-module rules carried over from the four former apps follow. "Setup" there means that module's
page inside the Shell.

## Module — Status bar

### App role

WP8.1 **System Tray** overlay — clock, expandable status indicators, optional in-tray progress.
Runs as overlay service. Does not host Action Center, toasts, or a notification shade.

### Screens / surfaces

| Surface | Behavior | Reference |
|---------|----------|-----------|
| Collapsed tray | Rightmost layout icon (usually clock) + trailing spacers/padding, trailing-aligned | `references/images/statusbar_collapsed_dark.png` |
| Expanded tray | All icons freely justified across the tray; then collapse (default 5s; 3/5/10s/never from setup) | `references/images/statusbar_expanded_dark.png` |
| Progress state | Accent spinner in tray | `references/images/statusbar_progress_dark.png` |
| Setup | pivot `customise` \| `icons` (customise: toggles incl. 24h clock + battery % + preview + permissions; icons: glyph toggles + preview strip) | `blueprint.md` § Page 4 |
| Configure | Centered tray preview with drag thumbs; add spacer; reorder icons/spacers | `blueprint.md` § Page 4 |

### WP8.1 rules

- Height **32dp**; no Material status bar icons
- Indicator order L→R (default layout): cellular + data label, Wi-Fi, mute, notification app, hotspot, Bluetooth audio, battery, clock — freely justified across the tray (trailing spacers stay when collapsed)
- Tap tray / go home → indicators drop in L→R from above; hold **3s / 5s / 10s** or **Never** (setup ListPicker, default **5000ms**); exit upward L→R until only the rightmost icon remains
- Per-app: apps request opaque / translucent (0.5) / hidden via `metro-system-sdk` API; fullscreen surfaces use `MetroStatusBarFullscreenEffect`
- Immersive: when Android status bars are hidden, the Metro tray creeps away (same motion as `MODE_HIDDEN`)
- Transparent tray: glyph contrast from foreground app theme (`windowLightStatusBar`, opaque status/page colors, `isLightTheme`, package night mode) — not screenshots, not Metro dark/light alone, not icon brand color
- Icons-tab toggles gate which glyphs may appear; the rightmost layout icon is always shown when collapsed

### Primary flows

1. Master **Show status bar** toggle starts/stops the overlay (setup UI); boot respects the same flag. **system status bar** section nudges Shizuku setup; when Shizuku is ready, **Hide system status bar** clears SystemUI icons via privileged shell (`cmd statusbar send-disable-flag`) — toggling off (or stopping the Metro tray) must restore them. **Statusbar background** ListPicker chooses **Default black background** (solid black; default), **Match app background** (Metro suite → black; other apps → icon tile brand / adaptive background), **Show accent color** (always system accent), or **Transparent** (no tray fill; glyphs float over content). **Hide icons after** ListPicker sets the auto-collapse hold (3 / 5 / 10 seconds) or **Never** (indicators stay expanded). **24-hour clock** toggles `H:mm` vs `h:mm`. **Show battery percentage** draws `N%` right of the battery glyph. **configure statusbar** drills into **configure**: centered tray preview with accent thumbs under each icon/spacer to drag-reorder; **add spacer** / **add tiny spacer** at the bottom (hint: cover notch and active mic areas; trailing spacers stay after auto-hide). On device rotate the tray slides out and back in from the new top.
2. Overlay draws **above the system status bar** via `TYPE_ACCESSIBILITY_OVERLAY`
   (`ShellAccessibilityService`); falls back to `TYPE_APPLICATION_OVERLAY` (hidden behind the
   system bar) when the accessibility service is off. `SYSTEM_ALERT_WINDOW` alone is not enough —
   it is layered below the system status bar.
3. Clock updates every minute (`ACTION_TIME_TICK` / time / timezone / screen-on + Handler backup)
4. Tap tray or Start/home expands indicators (staggered drop); auto-collapse after hold
5. Swipe down on tray opens the Android notification shade; Metro overlay hides until the shade closes
6. Immersive / fullscreen apps hide the tray (contract `MODE_HIDDEN` or system status-bar hide)
7. `ThemeChangeReceiver` updates foreground colors

### Permissions

- `SYSTEM_ALERT_WINDOW` (overlay)
- Accessibility service (`BIND_ACCESSIBILITY_SERVICE`) — required to draw over the system status bar
- Foreground service type: `specialUse`
- Optional Shizuku (external app) — clears SystemUI status icons under the Metro tray; restore on toggle off

### Platform exceptions

| WP8.1 behavior | Android limitation | Compromise |
|----------------|-------------------|------------|
| True signal strength | Privileged OEM internals | App-level `SignalStrength` + `WifiManager` RSSI mapped to WP bar/arc counts |
| Action Center chrome while shade open | Metro Action Center out of scope; a11y overlay paints above SystemUI | Hide Metro tray while Android notification shade is open; swipe-down opens shade via `GLOBAL_ACTION_NOTIFICATIONS` |
| System status bar fully gone | Normal apps cannot disable SystemUI; immersive.status would also hide Metro tray via WindowInsets | Optional Shizuku path: `cmd statusbar send-disable-flag system-icons clock notification-icons`; restore with `none`. Never use `policy_control immersive.status`. OEM may ignore flags. |


## Module — Navigation bar

### App role

WP8.1 **soft key bar** — Back, Start, Search. Theme-colored 48dp bar; swipe-to-hide.

### Surfaces

| Surface | Reference |
|---------|-----------|
| Standard bar (3 keys) | `references/images/navbar_default_dark.png` |
| Hidden bar (swipe reveal) | `references/images/navbar_hidden_dark.png` |

### WP8.1 rules

- Keys: Back (chevron), Start (Windows logo), Search (magnifier)
- Height **48dp**; icons white on dark bar, black on light
- Background from setup **Navbar background** ListPicker (default black / match app / accent)
- **Back**: page stack → exit app; long-press → recent apps (never backspace in `TextField`)
- **Start**: `MetroIntents` → launcher Start screen
- **Search**: tap → Google Search; long-press → Gemini
- Swipe up from bottom: hide bar; swipe up again: show
- Per-app: apps request opaque / hidden via `metro-system-sdk` `MetroNavBar`; fullscreen surfaces use `MetroStatusBarFullscreenEffect`
- Immersive: when Android navigation bars are hidden, the Metro bar creeps away (same motion as `MODE_HIDDEN`)
- Overlay activates only when Android system navigation is **3-button** (gesture / edge-to-edge stays disabled)
- On device rotate the bar slides out and back in from the new bottom
- No Material navigation bar

### Primary flows

1. Master **Navigation bar** toggle starts/stops the overlay (setup UI). **Navbar background** ListPicker chooses **Default black background** (solid black; default), **Match app background** (Metro suite → black; other apps → icon tile brand / adaptive background), or **Show accent color** (always system accent). On device rotate the bar slides out and back in from the new bottom.
2. Back dispatches to foreground app's back handler via `metro-system-sdk`
3. Start launches `com.metro.launcher`
4. Theme change updates bar color
5. Bar hides/shows with swipe gesture
6. Immersive / fullscreen apps hide the bar (contract `MODE_HIDDEN` or system navigation-bar hide)

### Implementation options

Prefer `AccessibilityService` or `TYPE_NAVIGATION_BAR` overlay per `scope.md`. Document chosen approach in README.

### Platform exceptions

| WP8.1 behavior | Android limitation | Compromise |
|----------------|-------------------|------------|
| Soft keys always present | Gesture / edge-to-edge nav conflicts with overlay insets | Overlay usable only on Android **3-button** navigation |
| Hide nav bar on all devices | OEM variance | Document supported API levels |
| Fullscreen apps hide soft keys | Accessibility overlay would stay above immersive content | Apps call `MetroStatusBarFullscreenEffect` / `MetroNavBar.requestFullscreen`; shell also creeps away when `WindowInsets` reports navigation bars hidden (API 30+) |


## Module — Notifications

### App role

WP8.1 **toast banners** overlay. Replaces Android heads-up. Light shell app like volume — not
statusbar, and not Action Center.

### Surfaces

| Surface | Reference |
|---------|-----------|
| Toast banner | `references/images/notifications_toast_dark_magenta.png` |
| Setup | in-app grants + master toggle (opened from Settings → notifications) |

### WP8.1 rules

- Toast: accent fill by default (optional **Dynamic toast background color** uses the notifying app's Start tile / icon bg); square logo + message copy with ellipsis; group chats put conversation name on top; default single-line `sender: message` (or two-row when enabled); no clock (tray already shows time); 3/5/10s timeout (setup ListPicker, default 5s), swipe right to dismiss, tap to open
- Enter/exit: perspective 3D tile flip (`rotationX` 90° ↔ 0°, camera from banner width); exit is the reverse of enter
- Overlay at y=0; full accent band (tray inset + banner) flips behind an opaque matching Metro tray raised after attach
- Overlay window exists **only** while a toast is visible
- Setup activity is a normal app window — Metro tray stays visible over it (do not ignore `com.metro.shell` as foreground)
- Stock Android heads-up disabled while **Show notifications** is on
  (`heads_up_notifications_enabled=0` + listener hints; restore when toggle off)
- Critical interrupts (CATEGORY_CALL / ALARM, CallStyle, fullScreenIntent, FLAG_INSISTENT)
  temporarily restore stock heads-up and fire `fullScreenIntent` so WhatsApp calls and
  similar peeks are not swallowed
- Group peeks: resolve real MessagingStyle / child copy over "N new messages" summaries;
  debounce identical group-burst copy; suppress shade RemoteInput self-reply echoes;
  skip shade replay on listener connect
- No Action Center, no tray hide/show from setup, no shade contract

### Primary flows

1. Master **Show notifications** toggle starts/stops the overlay FGS
2. High-importance notification → toast at the top of the screen
3. Setup **toast timeout** ListPicker (3 / 5 / 10 seconds) and **show test toast** (toggle + grants required)
4. Setup **Two-row view** toggle stacks `title` / `description` instead of `title: description`
5. Setup **Dynamic toast background color** toggle fills the toast (and matching tray shell) with the app's tile bg instead of system accent
6. Theme broadcast refreshes accent / dark-light

### Platform exceptions

| WP8.1 behavior | Android limitation | Compromise |
|----------------|-------------------|------------|
| System owns toast peek | No public pre-peek hook | Disable AOSP heads-up via global setting + draw Metro toast |
| True trigger hijack | SystemUI posts HUNs internally | Listener + overlay, not a key filter |


## Module — Volume

### App role

WP8.1 **volume HUD** overlay — hardware rocker → collapsed/expanded charcoal panel with
ringer / media / call streams. Standalone shell app (not statusbar).

### Surfaces

| Surface | Reference |
|---------|-----------|
| Collapsed HUD | `references/images/volume_collapsed_*` |
| Music transport | `references/images/volume_music_transport_dark.png` |
| Expanded / in-call | `blueprint.md` § Page 2 + known-gaps |

### WP8.1 rules

- Always dark charcoal panel; accent-filled sliders
- Ringer **0–10**, media **0–30**, call **0–10**
- Auto-dismiss **2500ms** after last interaction
- While music plays, default rocker view is UVC (transport + metadata), not the thin strip
- Consume volume keys via a11y so Android’s stock HUD does not appear
- Hold rocker auto-steps (a11y often omits system key-repeat; timer in a11y service)
- Only consume rockers while the overlay FGS is running; otherwise fall through
- Never present the HUD while the display is off or in AOD/doze (awake lock screen is OK)
- Show / hide: top-anchored height wipe creep (`SHOW_HIDE_MS`); overlay window exists only while the HUD is visible or exiting
- Expand / collapse: same wipe family (`EXPAND_COLLAPSE_MS`)

### Primary flows

1. Master **Show volume controls** toggle starts/stops the overlay FGS (setup UI); boot respects the same flag
2. Overlay FGS + accessibility overlay host
3. Volume rockers → show / adjust HUD (only while master toggle is on and display is fully awake)
4. Music session active → default music-transport chrome; expand → dual sliders / silent mode + sound settings; in-call → call only
5. Theme broadcast refreshes accent

### Platform exceptions

| WP8.1 behavior | Android limitation | Compromise |
|----------------|-------------------|------------|
| System volume HUD | Keys need a11y filter | Consume rockers only while overlay FGS is running |
| Accessory streams | Complex routing | v1: ringer / media / in-call |
| Empty always-on overlay | Can steal input after faults | Attach WindowManager view only while HUD visible |
| Accessibility overlay on AOD | `TYPE_ACCESSIBILITY_OVERLAY` can draw over Always-On Display | Present only when display is `STATE_ON` + interactive; tear down on screen-off / doze |
| Ringer/call 0–10 | Stream max often 5–7; some OEMs clamp `setStreamVolume` | Keep WP ticks as HUD source of truth; verify/retry with `adjustStreamVolume`; skip re-sync on every rocker while HUD is up |
| SMTC for any player | `MediaSessionManager` needs this package’s notification listener | Suite Music via Media3 bind; optional NLS for others |


## Platform exceptions

See [`README.md`](README.md) § Platform exceptions (shell-wide and per module).
