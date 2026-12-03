package io.github.g633.voicechatplus.integration;

import de.maxhenkel.voicechat.voice.client.ClientManager;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import io.github.g633.voicechatplus.gui.VolumeControls;
import io.github.g633.voicechatplus.gui.VolumeHud;

/** Called only on the Minecraft client thread. */
public final class PlayerVolumeScroll {
    private PlayerVolumeScroll() {}

    public static boolean handle(Minecraft client, long window, double horizontal, double vertical) {
        if (window == 0 || window != client.getWindow().handle()
                || client.player == null || client.level == null
                || client.player.isSpectator() || !client.mouseHandler.isMouseGrabbed()
                || client.gui.screen() != null || client.gui.overlay() != null
                || !Double.isFinite(vertical) || vertical == 0 || horizontal != 0
                || !(client.hitResult instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof Player target)
                || target == client.player
                || !target.isAlive()
                || !VolumeControls.held()) return false;
        var svc = ClientManager.getClient();
        if (svc == null || svc.getConnection() == null || !svc.getConnection().isConnected()) return false;
        var adjusted = PlayerVolumeAdjustment.adjust(target.getUUID(), target.getName().getString(), vertical);
        if (adjusted.isEmpty()) return false;
        VolumeHud.show(client, target.getName(), (int) Math.round(adjusted.getAsDouble() * 100));
        return true;
    }

}
