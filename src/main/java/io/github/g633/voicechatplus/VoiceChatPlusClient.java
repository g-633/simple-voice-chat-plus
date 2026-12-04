package io.github.g633.voicechatplus;

import io.github.g633.voicechatplus.integration.FabricContextAdapter;
import net.fabricmc.api.ClientModInitializer;
import io.github.g633.voicechatplus.integration.DistanceRuntime;
import io.github.g633.voicechatplus.integration.PlaybackGate;
import io.github.g633.voicechatplus.gui.VolumeControls;
import io.github.g633.voicechatplus.gui.VolumeHud;
import io.github.g633.voicechatplus.gui.SvcMenuIntegration;

public final class VoiceChatPlusClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        DistanceRuntime.initialize();
        VolumeControls.register();
        VolumeHud.register();
        SvcMenuIntegration.register();
        var runtime = RuntimeState.instance();
        new FabricContextAdapter(runtime.tracker()).register();
        io.github.g633.voicechatplus.integration.BackendEvidenceAdapter.register();
        PlaybackGate.register();
        System.getLogger("voicechatplus").log(System.Logger.Level.INFO,
                "Experimental Voice Chat Plus client; profile gate={0}, config error={1}",
                runtime.profileGateEnabled(), runtime.configError());
    }
}
