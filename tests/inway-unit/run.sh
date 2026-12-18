#!/bin/sh
# One command: ./run.sh   (needs JDK 17+, junit-4.13.2 + hamcrest-core-1.3 jars; auto-found in ~/.gradle)
set -e
cd "$(dirname "$0")"
JUNIT=${JUNIT:-$(find "$HOME/.gradle" "$HOME/.m2" -name 'junit-4*.jar' 2>/dev/null | head -1)}
HAM=${HAMCREST:-$(find "$HOME/.gradle" "$HOME/.m2" -name 'hamcrest-core-1.3.jar' 2>/dev/null | head -1)}
[ -n "$JUNIT" ] && [ -n "$HAM" ] || { echo "junit/hamcrest jars not found; set JUNIT= and HAMCREST="; exit 2; }
rm -rf out && mkdir out
javac -d out -cp "$JUNIT:$HAM" $(find src test -name '*.java')
java -cp "out:$JUNIT:$HAM" org.junit.runner.JUnitCore \
  org.inway.mirror.HomeLogicTest org.inway.mirror.AccentLogicTest \
  org.inway.mirror.SummarizeSettingsLogicTest org.inway.mirror.SpacesLogicTest org.inway.mirror.UiLogicTest
