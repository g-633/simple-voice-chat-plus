package voiceplus.qa;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import de.maxhenkel.voicechat.api.*;
import de.maxhenkel.voicechat.api.events.*;
import java.util.UUID;

public final class NetworkProbe extends JavaPlugin implements VoicechatPlugin {
    private static final UUID CHANNEL=UUID.fromString("00000000-0000-4000-8000-000000000987");
    @Override public void onEnable() {
        var service=Bukkit.getServicesManager().load(BukkitVoicechatService.class);
        if(service==null) throw new IllegalStateException("Missing SVC service");
        service.registerPlugin(this);
    }
    public String getPluginId(){return "voiceplus_network_qa";}
    public void registerEvents(EventRegistration r){
        r.registerEvent(PlayerConnectedEvent.class,event->{
            var conn=event.getConnection();
            var api=event.getVoicechat();
            Bukkit.getScheduler().runTaskLater(this,()->{
                if(!conn.isConnected()) return;
                var playerEntity=Bukkit.getPlayer(java.util.UUID.fromString("af0aaa8e-da30-30be-95fa-d286dd27f41c"));
                if(playerEntity==null)return;
                var pos=playerEntity.getLocation();
                var channel=api.createLocationalAudioChannel(CHANNEL,conn.getPlayer().getServerLevel(),
                    api.createPosition(pos.getX()+4,pos.getY()+1,pos.getZ()));
                channel.setDistance(48);
                short[] pcm=new short[48000*60];
                for(int i=0;i<pcm.length;i++)pcm[i]=(short)(1000*Math.sin(2*Math.PI*750*i/48000));
                var player=api.createAudioPlayer(channel,api.createEncoder(),pcm);
                player.startPlaying();
                getLogger().info("VOICEPLUS_NETWORK_TONE_STARTED");
            },20L);
        });
    }
}
