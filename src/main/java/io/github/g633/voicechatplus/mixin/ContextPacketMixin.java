package io.github.g633.voicechatplus.mixin;

import io.github.g633.voicechatplus.integration.BackendEvidenceAdapter;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.network.protocol.game.ClientboundStartConfigurationPacket;
import net.minecraft.network.protocol.game.ClientboundTabListPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
abstract class ContextPacketMixin {
    private static final String THREAD_CHECK = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/network/PacketProcessor;)V";

    @Inject(method = "handleLogin", at = @At(value = "INVOKE", target = THREAD_CHECK, shift = At.Shift.AFTER))
    private void voicechatplus$login(ClientboundLoginPacket packet, CallbackInfo ci) {
        BackendEvidenceAdapter.boundary();
    }

    @Inject(method = "handleRespawn", at = @At(value = "INVOKE", target = THREAD_CHECK, shift = At.Shift.AFTER))
    private void voicechatplus$respawn(ClientboundRespawnPacket packet, CallbackInfo ci) {
        BackendEvidenceAdapter.boundary();
    }

    @Inject(method = "handleConfigurationStart", at = @At(value = "INVOKE", target = THREAD_CHECK, shift = At.Shift.AFTER))
    private void voicechatplus$configuration(ClientboundStartConfigurationPacket packet, CallbackInfo ci) {
        BackendEvidenceAdapter.boundary();
    }

    @Inject(method = "handleTabListCustomisation", at = @At("TAIL"))
    private void voicechatplus$tab(ClientboundTabListPacket packet, CallbackInfo ci) {
        BackendEvidenceAdapter.tab((ClientPacketListener)(Object)this, packet.header(), packet.footer());
    }
}
