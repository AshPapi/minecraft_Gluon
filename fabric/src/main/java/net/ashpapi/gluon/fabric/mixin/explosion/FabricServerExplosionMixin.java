package net.ashpapi.gluon.fabric.mixin.explosion;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.ashpapi.gluon.core.ExplosionOptimizer;
import net.minecraft.world.level.ServerExplosion;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = ServerExplosion.class, priority = 1500)
public abstract class FabricServerExplosionMixin {

    @WrapMethod(method = "hurtEntities()V")
    private void gluon$scopedHurtEntities(Operation<Void> original) {
        ExplosionOptimizer.startExplosionContext();
        try {
            original.call();
        } finally {
            ExplosionOptimizer.endExplosionContext();
        }
    }
}
