package voiceplus.qa.worldid;

import java.util.HashSet;
import java.util.Set;

/** QA-only observation; no packet content, player names, addresses or network sends. */
public final class ProbeLog {
    private static final Set<String> channels=new HashSet<>();
    private static int ids;
    private static final System.Logger LOG=System.getLogger("voiceplus-worldid-qa");
    public static synchronized void channel(String id) {
        if(channels.size()<128 && id.matches("[a-z0-9_.-]{1,64}:[a-z0-9_./-]{1,128}") && channels.add(id))
            LOG.log(System.Logger.Level.INFO,"VOICEPLUS_WORLDID_CHANNEL "+id);
    }
    public static synchronized void level(int id) {
        if(ids<128) {
            ids++;
            LOG.log(System.Logger.Level.INFO,"VOICEPLUS_WORLDID_XAERO_LEVEL "+id);
        }
    }
}
