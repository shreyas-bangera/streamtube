#!/usr/bin/env bash
# #130: every screen with Android's three button navigation bar: does anything to tap end up under it? #129: a cold
# launch filmed, its frames where the picture changed. Lists the clickable views that reach under the bar.
set -x
PKG=org.smarttube.phone
SPLASH=com.liskovsoft.smartyoutubetv2.tv.ui.main.SplashActivity
P=$PKG/com.liskovsoft.smartyoutubetv2.tv.phone
OUT=screens
mkdir -p $OUT
(sudo apt-get install -y -qq ffmpeg > /dev/null 2>&1) &
adb root; sleep 4; adb wait-for-device
adb shell settings put global hide_error_dialogs 1
adb shell settings put system accelerometer_rotation 0
adb shell cmd overlay enable-exclusive --category com.android.internal.systemui.navbar.threebutton
adb shell pm disable-user --user 0 com.google.android.apps.nexuslauncher
adb install -r -g app.apk
img() { echo "==IMG $1=="; convert "$2" -resize "${3:-760x760}" -quality 80 jpg:- | base64 -w0; echo; echo "==END=="; }
dump() { timeout 40 adb shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1; adb shell cat /sdcard/ui.xml; }
look() {
  timeout 30 adb exec-out screencap -p > "$OUT/$1.png"; img $1 "$OUT/$1.png"
  dump > ui.xml
  set +x; python3 - "$1" <<'PY'
import re,sys
H=2400; BAR=126      # pixel_6: 48dp at 420 dpi
n=0
for m in re.finditer(r'<node [^>]*>',open('ui.xml',errors='ignore').read()):
    t=m[0]
    if 'package="org.smarttube' not in t or 'clickable="true"' not in t: continue
    x0,y0,x1,y1=map(int,re.search(r'bounds="\[(-?\d+),(-?\d+)\]\[(-?\d+),(-?\d+)\]"',t).groups())
    mid=(y0+y1)/2
    if y1>H-BAR+4 and y1-y0<900:
        n+=1; g=lambda k:re.search(k+'="([^"]*)"',t)[1]
        print(f'== under the bar [{sys.argv[1]}] {"CENTRE COVERED" if mid>H-BAR else "edge"} {g("resource-id").split("/")[-1]} "{g("text") or g("content-desc")}" {y0}-{y1}')
if not n: print(f'== clear [{sys.argv[1]}]')
PY
  set -x
}
at() { dump | tr '>' '\n' | grep -E "(text|content-desc)=\"$1" | head -1 | sed -E 's/.*bounds="\[([0-9]+),([0-9]+)\]\[([0-9]+),([0-9]+)\]".*/\1 \2 \3 \4/' | awk 'NF==4 { printf "%d %d", ($1+$3)/2, ($2+$4)/2 }'; }
tap() { local xy; xy=$(at "$1"); echo "tap '$1': ${xy:-not found}"; [ -n "$xy" ] && adb shell input tap $xy; }
end() { for _ in 1 2 3 4; do adb shell input swipe 1070 1700 1070 300 150; sleep 0.6; done; sleep 1.5; }

adb shell am start -n "$PKG/$SPLASH"; sleep 24
adb shell input keyevent KEYCODE_BACK; sleep 2
# The cold launch, twice
wait
for n in 1 2; do
  adb shell am force-stop $PKG; sleep 2
  adb shell screenrecord --size 540x1200 --bit-rate 6000000 --time-limit 9 /sdcard/launch.mp4 & sleep 1
  adb shell am start -n "$PKG/$SPLASH"; wait; sleep 1
  adb pull /sdcard/launch.mp4 launch$n.mp4
  ffmpeg -v error -i launch$n.mp4 -vf "select='gt(scene,0.02)+eq(n,0)',scale=180:-1,drawtext=text='%{pts\:flt}':fontsize=18:fontcolor=yellow:box=1:boxcolor=black,tile=12x2" -frames:v 1 -fps_mode passthrough launch$n.png && img launch$n launch$n.png 2200x900
  ffmpeg -v info -i launch$n.mp4 -vf "select='gt(scene,0.02)',metadata=print" -f null - 2>&1 | grep -E "pts_time|scene_score" | sed -E 's/.*(pts_time:[0-9.]+|scene_score=[0-9.]+).*/\1/' | paste - - | sed 's/^/== launch '$n' /'
done
look home
adb shell input swipe 540 900 540 900 900; sleep 3; look video_menu; adb shell input keyevent KEYCODE_BACK; sleep 1
tap 'You"'; sleep 4; look you; end; look you_end
tap 'Settings"' || adb shell input tap 1000 190; sleep 4; look settings; end; look settings_end
adb shell input keyevent KEYCODE_BACK; sleep 2
adb shell am start -n "$P.PhoneCustomizeActivity"; sleep 3; end; look customize_end; adb shell input keyevent KEYCODE_BACK
adb shell am start -n "$P.PhoneDownloadsActivity"; sleep 3; look downloads; adb shell input keyevent KEYCODE_BACK
adb shell am start -n "$P.PhoneNotificationsActivity"; sleep 4; look notifications; adb shell input keyevent KEYCODE_BACK
adb shell am start -n "$P.PhoneSignInActivity"; sleep 5; end; look signin_end; adb shell input keyevent KEYCODE_BACK
adb shell am start -a android.intent.action.VIEW -d "https://www.youtube.com/@GoogleDevelopers" -n "$PKG/$SPLASH"; sleep 9; look channel; end; look channel_end
adb shell am start -a android.intent.action.VIEW -d "https://www.youtube.com/watch?v=aqz-KE-bpKQ" -n "$PKG/$SPLASH"; sleep 14; look player; end; look player_end
tap 'Comments'; sleep 5; look comments; adb shell input keyevent KEYCODE_BACK; sleep 2
tap 'Settings"' || tap 'More"'; sleep 3; look player_sheet; adb shell input keyevent KEYCODE_BACK; sleep 1
adb shell input swipe 540 350 540 1400 450; sleep 4; look mini_player
adb shell input keyevent KEYCODE_BACK; sleep 2
tap 'Shorts"'; sleep 12; look shorts
adb logcat -d -v time | grep -E "section loads|FATAL EXCEPTION|Process: org.smarttube" | tail -12
exit 0
