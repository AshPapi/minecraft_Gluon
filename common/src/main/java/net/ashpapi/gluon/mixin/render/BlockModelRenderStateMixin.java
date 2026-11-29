package net.ashpapi.gluon.mixin.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import net.ashpapi.gluon.client.culling.GluonMaskedBlockModelState;
import net.ashpapi.gluon.client.culling.GluonMaskedSubmitCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.util.LightCoordsUtil;
import org.joml.Matrix4fc;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BlockModelRenderState.class, priority = 1500)
public abstract class BlockModelRenderStateMixin implements GluonMaskedBlockModelState {

    @Shadow
    @Final
    public static int[] EMPTY_TINTS;

    @Shadow
    private @Nullable List<BlockStateModelPart> modelParts;

    @Shadow
    private @Nullable Matrix4fc transformation;

    @Shadow
    private @Nullable SpecialModelRenderer<?> specialRenderer;

    @Shadow
    private @Nullable Matrix4fc specialRendererTransformation;

    @Shadow
    private @Nullable IntList tintLayers;

    @Shadow
    public int blockLightCoords;

    @Unique
    private int @Nullable [] gluon$cachedTints;

    @Unique
    private int gluon$cachedTintSize = -1;

    @Shadow
    public abstract boolean isEmpty();

    @Shadow
    public abstract void submitWithZOffset(
            PoseStack poseStack,
            SubmitNodeCollector collector,
            int lightCoords,
            int overlayCoords,
            int outlineColor
    );

    @Shadow
    private static void submitSpecialRenderer(
            SpecialModelRenderer<?> specialRenderer,
            PoseStack poseStack,
            SubmitNodeCollector collector,
            int lightCoords,
            int overlayCoords,
            int outlineColor
    ) {
        throw new AssertionError();
    }

    @Inject(method = "clear", at = @At("RETURN"))
    private void gluon$invalidateTintArrayCache(CallbackInfo ci) {
        this.gluon$cachedTintSize = -1;
    }

    @Override
    public int[] gluon$resolveTintArray(@Nullable IntList list) {
        if (list == null || list.isEmpty()) {
            return EMPTY_TINTS;
        }
        int size = list.size();
        int[] cached = this.gluon$cachedTints;
        if (this.gluon$cachedTintSize == size && cached != null && cached.length == size) {
            return cached;
        }
        if (cached == null || cached.length != size) {
            cached = new int[size];
            this.gluon$cachedTints = cached;
        }
        list.getElements(0, cached, 0, size);
        this.gluon$cachedTintSize = size;
        return cached;
    }

    @WrapOperation(
            method = "submitModel",
            at = @At(
                    value = "INVOKE",
                    target = "Lit/unimi/dsi/fastutil/ints/IntList;toArray([I)[I"
            )
    )
    private int[] gluon$reuseTintArray(IntList instance, int[] fallback, Operation<int[]> original) {
        return this.gluon$resolveTintArray(instance);
    }

    @Override
    public void gluon$submitWithZOffsetMasked(
            PoseStack poseStack,
            SubmitNodeCollector collector,
            int lightCoords,
            int overlayCoords,
            int outlineColor,
            byte faceMask
    ) {
        List<BlockStateModelPart> parts = this.modelParts;
        boolean shouldDraw = (faceMask & 0x7F) != 0 || outlineColor != 0;
        if (parts != null && !parts.isEmpty()) {
            if (shouldDraw) {
                RenderType rt = RenderTypes.entitySolidZOffsetForward(TextureAtlas.LOCATION_BLOCKS);
                List<BlockStateModelPart> copiedParts = new ObjectArrayList<>(parts);
                int[] tints = this.gluon$resolveTintArray(this.tintLayers);
                int combinedLight = LightCoordsUtil.max(lightCoords, this.blockLightCoords);
                Matrix4fc xf = this.transformation;
                GluonMaskedSubmitCollector maskedCollector = (GluonMaskedSubmitCollector) collector;
                if (xf != null) {
                    poseStack.pushPose();
                    poseStack.mulPose(xf);
                    maskedCollector.gluon$submitMaskedBlockModel(
                            poseStack, rt, copiedParts, tints, combinedLight, overlayCoords, outlineColor, faceMask
                    );
                    poseStack.popPose();
                } else {
                    maskedCollector.gluon$submitMaskedBlockModel(
                            poseStack, rt, copiedParts, tints, combinedLight, overlayCoords, outlineColor, faceMask
                    );
                }
            }
        } else if (shouldDraw && this.specialRenderer == null && !this.isEmpty()) {
            this.submitWithZOffset(poseStack, collector, lightCoords, overlayCoords, outlineColor);
            return;
        }
        SpecialModelRenderer<?> special = this.specialRenderer;
        if (special != null) {
            int specialLight = LightCoordsUtil.max(lightCoords, this.blockLightCoords);
            Matrix4fc specialXf = this.specialRendererTransformation;
            if (specialXf != null) {
                poseStack.pushPose();
                poseStack.mulPose(specialXf);
                submitSpecialRenderer(special, poseStack, collector, specialLight, overlayCoords, outlineColor);
                poseStack.popPose();
            } else {
                submitSpecialRenderer(special, poseStack, collector, specialLight, overlayCoords, outlineColor);
            }
        }
    }
}
