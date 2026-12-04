package io.github.g633.voicechatplus.core;

import static io.github.g633.voicechatplus.core.DistanceGain.Mode.*;

public final class DistancePlaybackTest {
    private static int checks;
    private static void eq(float actual, double expected) {
        if (!Float.isFinite(actual) || Math.abs(actual - expected) > 1e-6)
            throw new AssertionError("Distance check " + (checks + 1));
        checks++;
    }

    public static void main(String[] args) {
        for (var mode : DistanceGain.Mode.values()) {
            eq(DistancePlayback.factor(mode, false, 24, 48, .3f), .3);
            eq(DistancePlayback.factor(mode, true, 0, 48, 0), 0);
        }
        eq(DistancePlayback.factor(NATIVE, true, 24, 48, .3f), .3);
        eq(DistancePlayback.factor(COMFORT, true, 24, 48, .5f), .75);
        eq(DistancePlayback.factor(LINEAR, true, 24, 48, .5f), .5);
        eq(DistancePlayback.factor(LOCAL, true, 12, 48, .75f), .5);
        eq(DistancePlayback.factor(NORMALIZE, true, 36, 48, .25f), .5);
        eq(DistancePlayback.factor(NORMALIZE, true, 1, 48, .98f), 1);
        for (var mode : new DistanceGain.Mode[]{COMFORT, LINEAR, LOCAL, NORMALIZE}) {
            eq(DistancePlayback.factor(mode, true, 48, 48, .01f), 0);
            eq(DistancePlayback.factor(mode, true, 49, 48, .01f), 0);
            eq(DistancePlayback.factor(mode, true, Double.NaN, 48, .5f), .5);
            eq(DistancePlayback.factor(mode, true, 1, 0, .5f), .5);
            eq(DistancePlayback.factor(mode, true, -1, 48, .5f), .5);
        }
        System.out.println("DISTANCE_PLAYBACK_TESTS=PASS checks=" + checks);
    }
}
