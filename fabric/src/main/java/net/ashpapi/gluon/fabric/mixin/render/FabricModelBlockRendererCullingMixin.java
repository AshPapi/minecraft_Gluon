package net.ashpapi.gluon.fabric.mixin.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.ashpapi.gluon.client.culling.GluonBlockCullingCache;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = ModelBlockRenderer.class, priority = 1500)
public abstract class FabricModelBlockRendererCullingMixin {

    @WrapOperation(
            method = "shouldRenderFace(Lnet/minecraft/client/renderer/block/BlockAndTintGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;Lnet/minecraft/core/BlockPos;)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/Block;shouldRenderFace(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z"
            )
    )
    private boolean gluon$positionalLeafAndFaceCulling(
            BlockState state,
            BlockState adjacentState,
            Direction direction,
            Operation<Boolean> original,
            @Local(argsOnly = true) BlockAndTintGetter level,
            @Local(argsOnly = true) BlockPos neighborPos
    ) {
        if (!original.call(state, adjacentState, direction)) {
            return false;
        }
        if (GluonBlockCullingCache.needsPositionalLeafCheck(state, adjacentState)) {
            byte res = GluonBlockCullingCache.checkPositionalLeaves(
                    level,
                    neighborPos.getX() - direction.getStepX(),
                    neighborPos.getY() - direction.getStepY(),
                    neighborPos.getZ() - direction.getStepZ(),
                    state,
                    adjacentState,
                    direction
            );
            if (res == 0) {
                return false;
            }
        }
        return true;
    }
}
