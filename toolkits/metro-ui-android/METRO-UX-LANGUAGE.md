# Metro UX language — Windows Phone 8.1

**Authoritative visual and interaction spec for metro-os agents.**

This document translates authentic WP8.1 Metro design (Segoe WP era, Update 8.1) into implementable rules for `metro-ui-android` and every app. It supplements [`scope.md`](../../scope.md) with per-control UX decisions. When they conflict, **`scope.md` wins**; when this doc is more specific about a control's look-and-feel, **this doc wins**.

| Priority | Source |
|----------|--------|
| 1 | `scope.md` — numeric tokens, motion timings, banned patterns |
| 2 | **This file** — shape language, control anatomy, state machines |
| 3 | `apps/<name>/references/guides/blueprint.md` — page layout |
| 4 | `apps/<name>/references/images/` — visual polish only |

**Research basis:** Microsoft *UI Design and Interaction Guide for Windows Phone 7* (v2.0, foundation for WP8.1), *Essential graphics, visual indicators, and notifications for Windows Phone*, WP8 design guidance (pivot/panorama/app bar), and `scope.md` measurements validated against Lumia 925 WP8.1 GDR2 captures.

---

## 1. Design philosophy

Metro on Windows Phone 8.1 is **content-first, chrome-minimal, typography-driven**.

| Principle | What it means in practice |
|-----------|---------------------------|
| **Clean, light, open, fast** | Generous whitespace, no ornamental chrome, no gradients or skeuomorphism |
| **Typography is the UI** | Size and weight carry hierarchy; decoration is rare |
| **Motion explains place** | Transitions show where you came from and where you are going |
| **Squares and lines** | Layout is grid-aligned rectangles; accent bars and tile edges are **90°** |
| **One accent** | User picks a single system accent; it tints active states, not arbitrary widgets |
| **Hardware back** | No in-app back button in the app bar; Back is always the system nav key |

**Banned outright:** Material Design (FAB, chips, elevated cards, snackbars, bottom sheets, navigation drawer/rail, Roboto in Metro chrome, rounded-corner photo cards, drop shadows for depth).

---

## 2. Shape language — squares vs rounds

WP8.1 uses **two shape families**. Mixing them incorrectly is the most common agent mistake.

### 2.1 Square family (default)

Use **sharp 0dp corner radius** unless a control is listed in §2.2.

| Element | Shape rule |
|---------|------------|
| **Live tiles** | Perfect rectangles on a 12dp grid; **no** corner radius |
| **Border text buttons** | Rectangle with 1:1 aspect unconstrained; **square corners**, visible border stroke |
| **List rows** | Full-width horizontal bands; edge-to-edge within 12dp margins |
| **Pivot accent underline** | 3dp-thick **rectangle** under selected header |
| **Checkboxes** | 20×20dp **square** outline; filled accent when checked |
| **Progress bar** | Rectangular track and fill |
| **Slider thumb** | 10×32dp **rectangle** on a rectangular track |
| **ToggleSwitch** | **52×20dp rectangle** track, rectangular thumb, 0dp corners |
| **Message dialog** | Top-anchored full-width rectangle panel; square corners |
| **ListPicker** | Square-bordered collapsed field; inverted rectangular expanded panel |
| **Text box** | Light-fill rectangle, **0dp** corners; 3dp border (gray rest, accent when focused) |
| **Panorama section headers** | Flush-left text blocks over imagery |
| **Photography** | Full-bleed rectangles; **never** rounded "cards" |

### 2.2 Round family (exceptions only)

Rounded geometry is **reserved** for these controls — nowhere else.

| Element | Shape rule |
|---------|------------|
| **App bar icon press affordance** | **Circle** (not rounded-rect) drawn behind icon on press — system-provided in WP, replicated in `MetroAppBar` |
| **App bar icon glyph area** | 26×26dp icon centered in 48×48dp touch target |
| **Radio button** | **Circle** outline with inner dot when selected |
| **Indeterminate progress** | Accent bar with soft ends (WP system control) |

**Agent rule:** If you are about to add `RoundedCornerShape` to a button, tile, list item, or dialog — **stop**. You almost certainly want either a **border button** (square) or an **app bar icon button** (circular press).

---

## 3. Spatial system

### 3.1 Grid

| Token | Value | Usage |
|-------|-------|-------|
| Base unit | **12dp** | All spacing snaps to multiples of 12 |
| Screen side margins | **12dp** | List and page content (matches launcher) |
| Tile gap | **4dp** | Start screen grid |
| Tile columns | **6** | Standard phone width |

### 3.2 Touch targets

| Token | Value |
|-------|-------|
| Minimum touch target | **44×44dp** |
| App bar icon button | **48×48dp** |
| List row height (1 line) | **76dp** |
| List row height (2 line) | **90dp** |
| Pivot header strip | **48dp** tall |

---

## 4. Typography

**Typeface:** Noto Sans (Segoe WP stand-in). Never Roboto in Metro chrome.

| Role | Size | Weight | Opacity / color |
|------|------|--------|-----------------|
| Page title | 64sp | Light | Primary foreground; flush left |
| App title | 16sp | Medium | Primary foreground; ALL CAPS overline |
| Section header | 20sp | SemiBold | Primary foreground |
| Hub pane link | 34sp | Light | Primary foreground; hub pane link lists |
| List item title | 24sp | Regular | Primary foreground |
| List item subtitle | 18sp | Regular | **60%** foreground |
| Body | 18sp | Regular | Primary foreground |
| Interactive minimum | 15sp | — | No interactive text below this |
| Dialog title | 24sp | Regular | Primary foreground |
| Dialog body | 16sp | Regular | Primary foreground — **overlay chrome only** (toasts, HUD, tray, bubble timestamps); never page rows or body copy |
| App bar menu item | 15sp | Regular | Primary foreground; **lowercase** |
| App bar icon text hint | 15sp | Regular | Shown when menu expanded; **lowercase** |

