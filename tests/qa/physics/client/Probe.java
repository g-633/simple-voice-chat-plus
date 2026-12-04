package voiceplus.qa;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import de.maxhenkel.voicechat.voice.client.*;
import io.github.g633.voicechatplus.RuntimeState;
import io.github.g633.voicechatplus.integration.*;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.events.*;
import de.maxhenkel.voicechat.plugins.PluginManager;
import io.github.g633.voicechatplus.core.*;
import java.util.*;

public final class Probe implements ClientModInitializer, VoicechatPlugin {
    static volatile boolean physicsProcessed;
    static volatile boolean positionalPost;
    public String getPluginId(){return "voiceplus_physics_qa";}
    public void registerEvents(EventRegistration r){
        r.registerEvent(OpenALSoundEvent.Post.class,event->{
            if(!CHANNEL.equals(event.getChannelId())||event.getPosition()==null)return;
            positionalPost=true;
            try {
                var field=PluginManager.class.getDeclaredField("plugins");
                field.setAccessible(true);
                for(var plugin:(List<?>)field.get(PluginManager.instance())){
                    if(!plugin.getClass().getName().equals("com.sonicether.soundphysics.integration.voicechat.SimpleVoiceChatPlugin"))continue;
                    var channels=plugin.getClass().getDeclaredField("audioChannels");
                    channels.setAccessible(true);
                    var entry=((Map<?,?>)channels.get(plugin)).get(CHANNEL);
                    if(entry==null)continue;
                    var last=entry.getClass().getDeclaredField("lastPos");
                    last.setAccessible(true);
                    if(last.get(entry)!=null)physicsProcessed=true;
                }
            }catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
        });
    }
    static final String SERVER="127.0.0.1:25575";
    static final UUID CHANNEL=UUID.fromString("00000000-0000-4000-8000-000000000987");
    final VoiceProfiles empty=new VoiceProfiles(Map.of());
    int stage, ticks, checks;
    AudioChannel first;
    void check(boolean b,String label) {
        if(!b)throw new AssertionError(label);
        checks++;
        System.out.println("VOICEPLUS_PHYSICS_CHECK="+label);
    }
    AudioChannel channel(ClientVoicechat svc) {
        var channels=svc.getAudioChannels();
        synchronized(channels){return channels.get(CHANNEL);}
    }
    public void onInitializeClient(){
        ClientTickEvents.END_CLIENT_TICK.register(client->{
            if(stage<0||!client.isGameLoadFinished()||client.gui.overlay()!=null)return;
            ticks++;
            try {run(client);} catch(Throwable t){
                stage=-1;System.out.println("VOICEPLUS_PHYSICS=FAIL");t.printStackTrace();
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
            ConnectScreen.startConnecting(client.gui.screen(),client,ServerAddress.parseString(SERVER),
                new ServerData("Local QA",SERVER,ServerData.Type.OTHER),false,null);
            stage=1;ticks=0;
        }else if(stage==1&&connected&&client.level!=null){
            check(SERVER.equals(state.serverKey()),"real Fabric server context");
            check("dimension:minecraft:overworld".equals(state.worldKey()),"real Fabric dimension");
            check(state.passIncoming(),"initial policy");
            check(DistanceRuntime.physicsPresent(),"SPR present");
            check(DistanceRuntime.requested()==DistanceGain.Mode.COMFORT,"requested Comfort");
            check(SoftwareDistanceAdapter.getMode()==DistanceGain.Mode.NATIVE,"effective Native");
            stage=2;ticks=0;
        }else if(stage==2&&connected){
            var ch=channel(svc);
            if(ch==null||ch.getSpeaker()==null||ch.isClosed()||!physicsProcessed)return;
            first=ch;
            check(true,"real SVC positional UDP channel received");
            check(positionalPost,"positional playback event");
            check(physicsProcessed,"SPR processed positional source");
            runtime.tracker().applySaved(ProfileEditor.update(empty,SERVER,null,VoicePolicy.DISABLED));
            check(!runtime.session().state().passIncoming(),"disable policy active");
            stage=3;ticks=0;
        }else if(stage==3&&ticks>=40){
            check(connected,"SVC connection preserved");
            check(first.isClosed(),"original channel closed");
            var ch=channel(svc);
            check(ch==null||ch.isClosed(),"incoming packets blocked");
            runtime.tracker().applySaved(empty);
            stage=4;ticks=0;
        }else if(stage==4&&connected){
            var ch=channel(svc);
            if(ch==null||ch==first||ch.isClosed()||ch.getSpeaker()==null)return;
            check(true,"new network audio channel after restore");
            check(runtime.session().state().passIncoming(),"receive restored");
            stage=-1;
            System.out.println("VOICEPLUS_PHYSICS=PASS checks="+checks);
        }
        if(stage>0&&ticks>400)throw new AssertionError("stage timeout "+stage);
    }
}
