package io.github.g633.voicechatplus.integration;

import io.github.g633.voicechatplus.RuntimeState;
import io.github.g633.voicechatplus.core.ProfileSession;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/** SVC-owned sources only. Flushes are submitted to their existing executors. */
public final class PlaybackGate {
    public interface Source {
        void voicechatplus$requestFlush(long epoch);
    }

    private static final Set<Source> SOURCES =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static long observedEpoch;

    private PlaybackGate() {}

    public static ProfileSession.State state() { return RuntimeState.instance().session().state(); }

    public static void register() {
        observedEpoch = state().playbackEpoch();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            long epoch = state().playbackEpoch();
            if (epoch == observedEpoch) return;
            observedEpoch = epoch;
            ArrayList<Source> sources;
            synchronized (SOURCES) { sources = new ArrayList<>(SOURCES); }
            for (var source : sources) source.voicechatplus$requestFlush(epoch);
        });
    }

    public static void track(Source source) {
        synchronized (SOURCES) { SOURCES.add(source); }
    }

    public static void untrack(Source source) {
        synchronized (SOURCES) { SOURCES.remove(source); }
    }
}