**Rules:**

- **One size for page text.** Settings, list and form pages use a single text scale: row title / toggle status 24sp (`ListItemTitle`), labels + explanatory copy 18sp (`ListItemSubtitle`), picker options 18sp (`Body`). Do not pass `labelStyle` / `statusStyle` / `optionStyle` overrides to `MetroToggleSwitch` / `MetroListPicker`, and do not use `DialogBody` (16sp) for page text — there is no "smaller permission-row size".
- Max **2 font weights** on one screen.
- No text shadows, outlines, or gradients — **exception:** panoramic hub brand titles
  (`MetroPanoramaBrandTitle`) may use an optional horizontal [brush] gradient; solid ink
  defaults to **white**.
- Push button label: max **2 words**, usually a verb.
- Application titles and pivot headers: **lowercase** in WP8.1 system apps (match in metro-os).
- Title caps for hub/panorama hero titles; sentence caps for settings descriptions.
- **Page / hub / pivot titles never wrap.** One line only. If the title is wider than the screen it overflows off the right edge (clipped by the window, mid-glyph). No ellipsis. `MetroText` enforces this for `PageTitle`, `HubTitle`, and `PivotTab`. Start inset only — do not pad the end of a title.

**Toolkit:** `MetroText` + `MetroTextStyle`.

---

## 5. Color and theme

### 5.1 Theme model

WP8.1 = **dark or light background** + **one user accent**. No per-control color picking.

| Theme | Background | Secondary surface | Primary text | Secondary text |
|-------|------------|-------------------|--------------|----------------|
| Dark | `#000000` | `#1F1F1F` | `#FFFFFF` | `#999999` |
| Light | `#FFFFFF` | `#F2F2F2` | `#000000` | `#666666` |

### 5.2 Accent usage

Accent applies **only** to:

- Selected pivot header text and 3dp underline
- Toggle on-state fill
- Progress bar fill
- Hyperlinks
- Active / pressed app bar icon tint
- Checkbox checked fill
- Keyboard caret highlight

Accent does **not** apply to: tile backgrounds (user/app chosen), body text, borders on border buttons, or decorative fills.

### 5.3 Chrome opacity

App bar, status tray, and system overlays use theme background at **80% opacity** over scrolling content.

**Toolkit:** `MetroColors`, `MetroTheme`.

### 5.4 Press feedback (content taps)

WP8.1 content taps **never** use Material ripple, a darkened square selection wash, or text that dims under a button-like overlay.

| Surface | Press language |
|---------|----------------|
| **Text-only list rows** (list items, showing labels, filter options, multi-select / list-picker labels) | **Press nudge** — snap ~6dp down-left on press, ease back in ~90ms on release; [onClick] fires immediately (`Modifier.metroClickable`) |
| **Pivot / panorama tab titles** | **No press nudge** — `indication = null` only |
| **Tiles** (live tiles, hub accent tiles, letter tiles, app-slot squares) | **No press nudge** — `indication = null` only. Start live tiles use position tilt on the launcher (`tilePressTiltAt`) |
| **App bar / icon buttons** | Circular fill behind the glyph (§6.2 / §6.4) |
| **Border text buttons** | 20% foreground fill inside the square border (§6.3) |
| **Media transport** | Press nudge (same as text rows) |

**Rules:**

- Always pass `indication = null` (or use `metroClickable`) — bare `Modifier.clickable { }` / `combinedClickable` pulls Compose's default indication and **fails harness lint**.
- Do **not** darken label text on press for content taps.

**Toolkit:** `Modifier.metroClickable`, `Modifier.metroPressNudge`, `MetroPressNudge` (6dp), `MetroPressNudgeInMs` / `HoldMs` / `OutMs`.

---

## 6. Control specifications

Each subsection defines **anatomy → states → do / don't → toolkit mapping**.

---

### 6.1 Live tile (`MetroTile`)

**Purpose:** Start screen shortcut; may show title, counter, flip faces.

| Property | Spec |
|----------|------|
| Corner radius | **0dp** — sharp square |
| Small | 99×99dp |
| Medium | 198×99dp |
| Wide | 198×198dp |
| Design asset | 173×173px source image |
| Title position | Bottom-left, 8dp inset, max 2 lines |
| Counter | Content color, Noto Sans Bold; naked numeral (no circle/pill); cap `99+`. 1×1/2×2: center-right; 4×2: bottom-right (app icon left of count on notification peek) |
| Background | App-provided; **never** pure `#000000` or `#FFFFFF` |
| Press | **Position tilt** on Start (`tilePressTiltAt`): pressed side into screen, opposite edge anchored; center shrinks more. Toolkit `MetroTile` preview may stay scale-only. |
| Long press | Pin / resize / unpin (launcher) |

**Don't:** Rounded corners, drop shadows, Material card elevation, gradient overlays.

---

### 6.2 App bar (`MetroAppBar`)

**Purpose:** Up to four primary actions as **icon buttons**; overflow in **text menu**. Optional Store-style **text-button** primary row for verb actions (`update`, `share`, `download`). Optional **fully collapsed** variant for immersive panorama hubs.

