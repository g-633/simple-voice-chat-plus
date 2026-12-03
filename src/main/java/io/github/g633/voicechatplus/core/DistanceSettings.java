package io.github.g633.voicechatplus.core;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Objects;

public final class DistanceSettings {
    private static final String HEADER = "voicechatplus-distance-v1\n";
    private static final String HEADER_V2 = "voicechatplus-distance-v2\n";
    private final Path file;

    public DistanceSettings(Path file) {
        this.file = Objects.requireNonNull(file).toAbsolutePath().normalize();
    }

    public record Selection(DistanceGain.Mode mode, boolean experimentalPhysics) {
        public Selection { Objects.requireNonNull(mode); }
        public DistanceGain.Mode effective(boolean physicsPresent) {
            return physicsPresent && !experimentalPhysics ? DistanceGain.Mode.NATIVE : mode;
        }
    }

    public static DistanceGain.Mode effective(DistanceGain.Mode requested, boolean physicsPresent) {
        return new Selection(requested, false).effective(physicsPresent);
    }

    public DistanceGain.Mode load() throws IOException { return loadSelection().mode(); }

    public Selection loadSelection() throws IOException {
        byte[] bytes;
        try (var in = Files.newInputStream(file, LinkOption.NOFOLLOW_LINKS)) {
            bytes = in.readNBytes(129);
        } catch (NoSuchFileException e) {
            return new Selection(DistanceGain.Mode.NATIVE, false);
        }
        if (bytes.length > 128) throw new IOException("Distance settings too large");
        String data = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
        for (var mode : DistanceGain.Mode.values()) {
            if (data.equals(HEADER + mode.name() + "\n")) return new Selection(mode, false);
            for (boolean optIn : new boolean[]{false, true}) {
                if (data.equals(HEADER_V2 + mode.name() + "\n" + optIn + "\n"))
                    return new Selection(mode, optIn);
            }
        }
        throw new IOException("Invalid distance settings");
    }

    public synchronized void save(DistanceGain.Mode mode) throws IOException {
        save(new Selection(mode, loadSelection().experimentalPhysics()));
    }

    public synchronized void save(Selection selection) throws IOException {
        Objects.requireNonNull(selection);
        loadSelection();
        Files.createDirectories(file.getParent());
        Path tmp = Files.createTempFile(file.getParent(), ".voicechatplus-distance-", ".tmp");
        try {
            try (var out = FileChannel.open(tmp, StandardOpenOption.WRITE)) {
                var bytes = StandardCharsets.UTF_8.encode(HEADER_V2 + selection.mode().name() + "\n" + selection.experimentalPhysics() + "\n");
                while (bytes.hasRemaining()) out.write(bytes);
                out.force(true);
            }
            Files.move(tmp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(tmp);
        }
    }
}
