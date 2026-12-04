package io.github.g633.voicechatplus.core;

public final class BackendEvidenceTest {
    private static int checks;
    private static void check(boolean yes) {
        if (!yes) throw new AssertionError("evidence check " + (checks + 1));
        checks++;
    }

    public static void main(String[] args) {
        var e = new BackendEvidence();
        Object c = new Object(), w = new Object(), p = new Object();
        Object c2 = new Object(), w2 = new Object(), p2 = new Object();
        String h = BackendContextClassifier.tabDigest("header 12");
        String f = BackendContextClassifier.tabDigest("footer");
        check(!e.fresh(c,w,p,h,f));
        e.context(c,w,p);
        long ep = e.epoch();
        check(ep>0 && !e.fresh(c,w,p,h,f));
        e.tab(c,w,p,h,f);
        check(e.epoch()==ep && e.fresh(c,w,p,h,f));
        e.context(c,w,p);
        check(e.epoch()==ep && e.fresh(c,w,p,h,f));
        check(!e.fresh(c,w,p,"different",f));
        check(!e.fresh(c,w,p,h,"different"));
        check(!e.fresh(c2,w,p,h,f));
        check(!e.fresh(c,w2,p,h,f));
        check(!e.fresh(c,w,p2,h,f));
        e.context(c,w2,p);
        check(e.epoch()>ep && !e.fresh(c,w2,p,h,f));
        e.context(c,w,p);
        check(!e.fresh(c,w,p,h,f));
        e.tab(c,w,p,h,f);
        ep=e.epoch();
        e.invalidate();
        check(e.epoch()>ep && !e.fresh(c,w,p,h,f));
        e.context(c,w,p);
        check(!e.fresh(c,w,p,h,f));
        e.tab(c,w,p,h,f);
        check(e.fresh(c,w,p,h,f));
        e.tab(null,w,p,h,f);
        check(!e.fresh(null,w,p,h,f));
        e.tab(c,null,p,h,f);
        check(!e.fresh(c,null,p,h,f));
        e.tab(c,w,null,h,f);
        check(!e.fresh(c,w,null,h,f));
        e.tab(c,w,p,h,f);
        e.context(null,null,null);
        ep=e.epoch();
        e.context(null,null,null);
        check(e.epoch()==ep && !e.fresh(c,w,p,h,f));
        System.out.println("BACKEND_EVIDENCE_TESTS=PASS checks="+checks);
    }
}
