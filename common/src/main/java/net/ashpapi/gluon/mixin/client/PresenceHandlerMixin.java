package net.ashpapi.gluon.mixin.client;

import net.minecraft.client.gui.screens.social.PresenceHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PresenceHandler.class)
public abstract class PresenceHandlerMixin {

    @Unique
    private static final long GLUON$CHECK_INTERVAL_NANOS = 2_000_000_000L;

    @Unique
    private long gluon$lastCheckNanos;

    @Unique
    private boolean gluon$hasChecked;

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void gluon$throttlePresenceTick(CallbackInfo ci) {
        long now = System.nanoTime();
        if (this.gluon$hasChecked && (now - this.gluon$lastCheckNanos) < GLUON$CHECK_INTERVAL_NANOS) {
            ci.cancel();
            return;
        }
        this.gluon$hasChecked = true;
        this.gluon$lastCheckNanos = now;
    }

    @Inject(method = "tryUpdatePresence", at = @At("TAIL"))
    private void gluon$resetPresenceThrottle(CallbackInfo ci) {
        this.gluon$hasChecked = false;
    }
}
