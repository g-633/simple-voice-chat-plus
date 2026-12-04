package io.github.g633.voicechatplus.core;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

import static java.nio.file.StandardOpenOption.*;

/** Versioned, bounded, deterministic UTF-8 storage. Single writer per config path. */
public final class ProfileStore {
    private static final String HEADER = "voicechatplus-profiles-v1";
    private static final int MAX_BYTES = 1024 * 1024;
    private static final int MAX_KEY = 1024;
    private final Path file;

    public ProfileStore(Path file) {
        this.file = Objects.requireNonNull(file).toAbsolutePath().normalize();
    }

    /** Missing file is a first-run state; corrupt or unreadable files are errors. */
    public VoiceProfiles load() throws IOException {
        try {
            return decode(readBounded());
        } catch (NoSuchFileException e) {
            return new VoiceProfiles(Map.of());
        }
    }

    private byte[] readBounded() throws IOException {
        try (var in = Files.newInputStream(file, LinkOption.NOFOLLOW_LINKS)) {
            byte[] data = in.readNBytes(MAX_BYTES + 1);
            if (data.length > MAX_BYTES) throw new IOException("Profiles exceed size limit");
            return data;
        }
    }

    /** Refuse to overwrite invalid existing data; publish only via atomic move. */
    public synchronized void save(VoiceProfiles profiles) throws IOException {
        byte[] data = encode(profiles);
        load(); // validate existing file, if any
        Files.createDirectories(file.getParent());
        Path temp = Files.createTempFile(file.getParent(), ".voicechatplus-", ".tmp");
        try {
            try (var out = FileChannel.open(temp, WRITE, TRUNCATE_EXISTING)) {
                ByteBuffer buffer = ByteBuffer.wrap(data);
                while (buffer.hasRemaining()) out.write(buffer);
                out.force(true);
            }
            Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    static byte[] encode(VoiceProfiles profiles) throws IOException {
        var b = new StringBuilder(HEADER).append('\n');
        for (var entry : new TreeMap<>(profiles.servers()).entrySet()) {
            String server = key(entry.getKey());
            b.append("S\t").append(server).append('\t').append(entry.getValue().policy()).append('\n');
            for (var world : new TreeMap<>(entry.getValue().worlds()).entrySet()) {
                b.append("W\t").append(server).append('\t').append(key(world.getKey()))
                    .append('\t').append(world.getValue()).append('\n');
                if (b.length() > MAX_BYTES) throw new IOException("Profiles exceed size limit");
            }
            if (b.length() > MAX_BYTES) throw new IOException("Profiles exceed size limit");
        }
        byte[] data = b.toString().getBytes(StandardCharsets.UTF_8);
        if (data.length > MAX_BYTES) throw new IOException("Profiles exceed size limit");
        return data;
    }

    private static String key(String value) throws IOException {
        VoiceProfiles.requireKey(value);
        if (value.length() > MAX_KEY || !StandardCharsets.UTF_8.newEncoder().canEncode(value)) {
            throw new IOException("Invalid profile key");
        }
        return Base64.getUrlEncoder().withoutPadding().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static String unkey(String value) throws IOException {
        String decoded = StandardCharsets.UTF_8.newDecoder()
            .decode(ByteBuffer.wrap(Base64.getUrlDecoder().decode(value))).toString();
        if (!key(decoded).equals(value)) throw new IOException("Noncanonical profile key");
        return decoded;
    }

    static VoiceProfiles decode(byte[] data) throws IOException {
        if (data.length > MAX_BYTES) throw new IOException("Profiles exceed size limit");
        String text = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(data)).toString();
        String[] lines = text.split("\n", -1);
        if (lines.length < 2 || !HEADER.equals(lines[0]) || !lines[lines.length - 1].isEmpty()) {
            throw new IOException("Invalid or unsupported profiles format");
        }
        Map<String, VoicePolicy> servers = new HashMap<>();
        Map<String, Map<String, VoicePolicy>> worlds = new HashMap<>();
        try {
            for (int i = 1; i < lines.length - 1; i++) {
                String[] fields = lines[i].split("\t", -1);
                if (fields.length == 3 && fields[0].equals("S")) {
                    String server = unkey(fields[1]);
                    if (servers.putIfAbsent(server, VoicePolicy.valueOf(fields[2])) != null)
                        throw new IOException("Duplicate server");
                    worlds.put(server, new HashMap<>());
                } else if (fields.length == 4 && fields[0].equals("W")) {
                    String server = unkey(fields[1]);
                    var entries = worlds.get(server);
                    if (entries == null) throw new IOException("World without server");
                    if (entries.putIfAbsent(unkey(fields[2]), VoicePolicy.valueOf(fields[3])) != null)
                        throw new IOException("Duplicate world");
                } else {
                    throw new IOException("Invalid profile record at line " + (i + 1));
                }
            }
            var result = new HashMap<String, VoiceProfiles.ServerProfile>();
            servers.forEach((server, policy) -> result.put(server,
                new VoiceProfiles.ServerProfile(policy, worlds.get(server))));
            return new VoiceProfiles(result);
        } catch (IllegalArgumentException e) {
            throw new IOException("Invalid profile data", e);
        }
    }
}
