package net.ashpapi.gluon.mixin.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BeehiveBlockEntity.class, priority = 1500)
public abstract class FastBeehiveMixin {

    @Inject(
        method = "serverTick",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void gluon$fastBeehiveServerTick(
            Level level,
            BlockPos pos,
            BlockState state,
            BeehiveBlockEntity beehive,
            CallbackInfo ci
    ) {
        if (beehive.isEmpty()) {
            ci.cancel();
        }
    }
}
