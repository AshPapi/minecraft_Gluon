package net.ashpapi.gluon.fabric.mixin.render;

import net.ashpapi.gluon.client.occlusion.GluonBlockEntityCullHelper;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BlockEntityRenderDispatcher.class, priority = 1500)
public abstract class FabricBlockEntityRenderDispatcherMixin {

    @Shadow
    private Vec3 cameraPos;

    @Inject(
            method = "tryExtractRenderState(Lnet/minecraft/world/level/block/entity/BlockEntity;FLnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;Z)Lnet/minecraft/client/renderer/blockentity/state/BlockEntityRenderState;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/blockentity/BlockEntityRenderer;createRenderState()Lnet/minecraft/client/renderer/blockentity/state/BlockEntityRenderState;"
            ),
            cancellable = true
    )
    private <E extends BlockEntity, S extends BlockEntityRenderState> void gluon$occlusionCullBlockEntity(
            E blockEntity,
            float partialTick,
            ModelFeatureRenderer.@Nullable CrumblingOverlay crumblingOverlay,
            boolean renderOffScreen,
            CallbackInfoReturnable<@Nullable S> cir
    ) {
        if (GluonBlockEntityCullHelper.shouldCullBlockEntity(
                (BlockEntityRenderDispatcher) (Object) this,
                blockEntity,
                partialTick,
                crumblingOverlay,
                renderOffScreen,
                null,
                this.cameraPos
        )) {
            cir.setReturnValue(null);
        }
    }
}
