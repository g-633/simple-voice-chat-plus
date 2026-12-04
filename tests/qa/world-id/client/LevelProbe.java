package voiceplus.qa.worldid.mixin;

import voiceplus.qa.worldid.ProbeLog;

import xaero.map.message.LevelMapPropertiesConsumer;
import xaero.map.server.level.LevelMapProperties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=LevelMapPropertiesConsumer.class,remap=false)
public abstract class LevelProbe {
    @Inject(method="accept(Lxaero/map/server/level/LevelMapProperties;)V",at=@At("HEAD"),remap=false)
    private void observe(LevelMapProperties properties,CallbackInfo ci) {
        ProbeLog.level(properties.getId());
    }
}
