package net.ashpapi.gluon.neoforge.mixin.blockentity;

import net.ashpapi.gluon.access.GluonEpochContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BaseContainerBlockEntity.class, priority = 1500)
public abstract class NeoForgeBaseContainerEpochMixin {

    @Inject(method = "setItem(ILnet/minecraft/world/item/ItemStack;Z)V", at = @At("RETURN"))
    private void gluon$onSetItem(int slot, ItemStack stack, boolean isSetChanged, CallbackInfo ci) {
        ((GluonEpochContainer) this).gluon$incrementEpoch();
    }
}
