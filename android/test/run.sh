#!/bin/bash
# Checks autocorrect, next words, swiping, sums, swipes on backspace, split keys, version numbers, key letters, colour reading, writing checks and rewrites on a desktop, without a phone. Needs ANDROID_HOME.
set -e; cd "$(dirname "$0")/.."; J=keyboard/java/com/rang/keyboard; A="${ANDROID_HOME:-$HOME/sdk}/platforms/android-35/android.jar"; O=$(mktemp -d); trap 'rm -rf "$O"' EXIT
javac -nowarn -encoding UTF-8 -cp "$A" -d "$O" test/*.java test/stub/*.java $J/{Lang,Sense,Follow,Learn,Sampler,Glide,Engine,Sums,News,Palette,Money,Edits,Proof,Gram,School,Book,Mix,Slips,Food,Topic,Checker,Rewrite}.java
for t in LangTest SenseTest FollowTest GlideTest SumsTest UpdateTest PaletteTest MoneyTest EditsTest ProofTest RewriteTest; do java -cp "$O:$A" com.rang.keyboard.$t keyboard/assets; done
