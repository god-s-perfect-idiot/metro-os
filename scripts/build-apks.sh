#!/usr/bin/env bash
# Build debug (or release) APKs for every complete metro-os app.
#
# "Complete" means the Android project is present and buildable:
#   apps/<name>/app/ exists and apps/<name>/gradlew is executable.
# Docs-only apps (no Gradle project) are skipped.
#
# Usage:
#   ./scripts/build-apks.sh                 # build all complete apps
#   ./scripts/build-apks.sh launcher photos # build named apps only
#   ./scripts/build-apks.sh --list          # print complete apps, no build
#   ./scripts/build-apks.sh --release       # assembleRelease instead of debug
#   ./scripts/build-apks.sh --continue-on-error
#
# Dev-only apps (scripts/dev-only-apps.txt, e.g. testlab) are NOT in the default set.
# Name them explicitly to build them (debug only); they never write to deploy/apks/.
#
# Outputs (gitignored under deploy/):
#   apps/<name>/deploy/app-debug.apk   (or app-release-unsigned.apk)
#   deploy/apks/<name>-debug.apk       (suite collection copy — released apps only)
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
# shellcheck source=lib/metro-common.sh
source "$ROOT/scripts/lib/metro-common.sh"

# Same tier order as verify-all.sh
APP_ORDER=(
  launcher shell lockscreen
  music
  photos calendar messaging people dialer settings calculator clock files hub widgets conversations feedback
)

BUILD_VARIANT="debug"
GRADLE_TASK=":app:assembleDebug"
LIST_ONLY=0
CONTINUE_ON_ERROR=0
REQUESTED=()

while [[ $# -gt 0 ]]; do
  case "$1" in
    --list)
      LIST_ONLY=1
      ;;
    --release)
      BUILD_VARIANT="release"
      GRADLE_TASK=":app:assembleRelease"
      ;;
    --continue-on-error)
      CONTINUE_ON_ERROR=1
      ;;
    -h|--help)
      sed -n '2,22p' "$0"
      exit 0
      ;;
    -*)
      echo "Unknown option: $1" >&2
      echo "Usage: $0 [--list] [--release] [--continue-on-error] [app-name...]" >&2
      exit 2
      ;;
    *)
      REQUESTED+=("$1")
      ;;
  esac
  shift
done

is_complete_app() {
  local name="$1"
  local dir="$ROOT/apps/$name"
  [[ -d "$dir/app" && -x "$dir/gradlew" ]]
}

