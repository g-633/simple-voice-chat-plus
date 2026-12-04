package io.github.g633.voicechatplus.gui;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Short-lived, client-thread-only feedback. Never persists player names. */
public final class VolumeHud {
    private static final long DURATION_NANOS = 1_500_000_000L;
    private static Feedback feedback;

    private record Feedback(ClientLevel level, Component name, int percent, long shownAt) {}
    private VolumeHud() {}

    public static void register() {
        HudElementRegistry.attachElementAfter(VanillaHudElements.CROSSHAIR,
                Identifier.fromNamespaceAndPath("voicechatplus", "volume"), (graphics, delta) -> render(graphics));
    }

    public static void show(Minecraft client, Component name, int percent) {
        feedback = new Feedback(client.level, Component.literal(name.getString()),
                Math.max(0, Math.min(400, percent)), System.nanoTime());
    }

    private static void render(GuiGraphicsExtractor graphics) {
        var f = feedback;
        if (f == null) return;
        var client = Minecraft.getInstance();
        if (client.level != f.level() || client.player == null || client.gui.screen() != null
                || client.gui.overlay() != null || System.nanoTime() - f.shownAt() >= DURATION_NANOS) {
            feedback = null;
            return;
        }
        if (!client.options.getCameraType().isFirstPerson()) return;
        var text = Component.translatable("voicechatplus.volume", f.name(), f.percent());
        int textWidth = client.font.width(text);
        if (textWidth + 12 > graphics.guiWidth()) return;
        int x = graphics.guiWidth() / 2;
        int y = graphics.guiHeight() / 2 + 12;
        int left = x - textWidth / 2 - 5;
        int right = left + textWidth + 10;
        graphics.fill(left, y - 3, right, y + 13, 0xB0000000);
        graphics.centeredText(client.font, text, x, y, 0xFFFFFFFF);
        graphics.fill(left, y + 12, right, y + 14, 0xFF424242);
        graphics.fill(left, y + 12, left + (right-left)*f.percent()/400, y + 14, 0xFF66CC99);
    }
}
