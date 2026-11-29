package net.ashpapi.gluon.mixin.client;

import net.ashpapi.gluon.access.GluonParticleEngineAccess;
import net.ashpapi.gluon.client.occlusion.GluonOcclusionEngine;
import net.ashpapi.gluon.config.GluonConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ClientLevel.class, priority = 1500)
public abstract class ClientLevelParticleSpawnMixin {

    @Shadow
    @Final
    private Minecraft minecraft;

    @ModifyConstant(method = "doAddParticle", constant = @Constant(doubleValue = 1024.0D))
    private double gluon$configuredParticleSpawnDistanceSqr(double vanillaDistSqr) {
        return GluonConfig.particleLodDistanceSqr();
    }

    @Inject(method = "doAddParticle", at = @At("HEAD"), cancellable = true)
    private void gluon$filterDecorativeParticleSpawn(
            ParticleOptions options,
            boolean overrideLimiter,
            boolean alwaysShow,
            double x,
            double y,
            double z,
            double xd,
            double yd,
            double zd,
            CallbackInfo ci
    ) {
        if (overrideLimiter || alwaysShow) {
            return;
        }
        ClientLevel self = (ClientLevel) (Object) this;
        if (!GluonOcclusionEngine.isWithinParticleLod(self, x, y, z)) {
            ci.cancel();
            return;
        }
        if (this.minecraft != null
                && this.minecraft.particleEngine instanceof GluonParticleEngineAccess access
                && access.gluon$isSingleQuadsSaturated()
                && GluonOcclusionEngine.isPointOutsideLastFrustum(x, y, z, 2.0)) {
            ci.cancel();
        }
    }
}
