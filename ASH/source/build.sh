#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
: "${ANDROID_JAR:?set ANDROID_JAR}"
: "${BUILD_TOOLS:?set BUILD_TOOLS}"
: "${ECJ_JAR:?set ECJ_JAR}"
: "${KEYSTORE:?set KEYSTORE}"
: "${KEYSTORE_PASSWORD:?set KEYSTORE_PASSWORD}"
OUT="$PWD/out"
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/dex"
"$BUILD_TOOLS/aapt2" compile --dir res -o "$OUT/res.zip"
"$BUILD_TOOLS/aapt2" link -I "$ANDROID_JAR" --manifest AndroidManifest.xml -A assets -R "$OUT/res.zip" --auto-add-overlay -o "$OUT/base.apk"
if [[ -z "${COMPILE_JAR:-}" ]]; then
 COMPILE_JAR="$OUT/android-compile.jar"
 python3 - "$ANDROID_JAR" "$COMPILE_JAR" <<'PYFILTER'
import sys,zipfile
with zipfile.ZipFile(sys.argv[1]) as src, zipfile.ZipFile(sys.argv[2],'w',zipfile.ZIP_DEFLATED) as dst:
 for n in src.namelist():
  if n.endswith('.class') and not n.startswith(('java/','javax/','jdk/','sun/','org/w3c/','org/xml/sax/')): dst.writestr(n,src.read(n))
PYFILTER
fi
java -jar "$ECJ_JAR" -source 8 -target 8 -encoding UTF-8 -classpath "${COMPILE_JAR:-$ANDROID_JAR}" -d "$OUT/classes" $(find src -name '*.java')
"$BUILD_TOOLS/d8" --min-api 31 --lib "$ANDROID_JAR" --output "$OUT/dex" $(find "$OUT/classes" -name '*.class')
python3 - "$OUT" <<'PY'
import zipfile,sys,pathlib
o=pathlib.Path(sys.argv[1])
with zipfile.ZipFile(o/'base.apk','a',zipfile.ZIP_DEFLATED) as z:
 for p in (o/'dex').glob('*.dex'): z.write(p,p.name)
 for p in pathlib.Path('native').rglob('*.so'): z.write(p,str(p.relative_to('native')))
PY
"$BUILD_TOOLS/zipalign" -f -P 16 4 "$OUT/base.apk" "$OUT/aligned.apk"
"$BUILD_TOOLS/apksigner" sign --ks "$KEYSTORE" --ks-pass "pass:$KEYSTORE_PASSWORD" --key-pass "pass:$KEYSTORE_PASSWORD" --out "$OUT/ASH.apk" "$OUT/aligned.apk"
"$BUILD_TOOLS/apksigner" verify --verbose "$OUT/ASH.apk"
"$BUILD_TOOLS/zipalign" -c -P 16 4 "$OUT/ASH.apk"
