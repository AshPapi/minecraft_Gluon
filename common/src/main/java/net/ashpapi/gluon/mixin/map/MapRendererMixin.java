package net.ashpapi.gluon.mixin.map;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.ashpapi.gluon.access.GluonMapOpacity;
import net.ashpapi.gluon.access.GluonMapRenderState;
import net.ashpapi.gluon.client.MapDecorationCache;
import net.ashpapi.gluon.client.map.GluonMapAtlasManager;
import net.ashpapi.gluon.config.GluonConfig;
import net.minecraft.client.renderer.MapRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MapRenderer.class, priority = 1500)
public abstract class MapRendererMixin {

    @Shadow
    @Final
    private TextureAtlas decorationSprites;

    @WrapOperation(
            method = "extractRenderState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/MapRenderer;extractDecorationRenderState(Lnet/minecraft/world/level/saveddata/maps/MapDecoration;)Lnet/minecraft/client/renderer/state/MapRenderState$MapDecorationRenderState;"
            )
    )
    private MapRenderState.MapDecorationRenderState gluon$cachedDecorationRenderState(
            MapRenderer renderer,
            MapDecoration decoration,
            Operation<MapRenderState.MapDecorationRenderState> original
    ) {
        return MapDecorationCache.getOrCreate(decoration, this.decorationSprites);
    }

    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private void gluon$extractMapOpacityAndAtlas(
            MapId mapId,
            MapItemSavedData mapData,
            MapRenderState renderState,
            CallbackInfo ci
    ) {
        if (renderState instanceof GluonMapRenderState mrs) {
            boolean trans = !(mapData instanceof GluonMapOpacity op) || op.gluon$hasTransparency();
            mrs.gluon$setHasTransparency(trans);
            if (mapId != null && GluonConfig.mapAtlas()) {
                GluonMapAtlasManager.populateRenderState(mapId.id(), mrs);
            } else {
                mrs.gluon$setAtlasRegion(null, 0.0F, 0.0F, 1.0F, 1.0F);
            }
        }
    }

    @WrapOperation(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitCustomGeometry(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;Lnet/minecraft/client/renderer/SubmitNodeCollector$CustomGeometryRenderer;)V",
                    ordinal = 0
            )
    )
    private void gluon$submitMapQuadFromAtlas(
            SubmitNodeCollector collector,
            PoseStack poseStack,
            RenderType defaultRenderType,
            SubmitNodeCollector.CustomGeometryRenderer defaultGeometry,
            Operation<Void> original,
            @Local(argsOnly = true) MapRenderState renderState,
            @Local(argsOnly = true) int packedLight
    ) {
        if (renderState instanceof GluonMapRenderState mrs) {
            Identifier atlasLoc = mrs.gluon$getAtlasTexture();
            if (atlasLoc != null) {
                float u0 = mrs.gluon$getAtlasU0();
                float v0 = mrs.gluon$getAtlasV0();
                float u1 = mrs.gluon$getAtlasU1();
                float v1 = mrs.gluon$getAtlasV1();
                original.call(
                        collector,
                        poseStack,
                        RenderTypes.text(atlasLoc),
                        (SubmitNodeCollector.CustomGeometryRenderer) (pose, vc) -> {
                            vc.addVertex(pose, 0.0F, 128.0F, -0.01F).setColor(-1).setUv(u0, v1).setLight(packedLight);
                            vc.addVertex(pose, 128.0F, 128.0F, -0.01F).setColor(-1).setUv(u1, v1).setLight(packedLight);
                            vc.addVertex(pose, 128.0F, 0.0F, -0.01F).setColor(-1).setUv(u1, v0).setLight(packedLight);
                            vc.addVertex(pose, 0.0F, 0.0F, -0.01F).setColor(-1).setUv(u0, v0).setLight(packedLight);
                        }
                );
                return;
            }
        }
        original.call(collector, poseStack, defaultRenderType, defaultGeometry);
    }
}
