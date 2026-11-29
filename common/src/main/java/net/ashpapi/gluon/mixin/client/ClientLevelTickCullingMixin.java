package net.ashpapi.gluon.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.ashpapi.gluon.access.GluonClientLivingTick;
import net.ashpapi.gluon.client.EntityTypeRendererCache;
import net.ashpapi.gluon.client.GluonEntityCullingBox;
import net.ashpapi.gluon.client.occlusion.GluonOcclusionEngine;
import net.ashpapi.gluon.config.GluonConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.ashpapi.gluon.platform.GluonRuntimeHooks;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = ClientLevel.class, priority = 1500)
public abstract class ClientLevelTickCullingMixin {

    @WrapOperation(
        method = "tickNonPassenger",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;tick()V"
        )
    )
    private void gluon$cullOccludedClientEntityTick(Entity entity, Operation<Void> original) {
        ClientLevel self = (ClientLevel) (Object) this;
        long gameTime = self.getGameTime();
        if (!GluonConfig.clientTickCulling()
                || entity == null
                || entity.tickCount < 10
                || entity.isPassenger()
                || entity.isVehicle()
                || GluonRuntimeHooks.INSTANCE.isMultipartEntity(entity)) {
            GluonOcclusionEngine.recordClientEntityTick(gameTime, false);
            original.call(entity);
            return;
        }
        EntityTypeRendererCache typeCache = (EntityTypeRendererCache) entity.getType();
        if (!typeCache.gluon$isTickCullAllowed(entity)) {
            GluonOcclusionEngine.recordClientEntityTick(gameTime, false);
            original.call(entity);
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        EntityRenderer<?, ?> cachedRenderer = typeCache.gluon$getRenderer();
        if (cachedRenderer == null && mc != null && mc.getEntityRenderDispatcher() != null) {
            cachedRenderer = mc.getEntityRenderDispatcher().getRenderer(entity);
        }
        if (cachedRenderer instanceof GluonEntityCullingBox bp && !bp.gluon$isAffectedByCulling(entity)) {
            GluonOcclusionEngine.recordClientEntityTick(gameTime, false);
            original.call(entity);
            return;
        }
        if (entity instanceof LivingEntity living && (living.hurtTime > 0 || living.deathTime > 0 || living.isDeadOrDying())) {
            GluonOcclusionEngine.recordClientEntityTick(gameTime, false);
            original.call(entity);
            return;
        }
        if (entity instanceof Leashable leashable && leashable.getLeashHolder() != null) {
            GluonOcclusionEngine.recordClientEntityTick(gameTime, false);
            original.call(entity);
            return;
        }
        if (mc != null && (entity == mc.getCameraEntity() || entity == mc.player || mc.shouldEntityAppearGlowing(entity))) {
            GluonOcclusionEngine.recordClientEntityTick(gameTime, false);
            original.call(entity);
            return;
        }

        double minDist = GluonConfig.tickCullingMinDistance();
        if (!GluonOcclusionEngine.isEntityOccludedForClientTick(self, entity, minDist * minDist)) {
            GluonOcclusionEngine.recordClientEntityTick(gameTime, false);
            original.call(entity);
            return;
        }

        GluonOcclusionEngine.recordClientEntityTick(gameTime, true);
        if (entity instanceof GluonClientLivingTick livingTick) {
            livingTick.gluon$clientMinimalLivingStep();
        }
    }
}
