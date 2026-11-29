package net.ashpapi.gluon.mixin.client;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Camera.class, priority = 1500)
public abstract class CameraMixin {

    @Unique
    private FogType gluon$cachedFluidInCamera;

    @Inject(method = "setLevel", at = @At("HEAD"))
    private void gluon$onSetLevel(ClientLevel level, CallbackInfo ci) {
        this.gluon$cachedFluidInCamera = null;
    }

    @Inject(method = "update", at = @At("HEAD"))
    private void gluon$onUpdate(DeltaTracker deltaTracker, CallbackInfo ci) {
        this.gluon$cachedFluidInCamera = null;
    }

    @Inject(method = "setPosition(DDD)V", at = @At("HEAD"))
    private void gluon$onSetPositionCoords(double x, double y, double z, CallbackInfo ci) {
        this.gluon$cachedFluidInCamera = null;
    }

    @Inject(method = "setPosition(Lnet/minecraft/world/phys/Vec3;)V", at = @At("HEAD"))
    private void gluon$onSetPosition(Vec3 pos, CallbackInfo ci) {
        this.gluon$cachedFluidInCamera = null;
    }

    @Inject(method = "reset", at = @At("HEAD"))
    private void gluon$onReset(CallbackInfo ci) {
        this.gluon$cachedFluidInCamera = null;
    }

    @Inject(method = "getFluidInCamera", at = @At("HEAD"), cancellable = true)
    private void gluon$getCachedFluidInCamera(CallbackInfoReturnable<FogType> cir) {
        FogType cached = this.gluon$cachedFluidInCamera;
        if (cached != null) {
            cir.setReturnValue(cached);
        }
    }

    @Inject(method = "getFluidInCamera", at = @At("RETURN"))
    private void gluon$storeFluidInCamera(CallbackInfoReturnable<FogType> cir) {
        this.gluon$cachedFluidInCamera = cir.getReturnValue();
    }
}
