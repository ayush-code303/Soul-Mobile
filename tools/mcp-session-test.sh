#!/usr/bin/env bash
# Buddy Code's connection in Buddy MCP (McpSession), and the outbox both apps send through (McpOutbox), on a computer
# with a fake clock and a fake pipe: ids, limits, Stop, the waiting card, each way a session ends, and what becomes of
# messages that don't get through.
#   tools/mcp-session-test.sh     needs a JDK (javac and java, 8 or newer)
set -eu
cd "$(dirname "$0")/.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
pair=app/src/pair/java/app/soul/mobile
javac -encoding UTF-8 -d "$out" app/src/main/java/app/soul/mobile/RunControl.java \
  "$pair"/McpProtocol.java "$pair"/McpPipe.java "$pair"/McpOutbox.java \
  mcp-app/src/main/java/app/soul/mobile/McpSession.java mcp-app/src/main/java/app/soul/mobile/McpControl.java \
  mcp-app/src/main/java/app/soul/mobile/RiskHold.java tools/McpSessionTest.java
java -cp "$out" app.soul.mobile.McpSessionTest
