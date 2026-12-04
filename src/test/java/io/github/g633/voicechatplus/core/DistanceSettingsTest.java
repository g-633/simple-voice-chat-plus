package io.github.g633.voicechatplus.core;

import java.io.IOException;
import java.nio.file.*;
import static io.github.g633.voicechatplus.core.DistanceGain.Mode.*;

public final class DistanceSettingsTest {
    private static int checks;
    private static void check(boolean value) {
        if (!value) throw new AssertionError("Distance settings check " + (checks+1));
        checks++;
    }
    public static void main(String[] args) throws IOException {
        Path dir = Files.createTempDirectory("voiceplus-distance-test");
        Path file = dir.resolve("distance");
        try {
            var store = new DistanceSettings(file);
            check(store.load() == NATIVE);
            for (var mode : DistanceGain.Mode.values()) {
                store.save(mode);
                check(store.load() == mode);
                check(DistanceSettings.effective(mode, true) == NATIVE);
                check(DistanceSettings.effective(mode, false) == mode);
            }
            Files.writeString(file, "voicechatplus-distance-v1\nCOMFORT\n");
            check(store.loadSelection().equals(new DistanceSettings.Selection(COMFORT, false)));
            for (var mode : DistanceGain.Mode.values()) {
                for (boolean optIn : new boolean[]{false,true}) {
                    var selection = new DistanceSettings.Selection(mode,optIn);
                    store.save(selection);
                    check(store.loadSelection().equals(selection));
                    check(store.load()==mode);
                    check(selection.effective(false)==mode);
                    check(selection.effective(true)==(optIn?mode:NATIVE));
                }
            }
            store.save(new DistanceSettings.Selection(COMFORT,true));
            store.save(LOCAL);
            check(store.loadSelection().equals(new DistanceSettings.Selection(LOCAL,true)));
            for (String invalid : new String[]{"", "bad", "voicechatplus-distance-v2\nNATIVE\n", "voicechatplus-distance-v2\nNATIVE\nTRUE\n", "x".repeat(129)}) {
                Files.writeString(file, invalid);
                try { store.load(); throw new AssertionError("Invalid input accepted"); }
                catch (IOException expected) { checks++; }
                try { store.save(NATIVE); throw new AssertionError("Invalid input overwritten"); }
                catch (IOException expected) { checks++; }
                check(Files.readString(file).equals(invalid));
            }
            System.out.println("DISTANCE_SETTINGS_TESTS=PASS checks="+checks);
        } finally {
            Files.deleteIfExists(file);
            Files.deleteIfExists(dir);
        }
    }
}
