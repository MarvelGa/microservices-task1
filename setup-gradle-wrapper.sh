#!/usr/bin/env bash
# Fetch the official Gradle wrapper launchers and JAR, not a substitute wrapper.
# Run once on macOS/Linux from the extracted project, with internet access.
set -euo pipefail
cd "$(dirname "$0")"
version=8.14.3
expected=7d3a4ac4de1c32b59bc6a4eb8ecb8e612ccd0cf1ae1e99f66902da64df296172
base="https://raw.githubusercontent.com/gradle/gradle/v${version}"
tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT
fetch() {
    curl --fail --silent --show-error --location --proto '=https' --proto-redir '=https' --retry 2 --connect-timeout 15 --max-time 120 "$1" -o "$2"
}
fetch "$base/gradle/wrapper/gradle-wrapper.jar" "$tmp/gradle-wrapper.jar"
if command -v shasum >/dev/null 2>&1; then
    actual="$(shasum -a 256 "$tmp/gradle-wrapper.jar" | awk '{print $1}')"
else
    actual="$(sha256sum "$tmp/gradle-wrapper.jar" | awk '{print $1}')"
fi
if [[ "$actual" != "$expected" ]]; then
    echo 'Gradle Wrapper JAR checksum mismatch. No wrapper files installed.' >&2
    exit 1
fi
fetch "$base/gradlew" "$tmp/gradlew"
fetch "$base/gradlew.bat" "$tmp/gradlew.bat"
mkdir -p gradle/wrapper
install -m 644 "$tmp/gradle-wrapper.jar" gradle/wrapper/gradle-wrapper.jar
install -m 755 "$tmp/gradlew" gradlew
install -m 644 "$tmp/gradlew.bat" gradlew.bat
printf 'Official Gradle %s Wrapper installed. Run ./gradlew --version next.\n' "$version"
