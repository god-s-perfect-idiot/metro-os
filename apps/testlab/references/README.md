# Test Lab — reference materials

**Start with [`guides/blueprint.md`](guides/blueprint.md)** — authoritative page and interaction spec.

Agents must read the blueprint before changing UI in `apps/testlab/`.

Test Lab has **no Windows Phone 8.1 equivalent** — it is a dev-only gallery of the shared toolkit. Its visual truth is therefore the toolkit's own per-control spec, not a WP8.1 capture. See [`known-gaps.md`](known-gaps.md).

## Folder layout

```
references/
├── README.md
├── web-resources.md       # Where each control's WP8.1 reference lives
├── guides/
│   └── blueprint.md       # Authoritative — pages, layout, interactions
├── images/                # (intentionally empty — see known-gaps.md)
└── known-gaps.md          # Why there are no per-page captures + workaround
```

## Reading order

1. `guides/blueprint.md` — what to build
2. `AGENTS.md` + app `README.md` — contracts and verify gates
3. `toolkits/metro-ui-android/METRO-UX-LANGUAGE.md` — what each control must look like
4. `known-gaps.md` — why `images/` has no captures
5. `web-resources.md`

## Reference research (Phase 0) status

- [x] Every page in `guides/blueprint.md` is listed with its reference source.
- [x] `web-resources.md` points each page at the control's authoritative spec and the app whose references hold the real WP8.1 captures.
- [x] No per-page captures exist for a gallery; documented in `known-gaps.md` with workaround (use the capture owned by the app that consumes each control).

## Image catalog

_No images are stored for this app. Each section's real WP8.1 captures live in the reference folders listed in `web-resources.md`._

## Agent workflow

```
Reference: apps/testlab/references/guides/blueprint.md
Visual:    the capture named for the page in web-resources.md
```
