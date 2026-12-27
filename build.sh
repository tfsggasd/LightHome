#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
ANDROID_SDK="${ANDROID_SDK:-${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}}}"
ANDROID_JAR="${ANDROID_JAR:-$ANDROID_SDK/platforms/android-33/android.jar}"
R8_JAR="${R8_JAR:-}"
AAPT2="${AAPT2:-aapt2}"
ZIPALIGN="${ZIPALIGN:-zipalign}"
APKSIGNER="${APKSIGNER:-apksigner}"
KEY_STORE="${KEY_STORE:-lighthome-release.jks}"
KEY_ALIAS="${KEY_ALIAS:-lighthome}"
KEY_STORE_PASS="${KEY_STORE_PASS:-}"
KEY_PASS="${KEY_PASS:-$KEY_STORE_PASS}"
VERSION_NAME="1.1"
APK_NAME="LightHome-${VERSION_NAME}.apk"

if [ ! -f "$ANDROID_JAR" ]; then
    echo "android.jar not found: $ANDROID_JAR" >&2
    echo "Set ANDROID_JAR or install the Android 33 platform." >&2
    exit 1
fi

cd "$ROOT"
rm -rf build
mkdir -p build/gen build/classes build/dex

"$AAPT2" compile --dir res -o build/res.zip
"$AAPT2" link \
    -o build/base.apk \
    -I "$ANDROID_JAR" \
    --manifest AndroidManifest.xml \
    --java build/gen \
    build/res.zip

javac -encoding UTF-8 -source 8 -target 8 \
    -bootclasspath "$ANDROID_JAR" \
    -d build/classes \
    $(find build/gen src -name '*.java')

jar cf build/classes.jar -C build/classes .
if [ -n "$R8_JAR" ]; then
    java -cp "$R8_JAR" com.android.tools.r8.D8 \
        --min-api 21 \
        --lib "$ANDROID_JAR" \
        --output build/dex \
        build/classes.jar
elif command -v d8 >/dev/null 2>&1; then
    d8 --min-api 21 --lib "$ANDROID_JAR" --output build/dex build/classes.jar
else
    echo "No DEX tool found. Set R8_JAR or put d8 on PATH." >&2
    exit 1
fi

cp build/base.apk build/unsigned.apk
(cd build && zip -q -j unsigned.apk dex/classes.dex)
"$ZIPALIGN" -f 4 build/unsigned.apk build/aligned.apk

if [ ! -f "$KEY_STORE" ]; then
    if [ -z "$KEY_STORE_PASS" ]; then
        echo "No signing key. Set KEY_STORE_PASS (and optionally KEY_STORE, KEY_ALIAS, KEY_PASS) to create one." >&2
        exit 1
    fi
    keytool -genkeypair -v \
        -keystore "$KEY_STORE" \
        -storetype PKCS12 \
        -alias "$KEY_ALIAS" \
        -keyalg RSA \
        -keysize 2048 \
        -validity 10000 \
        -storepass "$KEY_STORE_PASS" \
        -keypass "$KEY_PASS" \
        -dname "CN=Light Home, OU=Personal, O=LightHome, L=Local, ST=Local, C=CN"
fi
if [ -z "$KEY_STORE_PASS" ]; then
    echo "KEY_STORE_PASS is required to sign the APK." >&2
    exit 1
fi

"$APKSIGNER" sign \
    --ks "$KEY_STORE" \
    --ks-key-alias "$KEY_ALIAS" \
    --ks-pass "pass:$KEY_STORE_PASS" \
    --key-pass "pass:$KEY_PASS" \
    --v1-signing-enabled true \
    --v2-signing-enabled true \
    --v3-signing-enabled true \
    --out "build/${APK_NAME}" \
    build/aligned.apk

"$APKSIGNER" verify --verbose "build/${APK_NAME}"
ls -lh "build/${APK_NAME}"
