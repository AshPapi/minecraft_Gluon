package net.ashpapi.gluon.mixin.client;

import net.ashpapi.gluon.client.ebe.GluonEbeRuntime;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.ValueInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BannerBlockEntity.class, priority = 1500)
public abstract class BannerEbeClientMixin {

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void gluon$rebuildBannerOnClientDataLoaded(ValueInput input, CallbackInfo ci) {
        GluonEbeRuntime.onClientBlockEntityDataLoaded((BlockEntity) (Object) this);
    }
}
