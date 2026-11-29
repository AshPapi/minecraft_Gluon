package net.ashpapi.gluon.neoforge.mixin.client;

import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ModelManager.class, priority = 1500)
public abstract class NeoForgeModelManagerMemoryMixin {

    @Shadow
    @Final
    private AtomicReference<ModelBakery> modelBakery;

    @Inject(method = "apply", at = @At("RETURN"))
    private void gluon$releaseNeoForgeModelBakery(CallbackInfo ci) {
        this.modelBakery.set(null);
    }
}
