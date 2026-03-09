#!/bin/bash
set -e
JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
PATH="$JAVA_HOME/bin:$PATH"
./gradlew assembleDebug
echo "APK: app/build/outputs/apk/debug/app-debug.apk"
