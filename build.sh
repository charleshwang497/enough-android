#!/usr/bin/env bash
set -eu
sdk=${ANDROID_HOME:-$HOME/Library/Android/sdk}
export PATH="$sdk/build-tools/34.0.0:$PATH"
jar="$sdk/platforms/android-34/android.jar"
mkdir -p build/classes
javac -encoding UTF-8 -source 8 -target 8 -bootclasspath "$jar:$sdk/build-tools/34.0.0/core-lambda-stubs.jar" -d build/classes src/*.java
d8 --min-api 26 --lib "$jar" --output build $(find build/classes -name '*.class')
aapt2 compile --dir res -o build/res.zip
aapt2 link build/res.zip -I "$jar" --manifest AndroidManifest.xml -o build/base.apk
(cd build && zip -q base.apk classes.dex)
zipalign -f 4 build/base.apk build/aligned.apk
if [ ! -f build/debug.jks ]; then
 keytool -genkeypair -keystore build/debug.jks -alias debug -storepass android -keypass android -keyalg RSA -validity 3650 -dname CN=Debug
fi
apksigner sign --ks build/debug.jks --ks-pass pass:android --out build/Enough.apk build/aligned.apk
apksigner verify build/Enough.apk
