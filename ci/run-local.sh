#!/usr/bin/env bash
# Builds the image (if missing) and runs the whole pipeline flow locally with Podman.
# The project is copied into the container, so node_modules, target and the database
# files on your machine are not touched. Reports are copied to target/ci-reports.
set -euo pipefail

cd "$(dirname "$0")/.."
IMAGE=${IMAGE:-localhost/rwa-tests:latest}

if ! podman image exists "$IMAGE"; then
  podman build -t "$IMAGE" -f Containerfile .
fi

rm -rf target/ci-reports
mkdir -p target/ci-reports

podman run --rm --shm-size=1g \
  -v "$PWD":/src:ro \
  -v "$PWD/target/ci-reports":/reports \
  -v rwa-m2:/root/.m2 \
  -v rwa-npm:/root/.npm \
  "$IMAGE" bash -c '
    tar -C /src --exclude=./target --exclude=./RWA/node_modules -cf - . | tar -C /work -xf -
    rc=0
    ci/run-tests.sh "$@" || rc=$?
    cp -r target/allure-report target/surefire-reports target/test-artifacts target/cucumber target/app.log /reports/ 2>/dev/null || true
    exit $rc
  ' bash "$@"
