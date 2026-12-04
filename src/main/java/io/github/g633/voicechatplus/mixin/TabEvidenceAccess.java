package io.github.g633.voicechatplus.mixin;

import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PlayerTabOverlay.class)
public interface TabEvidenceAccess {
    @Accessor("header") Component voicechatplus$header();
    @Accessor("footer") Component voicechatplus$footer();
}
