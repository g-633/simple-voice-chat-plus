package io.github.g633.voicechatplus.core;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import static io.github.g633.voicechatplus.core.BackendContextClassifier.*;

public final class SemanticTabTest {
    private static int checks;
    private static void check(boolean yes) {
        if (!yes) throw new AssertionError("semantic TAB check "+(checks+1));
        checks++;
    }
    private static Map<Signature,String> decode(String text) throws IOException {
        return BackendRegistry.decodeSemantic(text.getBytes(StandardCharsets.UTF_8));
    }
    private static void reject(String text) throws Exception {
        try { decode(text); throw new AssertionError("malformed semantic registry accepted"); }
        catch(IOException expected) { checks++; }
    }
    public static void main(String[] args) throws Exception {
        String header="PEPELAND\nСезон 11\n· Мир: Постройки #1 ·";
        check("Постройки #1".equals(SemanticTab.label(header)));
        check("Постройки #2".equals(SemanticTab.label(header.replace("#1","#2"))));
        check(!SemanticTab.labelDigest(header).equals(SemanticTab.labelDigest(header.replace("#1","#2"))));
        check(SemanticTab.labelDigest(header).equals(SemanticTab.labelDigest(header.replace("11","12"))));
        check("Постройки #1".equals(SemanticTab.label(" Мир:   Постройки\u00a0#1 ")));
        check("Build #2".equals(SemanticTab.label("World: Build #2")));
        for (String invalid : new String[]{"", "Мир:", "abc Мир: Постройки #1", "Мир: @abc",
                "· Мир: Хаб", "Мир: Хаб ·", "Мир: Хаб\nМир: Хаб", "Мир: Хаб\nWorld: ",
                "Мир: #123", "Мир: "+"x".repeat(81), "x".repeat(4097)+"\nМир: Хаб"}) {
            check(SemanticTab.label(invalid)==null);
        }
        check(SemanticTab.label(null)==null);
        String host="example.invalid:25565", dim=digest("dim"), brand=digest("brand");
        String prefix="voicechatplus-tab-worlds-v1\n";
        String a=String.join("\t","build/one",host,dim,brand,"Build #1","survival","0001")+"\n";
        String b=String.join("\t","build/two",host,dim,brand,"Build #2","survival","0001")+"\n";
        var known=decode(prefix+a+b);
        check(known.size()==2);
        reject(prefix+a+a);
        reject(prefix+a.replace("Build #1","Build  #1"));
        reject(prefix+a.replace("build/one","build/one/extra"));
        reject(prefix+a.stripTrailing());
        reject(prefix+a.replace("25565","025565"));
        reject("voicechatplus-backends-v1\n"+a);
        var base=new Signature(host,dim,brand,digest("header"),digest("footer"),"survival",false,false,false,true);
        var otherFooter=new Signature(host,dim,brand,digest("changed header"),digest("changed footer"),"survival",false,false,false,true);
        var sa=SemanticTab.signature(base,SemanticTab.labelDigest("World: Build #1"));
        var sb=SemanticTab.signature(otherFooter,SemanticTab.labelDigest("World: Build #2"));
        check(sa.equals(SemanticTab.signature(otherFooter,SemanticTab.labelDigest("World: Build #1"))));
        check(!sa.equals(sb));
        check("group:build/one".equals(known.get(sa)));
        check("group:build/two".equals(known.get(sb)));
        var classifier=new BackendContextClassifier(known);
        for (int i=1;i<=40;i++)
            classifier.observe(new Observation(1,i,sa,true,false));
        check("group:build/one".equals(classifier.result().group()));
        check(classifier.observe(new Observation(1,41,sb,true,false)).phase()==Phase.STABILIZING);
        check(classifier.observe(new Observation(1,42,sb,false,false)).phase()==Phase.UNKNOWN);
        check(classifier.observe(new Observation(1,43,sb,true,true)).phase()==Phase.UNKNOWN);
        var wrongMode=new Signature(host,dim,brand,sa.headerHash(),sa.footerHash(),"creative",false,true,true,true);
        check(classifier.observe(new Observation(1,44,wrongMode,true,false)).phase()==Phase.UNKNOWN);
        var e=new BackendEvidence();
        Object listener=new Object(),level=new Object(),player=new Object();
        e.tab(listener,level,player,sa.headerHash(),SemanticTab.NO_FOOTER);
        check(e.fresh(listener,level,player,sa.headerHash(),SemanticTab.NO_FOOTER));
        check(!e.fresh(listener,level,player,sb.headerHash(),SemanticTab.NO_FOOTER));
        e.invalidate();
        check(!e.fresh(listener,level,player,sa.headerHash(),SemanticTab.NO_FOOTER));
        System.out.println("SEMANTIC_TAB_TESTS=PASS checks="+checks);
    }
}
