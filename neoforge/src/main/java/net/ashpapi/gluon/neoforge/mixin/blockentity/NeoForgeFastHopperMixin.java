package net.ashpapi.gluon.neoforge.mixin.blockentity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.ashpapi.gluon.access.GluonHopperObservationAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.transfer.item.ContainerOrHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = HopperBlockEntity.class, priority = 1500)
public abstract class NeoForgeFastHopperMixin {

    @WrapOperation(
            method = "ejectItems",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/entity/HopperBlockEntity;getContainerOrHandlerAt(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)Lnet/neoforged/neoforge/transfer/item/ContainerOrHandler;"
            )
    )
    private static ContainerOrHandler gluon$capturePushContainer(
            Level level,
            BlockPos pos,
            Direction side,
            Operation<ContainerOrHandler> original,
            @Local(argsOnly = true) HopperBlockEntity hopper
    ) {
        ContainerOrHandler result = original.call(level, pos, side);
        if (result != null && hopper instanceof GluonHopperObservationAccess obs) {
            obs.gluon$recordObservedPush(result.container(), result.isEmpty(), pos);
        }
        return result;
    }

    @WrapOperation(
            method = "suckInItems",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/entity/HopperBlockEntity;getSourceContainerOrHandler(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/block/entity/Hopper;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/neoforged/neoforge/transfer/item/ContainerOrHandler;"
            )
    )
    private static ContainerOrHandler gluon$capturePullContainer(
            Level level,
            Hopper hopper,
            BlockPos pos,
            BlockState state,
            Operation<ContainerOrHandler> original
    ) {
        ContainerOrHandler result = original.call(level, hopper, pos, state);
        if (result != null && hopper instanceof GluonHopperObservationAccess obs) {
            obs.gluon$recordObservedPull(result.container(), result.isEmpty(), pos, state);
        }
        return result;
    }
}
