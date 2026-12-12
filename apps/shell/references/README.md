# Shell — reference materials

Visual and behavioral source material for implementing this app to WP8.1 fidelity.

Agents must read this folder **before** changing UI in `apps/shell/`. Read `guides/blueprint.md`
first; images are visual aids only. The shell merges the former status bar, navigation bar,
notifications and volume apps, so images are prefixed with their module.

## Folder layout

```
references/
├── README.md           # This file — screen index and usage rules
├── web-resources.md    # Curated web guides, docs, and video links (one section per module)
├── known-gaps.md       # Pages without a WP8.1 capture + workarounds
├── images/             # WP8.1 screenshots: <module>_<screen>_<theme>_<accent>.<ext>
└── guides/blueprint.md # Authoritative page spec
```

## Reading order

1. `guides/blueprint.md`
2. `web-resources.md`
3. `images/`
4. `known-gaps.md`

## Screens

| Screen | Image | Notes |
|--------|-------|-------|
| Root `settings` / `permissions` pivots | _missing — see [`known-gaps.md`](known-gaps.md)_ | Settings-style list and toggle rows |
| Status bar — collapsed tray | `images/statusbar_collapsed_dark.png` | Clock right-aligned; dark WP8.1 page (Settings) resting tray |
| Status bar — expanded tray | `images/statusbar_expanded_dark.png` | Full indicator row + battery glyph/clock |
| Status bar — progress tray | _missing — see [`known-gaps.md`](known-gaps.md)_ | Accent indeterminate progress in tray |
| Navigation bar — default | `images/navbar_default_dark.png` | Back / Start / Search on black theme bar |
| Navigation bar — hidden | _missing — see [`known-gaps.md`](known-gaps.md)_ | Swipe-up reveal strip |
| Notifications — toast banner | `images/notifications_toast_dark_magenta.png` | Square icon + one truncated line. Clock in the capture is tray chrome — omit it |
| Notifications — logo tile (workaround) | `images/notifications_logo_tile_dark_cyan.png` | App glyph treatment; shade chrome is out of scope |
| Volume — collapsed (ringer) | `images/volume_collapsed_ringer_dark_cyan.jpg` | `07/10 Ringer + Notifications` + ↓ |
| Volume — collapsed (media) | `images/volume_collapsed_media_dark_cyan.jpg` | `15/30 Media + Apps` + ↓ |
| Volume — music transport | `images/volume_music_transport_dark.png` | Media volume + prev/pause/next + title/artist |
| Volume — expanded / in-call | _missing — see [`known-gaps.md`](known-gaps.md)_ | Dual sliders + silent mode / sound settings; call-only slider |

## Image catalog (attribution)

See [`web-resources.md`](web-resources.md) § Reference images for the source and license of every file.

## Image naming

- Pattern: `<module>_<screen>_<theme>_<accent>.<ext>` (module = `statusbar`, `navbar`, `notifications`, `volume`, `shell`)
- Primary device profile: **768×1280** (Lumia 925 / xhdpi) — see `scope.md`
- Capture from WP8.1 GDR2+ device or use licensed marketing assets

## Agent workflow

1. Identify the page you are building (see `AGENTS.md` and app `README.md`).
2. Open the matching row in **Screens** above.
3. Read `web-resources.md` for behavior and interaction rules.
4. Compare implementation against the image.
5. Cite paths in commits/PRs:

```
Reference: apps/shell/references/images/statusbar_collapsed_dark.png
Guide: apps/shell/references/web-resources.md#status-bar
```

Golden screenshots for verify live in `screenshots/golden/` (captured from emulator, not WP8.1 source).
