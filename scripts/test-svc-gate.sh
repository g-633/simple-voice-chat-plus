#!/usr/bin/env bash
set -Eeuo pipefail
cd "$(dirname "$0")/.."
: "${JAVA_HOME:?Set JAVA_HOME to JDK 25}"
: "${SVC_JAR:?Set SVC_JAR to the installed target SVC 2.6.27+26.3 JAR}"
test -f "$SVC_JAR"
mkdir -p build/svc-gate-test
mapfile -t sources < <(find src/main/java/io/github/g633/voicechatplus/core src/main/java/io/github/g633/voicechatplus/integration/SvcAudioGate.java src/test/java/io/github/g633/voicechatplus/integration -name '*.java' -type f | sort)
"$JAVA_HOME/bin/javac" --release 25 -cp "$SVC_JAR" -d build/svc-gate-test "${sources[@]}"
"$JAVA_HOME/bin/java" -cp "build/svc-gate-test:$SVC_JAR" io.github.g633.voicechatplus.integration.SvcAudioGateTest