list_complete_apps() {
  local name
  if [[ ${#REQUESTED[@]} -gt 0 ]]; then
    for name in "${REQUESTED[@]}"; do
      if ! is_complete_app "$name"; then
        echo "ERROR: apps/$name is not a complete (buildable) app" >&2
        echo "       Need apps/$name/app/ and apps/$name/gradlew" >&2
        return 1
      fi
      echo "$name"
    done
    return 0
  fi

  for name in "${APP_ORDER[@]}"; do
    if is_complete_app "$name"; then
      echo "$name"
    fi
  done

  # Any extra scaffolded apps not in APP_ORDER
  local dir
  for dir in "$ROOT"/apps/*/; do
    name="$(basename "$dir")"
    [[ "$name" == "_template" ]] && continue
    # Dev-only apps (scripts/dev-only-apps.txt) are never part of the default/release set.
    metro_is_dev_only_app "$name" && continue
    local known=0
    local ordered
    for ordered in "${APP_ORDER[@]}"; do
      if [[ "$ordered" == "$name" ]]; then
        known=1
        break
      fi
    done
    if [[ "$known" -eq 0 ]] && is_complete_app "$name"; then
      echo "$name"
    fi
  done
}

apk_build_path() {
  local app_dir="$1"
  local dir candidate
  if [[ "$BUILD_VARIANT" == "debug" ]]; then
    dir="$app_dir/app/build/outputs/apk/debug"
    for candidate in \
      "$dir/app-debug.apk" \
      "$dir/app-universal-debug.apk" \
      "$dir/app-arm64-v8a-debug.apk"; do
      if [[ -f "$candidate" ]]; then
        echo "$candidate"
        return 0
      fi
    done
    echo "$dir/app-debug.apk"
  else
    dir="$app_dir/app/build/outputs/apk/release"
    # Prefer unsigned release naming from AGP; fall back to signed / universal splits
    for candidate in \
      "$dir/app-release-unsigned.apk" \
      "$dir/app-release.apk" \
      "$dir/app-universal-release-unsigned.apk" \
      "$dir/app-universal-release.apk" \
      "$dir/app-arm64-v8a-release-unsigned.apk" \
      "$dir/app-arm64-v8a-release.apk"; do
      if [[ -f "$candidate" ]]; then
        echo "$candidate"
        return 0
      fi
    done
    echo "$dir/app-release-unsigned.apk"
  fi
}

apk_deploy_name() {
  if [[ "$BUILD_VARIANT" == "debug" ]]; then
    echo "app-debug.apk"
  else
    echo "app-release.apk"
  fi
}

apk_suite_name() {
  local name="$1"
  if [[ "$BUILD_VARIANT" == "debug" ]]; then
    echo "${name}-debug.apk"
  else
    echo "${name}-release.apk"
  fi
}

APPS=()
while IFS= read -r _app; do
  [[ -n "$_app" ]] && APPS+=("$_app")
done < <(list_complete_apps)

if [[ ${#APPS[@]} -eq 0 ]]; then
  echo "ERROR: no complete apps found under apps/" >&2
  exit 1
fi

# Dev-only apps are debug-only and must never reach a release build.
for app in "${APPS[@]}"; do
  if metro_is_dev_only_app "$app" && [[ "$BUILD_VARIANT" == "release" ]]; then
    echo "ERROR: apps/$app is dev-only (scripts/dev-only-apps.txt) — --release builds are refused" >&2
    exit 1
  fi
done

# Purge stale dev-only copies from the release asset folder (gh release upload deploy/apks/*).
if [[ "$LIST_ONLY" -eq 0 ]]; then
  while IFS= read -r _dev; do
    [[ -n "$_dev" ]] && rm -f "$ROOT/deploy/apks/${_dev}-"*.apk
  done < <(metro_dev_only_apps)
fi

echo "==> build-apks: ${#APPS[@]} complete app(s) ($BUILD_VARIANT)"
for app in "${APPS[@]}"; do
  echo "  - $app"
done

if [[ "$LIST_ONLY" -eq 1 ]]; then
  exit 0
fi

# Keyboard (AGP 9) cannot includeBuild AGP 8 toolkits — it reads mavenLocal.
# Publish toolkits first whenever keyboard is in the build set.
needs_maven_local=0
for app in "${APPS[@]}"; do
  if [[ "$app" == "keyboard" ]]; then
    needs_maven_local=1
    break
  fi
done
if [[ "$needs_maven_local" -eq 1 ]]; then
  echo ""
  echo "==> publish toolkits → mavenLocal (required by keyboard)"
  (cd "$ROOT/toolkits/metro-system-sdk" && ./gradlew publishToMavenLocal --quiet)
  (cd "$ROOT/toolkits/metro-ui-android" && ./gradlew publishToMavenLocal --quiet)
fi

SUITE_DIR="$ROOT/deploy/apks"
mkdir -p "$SUITE_DIR"

BUILT=()
FAILED=()
RESULTS="[]"

for app in "${APPS[@]}"; do
  app_dir="$ROOT/apps/$app"
  echo ""
  echo "--- $app"
  echo "==> $GRADLE_TASK"

  if (cd "$app_dir" && ./gradlew "$GRADLE_TASK" --quiet); then
    build_apk="$(apk_build_path "$app_dir")"
    # Resolve path after build (release may be unsigned or signed)
    if [[ "$BUILD_VARIANT" == "release" ]]; then
      if [[ -f "$app_dir/app/build/outputs/apk/release/app-release-unsigned.apk" ]]; then
        build_apk="$app_dir/app/build/outputs/apk/release/app-release-unsigned.apk"
      elif [[ -f "$app_dir/app/build/outputs/apk/release/app-release.apk" ]]; then
        build_apk="$app_dir/app/build/outputs/apk/release/app-release.apk"
      else
        build_apk=""
      fi
    fi

    if [[ -z "${build_apk:-}" || ! -f "$build_apk" ]]; then
      echo "ERROR: APK missing after build for $app" >&2
      FAILED+=("$app")
      RESULTS=$(echo "$RESULTS" | python3 -c "import json,sys; a=json.load(sys.stdin); a.append({'name':'$app','passed':False,'error':'apk_missing'}); print(json.dumps(a))")
      if [[ "$CONTINUE_ON_ERROR" -eq 0 ]]; then
        exit 1
      fi
      continue
    fi

    mkdir -p "$app_dir/deploy"
    deploy_apk="$app_dir/deploy/$(apk_deploy_name)"
    cp -f "$build_apk" "$deploy_apk"
    if metro_is_dev_only_app "$app"; then
      # Dev-only: keep the APK out of deploy/apks/ so release globs can never pick it up.
      suite_apk="$deploy_apk"
      echo "NOTE  $app is dev-only — APK kept in apps/$app/deploy/ (not in deploy/apks/)"
    else
      suite_apk="$SUITE_DIR/$(apk_suite_name "$app")"
      cp -f "$build_apk" "$suite_apk"
    fi

    size="$(wc -c < "$suite_apk" | tr -d ' ')"
    echo "OK  $app → $suite_apk ($size bytes)"
    BUILT+=("$app")
    RESULTS=$(echo "$RESULTS" | python3 -c "import json,sys; a=json.load(sys.stdin); a.append({'name':'$app','passed':True,'apk':'$suite_apk','bytes':$size}); print(json.dumps(a))")
  else
    echo "ERROR: build failed for $app" >&2
    FAILED+=("$app")
    RESULTS=$(echo "$RESULTS" | python3 -c "import json,sys; a=json.load(sys.stdin); a.append({'name':'$app','passed':False,'error':'build_failed'}); print(json.dumps(a))")
    if [[ "$CONTINUE_ON_ERROR" -eq 0 ]]; then
      exit 1
    fi
  fi
done

REPORT="$ROOT/deploy/build-apks-report.json"
python3 - "$REPORT" "$RESULTS" "$BUILD_VARIANT" <<'PY'
import json, sys
from datetime import datetime, timezone
path, results, variant = sys.argv[1], json.loads(sys.argv[2]), sys.argv[3]
failed = [r for r in results if not r.get("passed")]
report = {
    "timestamp": datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ"),
    "variant": variant,
    "passed": len(failed) == 0,
    "built_count": len(results) - len(failed),
    "failed_count": len(failed),
    "results": results,
}
with open(path, "w") as f:
    json.dump(report, f, indent=2)
print(f"Report: {path}")
PY

echo ""
echo "build-apks: built ${#BUILT[@]}/${#APPS[@]} → $SUITE_DIR"
if [[ ${#FAILED[@]} -gt 0 ]]; then
  echo "build-apks: FAILED (${#FAILED[@]}): ${FAILED[*]}" >&2
  exit 1
fi
echo "build-apks: PASSED"
exit 0
