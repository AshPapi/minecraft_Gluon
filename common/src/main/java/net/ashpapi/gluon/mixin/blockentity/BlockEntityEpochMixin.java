package net.ashpapi.gluon.mixin.blockentity;

import net.ashpapi.gluon.access.GluonEpochContainer;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BlockEntity.class, priority = 1500)
public abstract class BlockEntityEpochMixin {

    @Inject(method = "setChanged()V", at = @At("HEAD"))
    private void gluon$onSetChanged(CallbackInfo ci) {
        if ((Object) this instanceof GluonEpochContainer epochContainer) {
            epochContainer.gluon$incrementEpoch();
        }
    }
}
