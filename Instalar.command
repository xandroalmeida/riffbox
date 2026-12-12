#!/bin/bash
set -eu
cd "$(dirname "$0")"
export PATH="${ANDROID_HOME:-$HOME/Library/Android/sdk}/platform-tools:$PATH"
[ -f build/Riffbox.apk ] || ./build.sh
adb -d install --no-incremental -r build/Riffbox.apk
adb -d shell am start -n br.com.riffbox/.MainActivity
