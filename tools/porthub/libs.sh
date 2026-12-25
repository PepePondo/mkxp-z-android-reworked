#!/bin/bash
# Runs inside the build container: fetch the libraries and build them for arm64
set -e
export DEBIAN_FRONTEND=noninteractive
apt-get update -q >/dev/null; apt-get install -y -q --no-install-recommends xxd wget gcc g++ libc6-dev ruby gperf patch zlib1g-dev >/dev/null
mkdir -p /w/src; cd /src; git config --global --add safe.directory '*'
tar --exclude=.git -cf - . | tar -xf - -C /w/src
cd /w/src/app/jni; bash get_deps.sh
for d in libogg libvorbis libtheora uchardet pixman physfs openal SDL2 SDL2_image SDL2_ttf SDL2_sound openssl ruby; do echo "$d $(git -C $d rev-parse HEAD)"; done > /out/commits.txt
export ANDROID_NDK_HOME=/sdk/ndk/27.3.13750724 ARCH=linux-x86_64 
M="make ABI=arm64-v8a"
$M init
# Ruby needs a Ruby of its own version to build for another system
( cp -r ruby /w/hostruby; cd /w/hostruby; autoreconf -i; ./configure --prefix=/w/hr --disable-install-doc --disable-rubygems --with-out-ext=openssl,readline,dbm,gdbm,fiddle,psych; make -j8; make install || test -x /w/hr/bin/ruby ) > /out/hostruby.log 2>&1 &
H=$!
$M pixman > /out/pixman.log 2>&1 & P1=$!
$M iconv > /out/iconv.log 2>&1 & P2=$!
$M openal > /out/openal.log 2>&1 & P3=$!
$M openssl > /out/openssl.log 2>&1 & P4=$!
for p in "$H hostruby" "$P1 pixman" "$P2 iconv" "$P3 openal" "$P4 openssl"; do set -- $p; if wait $1; then echo "ok $2"; else echo "FAILED $2"; tail -15 /out/$2.log; F=1; fi; done
[ -z "$F" ] || exit 1
export PATH=/w/hr/bin:$PATH; ruby -v
# No bundled gems: a game doesn't use them, and they would be fetched over plain http
: > ruby/gems/bundled_gems
# Installing Ruby's own gems needs psych, which isn't built: by then the library is in place
$M ruby > /out/ruby.log 2>&1 || test -f build-arm64-v8a/lib/libruby.so || { echo FAILED ruby; tail -30 /out/ruby.log; exit 1; }
ls -la build-arm64-v8a/lib
