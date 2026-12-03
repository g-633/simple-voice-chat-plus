package io.github.g633.voicechatplus.core;

import java.util.Map;
import static io.github.g633.voicechatplus.core.VoicePolicy.*;

public final class ContextTrackerTest {
    private static int checks;
    private static void check(boolean value) {
        if (!value) throw new AssertionError("Context check " + (checks + 1));
        checks++;
    }

    public static void main(String[] args) {
        var p = new VoiceProfiles(Map.of(
            "example.org:25565", new VoiceProfiles.ServerProfile(NORMAL, Map.of(
                "dimension:minecraft:overworld", MIC_MUTED,
                "dimension:minecraft:the_nether", NORMAL)),
            "proxy.example:25565", new VoiceProfiles.ServerProfile(NORMAL, Map.of(
                "hub", DISABLED, "dimension:minecraft:overworld", NORMAL))));
        var s = new ProfileSession(p);
        var tracker = new ContextTracker(p, s);
        Object first = new Object(), second = new Object();
        tracker.dimension(first, "minecraft:overworld");
        check(!s.state().connected());
        tracker.join(first, "example.org:25565");
        check(s.state().policy() == MIC_MUTED);
        tracker.dimension(first, "minecraft:the_nether");
        check(s.state().policy() == NORMAL);
        tracker.dimension(first, "minecraft:overworld");
        check(s.state().policy() == MIC_MUTED);
        tracker.dimension(first, null);
        check(s.state().policy() == MIC_MUTED);
        tracker.join(second, "proxy.example:25565");
        check(s.state().policy() == DISABLED);
        tracker.dimension(second, "minecraft:overworld");
        check(s.state().policy() == DISABLED);
        check(s.state().worldKey() == null);
        tracker.disconnect(first);
        check(s.state().connected());
        tracker.disconnect(second);
        check(!s.state().connected());
        tracker.dimension(second, "minecraft:overworld");
        check(!s.state().connected());
        tracker.join(first, null);
        check(!s.state().connected());
        tracker.disconnect(first);
        tracker.join(second, "unconfigured.example:25565");
        check(s.state().policy() == NORMAL);
        tracker.disconnect(second);
        check(!s.state().connected());
        System.out.println("CONTEXT_TESTS=PASS checks=" + checks);
    }
}
