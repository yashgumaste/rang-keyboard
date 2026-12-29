#!/bin/bash
# Checks autocorrect and colour reading on a desktop, without a phone. Needs ANDROID_HOME.
set -e; cd "$(dirname "$0")/.."; J=keyboard/java/com/rang/keyboard; O=$(mktemp -d); trap 'rm -rf "$O"' EXIT
javac -nowarn -encoding UTF-8 -cp "${ANDROID_HOME:-$HOME/sdk}/platforms/android-35/android.jar" -d "$O" test/LangTest.java $J/Lang.java $J/Learn.java $J/Sampler.java
java -cp "$O" com.rang.keyboard.LangTest keyboard/assets
