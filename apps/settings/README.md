# Settings

**Package:** `com.metro.settings`  
**Tier:** 2

## Status

Implemented — Settings root with `system` | `applications` pivot (all launchable user + system apps; in-Settings app detail with toggles/open/uninstall), start+theme (accent colour + font + icon pack + Start background choose photo + show more columns + compact layout), accent picker (20 WP8 colours), ease of access (10-step text size), brightness, storage sense, connected apps (gallery / music live-tile package lists + gallery live-tile albums + conversation apps), hidden apps (multi-select packages omitted from the launcher app list), navigation bar / status bar / notifications / volume / lock screen (launch shell setup apps), keyboard (launches `com.metro.keyboard`), and about (WP8.1 more info device details; Software = metro-os alpha-3). Hosts `content://com.metro.system` preferences provider.

## App role

This app recreates the WP8.1 **Settings** experience and is the authoritative owner of system preference writes for metro-os. It controls accent color, font scale, and surfaces a small set of system pages (brightness, storage, about).

## Build gate

- Toolkits verified
- Tier 0 shell passes verify
- Shared preference contract in `metro-system-sdk` understood before UI work

## Screen inventory

See [`references/guides/blueprint.md`](references/guides/blueprint.md).

| Screen | Status |
|--------|--------|
| Settings root (`system` \| `applications` pivot) | Done |
| applications list | Done (all launchable user + system apps) |
| application detail | Done (info, background/notifications toggles, open, uninstall) |
| start+theme | Done (accent colour + font + icon pack + Start background + show more columns + compact layout) |
| Accent colour picker | Done (20 official) |
| ease of access (text size) | Done |
| brightness | Done (`WRITE_SETTINGS` when granted) |
| storage sense | Done — usage bar + open files → `com.metro.files` |
| navigation bar | Done (opens the `com.metro.shell` navigation bar page) |
| status bar | Done (opens the `com.metro.shell` status bar page) |
| notifications | Done (opens the `com.metro.shell` notifications page) |
| volume | Done (opens the `com.metro.shell` volume page) |
| lock screen | Done (launches `com.metro.lockscreen` setup) |
| keyboard | Done (launches `com.metro.keyboard` settings) |
| connected apps | Done (gallery / music live tiles + conversation apps) |
| gallery apps / music apps | Done (apps corner list + multi-select picker; music default live-tile style ListPicker; gallery also selects live-tile albums) |
| about / more info | Done (device information; Software = metro-os alpha-3) |

## System functions and contracts

### Preference ownership

- This app owns writes to `MetroPreferences` and exports `MetroSystemPreferencesProvider` (`com.metro.system`)
- Other apps read via ContentResolver + observe `THEME_CHANGED`

### Broadcast contract

- Broadcast `THEME_CHANGED` on every relevant preference change (`theme_mode`, `accent_color`, `font_scale`)

### Official setting keys

- `theme_mode`
- `accent_color` (official palette hex)
- `font_scale` (10 discrete steps, 0.625–1.6, default 1.0)
- `connected_gallery_apps` (comma-separated packages; null → suite defaults)
- `connected_gallery_albums` (comma-separated MediaStore bucket IDs; empty → no photos on gallery live tiles)
- `connected_music_apps` (comma-separated packages; null → suite defaults)
- `music_live_tile_style` (`presentation` / `compact` / `spacious`; default compact)

## Commands

```bash
cd apps/settings

./gradlew :app:assembleDebug
./gradlew :app:installDebug
./gradlew :app:test
./gradlew :app:connectedDebugAndroidTest

# From repo root
../../scripts/verify-app.sh settings
```

## Agent entrypoint

[`AGENTS.md`](AGENTS.md)

## Platform exceptions

| WP8.1 behavior | Android limitation | Compromise |
|----------------|-------------------|------------|
| True OS-level ownership of all system visuals | App-layer suite on Android | Settings owns metro-os shared prefs + broadcasts; Android system chrome outside suite remains out of scope |
| Full system settings list | Large OEM surface | v1 implements personalization + brightness, storage, shell setup launches, keyboard, about + applications pivot |
| Applications hubs (IE, photos+camera, …) live inside Settings | Suite apps lack per-app hubs | Shared application detail page for every launchable package |
| OS notification / background kill for other packages | Privileged AppOps | Toggles store metro-os `metro_app_policy` prefs; suite enforcement when agents exist |
| Uninstall is MessageBox then done (no stock UI) | Ordinary sideload installs still need the stock confirm step (no `DELETE_PACKAGES`) | `MetroMessageDialog` → `MetroPackageUninstaller` (silent when privileged; else PackageInstaller confirm) → `MetroToast` on success |
| start+theme Background ListPicker | Deferred | Theme stays dark (`theme_mode` default); UI matches Accent colour combo only |
| Icon packs on Start | WP8.1 had no third-party icon packs | Settings → start+theme Icon pack ListPicker drills into `MetroIconPackPickerScreen`; launcher applies via `MetroIconPacks` / `appfilter.xml` |
| Icon packs on Start | WP8.1 had no third-party icon packs | Settings → start+theme Icon pack ListPicker drills into `MetroIconPackPickerScreen`; launcher applies via `MetroIconPacks` / `appfilter.xml` |
| Brightness write | Needs `WRITE_SETTINGS` app-op | Write `Settings.System` directly; grant via `adb shell appops set com.metro.settings WRITE_SETTINGS allow` |
| Never open Android Settings from Metro Settings | Permission grant UIs are system activities | No in-app “open settings” buttons; grant permissions out-of-band (adb / privileged install). Gallery albums use the runtime photos permission dialog only (not Android Settings). |
| Gallery live tile showed all MediaStore photos | User wants album-scoped tiles | Settings → Gallery apps → Albums writes `connected_gallery_albums`; launcher filters to those buckets only |
| Settings → keyboard inside system Settings hub | Keyboard is a separate suite APK | Root `keyboard` row launches `com.metro.keyboard` (not Android Settings) |
| Settings → navigation bar / status bar / notifications / volume / lock screen | Overlay + accessibility grants live in the shell app (permissions pivot) | Root rows deep-link into `com.metro.shell` pages (`navbar` / `statusbar` / `notifications` / `volume`); lock screen launches `com.metro.lockscreen` (not Android Settings) |
| About IMEI / MAC / SIM ID | Need telephony / Wi-Fi MAC permissions | Omitted; more info shows Build.* and storage fields without privileged identifiers |
| ease of access Text size has 7 steps (0.85–1.6) | Modern panels are far denser than a 4.5" WVGA Lumia, so 0.85 is still large | Slider keeps the 7 WP8.1 steps and prepends 0.625 / 0.7 / 0.775 at the same 0.075 spacing (10 total, default 1.0 unchanged) |

## Agent postmortem

_None._
