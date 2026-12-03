package io.github.g633.voicechatplus.integration;

import io.github.g633.voicechatplus.core.DistanceGain;
import io.github.g633.voicechatplus.core.DistanceSettings;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;

/** Client-thread settings owner, publishes the effective mode to both audio paths. */
public final class DistanceRuntime {
    private static final DistanceSettings STORE = new DistanceSettings(
            FabricLoader.getInstance().getConfigDir().resolve("voicechatplus").resolve("distance"));
    private static final boolean PHYSICS = FabricLoader.getInstance().isModLoaded("sound_physics_remastered");
    private static DistanceGain.Mode requested = DistanceGain.Mode.NATIVE;
    private static boolean error;
    private static boolean experimentalPhysics;

    private DistanceRuntime() {}

    public static void initialize() {
        try {
            var selection = STORE.loadSelection();
            requested = selection.mode();
            experimentalPhysics = selection.experimentalPhysics();
            error = false;
        } catch (IOException | RuntimeException e) {
            error = true;
            experimentalPhysics = false;
            requested = DistanceGain.Mode.NATIVE;
            System.getLogger("voicechatplus").log(System.Logger.Level.WARNING, "Invalid distance settings; using Native", e);
        }
        publish();
    }

    public static void save(DistanceGain.Mode mode) throws IOException {
        save(mode, experimentalPhysics);
    }

    public static void save(DistanceGain.Mode mode, boolean optIn) throws IOException {
        STORE.save(new DistanceSettings.Selection(mode, optIn));
        experimentalPhysics = optIn;
        requested = mode;
        error = false;
        publish();
    }

    private static void publish() {
        SoftwareDistanceAdapter.setMode(new DistanceSettings.Selection(requested, experimentalPhysics).effective(PHYSICS));
    }

    public static DistanceGain.Mode requested() { return requested; }
    public static boolean physicsPresent() { return PHYSICS; }
    public static boolean experimentalPhysics() { return experimentalPhysics; }
    public static boolean error() { return error; }
}
