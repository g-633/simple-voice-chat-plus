package io.github.g633.voicechatplus.core;

import java.util.Map;
import static io.github.g633.voicechatplus.core.VoicePolicy.*;

public final class PlaybackEpochTest {
    private static int checks;
    private static void check(boolean value) {
        if (!value) throw new AssertionError("Playback epoch check " + (checks + 1));
        checks++;
    }
    public static void main(String[] args) {
        var empty = new VoiceProfiles(Map.of());
        var session = new ProfileSession(empty);
        var tracker = new ContextTracker(empty, session);
        var token = new Object();
        String server = "example.invalid:25565";
        tracker.join(token, server);
        tracker.dimension(token, "minecraft:overworld");
        long original = session.state().playbackEpoch();
        check(session.state().acceptsPlayback(original));
        tracker.applySaved(ProfileEditor.update(empty, server, null, MIC_MUTED));
        check(session.state().acceptsPlayback(original));
        check(!session.state().passOutgoing());
        var disabled = ProfileEditor.update(empty, server, null, DISABLED);
        tracker.applySaved(disabled);
        long blocked = session.state().playbackEpoch();
        check(blocked > original);
        check(!session.state().acceptsPlayback(original));
        check(!session.state().acceptsPlayback(blocked));
        tracker.applySaved(disabled);
        check(session.state().playbackEpoch() == blocked);
        tracker.applySaved(empty);
        long resumed = session.state().playbackEpoch();
        check(resumed > blocked);
        check(!session.state().acceptsPlayback(original));
        check(!session.state().acceptsPlayback(blocked));
        check(session.state().acceptsPlayback(resumed));
        tracker.applySaved(disabled);
        tracker.applySaved(empty);
        check(!session.state().acceptsPlayback(resumed));
        check(session.state().acceptsPlayback(session.state().playbackEpoch()));
        System.out.println("PLAYBACK_EPOCH_TESTS=PASS checks=" + checks);
    }
}
