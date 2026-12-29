#!/bin/bash
# Builds both APKs with the plain Android tools. Needs ANDROID_HOME with platforms;android-35 and build-tools;35.0.0
set -e; cd "$(dirname "$0")"; export ANDROID_HOME=${ANDROID_HOME:-$HOME/sdk}; T=$ANDROID_HOME/build-tools/35.0.0; J=$ANDROID_HOME/platforms/android-35/android.jar
# Signing: set RANG_KEYSTORE and RANG_KEYSTORE_PASS, or put both in android/signing.env (git ignores it).
[ ! -f signing.env ] || . ./signing.env
: "${RANG_KEYSTORE_PASS:?set RANG_KEYSTORE_PASS, see README.md}"; export RANG_KEYSTORE_PASS; KS=${RANG_KEYSTORE:-rang.jks}
[ -f "$KS" ] || keytool -genkeypair -keystore "$KS" -storepass:env RANG_KEYSTORE_PASS -alias rang -keyalg RSA -keysize 2048 -validity 12000 -dname CN=Rang
mkdir -p out
for m in keyboard reader; do rm -rf out/$m; mkdir -p out/$m/{c,d}
 $T/aapt2 compile --dir $m/res -o out/$m/res.zip; A=(); [ -d $m/assets ] && A=(-A $m/assets)
 $T/aapt2 link -o out/$m/u.apk -I $J --manifest $m/AndroidManifest.xml --java out/$m/gen "${A[@]}" out/$m/res.zip
 javac -nowarn -Xlint:-options -encoding UTF-8 -source 11 -target 11 -classpath $J -d out/$m/c $(find $m/java out/$m/gen -name '*.java')
 $T/d8 --release --min-api 26 --lib $J --output out/$m/d $(find out/$m/c -name '*.class')
 (cd out/$m/d && zip -q ../u.apk classes.dex); $T/zipalign -f 4 out/$m/u.apk out/$m/a.apk
 $T/apksigner sign --ks "$KS" --ks-pass env:RANG_KEYSTORE_PASS --out out/$m.apk out/$m/a.apk; done; ls -la out/*.apk
