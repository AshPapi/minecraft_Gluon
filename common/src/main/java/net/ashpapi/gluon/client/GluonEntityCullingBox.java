package net.ashpapi.gluon.client;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;

public interface GluonEntityCullingBox {
    boolean gluon$isAffectedByCulling(Entity entity);

    AABB gluon$getCullingBox(Entity entity, float partialTick);

    boolean gluon$shouldShowName(Entity entity, double distanceToCameraSq);

    @Nullable Component gluon$getNameTag(Entity entity);
}
