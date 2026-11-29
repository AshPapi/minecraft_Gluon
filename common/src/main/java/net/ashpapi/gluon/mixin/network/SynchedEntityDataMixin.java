package net.ashpapi.gluon.mixin.network;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(value = SynchedEntityData.class, priority = 1500)
public abstract class SynchedEntityDataMixin {

    @Shadow @Final private SynchedEntityData.DataItem<?>[] itemsById;
    @Shadow private boolean isDirty;

    @Unique
    private long gluon$dirtyMask = 0L;

    @Unique
    private boolean gluon$hasOverflowDirty = false;

    @Inject(method = "set(Lnet/minecraft/network/syncher/EntityDataAccessor;Ljava/lang/Object;Z)V", at = @At("TAIL"))
    private <T> void gluon$onSetDirty(EntityDataAccessor<T> accessor, T value, boolean force, CallbackInfo ci) {
        int id = accessor.id();
        if (id >= 0 && id < this.itemsById.length && this.itemsById[id].isDirty()) {
            if (id < 64) {
                this.gluon$dirtyMask |= (1L << id);
            } else {
                this.gluon$hasOverflowDirty = true;
            }
        }
    }

    @Inject(method = "assignValues", at = @At("RETURN"))
    private void gluon$onAssignValues(List<SynchedEntityData.DataValue<?>> values, CallbackInfo ci) {
        if (this.isDirty) {
            this.gluon$hasOverflowDirty = true;
        }
    }

    @Inject(method = "packDirty", at = @At("HEAD"), cancellable = true)
    private void gluon$fastPackDirty(CallbackInfoReturnable<List<SynchedEntityData.DataValue<?>>> cir) {
        if (!this.isDirty) {
            this.gluon$dirtyMask = 0L;
            this.gluon$hasOverflowDirty = false;
            cir.setReturnValue(null);
            return;
        }

        if (this.gluon$hasOverflowDirty || this.gluon$dirtyMask == 0L) {
            this.gluon$dirtyMask = 0L;
            this.gluon$hasOverflowDirty = false;
            return;
        }

        long mask = this.gluon$dirtyMask;
        if (mask != 0L) {
            this.gluon$dirtyMask = 0L;
            this.isDirty = false;
            List<SynchedEntityData.DataValue<?>> list = new ArrayList<>(Long.bitCount(mask));

            while (mask != 0L) {
                int id = Long.numberOfTrailingZeros(mask);
                mask &= mask - 1L;
                if (id < this.itemsById.length) {
                    SynchedEntityData.DataItem<?> item = this.itemsById[id];
                    item.setDirty(false);
                    list.add(item.value());
                }
            }
            cir.setReturnValue(list);
        }
    }
}
