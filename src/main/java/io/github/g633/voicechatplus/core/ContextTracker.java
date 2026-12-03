package io.github.g633.voicechatplus.core;

import java.util.Objects;

/**
 * Binds context updates to a particular play connection (identity, not equals).
 * A dimension identifier is never interpreted as an arbitrary backend world name.
 */
public final class ContextTracker {
    private final ProfileSession session;
    private VoiceProfiles profiles;
    private String dimensionId;
    private Object connection;
    private long generation;
    private String serverKey;

    public ContextTracker(VoiceProfiles profiles, ProfileSession session) {
        this.profiles = Objects.requireNonNull(profiles);
        this.session = Objects.requireNonNull(session);
    }

    /** Called on the client thread only, after the play connection is ready. */
    public void join(Object token, String server) {
        Objects.requireNonNull(token);
        if (connection != null && serverKey != null) session.disconnect(generation);
        connection = token;
        serverKey = server;
        dimensionId = null;
        if (server != null) generation = session.connect(server);
    }

    /** Null or ambiguous dimension retains conservative unknown-world policy. */
    public void dimension(Object token, String identifier) {
        if (token == null || connection != token || serverKey == null) return;
        dimensionId = identifier;
        session.world(generation, resolvedWorld());
    }

    private String resolvedWorld() {
        if (serverKey == null || dimensionId == null) return null;
        var profile = profiles.servers().get(serverKey);
        if (profile != null && !profile.worlds().keySet().stream()
                .allMatch(k -> k.startsWith("dimension:"))) return null;
        return "dimension:" + dimensionId;
    }

    /** Called only after an explicit successful save, on the client thread. */
    public void applySaved(VoiceProfiles replacement) {
        profiles = Objects.requireNonNull(replacement);
        session.applySaved(replacement, resolvedWorld());
    }

    public void disconnect(Object token) {
        if (token == null || connection != token) return;
        if (serverKey != null) session.disconnect(generation);
        connection = null;
        serverKey = null;
        dimensionId = null;
    }
}
