#!/bin/sh
# Build soma-game APK without Gradle (aapt2 + javac + d8 + apksigner)
set -eu
PROJECT="$(dirname "$0")"
cd "$PROJECT"

ANDROID_JAR="$HOME/android-sdk/platforms/android-35/android.jar"
MIN_SDK=26
TARGET_SDK=35
VERSION_CODE=1
VERSION_NAME="1.0"

KEYSTORE="$HOME/.android/debug.keystore"
KS_ALIAS=androiddebugkey
KS_PASS=android
export KS_PASS

fail() { echo "BUILD ERROR: $*" >&2; exit 1; }
for tool in aapt2 javac jar d8 apksigner keytool; do command -v "$tool" >/dev/null || fail "$tool missing"; done
[ -f AndroidManifest.xml ] || fail "no AndroidManifest.xml"

rm -rf build
mkdir -p build/classes build/dex build/gen

aapt2 compile --dir res -o build/res.zip
aapt2 link -I "$ANDROID_JAR" --manifest AndroidManifest.xml \
  --java build/gen --min-sdk-version "$MIN_SDK" --target-sdk-version "$TARGET_SDK" \
  --version-code "$VERSION_CODE" --version-name "$VERSION_NAME" \
  -o build/base.apk build/res.zip

find src build/gen -name '*.java' > build/sources.txt
javac -cp "$ANDROID_JAR" -d build/classes @build/sources.txt
jar cf build/classes.jar -C build/classes .
d8 --min-api "$MIN_SDK" --lib "$ANDROID_JAR" --output build/dex build/classes.jar

cp build/base.apk build/unsigned.apk
for dex in build/dex/classes*.dex; do
  jar --update --file build/unsigned.apk -C build/dex "$(basename "$dex")"
done

mkdir -p "$(dirname "$KEYSTORE")"
[ -f "$KEYSTORE" ] || keytool -genkeypair -keystore "$KEYSTORE" -storepass "$KS_PASS" -keypass "$KS_PASS" \
  -alias "$KS_ALIAS" -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US"

apksigner sign --ks "$KEYSTORE" --ks-key-alias "$KS_ALIAS" \
  --ks-pass env:KS_PASS --key-pass env:KS_PASS --out build/soma-world.apk build/unsigned.apk
apksigner verify build/soma-world.apk
echo "APK: $(pwd)/build/soma-world.apk"
