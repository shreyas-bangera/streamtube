#!/usr/bin/env bash
# Christmas decorations on Home: lights and snow from themes/v1/active.json. Screenshots in the log.
set -x
PKG=org.smarttube.phone
SPLASH=com.liskovsoft.smartyoutubetv2.tv.ui.main.SplashActivity
OUT=screens
mkdir -p $OUT
adb install -r -g app.apk
adb shell settings put global hide_error_dialogs 1
adb shell pm disable-user --user 0 com.google.android.apps.nexuslauncher
adb shell cmd uimode night yes
adb shell settings put global sysui_demo_allowed 1
adb shell am broadcast -a com.android.systemui.demo -e command enter
adb shell am broadcast -a com.android.systemui.demo -e command clock -e hhmm 0941
adb shell am broadcast -a com.android.systemui.demo -e command notifications -e visible false
shot() {
  timeout 30 adb exec-out screencap -p > "$OUT/$1.png"
  echo "==IMG $1=="; convert "$OUT/$1.png" -resize 1280x1280 -quality 88 jpg:- | base64 -w0; echo; echo "==END=="
}
top() {
  timeout 30 adb exec-out screencap -p > "$OUT/$1.png"
  echo "==IMG $1=="; convert "$OUT/$1.png" -gravity north -crop 100%x22%+0+0 +repage -quality 92 jpg:- | base64 -w0; echo; echo "==END=="
}
adb shell settings put system accelerometer_rotation 0
adb shell settings put system user_rotation 0
adb shell am start -n "$PKG/$SPLASH"
sleep 45
adb shell input keyevent KEYCODE_BACK
sleep 2
adb shell am start -n "$PKG/$SPLASH"
sleep 25
shot x1_home
top x2_top_a
sleep 1
top x3_top_b
adb shell settings put system user_rotation 1
sleep 8
shot x4_home_turned
top x5_top_turned
timeout 20 adb logcat -d | grep -E "AndroidRuntime|FATAL" | tail -30
