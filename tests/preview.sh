#!/bin/bash
set -eu
cd "$(dirname "$0")/.."
[ -d build/sdk/classes ] || ./build.sh
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"; export PATH="$JAVA_HOME/bin:$PATH"; S="/Applications/Android Studio.app/Contents"; L="$S/plugins/design-tools/resources/layoutlib/data"; export CLASSPATH="build/preview:build/sdk/classes:$S/plugins/design-tools/lib/layoutlib.jar:$S/plugins/android/lib/layoutlib-api.jar:$S/plugins/android/lib/*:$S/lib/*:$S/plugins/design-tools/lib/*"; mkdir -p build/preview; sed -E 's@BitmapFactory.decodeResource\(res,R.drawable.([a-z]+)\)@Preview.loadBitmap("app/src/main/res/drawable-nodpi/\1.png")@g' app/src/main/java/br/com/riffbox/PedalArt.java > build/preview/PedalArt.java
# Render the app's actual dial in Layoutlib without constructing an Activity or opening a mic.
sed -e 's/class TunerMeter extends View/class MeterArt/' \
    -e '/TunerMeter(Context/,/private static void drawFace/{ /private static void drawFace/!d; }' \
    -e '/private static void drawFace/i\
    void render(Canvas c,float angle){drawFace(c,paint,font,rim,paper,glass,angle);}
' app/src/main/java/br/com/riffbox/TunerMeter.java > build/preview/MeterArt.java
javac -proc:none -d build/preview build/preview/{PedalArt,MeterArt}.java tests/Preview.java tests/ManualArt.java && java -Djava.awt.headless=true br.com.riffbox.Preview "$L" "$@"
