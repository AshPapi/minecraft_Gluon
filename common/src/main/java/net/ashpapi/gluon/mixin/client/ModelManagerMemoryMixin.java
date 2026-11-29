package net.ashpapi.gluon.mixin.client;

import net.ashpapi.gluon.client.MapDecorationCache;
import net.ashpapi.gluon.client.GluonClientCaches;
import net.ashpapi.gluon.client.GluonQuadCanonicalizer;
import net.ashpapi.gluon.client.culling.GluonBlockCullingCache;
import net.ashpapi.gluon.client.culling.GluonSpriteOpacityTracker;
import net.ashpapi.gluon.client.ebe.GluonEbeRuntime;
import net.minecraft.client.resources.model.ModelManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ModelManager.class, priority = 1500)
public abstract class ModelManagerMemoryMixin {

    @Inject(method = "apply", at = @At("RETURN"))
    private void gluon$releaseTemporaryModelBakery(CallbackInfo ci) {
        GluonEbeRuntime.onResourceReload();
        GluonQuadCanonicalizer.clear();
        MapDecorationCache.clear();
        GluonSpriteOpacityTracker.refreshStandaloneTextures();
        GluonBlockCullingCache.rebuild((ModelManager) (Object) this);
        GluonClientCaches.invalidateAll();
    }
}
