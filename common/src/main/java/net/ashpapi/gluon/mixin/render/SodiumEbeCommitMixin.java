package net.ashpapi.gluon.mixin.render;

import java.util.List;
import net.ashpapi.gluon.client.ebe.GluonSodiumEbeBridge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.RenderSectionManager", priority = 1500, remap = false)
public abstract class SodiumEbeCommitMixin {

    @Inject(
        method = "updateWithResult(Lnet/caffeinemc/mods/sodium/client/render/viewport/Viewport;Lnet/caffeinemc/mods/sodium/client/render/chunk/RenderSection;Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/ChunkBuildOutput;Ljava/util/List;)I",
        at = @At("RETURN"),
        remap = false,
        require = 0
    )
    private void gluon$commitSodiumEbeOnUpload(
            @Coerce Object viewport,
            @Coerce Object section,
            @Coerce Object buildOutput,
            List<?> immediateList,
            CallbackInfoReturnable<Integer> cir
    ) {
        GluonSodiumEbeBridge.commitBuildOutput(section, buildOutput);
    }

    @Inject(method = "onSectionRemoved(III)V", at = @At("HEAD"), remap = false, require = 0)
    private void gluon$clearSodiumEbeOnSectionRemoved(int x, int y, int z, CallbackInfo ci) {
        GluonSodiumEbeBridge.clearSection(x, y, z);
    }

    @Inject(method = "destroy()V", at = @At("HEAD"), remap = false, require = 0)
    private void gluon$clearSodiumEbeOnDestroy(CallbackInfo ci) {
        GluonSodiumEbeBridge.clearPending();
    }
}
