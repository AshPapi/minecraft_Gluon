package net.ashpapi.gluon.neoforge.mixin.worldgen;

import java.util.List;
import net.ashpapi.gluon.worldgen.GluonDebugStatesCache;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.DebugLevelSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DebugLevelSource.class, priority = 1500)
public abstract class NeoForgeDebugLevelSourceMixin {

    @Shadow
    private static List<BlockState> ALL_BLOCKS;

    @Inject(method = "initValidStates", at = @At("RETURN"))
    private static void gluon$refreshValidStatesArray(CallbackInfo ci) {
        GluonDebugStatesCache.refresh(ALL_BLOCKS);
    }
}
