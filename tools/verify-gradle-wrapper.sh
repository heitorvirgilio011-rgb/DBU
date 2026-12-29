#!/usr/bin/env sh
set -eu
EXPECTED='3b8a25775a69158b5ad2b1d17a80a88dc7b40a352a73eb27d06c612a7ce68e98'
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
JAR="$ROOT/mod/gradle/wrapper/gradle-wrapper.jar"
[ -f "$JAR" ] || { echo "BLOCKED: Wrapper JAR not found: $JAR" >&2; exit 2; }
if command -v sha256sum >/dev/null 2>&1; then
  ACTUAL=$(sha256sum "$JAR" | awk '{print $1}')
elif command -v shasum >/dev/null 2>&1; then
  ACTUAL=$(shasum -a 256 "$JAR" | awk '{print $1}')
else
  echo "BLOCKED: install sha256sum or shasum; Wrapper was not executed." >&2
  exit 2
fi
printf 'file=%s\nexpected=%s\nactual=%s\n' "$JAR" "$EXPECTED" "$ACTUAL"
[ "$ACTUAL" = "$EXPECTED" ] || { echo "BLOCKED: Gradle Wrapper JAR SHA-256 mismatch." >&2; exit 1; }
echo "PASS: official Gradle 9.8.2 Wrapper JAR checksum matches."
