#!/usr/bin/env bash
# Baut FuzzyCalculatorPro.apk aus ../index.html – ohne Gradle, nur mit Android-SDK-Tools.
set -euo pipefail
cd "$(dirname "$0")"
SDK="${ANDROID_HOME:-$HOME/Android/Sdk}"
BT="$SDK/build-tools/35.0.1"
JAR="$SDK/platforms/android-35/android.jar"
VERSION_CODE="${VERSION_CODE:-1}"
VERSION_NAME="${VERSION_NAME:-1.0}"
# Signatur: eigener Keystore. Passwort aus keystore.env (nicht im Repo) oder KS_PASS, sonst Standard für Selbstbauer.
[ -f keystore.env ] && . ./keystore.env
KS="${KS:-tambourcalc.keystore}"; KS_ALIAS="${KS_ALIAS:-tambourcalc}"; KS_PASS="${KS_PASS:-selfbuild}"

rm -rf build && mkdir -p build/classes build/assets build/dex
cp ../index.html ../logo.png ../optimal.png ../params.png ../scale.png ../btn-incdec.jpg ../btn-optimize.jpg ../settings.png ../theme-1.jpg ../theme-2.jpg ../theme-3.jpg ../theme-4.jpg ../theme-5.jpg ../theme-6.jpg ../theme-7.jpg ../theme-8.jpg ../theme-9.jpg ../theme-10.jpg ../theme-11.jpg ../theme-12.jpg ../theme-13.jpg build/assets/
sed -i -E "s/\?v=[0-9]+//g" build/assets/index.html   # Cache-Versionen nur fürs Web
# Test-APK: LAYOUT=1 schaltet den Layout-Test ein, eigenes Paket + Name, damit sie neben der normalen App installiert werden kann
OUT="${OUT:-../FuzzyCalculatorPro.apk}"; MANIFEST=AndroidManifest.xml; EXTRA=()
if [ "${LAYOUT:-0}" = 1 ]; then
  sed -i "s/const SEC_LAYOUT = false;/const SEC_LAYOUT = true;/" build/assets/index.html
  grep -q "const SEC_LAYOUT = true;" build/assets/index.html || { echo "Layout-Schalter nicht gefunden"; exit 1; }
  sed 's/android:label="Fuzzy Calculator Pro"/android:label="Fuzzy Test"/' AndroidManifest.xml > build/AndroidManifest.xml; MANIFEST=build/AndroidManifest.xml
  EXTRA=(--rename-manifest-package de.tambourcalc.test)
fi

"$BT/aapt2" compile --dir res -o build/res.zip
"$BT/aapt2" link -o build/unsigned.apk -I "$JAR" \
  --manifest "$MANIFEST" "${EXTRA[@]}" -A build/assets build/res.zip \
  --min-sdk-version 24 --target-sdk-version 34 \
  --version-code "$VERSION_CODE" --version-name "$VERSION_NAME"

javac --release 11 -classpath "$JAR" -d build/classes $(find src -name '*.java')
"$BT/d8" --release --min-api 24 --lib "$JAR" --output build/dex $(find build/classes -name '*.class')
jar uf build/unsigned.apk -C build/dex classes.dex

"$BT/zipalign" -f -p 4 build/unsigned.apk build/aligned.apk

if [ ! -f "$KS" ]; then
  echo "Kein Keystore gefunden – erzeuge $KS (eigene Signatur, Passwort: $KS_PASS)"
  keytool -genkeypair -keystore "$KS" -alias "$KS_ALIAS" \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass "$KS_PASS" -keypass "$KS_PASS" -dname "CN=Fuzzy Calculator Pro (self-built)"
fi
"$BT/apksigner" sign --ks "$KS" --ks-key-alias "$KS_ALIAS" --ks-pass "pass:$KS_PASS" \
  --key-pass "pass:$KS_PASS" --out "$OUT" build/aligned.apk
"$BT/apksigner" verify "$OUT" && echo "Fertig: $(realpath "$OUT")"
