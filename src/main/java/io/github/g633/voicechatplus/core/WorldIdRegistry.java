package io.github.g633.voicechatplus.core;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Local, explicitly configured server-level IDs. Not a source of authorization. */
public final class WorldIdRegistry {
    private static final String HEADER = "voicechatplus-world-ids-v1";
    private static final int MAX_BYTES = 16384, MAX_RECORDS = 128;
    private static final String NAME = "[a-z0-9][a-z0-9_-]{0,63}";
    private WorldIdRegistry() {}

    public record Key(String endpoint, int id) {
        public Key {
            if (endpoint == null || !endpoint.matches("[a-z0-9][a-z0-9.-]{0,252}:[0-9]{1,5}"))
                throw new IllegalArgumentException("Invalid endpoint");
            int port = Integer.parseInt(endpoint.substring(endpoint.lastIndexOf(':')+1));
            if (port < 1 || port > 65535 || !endpoint.endsWith(":"+port))
                throw new IllegalArgumentException("Noncanonical endpoint");
        }
    }

    public static Map<Key,String> load(Path path) throws IOException {
        byte[] bytes;
        try (var in = Files.newInputStream(path, LinkOption.NOFOLLOW_LINKS)) {
            bytes = in.readNBytes(MAX_BYTES+1);
        } catch (NoSuchFileException missing) { return Map.of(); }
        return decode(bytes);
    }

    static Map<Key,String> decode(byte[] bytes) throws IOException {
        if (bytes.length > MAX_BYTES) throw new IOException("World ID registry too large");
        String[] lines = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes))
                .toString().split("\n",-1);
        if (lines.length < 2 || lines.length > MAX_RECORDS+2 ||
                !HEADER.equals(lines[0]) || !lines[lines.length-1].isEmpty())
            throw new IOException("Invalid World ID registry format");
        Map<Key,String> result = new HashMap<>();
        Set<List<String>> destinations = new HashSet<>();
        try {
            for (int i=1;i<lines.length-1;i++) {
                String[] f = lines[i].split("\t",-1);
                if (f.length!=3 || !f[2].matches(NAME+"(?:/"+NAME+")?") ||
                        !f[1].matches("0|-?[1-9][0-9]{0,9}"))
                    throw new IOException("Invalid World ID record at line "+(i+1));
                int id = Integer.parseInt(f[1]);
                var key = new Key(f[0],id);
                String group = "group:"+f[2];
                if (result.putIfAbsent(key,group)!=null ||
                        !destinations.add(List.of(key.endpoint(),group)))
                    throw new IOException("Duplicate World ID mapping");
            }
        } catch (IllegalArgumentException ex) { throw new IOException("Invalid World ID registry",ex); }
        return Map.copyOf(result);
    }
}
