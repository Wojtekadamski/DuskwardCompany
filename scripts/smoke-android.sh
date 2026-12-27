#!/usr/bin/env bash
set -euo pipefail
mkdir -p screenshots
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -W -n pl.duskward.company.debug/pl.duskward.company.MainActivity
sleep 3
# Obtain the actual landscape content size rather than relying on emulator defaults.
read -r dim1 dim2 < <(adb shell wm size | tail -1 | tr -d '\r' | sed -E 's/.* ([0-9]+)x([0-9]+)/\1 \2/')
w=$((dim1 > dim2 ? dim1 : dim2))
h=$((dim1 > dim2 ? dim2 : dim1))
tap() {
  read -r px py < <(python3 - "$w" "$h" "$1" "$2" <<'PY'
import sys
w,h,x,y=map(float,sys.argv[1:])
s=min(w/1000,h/600)
print(round((w-1000*s)/2+x*s),round((h-600*s)/2+y*s))
PY
)
  adb shell input tap "$px" "$py"
  sleep 0.5
}
adb exec-out screencap -p > screenshots/01-menu.png
tap 250 420
tap 250 490
adb exec-out screencap -p > screenshots/02-town.png
tap 160 437
tap 100 175
tap 330 175
tap 570 275
tap 835 530
adb exec-out screencap -p > screenshots/03-travel.png
tap 250 490
adb exec-out screencap -p > screenshots/04-combat.png
tap 580 220
tap 655 426
adb shell am force-stop pl.duskward.company.debug
adb shell am start -W -n pl.duskward.company.debug/pl.duskward.company.MainActivity
sleep 2
tap 250 355
adb exec-out screencap -p > screenshots/05-resume.png
adb shell run-as pl.duskward.company.debug test -s files/campaign.dwc
adb exec-out run-as pl.duskward.company.debug cat files/campaign.dwc > /tmp/duskward-smoke.dwc
out=$(mktemp -d)
trap 'rm -rf "$out" /tmp/duskward-smoke.dwc' EXIT
javac -encoding UTF-8 -source 17 -target 17 -d "$out" $(find core/src/main/java -name '*.java') tests/SmokeSave.java
java -cp "$out" pl.duskward.company.SmokeSave /tmp/duskward-smoke.dwc
adb shell pidof pl.duskward.company.debug
! adb logcat -d -s AndroidRuntime:E | grep -q 'FATAL EXCEPTION'
