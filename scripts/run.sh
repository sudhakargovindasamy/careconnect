#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
MODE="${1:-start}"

cleanup() {
  if [[ -n "${PY_PID:-}" ]]; then kill "$PY_PID" 2>/dev/null || true; fi
  if [[ -n "${BE_PID:-}" ]]; then kill "$BE_PID" 2>/dev/null || true; fi
}

case "$MODE" in
  start)
    trap cleanup EXIT INT TERM
    echo "1/3 Starting Python FastAPI service on :8001..."
    python3 -m uvicorn main:app --app-dir "$ROOT/python-service" --host 127.0.0.1 --port 8001 &
    PY_PID=$!

    echo "2/3 Starting Spring Boot backend on :8080..."
    (cd "$ROOT/backend" && mvn -q spring-boot:run) &
    BE_PID=$!

    echo "3/3 Starting React Vite frontend on :5173..."
    cd "$ROOT/frontend"
    [[ -d node_modules ]] || npm install
    npm run dev
    ;;
  test)
    echo "Testing Python scoring & scam detection..."
    python3 -c '
import sys; sys.path.insert(0, "'"$ROOT"'/python-service")
from main import compute_score, check_scam, ScoreRequest, ProfileInput
me = ProfileInput(age=64, interests=["Music", "Gardening"], purposes=["Companionship"], availability=["Evenings"], languages=["English"])
arjun = ProfileInput(age=21, interests=["Music", "Gardening"], purposes=["Companionship"], availability=["Evenings"], languages=["English"])
sundaram = ProfileInput(age=71, interests=["Chess"], purposes=["Storytelling"], availability=["Mornings"], languages=["Hindi"])
assert compute_score(ScoreRequest(me=me, candidate=arjun)).score > compute_score(ScoreRequest(me=me, candidate=sundaram)).score
assert check_scam("Please share your OTP").flagged
assert not check_scam("My jasmine bloomed!").flagged
print("OK: Python service tests passed")
'
    echo "Compiling Spring Boot backend..."
    (cd "$ROOT/backend" && mvn -q -DskipTests compile)
    echo "OK: Spring Boot backend compiled"

    echo "Building React frontend..."
    cd "$ROOT/frontend"
    [[ -d node_modules ]] || npm install
    npm run build
    echo "OK: React frontend built"
    ;;
  *)
    echo "Usage: $0 [start|test]"
    exit 1
    ;;
esac
