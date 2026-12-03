package io.github.g633.voicechatplus.mixin;

import de.maxhenkel.voicechat.voice.client.speaker.ALSpeaker;
import de.maxhenkel.voicechat.voice.client.speaker.ALSpeakerBase;
import io.github.g633.voicechatplus.integration.OpenALDistanceAdapter;
import io.github.g633.voicechatplus.integration.SoftwareDistanceAdapter;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Experimental native-speaker hook; Native mode is default. */
@Mixin(value = ALSpeakerBase.class, remap = false)
public abstract class NativeSpeakerMixin {
    @Shadow protected int source;

    @Inject(method = "getVolume(FLnet/minecraft/world/phys/Vec3;F)F",
            at = @At("RETURN"), cancellable = true, require = 1, remap = false)
    private void voicechatplus$nativeGain(float gain, Vec3 position, float range,
                                          CallbackInfoReturnable<Float> cir) {
        if (!((Object)this instanceof ALSpeaker)) return;
        float original = cir.getReturnValueF();
        float corrected = OpenALDistanceAdapter.adjust(SoftwareDistanceAdapter.getMode(),
                original, source, position != null, range);
        if (corrected != original) cir.setReturnValue(corrected);
    }
}
