#!/usr/bin/env bash
# Self-contained, no-Gradle APK build for Trap Launcher.
# Requires: a JDK (17+), and the Android cmdline-tools SDK with
#   build-tools;34.0.0, build-tools;35.0.0 and platforms;android-34.
# On macOS/Homebrew these default to the paths below; override with
# JAVA_HOME and ANDROID_SDK_ROOT if yours differ.
set -euo pipefail

HERE="$(cd "$(dirname "$0")" && pwd)"

# --- toolchain discovery ---------------------------------------------------
if [ -z "${JAVA_HOME:-}" ]; then
    for p in /opt/homebrew/opt/openjdk/libexec/openjdk.jdk/Contents/Home \
             "$(/usr/libexec/java_home 2>/dev/null || true)"; do
        if [ -n "$p" ] && [ -x "$p/bin/java" ]; then export JAVA_HOME="$p"; break; fi
    done
fi
[ -n "${JAVA_HOME:-}" ] || { echo "ERROR: set JAVA_HOME (no JDK found)"; exit 1; }
export PATH="$JAVA_HOME/bin:$PATH"

SDKROOT="${ANDROID_SDK_ROOT:-/opt/homebrew/share/android-commandlinetools}"
BT="$SDKROOT/build-tools/34.0.0"
D8BT="$SDKROOT/build-tools/35.0.0"     # newer d8 handles modern JDK class files
ANDROID_JAR="$SDKROOT/platforms/android-34/android.jar"
for f in "$BT/aapt2" "$D8BT/d8" "$BT/apksigner" "$BT/zipalign" "$ANDROID_JAR"; do
    [ -e "$f" ] || { echo "ERROR: missing SDK component: $f"; exit 1; }
done

# Third-party libraries (smbj + deps). Fetch with ./fetch-deps.sh if missing.
LIBS="$HERE/libs"
JARS=""
if [ -d "$LIBS" ]; then
    JARS=$(find "$LIBS" -name '*.jar' | tr '\n' ':'); JARS="${JARS%:}"
fi
[ -n "$JARS" ] || { echo "ERROR: no jars in libs/ — run ./fetch-deps.sh"; exit 1; }

# --- paths -----------------------------------------------------------------
OUT="$HERE/.build/out"
GEN="$HERE/.build/gen"
OBJ="$HERE/.build/obj"
# Signing key: override with TRAP_KEYSTORE / TRAP_STORE_PASS / TRAP_KEY_PASS
# (e.g. in CI) to keep a stable signature across builds; defaults to an
# auto-generated debug keystore.
KS="${TRAP_KEYSTORE:-$HERE/.build/debug.keystore}"
KSTORE_PASS="${TRAP_STORE_PASS:-android}"
KKEY_PASS="${TRAP_KEY_PASS:-android}"
rm -rf "$OUT" "$GEN" "$OBJ"
mkdir -p "$OUT" "$GEN" "$OBJ" "$OUT/flat" "$(dirname "$KS")"

echo "== [1/7] aapt2 compile resources =="
"$BT/aapt2" compile --dir "$HERE/res" -o "$OUT/flat"

echo "== [2/7] aapt2 link =="
ASSET_ARGS=()
[ -d "$HERE/assets" ] && ASSET_ARGS=(-A "$HERE/assets")
"$BT/aapt2" link -o "$OUT/base.apk" -I "$ANDROID_JAR" \
    --manifest "$HERE/AndroidManifest.xml" --java "$GEN" \
    --min-sdk-version 21 --target-sdk-version 34 \
    "${ASSET_ARGS[@]}" \
    -R "$OUT"/flat/*.flat --auto-add-overlay

echo "== [3/7] javac =="
JAVAS=$(find "$HERE/src" "$GEN" -name '*.java')
javac --release 17 -cp "$ANDROID_JAR:$JARS" -d "$OBJ" $JAVAS

echo "== [4/7] d8 -> dex (app classes + libraries; multidex as needed) =="
CLASSES=$(find "$OBJ" -name '*.class')
"$D8BT/d8" --min-api 21 --lib "$ANDROID_JAR" --output "$OUT" \
    $CLASSES $(echo "$JARS" | tr ':' ' ')

echo "== [5/7] package dex into apk =="
cp "$OUT/base.apk" "$OUT/unsigned.apk"
( cd "$OUT" && zip -j "$OUT/unsigned.apk" "$OUT"/classes*.dex >/dev/null )

echo "== [6/7] zipalign =="
"$BT/zipalign" -f -p 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"

echo "== [7/7] sign =="
if [ ! -f "$KS" ]; then
    if [ -n "${TRAP_KEYSTORE:-}" ]; then
        echo "ERROR: TRAP_KEYSTORE set but not found: $KS"; exit 1
    fi
    echo "   (generating debug keystore)"
    keytool -genkeypair -keystore "$KS" -storepass "$KSTORE_PASS" -keypass "$KKEY_PASS" \
        -alias trap -keyalg RSA -keysize 2048 -validity 10000 \
        -dname "CN=Trap Launcher, O=rmlabs, C=US" >/dev/null 2>&1
fi
"$BT/apksigner" sign --ks "$KS" --ks-pass pass:"$KSTORE_PASS" --key-pass pass:"$KKEY_PASS" \
    --out "$OUT/TrapLauncher.apk" "$OUT/aligned.apk"
"$BT/apksigner" verify "$OUT/TrapLauncher.apk" >/dev/null && echo "   signature OK"

echo "BUILD OK -> $OUT/TrapLauncher.apk"
