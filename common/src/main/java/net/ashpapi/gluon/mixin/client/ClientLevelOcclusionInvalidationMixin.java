package net.ashpapi.gluon.mixin.client;

import net.ashpapi.gluon.client.occlusion.GluonOcclusionEngine;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ClientLevel.class, priority = 1500)
public abstract class ClientLevelOcclusionInvalidationMixin {

    @Inject(
        method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z",
        at = @At("RETURN")
    )
    private void gluon$onSetBlock(
            BlockPos pos,
            BlockState state,
            int flags,
            int recursionLeft,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (cir.getReturnValueZ()) {
            GluonOcclusionEngine.invalidateBlockSectionAt((ClientLevel) (Object) this, pos);
        }
    }

    @Inject(method = "setServerVerifiedBlockState", at = @At("RETURN"))
    private void gluon$onServerVerifiedBlock(BlockPos pos, BlockState state, int flags, CallbackInfo ci) {
        GluonOcclusionEngine.invalidateBlockSectionAt((ClientLevel) (Object) this, pos);
    }

    @Inject(method = "setSectionDirtyWithNeighbors", at = @At("RETURN"))
    private void gluon$onSectionDirtyWithNeighbors(int sectionX, int sectionY, int sectionZ, CallbackInfo ci) {
        GluonOcclusionEngine.invalidateSectionCoords((ClientLevel) (Object) this, sectionX, sectionY, sectionZ);
    }

    @Inject(method = "setSectionRangeDirty", at = @At("RETURN"))
    private void gluon$onSectionRangeDirty(
            int minY,
            int minX,
            int minZ,
            int maxX,
            int maxY,
            int maxZ,
            CallbackInfo ci
    ) {
        GluonOcclusionEngine.onClientLightChange();
    }

    @Inject(method = "unload", at = @At("RETURN"))
    private void gluon$invalidateOcclusionOnChunkUnload(LevelChunk chunk, CallbackInfo ci) {
        GluonOcclusionEngine.invalidateLoadedChunkSections(chunk);
    }
}
