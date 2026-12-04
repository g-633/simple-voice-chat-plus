package io.github.g633.voicechatplus.core;

import java.util.Map;
import static io.github.g633.voicechatplus.core.BackendContextClassifier.*;

public final class BackendDiagnosticsTest {
    private static int checks;
    private static void check(boolean yes) {
        if(!yes) throw new AssertionError("diagnostic check "+(checks+1));
        checks++;
    }
    public static void main(String[] args) {
        String host="private.example:25565", a=digest("a"),b=digest("b");
        var expected=new Signature(host,a,a,a,a,"survival",false,false,false,true);
        var actual=new Signature(host,a,a,b,a,"adventure",false,true,false,false);
        var registry=Map.of(expected,"group:mp-group");
        var diagnostics=new BackendDiagnostics();
        var unknown=new Result(Phase.UNKNOWN,null,0);
        var sample=new Observation(1,1,actual,true,false);
        String report=diagnostics.report(sample,unknown,registry);
        check(report!=null && report.contains("group:mp-group:header,mode,mayFly,mayBuild"));
        check(report.contains("fresh=true") && report.contains("flags=0100"));
        check(!report.contains(host));
        check(diagnostics.report(sample,unknown,registry)==null);
        check(diagnostics.report(new Observation(1,2,actual,false,false),unknown,registry).contains("fresh=false"));
        check(diagnostics.report(new Observation(2,1,expected,true,false),new Result(Phase.CANDIDATE,"group:mp-group",40),registry).contains("group:mp-group:match"));
        check(diagnostics.report(null,unknown,registry)==null);
        check(diagnostics.report(sample,unknown,Map.of())==null);
        var cap=new BackendDiagnostics();
        for(int i=0;i<128;i++) {
            var s=new Signature(host,a,a,digest(Integer.toString(i)),a,"survival",false,false,false,true);
            check(cap.report(new Observation(1,i,s,true,false),unknown,registry)!=null);
        }
        check(cap.report(sample,unknown,registry)==null);
        System.out.println("BACKEND_DIAGNOSTICS_TESTS=PASS checks="+checks);
    }
}
