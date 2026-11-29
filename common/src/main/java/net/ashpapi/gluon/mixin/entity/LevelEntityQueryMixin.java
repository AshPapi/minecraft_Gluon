package net.ashpapi.gluon.mixin.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

@Mixin(value = Level.class, priority = 1500)
public abstract class LevelEntityQueryMixin {

    @Inject(
        method = "getEntities(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;",
        at = @At("HEAD"),
        cancellable = true
    )
    private void gluon$fastEmptyBoxCheck(
            Entity except,
            AABB box,
            Predicate<? super Entity> predicate,
            CallbackInfoReturnable<List<Entity>> cir
    ) {
        if (box == null || box.getXsize() < 0.0 || box.getYsize() < 0.0 || box.getZsize() < 0.0 || box.hasNaN()) {
            cir.setReturnValue(new ArrayList<>(0));
        }
    }

    @Inject(
        method = "getEntities(Lnet/minecraft/world/level/entity/EntityTypeTest;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;",
        at = @At("HEAD"),
        cancellable = true
    )
    private <T extends Entity> void gluon$fastTypeEmptyBoxCheck(
            EntityTypeTest<Entity, T> test,
            AABB box,
            Predicate<? super T> predicate,
            CallbackInfoReturnable<List<T>> cir
    ) {
        if (box == null || box.getXsize() < 0.0 || box.getYsize() < 0.0 || box.getZsize() < 0.0 || box.hasNaN()) {
            cir.setReturnValue(new ArrayList<>(0));
        }
    }
}
