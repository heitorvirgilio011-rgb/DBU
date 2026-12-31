#!/usr/bin/env bash
# TX242: deterministic Gradle toolchain probe for the isolated Forge 1.20.1 lab.
set -euo pipefail

: "${JAVA_HOME:?JAVA_HOME must point to the runner JDK 17 installation}"
test -x "$JAVA_HOME/bin/java"

"$JAVA_HOME/bin/java" -version 2>&1
printf 'TX242_EXPECTED_JAVA_HOME=%s\n' "$JAVA_HOME"

# Keep arguments as separate shell words; avoid YAML-escaped continuation sequences.
./gradlew --no-daemon \
  "-Dorg.gradle.java.installations.auto-detect=false" \
  "-Dorg.gradle.java.installations.paths=$JAVA_HOME" \
  -q javaToolchains

echo "TX242_TOOLCHAIN_PROBE_COMMAND_COMPLETED"
