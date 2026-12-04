package io.github.g633.voicechatplus.core;

import java.util.Objects;

/**
 * Session state machine. All writes are serialized on the client thread;
 * the immutable published state can be read by audio threads.
 */
public final class ProfileSession {
    private VoiceProfiles profiles;
    private boolean configError;
    private volatile State state;
    private boolean scoped;
    private String dimensionId, groupKey;

    public ProfileSession(VoiceProfiles profiles) {
        this(profiles, false);
    }

    public ProfileSession(VoiceProfiles profiles, boolean configError) {
        this.profiles = Objects.requireNonNull(profiles);
        this.configError = configError;
        publish(0, null, null, VoicePolicy.DISABLED);
    }

    public State state() { return state; }

    /** New connection: invalidate all earlier context events. */
    public synchronized long connect(String serverKey) {
        VoiceProfiles.requireKey(serverKey);
        scoped = false;
        dimensionId = groupKey = null;
        long generation = Math.incrementExact(state.generation());
        publish(generation, serverKey, null, profiles.resolve(serverKey, null));
        return generation;
    }

    /** A null world means that the adapter cannot currently identify it. */
    public synchronized boolean world(long generation, String worldKey) {
        State before = state;
        if (!before.connected() || before.generation() != generation) return false;
        scoped = false;
        dimensionId = groupKey = null;
        VoicePolicy next = profiles.resolve(before.serverKey(), worldKey);
        if (worldKey == null) next = VoiceProfiles.stricter(before.policy(), next);
        publish(generation, before.serverKey(), worldKey, next);
        return true;
    }

    /** Publish dimension and group together; never expose an intermediate relaxed policy. */
    public synchronized boolean context(long generation, String dimension, String group, boolean boundary) {
        State before = state;
        if (!before.connected() || before.generation() != generation) return false;
        scoped = true;
        dimensionId = dimension;
        groupKey = group;
        String key = profiles.contextKey(before.serverKey(), dimension, group);
        VoicePolicy next = profiles.resolveContext(before.serverKey(), dimension, group);
        if (key == null) next = VoiceProfiles.stricter(before.policy(), next);
        publish(generation, before.serverKey(), key, next, boundary && profiles.hasGroupRules(before.serverKey()));
        return true;
    }

    public synchronized boolean disconnect(long generation) {
        if (!state.connected() || state.generation() != generation) return false;
        scoped = false;
        dimensionId = groupKey = null;
        publish(generation, null, null, VoicePolicy.DISABLED);
        return true;
    }

    public synchronized void replaceProfiles(VoiceProfiles replacement) {
        profiles = Objects.requireNonNull(replacement);
        State before = state;
        if (!before.connected()) {
            publish(before.generation(), null, null, VoicePolicy.DISABLED);
            return;
        }
        String key = scoped ? profiles.contextKey(before.serverKey(), dimensionId, groupKey) : before.worldKey();
        VoicePolicy next = scoped ? profiles.resolveContext(before.serverKey(), dimensionId, groupKey)
                : profiles.resolve(before.serverKey(), key);
        if (key == null) next = VoiceProfiles.stricter(before.policy(), next);
        publish(before.generation(), before.serverKey(), key, next);
    }

    /** Explicitly saved policy, resolved against the latest known context in one publication. */
    public synchronized void applySaved(VoiceProfiles replacement, String worldKey) {
        profiles = Objects.requireNonNull(replacement);
        configError = false;
        scoped = false;
        dimensionId = groupKey = null;
        State before = state;
        if (!before.connected()) {
            publish(before.generation(), null, null, VoicePolicy.DISABLED);
        } else {
            publish(before.generation(), before.serverKey(), worldKey,
                    profiles.resolve(before.serverKey(), worldKey));
        }
    }

    public synchronized void applySavedContext(VoiceProfiles replacement, String dimension, String group) {
        profiles = Objects.requireNonNull(replacement);
        configError = false;
        scoped = true;
        dimensionId = dimension;
        groupKey = group;
        State before = state;
        if (!before.connected()) {
            publish(before.generation(), null, null, VoicePolicy.DISABLED);
        } else {
            publish(before.generation(), before.serverKey(),
                    profiles.contextKey(before.serverKey(), dimension, group),
                    profiles.resolveContext(before.serverKey(), dimension, group));
        }
    }

    private void publish(long generation, String serverKey, String worldKey, VoicePolicy policy) {
        publish(generation, serverKey, worldKey, policy, false);
    }

    private void publish(long generation, String serverKey, String worldKey, VoicePolicy policy, boolean forceEpoch) {
        var before = state;
        var effective = configError ? VoicePolicy.DISABLED : policy;
        boolean enabled = configError || !profiles.servers().isEmpty();
        boolean pass = !enabled || (serverKey != null && effective.allowReceive(false));
        long epoch = before == null ? 0 : before.playbackEpoch();
        if (before != null && (forceEpoch || before.passIncoming() != pass)) epoch = Math.incrementExact(epoch);
        state = new State(generation, serverKey, worldKey, effective, enabled, configError, epoch);
    }

    public record State(long generation, String serverKey, String worldKey, VoicePolicy policy,
                        boolean gateEnabled, boolean configError, long playbackEpoch) {
        public boolean acceptsPlayback(long submittedEpoch) {
            return passIncoming() && playbackEpoch == submittedEpoch;
        }
        public boolean passOutgoing() { return !gateEnabled || allowTransmit(false, false); }
        public boolean passIncoming() { return !gateEnabled || allowReceive(false); }
        public boolean connected() { return serverKey != null; }
        public boolean allowTransmit(boolean userMuted, boolean userDisabled) {
            return connected() && policy.allowTransmit(userMuted, userDisabled);
        }
        public boolean allowReceive(boolean userDisabled) {
            return connected() && policy.allowReceive(userDisabled);
        }
    }
}
