package io.github.g633.voicechatplus;

import net.fabricmc.api.ClientModInitializer;
import io.github.g633.voicechatplus.integration.DistanceRuntime;
import io.github.g633.voicechatplus.gui.VolumeControls;
import io.github.g633.voicechatplus.gui.VolumeHud;
import io.github.g633.voicechatplus.gui.SvcMenuIntegration;

public final class VoiceChatPlusClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        DistanceRuntime.initialize();
        VolumeControls.register();
        VolumeHud.register();
        SvcMenuIntegration.register();
    }
}
