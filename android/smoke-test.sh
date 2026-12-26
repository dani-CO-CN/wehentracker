#!/usr/bin/env bash
# Starts the debug app on an emulator, records one contraction in the app and one from the
# notification button, and checks the stored log. Needs ANDROID_HOME and hardware acceleration.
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

fail() { echo "FAILED: $1"; shot failed; describe; exit 1; }
shot() { adb exec-out screencap -p >"$out/$1.png"; }
ui() { adb exec-out uiautomator dump /dev/tty 2>/dev/null; }
# Prints the center of the first element with the given text
find_text() {
  ui | python3 -c '
import re, sys
for node in re.findall(r"<node [^>]*>", sys.stdin.read()):
    if re.search(r"text=\"(%s)\"" % sys.argv[1], node):
        x1, y1, x2, y2 = map(int, re.search(r"bounds=\"\[(\d+),(\d+)\]\[(\d+),(\d+)\]\"", node).groups())
        print((x1 + x2) // 2, (y1 + y2) // 2)
        break
' "$1"
}
# Says what is on screen, for the log of a failed run
describe() {
  adb exec-out uiautomator dump /dev/tty 2>&1 | grep -oE '(text|content-desc)="[^"]+"|^ERROR.*|^Killed.*' | head -60 || true
  adb shell dumpsys notification --noredact | grep -E "NotificationRecord|android.title=|android.text=" | head -30 || true
  adb shell dumpsys window | grep -E "mCurrentFocus" || true
}
# Like find_text, but waits: reading the screen can fail while something on it is moving
wait_text() {
  local at=""
  for _ in $(seq 20); do
    at=$(find_text "$1" || true)
    [ -n "$at" ] && { echo "$at"; return; }
    sleep 1
  done
}
tap() {
  local at
  at=$(wait_text "$1")
  [ -n "$at" ] || fail "no element with text $1"
  adb shell input tap $at
  sleep 3
}
log() { adb shell run-as $app cat shared_prefs/log.xml | sed 's/&quot;/"/g' | grep -o '\[.*\]'; }
expect() { log | grep -Eq "$1" || { log; fail "$2"; }; }

adb shell getprop ro.build.version.release
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell pm grant $app android.permission.POST_NOTIFICATIONS
adb shell am start -W -n $app/.MainActivity
sleep 5
shot 1-start
tap '.*Contraction starts.*'
shot 2-running
expect '^\[\{"s":[0-9]+,"e":null\}\]$' "start in the app is not stored"
adb shell input keyevent HOME
adb shell cmd statusbar expand-notifications
sleep 3
shot 3-notification
tap 'Contraction ends'
expect '^\[\{"s":[0-9]+,"e":[0-9]+\}\]$' "end from the notification is not stored"
shot 4-notification-rest
[ -n "$(wait_text 'Contraction [0-9]+ s|Avg[.] duration: [0-9]+ s')" ] || fail "the notification does not show the average duration"
adb shell cmd statusbar collapse
adb shell am start -W -n $app/.MainActivity
sleep 3
shot 5-rest
[ -n "$(wait_text 'Rest')" ] || fail "the app does not show the change made in the notification"
echo "OK"
