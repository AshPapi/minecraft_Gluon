package net.ashpapi.gluon.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.ashpapi.gluon.access.GluonOcclusionSection;
import net.ashpapi.gluon.client.occlusion.GluonOcclusionEngine;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LevelChunkSection.class, priority = 2000)
public abstract class LevelChunkSectionOcclusionMixin implements GluonOcclusionSection {

    @Unique
    private volatile int gluon$occlusionEpoch = GluonOcclusionEngine.nextSectionEpoch();

    @Override
    public int gluon$getOcclusionEpoch() {
        return this.gluon$occlusionEpoch;
    }

    @Override
    public void gluon$bumpOcclusionEpoch() {
        this.gluon$occlusionEpoch = GluonOcclusionEngine.nextSectionEpoch();
    }

    @WrapMethod(method = "setBlockState(IIILnet/minecraft/world/level/block/state/BlockState;Z)Lnet/minecraft/world/level/block/state/BlockState;")
    private BlockState gluon$wrapSetBlockStateForOcclusion(
            int sectionX,
            int sectionY,
            int sectionZ,
            BlockState state,
            boolean useLocks,
            Operation<BlockState> original
    ) {
        BlockState prev = original.call(sectionX, sectionY, sectionZ, state, useLocks);
        if (prev != state) {
            this.gluon$occlusionEpoch = GluonOcclusionEngine.nextSectionEpoch();
        }
        return prev;
    }

    @Inject(method = "read", at = @At("RETURN"))
    private void gluon$onReadPacket(FriendlyByteBuf buffer, CallbackInfo ci) {
        this.gluon$occlusionEpoch = GluonOcclusionEngine.nextSectionEpoch();
    }

    @Inject(method = "recalcBlockCounts", at = @At("RETURN"))
    private void gluon$onRecalcBlockCounts(CallbackInfo ci) {
        this.gluon$occlusionEpoch = GluonOcclusionEngine.nextSectionEpoch();
    }
}
