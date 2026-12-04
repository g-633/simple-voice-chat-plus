package io.github.g633.voicechatplus.mixin;

import de.maxhenkel.voicechat.voice.client.speaker.FakeALSpeaker;
import de.maxhenkel.voicechat.voice.client.speaker.MonoALSpeaker;
import io.github.g633.voicechatplus.integration.SoftwareDistanceAdapter;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Only the software distance factor, after native volume selection. */
@Mixin(value = {MonoALSpeaker.class, FakeALSpeaker.class}, remap = false)
public abstract class SoftwareSpeakerMixin {
    @Redirect(method = "getVolume(FLnet/minecraft/world/phys/Vec3;F)F",
            at = @At(value = "INVOKE",
                target = "Lde/maxhenkel/voicechat/voice/client/PositionalAudioUtils;getDistanceVolume(FLnet/minecraft/world/phys/Vec3;)F",
                remap = false), require = 1, remap = false)
    private float voicechatplus$distance(float range, Vec3 position) {
        return SoftwareDistanceAdapter.distanceFactor(range, position);
    }
}
