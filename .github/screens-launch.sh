#!/usr/bin/env bash
# #129: how often Home loads on a cold launch (with patches/test-home-direct.patch: as when signed in)
set -x
PKG=org.smarttube.phone
adb install -r -g app.apk
adb shell am start -n "$PKG/com.liskovsoft.smartyoutubetv2.tv.ui.main.SplashActivity"; sleep 20
for n in 1 2 3; do
  adb shell am force-stop $PKG; adb logcat -c; sleep 1
  adb shell am start -n "$PKG/com.liskovsoft.smartyoutubetv2.tv.ui.main.SplashActivity"; sleep 9
  echo "== cold launch $n: $(adb logcat -d | grep -c 'section loads') load(s)"; adb logcat -d | grep -E "section loads|Process: org.smarttube" | sed 's/^/== /'
done
exit 0
