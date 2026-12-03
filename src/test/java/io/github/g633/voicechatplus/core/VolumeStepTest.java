package io.github.g633.voicechatplus.core;

public final class VolumeStepTest {
    private static int checks;
    private static void eq(double a, double b) {
        checks++;
        if (Math.abs(a-b) > 1e-9 || !Double.isFinite(a)) throw new AssertionError("Volume check " + checks);
    }
    public static void main(String[] args) {
        eq(VolumeStep.adjust(1, 1), 1.05);
        eq(VolumeStep.adjust(1, -1), .95);
        eq(VolumeStep.adjust(1, 2), 1.1);
        eq(VolumeStep.adjust(1, .5), 1.025);
        eq(VolumeStep.adjust(0, -1), 0);
        eq(VolumeStep.adjust(4, 1), 4);
        eq(VolumeStep.adjust(3.99, 1), 4);
        eq(VolumeStep.adjust(.02, -1), 0);
        eq(VolumeStep.adjust(1, 1000), 1.5);
        eq(VolumeStep.adjust(1, 0), 1);
        eq(VolumeStep.adjust(1, Double.NaN), 1);
        eq(VolumeStep.adjust(1, Double.POSITIVE_INFINITY), 1);
        eq(VolumeStep.adjust(4.5, 1), 4.5);
        eq(VolumeStep.adjust(-1, 1), -1);
        System.out.println("VOLUME_STEP_TESTS=PASS checks=" + checks);
    }
}
