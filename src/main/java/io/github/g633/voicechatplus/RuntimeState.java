package io.github.g633.voicechatplus;

import io.github.g633.voicechatplus.core.*;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.util.Map;

/** One startup snapshot, shared across the Fabric and SVC entrypoints. */
public final class RuntimeState {
    private static final System.Logger LOG = System.getLogger("voicechatplus");
    private static final class Holder {
        private static final RuntimeState INSTANCE = load();
    }
    public static RuntimeState instance() { return Holder.INSTANCE; }

    private final ProfileSession session;
    private final ContextTracker tracker;
    private final boolean profileGateEnabled;
    private final boolean configError;

    private RuntimeState(VoiceProfiles profiles, boolean error) {
        session = new ProfileSession(profiles);
        tracker = new ContextTracker(profiles, session);
        configError = error;
        profileGateEnabled = error || !profiles.servers().isEmpty();
    }

    private static RuntimeState load() {
        var path = FabricLoader.getInstance().getConfigDir()
                .resolve("voicechatplus").resolve("profiles");
        try {
            return new RuntimeState(new ProfileStore(path).load(), false);
        } catch (IOException | RuntimeException e) {
            LOG.log(System.Logger.Level.ERROR,
                    "Voice Chat Plus profile configuration could not be loaded; experimental gate remains restricted", e);
            return new RuntimeState(new VoiceProfiles(Map.of()), true);
        }
    }

    public ProfileSession session() { return session; }
    public ContextTracker tracker() { return tracker; }
    public boolean profileGateEnabled() { return profileGateEnabled; }
    public boolean configError() { return configError; }
}
