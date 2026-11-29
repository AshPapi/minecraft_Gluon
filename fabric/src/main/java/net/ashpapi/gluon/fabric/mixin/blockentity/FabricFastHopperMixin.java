package net.ashpapi.gluon.fabric.mixin.blockentity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.ashpapi.gluon.access.GluonHopperObservationAccess;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = HopperBlockEntity.class, priority = 1500)
public abstract class FabricFastHopperMixin {

    @Shadow
    private Direction facing;

    @WrapOperation(
            method = "ejectItems(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/HopperBlockEntity;)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/entity/HopperBlockEntity;getAttachedContainer(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/HopperBlockEntity;)Lnet/minecraft/world/Container;"
            )
    )
    private static @Nullable Container gluon$observePushContainer(
            Level level,
            BlockPos pos,
            HopperBlockEntity hopper,
            Operation<Container> original
    ) {
        Container container = original.call(level, pos, hopper);
        if (hopper instanceof GluonHopperObservationAccess obs) {
            Direction dir = ((FabricFastHopperMixin) (Object) hopper).facing;
            BlockPos targetPos = pos.relative(dir);
            boolean empty = container == null
                    && ItemStorage.SIDED.find(level, targetPos, dir.getOpposite()) == null;
            obs.gluon$recordObservedPush(container, empty, targetPos);
        }
        return container;
    }

    @WrapOperation(
            method = "suckInItems(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/block/entity/Hopper;)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/entity/HopperBlockEntity;getSourceContainer(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/block/entity/Hopper;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/Container;"
            )
    )
    private static @Nullable Container gluon$observePullContainer(
            Level level,
            Hopper hopper,
            BlockPos pos,
            BlockState state,
            Operation<Container> original
    ) {
        Container container = original.call(level, hopper, pos, state);
        if (hopper instanceof GluonHopperObservationAccess obs) {
            boolean empty = container == null
                    && ItemStorage.SIDED.find(level, pos, state, null, Direction.DOWN) == null;
            obs.gluon$recordObservedPull(container, empty, pos, state);
        }
        return container;
    }
}
