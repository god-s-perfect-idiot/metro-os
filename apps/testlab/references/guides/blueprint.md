# Test Lab — blueprint

**Authoritative spec for this app.** Test Lab is a developer-only gallery; it must never be released (`scripts/dev-only-apps.txt`).

## Goals

1. Every public `Metro*` composable in `toolkits/metro-ui-android` has a page where **all** of its states are reachable.
2. Theme propagation (accent, light/dark, typeface, text size) is verifiable on every page without leaving the app.
3. Every animation can be replayed on demand.

## Pages

### Root — panorama hub

- Layout: brand title `test lab` (hub gradient) over a `MetroPanorama`; pages = **environment** + one per group (foundations, controls, popups, lists, navigation, motion).
- Navigation: tapping a row opens that section via `MetroSubpageHost` (page pivot enter/exit). Back returns.
- App bar: fully collapsed; `…` menu holds theme / accent / text-size / follow-suite.
- Intro: panorama brand + body enter run once per launch.

### Environment (panorama page 0)

- Follow-suite toggle, dark toggle, accent previous/next, typeface picker, 10-step text-size slider, reset.
- Never writes `MetroPreferences`.

### Section page (all non-fullscreen sections)

- `MetroAppTitle("TEST LAB")` + 64sp `MetroPageHeader` (lowercase title), caption blurb, then the section in a vertical scroll with 72dp bottom clearance.
- Opens with the environment readout line.
- App bar: replay icon + `…` menu.

### Full-screen sections

`pivot` and `panorama` own the full page (no page header). App bar minimized.

## Sections

| Group | Section | Exercises |
|-------|---------|-----------|
| foundations | typography | every `MetroTextStyle`, `MetroAppTitle`, `MetroPageHeader`, 15sp floor flag |
| foundations | colours | theme tokens, 20-accent grid (applies), accent usage, contrast |
| foundations | icons | `MetroSystemIconType`, `MetroMediaGlyph`, `MetroAppGlyphs` |
| foundations | timing | `MetroTransitions` constants |
| controls | buttons | `MetroBorderButton`, `MetroCircleIconButton`, media/transport, `MetroAppSlotButton`, press nudge |
| controls | toggles | `MetroToggleSwitch`, `MetroCheckBox` |
| controls | sliders | `MetroSlider`, `MetroStepSlider`, `MetroBarStepSlider` |
| controls | text boxes | `MetroTextBox` (focus, password, number, multi-line, disabled) |
| controls | list pickers | `MetroListPicker` (label, placeholder, error, disabled) |
| controls | date & time | **gap** — records missing toolkit controls |
| popups | dialogs | `MetroMessageDialog` 1/2/3 buttons, content slot, disabled confirm, long body |
| popups | toasts | `MetroToastController` short/long/replace |
| popups | context menu | `MetroContextMenuPopup`, `MetroContextMenuPanel`, dim + nudge |
| popups | multi-select | `MetroMultiSelectList` |
| popups | jump list | `MetroJumpList` |
| popups | choosers | `MetroAppPickerScreen`, `MetroIconPackPickerScreen` |
| lists | list items | `MetroListItem` anatomy/states, `MetroLetterTile`, `MetroShowingLabel` |
| lists | settings list | `MetroSettingsHeader`, toggles, picker, drill-ins |
| lists | bubbles | `MetroMessageBubble`, `MetroEmptyState` |
| navigation | app bar | `MetroAppBar` icons / text buttons / menu / minimized / fully collapsed / visible / replay |
| navigation | pivot | `MetroPivot` (7 tabs) |
| navigation | title row | `MetroHubTitleRow` |
| navigation | panorama | `MetroPanorama`, `MetroPanoramaBrandTitle`, brand/body enter, gradients |
| navigation | subpages | `MetroSubpageHost` depth stack |
| motion | tiles | `MetroTile` sizes, counter, content colour |
| motion | tile tilt | press tilt (mirrors launcher) |
| motion | tile flip | live-tile turnstile (mirrors launcher) |
| motion | page pivot | `MetroPagePivotLoad`, `MetroPagePivotSwing` |
| motion | list stagger | `MetroStaggeredPivotEnter`, `MetroListPivotController` |
| motion | diagonal flip | `MetroDiagonalFlip` |
| motion | app launch | `MetroAppLaunchPivot`, `MetroAppOpenSplash`, `MetroAppPivotShell` |
| motion | loading | loading dots (compose + view), loading/splash screens, `MetroBiometricAnimation` |

## Images

No per-page captures — see [`../known-gaps.md`](../known-gaps.md).

| Image | Page | Notes |
|-------|------|-------|
| _(none — dev gallery)_ | all | gap documented |

## Out of scope

- Release packaging, Hub listing, glyph / tile art
- Landscape / tablet
- Persisting anything to suite preferences
