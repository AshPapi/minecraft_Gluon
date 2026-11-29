package net.ashpapi.gluon.client.culling;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.rendertype.RenderType;

public interface GluonMaskedSubmitCollector {

    default void gluon$submitMaskedBlockModel(
            PoseStack poseStack,
            RenderType renderType,
            List<BlockStateModelPart> modelParts,
            int[] tintLayers,
            int lightCoords,
            int overlayCoords,
            int outlineColor,
            byte faceMask
    ) {
        ((OrderedSubmitNodeCollector) this).submitBlockModel(
                poseStack,
                renderType,
                modelParts,
                tintLayers,
                lightCoords,
                overlayCoords,
                outlineColor
        );
    }
}
