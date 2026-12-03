package io.github.g633.voicechatplus.core;

import static io.github.g633.voicechatplus.core.VoicePolicy.*;
import static io.github.g633.voicechatplus.core.DistanceGain.Mode.*;

public final class CoreTest {
    private static int checks;
    private static void check(boolean value) {
        checks++;
        if (!value) throw new AssertionError("Check " + checks);
    }
    private static void near(double actual, double expected) {
        check(Math.abs(actual - expected) < 1e-9);
    }
    public static void main(String[] args) {
        check(VoicePolicy.resolve(MIC_MUTED, INHERIT) == MIC_MUTED);
        check(VoicePolicy.resolve(DISABLED, NORMAL) == NORMAL);
        check(VoicePolicy.resolve(INHERIT, INHERIT) == NORMAL);
        for (VoicePolicy p : VoicePolicy.values()) {
            check(!p.allowTransmit(true, false));
            check(!p.allowTransmit(false, true));
            check(!p.allowReceive(true));
        }
        check(NORMAL.allowTransmit(false, false));
        check(!MIC_MUTED.allowTransmit(false, false));
        check(MIC_MUTED.allowReceive(false));
        check(!DISABLED.allowTransmit(false, false));
        check(!DISABLED.allowReceive(false));
        near(DistanceGain.target(NATIVE, 12, 48, .3), .3);
        near(DistanceGain.target(COMFORT, 24, 48, .5), .75);
        near(DistanceGain.target(LINEAR, 24, 48, .5), .5);
        near(DistanceGain.target(LOCAL, 12, 48, .5), .5);
        near(DistanceGain.target(NORMALIZE, 24, 48, .3), .6);
        near(DistanceGain.target(NORMALIZE, 2, 48, .8), 1);
        for (var mode : DistanceGain.Mode.values()) {
            if (mode == NATIVE) continue;
            near(DistanceGain.target(mode, 48, 48, .1), 0);
            near(DistanceGain.target(mode, 49, 48, .1), 0);
            near(DistanceGain.target(mode, 1, 48, 0), 0);
        }
        for (double invalid : new double[]{Double.NaN, Double.POSITIVE_INFINITY, -1}) {
            try {
                DistanceGain.target(LINEAR, invalid, 48, .5);
                throw new AssertionError("Accepted invalid input");
            } catch (IllegalArgumentException expected) { checks++; }
        }
        System.out.println("CORE_TESTS=PASS checks=" + checks);
    }
}
