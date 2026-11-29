package net.ashpapi.gluon.mixin.render;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import net.ashpapi.gluon.access.GluonEbeCompiledSection;
import net.ashpapi.gluon.access.GluonEbeDynamicTracker;
import net.ashpapi.gluon.client.ebe.GluonEbeRuntime;
import net.minecraft.client.renderer.chunk.SectionMesh;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SectionRenderDispatcher.RenderSection.class, priority = 1500)
public abstract class RenderSectionEbeCommitMixin {

    @Shadow
    @Final
    public AtomicReference<SectionMesh> sectionMesh;

    @Inject(method = "reset()V", at = @At("HEAD"))
    private void gluon$clearEbeBakedStateOnReset(CallbackInfo ci) {
        SectionMesh activeMesh = this.sectionMesh.get();
        if (activeMesh instanceof GluonEbeCompiledSection compiled) {
            List<GluonEbeDynamicTracker> baked = compiled.gluon$getEbeBakedTrackers();
            if (baked != null) {
                for (int i = 0, n = baked.size(); i < n; i++) {
                    baked.get(i).gluon$setEbeBaked(false);
                }
            }
        }
    }

    @Inject(method = "setSectionMesh", at = @At("RETURN"))
    private void gluon$commitEbeBakedStateOnUpload(SectionMesh newMesh, CallbackInfoReturnable<SectionMesh> cir) {
        SectionMesh oldMesh = cir.getReturnValue();
        if (oldMesh != newMesh && oldMesh instanceof GluonEbeCompiledSection oldCompiled) {
            List<GluonEbeDynamicTracker> oldBaked = oldCompiled.gluon$getEbeBakedTrackers();
            if (oldBaked != null) {
                for (int i = 0, n = oldBaked.size(); i < n; i++) {
                    oldBaked.get(i).gluon$setEbeBaked(false);
                }
            }
        }
        if (newMesh instanceof GluonEbeCompiledSection newCompiled) {
            List<GluonEbeDynamicTracker> newBaked = newCompiled.gluon$getEbeBakedTrackers();
            if (newBaked != null) {
                for (int i = 0, n = newBaked.size(); i < n; i++) {
                    GluonEbeRuntime.onCommittedBakedTracker(newBaked.get(i));
                }
            }
            List<GluonEbeDynamicTracker> newUnbaked = newCompiled.gluon$getEbeUnbakedTrackers();
            if (newUnbaked != null) {
                for (int i = 0, n = newUnbaked.size(); i < n; i++) {
                    newUnbaked.get(i).gluon$setEbeBaked(false);
                }
            }
        }
    }
}
