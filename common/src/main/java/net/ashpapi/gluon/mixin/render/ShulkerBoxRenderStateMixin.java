package net.ashpapi.gluon.mixin.render;

import net.ashpapi.gluon.access.GluonShulkerRenderState;
import net.minecraft.client.renderer.blockentity.state.ShulkerBoxRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = ShulkerBoxRenderState.class, priority = 1500)
public abstract class ShulkerBoxRenderStateMixin implements GluonShulkerRenderState {

    @Unique
    private boolean gluon$bottomOccluded = false;

    @Override
    public boolean gluon$isBottomOccluded() {
        return this.gluon$bottomOccluded;
    }

    @Override
    public void gluon$setBottomOccluded(boolean occluded) {
        this.gluon$bottomOccluded = occluded;
    }
}
