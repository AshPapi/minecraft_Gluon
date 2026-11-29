package net.ashpapi.gluon.neoforge.mixin.explosion;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.List;
import net.ashpapi.gluon.core.ExplosionOptimizer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerExplosion;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = ServerExplosion.class, priority = 1500)
public abstract class NeoForgeServerExplosionMixin {

    @WrapMethod(method = "hurtEntities(Ljava/util/List;)V")
    private void gluon$scopedHurtEntities(List<BlockPos> blocks, Operation<Void> original) {
        ExplosionOptimizer.startExplosionContext();
        try {
            original.call(blocks);
        } finally {
            ExplosionOptimizer.endExplosionContext();
        }
    }
}
