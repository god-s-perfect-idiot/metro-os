# Shell — known reference gaps

Blueprint pages that do not yet resolve to a high-fidelity WP8.1 capture in `images/`,
with the workaround used during implementation. See root `AGENTS.md` § Reference research.

| Blueprint page | Missing file | What it should show | Workaround |
|----------------|--------------|---------------------|------------|
| Page 1 — Root `settings` pivot | `images/shell_root_dark.png` | Pivot `settings \| permissions` over a 4-row Settings-style list with `on` / `off` subtitles | The Shell app does not exist on WP8.1. Match the Settings app system list (`apps/settings/references/`, row height 76dp, stagger via `MetroListPivotController`) and `blueprint.md` § Page 1. |
| Page 2 — Root `permissions` pivot | `images/shell_permissions_dark.png` | Toggle rows with a secondary-colour explanation under each, accent section labels | No WP8.1 equivalent. Use `MetroToggleSwitch` language from `toolkits/metro-ui-android/METRO-UX-LANGUAGE.md` and `blueprint.md` § Page 2. |
| Status bar — progress tray | `images/statusbar_progress_dark.png` | Indeterminate accent progress affordance (sweeping dots) in the tray during a long operation | No public-domain capture of the live `StatusBarProgressIndicator` was found. Implement from the textual spec: Microsoft "Essential graphics / Progress" ([hh202884](https://learn.microsoft.com/en-us/previous-versions/windows/apps/hh202884(v=vs.105))) + `blueprint.md` (accent indeterminate indicator left of the clock row). Reuse the layout/colors from `images/statusbar_expanded_dark.png`. |
| Navigation bar — hidden bar | `images/navbar_hidden_dark.png` | 6dp swipe-reveal strip | Implement from `blueprint.md` (Navigation bar — Hidden bar); reuse the colors from `images/navbar_default_dark.png`. |
| Navigation bar / notifications / volume / status bar settings pages | `images/<module>_settings_dark.png` | The module's settings page | These are shell constructs without WP8.1 originals. Implement from `blueprint.md` Pages 3–6 using the toolkit controls. |
| Volume — expanded HUD | `images/volume_expanded_dark_cyan.png` | Dual sliders (Ringer 0–10 + Media 0–30), mute icons, silent mode + sound settings, up chevron below actions | Implement from `blueprint.md` (Volume HUD expanded) + device capture; reuse charcoal chrome from the collapsed captures. |
| Volume — in-call HUD | `images/volume_incall_dark_cyan.png` | Single Call volume 0–10 slider | Implement from `blueprint.md` (Volume HUD expanded, in-call row). |

## Notes

- `images/statusbar_collapsed_dark.png` is a real WP8.1 dark page (Settings). The status tray region (clock-only
  resting state) is at the very top; the capture is framed on the page content, so use it for the
  dark-theme tray context and rely on `blueprint.md` for exact collapsed-tray geometry.
