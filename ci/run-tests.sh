#!/usr/bin/env bash
# Starts the RWA application and runs the full Maven test suite against it.
# Run from the repository root. Extra arguments are passed to "mvn test".
set -euo pipefail

mkdir -p target

echo ">>> Installing RWA dependencies"
# husky 7 (RWA postinstall) fails when .git is in a parent folder; the ceiling makes git ignore it
(cd RWA && GIT_CEILING_DIRECTORIES="$(pwd)/.." npm ci --legacy-peer-deps --no-audit --no-fund)

echo ">>> Starting RWA application (database is seeded by npm start)"
(cd RWA && exec setsid npm start) > target/app.log 2>&1 &
APP_PID=$!

stop_app() {
  kill -TERM -- "-${APP_PID}" 2>/dev/null || true
}
trap stop_app EXIT

wait_for() {
  local url=$1
  for _ in $(seq 1 120); do
    if curl -s -o /dev/null "$url"; then
      echo "Ready: $url"
      return 0
    fi
    sleep 2
  done
  echo "Timed out waiting for $url" >&2
  tail -n 50 target/app.log >&2
  return 1
}

wait_for http://localhost:3001
wait_for http://localhost:3000

echo ">>> Running tests"
rc=0
mvn -B -ntp test -Dheadless=true "$@" || rc=$?

echo ">>> Generating the Allure report"
allure generate target/allure-results -o target/allure-report --clean --single-file \
  || echo "Allure report could not be generated" >&2

exit "$rc"
