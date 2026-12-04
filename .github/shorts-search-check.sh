#!/usr/bin/env bash
set -eu
mkdir -p evidence
adb shell getprop ro.build.version.sdk | tr -d '\r' | tee evidence/api.txt
grep -qx 34 evidence/api.txt
adb install -g app.apk
package=org.smarttube.phone
activity=$package/com.liskovsoft.smartyoutubetv2.tv.phone.PhoneSearchActivity
for setting in all search off; do
  adb shell am force-stop "$package"
  adb logcat -c
  adb shell am start -W -n "$activity" --es shortsSearchFixture "$setting"
  sleep 5
  adb logcat -d -s ShortsSearchCheck > "evidence/$setting.log"
  adb exec-out screencap -p > "evidence/$setting.png"
  cat "evidence/$setting.log"
  if [[ "$CHECK_BUILD" == baseline || "$setting" == off ]]; then
    grep -E "$setting: .*Fixture known Short.*Fixture discovered Short.*Fixture regular video|$setting: .*Fixture regular video.*Fixture known Short.*Fixture discovered Short" "evidence/$setting.log"
  else
    grep -E "$setting: Fixture regular video\s*$" "evidence/$setting.log"
  fi
done
