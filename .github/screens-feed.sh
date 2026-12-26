#!/usr/bin/env bash
# #124: Home scrolled down, the released app and this build: titles seen, those seen more than once, and how far it gets.
set -x
PKG=org.smarttube.phone
SPLASH=com.liskovsoft.smartyoutubetv2.tv.ui.main.SplashActivity
OUT=screens
mkdir -p $OUT
curl -sL -o released.apk https://github.com/shreyas-bangera/streamtube/releases/latest/download/StreamTube-universal.apk
adb shell settings put global hide_error_dialogs 1
adb shell settings put system accelerometer_rotation 0
shot() {
  timeout 30 adb exec-out screencap -p > "$OUT/$1.png"
  echo "==IMG $1=="; convert "$OUT/$1.png" -resize 900x900 -quality 82 jpg:- | base64 -w0; echo; echo "==END=="
}
feed() {
  adb uninstall $PKG
  adb install -r -g "$2"
  adb shell am start -n "$PKG/$SPLASH"; sleep 25
  adb shell input keyevent KEYCODE_BACK; sleep 1
  adb shell am force-stop $PKG; adb logcat -c
  adb shell am start -n "$PKG/$SPLASH"; sleep 15
  shot $1_top
  set +x
  : > seen_$1.txt
  # Slowly at the top (every title read), then fast to the end
  for i in $(seq 18); do
    timeout 30 adb shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1
    adb shell cat /sdcard/ui.xml | tr '>' '\n' | grep 'phone_title"' | sed -E 's/.* text="([^"]*)".*bounds="\[[0-9]+,([0-9]+)\].*/\2\t\1/' | sort -n | cut -f2 | awk -v s=$i '{print s "\t" $0}' >> seen_$1.txt
    adb shell input swipe 1070 1700 1070 700 700
  done
  # (from the edge beside the cards, slow enough to never count as a tap; back to Home if something opened anyway)
  for i in $(seq 45); do
    adb shell input swipe 1070 1800 1070 400 260; sleep 0.5
    if [ $((i % 9)) = 0 ] && ! adb shell dumpsys activity activities | grep topResumedActivity | grep -q PhoneBrowseActivity; then echo "== left Home, back"; adb shell input keyevent KEYCODE_BACK; sleep 2; fi
  done
  sleep 6
  python3 - "$1" <<'PY'
import sys
last=[];order=[]
rows={}
for l in open(f'seen_{sys.argv[1]}.txt'):
    s,t=l.rstrip('\n').split('\t',1); rows.setdefault(int(s),[]).append(t)
for s in sorted(rows):              # a title on two dumps in a row is the same card still on screen
    for t in rows[s]:
        if t not in last: order.append(t)
    last=rows[s]
d={t for t in order if order.count(t)>1}
print(f'== feed {sys.argv[1]}: {len(order)} cards read, {len(set(order))} different, repeated: {len(d)}'); [print('==   repeated:',t) for t in d]
PY
  set -x
  shot $1_end
  echo "== log $1"; adb logcat -d -v time | grep -E "PhoneNewVideos.*(home:|section)|BrowsePresenter|FATAL EXCEPTION|Process: org.smarttube" | cut -c1-200 | tail -70
}
feed released released.apk
feed fixed app.apk
exit 0
