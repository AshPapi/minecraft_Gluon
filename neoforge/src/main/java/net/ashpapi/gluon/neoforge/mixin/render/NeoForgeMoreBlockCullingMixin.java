package net.ashpapi.gluon.neoforge.mixin.render;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.ashpapi.gluon.client.culling.GluonBlockCullingCache;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = Block.class, priority = 1500)
public abstract class NeoForgeMoreBlockCullingMixin {

    @WrapMethod(method = "shouldRenderFace(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z")
    private static boolean gluon$positionalLeafAndFaceCulling(
            BlockGetter level,
            BlockPos pos,
            BlockState state,
            BlockState adjacentState,
            Direction direction,
            Operation<Boolean> original
    ) {
        if (!original.call(level, pos, state, adjacentState, direction)) {
            return false;
        }
        if (GluonBlockCullingCache.needsPositionalLeafCheck(state, adjacentState)) {
            byte res = GluonBlockCullingCache.checkPositionalLeaves(
                    level,
                    pos.getX(),
                    pos.getY(),
                    pos.getZ(),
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
