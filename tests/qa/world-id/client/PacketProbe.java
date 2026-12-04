package voiceplus.qa.worldid.mixin;

import voiceplus.qa.worldid.ProbeLog;

import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ClientCommonPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientboundCustomPayloadPacket.class)
public abstract class PacketProbe {
    @Inject(method="handle(Lnet/minecraft/network/protocol/common/ClientCommonPacketListener;)V",at=@At("HEAD"))
    private void observe(ClientCommonPacketListener listener, CallbackInfo ci) {
        var packet=(ClientboundCustomPayloadPacket)(Object)this;
        var channel=packet.payload().type().id().toString();
        ProbeLog.channel(channel);
    }
}
