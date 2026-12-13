#!/bin/bash
# Check Riffbox screens without loading a preset or changing any controls.
set -euo pipefail
cd "$(dirname "$0")/.."
if [ "$(adb -d shell getprop ro.product.model | tr -d '\r')" != "SM-A217M" ]; then
    echo "Este teste usa a posição dos botões no Galaxy A21s."
    exit 1
fi
[ "${1:-}" = "--installed" ] || adb -d install --no-incremental -r build/Riffbox.apk
adb -d shell am start -W -n br.com.riffbox/.MainActivity
in_app(){
    adb -d shell dumpsys activity activities | grep 'ResumedActivity.*br.com.riffbox' >/dev/null
    adb -d shell dumpsys window | grep -E 'mCurrentFocus=.*(br.com.riffbox/br.com.riffbox.MainActivity|Áudio|Afinador|Setups|Ordem do sinal|STACK|HOT GLASS|HUSH|SQUEEZE|VOODOO|WOOLLY|GREEN FIRE|RIOT|ORBIT|JET STREAM|PACIFIC|PULSE|TAPE ECHO|CATHEDRAL)\}'
}
photo(){
    sleep 0.6
    in_app
    adb -d exec-out screencap -p > "build/rack-$1.png"
}
if adb -d shell dumpsys window | grep -E 'mCurrentFocus=.*Áudio\}' >/dev/null; then
    in_app
    adb -d shell input keyevent KEYCODE_BACK
fi
photo main
screen(){
    in_app
    adb -d shell input tap "$2" "$3"
    photo "$1"
    in_app
    adb -d shell input keyevent KEYCODE_BACK
    sleep 0.45
}
screen audio 620 1475
# Abrir o afinador agora ativa o microfone. Não abrir no teste de navegação.
screen library 200 215
screen chain 610 1240
screen effect 240 1240
in_app
adb -d shell 'pidof br.com.riffbox && dumpsys package br.com.riffbox | grep versionName'
