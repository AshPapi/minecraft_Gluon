package net.ashpapi.gluon.client.culling;

import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import org.jspecify.annotations.Nullable;

public interface GluonMaskedBlockModelState {

    default int[] gluon$resolveTintArray(@Nullable IntList list) {
        return BlockModelRenderState.EMPTY_TINTS;
    }

    default void gluon$submitWithZOffsetMasked(
            PoseStack poseStack,
            SubmitNodeCollector collector,
            int lightCoords,
            int overlayCoords,
            int outlineColor,
            byte faceMask
    ) {
    }
}
