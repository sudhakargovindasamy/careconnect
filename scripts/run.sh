#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
MODE="${1:-preview}"
PORT="${PORT:-8000}"

run_smoke_tests() {
  if command -v node >/dev/null 2>&1; then
    node -e '
      const assert = require("assert");
      const { detectScam, calcAge, isValidEmail, isValidPhone, scorePair, seedState } = require(process.argv[1]);
      const S = seedState();
      const meera = S.users.find(u => u.id === "u_meera");
      const arjun = S.users.find(u => u.id === "u_arjun");
      const sundaram = S.users.find(u => u.id === "u_sundaram");
      assert(scorePair(meera, S.prefs.u_meera, arjun, S.prefs.u_arjun).score > scorePair(meera, S.prefs.u_meera, sundaram, S.prefs.u_sundaram).score);
      assert(calcAge("2000-01-01", new Date("2026-12-27")) >= 18);
      assert(calcAge("2015-01-01", new Date("2026-12-27")) < 18);
      assert(isValidEmail("meera@example.com") && !isValidEmail("a@.b"));
      assert(isValidPhone("+91 98765 43210") && !isValidPhone("abc1234567890"));
      assert(detectScam("send OTP") !== null);
      assert(detectScam("Hello friend") === null);
      console.log("OK: web app smoke tests passed");
    ' "$ROOT/web-preview/app.js"
  else
    echo "WARN: node not found; skipping web smoke tests"
  fi
}

case "$MODE" in
  preview)
    run_smoke_tests
    echo "Starting CareConnect preview at http://localhost:$PORT (Ctrl+C to stop)"
    exec python3 -m http.server "$PORT" -d "$ROOT/web-preview"
    ;;
  test)
    run_smoke_tests
    if [[ -x "$ROOT/gradlew" ]]; then
      (cd "$ROOT" && ./gradlew testDebugUnitTest)
    elif command -v gradle >/dev/null 2>&1; then
      (cd "$ROOT" && gradle testDebugUnitTest)
    else
      echo "INFO: Gradle/Android SDK not installed locally; run unit tests via GitHub Actions or Android Studio."
    fi
    ;;
  android)
    if [[ -x "$ROOT/gradlew" ]]; then
      (cd "$ROOT" && ./gradlew assembleDebug)
    elif command -v gradle >/dev/null 2>&1; then
      (cd "$ROOT" && gradle assembleDebug)
    else
      echo "ERROR: Gradle/Android SDK not installed. Open $ROOT in Android Studio or push to GitHub to trigger Android CI."
      exit 1
    fi
    ;;
  *)
    echo "Usage: $0 [preview|test|android]"
    exit 1
    ;;
esac
