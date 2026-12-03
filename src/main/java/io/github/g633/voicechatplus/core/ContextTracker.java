package io.github.g633.voicechatplus.core;

import java.util.Objects;

/**
 * Binds context updates to a particular play connection (identity, not equals).
 * A dimension identifier is never interpreted as an arbitrary backend world name.
 */
public final class ContextTracker {
    private final ProfileSession session;
    private final VoiceProfiles profiles;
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
        if (server != null) generation = session.connect(server);
    }

    /** Null or ambiguous dimension retains conservative unknown-world policy. */
    public void dimension(Object token, String identifier) {
        if (token == null || connection != token || serverKey == null) return;
        var profile = profiles.servers().get(serverKey);
        String key = null;
        if (identifier != null && profile != null &&
            profile.worlds().keySet().stream().allMatch(k -> k.startsWith("dimension:"))) {
            key = "dimension:" + identifier;
        }
        session.world(generation, key);
    }

    public void disconnect(Object token) {
        if (token == null || connection != token) return;
        if (serverKey != null) session.disconnect(generation);
        connection = null;
        serverKey = null;
    }
}
