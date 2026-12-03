package voiceplus.qa;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.events.*;
import io.github.g633.voicechatplus.integration.*;
import io.github.g633.voicechatplus.core.DistanceGain;
import de.maxhenkel.voicechat.voice.client.ClientManager;
import static org.lwjgl.openal.AL10.*;
import static org.lwjgl.openal.EXTEfx.*;
import java.util.UUID;

public final class Probe implements ClientModInitializer, VoicechatPlugin {
    static final UUID CHANNEL=UUID.fromString("00000000-0000-4000-8000-000000000987");
    static final String SERVER="127.0.0.1:25575";
    record Sample(DistanceGain.Mode mode, float gain, float ref, float range,
                  float rolloff, float air, double distance, int model, int error) {}
    static volatile Sample sample;
    int stage,ticks,checks;
    Sample baseline;
    void check(boolean b,String label) {
        if(!b)throw new AssertionError(label);
        checks++; System.out.println("VOICEPLUS_CURVE_CHECK="+label);
    }
    public String getPluginId(){return "voiceplus_curve_qa";}
    public void registerEvents(EventRegistration r){
        r.registerEvent(OpenALSoundEvent.Post.class,event->{
            if(!CHANNEL.equals(event.getChannelId())||event.getPosition()==null)return;
            int source=event.getSource();
            float[] a=new float[3], b=new float[3];
            alGetSourcefv(source,AL_POSITION,a);
            alGetListenerfv(AL_POSITION,b);
            double x=(double)a[0]-b[0],y=(double)a[1]-b[1],z=(double)a[2]-b[2];
            sample=new Sample(SoftwareDistanceAdapter.getMode(),alGetSourcef(source,AL_GAIN),
                alGetSourcef(source,AL_REFERENCE_DISTANCE),alGetSourcef(source,AL_MAX_DISTANCE),
                alGetSourcef(source,AL_ROLLOFF_FACTOR),alGetSourcef(source,AL_AIR_ABSORPTION_FACTOR),
                Math.sqrt(x*x+y*y+z*z),alGetInteger(AL_DISTANCE_MODEL),alGetError());
        });
    }
    public void onInitializeClient(){
        ClientTickEvents.END_CLIENT_TICK.register(client->{
            if(stage<0||!client.isGameLoadFinished()||client.gui.overlay()!=null)return;
            ticks++;
            try {run(client);} catch(Throwable t){
                SoftwareDistanceAdapter.setMode(DistanceGain.Mode.NATIVE);
                stage=-1;System.out.println("VOICEPLUS_CURVE=FAIL");t.printStackTrace();
            }
        });
    }
    void run(Minecraft client) {
        var svc=ClientManager.getClient();
        boolean connected=svc!=null&&svc.getConnection()!=null&&svc.getConnection().isConnected();
        var current=sample;
        if(stage==0){
            if(client.gui.screen()==null)return;
            ConnectScreen.startConnecting(client.gui.screen(),client,ServerAddress.parseString(SERVER),
                new ServerData("Local QA",SERVER,ServerData.Type.OTHER),false,null);
            stage=1;ticks=0;
        }else if(stage==1&&connected&&current!=null&&ticks>80){
            check(DistanceRuntime.physicsPresent(),"SPR present");
            check(DistanceRuntime.requested()==DistanceGain.Mode.COMFORT,"requested Comfort");
            check(current.mode()==DistanceGain.Mode.NATIVE,"default fallback");
            check(current.error()==0 && current.gain()>0,"native source valid");
            baseline=current;
            System.out.println("VOICEPLUS_CURVE_NATIVE="+baseline);
            SoftwareDistanceAdapter.setMode(DistanceGain.Mode.COMFORT); // QA-only override
            stage=2;ticks=0;
        }else if(stage==2&&current!=null&&current.mode()==DistanceGain.Mode.COMFORT&&ticks>40){
            System.out.println("VOICEPLUS_CURVE_COMFORT="+current);
            check(current.error()==0,"Comfort no AL error");
            check(current.ref()==baseline.ref()&&current.range()==baseline.range()
                &&current.rolloff()==baseline.rolloff()&&current.air()==baseline.air()
                &&current.model()==baseline.model(),"SPR source parameters preserved");
            check(current.gain()>0,"Comfort source valid");
            SoftwareDistanceAdapter.setMode(DistanceGain.Mode.LOCAL);
            stage=3;ticks=0;
        }else if(stage==3&&current!=null&&current.mode()==DistanceGain.Mode.LOCAL&&ticks>40){
            System.out.println("VOICEPLUS_CURVE_LOCAL="+current);
            check(current.error()==0,"Local no AL error");
            check(current.ref()==baseline.ref()&&current.range()==baseline.range()
                &&current.rolloff()==baseline.rolloff()&&current.air()==baseline.air()
                &&current.model()==baseline.model(),"Local source parameters preserved");
            SoftwareDistanceAdapter.setMode(DistanceGain.Mode.NATIVE);
            stage=4;ticks=0;
        }else if(stage==4&&current!=null&&current.mode()==DistanceGain.Mode.NATIVE&&ticks>40){
            System.out.println("VOICEPLUS_CURVE_RESTORED="+current);
            check(current.error()==0,"restored no AL error");
            check(connected,"connection preserved");
            stage=-1;System.out.println("VOICEPLUS_CURVE=PASS checks="+checks);
        }
        if(stage>0&&ticks>500)throw new AssertionError("stage timeout "+stage);
    }
}
