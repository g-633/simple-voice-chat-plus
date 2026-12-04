package io.github.g633.voicechatplus.core;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Map;
import static io.github.g633.voicechatplus.core.BackendContextClassifier.Phase.*;
import static io.github.g633.voicechatplus.core.VoicePolicy.*;

public final class WorldIdContextTest {
    private static int checks;
    private static final String HOST="network.example:25565", OTHER="other.example:25565";
    private static final String A="group:build/one", B="group:build/two";
    private static final String HEADER="voicechatplus-world-ids-v1\n";
    private static void check(boolean yes) {
        if(!yes) throw new AssertionError("world ID check "+(checks+1));
        checks++;
    }
    private static Map<WorldIdRegistry.Key,String> decode(String value) throws IOException {
        return WorldIdRegistry.decode(value.getBytes(StandardCharsets.UTF_8));
    }
    private static void reject(String value) throws Exception {
        try {decode(value);throw new AssertionError("accepted malformed registry");}
        catch(IOException expected){checks++;}
    }
    public static void main(String[] args) throws Exception {
        String row=HOST+"\t-10\tbuild/one\n";
        String valid=HEADER+row+HOST+"\t20\tbuild/two\n"+OTHER+"\t-10\thub\n";
        var known=decode(valid);
        check(known.size()==3 && A.equals(known.get(new WorldIdRegistry.Key(HOST,-10))));
        check(B.equals(known.get(new WorldIdRegistry.Key(HOST,20))));
        check("group:hub".equals(known.get(new WorldIdRegistry.Key(OTHER,-10))));
        check(decode(HEADER).isEmpty());
        reject("wrong\n"+row);
        reject(valid.stripTrailing());
        reject(valid+"\n");
        reject(HEADER+row+row);
        reject(HEADER+row+HOST+"\t-11\tbuild/one\n");
        for(String id:new String[]{"01","-0","+1","2147483648","-2147483649","a"," 1","1 "})
            reject(HEADER+HOST+"\t"+id+"\thub\n");
        for(String key:new String[]{"","Group","a/b/c","a/","/b","../a","a b","group:x"})
            reject(HEADER+HOST+"\t1\t"+key+"\n");
        for(String endpoint:new String[]{"network.example","network.example:0","network.example:025565","network.example:65536","Network.example:25565"})
            reject(HEADER+endpoint+"\t1\thub\n");
        check(decode(HEADER+HOST+"\t-2147483648\thub\n"+HOST+"\t2147483647\tend\n").size()==2);
        var tmp=Files.createTempDirectory("worldid-test-");
        try {
            check(WorldIdRegistry.load(tmp.resolve("missing")).isEmpty());
            Path p=tmp.resolve("registry");
            Files.writeString(p,valid);
            check(WorldIdRegistry.load(p).equals(known));
            Path link=tmp.resolve("link");
            Files.createSymbolicLink(link,p);
            try {WorldIdRegistry.load(link);throw new AssertionError("symlink accepted");}
            catch(IOException expected){checks++;}
            Files.write(p,new byte[16385]);
            try {WorldIdRegistry.load(p);throw new AssertionError("oversize accepted");}
            catch(IOException expected){checks++;}
        } finally {
            Files.deleteIfExists(tmp.resolve("link"));
            Files.deleteIfExists(tmp.resolve("registry"));
            Files.delete(tmp);
        }
        var c=new WorldIdContext(known);
        Object conn=new Object(),level=new Object(),player=new Object(),newLevel=new Object();
        check(c.observe(conn,level,player,HOST,0,false).phase()==UNKNOWN);
        check(!c.hasEvidence());
        check(c.receive(conn,level,player,HOST,-10));
        for(int i=1;i<=39;i++) {
            check(c.observe(conn,level,player,HOST,i,false).phase()==STABILIZING);
            check(c.currentGroup(conn,level,player,HOST)==null);
            check(!c.receive(conn,level,player,HOST,-10));
        }
        check(c.observe(conn,level,player,HOST,40,false).phase()==CANDIDATE);
        check(A.equals(c.currentGroup(conn,level,player,HOST)));
        check(c.currentGroup(conn,newLevel,player,HOST)==null);
        check(c.currentGroup(conn,level,player,OTHER)==null);
        check(c.observe(conn,level,player,HOST,42,false).stableTicks()==1);
        check(c.observe(conn,level,player,HOST,42,false).stableTicks()==1);
        check(c.observe(conn,level,player,HOST,43,true).phase()==UNKNOWN);
        check(c.hasEvidence());
        check(c.observe(conn,level,player,HOST,44,false).phase()==UNKNOWN);
        check(c.contradicted());
        check(!c.receive(conn,level,player,HOST,-10));
        check(c.observe(conn,level,player,HOST,45,false).phase()==UNKNOWN);
        check(c.receive(conn,level,player,HOST,999));
        check(!c.contradicted());
        check(c.observe(conn,level,player,HOST,45,false).phase()==UNKNOWN && c.hasEvidence());
        check(c.receive(conn,level,player,HOST,20));
        for(int i=46;i<86;i++) c.observe(conn,level,player,HOST,i,false);
        check(B.equals(c.currentGroup(conn,level,player,HOST)));
        check(c.observe(conn,newLevel,player,HOST,86,false).phase()==UNKNOWN && !c.hasEvidence());
        check(c.receive(conn,newLevel,player,OTHER,-10));
        for(int i=87;i<127;i++) c.observe(conn,newLevel,player,OTHER,i,false);
        check("group:hub".equals(c.currentGroup(conn,newLevel,player,OTHER)));
        c.invalidate();
        check(!c.hasEvidence() && c.currentGroup(conn,newLevel,player,OTHER)==null);
        check(!c.receive(null,null,null,null,-10));
        check(!c.hasEvidence());
        String dim="minecraft:overworld";
        var rules=new VoiceProfiles(Map.of(HOST,new VoiceProfiles.ServerProfile(NORMAL,Map.of(
            "dimension:"+dim,MIC_MUTED,"group:build",NORMAL,A,DISABLED))));
        check(rules.resolveContext(HOST,dim,A)==DISABLED);
        check(rules.resolveContext(HOST,dim,B)==NORMAL);
        check(rules.resolveContext(HOST,dim,"group:build")==DISABLED);
        check(rules.resolveContext(HOST,dim,null)==DISABLED);
        check(rules.resolveContext(HOST,dim,"group:hub")==MIC_MUTED);
        var inherited=ProfileEditor.update(rules,HOST,"group:build",MIC_MUTED);
        check(inherited.resolveContext(HOST,dim,B)==MIC_MUTED);
        inherited=ProfileEditor.update(inherited,HOST,B,NORMAL);
        check(inherited.resolveContext(HOST,dim,B)==NORMAL);
        check(inherited.resolveContext(HOST,dim,"group:build")==DISABLED);
        var session=new ProfileSession(inherited);
        var tracker=new ContextTracker(inherited,session);
        tracker.join(conn,HOST);
        tracker.context(conn,dim,B);
        check(session.state().passOutgoing());
        long epoch=session.state().playbackEpoch();
        tracker.boundaryCurrent();
        check(!session.state().passOutgoing() && !session.state().acceptsPlayback(epoch));
        tracker.context(conn,dim,"group:build");
        check(!session.state().passOutgoing());
        tracker.context(conn,dim,B);
        check(session.state().passOutgoing() && !session.state().allowTransmit(true,false));
        tracker.context(conn,dim,A);
        check(!session.state().passIncoming());
        tracker.context(conn,dim,null);
        check(!session.state().passIncoming());
        var unknown=new BackendContextClassifier.Result(UNKNOWN,null,0);
        var stable=new BackendContextClassifier.Result(CANDIDATE,A,40);
        var coarse=new BackendContextClassifier.Result(CANDIDATE,"group:build",40);
        var stabilizing=new BackendContextClassifier.Result(STABILIZING,null,39);
        check(ContextProviderChoice.select(true,unknown,coarse)==unknown);
        check(ContextProviderChoice.select(true,stabilizing,coarse)==stabilizing);
        check(ContextProviderChoice.select(true,stable,coarse)==stable);
        check(ContextProviderChoice.select(false,stable,coarse)==coarse);
        check(ContextProviderChoice.select(false,unknown,coarse)==coarse);
        check(ContextProviderChoice.select(false,true,stable,unknown,coarse)==unknown);
        check(ContextProviderChoice.select(false,true,unknown,stable,coarse)==stable);
        check(ContextProviderChoice.select(true,true,unknown,stable,coarse)==unknown);
        check(ContextProviderChoice.select(false,false,stable,unknown,coarse)==coarse);
        check(!ContextProviderChoice.contradictory("group:build",A));
        check(!ContextProviderChoice.contradictory(A,"group:build"));
        check(!ContextProviderChoice.contradictory(A,A));
        check(!ContextProviderChoice.contradictory(A,null));
        check(!ContextProviderChoice.contradictory(null,coarse.group()));
        check(ContextProviderChoice.contradictory(A,B));
        check(ContextProviderChoice.contradictory(A,"group:hub"));
        check(ContextProviderChoice.contradictory("group:hub","group:build"));
        System.out.println("WORLD_ID_CONTEXT_TESTS=PASS checks="+checks);
    }
}
