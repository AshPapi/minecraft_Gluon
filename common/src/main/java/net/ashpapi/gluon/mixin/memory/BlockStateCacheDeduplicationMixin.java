package net.ashpapi.gluon.mixin.memory;

import net.ashpapi.gluon.memory.GluonShapeCanonicalizer;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BlockBehaviour.BlockStateBase.class, priority = 1500)
public abstract class BlockStateCacheDeduplicationMixin {

    @Shadow private VoxelShape occlusionShape;
    @Shadow private VoxelShape[] occlusionShapesByFace;

    @Inject(method = "initCache", at = @At("RETURN"))
    private void gluon$canonicalizeOcclusionShapes(CallbackInfo ci) {
        this.occlusionShape = GluonShapeCanonicalizer.internShape(this.occlusionShape);
        this.occlusionShapesByFace = GluonShapeCanonicalizer.internFaceArray(this.occlusionShapesByFace);
    }
}
