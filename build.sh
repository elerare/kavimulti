#!/bin/bash
# Manual release build (no Gradle): aapt2 + javac + d8 + zipalign + apksigner.
# Local: JDK 17 + Android SDK 34 in ~/workspace/android-toolchain (defaults below),
#        keystore at keystore/kavimulti.jks, password in keystore/password.txt.
# CI (GitHub Actions): set JAVA_HOME / ANDROID_HOME (runner provides both),
#        KEYSTORE_FILE, KEY_ALIAS, KEYSTORE_PASSWORD, KEY_PASSWORD from Secrets.
#        The keystore itself must never be committed to the repo.
# libs/webkit/classes.jar is a binary and is NOT in the repo; when missing,
# this script downloads the androidx.webkit 1.12.1 AAR from Google Maven
# and extracts classes.jar from it (see below).
set -euo pipefail
cd "$(dirname "$0")"
VERSION_CODE="${VERSION_CODE:-13}"
VERSION_NAME="${VERSION_NAME:-1.3.1}"
OUT_APK="${OUT_APK:-KaviMulti-v${VERSION_NAME}.apk}"
export JAVA_HOME="${JAVA_HOME:-$HOME/workspace/android-toolchain/jdk}"
export PATH="$JAVA_HOME/bin:$PATH"
SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/workspace/android-toolchain/sdk}}"
# Pick newest installed build-tools (local pins 34.0.0; CI runner may differ).
BT="$(ls -d "$SDK"/build-tools/*/ 2>/dev/null | sort -V | tail -1)"
BT="${BT%/}"
ANDROID_JAR="$SDK/platforms/android-34/android.jar"
export _JAVA_OPTIONS="${_JAVA_OPTIONS:--Xmx1024m}"

# androidx.webkit dependency: use libs/webkit/classes.jar when present,
# otherwise download the official 1.12.1 AAR from Google Maven and
# extract classes.jar. The jar/AAR stay out of git (see .gitignore).
WEBKIT_AAR_URL="https://dl.google.com/dl/android/maven2/androidx/webkit/webkit/1.12.1/webkit-1.12.1.aar"
if [ ! -f libs/webkit/classes.jar ]; then
  echo "libs/webkit/classes.jar tidak ada, mengunduh androidx.webkit 1.12.1 dari Google Maven..."
  mkdir -p libs/webkit
  TMP_AAR="$(mktemp -t webkit-1.12.1-XXXXXX.aar)"
  trap 'rm -f "$TMP_AAR"' EXIT
  if command -v curl >/dev/null 2>&1; then
    curl -fL --retry 3 -o "$TMP_AAR" "$WEBKIT_AAR_URL"
  elif command -v wget >/dev/null 2>&1; then
    wget -O "$TMP_AAR" "$WEBKIT_AAR_URL"
  else
    echo "ERROR: butuh curl atau wget untuk mengunduh $WEBKIT_AAR_URL" >&2
    exit 1
  fi
  if command -v unzip >/dev/null 2>&1; then
    unzip -o -q "$TMP_AAR" classes.jar -d libs/webkit
  elif command -v python3 >/dev/null 2>&1; then
    python3 -c 'import sys,zipfile; zipfile.ZipFile(sys.argv[1]).extract("classes.jar","libs/webkit")' "$TMP_AAR"
  else
    (cd libs/webkit && "$JAVA_HOME/bin/jar" xf "$TMP_AAR" classes.jar)
  fi
  rm -f "$TMP_AAR"
  trap - EXIT
  test -f libs/webkit/classes.jar
  echo "androidx.webkit siap: libs/webkit/classes.jar"
fi

rm -rf build
mkdir -p build/gen build/classes build/dex

"$BT/aapt2" compile --dir app/src/main/res -o build/res.zip
"$BT/aapt2" link -o build/unsigned.apk \
  -I "$ANDROID_JAR" \
  --manifest app/src/main/AndroidManifest.xml \
  --java build/gen \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code "$VERSION_CODE" --version-name "$VERSION_NAME" \
  build/res.zip

find build/gen app/src/main/java -name '*.java' > build/sources.txt
javac -source 11 -target 11 -encoding UTF-8 \
  -cp "$ANDROID_JAR:libs/webkit/classes.jar" \
  -d build/classes @build/sources.txt

find build/classes -name '*.class' > build/classfiles.txt
"$BT/d8" --release --min-api 26 --lib "$ANDROID_JAR" \
  --output build/dex @build/classfiles.txt libs/webkit/classes.jar

cd build/dex && zip -q ../unsigned.apk classes.dex && cd ../..
"$BT/zipalign" -f -p 4 build/unsigned.apk build/aligned.apk

KS_FILE="${KEYSTORE_FILE:-keystore/kavimulti.jks}"
KS_ALIAS="${KEY_ALIAS:-kavimulti}"
if [ -n "${KEYSTORE_PASSWORD:-}" ]; then
  KS_PASS="$KEYSTORE_PASSWORD"
else
  KS_PASS="$(cat keystore/password.txt)"
fi
KEY_PASS="${KEY_PASSWORD:-$KS_PASS}"
export KS_PASS KEY_PASS
"$BT/apksigner" sign \
  --ks "$KS_FILE" \
  --ks-key-alias "$KS_ALIAS" \
  --ks-pass env:KS_PASS \
  --key-pass env:KEY_PASS \
  --out "$OUT_APK" build/aligned.apk
unset KS_PASS KEY_PASS

"$BT/apksigner" verify --verbose --print-certs "$OUT_APK"
"$BT/aapt2" dump badging "$OUT_APK"
"$BT/aapt2" dump permissions "$OUT_APK"
ls -lh "$OUT_APK"
sha256sum "$OUT_APK"
echo BUILD_OK
