#!/usr/bin/env bash
# Which changes of a button's label after an approval card make it another button (SameLabel.java), on a computer.
#   tools/same-label-test.sh     needs a JDK (javac and java)
set -eu
cd "$(dirname "$0")/.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac -encoding UTF-8 -d "$out" app/src/screen/java/app/soul/mobile/SameLabel.java tools/SameLabelTest.java
java -cp "$out" app.soul.mobile.SameLabelTest
