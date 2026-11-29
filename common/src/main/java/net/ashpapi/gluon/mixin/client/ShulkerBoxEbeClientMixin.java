package net.ashpapi.gluon.mixin.client;

import net.ashpapi.gluon.client.ebe.GluonEbeRuntime;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ShulkerBoxBlockEntity.class, priority = 1500)
public abstract class ShulkerBoxEbeClientMixin {

    @Inject(method = "tick", at = @At("TAIL"))
    private static void gluon$syncShulkerEbeOnTick(
            Level level,
            BlockPos pos,
            BlockState state,
            ShulkerBoxBlockEntity shulker,
            CallbackInfo ci
    ) {
        if (level.isClientSide()) {
            GluonEbeRuntime.syncAnimatedBlockEntity(shulker);
        }
    }

    @Inject(method = "triggerEvent", at = @At("RETURN"))
    private void gluon$syncShulkerEbeOnEvent(int id, int type, CallbackInfoReturnable<Boolean> cir) {
        GluonEbeRuntime.syncAnimatedBlockEntity((BlockEntity) (Object) this);
    }
}
