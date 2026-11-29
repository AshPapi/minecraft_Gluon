package net.ashpapi.gluon.client;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import org.jspecify.annotations.Nullable;

public interface BlockEntityTypeRendererCache {

    Object GLUON$NO_RENDERER = new Object();

    @Nullable Object gluon$getRendererSlot();

    void gluon$setRenderer(@Nullable BlockEntityRenderer<?, ?> renderer);

    void gluon$resetWhitelistCache();

    boolean gluon$isCullWhitelisted();
}
