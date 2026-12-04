package io.github.g633.voicechatplus.gui;

import io.github.g633.voicechatplus.core.*;
import io.github.g633.voicechatplus.RuntimeState;
import io.github.g633.voicechatplus.integration.FabricContextAdapter;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.io.IOException;
import java.util.Map;
import java.util.Locale;

public final class AdvancedProfileScreen extends Screen {
    private final Screen parent;
    private final ProfileStore store = new ProfileStore(FabricLoader.getInstance()
            .getConfigDir().resolve("voicechatplus").resolve("profiles"));
    private VoiceProfiles saved = new VoiceProfiles(Map.of());
    private boolean readable = true;
    private EditBox server, dimension;
    private CycleButton<VoicePolicy> policy;
    private Button save;
    private Component status = tr("hint");
    private String serverText = "", dimensionText = "";
    private int left, top, formWidth;

    public AdvancedProfileScreen(Screen parent) {
        super(tr("advanced"));
        this.parent = parent;
        var key = FabricContextAdapter.serverKey(minecraft.getConnection());
        if (key != null) serverText = key;
        reload();
    }

    private static Component tr(String key, Object... args) {
        return Component.translatable("voicechatplus.settings." + key, args);
    }

    private void reload() {
        try {
            saved = store.load();
            readable = true;
        } catch (IOException | RuntimeException e) {
            readable = false;
            status = tr("read_error");
        }
    }

    @Override protected void init() {
        formWidth = Math.min(320, Math.max(100, width - 24));
        left = (width - formWidth) / 2;
        top = Math.max(4, (height - 244) / 2);
        server = addRenderableWidget(new EditBox(font, left, top + 31, formWidth, 20, tr("server")));
        server.setMaxLength(1024);
        server.setValue(serverText);
        server.setHint(Component.literal("example.org:25565"));
        dimension = addRenderableWidget(new EditBox(font, left, top + 69, formWidth, 20, tr("dimension")));
        dimension.setMaxLength(1000);
        dimension.setValue(dimensionText);
        dimension.setHint(Component.literal("minecraft:overworld"));
        policy = addRenderableWidget(CycleButton.builder(
                (VoicePolicy p) -> tr("policy." + p.name().toLowerCase(Locale.ROOT)), VoicePolicy.INHERIT)
                .withValues(VoicePolicy.values())
                .create(left, top + 96, formWidth, 20, tr("policy")));
        int half = (formWidth - 4) / 2;
        addRenderableWidget(Button.builder(tr("current_server"), b -> {
            var key = FabricContextAdapter.serverKey(minecraft.getConnection());
            if (key != null) server.setValue(key);
            else status = tr("no_server");
        }).bounds(left, top + 122, half, 20).build());
        addRenderableWidget(Button.builder(tr("current_dimension"), b -> {
            if (minecraft.level != null) dimension.setValue(minecraft.level.dimension().identifier().toString());
            else status = tr("no_dimension");
        }).bounds(left + half + 4, top + 122, formWidth - half - 4, 20).build());
        save = addRenderableWidget(Button.builder(tr("save"), b -> saveRule())
                .bounds(left, top + 148, half, 20).build());
        addRenderableWidget(Button.builder(tr("done"), b -> onClose())
                .bounds(left + half + 4, top + 148, formWidth - half - 4, 20).build());
        addRenderableWidget(Button.builder(tr("distance_open"), b ->
                minecraft.gui.setScreen(new DistanceScreen(this)))
                .bounds(left, top + 174, formWidth, 20).build());
        server.setResponder(v -> { serverText = v; refreshSelection(); });
        dimension.setResponder(v -> { dimensionText = v; refreshSelection(); });
        refreshSelection();
    }

    private String serverKey() { return FabricContextAdapter.normalizeAddress(server.getValue().strip()); }
    private String worldKey() {
        String value = dimension.getValue().strip();
        if (value.isEmpty()) return null;
        if (value.startsWith("group:"))
            return value.matches("group:[a-z0-9][a-z0-9_-]{0,63}(?:/[a-z0-9][a-z0-9_-]{0,63})?") ? value : null;
        var id = Identifier.tryParse(value);
        return id == null ? null : "dimension:" + id;
    }
    private boolean valid() {
        return serverKey() != null && (dimension.getValue().isBlank() || worldKey() != null);
    }

    private void refreshSelection() {
        save.active = readable && valid();
        policy.active = save.active;
        policy.setValue(save.active ? ProfileEditor.get(saved, serverKey(), worldKey()) : VoicePolicy.INHERIT);
    }

    private void saveRule() {
        if (!readable || !valid()) return;
        try {
            var latest = store.load();
            if (!latest.equals(saved)) {
                saved = latest;
                refreshSelection();
                status = tr("changed");
                return;
            }
            var next = ProfileEditor.update(saved, serverKey(), worldKey(), policy.getValue());
            if (!next.equals(saved)) store.save(next);
            RuntimeState.instance().tracker().applySaved(next);
            saved = next;
            status = tr("saved");
        } catch (IOException | RuntimeException e) {
            status = tr("write_error");
            System.getLogger("voicechatplus").log(System.Logger.Level.WARNING, "Could not save profile", e);
        }
    }

    @Override public void extractRenderState(GuiGraphicsExtractor graphics, int x, int y, float delta) {
        super.extractRenderState(graphics, x, y, delta);
        graphics.centeredText(font, title, width / 2, top + 3, 0xFFFFFFFF);
        graphics.text(font, tr("server"), left, top + 20, 0xFFE0E0E0);
        graphics.text(font, tr("dimension"), left, top + 58, 0xFFE0E0E0);
        int row = top + 200;
        for (var line : font.split(status, formWidth)) {
            graphics.text(font, line, left, row, 0xFFE0E0E0);
            row += 10;
        }
        for (var line : font.split(tr("advanced_hint"), formWidth)) {
            graphics.text(font, line, left, row, 0xFFFFCC80);
            row += 10;
        }
    }

    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public boolean isPauseScreen() { return false; }
}
