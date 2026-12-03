package voiceplus.qa;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import de.maxhenkel.voicechat.voice.client.*;
import de.maxhenkel.voicechat.plugins.ClientPluginManager;
import io.github.g633.voicechatplus.RuntimeState;
import io.github.g633.voicechatplus.core.*;
import java.util.*;

public final class Probe implements ClientModInitializer {
    static final String SERVER="127.0.0.1:25575";
    static final UUID CHANNEL=UUID.fromString("00000000-0000-4000-8000-000000000987");
    final VoiceProfiles empty=new VoiceProfiles(Map.of());
    final VoiceProfiles rules=ProfileEditor.update(
        ProfileEditor.update(empty,SERVER,"dimension:minecraft:the_nether",VoicePolicy.MIC_MUTED),
        SERVER,"dimension:minecraft:the_end",VoicePolicy.DISABLED);
    int stage,ticks,checks;
    final short[] pcm=new short[960];
    void check(boolean b,String label) {
        if(!b)throw new AssertionError(label);
        checks++;
        System.out.println("VOICEPLUS_DIMENSION_CHECK="+label);
    }
    AudioChannel channel(ClientVoicechat svc) {
        var channels=svc.getAudioChannels();
        synchronized(channels){return channels.get(CHANNEL);}
    }
    void event(boolean allowed,String label) {
        var raw=ClientPluginManager.instance().onClientSound(pcm.clone(),false);
        check((raw!=null)==allowed,label);
        check(ClientManager.getPlayerStateManager().isMuted(),"native mute retained "+label);
    }
    public void onInitializeClient(){
        Arrays.fill(pcm,(short)123);
        ClientTickEvents.END_CLIENT_TICK.register(client->{
            if(stage<0||!client.isGameLoadFinished()||client.gui.overlay()!=null)return;
            ticks++;
            try {run(client);} catch(Throwable t){
                stage=-1;System.out.println("VOICEPLUS_DIMENSION=FAIL");t.printStackTrace();
            }
        });
    }
    void run(Minecraft client) {
        var runtime=RuntimeState.instance();
        var state=runtime.session().state();
        var svc=ClientManager.getClient();
        boolean connected=svc!=null&&svc.getConnection()!=null&&svc.getConnection().isConnected();
        if(stage==0){
            if(client.gui.screen()==null)return;
            runtime.tracker().applySaved(rules);
            ConnectScreen.startConnecting(client.gui.screen(),client,ServerAddress.parseString(SERVER),
                new ServerData("Local QA",SERVER,ServerData.Type.OTHER),false,null);
            stage=1;ticks=0;
        }else if(stage==1&&connected&&client.level!=null){
            check(SERVER.equals(state.serverKey()),"real server context");
            check("dimension:minecraft:overworld".equals(state.worldKey()),"initial overworld");
            check(state.policy()==VoicePolicy.NORMAL,"overworld normal");
            check(state.passIncoming(),"overworld receives");
            event(true,"overworld outgoing event");
            stage=2;ticks=0;
        }else if(stage==2&&client.level!=null&&client.level.dimension().identifier().toString().equals("minecraft:the_nether")){
            check("dimension:minecraft:the_nether".equals(state.worldKey()),"actual nether tracked");
            check(state.policy()==VoicePolicy.MIC_MUTED,"nether mic muted");
            check(state.passIncoming()&&!state.passOutgoing(),"nether receive only");
            event(false,"nether outgoing cancelled");
            stage=3;ticks=0;
        }else if(stage==3&&client.level!=null&&client.level.dimension().identifier().toString().equals("minecraft:the_end")){
            check("dimension:minecraft:the_end".equals(state.worldKey()),"actual end tracked");
            check(state.policy()==VoicePolicy.DISABLED,"end disabled");
            check(!state.passIncoming()&&!state.passOutgoing(),"end receive and transmit blocked");
            event(false,"end outgoing cancelled");
            stage=4;ticks=0;
        }else if(stage==4&&client.level!=null&&client.level.dimension().identifier().toString().equals("minecraft:overworld")){
            check("dimension:minecraft:overworld".equals(state.worldKey()),"actual overworld return tracked");
            check(state.policy()==VoicePolicy.NORMAL,"overworld restored");
            check(state.passIncoming()&&state.passOutgoing(),"automatic restrictions removed");
            event(true,"restored outgoing event");
            stage=5;ticks=0;
        }else if(stage==5&&connected){
            var ch=channel(svc);
            if(ch!=null&&ch.getSpeaker()!=null&&!ch.isClosed()){
                check(true,"network channel restored");
                stage=-1;System.out.println("VOICEPLUS_DIMENSION=PASS checks="+checks);
            }
        }
        if(stage>0&&ticks>600)throw new AssertionError("stage timeout "+stage);
    }
}
