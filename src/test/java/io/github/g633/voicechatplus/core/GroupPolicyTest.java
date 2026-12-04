package io.github.g633.voicechatplus.core;

import java.util.Map;
import static io.github.g633.voicechatplus.core.VoicePolicy.*;

public final class GroupPolicyTest {
    private static int checks;
    private static void check(boolean yes) {
        if (!yes) throw new AssertionError("group policy check "+(checks+1));
        checks++;
    }

    public static void main(String[] args) {
        String host="network.example:25565", dim="minecraft:overworld";
        var rules=new VoiceProfiles(Map.of(host,new VoiceProfiles.ServerProfile(NORMAL,Map.of(
                "dimension:"+dim,MIC_MUTED,"group:hub",DISABLED,"group:mr-group",NORMAL))));
        check(rules.resolveContext(host,dim,"group:hub")==DISABLED);
        check(rules.resolveContext(host,dim,"group:mr-group")==NORMAL);
        check(rules.resolveContext(host,dim,"group:mp-group")==MIC_MUTED);
        check(rules.resolveContext(host,dim,null)==DISABLED);
        check(rules.resolveContext(host,null,null)==DISABLED);
        check(rules.resolveContext("unrelated.example:25565",dim,null)==NORMAL);
        var s=new ProfileSession(rules);
        var t=new ContextTracker(rules,s);
        Object token=new Object(), stale=new Object();
        t.join(token,host);
        t.dimension(token,dim);
        check(s.state().policy()==DISABLED);
        check(s.state().worldKey()==null);
        t.context(token,dim,"group:mr-group");
        check(s.state().policy()==NORMAL);
        check(s.state().worldKey().equals("group:mr-group"));
        long epoch=s.state().playbackEpoch();
        t.boundary(stale);
        check(s.state().acceptsPlayback(epoch));
        t.boundary(token);
        check(s.state().policy()==DISABLED);
        check(!s.state().passOutgoing() && !s.state().passIncoming());
        check(!s.state().acceptsPlayback(epoch));
        t.dimension(token,dim);
        check(s.state().policy()==DISABLED);
        t.context(stale,dim,"group:mr-group");
        check(s.state().policy()==DISABLED);
        t.context(token,dim,"group:hub");
        check(s.state().worldKey().equals("group:hub"));
        check(s.state().policy()==DISABLED);
        t.context(token,dim,"group:mr-group");
        check(s.state().passOutgoing() && s.state().passIncoming());
        check(!s.state().allowTransmit(true,false));
        check(!s.state().allowReceive(true));
        var muteGroup=ProfileEditor.update(rules,host,"group:mr-group",MIC_MUTED);
        t.applySaved(muteGroup);
        check(s.state().policy()==MIC_MUTED);
        check(s.state().passIncoming());
        s.replaceProfiles(rules);
        check(s.state().policy()==NORMAL);
        t.applySaved(rules);
        t.context(token,dim,"group:mp-group");
        check(s.state().policy()==MIC_MUTED);
        var opaque=ProfileEditor.update(rules,host,"legacy-opaque",DISABLED);
        t.applySaved(opaque);
        check(s.state().worldKey()==null && s.state().policy()==DISABLED);
        t.applySaved(rules);
        check(s.state().policy()==MIC_MUTED);
        t.disconnect(token);
        check(!s.state().connected());
        t.context(token,dim,"group:mr-group");
        check(!s.state().connected());

        var noReceiveBlock=new VoiceProfiles(Map.of(host,new VoiceProfiles.ServerProfile(NORMAL,Map.of("group:hub",MIC_MUTED))));
        var s2=new ProfileSession(noReceiveBlock);
        var t2=new ContextTracker(noReceiveBlock,s2);
        t2.join(token,host);
        t2.context(token,dim,"group:mr-group");
        long old=s2.state().playbackEpoch();
        check(s2.state().passIncoming());
        t2.boundary(token);
        check(s2.state().passIncoming() && !s2.state().passOutgoing());
        check(!s2.state().acceptsPlayback(old));
        check(s2.state().acceptsPlayback(s2.state().playbackEpoch()));
        t2.context(token,dim,"group:mr-group");
        check(s2.state().passOutgoing());
        old=s2.state().playbackEpoch();
        t2.context(token,dim,null);
        check(!s2.state().passOutgoing() && s2.state().passIncoming());
        check(!s2.state().acceptsPlayback(old));
        t2.context(token,dim,"group:mr-group");
        old=s2.state().playbackEpoch();
        t2.boundaryCurrent();
        check(!s2.state().passOutgoing() && s2.state().passIncoming());
        check(!s2.state().acceptsPlayback(old));
        t2.applySaved(new VoiceProfiles(Map.of()));
        old=s2.state().playbackEpoch();
        t2.boundary(token);
        check(s2.state().passOutgoing() && s2.state().acceptsPlayback(old));
        System.out.println("GROUP_POLICY_TESTS=PASS checks="+checks);
    }
}
