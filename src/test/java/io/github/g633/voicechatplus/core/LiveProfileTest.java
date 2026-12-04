package io.github.g633.voicechatplus.core;

import java.util.Map;
import static io.github.g633.voicechatplus.core.VoicePolicy.*;

public final class LiveProfileTest {
    private static int checks;
    private static void check(boolean value) {
        if (!value) throw new AssertionError("Live profile check " + (checks + 1));
        checks++;
    }

    public static void main(String[] args) {
        var empty = new VoiceProfiles(Map.of());
        var s = new ProfileSession(empty);
        var t = new ContextTracker(empty, s);
        Object connection = new Object();
        String server = "example.invalid:25565", world = "dimension:minecraft:overworld";
        check(s.state().passOutgoing());
        check(s.state().passIncoming());
        t.join(connection, server);
        t.dimension(connection, "minecraft:overworld");
        check(world.equals(s.state().worldKey()));
        var muted = ProfileEditor.update(empty, server, world, MIC_MUTED);
        t.applySaved(muted);
        check(!s.state().passOutgoing());
        check(s.state().passIncoming());
        t.applySaved(ProfileEditor.update(muted, server, world, DISABLED));
        check(!s.state().passOutgoing());
        check(!s.state().passIncoming());
        t.dimension(connection, "minecraft:the_nether");
        check(s.state().passOutgoing());
        check(!s.state().allowTransmit(true, false));
        check(!s.state().allowReceive(true));
        t.dimension(connection, null);
        check(!s.state().passOutgoing());
        t.applySaved(muted);
        check(!s.state().passOutgoing());
        check(s.state().passIncoming());
        t.applySaved(empty);
        check(s.state().passOutgoing());
        check(s.state().passIncoming());
        check(!s.state().gateEnabled());
        t.dimension(connection, "minecraft:overworld");
        t.applySaved(muted);
        check(!s.state().passOutgoing());
        t.disconnect(connection);
        check(!s.state().passOutgoing());
        t.applySaved(empty);
        check(s.state().passOutgoing());
        var failed = new ProfileSession(empty, true);
        var tf = new ContextTracker(empty, failed);
        tf.join(connection, server);
        tf.dimension(connection, "minecraft:overworld");
        check(failed.state().configError());
        check(!failed.state().passOutgoing());
        check(!failed.state().passIncoming());
        tf.applySaved(muted);
        check(!failed.state().configError());
        check(!failed.state().passOutgoing());
        check(failed.state().passIncoming());
        tf.applySaved(empty);
        check(failed.state().passOutgoing());
        var mixed = ProfileEditor.update(muted, server, "opaque:backend", DISABLED);
        tf.applySaved(mixed);
        check(failed.state().worldKey() == null);
        check(!failed.state().passIncoming());
        tf.applySaved(muted);
        check(world.equals(failed.state().worldKey()));
        check(failed.state().passIncoming());
        System.out.println("LIVE_PROFILE_TESTS=PASS checks=" + checks);
    }
}
