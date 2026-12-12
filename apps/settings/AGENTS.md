# Agent instructions — Settings (`com.metro.settings`)

**Tier 2** | System settings — **writes** `MetroPreferences` and hosts `content://com.metro.system`. Reference: `references/guides/blueprint.md`.

Mirror WP8.1 settings: root `system` | `applications` pivot (all launchable apps + in-Settings app detail with toggles/uninstall), start+theme accent colour picker (20 WP8 colours) + chrome font ListPicker (Metro Noto / Source Sans 3 / Alegreya Sans) + icon pack drill-in picker (`MetroIconPackPickerScreen`) + Start background choose photo, ease of access text size (10-step: WP8.1's 7 plus three smaller steps), brightness, storage sense, connected apps (gallery / music live-tile package lists + music live-tile style ListPicker + gallery live-tile albums + conversation apps), hidden apps (multi-select packages omitted from the launcher app list), shell setup rows (deep-link into the `com.metro.shell` app's navbar / statusbar / notifications / volume page via the `com.metro.shell.extra.PAGE` extra; lock screen launches `com.metro.lockscreen`), keyboard (launch `com.metro.keyboard`), and about (more info device details). Never deep-link into the Android Settings app.

**Critical**: Broadcast `THEME_CHANGED` on every theme/accent/font change. Consumer apps use `MetroSystemTheme`.

Verify: `../../scripts/verify-app.sh settings`
