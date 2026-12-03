package io.github.g633.voicechatplus.core;

import java.util.Map;
import static io.github.g633.voicechatplus.core.VoicePolicy.*;

public final class ProfileEditorTest {
    private static int checks;
    private static void check(boolean value) {
        if (!value) throw new AssertionError("Profile edit check " + (checks + 1));
        checks++;
    }

    public static void main(String[] args) {
        var empty = new VoiceProfiles(Map.of());
        String a = "a.example:25565", b = "b.example:25565", w = "dimension:minecraft:overworld";
        check(ProfileEditor.get(empty, a, null) == INHERIT);
        check(ProfileEditor.get(empty, a, w) == INHERIT);
        var p = ProfileEditor.update(empty, a, null, MIC_MUTED);
        check(empty.servers().isEmpty());
        check(ProfileEditor.get(p, a, null) == MIC_MUTED);
        check(p.resolve(a, w) == MIC_MUTED);
        var q = ProfileEditor.update(p, a, w, NORMAL);
        check(q.resolve(a, w) == NORMAL);
        check(q.resolve(a, "another") == MIC_MUTED);
        check(ProfileEditor.get(p, a, w) == INHERIT);
        q = ProfileEditor.update(q, a, "opaque:backend", DISABLED);
        q = ProfileEditor.update(q, b, null, DISABLED);
        var r = ProfileEditor.update(q, a, w, INHERIT);
        check(ProfileEditor.get(r, a, w) == INHERIT);
        check(r.resolve(a, w) == MIC_MUTED);
        check(r.resolve(a, "opaque:backend") == DISABLED);
        check(r.resolve(b, null) == DISABLED);
        r = ProfileEditor.update(r, a, null, INHERIT);
        check(r.servers().containsKey(a));
        check(r.resolve(a, "opaque:backend") == DISABLED);
        r = ProfileEditor.update(r, a, "opaque:backend", INHERIT);
        check(!r.servers().containsKey(a));
        check(r.servers().size() == 1);
        r = ProfileEditor.update(r, b, null, INHERIT);
        check(r.equals(empty));
        check(ProfileEditor.update(empty, a, w, INHERIT).equals(empty));
        System.out.println("PROFILE_EDITOR_TESTS=PASS checks=" + checks);
    }
}
