package io.github.g633.voicechatplus.integration;

import de.maxhenkel.voicechat.VoicechatClient;
import io.github.g633.voicechatplus.core.VolumeStep;
import java.util.OptionalDouble;
import java.util.UUID;

/** Client-thread adjustment of the original SVC player volume, not a second gain layer. */
public final class PlayerVolumeAdjustment {
    private PlayerVolumeAdjustment() {}

    public static OptionalDouble adjust(UUID id, String name, double scroll) {
        var config = VoicechatClient.PLAYER_VOLUME_CONFIG;
        var names = VoicechatClient.USERNAME_CACHE;
        if (config == null || names == null || id == null || name == null || name.isBlank()
                || !Double.isFinite(scroll) || scroll == 0) return OptionalDouble.empty();
        double current = config.getVolume(id);
        if (!Double.isFinite(current) || current < 0 || current > 4) return OptionalDouble.empty();
        double next = VolumeStep.adjust(current, scroll);
        // AudioChannel selects UUID volume only for a known username.
        boolean missingName = !names.has(id);
        if (next != current || (missingName && config.contains(id))) {
            config.setVolume(id, next, "Volume of " + name);
            if (missingName) names.updateUsername(id, name);
            config.save();
        }
        return OptionalDouble.of(next);
    }
}
