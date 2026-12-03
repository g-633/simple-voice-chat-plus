package io.github.g633.voicechatplus.core;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Edit one rule without discarding unrelated or unknown world rules. */
public final class ProfileEditor {
    private ProfileEditor() {}

    public static VoicePolicy get(VoiceProfiles profiles, String server, String world) {
        var p = profiles.servers().get(VoiceProfiles.requireKey(server));
        if (p == null) return VoicePolicy.INHERIT;
        return world == null ? p.policy() : p.worlds().getOrDefault(world, VoicePolicy.INHERIT);
    }

    public static VoiceProfiles update(VoiceProfiles profiles, String server, String world, VoicePolicy value) {
        VoiceProfiles.requireKey(server);
        Objects.requireNonNull(value);
        if (world != null) VoiceProfiles.requireKey(world);
        var all = new HashMap<>(profiles.servers());
        var previous = all.getOrDefault(server,
                new VoiceProfiles.ServerProfile(VoicePolicy.INHERIT, Map.of()));
        var worlds = new HashMap<>(previous.worlds());
        var policy = previous.policy();
        if (world == null) policy = value;
        else if (value == VoicePolicy.INHERIT) worlds.remove(world);
        else worlds.put(world, value);
        if (policy == VoicePolicy.INHERIT && worlds.isEmpty()) all.remove(server);
        else all.put(server, new VoiceProfiles.ServerProfile(policy, worlds));
        return new VoiceProfiles(all);
    }
}
