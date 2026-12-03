package io.github.g633.voicechatplus.core;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Objects;

public final class DistanceSettings {
    private static final String HEADER = "voicechatplus-distance-v1\n";
    private final Path file;

    public DistanceSettings(Path file) {
        this.file = Objects.requireNonNull(file).toAbsolutePath().normalize();
    }

    public static DistanceGain.Mode effective(DistanceGain.Mode requested, boolean physicsPresent) {
        Objects.requireNonNull(requested);
        return physicsPresent ? DistanceGain.Mode.NATIVE : requested;
    }

    public DistanceGain.Mode load() throws IOException {
        byte[] bytes;
        try (var in = Files.newInputStream(file, LinkOption.NOFOLLOW_LINKS)) {
            bytes = in.readNBytes(129);
        } catch (NoSuchFileException e) {
            return DistanceGain.Mode.NATIVE;
        }
        if (bytes.length > 128) throw new IOException("Distance settings too large");
        String data = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
        for (var mode : DistanceGain.Mode.values()) {
            if (data.equals(HEADER + mode.name() + "\n")) return mode;
        }
        throw new IOException("Invalid distance settings");
    }

    public synchronized void save(DistanceGain.Mode mode) throws IOException {
        Objects.requireNonNull(mode);
        load();
        Files.createDirectories(file.getParent());
        Path tmp = Files.createTempFile(file.getParent(), ".voicechatplus-distance-", ".tmp");
        try {
            try (var out = FileChannel.open(tmp, StandardOpenOption.WRITE)) {
                var bytes = StandardCharsets.UTF_8.encode(HEADER + mode.name() + "\n");
                while (bytes.hasRemaining()) out.write(bytes);
                out.force(true);
            }
            Files.move(tmp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(tmp);
        }
    }
}
