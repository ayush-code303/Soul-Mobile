#!/usr/bin/env bash
# The first unlock of the day with an earliest time (FirstUnlock): which unlock counts, and what a changed time does.
#   tools/unlock-test.sh     needs a JDK (javac and java, 8 or newer)
set -eu
cd "$(dirname "$0")/.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac -encoding UTF-8 -d "$out" app/src/main/java/app/soul/mobile/FirstUnlock.java tools/UnlockTest.java
java -cp "$out" app.soul.mobile.UnlockTest
