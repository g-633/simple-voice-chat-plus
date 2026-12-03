package io.github.g633.voicechatplus.integration;

import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import io.github.g633.voicechatplus.RuntimeState;

public final class VoiceChatPlusPlugin implements VoicechatPlugin {
    @Override public String getPluginId() { return "voicechatplus"; }

    @Override public void registerEvents(EventRegistration registration) {
        var runtime = RuntimeState.instance();
        if (runtime.profileGateEnabled()) new SvcAudioGate(runtime.session()).register(registration);
    }
}
