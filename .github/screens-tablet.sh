#!/usr/bin/env bash
# Tablet check (Pixel Tablet emulator): Home sideways and upright, Shorts, Subscriptions, a channel page whose
# videos came as a "Videos" folder (Asli Kahani), and Settings. Screenshots in the log (==IMG name== ... ==END==).
set -x
PKG=org.smarttube.phone
SPLASH=com.liskovsoft.smartyoutubetv2.tv.ui.main.SplashActivity
OUT=screens
mkdir -p $OUT

adb install -r -g app.apk
adb shell settings put global hide_error_dialogs 1
adb shell pm disable-user --user 0 com.google.android.apps.nexuslauncher
adb shell am force-stop com.google.android.apps.nexuslauncher
adb shell cmd uimode night yes
adb shell settings put global sysui_demo_allowed 1
adb shell am broadcast -a com.android.systemui.demo -e command enter
adb shell am broadcast -a com.android.systemui.demo -e command clock -e hhmm 0941
adb shell am broadcast -a com.android.systemui.demo -e command battery -e level 100 -e plugged false
adb shell am broadcast -a com.android.systemui.demo -e command notifications -e visible false

dump() { timeout 25 adb shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1; timeout 10 adb shell cat /sdcard/ui.xml | tr '>' '\n'; }
center() {
  dump | grep -E "$1" | head -1 \
    | sed -E 's/.*bounds="\[([0-9]+),([0-9]+)\]\[([0-9]+),([0-9]+)\]".*/\1 \2 \3 \4/' \
    | awk 'NF==4 { printf "%d %d", ($1+$3)/2, ($2+$4)/2 }'
}
tap() { local xy; xy=$(center "$1"); echo "tap '$1' at: $xy"; if [ -n "$xy" ]; then adb shell input tap $xy; return 0; fi; return 1; }
shot() {
  noanr > /dev/null 2>&1
  sleep 1
  timeout 30 adb exec-out screencap -p > "$OUT/$1.png"
  echo "==IMG $1=="; convert "$OUT/$1.png" -resize 1280x1280 -quality 84 jpg:- | base64 -w0; echo; echo "==END=="
}
# Scroll down until something is on screen, then tap it
findtap() { for i in 1 2 3 4 5 6 7 8; do tap "$1" && return 0; adb shell input swipe 1280 1300 1280 600 400; sleep 2; done; return 1; }
noanr() { tap 'text="Wait"' || tap 'text="Close app"' || true; }
rot() { adb shell settings put system accelerometer_rotation 0; adb shell settings put system user_rotation $1; }
adb shell wm size
adb shell wm density

rot 0   # the Pixel Tablet's natural way round is sideways
adb logcat -c
adb shell am start -n "$PKG/$SPLASH"
sleep 45
adb shell input keyevent KEYCODE_BACK   # a What's new card, if any
sleep 2
adb shell am start -n "$PKG/$SPLASH"
sleep 25
shot t1_home_landscape
adb shell input swipe 1280 1300 1280 500 600
sleep 5
shot t2_home_scrolled
tap 'text="Shorts"' || tap 'content-desc="Shorts"'
sleep 10
shot t3_shorts
adb shell input keyevent KEYCODE_BACK
sleep 3
tap 'text="Subscriptions"' || tap 'content-desc="Subscriptions"'
sleep 8
shot t4_subscriptions
tap 'text="Home"' || tap 'content-desc="Home"'
sleep 4
# Channel page from a link
adb shell am start -a android.intent.action.VIEW -d "https://www.youtube.com/@AsliKahaniMedia" $PKG
sleep 18
shot t5_channel_landscape
adb shell input swipe 1280 1300 1280 500 600
sleep 5
shot t6_channel_scrolled
# Upright
rot 1
sleep 6
shot t7_channel_portrait
adb shell input keyevent KEYCODE_BACK
sleep 4
shot t8_home_portrait
rot 0
sleep 5
tap 'text="You"' || tap 'content-desc="You"'
sleep 6
shot t9_you

# Open YouTube links (#107): the YouTube app holds the links on this emulator
tap 'resource-id="[^"]*phone_settings_button"'
sleep 4
noanr
findtap 'text="Open YouTube links in StreamTube"'
sleep 3
shot t10_open_links

timeout 20 adb logcat -d | grep -E "AndroidRuntime|FATAL|PhoneChannel" | tail -60
