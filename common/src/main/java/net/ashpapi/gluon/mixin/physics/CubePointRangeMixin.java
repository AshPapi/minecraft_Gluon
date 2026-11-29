package net.ashpapi.gluon.mixin.physics;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.ashpapi.gluon.physics.GluonDoubleArrayBacked;
import net.minecraft.world.phys.shapes.CubePointRange;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CubePointRange.class, priority = 1500)
public abstract class CubePointRangeMixin implements GluonDoubleArrayBacked {

    @Unique
    private double @Nullable [] gluon$points;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void gluon$precomputePoints(int parts, CallbackInfo ci) {
        if (parts <= 64) {
            double[] pts = new double[parts + 1];
            double div = (double) parts;
            for (int i = 0; i <= parts; i++) {
                pts[i] = (double) i / div;
            }
            this.gluon$points = pts;
        }
    }

    @WrapMethod(method = "getDouble")
    private double gluon$fastGetDouble(int index, Operation<Double> original) {
        double[] pts = this.gluon$points;
        if (pts != null && index >= 0 && index < pts.length) {
            return pts[index];
        }
        return original.call(index);
    }

    @Override
    public double @Nullable [] gluon$getRawPoints() {
        return this.gluon$points;
    }
}
