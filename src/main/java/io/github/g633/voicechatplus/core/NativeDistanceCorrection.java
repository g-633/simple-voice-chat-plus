package io.github.g633.voicechatplus.core;

/** Gain-only candidate for the verified SVC linear OpenAL source configuration. */
public final class NativeDistanceCorrection {
    private NativeDistanceCorrection() {}

    public static float adjust(DistanceGain.Mode mode, float gain, boolean positional,
                               boolean linearModel, float reference, float rolloff,
                               float range, float minimum, double distance) {
        if (mode == null || mode == DistanceGain.Mode.NATIVE || !positional || !linearModel
                || reference != 0 || rolloff != 1 || minimum != 0
                || !Float.isFinite(range) || range <= 0
                || !Float.isFinite(gain) || gain <= 0
                || !Double.isFinite(distance) || distance < 0) return gain;
        if (distance >= range) return 0;
        double nativeFactor = 1 - distance / range;
        if (nativeFactor <= 0) return 0;
        double target = DistanceGain.target(mode, distance, range, nativeFactor);
        double corrected = gain * Math.min(2, target / nativeFactor);
        return corrected <= Float.MAX_VALUE ? (float) corrected : gain;
    }
}
