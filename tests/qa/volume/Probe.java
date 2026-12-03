package voiceplus.qa;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import de.maxhenkel.voicechat.VoicechatClient;
import de.maxhenkel.voicechat.config.PlayerVolumeConfig;
import io.github.g633.voicechatplus.integration.PlayerVolumeAdjustment;
import io.github.g633.voicechatplus.integration.PlayerVolumeScroll;
import io.github.g633.voicechatplus.gui.VolumeControls;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.UUID;

public final class Probe implements ClientModInitializer {
    int checks;
    boolean ran;
    void check(boolean value, String label) {
        if (!value) throw new AssertionError(label);
        checks++;
        System.out.println("VOICEPLUS_VOLUME_CHECK="+label);
    }
    void value(UUID id,double delta,double expected) {
        var result=PlayerVolumeAdjustment.adjust(id,"SyntheticPlayer",delta);
        check(result.isPresent() && Math.abs(result.getAsDouble()-expected)<.000001,
              "adjust "+delta+" -> "+expected);
        check(Math.abs(VoicechatClient.PLAYER_VOLUME_CONFIG.getVolume(id)-expected)<.000001,
              "native config "+expected);
    }
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client->{
            if(ran || !client.isGameLoadFinished() || client.gui.overlay()!=null)return;
            ran=true;
            try {run(client);} catch(Throwable t){
                System.out.println("VOICEPLUS_VOLUME=FAIL");t.printStackTrace();
            }
        });
    }
    void run(Minecraft client) throws Exception {
        UUID id=UUID.fromString("00000000-0000-4000-8000-000000000123");
        UUID other=UUID.fromString("00000000-0000-4000-8000-000000000124");
        var config=VoicechatClient.PLAYER_VOLUME_CONFIG;
        check(!config.contains(id),"fresh UUID");
        check(!VoicechatClient.USERNAME_CACHE.has(id),"uncached UUID");
        value(id,1,1.05);
        check(VoicechatClient.USERNAME_CACHE.has(id),"native UUID selection enabled");
        value(id,-1,1.0);
        config.setVolume(other,0.6,"Synthetic independent player");
        value(id,0.5,1.025);
        check(config.getVolume(other)==0.6,"other UUID preserved");
        config.setVolume(id,3.98);
        value(id,1,4.0);
        value(id,1,4.0);
        config.setVolume(id,0.02);
        value(id,-1,0.0);
        check(PlayerVolumeAdjustment.adjust(id,"SyntheticPlayer",Double.NaN).isEmpty(),"invalid delta rejected");
        check(config.getVolume(id)==0,"invalid delta preserves volume");
        config.setVolume(id,Double.NaN);
        check(PlayerVolumeAdjustment.adjust(id,"SyntheticPlayer",1).isEmpty(),"invalid native value rejected");
        config.setVolume(id,1.25);
        value(id,1,1.3);
        // Verify native serialization independently; no claim about async save completion latency.
        config.saveSync();
        var field=de.maxhenkel.voicechat.configbuilder.CommentedPropertyConfig.class.getDeclaredField("path");
        field.setAccessible(true);
        var path=(java.nio.file.Path)field.get(config);
        check(path.toAbsolutePath().normalize().startsWith(FabricLoader.getInstance().getGameDir().toAbsolutePath().normalize()),"isolated native config");
        var reloaded=new PlayerVolumeConfig(path);
        check(reloaded.getVolume(id)==1.3 && reloaded.getVolume(other)==0.6,"UUID persistence");
        VoicechatClient.USERNAME_CACHE.save();
        check(!PlayerVolumeScroll.handle(client,client.getWindow().handle(),0,1),"no world scroll passthrough");
        var modifier=VolumeControls.class.getDeclaredField("modifier");
        modifier.setAccessible(true);
        var mapping=(KeyMapping)modifier.get(null);
        check(mapping.isDefault(),"default Shift registered");
        mapping.setKey(InputConstants.UNKNOWN);
        KeyMapping.resetMapping();
        check(mapping.isUnbound() && !VolumeControls.held(),"unbound inactive");
        mapping.setKey(InputConstants.Type.KEYBOARD.getOrCreate(InputConstants.KEY_RSHIFT));
        KeyMapping.resetMapping();
        check(!mapping.isUnbound(),"rebind accepted");
        System.out.println("VOICEPLUS_VOLUME=PASS checks="+checks);
    }
}
