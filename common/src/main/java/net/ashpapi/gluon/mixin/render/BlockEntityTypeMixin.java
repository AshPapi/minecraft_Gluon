package net.ashpapi.gluon.mixin.render;

import net.ashpapi.gluon.client.BlockEntityTypeRendererCache;
import net.ashpapi.gluon.config.GluonConfig;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = BlockEntityType.class, priority = 1500)
public abstract class BlockEntityTypeMixin implements BlockEntityTypeRendererCache {

    @Unique
    private volatile @Nullable Object gluon$rendererSlot;

    @Unique
    private volatile byte gluon$cullWhitelistState;

    @Override
    public @Nullable Object gluon$getRendererSlot() {
        return this.gluon$rendererSlot;
    }

    @Override
    public void gluon$setRenderer(@Nullable BlockEntityRenderer<?, ?> renderer) {
        this.gluon$rendererSlot = renderer != null ? renderer : GLUON$NO_RENDERER;
    }

    @Override
    public void gluon$resetWhitelistCache() {
        this.gluon$cullWhitelistState = 0;
    }

    @Override
    public boolean gluon$isCullWhitelisted() {
        byte st = this.gluon$cullWhitelistState;
        if (st != 0) {
            return st == 2;
        }
        Identifier id = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey((BlockEntityType<?>) (Object) this);
        boolean wl = id != null && GluonConfig.blockEntityCullWhitelistSet().contains(id.toString());
        this.gluon$cullWhitelistState = (byte) (wl ? 2 : 1);
        return wl;
    }
}
