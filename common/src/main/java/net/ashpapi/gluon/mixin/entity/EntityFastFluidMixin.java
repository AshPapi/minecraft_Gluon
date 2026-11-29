package net.ashpapi.gluon.mixin.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Entity.class, priority = 1500)
public abstract class EntityFastFluidMixin {

    @Inject(method = "collidedWithFluid", at = @At("HEAD"), cancellable = true)
    private void gluon$fastSkipEmptyFluidCollision(FluidState fluidState, BlockPos pos, Vec3 from, Vec3 to, CallbackInfoReturnable<Boolean> cir) {
        if (fluidState.isEmpty()) {
            cir.setReturnValue(false);
        }
    }
}
