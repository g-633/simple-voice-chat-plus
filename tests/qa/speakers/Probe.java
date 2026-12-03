package voiceplus.qa;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import de.maxhenkel.voicechat.voice.client.SoundManager;
import de.maxhenkel.voicechat.voice.client.speaker.*;
import io.github.g633.voicechatplus.RuntimeState;
import io.github.g633.voicechatplus.core.*;
import io.github.g633.voicechatplus.integration.*;
import net.minecraft.world.phys.Vec3;
import java.util.*;
import java.util.concurrent.*;
import java.lang.reflect.Field;
import static org.lwjgl.openal.AL10.*;

public final class Probe implements ClientModInitializer {
    int stage, checks;
    SoundManager manager;
    ALSpeakerBase[] speakers;
    final Object token = new Object();
    final String server = "example.invalid:25565";
    final VoiceProfiles empty = new VoiceProfiles(Map.of());
    final short[] pcm = new short[960];

    void check(boolean value, String label) {
        if (!value) throw new AssertionError(label);
        checks++;
        System.out.println("VOICEPLUS_SPEAKER_CHECK="+label);
    }

    record Sample(int queued,float gain,int error){}
    Sample sample(ALSpeakerBase speaker) throws Exception {
        Field sf=ALSpeakerBase.class.getDeclaredField("source");
        Field ef=ALSpeakerBase.class.getDeclaredField("executor");
        sf.setAccessible(true); ef.setAccessible(true);
        var future=new CompletableFuture<Sample>();
        manager.runInContext((Executor)ef.get(speaker),()->{
            try {
                int source=sf.getInt(speaker);
                future.complete(new Sample(alGetSourcei(source,AL_BUFFERS_QUEUED),
                    alGetSourcef(source,AL_GAIN),alGetError()));
            } catch(Throwable t){future.completeExceptionally(t);}
        });
        return future.get(2,TimeUnit.SECONDS);
    }

    void play(ALSpeakerBase speaker, boolean positional) {
        speaker.play(pcm,.5f,positional?new Vec3(0,0,-24):null,null,48);
    }

    public void onInitializeClient() {
        for(int i=0;i<pcm.length;i++) pcm[i]=(short)(1000*Math.sin(2*Math.PI*750*i/48000));
        ClientTickEvents.END_CLIENT_TICK.register(client->{
            if(stage!=0 || !client.isGameLoadFinished() || client.gui.overlay()!=null)return;
            stage=1;
            try {run();} catch(Throwable t){
                System.out.println("VOICEPLUS_SPEAKERS=FAIL"); t.printStackTrace();
            } finally {
                RuntimeState.instance().tracker().applySaved(empty);
                RuntimeState.instance().tracker().disconnect(token);
                if(manager!=null) manager.close();
            }
        });
    }
    void run() throws Exception {
        var tracker=RuntimeState.instance().tracker();
        tracker.join(token,server);
        tracker.dimension(token,"minecraft:overworld");
        check(!DistanceRuntime.physicsPresent(),"clean SVC");
        manager=SoundManager.create();
        speakers=new ALSpeakerBase[]{
            new ALSpeaker(manager,48000,960,UUID.randomUUID()),
            new MonoALSpeaker(manager,48000,960,UUID.randomUUID()),
            new FakeALSpeaker(manager,48000,960,UUID.randomUUID())};
        for(var speaker:speakers){
            manager.trackSpeaker(speaker);
            speaker.open();
            String name=speaker.getClass().getSimpleName();
            SoftwareDistanceAdapter.setMode(DistanceGain.Mode.NATIVE);
            play(speaker,true);
            var baseline=sample(speaker);
            check(baseline.queued()>0 && baseline.error()==0,name+" native queue");
            SoftwareDistanceAdapter.setMode(DistanceGain.Mode.COMFORT);
            play(speaker,true);
            var comfort=sample(speaker);
            System.out.println("VOICEPLUS_GAIN="+name+" native="+baseline.gain()+" comfort="+comfort.gain());
            check(comfort.gain()>baseline.gain() && comfort.error()==0,name+" comfort gain");
            play(speaker,false);
            var group=sample(speaker);
            check(Math.abs(group.gain()-.5f)<.00001 && group.error()==0,name+" static gain");
            tracker.applySaved(ProfileEditor.update(empty,server,null,VoicePolicy.DISABLED));
            ((PlaybackGate.Source)speaker).voicechatplus$requestFlush(PlaybackGate.state().playbackEpoch());
            var blocked=sample(speaker);
            check(blocked.queued()==0 && blocked.error()==0,name+" drain");
            play(speaker,false);
            check(sample(speaker).queued()==0,name+" blocked local playback");
            tracker.applySaved(empty);
            play(speaker,false);
            var resumed=sample(speaker);
            check(resumed.queued()>0 && resumed.error()==0,name+" resumed playback");
        }
        SoftwareDistanceAdapter.setMode(DistanceGain.Mode.NATIVE);
        System.out.println("VOICEPLUS_SPEAKERS=PASS checks="+checks);
    }
}
