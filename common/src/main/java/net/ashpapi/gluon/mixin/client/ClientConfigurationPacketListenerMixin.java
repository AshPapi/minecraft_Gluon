package net.ashpapi.gluon.mixin.client;

import net.ashpapi.gluon.client.GluonClientCaches;
import net.ashpapi.gluon.config.GluonConfig;
import net.minecraft.client.multiplayer.ClientConfigurationPacketListenerImpl;
import net.minecraft.network.protocol.configuration.ClientboundFinishConfigurationPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ClientConfigurationPacketListenerImpl.class, priority = 1500)
public abstract class ClientConfigurationPacketListenerMixin {

    @Inject(method = "handleConfigurationFinished", at = @At("RETURN"))
    private void gluon$invalidateEncoderCacheAfterConfig(ClientboundFinishConfigurationPacket packet, CallbackInfo ci) {
        if (GluonConfig.modernFix()) {
            GluonClientCaches.invalidateEncoderCache();
        }
    }
}
