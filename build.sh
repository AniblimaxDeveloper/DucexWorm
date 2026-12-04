#!/data/data/com.termux/files/usr/bin/bash
set -e

PKG_NAME="com.ducexworm.ai"
APP_NAME="DucexWorm"
VERSION="1.0.0"

echo "=== [1/5] Kompilasi Resource (AAPT2) ==="
aapt2 compile --dir app/src/main/res -o app/compiled_res.zip
aapt2 link -o app/unsigned.apk \
  -I $PREFIX/share/aapt/android.jar \
  --manifest app/src/main/AndroidManifest.xml \
  -R app/compiled_res.zip \
  --java app/src/main/java \
  --auto-add-overlay

echo "=== [2/5] Kompilasi Kode Java/Kotlin ==="
javac -source 11 -target 11 -classpath $PREFIX/share/aapt/android.jar \
  -d app/classes \
  $(find app/src/main/java -name "*.java")

echo "=== [3/5] Konversi ke DEX (D8) ==="
d8 --lib $PREFIX/share/aapt/android.jar \
  --output app/ \
  $(find app/classes -name "*.class")

echo "=== [4/5] Pengemasan APK ==="
cd app
zip -j unsigned.apk classes.dex
zip -r unsigned.apk libs/ 2>/dev/null || true
zipalign -f 4 unsigned.apk aligned.apk

echo "=== [5/5] Signing APK (Debug/Release) ==="
if [ ! -f ducexworm.keystore ]; then
  keytool -genkey -v -keystore ducexworm.keystore -alias ducexworm \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass ducexpass -keypass ducexpass -dname "CN=DucexWorm"
fi

apksigner sign --ks ducexworm.keystore --ks-key-alias ducexworm \
  --ks-pass pass:ducexpass --key-pass pass:ducexpass \
  --out DucexWorm-release.apk aligned.apk

echo "✅ Build Berhasil: app/DucexWorm-release.apk"
