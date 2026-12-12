# Test Lab

**Package:** `com.metro.testlab`  
**Tier:** dev tooling — **never released** (see [`scripts/dev-only-apps.txt`](../../scripts/dev-only-apps.txt))

A developer-only gallery of every shared `metro-ui-android` control, each on its own page, so you can confirm accents, font sizes, light/dark, popups, toasts, selectors, lists, panorama/pivot chrome and animations individually.

## Run it

```bash
./scripts/deploy-suite.sh testlab        # build + install on the connected device
./scripts/build-apks.sh testlab          # build only → apps/testlab/deploy/app-debug.apk
./scripts/verify-app.sh testlab
```

The APK is intentionally **not** copied to `deploy/apks/` and is not part of the default build, deploy, bump, Hub-catalog or release flows.

## How it is organised

Open the app → a **panorama** hub:

| Page | Contents |
|------|----------|
| environment | Follow-suite toggle, dark/light, accent prev/next, typeface, text-size steps, reset |
| foundations | typography · colours · icons · timing |
| controls | buttons · toggles · sliders · text boxes · list pickers · date & time (gap) |
| popups | dialogs · toasts · context menu · multi-select · jump list · choosers |
| lists | list items · settings list · bubbles / empty state |
| navigation | app bar · pivot · title row · panorama · subpages |
| motion | tiles · tile tilt · tile flip · page pivot · list stagger · diagonal flip · app launch · loading |

Every page opens with a one-line **environment readout** (`dark · Cyan #… · Metro Noto · text 1.00x · suite|lab override`). The app-bar `…` menu on any page can flip theme, step accent, change text size or return to the suite values; the refresh icon replays that page's animations.

## Verifying a specific concern

| I want to check… | Go to |
|------------------|-------|
| accents applied everywhere | environment → next accent, then colours (grid + "where the accent shows up") |
| font sizes | environment → text size, typography (sizes shown beside live samples) |
| light theme | environment → dark theme off; any page |
| modal / popup UI | popups → dialogs, context menu, multi-select |
| toasts | popups → toasts |
| selectors | controls → list pickers; popups → choosers |
| settings list | lists → settings list |
| panorama | navigation → panorama |
| tile animations | motion → tiles / tile tilt / tile flip |

## Known gaps (toolkit, not lab)

- No `MetroProgressBar`, `MetroDatePicker`, `MetroTimePicker`.
- `MessageDialogBody` is 14sp and `DialogBody` 16sp (both below the one shared page scale); they are overlay-chrome only. The typography page lists every role below 15sp.
- Tile press-tilt and live flip are **mirrored** from the launcher (apps cannot import each other); they compare behaviour, they are not shared code.

## Platform exceptions

_None documented._

## Agent entrypoint

[`AGENTS.md`](AGENTS.md)

## Agent postmortem

_None._
