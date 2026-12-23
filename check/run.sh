P=ua.west.jblir
shot() { sleep ${2:-2}; adb exec-out screencap -p > s.png; convert s.png -resize 420x420 -quality 60 s.jpg; echo "@@IMG $1"; base64 -w 200 s.jpg; echo "@@END"; }
tap() { adb shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1; xy=$(adb shell cat /sdcard/u.xml | tr '>' '\n' | grep -E "$1" | head -1 | grep -oE 'bounds="[^"]*"' | grep -oE '[0-9]+' | tr '\n' ' '); set -- $xy "$1"; [ $# -ge 5 ] && adb shell input tap $((($1+$3)/2)) $((($2+$4)/2)) && echo "@@ tapped $5" || echo "@@ NOT FOUND $*"; }
state() { echo "@@ $1: pid=$(adb shell pidof $P) top=$(adb shell dumpsys activity activities | grep -m1 -E 'ResumedActivity' | grep -oE '[a-z.]+/[^ }]*')"; }
adb install app/build/outputs/apk/release/app-release.apk
adb root; adb wait-for-device; sleep 2
adb logcat -c
adb shell cmd statusbar add-tile $P/.RemoteTile; adb shell cmd statusbar expand-settings; shot jbl-qs 4; adb shell cmd statusbar collapse
adb shell am start -W -n $P/.PanelActivity; shot jbl-port; state port
adb shell settings put system accelerometer_rotation 0; adb shell settings put system user_rotation 1; shot jbl-land 4
adb shell input swipe 1100 800 1100 300 300; shot jbl-land-end; state land
adb logcat -d | grep -E 'FATAL|AndroidRuntime|'$P | grep -E 'E Andr|FATAL' | head -20 | sed 's/^/@@ /'
echo "@@ done"
