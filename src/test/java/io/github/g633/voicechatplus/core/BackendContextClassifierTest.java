package io.github.g633.voicechatplus.core;

import java.util.Map;
import static io.github.g633.voicechatplus.core.BackendContextClassifier.*;

public final class BackendContextClassifierTest {
    private static int checks;
    private static void check(boolean yes) {
        checks++;
        if (!yes) throw new AssertionError("check " + checks);
    }
    private static Signature sig(String host, String header, String mode, boolean build) {
        return new Signature(host, digest("overworld"), digest("brand"),
                tabDigest(header), tabDigest("footer"), mode, false, false, false, build);
    }
    private static Observation obs(long epoch, long tick, Signature s) {
        return new Observation(epoch, tick, s, true, false);
    }
    public static void main(String[] args) {
        var hub = sig("network.example:25565", "Lobby 12", "adventure", false);
        var mr = sig("network.example:25565", "MR 99", "survival", true);
        var mp = sig("network.example:25565", "MP 99", "survival", true);
        var tz = sig("network.example:25565", "TZ 99", "survival", true);
        var mf = sig("network.example:25565", "MF 99", "survival", true);
        var c = new BackendContextClassifier(Map.of(hub,"hub",mr,"mr-group",mp,"mp-group",tz,"tz",mf,"mf"));
        check(c.result().phase() == Phase.UNKNOWN);
        check(hub.equals(sig("network.example:25565"," Lobby 300 ","adventure",false)));
        check(!mr.equals(mp));
        for (var entry : Map.of(hub,"hub",mr,"mr-group",mp,"mp-group",tz,"tz",mf,"mf").entrySet()) {
            c.invalidate();
            for (int i=1;i<STABLE_TICKS;i++) {
                var r=c.observe(obs(1,i,entry.getKey()));
                check(r.phase()==Phase.STABILIZING && r.group()==null && r.stableTicks()==i);
            }
            var r=c.observe(obs(1,STABLE_TICKS,entry.getKey()));
            check(r.phase()==Phase.CANDIDATE && entry.getValue().equals(r.group()));
            check(c.observe(obs(1,STABLE_TICKS+1,entry.getKey())).stableTicks()==STABLE_TICKS);
        }
        check(c.invalidate().group()==null);
        for(int i=1;i<=40;i++) c.observe(obs(2,i,hub));
        check(c.result().phase()==Phase.CANDIDATE);
        check(c.observe(obs(3,41,hub)).stableTicks()==1);
        check(c.observe(obs(3,41,hub)).stableTicks()==1);
        check(c.observe(obs(3,43,hub)).stableTicks()==1);
        check(c.observe(obs(3,44,mr)).stableTicks()==1);
        check(c.observe(new Observation(3,45,mr,false,false)).phase()==Phase.UNKNOWN);
        check(c.observe(new Observation(3,46,mr,true,true)).phase()==Phase.UNKNOWN);
        check(c.observe(obs(3,47,sig("other.example:25565","MR 1","survival",true))).phase()==Phase.UNKNOWN);
        check(c.observe(obs(3,48,sig("network.example:25565","Lobby 2","survival",true))).phase()==Phase.UNKNOWN);
        check(c.observe(obs(3,49,sig("network.example:25565","new header","survival",true))).phase()==Phase.UNKNOWN);
        check(c.observe(null).phase()==Phase.UNKNOWN);
        check(c.observe(obs(4,1,mr)).phase()==Phase.STABILIZING);
        check(c.observe(obs(4,2,null)).phase()==Phase.UNKNOWN);
        check(new BackendContextClassifier(Map.of()).observe(obs(1,1,hub)).phase()==Phase.UNKNOWN);
        System.out.println("BACKEND_CONTEXT_TESTS=PASS checks="+checks);
    }
}
