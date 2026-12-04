package io.github.g633.voicechatplus.core;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.Objects;

/**
 * Client-observed context groups, not authenticated backend identities.
 * A caller supplies exact, independently reviewed signatures for one
 * canonical endpoint and calls observe once per client tick.
 * No game or audio dependencies. Client-thread confined.
 */
public final class BackendContextClassifier {
    public static final int STABLE_TICKS = 40;

    public enum Phase { UNKNOWN, STABILIZING, CANDIDATE }
    public record Signature(String endpoint, String dimensionHash, String brandHash,
                            String headerHash, String footerHash, String gameMode,
                            boolean invulnerable, boolean mayFly,
                            boolean instantBuild, boolean mayBuild) {
        public Signature {
            VoiceProfiles.requireKey(endpoint);
            VoiceProfiles.requireKey(gameMode);
            for (String hash : new String[]{dimensionHash, brandHash, headerHash, footerHash}) {
                if (hash == null || !hash.matches("[0-9a-f]{64}"))
                    throw new IllegalArgumentException("Invalid evidence digest");
            }
        }
    }

    /** Fresh means tied to the current connection/player/level and epoch. */
    public record Observation(long epoch, long tick, Signature signature,
                              boolean freshTab, boolean contradictory) {}

    /** Only a stabilized candidate has a usable group key. */
    public record Result(Phase phase, String group, int stableTicks) {}

    private final Map<Signature, String> known;
    private Observation previous;
    private Result result = new Result(Phase.UNKNOWN, null, 0);

    public BackendContextClassifier(Map<Signature, String> known) {
        this.known = Map.copyOf(known);
        this.known.values().forEach(VoiceProfiles::requireKey);
    }

    public Result result() { return result; }

    /** Call on any packet/identity/lifecycle boundary before reclassification. */
    public Result invalidate() {
        previous = null;
        return result = new Result(Phase.UNKNOWN, null, 0);
    }

    public Result observe(Observation sample) {
        if (sample == null || sample.signature() == null ||
                !sample.freshTab() || sample.contradictory()) return invalidate();
        String group = known.get(sample.signature());
        if (group == null) return invalidate();
        boolean continuous = previous != null
                && sample.epoch() == previous.epoch()
                && sample.tick() > previous.tick()
                && sample.tick() - previous.tick() == 1
                && sample.signature().equals(previous.signature());
        int count = continuous ? Math.min(STABLE_TICKS, result.stableTicks() + 1) : 1;
        previous = sample;
        return result = count == STABLE_TICKS
                ? new Result(Phase.CANDIDATE, group, count)
                : new Result(Phase.STABILIZING, null, count);
    }

    /** Same normalization as the observed TAB research; digit runs are lossy. */
    public static String tabDigest(String value) {
        return digest(value == null ? "" : value.replaceAll("\\d+", "#").strip());
    }

    public static String digest(String value) {
        Objects.requireNonNull(value);
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }
}
