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

    /** Dimension policy, then a confirmed heuristic group override. */
    public VoicePolicy resolveContext(String serverKey, String dimensionId, String groupKey) {
        var server = servers.get(requireKey(serverKey));
        if (server == null) return VoicePolicy.NORMAL;
        if (dimensionId == null || hasOpaqueRules(serverKey)) return resolve(serverKey, null);
        VoicePolicy base = resolve(serverKey, "dimension:" + dimensionId);
        if (groupKey != null) {
            if (!groupKey.startsWith("group:")) throw new IllegalArgumentException("Invalid group key");
            String parent = parentGroup(groupKey);
            if (parent != null) {
                base = VoicePolicy.resolve(base, server.worlds().getOrDefault(parent, VoicePolicy.INHERIT));
                return VoicePolicy.resolve(base, server.worlds().getOrDefault(groupKey, VoicePolicy.INHERIT));
            }
            // A coarse group match does not identify its individual world.
            VoicePolicy inherited = VoicePolicy.resolve(base, server.worlds().getOrDefault(groupKey, VoicePolicy.INHERIT));
            VoicePolicy conservative = inherited;
            for (var entry : server.worlds().entrySet()) {
                if (groupKey.equals(parentGroup(entry.getKey())))
                    conservative = stricter(conservative, VoicePolicy.resolve(inherited, entry.getValue()));
            }
            return conservative;
        }
        // Group unknown: include every possible group override, but do
        // not discard a known dimension's own restrictions.
        for (var entry : server.worlds().entrySet()) {
            if (entry.getKey().startsWith("group:"))
                base = stricter(base, VoicePolicy.resolve(base, entry.getValue()));
        }
        return base;
    }

    /** A single explicit hierarchy segment; ordinary existing group keys are unchanged. */
    public static String parentGroup(String key) {
        if (!key.matches("group:[a-z0-9][a-z0-9_-]{0,63}/[a-z0-9][a-z0-9_-]{0,63}")) return null;
        return key.substring(0,key.indexOf('/'));
    }

    boolean hasOpaqueRules(String serverKey) {
        var server = servers.get(serverKey);
        return server != null && server.worlds().keySet().stream()
                .anyMatch(k -> !k.startsWith("dimension:") && !k.startsWith("group:"));
    }

    boolean hasGroupRules(String serverKey) {
        var server = servers.get(serverKey);
        return server != null && server.worlds().keySet().stream().anyMatch(k -> k.startsWith("group:"));
    }

    String contextKey(String serverKey, String dimensionId, String groupKey) {
        if (dimensionId == null || hasOpaqueRules(serverKey)) return null;
        if (groupKey != null) return groupKey;
        return hasGroupRules(serverKey) ? null : "dimension:" + dimensionId;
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
