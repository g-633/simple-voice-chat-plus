package io.github.g633.voicechatplus.core;

import java.util.Map;
import java.util.Objects;
import static io.github.g633.voicechatplus.core.BackendContextClassifier.*;

/**
 * Fresh server-provided level ID evidence. Client-thread confined.
 * Call receive only for an independently validated current-session callback.
 * Context identities use reference equality, not equals. Never infer a mapping.
 */
public final class WorldIdContext {
    private final Map<WorldIdRegistry.Key,String> known;
    private Object connection, level, player;
    private String endpoint;
    private Integer id;
    private long previousTick;
    private boolean sampled, contradicted;
    private Result result = new Result(Phase.UNKNOWN,null,0);

    public WorldIdContext(Map<WorldIdRegistry.Key,String> known) {
        this.known = Map.copyOf(known);
        this.known.values().forEach(VoiceProfiles::requireKey);
    }

    public void invalidate() {
        connection = level = player = null;
        endpoint = null;
        id = null;
        contradicted = false;
        resetSamples();
    }

    private void resetSamples() {
        sampled = false;
        result = new Result(Phase.UNKNOWN,null,0);
    }

    /** Reconcile before sampling; a changed tuple discards all previous IDs. */
    public boolean context(Object connection, Object level, Object player, String endpoint) {
        if (this.connection == connection && this.level == level && this.player == player
                && Objects.equals(this.endpoint,endpoint)) return false;
        invalidate();
        this.connection = connection;
        this.level = level;
        this.player = player;
        this.endpoint = endpoint;
        return true;
    }

    private boolean valid() {
        return connection != null && level != null && player != null && endpoint != null;
    }

    /** True means a new observation/context must immediately revoke the old policy. */
    public boolean receive(Object connection, Object level, Object player, String endpoint, int id) {
        boolean changed = context(connection,level,player,endpoint);
        if (!valid()) return changed;
        if (this.id != null && this.id == id) return changed;
        this.id = id;
        contradicted = false;
        resetSamples();
        return true;
    }

    /** Lookup for corroboration only, before stabilization. */
    public String mappedGroup() {
        if (!valid() || id == null) return null;
        try { return known.get(new WorldIdRegistry.Key(endpoint,id)); }
        catch (IllegalArgumentException ignored) { return null; }
    }

    public Result result() { return result; }
    public void suspend() { resetSamples(); }
    public boolean contradicted() { return contradicted; }

    /** Positive disagreement persists until a different ID or context boundary. */
    public void contradict() {
        if (hasEvidence()) contradicted = true;
        resetSamples();
    }

    /** Unknown ID is positive conflicting evidence, not absence of a provider. */
    public boolean hasEvidence() { return id != null; }

    public Result observe(Object connection, Object level, Object player, String endpoint,
                          long tick, boolean contradictory) {
        context(connection,level,player,endpoint);
        if (contradictory) contradict();
        String group = contradictory || contradicted ? null : mappedGroup();
        if (group == null) {
            resetSamples();
            return result;
        }
        boolean continuous = sampled && previousTick != Long.MAX_VALUE && tick == previousTick+1;
        int count = continuous ? Math.min(STABLE_TICKS,result.stableTicks()+1) : 1;
        previousTick = tick;
        sampled = true;
        return result = count == STABLE_TICKS
                ? new Result(Phase.CANDIDATE,group,count)
                : new Result(Phase.STABILIZING,null,count);
    }

    /** Do not expose a prior result to a newly active listener or world. */
    public String currentGroup(Object connection,Object level,Object player,String endpoint) {
        if (this.connection != connection || this.level != level || this.player != player
                || !Objects.equals(this.endpoint,endpoint) || !valid()) return null;
        return result.group();
    }
}
