package net.ashpapi.gluon.mixin.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.ashpapi.gluon.client.GluonEntityCullingBox;
import net.ashpapi.gluon.client.occlusion.GluonOcclusionEngine;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = EntityRenderer.class, priority = 1500)
public abstract class EntityRendererCullingBoxMixin<T extends Entity, S extends EntityRenderState> implements GluonEntityCullingBox {

    @Shadow
    protected abstract boolean affectedByCulling(T entity);

    @Shadow
    protected abstract AABB getBoundingBoxForCulling(T entity, float partialTick);

    @Shadow
    protected abstract boolean shouldShowName(T entity, double distanceToCameraSq);

    @Shadow
    protected abstract @Nullable Component getNameTag(T entity);

    @WrapOperation(
        method = "shouldRender",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;getBoundingBoxForCulling(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/world/phys/AABB;",
            ordinal = 0
        )
    )
    private AABB gluon$captureCullingBoxInShouldRender(
            EntityRenderer<T, S> self,
            T entity,
            float partialTick,
            Operation<AABB> original
    ) {
        AABB box = original.call(self, entity, partialTick);
        if (self == (Object) this && entity != null) {
            GluonOcclusionEngine.captureEntityCullingBox(entity.getId(), box);
        }
        return box;
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean gluon$isAffectedByCulling(Entity entity) {
        return this.affectedByCulling((T) entity);
    }

    @Override
    @SuppressWarnings("unchecked")
    public AABB gluon$getCullingBox(Entity entity, float partialTick) {
        return this.getBoundingBoxForCulling((T) entity, partialTick);
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean gluon$shouldShowName(Entity entity, double distanceToCameraSq) {
        return this.shouldShowName((T) entity, distanceToCameraSq);
    }

    @Override
    @SuppressWarnings("unchecked")
    public @Nullable Component gluon$getNameTag(Entity entity) {
        return this.getNameTag((T) entity);
    }
}
