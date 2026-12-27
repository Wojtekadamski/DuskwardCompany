#!/usr/bin/env bash
set -euo pipefail
mkdir -p screenshots
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell pm clear pl.duskward.company.debug
adb logcat -c
# Real Android activity launch and Android instrumentation, rather than unstable ADB tap delivery.
adb shell am instrument -w -r pl.duskward.company.debug.test/pl.duskward.company.GameSmokeInstrumentation | tee screenshots/instrumentation.log
for f in 01-menu 02-town 02a-chronicle 02b-hero-stories 03-party 04-travel 05-combat 06-resume 07-personal-choice 08-personal-resolved; do
  adb exec-out run-as pl.duskward.company.debug cat "files/$f.png" > "screenshots/$f.png" || true
done
adb logcat -d -s DuskwardSmoke:I > screenshots/touch.log
grep -q 'DUSKWARD_INSTRUMENTED_SMOKE_PASS' screenshots/instrumentation.log
! adb logcat -d -s AndroidRuntime:E | grep -q 'FATAL EXCEPTION'

