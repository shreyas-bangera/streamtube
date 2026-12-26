#!/usr/bin/env bash
# #124, needs the build with patches/test-home-feed.patch: Home is three blocks (B and C repeat a video of A; C has
# nothing more to give, B and A have). Scrolled to the end with the old behaviour, then as fixed: the titles in order.
set -x
PKG=org.smarttube.phone
SPLASH=com.liskovsoft.smartyoutubetv2.tv.ui.main.SplashActivity
OUT=screens
mkdir -p $OUT
adb root; sleep 4; adb wait-for-device
adb install -r -g app.apk
adb shell settings put global hide_error_dialogs 1
adb shell pm disable-user --user 0 com.google.android.apps.nexuslauncher
adb shell settings put system accelerometer_rotation 0
shot() {
  timeout 30 adb exec-out screencap -p > "$OUT/$1.png"
  echo "==IMG $1=="; convert "$OUT/$1.png" -resize 900x900 -quality 82 jpg:- | base64 -w0; echo; echo "==END=="
}
feed() {
  adb shell am force-stop $PKG; adb logcat -c
  adb shell am start -n "$PKG/$SPLASH"; sleep 14
  shot $1_top
  set +x; : > seen.txt
  for i in $(seq 16); do
    timeout 30 adb shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1
    adb shell cat /sdcard/ui.xml | tr '>' '\n' | grep 'text="TEST' | sed -E 's/.* text="([^"]*)".*bounds="\[[0-9]+,([0-9]+)\].*/\2\t\1/' | sort -n | cut -f2 | awk -v s=$i '{print s "\t" $0}' >> seen.txt
    adb shell input swipe 1070 1700 1070 700 600
  done
  python3 - "$1" <<'PY'
import sys
rows={};order=[];last=[]
for l in open('seen.txt'):
    s,t=l.rstrip('\n').split('\t',1); rows.setdefault(int(s),[]).append(t)
for s in sorted(rows):   # a title on two dumps in a row is the same card, still on screen
    order+=[t for t in rows[s] if t not in last]; last=rows[s]
print(f'== feed {sys.argv[1]}: '+' | '.join(t[5:] for t in order))
print('== repeated: '+(', '.join(sorted({t[5:] for t in order if order.count(t)>1})) or 'none'))
PY
  set -x
  shot $1_end
  echo "== log $1"; adb logcat -d -v time | grep -E "PhoneNewVideos|BrowsePresenter.*error|FATAL EXCEPTION|Process: org.smarttube" | cut -c1-170 | tail -40
}
adb shell am start -n "$PKG/$SPLASH"; sleep 22
adb shell input keyevent KEYCODE_BACK
adb shell "touch /data/data/$PKG/files/test_old && chmod 666 /data/data/$PKG/files/test_old"
feed old
adb shell rm /data/data/$PKG/files/test_old
feed fixed
exit 0
