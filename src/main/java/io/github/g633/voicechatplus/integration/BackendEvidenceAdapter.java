package io.github.g633.voicechatplus.integration;

import io.github.g633.voicechatplus.core.BackendContextClassifier;
import io.github.g633.voicechatplus.core.BackendEvidence;
import io.github.g633.voicechatplus.core.BackendRegistry;
import io.github.g633.voicechatplus.RuntimeState;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.g633.voicechatplus.mixin.TabEvidenceAccess;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;

/**
 * Passive context sampling. Client-thread confined, no network sends,
 * no raw TAB persistence. Classification feeds the existing profile session.
 */
public final class BackendEvidenceAdapter {
    private static final BackendEvidence EVIDENCE = new BackendEvidence();
    private static long tick;
    private static BackendContextClassifier classifier = new BackendContextClassifier(Map.of());
    private static Set<String> endpoints = Set.of();
    private static String packetHeader, packetFooter;
    private static BackendContextClassifier.Observation latest;

    private BackendEvidenceAdapter() {}

    public static void register() {
        var path = FabricLoader.getInstance().getConfigDir().resolve("voicechatplus").resolve("backends");
        try {
            var known = BackendRegistry.load(path);
            classifier = new BackendContextClassifier(known);
            endpoints = known.keySet().stream().map(BackendContextClassifier.Signature::endpoint)
                    .collect(Collectors.toUnmodifiableSet());
        } catch (IOException | RuntimeException e) {
            System.getLogger("voicechatplus").log(System.Logger.Level.WARNING,
                    "Local backend registry rejected; group detection remains unavailable");
        }
        ClientPlayConnectionEvents.JOIN.register((listener, sender, client) -> boundary());
        ClientPlayConnectionEvents.DISCONNECT.register((listener, client) -> boundary());
        ClientTickEvents.END_CLIENT_TICK.register(BackendEvidenceAdapter::sample);
    }

    /** Called after vanilla's main-thread dispatch check. */
    public static void boundary() {
        if (!Minecraft.getInstance().isSameThread()) return;
        EVIDENCE.invalidate();
        classifier.invalidate();
        packetHeader = packetFooter = null;
        latest = null;
        restrictBoundary();
    }

    private static void restrictBoundary() {
        var tracker = RuntimeState.instance().tracker();
        if (tracker.hasGroupRules()) tracker.boundaryCurrent();
    }

    public static void tab(ClientPacketListener source, Component header, Component footer) {
        Minecraft client = Minecraft.getInstance();
        if (!client.isSameThread() || client.getConnection() != source) return;
        String h = hash(header), f = hash(footer);
        if (!java.util.Objects.equals(packetHeader,h) || !java.util.Objects.equals(packetFooter,f)) {
            classifier.invalidate();
            latest = null;
            restrictBoundary();
        }
        packetHeader = h;
        packetFooter = f;
        EVIDENCE.tab(source, client.level, client.player, h, f);
    }

    public static BackendContextClassifier.Observation latest() {
        if (!Minecraft.getInstance().isSameThread())
            throw new IllegalStateException("Client-thread observation required");
        return latest;
    }

    public static BackendContextClassifier.Result result() {
        if (!Minecraft.getInstance().isSameThread())
            throw new IllegalStateException("Client-thread observation required");
        return classifier.result();
    }

    private static String hash(Component value) {
        return BackendContextClassifier.tabDigest(value == null ? null : value.getString());
    }

    private static void sample(Minecraft client) {
        tick = Math.incrementExact(tick);
        var listener = client.getConnection();
        var level = client.level;
        var player = client.player;
        long before = EVIDENCE.epoch();
        EVIDENCE.context(listener, level, player);
        if (before != EVIDENCE.epoch()) {
            classifier.invalidate();
            restrictBoundary();
        }
        latest = null;
        var tracker = RuntimeState.instance().tracker();
        if (listener == null || level == null || player == null || client.gameMode == null) {
            classifier.invalidate();
            if (tracker.hasGroupRules()) tracker.context(listener, null, null);
            return;
        }
        String endpoint = FabricContextAdapter.serverKey(listener);
        String brand = listener.serverBrand();
        String dimension = level.dimension().identifier().toString();
        if (endpoint == null || !endpoints.contains(endpoint) || brand == null || brand.isBlank()) {
            classifier.invalidate();
            if (tracker.hasGroupRules()) tracker.context(listener, dimension, null);
            return;
        }
        var tab = (TabEvidenceAccess) client.gui.hud.getTabList();
        String header = hash(tab.voicechatplus$header());
        String footer = hash(tab.voicechatplus$footer());
        var a = player.getAbilities();
        var signature = new BackendContextClassifier.Signature(endpoint,
                BackendContextClassifier.digest(dimension),
                BackendContextClassifier.digest(brand), header, footer,
                client.gameMode.getPlayerMode().getName(), a.invulnerable, a.mayfly,
                a.instabuild, a.mayBuild);
        latest = new BackendContextClassifier.Observation(EVIDENCE.epoch(), tick, signature,
                EVIDENCE.fresh(listener, level, player, header, footer), false);
        var classified = classifier.observe(latest);
        tracker.context(listener, dimension, classified.group());
    }
}
