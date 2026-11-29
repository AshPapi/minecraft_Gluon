package net.ashpapi.gluon.mixin.client;

import net.ashpapi.gluon.client.occlusion.GluonOcclusionEngine;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.core.SectionPos;
import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ClientChunkCache.class, priority = 1500)
public abstract class ClientChunkCacheOcclusionMixin {

    @Inject(method = "replaceWithPacketData", at = @At("RETURN"))
    private void gluon$onReplaceChunkPacket(
            int x,
            int z,
            ClientboundLevelChunkPacketData packetData,
            CallbackInfoReturnable<LevelChunk> cir
    ) {
        GluonOcclusionEngine.invalidateLoadedChunkSections(cir.getReturnValue());
    }

    @Inject(method = "drop", at = @At("HEAD"))
    private void gluon$invalidateOcclusionOnChunkDrop(ChunkPos pos, CallbackInfo ci) {
        if (pos != null) {
            GluonOcclusionEngine.onClientBlockOrChunkChange();
            GluonOcclusionEngine.onClientLightChange();
        }
    }

    @Inject(method = "onLightUpdate", at = @At("RETURN"))
    private void gluon$invalidateParticleLightOnUpdate(LightLayer type, SectionPos pos, CallbackInfo ci) {
        GluonOcclusionEngine.onClientLightChange();
    }
}
