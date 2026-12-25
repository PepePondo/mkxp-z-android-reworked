#!/bin/bash
# In the container, after libs.sh: build SDL and the player itself with ndk-build
set -e
cd /w/src/app/jni; cp -r /src/app/jni/mkxp-z /src/app/jni/*.mk . ; (cd mkxp-z && sh make_xxd.sh >/dev/null)
/sdk/ndk/27.3.13750724/ndk-build NDK_PROJECT_PATH=/w/src/app APP_BUILD_SCRIPT=/w/src/app/jni/Android.mk NDK_APPLICATION_MK=/w/src/app/jni/Application.mk APP_ABI=arm64-v8a APP_PLATFORM=android-21 -j14 > /out/ndk.log 2>&1 || { grep -n "error:\|Error " /out/ndk.log | head -40; exit 1; }
rm -rf /out/libs; mkdir -p /out/libs; cp -r /w/src/app/libs/arm64-v8a /out/libs/; ls -la /out/libs/arm64-v8a
