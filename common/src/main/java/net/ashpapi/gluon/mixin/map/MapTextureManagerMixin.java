package net.ashpapi.gluon.mixin.map;

import net.ashpapi.gluon.client.map.GluonMapAtlasManager;
import net.minecraft.client.resources.MapTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MapTextureManager.class, priority = 1500)
public abstract class MapTextureManagerMixin {

    @Inject(method = "resetData", at = @At("RETURN"))
    private void gluon$resetMapAtlases(CallbackInfo ci) {
        GluonMapAtlasManager.reset();
    }
}
