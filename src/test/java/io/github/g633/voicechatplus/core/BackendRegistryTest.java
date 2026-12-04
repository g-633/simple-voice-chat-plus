package io.github.g633.voicechatplus.core;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Map;

public final class BackendRegistryTest {
    private static int checks;
    private static void check(boolean yes) {
        if (!yes) throw new AssertionError("registry check "+(checks+1));
        checks++;
    }
    private static byte[] bytes(String s) { return s.getBytes(StandardCharsets.UTF_8); }
    private static void reject(String text) {
        try { BackendRegistry.decode(bytes(text)); throw new AssertionError("accepted invalid registry"); }
        catch (IOException expected) { checks++; }
    }
    public static void main(String[] args) throws IOException {
        String header="voicechatplus-backends-v1\n";
        String h="a".repeat(64), b="b".repeat(64);
        String row=String.join("\t","hub","network.example:25565",h,h,b,h,"adventure","0000")+"\n";
        check(BackendRegistry.decode(bytes(header)).isEmpty());
        var m=BackendRegistry.decode(bytes(header+row));
        check(m.size()==1 && m.containsValue("group:hub"));
        check(BackendRegistry.decode(bytes(header+row+row.replace("hub","mr").replace(b,h))).size()==2);
        reject(header+row+row);
        reject(header+row+row.replace("hub","mr"));
        reject(header+row.strip());
        reject("wrong\n"+row);
        reject(header+row.replace("25565","0"));
        reject(header+row.replace("25565","65536"));
        reject(header+row.replace("25565","025565"));
        reject(header+row.replace("hub","bad/group"));
        reject(header+row.replace(b,"invalid"));
        reject(header+row.replace("0000","0012"));
        reject(header+row.replace("adventure","unknown"));
        reject(header+"x".repeat(65536));
        Path dir=Files.createTempDirectory("voiceplus-registry-test-");
        Path file=dir.resolve("registry");
        try {
            check(BackendRegistry.load(file).equals(Map.of()));
            Files.write(file,bytes(header+row));
            check(BackendRegistry.load(file).equals(m));
            Path link=dir.resolve("link");
            Files.createSymbolicLink(link,file);
            try { BackendRegistry.load(link); throw new AssertionError("accepted symlink"); }
            catch (IOException expected) { checks++; }
            Files.delete(link);
        } finally { Files.deleteIfExists(file); Files.delete(dir); }
        System.out.println("BACKEND_REGISTRY_TESTS=PASS checks="+checks);
    }
}
