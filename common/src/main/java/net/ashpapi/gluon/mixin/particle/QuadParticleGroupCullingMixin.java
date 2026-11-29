package net.ashpapi.gluon.mixin.particle;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.ashpapi.gluon.client.occlusion.GluonOcclusionEngine;
import net.ashpapi.gluon.config.GluonConfig;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.QuadParticleGroup;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = QuadParticleGroup.class, priority = 1500)
public abstract class QuadParticleGroupCullingMixin {

    @Unique
    private boolean gluon$frameShadow;

    @Unique
    private @Nullable ClientLevel gluon$frameLevel;

    @Unique
    private @Nullable Vec3 gluon$frameCamPos;

    @Unique
    private double gluon$maxDirectRenderDistSqr;

    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void gluon$beginParticleGroupExtract(
            Frustum frustum,
            Camera camera,
            float partialTick,
            CallbackInfoReturnable<ParticleGroupRenderState> cir
    ) {
        this.gluon$frameShadow = GluonOcclusionEngine.shouldSkipParticleCulling(frustum);
        Minecraft mc = Minecraft.getInstance();
        this.gluon$frameLevel = mc != null ? mc.level : null;
        this.gluon$frameCamPos = camera != null ? camera.position() : null;
        double lodSqr = GluonConfig.particleLodDistanceSqr();
        int renderChunks = (mc != null && mc.options != null) ? mc.options.getEffectiveRenderDistance() : 12;
        double chunkLim = renderChunks * 16.0;
        this.gluon$maxDirectRenderDistSqr = Math.max(lodSqr, chunkLim * chunkLim);
    }

    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private void gluon$endParticleGroupExtract(
            Frustum frustum,
            Camera camera,
            float partialTick,
            CallbackInfoReturnable<ParticleGroupRenderState> cir
    ) {
        this.gluon$frameLevel = null;
        this.gluon$frameCamPos = null;
    }

    @WrapOperation(
        method = "extractRenderState",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/culling/Frustum;pointInFrustum(DDD)Z"
        )
    )
    private boolean gluon$cullOccludedParticle(
            Frustum frustum,
            double x,
            double y,
            double z,
            Operation<Boolean> original,
            @Local SingleQuadParticle particle,
            @Local(argsOnly = true) float partialTick
    ) {
        boolean shadow = this.gluon$frameShadow;
        Vec3 camPos = this.gluon$frameCamPos;
        if (!shadow && camPos != null) {
            double dx = x - camPos.x;
            double dy = y - camPos.y;
            double dz = z - camPos.z;
            if (dx * dx + dy * dy + dz * dz > this.gluon$maxDirectRenderDistSqr) {
                GluonOcclusionEngine.recordFrustumCulledParticle();
                return false;
            }
        }
        if (original.call(frustum, x, y, z)) {
            if (shadow) {
                return true;
            }
            ClientLevel level = this.gluon$frameLevel;
            if (level == null || camPos == null) {
                return true;
            }
            float quadSize = particle != null ? particle.getQuadSize(partialTick) : 0.0F;
            if (quadSize > 3.0F) {
                return true;
            }
            if (quadSize > 0.5F) {
                return !GluonOcclusionEngine.isLargeParticleOccluded(level, camPos, x, y, z, Math.min(quadSize, 8.0F));
            }
            return !GluonOcclusionEngine.isParticleOccluded(level, camPos, x, y, z);
        }

        float quadSize = (!shadow && particle != null) ? particle.getQuadSize(partialTick) : 0.0F;
        if (quadSize > 0.5F) {
            double r = Math.min(quadSize, 8.0F);
            if (GluonOcclusionEngine.isBoxInFrustum(frustum, x - r, y - r, z - r, x + r, y + r, z + r)) {
                if (shadow || quadSize > 3.0F) {
                    return true;
                }
                ClientLevel level = this.gluon$frameLevel;
                if (level == null || camPos == null) {
                    return true;
                }
                return !GluonOcclusionEngine.isLargeParticleOccluded(level, camPos, x, y, z, r);
            }
        }

        if (!shadow) {
            GluonOcclusionEngine.recordFrustumCulledParticle();
        }
        return false;
    }
}
