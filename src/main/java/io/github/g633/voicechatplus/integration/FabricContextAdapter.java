package io.github.g633.voicechatplus.integration;

import io.github.g633.voicechatplus.core.ContextTracker;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLevelEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.resolver.ServerAddress;

import java.util.Locale;
import java.util.Objects;

/** Experimental lifecycle binding; caller must register once on the client. */
public final class FabricContextAdapter {
    private final ContextTracker tracker;

    public FabricContextAdapter(ContextTracker tracker) {
        this.tracker = Objects.requireNonNull(tracker);
    }

    public void register() {
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            tracker.join(handler, serverKey(handler));
            tracker.dimension(handler, dimension(handler.getLevel()));
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
            tracker.disconnect(handler));
        ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE.register((client, level) ->
            tracker.dimension(client.getConnection(), dimension(level)));
    }

    static String serverKey(ClientPacketListener handler) {
        var data = handler.getServerData();
        if (data == null || data.ip == null || !ServerAddress.isValidAddress(data.ip)) return null;
        var address = ServerAddress.parseString(data.ip);
        String host = address.getHost().toLowerCase(Locale.ROOT);
        if (host.isBlank()) return null;
        if (host.contains(":") && !host.startsWith("[")) host = "[" + host + "]";
        return host + ":" + address.getPort();
    }

    private static String dimension(ClientLevel level) {
        return level == null ? null : level.dimension().identifier().toString();
    }
}
