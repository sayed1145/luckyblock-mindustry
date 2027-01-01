#!/usr/bin/env bash
# 构建桌面 + 安卓通用 jar。
# 需要 JDK 17+、Python3 + Pillow，以及环境变量：
#   MINDUSTRY_JAR  游戏本体 (v160.5 Mindustry.jar 或 server-release.jar)
#   R8_JAR         r8.jar (内含 d8)
#   ANDROID_JAR    Android SDK 的 android.jar
set -e
cd "$(dirname "$0")"
: "${MINDUSTRY_JAR:?}" "${R8_JAR:?}" "${ANDROID_JAR:?}"
rm -rf build && mkdir -p build/classes build/dex
python3 tools/gen.py
javac -encoding utf-8 --release 8 -cp "$MINDUSTRY_JAR" -d build/classes src/luckyblock/*.java
(cd build/classes && jar cf ../desktop.jar .)
java -cp "$R8_JAR" com.android.tools.r8.D8 --min-api 14 --lib "$ANDROID_JAR" --classpath "$MINDUSTRY_JAR" --output build/dex build/desktop.jar
cp -r assets/. build/classes/
cp build/dex/classes.dex mod.hjson icon.png build/classes/
(cd build/classes && jar cf ../LuckyBlock-1.0.0-v160.5.jar .)
echo "OK: build/LuckyBlock-1.0.0-v160.5.jar"
