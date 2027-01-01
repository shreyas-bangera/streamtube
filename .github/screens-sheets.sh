#!/usr/bin/env bash
# #130: the player's sheets with the three button navigation bar: is every row above it?
set -x
PKG=org.smarttube.phone
mkdir -p screens
adb shell settings put global hide_error_dialogs 1
adb shell cmd overlay enable-exclusive --category com.android.internal.systemui.navbar.threebutton
adb install -r -g app.apk
dump() { timeout 40 adb shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1; adb shell cat /sdcard/ui.xml | tr '>' '\n'; }
at() { dump | grep "$1" | head -1 | sed -E 's/.*bounds="\[([0-9]+),([0-9]+)\]\[([0-9]+),([0-9]+)\]".*/\1 \2 \3 \4/' | awk 'NF==4 { printf "%d %d", ($1+$3)/2, ($2+$4)/2 }'; }
tap() { local xy=$(at "$1"); [ -z "$xy" ] && { adb shell input tap 540 420; sleep 1; xy=$(at "$1"); }; echo "== tap $1: ${xy:-not found}"; [ -n "$xy" ] && adb shell input tap $xy; sleep 2; }
look() {
  timeout 30 adb exec-out screencap -p > "screens/$1.png"; echo "==IMG $1=="; convert "screens/$1.png" -resize 760x760 -quality 80 jpg:- | base64 -w0; echo; echo "==END=="
  dump | grep 'text="[^"]' | sed -E 's/.* text="([^"]*)".*bounds="\[[0-9]+,([0-9]+)\]\[[0-9]+,([0-9]+)\]".*/\3 \2 \1/' | sort -n | tail -1 | awk -v n=$1 '{ print "== " n ": last text ends at " $1 " (bar starts at 2274) " ($1 <= 2274 ? "CLEAR" : "COVERED") }'
}
back() { adb shell input keyevent KEYCODE_BACK; sleep 1; }
adb shell am start -a android.intent.action.VIEW -d "https://www.youtube.com/watch?v=aqz-KE-bpKQ" -n "$PKG/com.liskovsoft.smartyoutubetv2.tv.ui.main.SplashActivity"; sleep 24
tap 'id/phone_ctl_settings"'; look sheet_settings
tap 'text="Playback speed"'; look sheet_speed; back
tap 'content-desc="Cast'; sleep 2; look sheet_cast; back
adb shell settings put system accelerometer_rotation 0; adb shell cmd overlay enable-exclusive --category com.android.internal.systemui.navbar.gestural; sleep 4
tap 'id/phone_ctl_settings"'; look sheet_settings_gestures
adb logcat -d | grep -A4 "FATAL EXCEPTION" | sed 's/^/== /' | head
exit 0
