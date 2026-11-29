package net.ashpapi.gluon.mixin.map;

import net.ashpapi.gluon.access.GluonFramedMapPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Entity.class, priority = 1500)
public abstract class EntityMapCleanupMixin {

    @Inject(method = "remove", at = @At("RETURN"))
    private void gluon$onEntityRemoveCleanupMaps(Entity.RemovalReason reason, CallbackInfo ci) {
        if ((Object) this instanceof GluonFramedMapPlayer fmp) {
            fmp.gluon$cleanupAllTrackedMaps();
        }
    }
}
