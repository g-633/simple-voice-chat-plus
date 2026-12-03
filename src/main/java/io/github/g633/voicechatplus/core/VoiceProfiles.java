package io.github.g633.voicechatplus.core;

import java.util.Map;
import java.util.Objects;

/** Immutable local policy snapshot. Context keys are supplied by the adapter. */
public record VoiceProfiles(Map<String, ServerProfile> servers) {
    public VoiceProfiles {
        servers = Map.copyOf(servers);
        servers.keySet().forEach(VoiceProfiles::requireKey);
    }

    static String requireKey(String key) {
        Objects.requireNonNull(key, "context key");
        if (key.isBlank() || !key.equals(key.strip())) {
            throw new IllegalArgumentException("Invalid context key");
        }
        return key;
    }

    public VoicePolicy resolve(String serverKey, String worldKey) {
        var server = servers.get(requireKey(serverKey));
        if (worldKey != null) requireKey(worldKey);
        if (server == null) return VoicePolicy.NORMAL;
        if (worldKey != null) {
            return VoicePolicy.resolve(server.policy(),
                    server.worlds().getOrDefault(worldKey, VoicePolicy.INHERIT));
        }
        // Until the world is identified, do not assume an unrestricted world.
        VoicePolicy result = VoicePolicy.resolve(server.policy(), VoicePolicy.INHERIT);
        for (var world : server.worlds().values()) {
            result = stricter(result, VoicePolicy.resolve(server.policy(), world));
        }
        return result;
    }

    static VoicePolicy stricter(VoicePolicy a, VoicePolicy b) {
        if (a == VoicePolicy.DISABLED || b == VoicePolicy.DISABLED) return VoicePolicy.DISABLED;
        if (a == VoicePolicy.MIC_MUTED || b == VoicePolicy.MIC_MUTED) return VoicePolicy.MIC_MUTED;
        return VoicePolicy.NORMAL;
    }

    public record ServerProfile(VoicePolicy policy, Map<String, VoicePolicy> worlds) {
        public ServerProfile {
            Objects.requireNonNull(policy, "server policy");
            worlds = Map.copyOf(worlds);
            worlds.keySet().forEach(VoiceProfiles::requireKey);
        }
    }
}
