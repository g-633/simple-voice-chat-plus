package io.github.g633.voicechatplus.core;

/** Native SVC linear volume multiplier; 1.0 is 100 percent. */
public final class VolumeStep {
    private VolumeStep() {}
    public static double adjust(double current, double scroll) {
        if (!Double.isFinite(current) || !Double.isFinite(scroll) || scroll == 0
                || current < 0 || current > 4) return current;
        double steps = Math.min(10, Math.abs(scroll));
        return Math.max(0, Math.min(4, Math.round((current + Math.copySign(steps * 0.05, scroll)) * 1000) / 1000.0));
    }
}