| Property | Spec |
|----------|------|
| Position | **Bottom** of screen, full width — never top |
| Height | 72dp portrait (icon row + padding); fully-collapsed rest = **ellipsis + 8dp padding** top/bottom (`FullyCollapsedBarHeight`, 26dp) |
| Background | `#1F1F1F` (`MetroAppBarDefaults.ChromeBackground`) |
| Standard mode | Up to **4** icon buttons visible **or** up to **3** outlined text buttons |
| Minimized mode | **Ellipsis only** (`…`) — **mandatory on panorama** |
| Fully collapsed mode | **Ellipsis only** at rest (no round icons / text buttons). Expanded may house **icons and text buttons together** (text-button row above icon row) plus overflow menu. Prefer on immersive panorama hubs (e.g. Metron home). |
| Icon buttons | **Icon only** in the bar — circular outline + circular press |
| Text buttons (optional mode) | Equal-width rectangular outlined verbs that fill the bar row (one button still spans full width aside from the `…` slot); same enter creep + overshoot as icon buttons; mutually exclusive with icon row **unless** fully collapsed |
| Icon asset | 48×48dp canvas; **26×26dp** white glyph centered; transparent PNG |
| Icon color | White on dark theme, black on light — monochrome only |
| Press state | `MetroAppBar` fills a **white/black circle** behind the icon and inverts the glyph — **do not bake the press circle into the asset**. Text buttons use border-button press fill (§6.3). |
| Disabled icon | 40% opacity |
| Collapsed reveal | Icon row only (no labels) **or** text-button row; `…` ellipsis pinned **top-right**, near the bar’s top edge. Fully collapsed / minimized: ellipsis only. |
| Expanded reveal | Tapping `…` fades in a **text label beneath every icon** (icon mode only) and slides a **text-only menu list in below the primary row** — the bar grows upward from the bottom edge. Fully collapsed may also reveal a text-button row above icons. |
| Menu | Up to **5** text-only items, listed beneath the primary row when expanded |
| Menu item text | lowercase, 14–20 char recommended |
| Menu item height | 48dp minimum touch row |
| Expand gesture | Tap `…` (or any icon's dots) to toggle |
| Dismiss | Tap outside (scrim), system Back, or select a menu item |

**Don't:** FAB, top toolbar, mixing icons and text buttons in standard/minimized modes, colored multi-hue icons, more than 4 icons "because slots exist". Fully collapsed may mix icons + text buttons **only when expanded**.

**Toolkit:** `MetroAppBar` (uncontrolled or `expanded`/`onExpandedChange` controlled; `minimized` / `fullyCollapsed`), `MetroAppBarIcon` (icon-type or custom-glyph), `MetroAppBarTextButton` (Store-style outlined verbs), `MetroAppBarMenuItem`, `MetroAppBarDefaults`. Place it last in a bottom-aligned `Box` so the expanded panel overlays page content. Apps that need filter/sort sheets should slide a separate chrome card over the bar (see Metron `MetronOptionsCard`), not replace app-bar content.

---

### 6.3 Border text button (`MetroBorderButton`)

**Purpose:** In-page actions, dialog commits, settings confirmations. This is the classic WP **rectangular outlined button** — what users describe as "white square border text buttons."

| Property | Dark theme | Light theme |
|----------|------------|-------------|
| Corner radius | **0dp** | **0dp** |
| Border | 2dp stroke, `#FFFFFF` | 2dp stroke, `#000000` |
| Background (rest) | Transparent | Transparent |
| Text | 16sp SemiBold, `#FFFFFF` | 16sp SemiBold, `#000000` |
| Background (pressed) | `#33FFFFFF` (20% white) | `#33000000` (20% black) |
| Background (disabled) | Transparent; border + text @ 40% | Same |
| Min height | **44dp** touch target around chrome (not extra inset inside the border) | Same |
| Padding (inside border) | **10dp** horizontal, **6dp** vertical (WP Button `10,3,10,5`, slight vertical room) | Same |
| Alignment | **Flush left** — chrome hugs the label; never centered in the row |
| Width | Intrinsic to label — **do not** `fillMaxWidth()` |
| Label | Max 2 words; verb-first ("save", "delete", "connect") |

**Dialog button order:** Affirmative (**ok**, **yes**, **save**) on the **left**; dismissive (**cancel**, **no**) on the **right**. In `MetroMessageDialog` only, actions use a **fixed 2-slot** outlined row (same language as app-bar text buttons): max two verbs; a single button is **half width, left-anchored**. That stretch is owned by the dialog, not by `MetroBorderButton`.

**Setup / permission screens:** Apply the 12dp content margin on the button itself
(`Modifier = Modifier.padding(horizontal = 12.dp)`). Do **not** put `padding(horizontal)` on a
parent `Column` that also hosts `MetroAppTitle` — the app title already owns that start inset.

**Don't:** Rounded corners, filled accent background (that's a link or pivot selection), icons inside border buttons unless using a separate icon-button pattern, full-width stretched border chrome, horizontally centered border buttons.

**Toolkit:** `MetroBorderButton`.

---

### 6.4 Icon button with circular press (`MetroIconButton`)

**Purpose:** Same press language as app bar icons, used **in content** (e.g. media transport, map zoom). Distinct from border text buttons.

| Property | Spec |
|----------|------|
| Touch target | 48×48dp minimum |
| Glyph | 26×26dp, monochrome |
| Press | **Circle** 48dp diameter behind glyph @ 20% foreground |
| Rest | Transparent — no visible border |
| Shape | **Circular press**, not rounded rectangle |

**Don't:** Square border, pill shape, or Material `IconButton` ripple.

---

### 6.5 Hyperlink (`MetroHyperlink`)

| Property | Spec |
|----------|------|
| Appearance | Accent-colored text, **no** underline at rest |
| Press | Accent @ 80% opacity |
| Usage | Navigation only — not for firing modals |
| Disabled | Hidden entirely if permanently unavailable |

---

### 6.6 List item (`MetroListItem`)

| Property | Spec |
|----------|------|
| Shape | Full-width **rectangle** row |
| Height | 76dp (1-line) / 90dp (2-line) |
| Title | 24sp Regular |
| Subtitle | 16sp @ 60% opacity |
| Chevron | Optional 12dp accent or secondary glyph for drill-in |
| Press | **Press nudge** (~6dp down-left via `metroClickable`) — snap on press, ease back ~90ms on release; [onClick] immediate — never Material ripple or a square wash |
| Separator | None between items — whitespace bands only |
| Margins | 12dp horizontal |
| Overflow | Default wraps to 2 lines with ellipsis. Dense media lists (Xbox Music collection) pass `singleLine = true`: one line, no wrap, clipping mid-glyph at the **screen** edge (start inset only, no end margin). |

