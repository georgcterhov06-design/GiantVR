#!/usr/bin/env sh
set -eu
command -v gradle >/dev/null 2>&1 || { echo "Gradle 8.x is required." >&2; exit 1; }
java -version 2>&1 | grep -q '17\.' || { echo "Java 17 is required." >&2; exit 1; }
gradle --no-daemon clean build
echo "Build complete. Jar: build/libs/giantvr-1.0.0.jar"
