#!/usr/bin/env bash
# #121 and #122 with files of our own (YouTube doesn't play on GitHub's machines). Needs the build with
# patches/test-local-media.patch: every video plays v0/v1.mp4 from media-server.py, everything else is the real app.
# Floating window: the video ends, the next one starts there; first with the old behaviour, then as fixed.
set -x
PKG=org.smarttube.phone
SPLASH=com.liskovsoft.smartyoutubetv2.tv.ui.main.SplashActivity
OUT=screens
mkdir -p $OUT
python3 .github/media-server.py & SERVER=$!
adb root; sleep 4; adb wait-for-device
adb install -r -g app.apk
adb shell settings put global hide_error_dialogs 1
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

# Until the log has this line (60 s at most)
until_log() { for _ in $(seq 60); do adb logcat -d -v time | grep -q "$1" && return 0; sleep 1; done; echo "never logged: $1"; }
pip() {
  adb shell am force-stop $PKG
  adb logcat -c
  open jNQXAC9IVRw
  until_log "player window armed"
  sleep 3
  shot $1_1_player
  adb shell input keyevent KEYCODE_HOME
  sleep 3
  shot $1_2_first
  until_log "test: video 2"
  sleep 7
  shot $1_3_next
  sleep 4
  shot $1_4_next
  adb logcat -d -v time | grep PhonePip | grep -E "window|test:" | tail -14
}
adb shell am start -n "$PKG/$SPLASH"
sleep 25
adb shell input keyevent KEYCODE_BACK
adb shell "touch /data/data/$PKG/files/test_old && chmod 666 /data/data/$PKG/files/test_old"
pip old
adb shell rm /data/data/$PKG/files/test_old
pip fixed

adb shell am force-stop $PKG
adb shell am start -n "$PKG/com.liskovsoft.smartyoutubetv2.tv.phone.PhoneDownloadsActivity" --ez test true
sleep 1
shot d1_start
sleep 3
shot d2_running
adb shell cmd statusbar expand-notifications; sleep 2; shot d3_notification; adb shell cmd statusbar collapse; sleep 1
sleep 8
shot d4_second
for _ in $(seq 20); do dump | grep -q 'text="Download failed' && break; done
shot d4b_failed
tap 'Cancel download'
sleep 2
shot d5_cancelled
sleep 12
shot d6_later
adb shell ls -l /sdcard/Download/StreamTube
adb logcat -d -v time | grep -E "PhoneDownloads|FATAL EXCEPTION" | tail -30
kill $SERVER
exit 0
