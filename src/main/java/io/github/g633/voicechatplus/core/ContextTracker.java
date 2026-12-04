package io.github.g633.voicechatplus.core;

import java.util.Objects;

/**
 * Binds context updates to a particular play connection (identity, not equals).
 * A dimension identifier is never interpreted as an arbitrary backend world name.
 */
public final class ContextTracker {
    private final ProfileSession session;
    private VoiceProfiles profiles;
    private String dimensionId, groupKey;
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
        dimensionId = groupKey = null;
        if (server != null) generation = session.connect(server);
    }

    /** Null or ambiguous dimension retains conservative unknown-world policy. */
    public void dimension(Object token, String identifier) {
        if (token == null || connection != token || serverKey == null) return;
        dimensionId = identifier;
        groupKey = null;
        session.context(generation, dimensionId, groupKey, false);
    }

    /** The provider supplies only stabilized group keys or null. */
    public void context(Object token, String dimension, String group) {
        if (token == null || connection != token || serverKey == null) return;
        if (Objects.equals(dimensionId, dimension) && Objects.equals(groupKey, group)) return;
        boolean lostGroup = groupKey != null && !Objects.equals(groupKey, group);
        dimensionId = dimension;
        groupKey = group;
        session.context(generation, dimensionId, groupKey, lostGroup);
    }

    /** Only active play-connection boundaries can invalidate its policy. */
    public void boundary(Object token) {
        if (token == null || connection != token || serverKey == null) return;
        dimensionId = groupKey = null;
        session.context(generation, null, null, true);
    }

    /** Client thread only: the play listener can already have disappeared. */
    public void boundaryCurrent() {
        boundary(connection);
    }

    public boolean hasGroupRules() {
        return serverKey != null && profiles.hasGroupRules(serverKey);
    }

    /** Called only after an explicit successful save, on the client thread. */
    public void applySaved(VoiceProfiles replacement) {
        profiles = Objects.requireNonNull(replacement);
        session.applySavedContext(replacement, dimensionId, groupKey);
    }

    public void disconnect(Object token) {
        if (token == null || connection != token) return;
        if (serverKey != null) session.disconnect(generation);
        connection = null;
        serverKey = null;
        dimensionId = groupKey = null;
    }
}
