package net.ashpapi.gluon.fabric.mixin.entity;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.ashpapi.gluon.physics.GluonFluidSectionCursor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityFluidInteraction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = EntityFluidInteraction.class, priority = 1500)
public abstract class FabricEntityFluidInteractionMixin {

    @WrapMethod(method = "update(Lnet/minecraft/world/entity/Entity;Z)Z")
    private boolean gluon$wrapFluidInteractionUpdate(
            Entity entity,
            boolean ignoreCurrent,
            Operation<Boolean> original
    ) {
        GluonFluidSectionCursor cursor = GluonFluidSectionCursor.LOCAL.get();
        cursor.reset();
        try {
            return original.call(entity, ignoreCurrent);
        } finally {
            cursor.reset();
        }
    }

    @WrapOperation(
            method = "update(Lnet/minecraft/world/entity/Entity;Z)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/BlockGetter;getFluidState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/material/FluidState;"
            )
    )
    private FluidState gluon$fastFluidLookup(
            BlockGetter getter,
            BlockPos pos,
            Operation<FluidState> original
    ) {
        if (getter instanceof Level level) {
            return GluonFluidSectionCursor.fastGetFluidState(level, pos);
        }
        return original.call(getter, pos);
    }
}
