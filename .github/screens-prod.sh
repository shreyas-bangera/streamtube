#!/usr/bin/env bash
# The released StreamTube (not this branch's build) with today's seasonal theme: Home's header in dark and light mode.
set -x
PKG=org.smarttube.phone
SPLASH=com.liskovsoft.smartyoutubetv2.tv.ui.main.SplashActivity
OUT=screens
mkdir -p $OUT
curl -sL -o released.apk https://github.com/shreyas-bangera/streamtube/releases/latest/download/StreamTube-universal.apk
ls -la released.apk
adb install -r -g released.apk
adb shell settings put global hide_error_dialogs 1
adb shell pm disable-user --user 0 com.google.android.apps.nexuslauncher
adb shell settings put global sysui_demo_allowed 1
adb shell am broadcast -a com.android.systemui.demo -e command enter
adb shell am broadcast -a com.android.systemui.demo -e command clock -e hhmm 0941
adb shell am broadcast -a com.android.systemui.demo -e command notifications -e visible false
top() {
  timeout 30 adb exec-out screencap -p > "$OUT/$1.png"
  echo "==IMG $1=="; convert "$OUT/$1.png" -gravity north -crop 100%x20%+0+0 +repage -quality 90 jpg:- | base64 -w0; echo; echo "==END=="
}
adb shell settings put system accelerometer_rotation 0
adb shell settings put system user_rotation 0
adb shell cmd uimode night yes
adb shell am start -n "$PKG/$SPLASH"
sleep 45
adb shell input keyevent KEYCODE_BACK
sleep 2
adb shell am force-stop $PKG
adb shell am start -n "$PKG/$SPLASH"
sleep 15
top p1_dark
sleep 1
top p1b_dark
sleep 2
top p2_dark
<<<<<<< HEAD
# The app has its own Appearance setting (dark unless chosen): set to light, as the Settings row does
adb shell am force-stop $PKG
adb root; sleep 4; adb wait-for-device
PREFS=/data/data/$PKG/shared_prefs/phone_ui.xml
echo '<?xml version="1.0" encoding="utf-8" standalone="yes" ?><map><int name="appearance" value="1" /></map>' > light.xml
adb push light.xml /data/local/tmp/light.xml
adb shell "cat $PREFS; cp /data/local/tmp/light.xml $PREFS && chown \$(stat -c %u:%g /data/data/$PKG) $PREFS && restorecon $PREFS"
adb shell am start -n "$PKG/$SPLASH"
sleep 15
top p3_light
sleep 2
top p4_light
=======
adb shell cmd uimode night no
sleep 3
adb shell am force-stop $PKG
adb shell am start -n "$PKG/$SPLASH"
sleep 15
top p3_light
>>>>>>> origin/main
adb shell dumpsys package $PKG | grep versionName
timeout 20 adb logcat -d | grep -E "FATAL EXCEPTION|Process: org.smarttube" | tail -5
