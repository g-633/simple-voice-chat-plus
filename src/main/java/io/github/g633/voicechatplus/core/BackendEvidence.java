package io.github.g633.voicechatplus.core;

import java.util.Objects;

/**
 * Tracks TAB evidence for an exact client object tuple and epoch.
 * All access is confined to the client thread. No raw text retained.
 */
public final class BackendEvidence {
    private Object listener, level, player;
    private String header, footer;
    private long epoch;
    private boolean ready;

    public long epoch() { return epoch; }

    /** Invalidate even when a boundary retains the same client objects. */
    public void invalidate() {
        epoch = Math.incrementExact(epoch);
        listener = level = player = null;
        header = footer = null;
        ready = false;
    }

    /** Reconcile object identity without destroying fresh evidence on each tick. */
    public void context(Object connection, Object world, Object localPlayer) {
        if (connection == listener && world == level && localPlayer == player) return;
        invalidate();
        listener = connection;
        level = world;
        player = localPlayer;
    }

    public void tab(Object connection, Object world, Object localPlayer,
                    String headerDigest, String footerDigest) {
        context(connection, world, localPlayer);
        if (connection == null || world == null || localPlayer == null) return;
        header = Objects.requireNonNull(headerDigest);
        footer = Objects.requireNonNull(footerDigest);
        ready = true;
    }

    public boolean fresh(Object connection, Object world, Object localPlayer,
                         String headerDigest, String footerDigest) {
        return ready && connection == listener && world == level && localPlayer == player
                && header.equals(headerDigest) && footer.equals(footerDigest);
    }
}
