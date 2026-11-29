package net.ashpapi.gluon.mixin.blockentity;

import java.lang.ref.WeakReference;
import net.ashpapi.gluon.access.GluonEpochContainer;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.storage.ValueInput;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BaseContainerBlockEntity.class, priority = 1500)
public abstract class BaseContainerEpochMixin implements GluonEpochContainer {

    @Shadow
    protected abstract NonNullList<ItemStack> getItems();

    @Unique
    private long gluon$changeEpoch = 1L;

    @Unique
    private @Nullable NonNullList<ItemStack> gluon$lastItemsRef;

    @Unique
    private long gluon$compEpoch = -1L;

    @Unique
    private int gluon$compMaxStack = -1;

    @Unique
    private int gluon$compSignal = -1;

    @Unique
    private @Nullable WeakReference<Object> gluon$pairPartner;

    @Unique
    private long gluon$pairEpoch = -1L;

    @Unique
    private int gluon$pairMaxStack = -1;

    @Unique
    private int gluon$pairSignal = -1;

    @Override
    public long gluon$getChangeEpoch() {
        NonNullList<ItemStack> cur = this.getItems();
        if (cur != this.gluon$lastItemsRef) {
            this.gluon$lastItemsRef = cur;
            this.gluon$changeEpoch++;
        }
        return this.gluon$changeEpoch;
    }

    @Override
    public void gluon$incrementEpoch() {
        this.gluon$changeEpoch++;
    }

    @Override
    public int gluon$getCachedRedstoneSignal(long epoch, int maxStackSize) {
        if (this.gluon$compEpoch == epoch && this.gluon$compMaxStack == maxStackSize) {
            return this.gluon$compSignal;
        }
        return -1;
    }

    @Override
    public void gluon$setCachedRedstoneSignal(long epoch, int maxStackSize, int signal) {
        this.gluon$compEpoch = epoch;
        this.gluon$compMaxStack = maxStackSize;
        this.gluon$compSignal = signal;
    }

    @Override
    public int gluon$getPairedRedstoneSignal(Object partner, long epoch, int maxStackSize) {
        WeakReference<Object> ref = this.gluon$pairPartner;
        if (ref != null
                && ref.get() == partner
                && this.gluon$pairEpoch == epoch
                && this.gluon$pairMaxStack == maxStackSize) {
            return this.gluon$pairSignal;
        }
        return -1;
    }

    @Override
    public void gluon$setPairedRedstoneSignal(Object partner, long epoch, int maxStackSize, int signal) {
        WeakReference<Object> ref = this.gluon$pairPartner;
        if (ref == null || ref.get() != partner) {
            this.gluon$pairPartner = new WeakReference<>(partner);
        }
        this.gluon$pairEpoch = epoch;
        this.gluon$pairMaxStack = maxStackSize;
        this.gluon$pairSignal = signal;
    }

    @Inject(method = "removeItem", at = @At("RETURN"))
    private void gluon$onRemoveItem(int slot, int count, CallbackInfoReturnable<ItemStack> cir) {
        this.gluon$changeEpoch++;
    }

    @Inject(method = "removeItemNoUpdate", at = @At("RETURN"))
    private void gluon$onRemoveItemNoUpdate(int slot, CallbackInfoReturnable<ItemStack> cir) {
        this.gluon$changeEpoch++;
    }

    @Inject(method = "clearContent", at = @At("RETURN"))
    private void gluon$onClearContent(CallbackInfo ci) {
        this.gluon$changeEpoch++;
    }

    @Inject(method = "loadAdditional", at = @At("RETURN"))
    private void gluon$onLoadAdditional(ValueInput input, CallbackInfo ci) {
        this.gluon$changeEpoch++;
    }

    @Inject(method = "applyImplicitComponents", at = @At("RETURN"))
    private void gluon$onApplyImplicitComponents(DataComponentGetter componentGetter, CallbackInfo ci) {
        this.gluon$changeEpoch++;
    }
}
