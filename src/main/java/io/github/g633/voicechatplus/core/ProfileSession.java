package io.github.g633.voicechatplus.core;

import java.util.Objects;

/**
 * Session state machine. All writes are serialized on the client thread;
 * the immutable published state can be read by audio threads.
 */
public final class ProfileSession {
    private VoiceProfiles profiles;
    private volatile State state = new State(0, null, null, VoicePolicy.DISABLED);

    public ProfileSession(VoiceProfiles profiles) {
        this.profiles = Objects.requireNonNull(profiles);
    }

    public State state() { return state; }

    /** New connection: invalidate all earlier context events. */
    public synchronized long connect(String serverKey) {
        VoiceProfiles.requireKey(serverKey);
        long generation = Math.incrementExact(state.generation());
        state = new State(generation, serverKey, null, profiles.resolve(serverKey, null));
        return generation;
    }

    /** A null world means that the adapter cannot currently identify it. */
    public synchronized boolean world(long generation, String worldKey) {
        State before = state;
        if (!before.connected() || before.generation() != generation) return false;
        VoicePolicy next = profiles.resolve(before.serverKey(), worldKey);
        if (worldKey == null) next = VoiceProfiles.stricter(before.policy(), next);
        state = new State(generation, before.serverKey(), worldKey, next);
        return true;
    }

    public synchronized boolean disconnect(long generation) {
        if (!state.connected() || state.generation() != generation) return false;
        state = new State(generation, null, null, VoicePolicy.DISABLED);
        return true;
    }

    public synchronized void replaceProfiles(VoiceProfiles replacement) {
        profiles = Objects.requireNonNull(replacement);
        State before = state;
        if (!before.connected()) return;
        VoicePolicy next = profiles.resolve(before.serverKey(), before.worldKey());
        if (before.worldKey() == null) next = VoiceProfiles.stricter(before.policy(), next);
        state = new State(before.generation(), before.serverKey(), before.worldKey(), next);
    }

    public record State(long generation, String serverKey, String worldKey, VoicePolicy policy) {
        public boolean connected() { return serverKey != null; }
        public boolean allowTransmit(boolean userMuted, boolean userDisabled) {
            return connected() && policy.allowTransmit(userMuted, userDisabled);
        }
        public boolean allowReceive(boolean userDisabled) {
            return connected() && policy.allowReceive(userDisabled);
        }
    }
}
