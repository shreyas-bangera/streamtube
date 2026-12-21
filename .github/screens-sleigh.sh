#!/usr/bin/env bash
# Santa's sleigh flying across Home (decor.sleigh in themes/v1/active.json): frames of the header while it flies.
set -x
PKG=org.smarttube.phone
SPLASH=com.liskovsoft.smartyoutubetv2.tv.ui.main.SplashActivity
OUT=screens
mkdir -p $OUT
adb install -r -g app.apk
adb shell settings put global hide_error_dialogs 1
adb shell pm disable-user --user 0 com.google.android.apps.nexuslauncher
adb shell cmd uimode night ${NIGHT:-yes}
adb shell settings put global sysui_demo_allowed 1
adb shell am broadcast -a com.android.systemui.demo -e command enter
adb shell am broadcast -a com.android.systemui.demo -e command clock -e hhmm 0941
adb shell am broadcast -a com.android.systemui.demo -e command notifications -e visible false
top() {
  timeout 30 adb exec-out screencap -p > "$OUT/$1.png"
  echo "==IMG $1=="; convert "$OUT/$1.png" -gravity north -crop 100%x16%+0+0 +repage -quality 90 jpg:- | base64 -w0; echo; echo "==END=="
}
full() {
  timeout 30 adb exec-out screencap -p > "$OUT/$1.png"
  echo "==IMG $1=="; convert "$OUT/$1.png" -resize 1080x1080 -quality 85 jpg:- | base64 -w0; echo; echo "==END=="
}
adb shell settings put system accelerometer_rotation 0
adb shell settings put system user_rotation 0
# First run (theme download, What's new), then Home again: the sleigh's first flight comes a moment after it shows
adb shell am start -n "$PKG/$SPLASH"
sleep 45
adb shell input keyevent KEYCODE_BACK
sleep 2
adb shell am force-stop $PKG
adb shell am start -n "$PKG/$SPLASH"
sleep 4
for i in 01 02 03 04 05 06 07 08 09 10 11 12; do top s$i; done
full s_full
adb shell cmd uimode night no
sleep 4
adb shell am force-stop $PKG
adb shell am start -n "$PKG/$SPLASH"
sleep 4
for i in 01 02 03 04 05 06 07 08; do top l$i; done
full l_full
timeout 20 adb logcat -d | grep -E "AndroidRuntime|FATAL" | tail -20
