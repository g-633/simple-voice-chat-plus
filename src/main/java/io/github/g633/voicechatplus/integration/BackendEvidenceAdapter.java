package io.github.g633.voicechatplus.integration;

import io.github.g633.voicechatplus.core.BackendContextClassifier;
import io.github.g633.voicechatplus.core.BackendEvidence;
import io.github.g633.voicechatplus.mixin.TabEvidenceAccess;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;

/**
 * Passive context sampling. Client-thread confined, no network sends,
 * no persistence, no audio-policy side effects at this gate.
 */
public final class BackendEvidenceAdapter {
    private static final BackendEvidence EVIDENCE = new BackendEvidence();
    private static long tick;
    private static BackendContextClassifier.Observation latest;

    private BackendEvidenceAdapter() {}

    public static void register() {
        ClientPlayConnectionEvents.JOIN.register((listener, sender, client) -> boundary());
        ClientPlayConnectionEvents.DISCONNECT.register((listener, client) -> boundary());
        ClientTickEvents.END_CLIENT_TICK.register(BackendEvidenceAdapter::sample);
    }

    /** Called after vanilla's main-thread dispatch check. */
    public static void boundary() {
        if (!Minecraft.getInstance().isSameThread()) return;
        EVIDENCE.invalidate();
        latest = null;
    }

    public static void tab(ClientPacketListener source, Component header, Component footer) {
        Minecraft client = Minecraft.getInstance();
        if (!client.isSameThread() || client.getConnection() != source) return;
        EVIDENCE.tab(source, client.level, client.player, hash(header), hash(footer));
    }

    public static BackendContextClassifier.Observation latest() {
        if (!Minecraft.getInstance().isSameThread())
            throw new IllegalStateException("Client-thread observation required");
        return latest;
    }

    private static String hash(Component value) {
        return BackendContextClassifier.tabDigest(value == null ? null : value.getString());
    }

    private static void sample(Minecraft client) {
        tick = Math.incrementExact(tick);
        var listener = client.getConnection();
        var level = client.level;
        var player = client.player;
        EVIDENCE.context(listener, level, player);
        latest = null;
        if (listener == null || level == null || player == null || client.gameMode == null) return;
        String endpoint = FabricContextAdapter.serverKey(listener);
        String brand = listener.serverBrand();
        if (endpoint == null || brand == null || brand.isBlank()) return;
        var tab = (TabEvidenceAccess) client.gui.hud.getTabList();
        String header = hash(tab.voicechatplus$header());
        String footer = hash(tab.voicechatplus$footer());
        var a = player.getAbilities();
        var signature = new BackendContextClassifier.Signature(endpoint,
                BackendContextClassifier.digest(level.dimension().identifier().toString()),
                BackendContextClassifier.digest(brand), header, footer,
                client.gameMode.getPlayerMode().getName(), a.invulnerable, a.mayfly,
                a.instabuild, a.mayBuild);
        latest = new BackendContextClassifier.Observation(EVIDENCE.epoch(), tick, signature,
                EVIDENCE.fresh(listener, level, player, header, footer), false);
    }
}
