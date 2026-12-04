package voiceplus.qa;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.Location;
import org.bukkit.plugin.java.JavaPlugin;
import de.maxhenkel.voicechat.api.*;
import de.maxhenkel.voicechat.api.events.*;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

public final class NetworkProbe extends JavaPlugin implements VoicechatPlugin {
    private static final UUID PLAYER=UUID.fromString("af0aaa8e-da30-30be-95fa-d286dd27f41c");
    private static final UUID CHANNEL=UUID.fromString("00000000-0000-4000-8000-000000000987");
    private final AtomicBoolean started=new AtomicBoolean();
    @Override public void onEnable() {
        var service=Bukkit.getServicesManager().load(BukkitVoicechatService.class);
        if(service==null) throw new IllegalStateException("Missing SVC service");
        service.registerPlugin(this);
    }
    public String getPluginId(){return "voiceplus_dimension_qa";}
    public void registerEvents(EventRegistration r){
        r.registerEvent(PlayerConnectedEvent.class,event->{
            var conn=event.getConnection();
            var api=event.getVoicechat();
            Bukkit.getScheduler().runTaskLater(this,()->{
                if(!conn.isConnected() || Bukkit.getPlayer(PLAYER)==null || !started.compareAndSet(false,true)) return;
                var channel=api.createStaticAudioChannel(CHANNEL);
                channel.addTarget(conn);
                short[] pcm=new short[48000*60];
                for(int i=0;i<pcm.length;i++)pcm[i]=(short)(1000*Math.sin(2*Math.PI*750*i/48000));
                api.createAudioPlayer(channel,api.createEncoder(),pcm).startPlaying();
                getLogger().info("VOICEPLUS_DIMENSION_TONE_STARTED");
                schedule(World.Environment.NETHER,160);
                schedule(World.Environment.THE_END,320);
                schedule(World.Environment.NORMAL,480);
            },20L);
        });
    }
    void schedule(World.Environment env,long delay){
        Bukkit.getScheduler().runTaskLater(this,()->{
            var p=Bukkit.getPlayer(PLAYER);
            if(p==null)return;
            var w=Bukkit.getWorlds().stream().filter(x->x.getEnvironment()==env).findFirst().orElseThrow();
            var location=new Location(w,0.5,100,0.5);
            p.teleportAsync(location).thenAccept(ok->getLogger().info("VOICEPLUS_TELEPORT="+env+" success="+ok));
        },delay);
    }
}
