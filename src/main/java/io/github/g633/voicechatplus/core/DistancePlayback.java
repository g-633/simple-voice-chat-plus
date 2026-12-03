package io.github.g633.voicechatplus.core;

/** Replace only the native distance factor. Never alter the personal/master gain. */
public final class DistancePlayback {
    private DistancePlayback() {}

    public static float factor(DistanceGain.Mode mode, boolean positional,
                               double distance, float range, float nativeGain) {
        if (!positional || mode == null || mode == DistanceGain.Mode.NATIVE) return nativeGain;
        if (!Float.isFinite(nativeGain) || nativeGain < 0 || nativeGain > 1
                || !Double.isFinite(distance) || distance < 0
                || !Float.isFinite(range) || range <= 0) return nativeGain;
        return (float) DistanceGain.target(mode, distance, range, nativeGain);
    }
}
