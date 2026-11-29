package net.ashpapi.gluon.mixin.poi;

import net.ashpapi.gluon.access.GluonPoiRecordOwner;
import net.ashpapi.gluon.access.GluonPoiSectionFast;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = PoiRecord.class, priority = 1500)
public abstract class PoiRecordFastMixin implements GluonPoiRecordOwner {

    @Unique
    private @Nullable GluonPoiSectionFast gluon$ownerSection;

    @Override
    public void gluon$setOwnerSection(@Nullable GluonPoiSectionFast section) {
        this.gluon$ownerSection = section;
    }

    @Inject(method = "acquireTicket", at = @At("RETURN"))
    private void gluon$onAcquireTicket(CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && this.gluon$ownerSection != null) {
            this.gluon$ownerSection.gluon$markOccupancyDirty();
        }
    }

    @Inject(method = "releaseTicket", at = @At("RETURN"))
    private void gluon$onReleaseTicket(CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && this.gluon$ownerSection != null) {
            this.gluon$ownerSection.gluon$markOccupancyDirty();
        }
    }
}
