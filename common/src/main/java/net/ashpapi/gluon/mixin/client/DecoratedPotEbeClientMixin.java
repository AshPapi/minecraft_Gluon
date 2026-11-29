package net.ashpapi.gluon.mixin.client;

import net.ashpapi.gluon.client.ebe.GluonEbeRuntime;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.storage.ValueInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = DecoratedPotBlockEntity.class, priority = 1500)
public abstract class DecoratedPotEbeClientMixin {

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void gluon$rebuildPotOnClientDataLoaded(ValueInput input, CallbackInfo ci) {
        GluonEbeRuntime.onClientBlockEntityDataLoaded((BlockEntity) (Object) this);
    }

    @Inject(method = "triggerEvent", at = @At("RETURN"))
    private void gluon$syncPotWobbleStart(int id, int type, CallbackInfoReturnable<Boolean> cir) {
        if (Boolean.TRUE.equals(cir.getReturnValue())) {
            GluonEbeRuntime.onDecoratedPotWobbleStart((DecoratedPotBlockEntity) (Object) this);
        }
    }
}
