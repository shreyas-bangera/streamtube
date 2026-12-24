#!/usr/bin/env bash
# #121: a short video ends in the floating window, the next one starts there: is its picture shown? On the released app
# first (the control), then on this build. #122: Downloads while files are being downloaded.
set -x
PKG=org.smarttube.phone
SPLASH=com.liskovsoft.smartyoutubetv2.tv.ui.main.SplashActivity
OUT=screens
mkdir -p $OUT
curl -sL -o released.apk https://github.com/shreyas-bangera/streamtube/releases/latest/download/StreamTube-universal.apk
adb root; sleep 5; adb wait-for-device
adb shell settings put global hide_error_dialogs 1
adb shell cmd uimode night no
adb shell settings put system accelerometer_rotation 0
shot() {
  timeout 30 adb exec-out screencap -p > "$OUT/$1.png"
  echo "==IMG $1=="; convert "$OUT/$1.png" -resize 900x900 -quality 82 jpg:- | base64 -w0; echo; echo "==END=="
}
dump() { timeout 40 adb shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1; adb shell cat /sdcard/ui.xml | tr '>' '\n'; }
# Centre of the first view whose text or description matches
at() { dump | grep -E "(text|content-desc)=\"$1" | head -1 | sed -E 's/.*bounds="\[([0-9]+),([0-9]+)\]\[([0-9]+),([0-9]+)\]".*/\1 \2 \3 \4/' | awk 'NF==4 { printf "%d %d", ($1+$3)/2, ($2+$4)/2 }'; }
tap() { local xy; xy=$(at "$1"); echo "tap '$1': ${xy:-not found}"; [ -n "$xy" ] && adb shell input tap $xy; }
open() { adb shell am start -a android.intent.action.VIEW -d "https://www.youtube.com/watch?v=$1" -n "$PKG/$SPLASH"; }

pip() {
  adb uninstall $PKG
  adb install -r -g "$2"
  adb logcat -c
  adb shell am start -n "$PKG/$SPLASH"
  sleep 30
  adb shell input keyevent KEYCODE_BACK; sleep 1; adb shell am start -n "$PKG/$SPLASH"; sleep 6
  open jNQXAC9IVRw
  sleep 12
  adb shell input keyevent KEYCODE_HOME
  sleep 3
  shot $1_1_first_video
  for i in 2 3 4 5 6; do sleep 7; shot $1_$i; done
  echo "== pip log $1"; adb logcat -d -v time | grep -E "PhonePip" | grep " window: " | tail -30
}
pip released released.apk
pip fixed app.apk
adb shell dumpsys activity activities | grep -E "mode=pinned|pinned" | head -5

# 2. Downloads
adb shell am force-stop $PKG
open aqz-KE-bpKQ
sleep 25
for n in 1 2 3; do
  if ! tap 'Download"'; then adb shell input swipe 900 1000 250 1000 300; sleep 2; tap 'Download"'; fi
  sleep 9
  [ $n = 1 ] && shot d1_options
  tap 'Video · (1080|720|480)' || tap 'Video · '
  sleep 1
done
adb shell am start -n "$PKG/com.liskovsoft.smartyoutubetv2.tv.phone.PhoneDownloadsActivity"
sleep 2
shot d2_downloads
sleep 3
shot d3_downloads
tap 'Cancel download'
sleep 2
shot d4_first_cancelled
sleep 40
shot d5_later
adb logcat -d -v time | grep -E "PhoneDownloads|FATAL EXCEPTION|AndroidRuntime.*(smarttube|liskovsoft)" | tail -30
exit 0
