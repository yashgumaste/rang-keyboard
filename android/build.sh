#!/bin/bash
# Builds the APK with the plain Android tools. Needs ANDROID_HOME with platforms;android-35 and build-tools;35.0.0
set -e; cd "$(dirname "$0")"; export ANDROID_HOME=${ANDROID_HOME:-$HOME/sdk}; T=$ANDROID_HOME/build-tools/35.0.0; J=$ANDROID_HOME/platforms/android-35/android.jar
# Signing: set RANG_KEYSTORE and RANG_KEYSTORE_PASS, or put both in android/signing.env (git ignores it).
[ ! -f signing.env ] || . ./signing.env
: "${RANG_KEYSTORE_PASS:?set RANG_KEYSTORE_PASS, see README.md}"; export RANG_KEYSTORE_PASS; KS=${RANG_KEYSTORE:-rang.jks}
[ -f "$KS" ] || keytool -genkeypair -keystore "$KS" -storepass:env RANG_KEYSTORE_PASS -alias rang -keyalg RSA -keysize 2048 -validity 12000 -dname CN=Rang
mkdir -p out/libs
# The Shizuku client, only used by developer mode. Fetched once and checked.
while read -r n sum; do f=out/libs/$n.aar; [ -f $f ] || curl -fsSL --retry 4 --retry-delay 5 -o $f https://repo1.maven.org/maven2/dev/rikka/shizuku/$n/13.1.5/$n-13.1.5.aar
 echo "$sum  $f" | sha256sum -c --quiet || { rm -f $f; exit 1; }; unzip -qop $f classes.jar > out/libs/$n.jar; done <<E
api 4def9bde498ef8626614c2fc5db9af4749c86f16f6c33e3f5658d35e70bab59b
provider b0f18cd9812464ec171c53cac93a819fe411718a3965c311f01eb4de265381b3
aidl 33fe7191cdd69fcb66d649264f3b0c47acb2f3d6343afc05b98dbbff6f221963
shared 4659642c9339be0a26e9c65bb8648f7ad6d8f4a465f557993ccbc78802381635
E
L=(out/libs/{api,provider,aidl,shared}.jar)
for m in keyboard; do rm -rf out/$m; mkdir -p out/$m/{c,d}
 $T/aapt2 compile --dir $m/res -o out/$m/res.zip; A=(); [ -d $m/assets ] && A=(-A $m/assets)
 $T/aapt2 link -o out/$m/u.apk -I $J --manifest $m/AndroidManifest.xml --java out/$m/gen "${A[@]}" out/$m/res.zip
 javac -nowarn -Xlint:-options -encoding UTF-8 -source 11 -target 11 -classpath "$J:$(IFS=:; echo "${L[*]}")" -d out/$m/c $(find $m/java out/$m/gen -name '*.java')
 $T/d8 --release --min-api 26 --lib $J --output out/$m/d $(find out/$m/c -name '*.class') "${L[@]}"
 (cd out/$m/d && zip -q ../u.apk classes.dex); $T/zipalign -f 4 out/$m/u.apk out/$m/a.apk
 $T/apksigner sign --ks "$KS" --ks-pass env:RANG_KEYSTORE_PASS --out out/$m.apk out/$m/a.apk; done; ls -la out/*.apk
