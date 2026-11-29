package net.ashpapi.gluon.neoforge.mixin.entity;

import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityFluidInteraction;
import net.neoforged.neoforge.fluids.FluidType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Entity.class, priority = 1500)
public abstract class NeoEntityFastFluidMixin {

    @Shadow
    @Final
    protected EntityFluidInteraction fluidInteraction;

    @Shadow
    protected boolean wasTouchingWater;

    @Shadow
    protected boolean firstTick;

    @Shadow
    public abstract void resetFallDistance();

    @Shadow
    protected abstract void doWaterSplashEffect();

    @Unique
    private Predicate<FluidType> gluon$pushedByFluidPredicate;

    @Inject(method = "updateFluidInteraction", at = @At("HEAD"), cancellable = true)
    private void gluon$fastUpdateFluidInteraction(CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity) (Object) this;
        Predicate<FluidType> pred = this.gluon$pushedByFluidPredicate;
        if (pred == null) {
            pred = self::isPushedByFluid;
            this.gluon$pushedByFluidPredicate = pred;
        }
        boolean inAnyFluid = this.fluidInteraction.update(self, pred);
        if (!inAnyFluid) {
            this.wasTouchingWater = false;
            cir.setReturnValue(false);
            return;
        }
        boolean inWater = this.fluidInteraction.isInFluidMatching(self, (entity, type, d) -> type.getIsWaterLike());
        if (inWater) {
            this.resetFallDistance();
            if (!this.wasTouchingWater && !this.firstTick) {
                this.doWaterSplashEffect();
            }
        }
        this.wasTouchingWater = inWater;
        this.fluidInteraction.applyCurrentTo(self);
        cir.setReturnValue(true);
    }
}
