package voiceplus.qa.worldidsmoke;
import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ClientCommonPacketListener;
import net.minecraft.network.protocol.common.custom.BrandPayload;
public final class Smoke implements ClientModInitializer {
    private boolean ran;
    @Override public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if(ran || !client.isGameLoadFinished()) return;
            ran=true;
            try {
                var calls=new AtomicInteger();
                var listener=(ClientCommonPacketListener) Proxy.newProxyInstance(
                    ClientCommonPacketListener.class.getClassLoader(),
                    new Class<?>[]{ClientCommonPacketListener.class},(proxy,method,args)->{
                        if(method.getName().equals("handleCustomPayload")) calls.incrementAndGet();
                        return null;
                    });
                new ClientboundCustomPayloadPacket(new BrandPayload("local-qa")).handle(listener);
                if(calls.get()!=1) throw new AssertionError("Synthetic listener dispatch");
                Class.forName("xaero.map.message.LevelMapPropertiesConsumer");
                System.out.println("WORLDID_SMOKE=PASS");
            } catch(Throwable failure) {
                System.out.println("WORLDID_SMOKE=FAIL");
                failure.printStackTrace();
            }
        });
    }
}
