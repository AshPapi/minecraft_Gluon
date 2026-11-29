package net.ashpapi.gluon.mixin.blockentity;

import net.ashpapi.gluon.access.GluonEpochContainer;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CompoundContainer.class, priority = 1500)
public abstract class CompoundContainerEpochMixin implements GluonEpochContainer {

    @Shadow
    @Final
    private Container container1;

    @Shadow
    @Final
    private Container container2;

    @Unique
    private long gluon$compoundEpoch = 1L;

    @Override
    public long gluon$getChangeEpoch() {
        if (!(this.container1 instanceof GluonEpochContainer c1) || !(this.container2 instanceof GluonEpochContainer c2)) {
            return -1L;
        }
        long e1 = c1.gluon$getChangeEpoch();
        long e2 = c2.gluon$getChangeEpoch();
        if (e1 < 0L || e2 < 0L) {
            return -1L;
        }
        return (this.gluon$compoundEpoch + e1 * 31L + e2 * 1315423911L) & Long.MAX_VALUE;
    }

    @Override
    public void gluon$incrementEpoch() {
        this.gluon$compoundEpoch++;
    }

    @Override
    public int gluon$getCachedRedstoneSignal(long epoch, int maxStackSize) {
        if (this.container1 instanceof GluonEpochContainer c1) {
            return c1.gluon$getPairedRedstoneSignal(this.container2, epoch, maxStackSize);
        }
        return -1;
    }

    @Override
    public void gluon$setCachedRedstoneSignal(long epoch, int maxStackSize, int signal) {
        if (this.container1 instanceof GluonEpochContainer c1) {
            c1.gluon$setPairedRedstoneSignal(this.container2, epoch, maxStackSize, signal);
        }
    }

    @Inject(method = "setChanged", at = @At("HEAD"))
    private void gluon$onSetChanged(CallbackInfo ci) {
        this.gluon$compoundEpoch++;
    }
}
