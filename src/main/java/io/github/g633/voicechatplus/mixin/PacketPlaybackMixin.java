package io.github.g633.voicechatplus.mixin;

import de.maxhenkel.voicechat.voice.client.ClientPlayerStateManager;
import de.maxhenkel.voicechat.voice.client.ClientVoicechat;
import io.github.g633.voicechatplus.integration.PlaybackGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Reuse the native disabled admission branch without changing user config. */
@Mixin(value = ClientVoicechat.class, remap = false)
public abstract class PacketPlaybackMixin {
    @Redirect(method = "processSoundPacket(Lde/maxhenkel/voicechat/voice/common/SoundPacket;)V",
            at = @At(value = "INVOKE", target = "Lde/maxhenkel/voicechat/voice/client/ClientPlayerStateManager;isDisabled()Z"),
            require = 1)
    private boolean voicechatplus$blocked(ClientPlayerStateManager manager) {
        return manager.isDisabled() || !PlaybackGate.state().passIncoming();
    }
}
