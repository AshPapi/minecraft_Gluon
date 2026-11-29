package net.ashpapi.gluon.mixin.worldgen;

import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = FluidState.class, priority = 1500)
public abstract class FluidStateCacheMixin {

    @Unique
    private byte gluon$flags;

    @Unique
    private byte gluon$cachedAmount = -1;

    @Unique
    private float gluon$cachedOwnHeight = Float.NaN;

    @Inject(method = "isEmpty", at = @At("HEAD"), cancellable = true)
    private void gluon$fastIsEmpty(CallbackInfoReturnable<Boolean> cir) {
        byte f = this.gluon$flags;
        if ((f & 1) != 0) {
            cir.setReturnValue((f & 2) != 0);
        }
    }

    @Inject(method = "isEmpty", at = @At("RETURN"))
    private void gluon$storeIsEmpty(CallbackInfoReturnable<Boolean> cir) {
        if ((this.gluon$flags & 1) == 0) {
            this.gluon$flags |= (byte) (1 | (cir.getReturnValueZ() ? 2 : 0));
        }
    }

    @Inject(method = "isRandomlyTicking", at = @At("HEAD"), cancellable = true)
    private void gluon$fastIsRandomlyTicking(CallbackInfoReturnable<Boolean> cir) {
        byte f = this.gluon$flags;
        if ((f & 4) != 0) {
            cir.setReturnValue((f & 8) != 0);
        }
    }

    @Inject(method = "isRandomlyTicking", at = @At("RETURN"))
    private void gluon$storeIsRandomlyTicking(CallbackInfoReturnable<Boolean> cir) {
        if ((this.gluon$flags & 4) == 0) {
            this.gluon$flags |= (byte) (4 | (cir.getReturnValueZ() ? 8 : 0));
        }
    }

    @Inject(method = "getAmount", at = @At("HEAD"), cancellable = true)
    private void gluon$fastGetAmount(CallbackInfoReturnable<Integer> cir) {
        byte a = this.gluon$cachedAmount;
        if (a >= 0) {
            cir.setReturnValue((int) a);
        }
    }

    @Inject(method = "getAmount", at = @At("RETURN"))
    private void gluon$storeGetAmount(CallbackInfoReturnable<Integer> cir) {
        if (this.gluon$cachedAmount < 0) {
            int val = cir.getReturnValueI();
            if (val >= 0 && val <= 127) {
                this.gluon$cachedAmount = (byte) val;
            }
        }
    }

    @Inject(method = "getOwnHeight", at = @At("HEAD"), cancellable = true)
    private void gluon$fastGetOwnHeight(CallbackInfoReturnable<Float> cir) {
        float h = this.gluon$cachedOwnHeight;
        if (!Float.isNaN(h)) {
            cir.setReturnValue(h);
        }
    }

    @Inject(method = "getOwnHeight", at = @At("RETURN"))
    private void gluon$storeGetOwnHeight(CallbackInfoReturnable<Float> cir) {
        if (Float.isNaN(this.gluon$cachedOwnHeight)) {
            this.gluon$cachedOwnHeight = cir.getReturnValueF();
        }
    }
}
