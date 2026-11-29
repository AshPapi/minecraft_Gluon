package net.ashpapi.gluon.mixin.render;

import net.ashpapi.gluon.access.GluonCullableDecorationState;
import net.ashpapi.gluon.access.GluonLodEntityRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = EntityRenderState.class, priority = 1500)
public abstract class EntityRenderStateMixin implements GluonLodEntityRenderState, GluonCullableDecorationState {

    @Unique
    private boolean gluon$farLod = false;

    @Unique
    private boolean gluon$backOccluded = false;

    @Override
    public boolean gluon$isFarLod() {
        return this.gluon$farLod;
    }

    @Override
    public void gluon$setFarLod(boolean farLod) {
        this.gluon$farLod = farLod;
    }

    @Override
    public boolean gluon$isBackOccluded() {
        return this.gluon$backOccluded;
    }

    @Override
    public void gluon$setBackOccluded(boolean occluded) {
        this.gluon$backOccluded = occluded;
    }
}
