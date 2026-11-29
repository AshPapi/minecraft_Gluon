package net.ashpapi.gluon.mixin.render;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.ashpapi.gluon.client.culling.GluonMaskedSubmitCollector;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value = SubmitNodeStorage.class, priority = 1500)
public abstract class SubmitNodeStorageMixin implements GluonMaskedSubmitCollector {

    @Shadow
    public abstract SubmitNodeCollection order(int order);

    @Override
    public void gluon$submitMaskedBlockModel(
            PoseStack poseStack,
            RenderType renderType,
            List<BlockStateModelPart> modelParts,
            int[] tintLayers,
            int lightCoords,
            int overlayCoords,
            int outlineColor,
            byte faceMask
    ) {
        ((GluonMaskedSubmitCollector) this.order(0)).gluon$submitMaskedBlockModel(
                poseStack,
                renderType,
                modelParts,
                tintLayers,
                lightCoords,
                overlayCoords,
                outlineColor,
                faceMask
        );
    }
}
