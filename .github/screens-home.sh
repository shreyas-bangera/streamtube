#!/usr/bin/env bash
# #119: does Home load more than once when the app starts? Section loads and account events from the log,
# and Home at 3 s and 10 s (the same videos expected).
set -x
PKG=org.smarttube.phone
SPLASH=com.liskovsoft.smartyoutubetv2.tv.ui.main.SplashActivity
OUT=screens
mkdir -p $OUT
adb install -r -g app.apk
adb shell settings put global hide_error_dialogs 1
adb shell pm disable-user --user 0 com.google.android.apps.nexuslauncher
shot() {
  timeout 30 adb exec-out screencap -p > "$OUT/$1.png"
  echo "==IMG $1=="; convert "$OUT/$1.png" -resize 720x720 -quality 80 jpg:- | base64 -w0; echo; echo "==END=="
}
adb shell settings put system accelerometer_rotation 0
adb shell settings put system user_rotation 0
# First run (What's new, first-time setup), then a cold start as a user would see it
adb shell am start -n "$PKG/$SPLASH"
sleep 40
adb shell am force-stop $PKG
sleep 2
adb logcat -c
adb shell am start -n "$PKG/$SPLASH"
sleep 5
shot h1_after_5s
sleep 10
shot h2_after_15s
timeout 20 adb logcat -d -v time | grep -E "PhoneNewVideos|BrowsePresenter|Update section|AndroidRuntime" | tail -60
