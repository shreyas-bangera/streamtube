#!/usr/bin/env bash
set -eu
mkdir -p smoke
adb install -r -g app.apk
adb shell wm size 1080x2400
adb shell wm density 420
adb logcat -c
component=org.smarttube.phone/com.liskovsoft.smartyoutubetv2.tv.ui.main.SplashActivity
adb shell am start -n "$component"
sleep 20
adb shell am start -a android.intent.action.VIEW -d 'https://www.youtube.com/watch?v=jNQXAC9IVRw' -n "$component"
sleep 15
adb shell dumpsys activity activities > smoke/before.txt
grep -E '(topResumedActivity|mResumedActivity).*PhonePlaybackActivity' smoke/before.txt
adb shell screenrecord --size 540x1200 --bit-rate 2000000 --time-limit 90 /sdcard/transition.mp4 &
pid=$!
sleep 1
adb shell input swipe 540 300 540 440 450
sleep 2
adb shell input swipe 540 300 540 1600 5000 &
swipe=$!
sleep 3
adb exec-out screencap -p > smoke/drag.png
wait "$swipe"
sleep 4
adb shell pkill -2 screenrecord || true
wait "$pid" || true
adb exec-out screencap -p > smoke/docked.png
adb pull /sdcard/transition.mp4 smoke/transition.mp4
adb logcat -d -s PhoneMiniPlayer MotionCheck > smoke/player.log
adb shell uiautomator dump /sdcard/layout.xml
adb pull /sdcard/layout.xml smoke/layout.xml
cat smoke/player.log
grep -q 'Open the player' smoke/layout.xml
grep -q 'live frame shown after window handoff' smoke/player.log
state=$(sed -n 's/.*MotionCheck: ambient //p' smoke/player.log | paste -sd ' ')
[[ "$state" == 'true false true false' ]]
