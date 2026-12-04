package io.github.g633.voicechatplus.compat.xaero;

import io.github.g633.voicechatplus.integration.BackendEvidenceAdapter;
import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/** Observes a supported Xaero callback, not a new network protocol client. */
public final class XaeroWorldIdBridge {
    private static Method sessionForPlayer, processor;
    private static boolean rejected;
    private XaeroWorldIdBridge() {}

    public static void accept(Object source,int id) {
        var client = Minecraft.getInstance();
        if (!client.isSameThread() || rejected) return;
        var player = client.player;
        var listener = client.getConnection();
        if (player == null || client.level == null || listener == null ||
                player.connection != listener || !BackendEvidenceAdapter.expectsWorldId(listener)) return;
        try {
            if (sessionForPlayer == null) {
                Class<?> type = Class.forName("xaero.map.WorldMapSession",false,source.getClass().getClassLoader());
                var lookup = type.getMethod("getForPlayer",LocalPlayer.class);
                var getProcessor = type.getMethod("getMapProcessor");
                sessionForPlayer = lookup;
                processor = getProcessor;
            }
            Object session = sessionForPlayer.invoke(null,player);
            if (session != null && processor.invoke(session) == source)
                BackendEvidenceAdapter.worldId(listener,id);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            rejected = true;
            BackendEvidenceAdapter.worldIdUnavailable(listener);
            System.getLogger("voicechatplus").log(System.Logger.Level.WARNING,
                    "Xaero World ID bridge rejected; configured ID context remains unknown");
        }
    }
}
