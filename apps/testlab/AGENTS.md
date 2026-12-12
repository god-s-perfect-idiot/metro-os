# Agent instructions — Test Lab (`com.metro.testlab`)

**Dev-only. Never released.** Read [`scope.md`](../../scope.md) (§ Dev tooling) and root [`AGENTS.md`](../../AGENTS.md) first.

## App role

A single-APK gallery of **every shared toolkit control** (`metro-ui-android`) so the maintainer can confirm — by eye, on a real or virtual device — that accents, font sizes, light/dark, popups, toasts, selectors, panorama/pivot chrome, list/settings anatomy and every animation behave the way the suite expects. It has **no WP8.1 equivalent**; its job is to expose toolkit drift before apps inherit it.

It is not a product. It is excluded from every release path (see below).

## Never ships — hard rules

1. `testlab` is listed in [`scripts/dev-only-apps.txt`](../../scripts/dev-only-apps.txt). That file is the single source of truth.
2. It must **not** appear in `deploy/apks/`, release notes, version bumps, the Hub catalog (`generate-hub-catalog.sh`), or Firestore sync (`sync-hub-firestore.sh`). The scripts already skip / refuse it — do not "fix" that.
3. `./scripts/build-apks.sh testlab` writes only `apps/testlab/deploy/app-debug.apk`; `--release` is refused.
4. No `metro_app_testlab` suite glyph, no `glyphFiles` entry, no `MetroAppGlyphs` change. The launcher icon is app-local (`res/drawable/ic_launcher_foreground.xml`).
5. If you add another dev-only app, add it to `scripts/dev-only-apps.txt` — nothing else needs changing.

## Build / run

```bash
# build only (never touches deploy/apks)
./scripts/build-apks.sh testlab

# install to the connected device / emulator
./scripts/deploy-suite.sh testlab

# verify
./scripts/verify-app.sh testlab
```

## Structure

```
app/src/main/java/com/metro/testlab/
  MainActivity.kt            launch + MetroSystemTheme + LabThemeHost
  env/                       lab-only theme override (never writes MetroPreferences)
  catalog/LabCatalog.kt      groups + sections — THE list of pages
  ui/LabRoot.kt              root panorama, MetroSubpageHost routing, app bar, toasts, overlays
  ui/LabCommon.kt            shared helpers (LabHeader, LabCaption, LabSpecimen, …)
  sections/                  one composable per catalog section
app/src/test/                catalog integrity, routing, env logic, toolkit coverage
```

## Navigation model

- Root = `MetroPanorama`: **environment** page (theme controls) + one page per `LabGroup`.
- A catalog row opens a section through `MetroSubpageHost` (page pivot). Back swings out.
- `LabSection.fullScreen = true` gives a section the whole page (pivot, panorama). Otherwise it scrolls under a 64sp page title.
- Sections reach shell features through composition locals: `LocalLabToast`, `LocalLabOverlay` (full-page overlay for jump list / pickers / splash), `LocalLabNav` (push a real drill-in), `LocalLabReplay` (app-bar replay counter).

## Environment (theme verification)

By default the lab **follows the suite** (Settings app accent / theme / typeface / text size). The environment page and the app-bar `…` menu can **override** all four locally for the lab only. Every page shows a one-line readout of what is actually applied. This is how you prove that accent / font-scale changes reach every control.

The lab must never write `MetroPreferences`.

## Adding a section (required whenever the toolkit gains a control)

1. Create the composable in `sections/` (reuse `LabHeader`, `LabCaption`, `LabSpecimen`, `LabEnvReadout`).
2. Show **every state**: rest, pressed, disabled, error, long text, empty. Use real toolkit controls only — no Material.
3. Register it in `LabCatalog` (id, lowercase title, one-line blurb, group).
4. Run `./gradlew :app:testDebugUnitTest`. `LabCatalogTest.everyToolkitComposableIsExercised` fails when a public `Metro*` composable is not referenced from the lab; either add a section or exempt a pure primitive (with a reason) in that test.
5. Update the section list in `README.md`.

## Mirrored (not imported) launcher behaviour

Apps may not depend on each other, so tile **press tilt** and the live-tile **flip** are re-implemented here from `MetroTransitions` constants. They are a *comparison reference*, not shared code. If the launcher changes, update `TilesSection.kt` and say so in the commit.

## Known toolkit gaps surfaced by the lab

- No `MetroProgressBar`, `MetroDatePicker`, `MetroTimePicker` (scope P2/P3) — see the *date & time* section.
- `MessageDialogBody` is 14sp and `DialogBody` 16sp (both below the one shared page scale); they are overlay-chrome only. The typography page lists every role below 15sp.

## WP8.1 rules specific to this app

- Use `MetroTheme` via `MetroSystemTheme` + `LabThemeHost`.
- App bar at the bottom; no FAB, no Material.
- Root content applies `Modifier.metroNavBarPadding()`.

## Golden screenshots

None required. Do not add goldens unless the maintainer asks.

## Verify

```bash
cd apps/testlab
./gradlew :app:assembleDebug :app:testDebugUnitTest
cd ../.. && ./scripts/verify-app.sh testlab
```

## Platform exceptions

| WP8.1 behavior | Android limitation | Compromise |
|----------------|-------------------|------------|
| _(none)_ | | |

## Agent postmortem

_(none)_
