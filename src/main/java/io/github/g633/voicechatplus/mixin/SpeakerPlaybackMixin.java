package io.github.g633.voicechatplus.mixin;

import de.maxhenkel.voicechat.voice.client.SoundManager;
import de.maxhenkel.voicechat.voice.client.speaker.ALSpeakerBase;
import io.github.g633.voicechatplus.integration.OpenALQueueDrain;
import io.github.g633.voicechatplus.integration.PlaybackGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ALSpeakerBase.class, remap = false)
public abstract class SpeakerPlaybackMixin implements PlaybackGate.Source {
    @Shadow protected int source;
    @Shadow protected volatile int bufferIndex;
    @Shadow protected abstract boolean hasValidSourceSync();
    @Shadow protected abstract void runInContext(Runnable task);
    @Unique private long voicechatplus$drainedEpoch;

    @Inject(method = "openSync()V", at = @At("RETURN"))
    private void voicechatplus$opened(CallbackInfo ci) {
        if (!hasValidSourceSync()) return;
        voicechatplus$drainedEpoch = PlaybackGate.state().playbackEpoch();
        PlaybackGate.track(this);
    }

    @Inject(method = "closeSync()V", at = @At("HEAD"))
    private void voicechatplus$closed(CallbackInfo ci) {
        PlaybackGate.untrack(this);
    }

    @Override public void voicechatplus$requestFlush(long epoch) {
        runInContext(() -> voicechatplus$drain(epoch));
    }

    @Unique private boolean voicechatplus$drain(long epoch) {
        if (voicechatplus$drainedEpoch >= epoch) return true;
        if (!hasValidSourceSync()) return false;
        boolean empty = OpenALQueueDrain.drain(source);
        boolean error = SoundManager.checkAlError();
        if (!empty || error) return false;
        bufferIndex = 0;
        voicechatplus$drainedEpoch = epoch;
        return true;
    }

    @Redirect(method = "play([SFLnet/minecraft/world/phys/Vec3;Ljava/lang/String;F)V",
            at = @At(value = "INVOKE", target = "Lde/maxhenkel/voicechat/voice/client/speaker/ALSpeakerBase;runInContext(Ljava/lang/Runnable;)V"),
            require = 1)
    private void voicechatplus$guardSubmission(ALSpeakerBase instance, Runnable task) {
        var submitted = PlaybackGate.state();
        if (!submitted.passIncoming()) return;
        runInContext(() -> {
            var current = PlaybackGate.state();
            if (!voicechatplus$drain(current.playbackEpoch())) return;
            if (current.acceptsPlayback(submitted.playbackEpoch())) task.run();
        });
    }
}
