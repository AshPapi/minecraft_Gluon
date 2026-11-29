package net.ashpapi.gluon.mixin.render;

import java.util.ArrayList;
import java.util.List;
import net.ashpapi.gluon.access.GluonEbeCompiledSection;
import net.ashpapi.gluon.access.GluonEbeDynamicTracker;
import net.minecraft.client.renderer.chunk.CompiledSectionMesh;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.client.renderer.chunk.TranslucencyPointOfView;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CompiledSectionMesh.class, priority = 1500)
public abstract class CompiledSectionMeshEbeMixin implements GluonEbeCompiledSection {

    @Unique
    private @Nullable List<GluonEbeDynamicTracker> gluon$ebeBakedTrackers;

    @Unique
    private @Nullable List<GluonEbeDynamicTracker> gluon$ebeUnbakedTrackers;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void gluon$copyEbeTrackersFromResults(
            TranslucencyPointOfView pov,
            SectionCompiler.Results results,
            long compileStartTimeNs,
            CallbackInfo ci
    ) {
        if ((Object) results instanceof GluonEbeCompiledSection compiled) {
            this.gluon$copyEbeTrackersFrom(compiled);
        }
    }

    @Override
    public void gluon$addEbeBakedTracker(GluonEbeDynamicTracker tracker) {
        if (this.gluon$ebeBakedTrackers == null) {
            this.gluon$ebeBakedTrackers = new ArrayList<>(4);
        }
        this.gluon$ebeBakedTrackers.add(tracker);
    }

    @Override
    public void gluon$addEbeUnbakedTracker(GluonEbeDynamicTracker tracker) {
        if (this.gluon$ebeUnbakedTrackers == null) {
            this.gluon$ebeUnbakedTrackers = new ArrayList<>(4);
        }
        this.gluon$ebeUnbakedTrackers.add(tracker);
    }

    @Override
    public @Nullable List<GluonEbeDynamicTracker> gluon$getEbeBakedTrackers() {
        return this.gluon$ebeBakedTrackers;
    }

    @Override
    public @Nullable List<GluonEbeDynamicTracker> gluon$getEbeUnbakedTrackers() {
        return this.gluon$ebeUnbakedTrackers;
    }

    @Override
    public void gluon$copyEbeTrackersFrom(GluonEbeCompiledSection source) {
        List<GluonEbeDynamicTracker> baked = source.gluon$getEbeBakedTrackers();
        this.gluon$ebeBakedTrackers = (baked != null && !baked.isEmpty()) ? new ArrayList<>(baked) : null;
        List<GluonEbeDynamicTracker> unbaked = source.gluon$getEbeUnbakedTrackers();
        this.gluon$ebeUnbakedTrackers = (unbaked != null && !unbaked.isEmpty()) ? new ArrayList<>(unbaked) : null;
    }
}
