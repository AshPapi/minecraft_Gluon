package net.ashpapi.gluon.client;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.Nullable;

public interface EntityTypeRendererCache {

    Object GLUON$NO_RENDERER = new Object();

    @Nullable Object gluon$getRendererSlot();

    @Nullable EntityRenderer<?, ?> gluon$getRenderer();

    void gluon$setRenderer(@Nullable EntityRenderer<?, ?> renderer);

    boolean gluon$isCullWhitelisted();

    boolean gluon$isTickCullAllowed(Entity sample);
}
