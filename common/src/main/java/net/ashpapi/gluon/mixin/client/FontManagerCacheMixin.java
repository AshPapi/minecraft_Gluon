package net.ashpapi.gluon.mixin.client;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.ashpapi.gluon.client.GluonClientCaches;
import net.ashpapi.gluon.client.GluonFontAtlasSupport;
import net.minecraft.client.Options;
import net.minecraft.client.gui.font.FontManager;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = FontManager.class, priority = 1500)
public abstract class FontManagerCacheMixin {

    @Inject(method = "reload", at = @At("HEAD"))
    private void gluon$detectCustomTextShaderOnReload(
            PreparableReloadListener.SharedState sharedState,
            Executor backgroundExecutor,
            PreparableReloadListener.PreparationBarrier preparationBarrier,
            Executor gameExecutor,
            CallbackInfoReturnable<CompletableFuture<Void>> cir
    ) {
        GluonFontAtlasSupport.updateFromResourceManager(sharedState != null ? sharedState.resourceManager() : null);
    }

    @Inject(method = "apply", at = @At("TAIL"))
    private void gluon$invalidateClientCachesOnFontReload(@Coerce Object preparation, ProfilerFiller profiler, CallbackInfo ci) {
        GluonClientCaches.invalidateAll();
    }

    @Inject(method = "updateOptions", at = @At("TAIL"))
    private void gluon$invalidateClientCachesOnFontOptions(Options options, CallbackInfo ci) {
        GluonClientCaches.invalidateAll();
    }
}
