package io.github.g633.voicechatplus.integration;

import de.maxhenkel.voicechat.VoicechatClient;
import de.maxhenkel.voicechat.voice.client.ClientManager;
import io.github.g633.voicechatplus.core.VolumeStep;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import org.lwjgl.glfw.GLFW;

/** Prototype, called only on the Minecraft client thread. */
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
                || !shiftHeld(window)) return false;
        var svc = ClientManager.getClient();
        var config = VoicechatClient.PLAYER_VOLUME_CONFIG;
        if (svc == null || svc.getConnection() == null || config == null) return false;
        var id = target.getUUID();
        double current = config.getVolume(id);
        if (!Double.isFinite(current) || current < 0 || current > 4) return false;
        double next = VolumeStep.adjust(current, vertical);
        if (next != current) {
            config.setVolume(id, next, "Volume of " + target.getName().getString());
            config.save();
        }
        client.gui.hud.setOverlayMessage(Component.translatable(
                "voicechatplus.volume", target.getName(), Math.round(next * 100)), false);
        return true;
    }

    private static boolean shiftHeld(long window) {
        return GLFW.glfwGetKey(window, GLFW.GLFW_KEY_LEFT_SHIFT) == GLFW.GLFW_PRESS
            || GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
    }
}
