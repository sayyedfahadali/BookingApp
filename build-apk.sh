#!/bin/sh
set -eu

PROJECT_DIR="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
SDK_DIR="${ANDROID_SDK_ROOT:-$HOME/Library/Android/sdk}"
GRADLE_BIN="$(find "$HOME/.gradle/wrapper/dists/gradle-8.7-bin" -path '*/gradle-8.7/bin/gradle' | head -n 1)"

if [ -z "$GRADLE_BIN" ]; then
  echo "Gradle 8.7 was not found in ~/.gradle/wrapper/dists."
  exit 1
fi

if [ ! -d "$SDK_DIR" ]; then
  echo "Android SDK not found at $SDK_DIR"
  exit 1
fi

export ANDROID_HOME="$SDK_DIR"
export ANDROID_SDK_ROOT="$SDK_DIR"

cd "$PROJECT_DIR"
"$GRADLE_BIN" assembleDebug

echo
echo "APK created at:"
echo "$PROJECT_DIR/app/build/outputs/apk/debug/app-debug.apk"
