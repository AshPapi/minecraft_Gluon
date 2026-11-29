package net.ashpapi.gluon.mixin.render;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.ashpapi.gluon.client.culling.GluonBlockCullingCache;
import net.ashpapi.gluon.config.LeavesCullingMode;
import net.ashpapi.gluon.config.GluonConfig;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.MangroveRootsBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = MangroveRootsBlock.class, priority = 1500)
public abstract class MangroveRootsBlockMixin {

    @WrapMethod(method = "skipRendering")
    private boolean gluon$cullMangroveRootsWhenConfigured(
            BlockState state,
            BlockState neighborState,
            Direction direction,
            Operation<Boolean> original
    ) {
        if (GluonConfig.rawIncludeMangroveRoots()
                && direction.getAxis().isHorizontal()
                && neighborState.getBlock() instanceof MangroveRootsBlock) {
            boolean w1 = state.getValueOrElse(MangroveRootsBlock.WATERLOGGED, Boolean.FALSE);
            boolean w2 = neighborState.getValueOrElse(MangroveRootsBlock.WATERLOGGED, Boolean.FALSE);
            if (w1 == w2 && (!GluonBlockCullingCache.isCutoutLeaves()
                    || GluonConfig.rawSolidLeaves()
                    || GluonConfig.rawLeavesCullingMode() == LeavesCullingMode.FAST)) {
                return true;
            }
        }
        return original.call(state, neighborState, direction);
    }
}
