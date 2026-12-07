package io.github.g633.voicechatplus.gui;

import de.maxhenkel.voicechat.gui.VoiceChatScreen;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Add a separate button without changing SVC's existing controls. */
public final class SvcMenuIntegration {
    private SvcMenuIntegration() {}

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof VoiceChatScreen voice)) return;
            int w = Math.min(195, width - 12);
            if (w < 80) return;
            int x = (width - w) / 2;
            // Pinned SVC 2.6.27 main panel is 195 x 76.
            for (int y : new int[]{voice.getGuiTop() + 82, voice.getGuiTop() - 26}) {
                if (y < 4 || y + 20 > height - 4 || overlaps(screen, x, y, w, 20)) continue;
                Screens.getWidgets(screen).add(Button.builder(
                        Component.translatable("voicechatplus.settings.open"),
                        b -> client.gui.setScreen(new DistanceScreen(screen)))
                        .bounds(x, y, w, 20).build());
                return;
            }
        });
    }

    private static boolean overlaps(Screen screen, int x, int y, int w, int h) {
        for (AbstractWidget widget : Screens.getWidgets(screen)) {
            if (widget.visible && x < widget.getX() + widget.getWidth()
                    && x + w > widget.getX() && y < widget.getY() + widget.getHeight()
                    && y + h > widget.getY()) return true;
        }
        return false;
    }
}
