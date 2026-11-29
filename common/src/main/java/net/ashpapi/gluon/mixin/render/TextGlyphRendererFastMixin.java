package net.ashpapi.gluon.mixin.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.ashpapi.gluon.client.GluonTextBatchContext;
import net.minecraft.client.renderer.feature.TextFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.client.renderer.feature.TextFeatureRenderer$GlyphRenderer", priority = 1500)
public abstract class TextGlyphRendererFastMixin {

    @Unique
    private int gluon$cachedGen;

    @Unique
    private @Nullable RenderType gluon$cachedRenderType;

    @Unique
    private @Nullable VertexConsumer gluon$cachedConsumer;

    @WrapOperation(
        method = "acceptRenderable",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/feature/TextFeatureRenderer;getVertexBuilder(Lnet/minecraft/client/renderer/rendertype/RenderType;)Lcom/mojang/blaze3d/vertex/VertexConsumer;"
        )
    )
    private VertexConsumer gluon$cacheLastGlyphVertexConsumer(
            TextFeatureRenderer renderer,
            RenderType renderType,
            Operation<VertexConsumer> original
    ) {
        int gen = GluonTextBatchContext.currentGeneration();
        if (gen != 0 && gen == this.gluon$cachedGen && renderType == this.gluon$cachedRenderType && renderType != null) {
            VertexConsumer cached = this.gluon$cachedConsumer;
            if (cached != null) {
                return cached;
            }
        }
        VertexConsumer consumer = original.call(renderer, renderType);
        if (gen != 0 && renderType != null && consumer != null && renderType.canConsolidateConsecutiveGeometry()) {
            this.gluon$cachedGen = gen;
            this.gluon$cachedRenderType = renderType;
            this.gluon$cachedConsumer = consumer;
        } else {
            this.gluon$cachedRenderType = null;
            this.gluon$cachedConsumer = null;
        }
        return consumer;
    }
}
