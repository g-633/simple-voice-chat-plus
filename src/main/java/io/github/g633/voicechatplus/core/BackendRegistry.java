package io.github.g633.voicechatplus.core;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Optional local registry. Absent file means disabled; malformed data is rejected. */
public final class BackendRegistry {
    private static final String HEADER = "voicechatplus-backends-v1";
    private static final int MAX_BYTES = 65536, MAX_RECORDS = 128;
    private BackendRegistry() {}

    public static Map<BackendContextClassifier.Signature, String> load(Path path) throws IOException {
        byte[] bytes;
        try (var in = Files.newInputStream(path, LinkOption.NOFOLLOW_LINKS)) {
            bytes = in.readNBytes(MAX_BYTES + 1);
        } catch (NoSuchFileException missing) { return Map.of(); }
        return decode(bytes);
    }

    static Map<BackendContextClassifier.Signature, String> decode(byte[] bytes) throws IOException {
        if (bytes.length > MAX_BYTES) throw new IOException("Backend registry too large");
        String[] lines = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString().split("\n", -1);
        if (lines.length < 2 || lines.length > MAX_RECORDS + 2 ||
                !HEADER.equals(lines[0]) || !lines[lines.length-1].isEmpty())
            throw new IOException("Invalid backend registry format");
        Map<BackendContextClassifier.Signature,String> result = new HashMap<>();
        try {
            for (int i=1;i<lines.length-1;i++) {
                String[] f = lines[i].split("\t",-1);
                if (f.length != 8 || !f[0].matches("[a-z0-9][a-z0-9_-]{0,63}") ||
                        !f[1].matches("[a-z0-9][a-z0-9.-]{0,252}:[0-9]{1,5}") ||
                        !f[6].matches("adventure|survival|creative|spectator") || !f[7].matches("[01]{4}"))
                    throw new IOException("Invalid backend record at line " + (i+1));
                int port = Integer.parseInt(f[1].substring(f[1].lastIndexOf(':')+1));
                if (port<1 || port>65535 || !f[1].endsWith(":"+port))
                    throw new IOException("Noncanonical endpoint");
                var sig = new BackendContextClassifier.Signature(f[1],f[2],f[3],f[4],f[5],f[6],
                        f[7].charAt(0)=='1',f[7].charAt(1)=='1',f[7].charAt(2)=='1',f[7].charAt(3)=='1');
                if (result.putIfAbsent(sig,"group:"+f[0]) != null)
                    throw new IOException("Duplicate backend signature");
            }
        } catch (IllegalArgumentException ex) { throw new IOException("Invalid backend registry",ex); }
        return Map.copyOf(result);
    }
}
