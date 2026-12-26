#!/usr/bin/env bash
# Runs SmokeTest on an emulator. Build first: ./gradlew assembleDebug assembleDebugAndroidTest
# Needs ANDROID_HOME and hardware acceleration.
set -euo pipefail
cd "$(dirname "$0")"
export PATH="$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"
app=io.github.dani_co_cn.wehentracker
image="system-images;android-36;google_apis;x86_64"
out=build/smoke
mkdir -p "$out"
# avdmanager and emulator look in different default folders when XDG_CONFIG_HOME is set
export ANDROID_AVD_HOME="$PWD/build/avd"
mkdir -p "$ANDROID_AVD_HOME"

{ yes || true; } | sdkmanager emulator "$image" >/dev/null
echo no | avdmanager create avd --force -n smoke -k "$image" -d pixel_5
emulator -avd smoke -no-window -no-audio -no-boot-anim -no-snapshot -gpu swiftshader_indirect >"$out/emulator.log" 2>&1 &
emulator=$!
trap 'tail -20 "$out/emulator.log"; timeout 20 adb logcat -d >"$out/logcat.txt" || true; kill $emulator || true' EXIT
for _ in $(seq 200); do
  kill -0 $emulator 2>/dev/null || { echo "FAILED: the emulator stopped"; exit 1; }
  [ "$(timeout 10 adb shell getprop sys.boot_completed 2>/dev/null)" = 1 ] && break
  sleep 2
done

adb shell getprop ro.build.version.release
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
# "|| true": the result is judged by the text below
timeout 300 adb shell am instrument -w $app.test/$app.SmokeTest | tee "$out/result.txt" || true
adb exec-out screencap -p >"$out/end.png"
grep -q "SMOKE TEST OK" "$out/result.txt"
