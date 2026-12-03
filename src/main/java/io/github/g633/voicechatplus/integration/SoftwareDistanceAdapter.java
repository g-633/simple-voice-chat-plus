package io.github.g633.voicechatplus.integration;

import de.maxhenkel.voicechat.voice.client.ClientManager;
import de.maxhenkel.voicechat.voice.client.PositionalAudioUtils;
import io.github.g633.voicechatplus.core.DistanceGain;
import io.github.g633.voicechatplus.core.DistancePlayback;
import net.minecraft.world.phys.Vec3;

import java.util.Objects;

/** Experimental software-speaker adapter. Native mode is the default. */
public final class SoftwareDistanceAdapter {
    private static volatile DistanceGain.Mode mode = DistanceGain.Mode.NATIVE;

    private SoftwareDistanceAdapter() {}

    public static void setMode(DistanceGain.Mode replacement) {
        mode = Objects.requireNonNull(replacement);
    }

    public static DistanceGain.Mode getMode() { return mode; }

    public static float distanceFactor(float range, Vec3 position) {
        var current = mode;
        if (current == DistanceGain.Mode.NATIVE) {
            return PositionalAudioUtils.getDistanceVolume(range, position);
        }
        // Both calculations use the same camera snapshot.
        var listener = ClientManager.getCameraState().position();
        float nativeGain = PositionalAudioUtils.getDistanceVolume(range, listener, position);
        return DistancePlayback.factor(current, true, listener.distanceTo(position), range, nativeGain);
    }
}
