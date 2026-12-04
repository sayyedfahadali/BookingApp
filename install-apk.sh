#!/bin/sh
set -eu

PROJECT_DIR="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
SDK_DIR="${ANDROID_SDK_ROOT:-$HOME/Library/Android/sdk}"
ADB_BIN="$SDK_DIR/platform-tools/adb"
APK_PATH="$PROJECT_DIR/app/build/outputs/apk/debug/app-debug.apk"

if [ ! -x "$ADB_BIN" ]; then
  echo "adb not found at $ADB_BIN"
  exit 1
fi

if [ ! -f "$APK_PATH" ]; then
  echo "APK not found. Run ./build-apk.sh first."
  exit 1
fi

DEVICE_COUNT="$("$ADB_BIN" devices | awk 'NR>1 && $2=="device" {count++} END {print count+0}')"

if [ "$DEVICE_COUNT" -eq 0 ]; then
  echo "No Android device detected. Connect your phone, enable USB debugging, and accept the RSA prompt."
  exit 1
fi

"$ADB_BIN" install -r "$APK_PATH"
"$ADB_BIN" shell monkey -p com.example.seatbookingapp -c android.intent.category.LAUNCHER 1
