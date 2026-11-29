package net.ashpapi.gluon.mixin.pathfinding;

import net.ashpapi.gluon.pathfinding.GluonTrackedNavigatingMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.server.level.ServerLevel$EntityCallbacks", priority = 1500)
public abstract class ServerEntityCallbacksNavigationMixin {

    @Inject(method = "onTrackingStart(Lnet/minecraft/world/entity/Entity;)V", at = @At("RETURN"))
    private void gluon$onMobTrackingStart(Entity entity, CallbackInfo ci) {
        if (entity instanceof Mob) {
            ((GluonTrackedNavigatingMob) entity).gluon$setTrackedInServerLevel(true);
        }
    }

    @Inject(method = "onTrackingEnd(Lnet/minecraft/world/entity/Entity;)V", at = @At("RETURN"))
    private void gluon$onMobTrackingEnd(Entity entity, CallbackInfo ci) {
        if (entity instanceof Mob) {
            ((GluonTrackedNavigatingMob) entity).gluon$setTrackedInServerLevel(false);
        }
    }
}
