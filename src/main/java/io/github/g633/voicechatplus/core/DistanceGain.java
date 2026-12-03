package io.github.g633.voicechatplus.core;

/** Pure curve calculation; not yet connected to the voice pipeline. */
public final class DistanceGain {
    public enum Mode { NATIVE, COMFORT, LINEAR, LOCAL, NORMALIZE }
    private DistanceGain() {}

    /**
     * Target distance gain, not a multiplier to apply on top of attenuation.
     * NORMALIZE is bounded to twice the supplied native gain.
     */
    public static double target(Mode mode, double distance, double range, double nativeGain) {
        if (mode == null || !Double.isFinite(distance) || distance < 0 ||
                !Double.isFinite(range) || range <= 0 ||
                !Double.isFinite(nativeGain) || nativeGain < 0 || nativeGain > 1) {
            throw new IllegalArgumentException("Invalid distance or gain");
        }
        if (mode == Mode.NATIVE) return nativeGain;
        if (distance >= range || nativeGain == 0) return 0;
        double x = distance / range;
        return switch (mode) {
            case COMFORT -> 1 - x * x;
            case LINEAR -> 1 - x;
            case LOCAL -> 1 - Math.sqrt(x);
            case NORMALIZE -> Math.min(1, nativeGain * 2);
            case NATIVE -> nativeGain;
        };
    }
}
