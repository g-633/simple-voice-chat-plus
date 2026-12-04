package io.github.g633.voicechatplus.mixin;

import io.github.g633.voicechatplus.integration.PlayerVolumeScroll;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MouseHandler.class, remap = false)
public abstract class MouseHandlerMixin {
    @Inject(method = "onScroll(JDD)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void voicechatplus$scroll(long window, double horizontal, double vertical, CallbackInfo ci) {
        if (PlayerVolumeScroll.handle(Minecraft.getInstance(), window, horizontal, vertical)) {
            ci.cancel();
        }
    }
}
