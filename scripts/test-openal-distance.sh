#!/usr/bin/env bash
set -Eeuo pipefail
cd "$(dirname "$0")/.."
: "${JAVA_HOME:?Set JAVA_HOME to JDK 25}"
: "${LWJGL_LIBS:?Set LWJGL_LIBS to the launcher org/lwjgl library directory}"
version=3.4.3
cp=""
for module in lwjgl lwjgl-openal lwjgl-natives-linux lwjgl-openal-natives-linux; do
    jar="$LWJGL_LIBS/$module/$version/$module-$version.jar"
    test -f "$jar"
    cp="${cp:+$cp:}$jar"
done
out=build/openal-distance-test
mkdir -p "$out"
"$JAVA_HOME/bin/javac" --release 25 -cp "$cp" -d "$out" \
    src/main/java/io/github/g633/voicechatplus/core/DistanceGain.java \
    src/main/java/io/github/g633/voicechatplus/core/NativeDistanceCorrection.java \
    src/main/java/io/github/g633/voicechatplus/integration/OpenALDistanceAdapter.java \
    src/main/java/io/github/g633/voicechatplus/integration/OpenALQueueDrain.java \
    src/test/java/io/github/g633/voicechatplus/audio/OpenALQueueDrainTest.java \
    src/test/java/io/github/g633/voicechatplus/audio/OpenALEfxDistanceTest.java \
    src/test/java/io/github/g633/voicechatplus/audio/OpenALDistanceTest.java
"$JAVA_HOME/bin/java" --enable-native-access=ALL-UNNAMED -cp "$out:$cp" \
    io.github.g633.voicechatplus.audio.OpenALDistanceTest
"$JAVA_HOME/bin/java" --enable-native-access=ALL-UNNAMED -cp "$out:$cp" \
    io.github.g633.voicechatplus.audio.OpenALQueueDrainTest
"$JAVA_HOME/bin/java" --enable-native-access=ALL-UNNAMED -cp "$out:$cp" \
    io.github.g633.voicechatplus.audio.OpenALEfxDistanceTest
