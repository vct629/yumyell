#!/usr/bin/env bash
# Simple build script (Unix/macOS)
set -e
echo "Building with Gradle..."
if ! command -v gradle >/dev/null 2>&1; then
  echo "Gradle not found. Please install Gradle or run with the Gradle wrapper."
  exit 1
fi
gradle clean shadowJar
echo "Build complete. JAR: build/libs/UngratefulBarbers-all.jar"