**Don't:** Card elevation, rounded corners, swipe actions (WP8.1 uses app bar for row actions).

---

### 6.6.1 Empty / support text (`MetroEmptyState`)

Shown when a list or page has no content yet (e.g. "No recent calls.", "No conversations yet.").

| Property | Spec |
|----------|------|
| Alignment | **Top-left** (`Alignment.TopStart`) — never centered |
| Type style | **`ListItemTitle`** (24sp) — large, not body-sized |
| Color | Secondary foreground (60% opacity) |
| Margins | 12dp horizontal + 24dp top |
| Background | Theme background |

**Standard across all apps.** Empty-state text must be big, left- and top-aligned (matches the WP8.1 Phone app's "no recent calls" treatment). Use `MetroEmptyState` from the toolkit; do not center, shrink, or restyle empty text per-app.

**Don't:** Centered text, `Body` size, illustrations, or Material empty-state graphics.

---

### 6.7 Pivot (`MetroPivot`)

| Property | Spec |
|----------|------|
| Use case | Filter / categorize **similar** content |
| Max items | **7** (prefer 3–5) |
| Header height | 48dp |
| Selected | Accent text + **3dp accent underline** (square ends) |
| Unselected | Secondary foreground, no underline |
| Header labels | 1–2 words, lowercase; **single line** — never wrap, overflow off-screen |
| Header strip | **Full-bleed** — active title starts at 24dp content margin; adjacent titles may overflow past the screen edges (clip at screen, never at inner padding) |
| Switch animation | 250ms ease-in-out |
| Nesting | **Never** pivot inside pivot; **never** pivot inside panorama |

---

### 6.8 Panorama (`MetroPanorama`)

| Property | Spec |
|----------|------|
| Use case | Hub / overview only — not dense data |
| Header region | 432dp tall, full-bleed background image |
| Peek | **~40dp** of next panel visible on right (`MetroPanoramaContentPeek`; override via `contentPeek`) |
| Last pane | **Full viewport width** when settled — no previous pane visible on the left |
| Pane width | `viewport width − contentPeek` for non-final panes; final pane fills the viewport |
| Brand title | `MetroPanoramaBrandTitle` — ExtraLight 96sp, flush left, parallax with pager (scales with title width via `MetroPanoramaBrandParallaxWidthFraction`, ≥ overflow so long brands fully reveal; Music uses `trailingSlack` / `MetroPanoramaBrandTrailingSlack`); solid **white** by default, optional horizontal gradient `brush` |
| Section titles | `HubTitle` (56sp Light), one per pane, **pane-aligned** — only a sliver of the next title peeks in; scroll continuously with pager offset |
| Parallax | Background scrolls at **0.5×** content speed |
| App bar | **Minimized only** |
| Content | Summaries and entry points — not long lists |
| Pane alignment | **Top** — panes hang from the pane title; never vertically centred in the viewport |
| Pane link lists | `MetroListItem` with `titleStyle = HubLink` (38sp Light), ~56dp rows, 12dp margin — aligned with the pane title |

---

### 6.9 Toggle switch (`MetroToggleSwitch`)

| Property | Spec |
|----------|------|
| Shape | **Sharp rectangle** (0dp corners) — not a pill |
| Track | 52×20dp, 2dp foreground border; accent fill inset by a 2dp **page-background** gutter inside that border |
| Thumb | **14dp-wide fill** inside a 2dp page-background blend border; outer size overhangs the track (±2dp) so only the edge against the accent reads as a stroke |
| On | Accent fill left of thumb + white thumb on the right |
| Off | Transparent fill + foreground thumb on the left |
| Animation | 250ms ease-in-out (`MetroTransitions.pivotTween`) |
| Settings row | Optional description label above (secondary); **On/Off** status (`ListItemTitle`) left of switch |
| Compact | `showStatus = false` for trailing switch-only rows (e.g. alarms) |

---

### 6.10 Checkbox (`MetroCheckBox`)

| Property | Spec |
|----------|------|
| Box | **20×20dp square**, 2dp border |
| Checked | Accent fill + white checkmark |
| Label | Sentence caps; tap label or box |
| Indeterminate | Avoid unless mirroring WP multi-select edge case |

**Multi-select list (`MetroMultiSelectList`):** Apps Corner–style page for picking many items.

| Property | Spec |
|----------|------|
| Header | ALL CAPS overline via `MetroAppTitle` (e.g. `APPS`) — no large page title |
| Row | Dense: `MetroCheckBox` → optional leading (≈40dp square) → title (`ListItemTitle`) |
| Row height | ≈48dp min; tight vertical padding (6dp) |
| App bar | Bottom `MetroAppBar`: check (confirm) + close (cancel) |
| Selection | Controlled `selectedIds` / `onSelectionChange`; persist on confirm only |

---

### 6.11 Radio button (`MetroRadioButton`)

| Property | Spec |
|----------|------|
| Outer | **Circle** 20dp, 2dp border |
| Selected | Inner accent dot 10dp |
| Group | Mutually exclusive |
| Label | 1–2 lines max |

---

### 6.12 Text box (`MetroTextBox`)

WP8.1 `TextBox` is a **light rectangle with black text on every theme** — never a dark filled chip. Focus is a full square accent border, not a Material bottom-only underline / TextInputLayout.

| Property | Spec |
|----------|------|
| Corner radius | **0dp** |
| Rest | `#F2F2F2` fill; **3dp** `#BFBFBF` border; black text |
| Focus | **White** fill; **3dp accent** border; black text; accent caret and selection |
| Text | 18sp Regular (`Body`) |
| Placeholder | Black @ **60%** |
| Min height | **44dp**; 10dp horizontal / 8dp vertical padding inside the border |
| Disabled | 40% opacity |

**Don't:** Dark `#1F1F1F` fill, rounded corners, floating labels, outlined Material `TextField`.

---

### 6.13 Slider (`MetroSlider` / `MetroStepSlider` / `MetroBarStepSlider`)

| Property | Spec |
|----------|------|
| Track | 10dp height, secondary foreground |
| Fill | Accent (left of thumb) |
| Thumb | **10×32dp rectangle** (WP8.1; not a circle) |
| Ticks | `MetroStepSlider`: discrete steps draw 2dp vertical notches in **page background** (empty gaps through the fill). `MetroBarStepSlider`: same snap semantics, **solid continuous fill** (no notches) — volume HUD |
| Value bubble | Optional accent label above thumb while dragging |

---

### 6.14 Progress bar (`MetroProgressBar`)

| Property | Spec |
|----------|------|
| Indeterminate | Accent bar sweeps horizontally |
| Determinate | Rectangular accent fill |
| Label | Sentence caps; ellipsis allowed for ongoing ("downloading…") |

### 6.14a Loading screen (`MetroLoadingScreen` / `MetroLoadingDots` / `MetroSplashLoadingScreen`)

Full-page await surface — use whenever a page is blocked on async work (> 500ms per scope §11).

| Property | Spec |
|----------|------|
| Layout | Theme background, content **centered** on the page |
| Label | 18sp Light Noto Sans, primary text, sentence caps (`Loading...`) |
| Indicator | Accent **dancing dots** below the label — four 3dp squares, 140dp clipped track, 1.8s cycle |
| Splash variant | `MetroSplashLoadingScreen` — full-bleed **accent** + app glyph (`ic_launcher_foreground`) + **white** dancing dots under the icon (no label). Matches cold-start splash chrome for shell / long content awaits. |
| Inline | Prefer `MetroLoadingDots` alone when progress sits inside an existing layout |
| Busy UI thread | `MetroLoadingScreen(useAndroidDots = true)` / `MetroLoadingDotsAndroid` — View-backed dots keep dancing while Compose layout jank would freeze `MetroLoadingDots` |
| Anti-pattern | Material circular spinner, Lottie blobs, or centered indeterminate bars |

---

### 6.15 Message dialog (`MetroMessageDialog`)

WP8.1 MessageBox — top strip confirmation (uninstall, reset phone, delete, add store, timer/alarm dismiss, etc.). Not a centered card.

| Property | Spec |
|----------|------|
| Panel | **Top-anchored**, **full width**, **0dp** corners; fill is always app-bar chrome (`MetroAppBarDefaults.ChromeBackground` / `#1F1F1F`) with **white** title/body/button glyphs. Same band model as the notifications toast: chrome Column from y=0, tray-height spacer, copy/actions in the safe inset; `MetroStatusBar.requestShellFill(OWNER_DIALOG)` tints the Metro tray to the same chrome. |
| Title | 24sp Regular, white (sentence case OK — do not force lowercase) |
| Body | 16sp Regular, white |
| Buttons | **Fixed 2-slot** outlined row matching Store/app-bar text buttons (`TextButtonSpacing` 12dp; outline height = `BarHeight − 2×TextButtonVerticalInset`). Max **two** verbs; one button → **half width, left-anchored** (empty right slot). Affirmative left, dismissive right. Labels lowercase. |
| Scrim | `#80000000` over page; tap dismisses |
| Entry / exit | Perspective `rotationX` flip 90° ↔ 0° (300ms, same camera sizing as toast) on enter **and** every dismiss path (scrim, back, all action buttons) — no Material bottom sheet |

**Agent rule:** Destructive / binary confirms (uninstall, delete, reset) use **yes** / **no**. Single-action alerts (timer/alarm) use one **close** button in the left slot. Prefer this shared dialog over per-app popups or Android `AlertDialog`.

---

### 6.16 Hub (`MetroHub`)

| Property | Spec |
|----------|------|
| Hero | Large 64sp title over imagery or accent band |
| Sections | Grouped lists with section headers 20sp SemiBold |
| Use | Content-heavy apps (Music, Photos) |

---

### 6.17 Page header (`MetroPageHeader`)

| Property | Spec |
|----------|------|
| Title | 64sp Light, flush left |
| Region height | 98dp including title block |
| Overflow | **Single line** — never wraps. Long titles overflow the content area and clip mid-glyph at the **screen** edge (start inset only; no end margin). No ellipsis. Same rule for `MetroSettingsHeader`, hub titles, and pivot headers. |
| Subtitle | 16sp @ 60% below title if needed |

---

### 6.18 Find by letter / jump list (`MetroJumpList`)

WP8.1 LongListSelector alphabet jump. Used whenever a list groups rows under letter markers (app list, People `all`, etc.).

| Property | Spec |
|----------|------|
| Trigger | Tap a letter section marker in the list |
| Layout | Full-screen overlay; **4 columns** × 7 rows |
| Cells | `#`, `a`–`z`, then locale **globe** tile (28 total) |
| Active tile | System **accent** fill, white lowercase glyph, tappable |
| Inactive tile | `#2B2B2B` fill (`MetroColors.JumpListInactive`), not actionable |
| Scrim | Translucent black so the list remains faintly visible in gaps |
| Select | Tap active letter → scroll list to that section and dismiss |
| Dismiss | Hardware Back, or tap scrim outside tiles |
| Locale tile | Globe glyph; inactive unless the app supplies locale jump support |
| Helpers | `MetroJumpListLogic.sortKey` / `activeLetters` / `showSectionMarkers` / `diagonalIndex`; section anchors use `MetroLetterTile` |
| Sticky section markers | Letter markers **pin** at the top of the scroll viewport while that section's rows scroll underneath. The next letter's header **pushes** the previous marker up and replaces it (classic LongListSelector sticky headers). Implement with `metroStickyLetterHeader` — never plain `item` for letter markers. Give the sticky content an opaque theme background so rows do not show through. |
| Entrance | Each tile flips in around its **horizontal center** (`rotationX` 90° → 0°, 300ms ease-out). Stagger by diagonal (`row + col`) from top-left at 40ms steps. Shared primitive: `MetroDiagonalFlip` (also used by Settings accents picker; support `exiting` for the reverse 0° → 90° wave). Jump list passes `hapticOnEnter` so each letter fires a light `TextHandleMove` tick as its flip starts. |
| Search mode | While an inline list search field is active, **omit** letter section markers (`showSectionMarkers(false)`). Jump list is unavailable until search is dismissed. App-list search uses the **focused TextBox** chrome (white fill + accent border); matching characters in result labels use accent. |

**Agent rule:** Do not reimplement jump grids in apps. Import `MetroJumpList` from `metro-ui-android`. Do not invent per-app sticky-header logic — use `metroStickyLetterHeader` for every alphabet-grouped list.

---

### 6.19 ListPicker / dropdown (`MetroListPicker`)

WP8.1 settings ListPicker — inline expand, **not** a Material menu, dialog radio list, or full-page option sheet for short lists.

| Property | Spec |
|----------|------|
| Label | Optional secondary text above the field (`ListItemSubtitle`) |
| Collapsed field | Full-width rectangle, **2dp** primary-text border, **0dp** corners, transparent fill |
| Collapsed value | Primary text, body size, left-aligned; **no** chevron / arrow |
| Touch | Entire bordered rectangle; min height 44dp |
| Expanded panel | **Inverted** fill (primary text color as background — white on dark, black on light) |
| Expanded options | Vertical list; selected = **accent** text; unselected = theme **background** color (black on white panel) |
| Expansion | Inline — pushes content below; does **not** open a dialog or popup page |
| Expand / collapse motion | Height wipe, **250ms** ease-in-out (`MetroTransitions.PivotSwitchMs` / `PivotEasing`) |
| Long lists | Scroll within ~6 visible rows |
| Dismiss | Select an option, or hardware Back |
| Drill-in | For huge catalogs (e.g. all locales), use collapsed chrome + `onOpen` navigation — still no Material dropdown |
| Error | 2dp red (`#E51400`) border on the collapsed field |
| Anti-pattern | `ExposedDropdownMenu`, dialog radio lists, chevron glyphs, rounded menus |

**Agent rule:** Settings and form “dropdowns” must use `MetroListPicker`. Do not wrap options in `MetroMessageDialog` or JetPref/Material menus.

---

### 6.20 App picker / quick-status slot (`MetroAppPickerScreen`, `MetroAppSlotButton`)

WP8.1 lock-screen settings — pick an app from a full-page list; empty quick-status slots show a plus in a bordered square.

| Control | Spec |
|---------|------|
| **Choose app page** | Secondary surface (`#1F1F1F` dark); small caps header (`MetroAppTitle`); vertical list; first row **none** (accent when selected); app names use `ListItemTitle` (24sp), single line, clip at screen edge |
| **Navigation** | Drill-in from settings (not inline expand); Back returns without saving unless a row was tapped |
| **Quick-status slot** | **48dp** square, **2dp** border, **0dp** corners, transparent fill; assigned app = white monochrome glyph (~55% of slot); empty = `MetroSystemIconType.Add` at ~52% (no circle) |
| **Slot row** | Five equal columns; slot *n* lives in column *n*; empty columns stay blank (lock) or show `+` (setup) — never `SpaceBetween` |
| **Lock counts** | Naked numeral beside glyph; cap at `99+` |

**Agent rule:** Any “choose an app” sheet with more than ~6 options must use `MetroAppPickerScreen`, not `MetroListPicker` inline expand or Material menus.

---

### 6.21 Icon pack picker (`MetroIconPackPickerScreen`)

Android launcher affordance (not WP8.1) — pick an installed icon pack from Settings → start+theme. Same page chrome as §6.20: secondary surface, small-caps header, **none** first, then pack labels. Collapsed entry point stays `MetroListPicker` with `onOpen` (drill-in).

| Property | Spec |
|----------|------|
| Collapsed field | Identical to §6.19 ListPicker; does **not** expand inline |
| Choose pack page | Delegates to `MetroAppPickerScreen` chrome via `MetroIconPackPickerScreen` |
| Discovery | Theme intents (`org.adw.launcher.THEMES`, GO / Nova equivalents) via `MetroIconPacks` |
| Persistence | `MetroPreferences.icon_pack_package` (null = system icons) |

**Agent rule:** Do not invent a Material dialog or inline mega-list for icon packs.

---

### 6.22 Message bubble (`MetroMessageBubble`)

WP8.1 Messaging conversation chrome — square body + right-triangle tail. Used by Messaging and Conversations.

| Property | Spec |
|----------|------|
| Corner radius | **0dp** — sharp square body |
| Max width | ~82% of row |
| Incoming | Left-aligned; full system accent fill; tail on **top-left** pointing up/left |
| Outgoing | Right-aligned; accent darkened ~30% (`metroOutgoingBubbleColor`); tail on **bottom-right** pointing down/right |
| Composer | Outgoing shape; light gray fill (`MetroComposerBubbleColor`); dark hint/text |
| Content | Body text + optional timestamp (subtitle, end-aligned, ~75% opacity on accent content color) |
| Padding | 12dp horizontal, 10dp vertical inside the body |

**Don't:** Rounded chat pills, Material elevation cards, circular avatars as bubble chrome, left/right “cloud” shapes.

**Toolkit:** `MetroMessageBubble`, `MetroMessageBubbleKind`, `metroIncomingBubbleColor`, `metroOutgoingBubbleColor`, `MetroComposerBubbleColor`.

---

## 7. System chrome (shell apps)

### 7.1 Status bar

- Height **32dp**; clock right-aligned by default
- Tap tray → all indicators slide in **8s** then hide
- No Material status styling

### 7.2 Navigation bar (soft keys)

- **Back** (chevron), **Start** (Windows logo), **Search** (magnifier)
- Bar **48dp**; icons monochrome per theme
- Back navigates page stack — never backspace in text fields

---

## 8. Motion

| Animation | Duration | Easing |
|-----------|----------|--------|
| Page forward / back | 300ms | Ease-out |
| Pivot switch | 250ms | Ease-in-out |
| List / content press nudge | snap in / ~90ms out | Ease-out; ~6dp down-left; `metroClickable` fires onClick immediately |
| App bar show/hide | 200ms | Slide from bottom |
| Live tile flip | 600ms | Turnstile |
| Status tray | 200ms/icon staggered L→R | Hold 5000ms then staggered exit up |
| Page pivot load | 200ms enter / 280ms exit | Ease-out; enter `rotateY` 22.5° → 0°, translate x +15% → 0 (hinge x 0); exit tilt-back `rotateY` 0° → −28°, translate x 0 → −15%, hinge x +15%, softer camera, fade. **In-app drill-ins:** every non-root page uses `MetroSubpageHost` + `MetroPagePivotLoad` (enter + exit). Do **not** apply to Start/launcher tile motion, panorama hub roots that already own intro motion, or shell overlay surfaces (lock screen, volume HUD, status tray, toast, soft keys, incoming/in-call). Shell **setup/config** activities and their subpages **do** use it. |
| App launch continuum | 500ms outer / 350ms inner enter; 280ms exit | Disco Start-tile match via `MetroAppLaunchPivot`: enter outer `rotateY` 70° → 0° + inner `translateX(60dp)` → 0 (alpha snaps on; open splash uses `enterVisibleImmediately`); exit `rotateY` 0° → −40°, slide −25% width, opacity holds then drops, left-edge hinge. **App open:** Start/app-list peel first, then [MetroAppOpenSplash] (`onEnterComplete` starts the target after the swing so Start stays resumed); suite apps flip out with [MetroAppPivotShell]. Constants: `MetroTransitions.TilePivot*`. |
| Page pivot swing | 200ms enter / 280ms exit | Hinge `rotateY` 50° → 0° + fade, **no** X slide; closer camera (0.55× width). `MetroPagePivotSwing` — shared-hinge swings (not Start tiles; those use Disco continuum / `MetroAppLaunchPivot`). `skipEnter` holds rest without disposing content |
| Staggered list pivot | 500ms/350ms enter; 160ms exit; 50ms enter / 20ms exit stagger | Same Disco continuum as Start tiles (`MetroAppLaunchPivot`). Chrome at index 0; rows cascade in. Tap → snappy top-down exit via `MetroListPivotController.requestExit` (exit stagger cap 8). Scroll-ins past their slot time appear at rest (no blink). |
| Panorama hub intro | Brand 600ms / body 800ms | Soft ease-out (`cubic-bezier(0.25, 0.46, 0.45, 0.94)`). Brand: slide from +100% width + fade (200ms delay). Body: left-hinge `rotateY` 30° → 0°, slide +80% → 0, fade (50ms delay). `MetroPanoramaBrandEnter` + `MetroPanoramaBodyEnter` |

Show progress for operations **> 500ms**. No Material shared-element transitions.

**Toolkit:** `MetroTransitions`, `MetroPagePivotLoad`, `MetroPagePivotSwing`, `MetroStaggeredPivotEnter`, `MetroAppLaunchPivot`, `MetroAppOpenSplash`, `MetroAppPivotShell`, `MetroSubpageHost`, `MetroPanoramaBrandEnter`, `MetroPanoramaBodyEnter`, `Modifier.metroClickable()`, `Modifier.metroPressNudge()`.

**Animation suite** (decorative / feedback, not page chrome): `MetroAnimationSuite` + named composables such as `MetroBiometricAnimation` (`biometric` — Windows Hello–style face success).

---

## 9. Icons and imagery

| Rule | Spec |
|------|------|
| Style | Simple geometry, monochromatic, real-world metaphors |
| Detail | Minimal fine lines |
| System icons | 26×26dp effective, single color |
| Shadows | **None** on icons |
| Photography | Full-bleed; square crop; no rounded frames |
| Splash | Full-screen image, no readable text, ≤ 3s |

### Shared suite icon set

All Metro apps use the same icon catalog from `metro-ui-android`. Do not ship duplicate vectors or invent local Canvas glyphs for icons that already exist.

**Stroke language (WP8.1 Segoe UI Symbol):** chrome glyphs use a medium stroke (`~4%` of icon min-dimension; matches measured WP8.1 ring/glyph weight on `system_icon_close_check_wp81.png`) with **square terminals** (`StrokeCap.Butt`) and **sharp corners** (`StrokeJoin.Miter`). Do not use thin Material-style round-capped strokes for app-bar / smartbar / SIP chrome.

| Need | Use |
|------|-----|
| App bar / chrome action (add, search, phone, heart, heart-slash, share, save, download, attach, mic, …) | `MetroSystemIconType` via `MetroAppBarIcon` / `MetroSystemIcon` |
| SIP / keyboard chrome (shift, backspace, enter, emoji) | `MetroSystemIconType.Shift` / `ShiftLocked` / `Backspace` / `Enter` / `Emoji` (`showCircle = false` on keys) |
| Smartbar / extra actions (undo, redo, settings, clipboard, …) | `MetroSystemIconType.Undo` / `Redo` / `Settings` / `Clipboard` / `Copy` / `Cut` / `Paste` / `SelectAll` / `Language` / `KeyboardHide` / `Send` / `Autocorrect` / `Chevron*` (`showCircle = false`) |
| Status tray Wi-Fi (hub + 3 quarter-arcs, outer clips box) | `MetroSystemIconType.Wifi` / `drawMetroWifiGlyph` (live bands via `filledBands`) |
| Media transport (play, shuffle, queue, …) | `MetroMediaGlyph` / `MetroMediaGlyphIcon` |
| Suite app identity (Phone, Mail, Photos, Hub, …) | `MetroAppGlyphs` (`metro_app_*` drawables) |
| Third-party WP tile overrides (Gmail, WhatsApp, …) | `MetroAppGlyphs.tileOverride` (`metro_tile_*`) |
| Notification small icons | `MetroAppGlyphs.notificationForPackage` (`metro_notification_*`) |

**Agent rule:** If an icon is missing from the catalog, add it to the toolkit (and document it here) before using it in an app. App `ic_launcher_foreground` resources should alias the matching `metro_app_*` drawable.

---

## 10. Copy and voice

| Pattern | Rule |
|---------|------|
| Voice | Human, friendly, concise — not "Error code 4B696C626F" |
| Buttons | Verbs, ≤ 2 words |
| Questions | Avoid in labels; OK in dialog titles |
| Ellipsis | Progress only ("syncing…"), never in button labels |
| Periods | Not on checkbox/radio labels |

---

## 11. Decision tree for agents

```
Need an action control?
├─ Primary, frequent, fits icon? → App bar icon button (circular press)
├─ Secondary or hard to iconize? → App bar menu text item
├─ In-page commit / dialog? → Border text button (square corners)
├─ In-page icon-only? → Icon button with circular press
├─ Navigation to another page? → Hyperlink or list item
└─ On/off setting? → ToggleSwitch (sharp rectangle) — not checkbox

Need a container shape?
├─ Start screen cell? → Tile (sharp rectangle)
├─ Settings row? → List item (sharp rectangle)
├─ Modal? → Message dialog (sharp rectangle)
└─ Photo? → Full-bleed rectangle (never rounded card)
```

---

## 12. Anti-patterns (lint failures)

| Wrong | Right |
|-------|-------|
| `FloatingActionButton` | App bar icon |
| `Card` with `elevation` | Flat list row or hub section |
| `RoundedCornerShape(12.dp)` on buttons | `MetroBorderButton` @ 0dp **or** circular icon press |
| `NavigationBar` / drawer | Pivot, panorama, or hub |
| `Snackbar` | Message dialog or system toast stub |
| `TopAppBar` | Bottom `MetroAppBar` |
| Roboto in chrome | Noto Sans via `MetroText` |
| Text-only button in app bar icon row | Move to menu or use border button in content |
| Pure black/white tile | Tinted tile color from palette |
| `MetroBorderButton(…, modifier = Modifier.fillMaxWidth())` | Hug-label + flush left (`padding(horizontal = 12.dp)` on setup screens) |
| `Column(Modifier.padding(horizontal)) { MetroAppTitle(…) }` | Unpadded Column; `MetroAppTitle` owns 12dp start; pad siblings per-child |
| Bare `Modifier.clickable { }` / `combinedClickable` (default indication) | `Modifier.metroClickable` (press nudge) or chrome-specific press with `indication = null` (§5.4) |
| Square darkened wash / text dim on content tap | Press nudge only — never Material ripple |

---

## 13. Toolkit component index

| UX spec section | Composable | Status |
|-----------------|------------|--------|
| §6.1 Tile | `MetroTile` | Implemented |
| §6.2 App bar | `MetroAppBar` | Implemented |
| §6.3 Border button | `MetroBorderButton` | Implemented |
| §6.4 Icon button | `MetroIconButton` | Planned |
| §6.5 Hyperlink | `MetroHyperlink` | Planned |
| §6.6 List item | `MetroListItem` | Planned |
| §6.7 Pivot | `MetroPivot` | Planned |
| §6.8 Panorama | `MetroPanorama` | Implemented |
| §6.9 Toggle | `MetroToggleSwitch` | Implemented |
| §6.10 Checkbox | `MetroCheckBox`, `MetroMultiSelectList` | Implemented |
| §6.11 Radio | `MetroRadioButton` | Planned |
| §6.12 Text box | `MetroTextBox` | Implemented |
| §6.13 Slider | `MetroSlider`, `MetroStepSlider`, `MetroBarStepSlider` | Implemented |
| §6.14 Progress | `MetroProgressBar` | Planned |
| §6.14a Loading screen | `MetroLoadingScreen`, `MetroLoadingDots`, `MetroSplashLoadingScreen` | Implemented |
| §6.15 Dialog | `MetroMessageDialog` | Done |
| §6.16 Hub | `MetroHub` | Planned |
| §6.17 Page header | `MetroPageHeader` | Implemented |
| §6.18 Jump list | `MetroJumpList`, `MetroLetterTile`, `MetroJumpListLogic`, `metroStickyLetterHeader` | Implemented |
| §6.19 ListPicker | `MetroListPicker` | Implemented |
| §6.20 App picker | `MetroAppPickerScreen`, `MetroAppSlotButton` | Implemented |
| §6.21 Icon pack picker | `MetroIconPackPickerScreen` | Implemented |
| §6.22 Message bubble | `MetroMessageBubble` | Implemented |
| Theme / color | `MetroTheme`, `MetroColors` | Implemented |
| Typography | `MetroText`, `MetroTextStyle` | Implemented |
| Motion | `MetroTransitions` | Implemented |
| Press feedback | `Modifier.metroClickable`, `Modifier.metroPressNudge` | Implemented |
| Animation suite | `MetroAnimationSuite`, `MetroBiometricAnimation` | Implemented |

**Rule:** Apps must not reimplement these primitives locally. Import from `metro-ui-android`.

---

## 14. Verification

Agents must confirm UI work against this document **and** [`docs/DESIGN-CHECKLIST.md`](../../docs/DESIGN-CHECKLIST.md) before marking tasks complete.

```bash
./scripts/verify-toolkit.sh metro-ui-android   # toolkit changes
./scripts/verify-app.sh <name>                 # app UI changes
```

Harness gate: `metro-test-harness/scripts/check-ux-language.sh` verifies this file exists and is linked from agent docs.
