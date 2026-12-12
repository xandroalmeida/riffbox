#!/bin/bash
# Offline SDK build for macOS. No Gradle daemon or downloads.
set -eu
cd "$(dirname "$0")"
export JAVA_HOME="${JAVA_HOME_17:-$(/usr/libexec/java_home -v 17)}"
export PATH="$JAVA_HOME/bin:$PATH"
sdk=${ANDROID_HOME:-$HOME/Library/Android/sdk}
bt="$sdk/build-tools/35.0.0"
ndk="$sdk/ndk/28.2.13676358/toolchains/llvm/prebuilt/darwin-x86_64/bin"
platform="$sdk/platforms/android-35/android.jar"
src=app/src/main
out=build/sdk
rm -rf "$out"
mkdir -p "$out"/{java,classes,dex}
"$bt/aapt2" compile --dir "$src/res" -o "$out/res.zip"
sed 's/<manifest /<manifest package="br.com.riffbox" /' "$src/AndroidManifest.xml" > "$out/AndroidManifest.xml"
"$bt/aapt2" link -I "$platform" --manifest "$out/AndroidManifest.xml" --java "$out/java" --min-sdk-version 28 --target-sdk-version 35 --version-code 3 --version-name 1.2 -o "$out/app.apk" "$out/res.zip"
javac -encoding UTF-8 --release 11 -cp "$platform" -d "$out/classes" "$src"/java/br/com/riffbox/*.java "$out"/java/br/com/riffbox/R.java
jar cf "$out/classes.jar" -C "$out/classes" .
"$bt/d8" --lib "$platform" --min-api 28 --output "$out/dex" "$out/classes.jar"
build_abi() {
    mkdir -p "$out/dex/lib/$1"
    "$ndk/${2}28-clang++" -O3 -std=c++17 -Wall -Wextra -fPIC -shared -static-libstdc++ -Wl,-soname,libriffbox.so -Wl,-z,max-page-size=16384 -o "$out/dex/lib/$1/libriffbox.so" "$src/cpp/audio.cpp" -laaudio
    "$ndk/llvm-strip" "$out/dex/lib/$1/libriffbox.so"
}
build_abi arm64-v8a aarch64-linux-android
build_abi armeabi-v7a armv7a-linux-androideabi
build_abi x86_64 x86_64-linux-android
(cd "$out/dex" && zip -q -0 -r ../app.apk classes.dex lib)
"$bt/zipalign" -P 16 -f 4 "$out/app.apk" "$out/aligned.apk"
key="$HOME/.android/debug.keystore"
if [ ! -r "$key" ]; then
    key=build/debug.keystore
    [ -r "$key" ] || keytool -genkeypair -keystore "$key" -alias androiddebugkey -keyalg RSA -storepass android -keypass android -validity 10000 -dname "CN=Android Debug"
fi
"$bt/apksigner" sign --ks "$key" --ks-key-alias androiddebugkey --ks-pass pass:android --key-pass pass:android --out build/Riffbox.apk "$out/aligned.apk"
"$bt/apksigner" verify --verbose build/Riffbox.apk
