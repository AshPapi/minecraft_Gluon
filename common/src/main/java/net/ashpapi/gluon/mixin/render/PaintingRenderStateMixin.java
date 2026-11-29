package net.ashpapi.gluon.mixin.render;

import net.ashpapi.gluon.access.GluonPaintingCullState;
import net.minecraft.client.renderer.entity.state.PaintingRenderState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = PaintingRenderState.class, priority = 1500)
public abstract class PaintingRenderStateMixin implements GluonPaintingCullState {

    @Unique
    private long gluon$solidBackMask = 0L;

    @Unique
    private boolean @Nullable [] gluon$largeSolidBack = null;

    @Unique
    private byte gluon$occludedEdgesMask = 0;

    @Override
    public long gluon$getSolidBackMask() {
        return this.gluon$solidBackMask;
    }

    @Override
    public void gluon$setSolidBackMask(long mask) {
        this.gluon$solidBackMask = mask;
    }

    @Override
    public boolean @Nullable [] gluon$getLargeSolidBack() {
        return this.gluon$largeSolidBack;
    }

    @Override
    public void gluon$setLargeSolidBack(boolean @Nullable [] mask) {
        this.gluon$largeSolidBack = mask;
    }

    @Override
    public byte gluon$getOccludedEdgesMask() {
        return this.gluon$occludedEdgesMask;
    }

    @Override
    public void gluon$setOccludedEdgesMask(byte mask) {
        this.gluon$occludedEdgesMask = mask;
    }
}
