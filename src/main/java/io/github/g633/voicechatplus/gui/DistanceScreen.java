package io.github.g633.voicechatplus.gui;

import io.github.g633.voicechatplus.core.DistanceGain;
import io.github.g633.voicechatplus.integration.DistanceRuntime;
import io.github.g633.voicechatplus.integration.SoftwareDistanceAdapter;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.io.IOException;
import java.util.Locale;

public final class DistanceScreen extends Screen {
    private final Screen parent;
    private Component status = tr("hint");
    private int left, top, formWidth;

    public DistanceScreen(Screen parent) {
        super(tr("title"));
        this.parent = parent;
        if (DistanceRuntime.error()) status = tr("read_error");
    }

    private static Component tr(String key, Object... args) {
        return Component.translatable("voicechatplus.distance." + key, args);
    }
    private static Component label(DistanceGain.Mode mode) {
        return tr(mode.name().toLowerCase(Locale.ROOT));
    }

    @Override protected void init() {
        formWidth = Math.min(300, width - 16);
        left = (width - formWidth) / 2;
        top = Math.max(4, (height - 180) / 2);
        var cycle = addRenderableWidget(CycleButton.builder(DistanceScreen::label, DistanceRuntime.requested())
                .withValues(DistanceGain.Mode.values())
                .create(left, top + 24, formWidth, 20, tr("mode")));
        var physics = addRenderableWidget(CycleButton.builder(
                (Boolean enabled) -> tr(enabled ? "experimental_on" : "experimental_off"),
                DistanceRuntime.experimentalPhysics())
                .withValues(false, true)
                .create(left, top + 50, formWidth, 20, tr("experimental_label")));
        physics.active = DistanceRuntime.physicsPresent() && !DistanceRuntime.error();
        int half = (formWidth - 4) / 2;
        var save = addRenderableWidget(Button.builder(tr("save"), b -> {
            try {
                DistanceRuntime.save(cycle.getValue(), physics.getValue());
                status = tr("saved");
            } catch (IOException | RuntimeException e) {
                status = tr("write_error");
            }
        }).bounds(left, top + 76, half, 20).build());
        save.active = !DistanceRuntime.error();
        addRenderableWidget(Button.builder(tr("done"), b -> onClose())
                .bounds(left + half + 4, top + 76, formWidth - half - 4, 20).build());
    }

    @Override public void extractRenderState(GuiGraphicsExtractor graphics, int x, int y, float delta) {
        super.extractRenderState(graphics, x, y, delta);
        graphics.centeredText(font, title, width/2, top+4, 0xFFFFFFFF);
        graphics.text(font, tr("effective", label(SoftwareDistanceAdapter.getMode())), left, top+104, 0xFFFFFFFF);
        int row = top+120;
        for (var message : new Component[]{status, DistanceRuntime.physicsPresent() ? tr(DistanceRuntime.experimentalPhysics() ? "physics_experimental" : "physics") : tr("candidate")}) {
            for (var line : font.split(message, formWidth)) {
                graphics.text(font, line, left, row, 0xFFFFCC80);
                row += 10;
            }
        }
    }

    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public boolean isPauseScreen() { return false; }
}
