package voiceplus.qa.worldidprovider;

import io.github.g633.voicechatplus.compat.xaero.XaeroSupport;
import io.github.g633.voicechatplus.integration.BackendEvidenceAdapter;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;

public final class Probe implements ClientModInitializer {
    private boolean done;
    @Override public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if(done || !client.isGameLoadFinished()) return;
            done=true;
            try {
                boolean expected=Boolean.getBoolean("voiceplus.qa.xaero");
                if(XaeroSupport.supported()!=expected ||
                    FabricLoader.getInstance().isModLoaded("xaeroworldmap")!=expected)
                    throw new AssertionError("Optional dependency state");
                var groups=BackendEvidenceAdapter.configuredGroups().get("example.invalid:25565");
                if(groups==null || groups.size()!=3 ||
                   !groups.contains("group:build/one") || !groups.contains("group:build/two") ||
                   !groups.contains("group:build"))
                    throw new AssertionError("Merged registry choices");
                if(BackendEvidenceAdapter.currentGroup(client)!=null)
                    throw new AssertionError("No active context expected");
                if(expected) Class.forName("xaero.map.MapProcessor");
                System.out.println("WORLD_ID_PROVIDER_SMOKE=PASS xaero="+expected);
            } catch(Throwable error) {
                System.out.println("WORLD_ID_PROVIDER_SMOKE=FAIL");
                error.printStackTrace();
            }
        });
    }
}
