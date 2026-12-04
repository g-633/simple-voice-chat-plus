package io.github.g633.voicechatplus.core;

import java.util.*;

/** Opt-in bounded local diagnostic snapshots. No raw TAB, address or player data. */
public final class BackendDiagnostics {
    private static final int LIMIT = 128;
    private final Set<String> seen = new HashSet<>();

    public String report(BackendContextClassifier.Observation observation,
                         BackendContextClassifier.Result result,
                         Map<BackendContextClassifier.Signature,String> registry) {
        if (observation == null || observation.signature() == null || seen.size() >= LIMIT) return null;
        var s=observation.signature();
        var comparisons=new TreeSet<String>();
        for(var entry:registry.entrySet()) {
            var expected=entry.getKey();
            if (!expected.endpoint().equals(s.endpoint())) continue;
            var mismatch=new ArrayList<String>();
            if(!expected.dimensionHash().equals(s.dimensionHash())) mismatch.add("dimension");
            if(!expected.brandHash().equals(s.brandHash())) mismatch.add("brand");
            if(!expected.headerHash().equals(s.headerHash())) mismatch.add("header");
            if(!expected.footerHash().equals(s.footerHash())) mismatch.add("footer");
            if(!expected.gameMode().equals(s.gameMode())) mismatch.add("mode");
            if(expected.invulnerable()!=s.invulnerable()) mismatch.add("invulnerable");
            if(expected.mayFly()!=s.mayFly()) mismatch.add("mayFly");
            if(expected.instantBuild()!=s.instantBuild()) mismatch.add("instantBuild");
            if(expected.mayBuild()!=s.mayBuild()) mismatch.add("mayBuild");
            comparisons.add(entry.getValue()+":"+(mismatch.isEmpty()?"match":String.join(",",mismatch)));
        }
        if(comparisons.isEmpty()) return null;
        String line="phase="+result.phase()+" group="+result.group()+" fresh="+observation.freshTab()+
                " contradictory="+observation.contradictory()+" mode="+s.gameMode()+
                " flags="+bit(s.invulnerable())+bit(s.mayFly())+bit(s.instantBuild())+bit(s.mayBuild())+
                " dimension="+s.dimensionHash()+" brand="+s.brandHash()+" header="+s.headerHash()+
                " footer="+s.footerHash()+" compare="+String.join(";",comparisons);
        return seen.add(line)?line:null;
    }
    private static String bit(boolean b){return b?"1":"0";}
}
