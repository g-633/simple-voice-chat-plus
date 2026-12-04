package io.github.g633.voicechatplus.core;

import java.util.HashMap;
import java.util.Map;
import static io.github.g633.voicechatplus.core.VoicePolicy.*;

public final class ProfileTest {
    private static int checks;
    private static void check(boolean value) {
        checks++;
        if (!value) throw new AssertionError("Profile check " + checks);
    }
    public static void main(String[] args) {
        var worlds = new HashMap<>(Map.of("hub", MIC_MUTED, "city", NORMAL, "resource", DISABLED));
        var profile = new VoiceProfiles.ServerProfile(MIC_MUTED, worlds);
        worlds.clear();
        var profiles = new VoiceProfiles(Map.of("example.org:25565", profile));
        check(profiles.resolve("example.org:25565", "hub") == MIC_MUTED);
        check(profiles.resolve("example.org:25565", "city") == NORMAL);
        check(profiles.resolve("example.org:25565", "resource") == DISABLED);
        check(profiles.resolve("example.org:25565", "other") == MIC_MUTED);
        check(profiles.resolve("example.org:25565", null) == DISABLED);
        check(profiles.resolve("other.example:25565", null) == NORMAL);
        var s = new ProfileSession(profiles);
        check(!s.state().connected());
        check(!s.state().allowTransmit(false, false));
        check(!s.state().allowReceive(false));
        long first = s.connect("example.org:25565");
        check(s.state().policy() == DISABLED);
        check(s.world(first, "city"));
        check(s.state().allowTransmit(false, false));
        check(!s.state().allowTransmit(true, false));
        check(!s.state().allowTransmit(false, true));
        check(s.world(first, "hub"));
        check(!s.state().allowTransmit(false, false));
        check(s.state().allowReceive(false));
        check(s.world(first, null));
        check(s.state().policy() == DISABLED);
        check(!s.state().allowReceive(false));
        s.replaceProfiles(new VoiceProfiles(Map.of()));
        check(s.state().policy() == DISABLED);
        check(s.world(first, "city"));
        check(s.state().policy() == NORMAL);
        check(s.disconnect(first));
        check(!s.state().allowTransmit(false, false));
        check(!s.world(first, "city"));
        long second = s.connect("other.example:25565");
        check(second > first);
        check(!s.disconnect(first));
        check(!s.world(first, "hub"));
        check(s.state().connected());
        check(s.state().allowTransmit(false, false));
        check(s.disconnect(second));
        try {
            profiles.resolve(" ", null);
            throw new AssertionError("Accepted blank server key");
        } catch (IllegalArgumentException expected) { checks++; }
        System.out.println("PROFILE_TESTS=PASS checks=" + checks);
    }
}
