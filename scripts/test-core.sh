#!/usr/bin/env bash
set -Eeuo pipefail
cd "$(dirname "$0")/.."
: "${JAVA_HOME:?Set JAVA_HOME to JDK 25}"
mkdir -p build/core-test
mapfile -t sources < <(find src/main/java/io/github/g633/voicechatplus/core src/test/java/io/github/g633/voicechatplus/core -name '*.java' -type f | sort)
"$JAVA_HOME/bin/javac" --release 25 -d build/core-test "${sources[@]}"
"$JAVA_HOME/bin/java" -cp build/core-test io.github.g633.voicechatplus.core.CoreTest
"$JAVA_HOME/bin/java" -cp build/core-test io.github.g633.voicechatplus.core.ProfileTest
"$JAVA_HOME/bin/java" -cp build/core-test io.github.g633.voicechatplus.core.ProfileStoreTest
"$JAVA_HOME/bin/java" -cp build/core-test io.github.g633.voicechatplus.core.ContextTrackerTest
"$JAVA_HOME/bin/java" -cp build/core-test io.github.g633.voicechatplus.core.VolumeStepTest
"$JAVA_HOME/bin/java" -cp build/core-test io.github.g633.voicechatplus.core.DistancePlaybackTest
"$JAVA_HOME/bin/java" -cp build/core-test io.github.g633.voicechatplus.core.ProfileEditorTest
"$JAVA_HOME/bin/java" -cp build/core-test io.github.g633.voicechatplus.core.LiveProfileTest
"$JAVA_HOME/bin/java" -cp build/core-test io.github.g633.voicechatplus.core.DistanceSettingsTest
"$JAVA_HOME/bin/java" -cp build/core-test io.github.g633.voicechatplus.core.PlaybackEpochTest
"$JAVA_HOME/bin/java" -cp build/core-test io.github.g633.voicechatplus.core.BackendContextClassifierTest
"$JAVA_HOME/bin/java" -cp build/core-test io.github.g633.voicechatplus.core.BackendEvidenceTest
"$JAVA_HOME/bin/java" -cp build/core-test io.github.g633.voicechatplus.core.BackendRegistryTest
"$JAVA_HOME/bin/java" -cp build/core-test io.github.g633.voicechatplus.core.GroupPolicyTest
"$JAVA_HOME/bin/java" -cp build/core-test io.github.g633.voicechatplus.core.BackendDiagnosticsTest
"$JAVA_HOME/bin/java" -cp build/core-test io.github.g633.voicechatplus.core.WorldIdContextTest
"$JAVA_HOME/bin/java" -cp build/core-test io.github.g633.voicechatplus.core.SemanticTabTest
