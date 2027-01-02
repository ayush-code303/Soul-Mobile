#!/usr/bin/env bash
# What Buddy Code waits for from the app that lends the phone's screen (CallTable), on a computer with a fake clock and a
# fake pipe behind the real outbox: which call an answer reaches, and how a call ends when the connection does.
#   tools/call-table-test.sh     needs a JDK (javac and java, 8 or newer)
set -eu
cd "$(dirname "$0")/.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
pair=app/src/pair/java/app/soul/mobile
javac -encoding UTF-8 -d "$out" app/src/main/java/app/soul/mobile/RunControl.java \
  "$pair"/McpProtocol.java "$pair"/McpPipe.java "$pair"/McpOutbox.java \
  app/src/play/java/app/soul/mobile/CallTable.java tools/CallTableTest.java
java -cp "$out" app.soul.mobile.CallTableTest
