package net.ashpapi.gluon.mixin.render;

import net.ashpapi.gluon.access.GluonMaskedBlockSubmit;
import net.minecraft.client.renderer.feature.BlockModelFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = BlockModelFeatureRenderer.Submit.class, priority = 1500)
public abstract class BlockModelSubmitMixin implements GluonMaskedBlockSubmit {

    @Unique
    private byte gluon$faceMask = (byte) 0x7F;

    @Override
    public byte gluon$getFaceMask() {
        return this.gluon$faceMask;
    }

    @Override
    public void gluon$setFaceMask(byte mask) {
        this.gluon$faceMask = mask;
    }
}
