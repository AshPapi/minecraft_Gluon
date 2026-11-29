package net.ashpapi.gluon.neoforge.mixin.entity;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.function.Predicate;
import net.ashpapi.gluon.physics.GluonFluidSectionCursor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityFluidInteraction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.FluidType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = EntityFluidInteraction.class, priority = 1500)
public abstract class NeoEntityFluidInteractionMixin {

    @WrapMethod(method = "update(Lnet/minecraft/world/entity/Entity;Ljava/util/function/Predicate;)Z")
    private boolean gluon$scopedFluidSectionCursor(
            Entity entity,
            Predicate<FluidType> predicate,
            Operation<Boolean> original
    ) {
        GluonFluidSectionCursor cursor = GluonFluidSectionCursor.LOCAL.get();
        cursor.reset();
        try {
            return original.call(entity, predicate);
        } finally {
            cursor.reset();
        }
    }

    @WrapOperation(
            method = "update(Lnet/minecraft/world/entity/Entity;Ljava/util/function/Predicate;)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/BlockGetter;getFluidState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/material/FluidState;"
            )
    )
    private FluidState gluon$fastSectionFluidState(BlockGetter getter, BlockPos pos, Operation<FluidState> original) {
        if (getter instanceof Level level) {
            return GluonFluidSectionCursor.fastGetFluidState(level, pos);
        }
        return original.call(getter, pos);
    }
}
