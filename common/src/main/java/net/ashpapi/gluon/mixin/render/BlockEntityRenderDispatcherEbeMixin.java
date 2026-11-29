package net.ashpapi.gluon.mixin.render;

import net.ashpapi.gluon.client.ebe.GluonEbeRuntime;
import net.ashpapi.gluon.client.ebe.GluonSignTextBudget;
import net.ashpapi.gluon.client.occlusion.GluonOcclusionEngine;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BlockEntityRenderDispatcher.class, priority = 1500)
public abstract class BlockEntityRenderDispatcherEbeMixin {

    @Inject(method = "onResourceManagerReload", at = @At("RETURN"))
    private void gluon$clearEbeCacheOnReload(ResourceManager resourceManager, CallbackInfo ci) {
        GluonEbeRuntime.onResourceReload();
    }

    @Inject(method = "prepare", at = @At("RETURN"))
    private void gluon$prepareEbeFrameContext(Vec3 cameraPos, CallbackInfo ci) {
        if (cameraPos == null || GluonOcclusionEngine.isShadowPass()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ClientLevel cl = mc != null ? mc.level : null;
        GluonEbeRuntime.updateFrameContext(cameraPos.x, cameraPos.y, cameraPos.z, cl);
        GluonSignTextBudget.beginFrame();
    }
}
