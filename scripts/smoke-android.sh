#!/usr/bin/env bash
set -euo pipefail
mkdir -p screenshots
out=$(mktemp -d)
trap 'status=$?; adb logcat -d -s DuskwardSmoke:I || true; rm -rf "$out"; exit "$status"' EXIT
javac -encoding UTF-8 -source 17 -target 17 -d "$out" $(find core/src/main/java -name '*.java') tests/SmokeSave.java
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell pm clear pl.duskward.company.debug
adb logcat -c
adb shell am start -W -n pl.duskward.company.debug/pl.duskward.company.MainActivity
sleep 3
geometry=$(adb logcat -d -s DuskwardSmoke:I | sed -nE 's/.*View geometry: ([0-9-]+ [0-9-]+ [0-9]+ [0-9]+).*/\1/p' | tail -1)
test -n "$geometry"
read -r left top w h <<< "$geometry"
echo "View origin=$left,$top size=${w}x${h}"
test "$w" -gt "$h"
tap() {
  read -r px py < <(python3 - "$left" "$top" "$w" "$h" "$1" "$2" <<'PY'
import sys
left,top,w,h,x,y=map(float,sys.argv[1:])
s=min(w/1000,h/600)
print(round(left+(w-1000*s)/2+x*s),round(top+(h-600*s)/2+y*s))
PY
)
  echo "Tap $1,$2 => $px,$py"
  adb shell input touchscreen tap "$px" "$py"
  sleep 1
}
assert_mode() {
  adb exec-out run-as pl.duskward.company.debug cat files/campaign.dwc > "$out/campaign.dwc"
  java -cp "$out" pl.duskward.company.SmokeSave "$out/campaign.dwc" "$@"
}
adb exec-out screencap -p > screenshots/01-menu.png
tap 250 420
assert_mode INTRO -
tap 250 490
assert_mode HUB -
adb exec-out screencap -p > screenshots/02-town.png
tap 160 437
assert_mode PARTY -
tap 140 175
assert_mode PARTY 0
tap 380 175
assert_mode PARTY 0,1
tap 610 285
assert_mode PARTY 0,1,6
tap 835 530
assert_mode TRAVEL 0,1,6
adb exec-out screencap -p > screenshots/03-travel.png
tap 250 490
assert_mode COMBAT 0,1,6
adb exec-out screencap -p > screenshots/04-combat.png
tap 580 220
tap 655 426
assert_mode COMBAT 0,1,6 1
adb shell am force-stop pl.duskward.company.debug
adb shell am start -W -n pl.duskward.company.debug/pl.duskward.company.MainActivity
sleep 2
tap 250 355
adb exec-out screencap -p > screenshots/05-resume.png
assert_mode COMBAT 0,1,6 1
adb shell pidof pl.duskward.company.debug
! adb logcat -d -s AndroidRuntime:E | grep -q 'FATAL EXCEPTION'
