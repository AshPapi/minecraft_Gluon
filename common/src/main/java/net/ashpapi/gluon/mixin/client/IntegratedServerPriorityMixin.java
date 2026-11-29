package net.ashpapi.gluon.mixin.client;

import net.ashpapi.gluon.config.GluonConfig;
import net.minecraft.client.server.IntegratedServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = IntegratedServer.class, priority = 1500)
public abstract class IntegratedServerPriorityMixin {

    @Inject(method = "initServer", at = @At("HEAD"))
    private void gluon$lowerIntegratedServerThreadPriority(CallbackInfoReturnable<Boolean> cir) {
        if (!GluonConfig.modernFix()) {
            return;
        }
        Thread thread = Thread.currentThread();
        int current = thread.getPriority();
        int target = Math.min(current, Thread.NORM_PRIORITY - 1);
        if (target < current && target >= Thread.MIN_PRIORITY) {
            thread.setPriority(target);
        }
    }
}
