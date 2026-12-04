package io.github.g633.voicechatplus.mixin;

import de.maxhenkel.voicechat.voice.client.AudioChannel;
import de.maxhenkel.voicechat.voice.client.ClientPlayerStateManager;
import de.maxhenkel.voicechat.voice.common.SoundPacket;
import io.github.g633.voicechatplus.integration.PlaybackGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = AudioChannel.class, remap = false)
public abstract class ChannelPlaybackMixin {
    @Unique private long voicechatplus$creationEpoch;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void voicechatplus$created(CallbackInfo ci) {
        voicechatplus$creationEpoch = PlaybackGate.state().playbackEpoch();
    }

    @Redirect(method = "run()V",
            at = @At(value = "INVOKE", target = "Lde/maxhenkel/voicechat/voice/client/ClientPlayerStateManager;isDisabled()Z"),
            require = 1)
    private boolean voicechatplus$blocked(ClientPlayerStateManager manager) {
        return manager.isDisabled() || !PlaybackGate.state().acceptsPlayback(voicechatplus$creationEpoch);
    }

    @Inject(method = "writeToSpeaker(Lde/maxhenkel/voicechat/voice/common/SoundPacket;[S)V",
            at = @At("HEAD"), cancellable = true)
    private void voicechatplus$guardFrame(SoundPacket<?> packet, short[] pcm, CallbackInfo ci) {
        if (!PlaybackGate.state().acceptsPlayback(voicechatplus$creationEpoch)) ci.cancel();
    }
}
