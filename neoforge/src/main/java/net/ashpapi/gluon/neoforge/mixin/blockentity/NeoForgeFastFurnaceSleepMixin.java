package net.ashpapi.gluon.neoforge.mixin.blockentity;

import net.ashpapi.gluon.access.GluonFurnaceSleepAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = AbstractFurnaceBlockEntity.class, priority = 1500)
public abstract class NeoForgeFastFurnaceSleepMixin {

    @Inject(method = "setItem(ILnet/minecraft/world/item/ItemStack;Z)V", at = @At("HEAD"))
    private void gluon$onFurnaceSetItemHead(int slot, ItemStack stack, boolean isSetChanged, CallbackInfo ci) {
        ((GluonFurnaceSleepAccess) this).gluon$onFurnaceSetItemHead(slot);
    }

    @Inject(method = "setItem(ILnet/minecraft/world/item/ItemStack;Z)V", at = @At("RETURN"))
    private void gluon$onFurnaceSetItemReturn(int slot, ItemStack stack, boolean isSetChanged, CallbackInfo ci) {
        ((GluonFurnaceSleepAccess) this).gluon$onFurnaceSetItemReturn();
    }
}
