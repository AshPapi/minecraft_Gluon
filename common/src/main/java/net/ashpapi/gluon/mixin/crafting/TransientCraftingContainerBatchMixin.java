package net.ashpapi.gluon.mixin.crafting;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.ashpapi.gluon.access.GluonBatchCraftingContainer;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.TransientCraftingContainer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = TransientCraftingContainer.class, priority = 1500)
public abstract class TransientCraftingContainerBatchMixin implements GluonBatchCraftingContainer {

    @Shadow
    @Final
    private AbstractContainerMenu menu;

    @Unique
    private int gluon$batchDepth;

    @Unique
    private boolean gluon$dirty;

    @Override
    public void gluon$beginBatch() {
        this.gluon$batchDepth++;
    }

    @Override
    public void gluon$endBatchAndNotify() {
        if (this.gluon$batchDepth > 0 && --this.gluon$batchDepth == 0 && this.gluon$dirty) {
            this.gluon$dirty = false;
            this.menu.slotsChanged((TransientCraftingContainer) (Object) this);
        }
    }

    @WrapWithCondition(
            method = {"setItem", "removeItem"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/inventory/AbstractContainerMenu;slotsChanged(Lnet/minecraft/world/Container;)V"
            )
    )
    private boolean gluon$deferSlotsChangedInBatch(AbstractContainerMenu targetMenu, Container container) {
        if (this.gluon$batchDepth > 0) {
            this.gluon$dirty = true;
            return false;
        }
        return true;
    }
}
