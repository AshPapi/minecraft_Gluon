package net.ashpapi.gluon.mixin.client;

import net.ashpapi.gluon.client.ebe.GluonEbeRuntime;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = EnderChestBlockEntity.class, priority = 1500)
public abstract class EnderChestEbeClientMixin {

    @Inject(method = "lidAnimateTick", at = @At("TAIL"))
    private static void gluon$syncEnderChestEbeOnTick(
            Level level,
            BlockPos pos,
            BlockState state,
            EnderChestBlockEntity chest,
            CallbackInfo ci
    ) {
        GluonEbeRuntime.syncAnimatedBlockEntity(chest);
    }

    @Inject(method = "triggerEvent", at = @At("RETURN"))
    private void gluon$syncEnderChestEbeOnEvent(int id, int type, CallbackInfoReturnable<Boolean> cir) {
        GluonEbeRuntime.syncAnimatedBlockEntity((BlockEntity) (Object) this);
    }
}
