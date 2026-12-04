package io.github.g633.voicechatplus.core;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import static io.github.g633.voicechatplus.core.VoicePolicy.*;

public final class ProfileStoreTest {
    private static int checks;
    private static void check(boolean value) {
        if (!value) throw new AssertionError("Store check " + (checks + 1));
        checks++;
    }
    private interface Operation { void run() throws IOException; }
    private static void rejects(Operation op) throws IOException {
        try { op.run(); throw new AssertionError("Accepted invalid file"); }
        catch (IOException expected) { checks++; }
    }
    public static void main(String[] args) throws IOException {
        Path dir = Files.createTempDirectory("voicechatplus-test-");
        Path file = dir.resolve("profiles");
        Path link = dir.resolve("link");
        try {
            var store = new ProfileStore(file);
            var empty = new VoiceProfiles(Map.of());
            check(store.load().equals(empty));
            var p = new VoiceProfiles(Map.of(
                "example.org:25565", new VoiceProfiles.ServerProfile(MIC_MUTED,
                    Map.of("город", NORMAL, "resource", DISABLED)),
                "[::1]:25565", new VoiceProfiles.ServerProfile(NORMAL, Map.of())));
            store.save(p);
            check(store.load().equals(p));
            byte[] first = Files.readAllBytes(file);
            store.save(p);
            check(Arrays.equals(first, Files.readAllBytes(file)));
            store.save(empty);
            check(store.load().equals(empty));
            String valid = new String(first, StandardCharsets.UTF_8);
            String header = "voicechatplus-profiles-v1\n";
            for (String invalid : List.of(
                    "", "voicechatplus-profiles-v2\n",
                    header + "S\tYQ\tBOGUS\n",
                    header + "S\tYQ\tNORMAL\nS\tYQ\tDISABLED\n",
                    header + "W\tYQ\tYg\tNORMAL\n",
                    header + "S\tYQ\tNORMAL\nW\tYQ\tYg\tNORMAL\nW\tYQ\tYg\tNORMAL\n",
                    header + "S\t***\tNORMAL\n",
                    header + "S\tYQ==\tNORMAL\n",
                    valid.stripTrailing())) {
                Files.writeString(file, invalid);
                rejects(store::load);
                rejects(() -> store.save(p));
                check(Files.readString(file).equals(invalid));
            }
            Files.write(file, new byte[1024 * 1024 + 1]);
            rejects(store::load);
            rejects(() -> store.save(p));
            check(Files.size(file) == 1024 * 1024 + 1);
            Files.write(file, new byte[]{(byte) 0xff});
            rejects(store::load);
            rejects(() -> store.save(p));
            check(Arrays.equals(Files.readAllBytes(file), new byte[]{(byte) 0xff}));
            Files.write(file, first);
            Files.createSymbolicLink(link, file.getFileName());
            var linked = new ProfileStore(link);
            rejects(linked::load);
            rejects(() -> linked.save(empty));
            check(Files.isSymbolicLink(link));
            check(store.load().equals(p));
            rejects(() -> store.save(new VoiceProfiles(Map.of("a".repeat(1025),
                new VoiceProfiles.ServerProfile(NORMAL, Map.of())))));
            check(store.load().equals(p));
            try (var entries = Files.list(dir)) {
                check(entries.count() == 2);
            }
            System.out.println("PROFILE_STORE_TESTS=PASS checks=" + checks);
        } finally {
            Files.deleteIfExists(link);
            Files.deleteIfExists(file);
            Files.deleteIfExists(dir);
        }
    }
}
