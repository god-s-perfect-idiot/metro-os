# Test Lab — known reference gaps

Test Lab is a developer gallery of the shared toolkit. It has no Windows Phone counterpart, so there is **no WP8.1 capture of "the app"**, and there is no value in duplicating other apps' captures under this folder.

| Missing | What it would show | Workaround |
|---------|--------------------|------------|
| `images/hub_*` (root panorama) | A real WP8.1 hub | `apps/music/references/images/` (hub captures) + blueprint § Root panorama |
| `images/<section>_*` for every section | WP8.1 version of each control | Per-section source listed in `web-resources.md`; spec in `toolkits/metro-ui-android/METRO-UX-LANGUAGE.md` |
| Tile press-tilt / live flip captures | Video-only behaviour | `apps/launcher/references/` + `scope.md` §9 timings (also shown on the *timing* page) |
| Date / time picker, progress bar | Controls absent from the toolkit | Tracked as toolkit gaps in `AGENTS.md` § Known toolkit gaps |

## Rules

- Do **not** add golden screenshots for this app unless the maintainer asks.
- When a section is added for a control, its row in `web-resources.md` must name where the real WP8.1 reference for that control lives.
