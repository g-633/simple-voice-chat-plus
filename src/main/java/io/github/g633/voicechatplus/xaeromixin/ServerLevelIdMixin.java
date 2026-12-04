package io.github.g633.voicechatplus.xaeromixin;

import io.github.g633.voicechatplus.compat.xaero.XaeroWorldIdBridge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets="xaero.map.MapProcessor",remap=false)
public abstract class ServerLevelIdMixin {
    @Inject(method="onServerLevelId(I)V",at=@At("TAIL"),remap=false,require=0)
    private void voicechatplus$levelId(int id,CallbackInfo ci) {
        XaeroWorldIdBridge.accept(this,id);
    }
}
