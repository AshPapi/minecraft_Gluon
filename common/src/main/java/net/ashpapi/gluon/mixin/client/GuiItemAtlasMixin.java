package net.ashpapi.gluon.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.textures.GpuTexture;
import net.ashpapi.gluon.client.GluonAnimatedItemAtlasHook;
import net.minecraft.client.gui.render.GuiItemAtlas;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import org.joml.Vector4fc;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = GuiItemAtlas.class, priority = 1500)
public abstract class GuiItemAtlasMixin implements GluonAnimatedItemAtlasHook {

    @Shadow
    @Final
    private GpuTexture texture;

    @Shadow
    @Final
    private GpuTexture depthTexture;

    @Unique
    private @Nullable GuiItemAtlas gluon$animatedDelegate;

    @Unique
    private boolean gluon$isAnimatedAtlas;

    @Unique
    private boolean gluon$needsFrameClear;

    @Unique
    private boolean gluon$clearedThisFrame;

    @Override
    public void gluon$setAnimatedDelegate(@Nullable GuiItemAtlas delegate) {
        this.gluon$animatedDelegate = delegate;
    }

    @Override
    public void gluon$markAsAnimatedAtlas(boolean needsClearThisFrame) {
        this.gluon$isAnimatedAtlas = true;
        this.gluon$needsFrameClear = needsClearThisFrame;
        if (!needsClearThisFrame) {
            this.gluon$clearedThisFrame = true;
        } else {
            this.gluon$clearedThisFrame = false;
        }
    }

    @WrapMethod(method = "getOrUpdate")
    private GuiItemAtlas.@Nullable SlotView gluon$routeAnimatedOrLazyClear(
            TrackingItemStackRenderState state,
            Operation<GuiItemAtlas.SlotView> original
    ) {
        GuiItemAtlas delegate = this.gluon$animatedDelegate;
        if (delegate != null && state != null && state.isAnimated()) {
            return delegate.getOrUpdate(state);
        }
        if (this.gluon$isAnimatedAtlas && this.gluon$needsFrameClear && !this.gluon$clearedThisFrame) {
            this.gluon$clearedThisFrame = true;
            this.gluon$needsFrameClear = false;
            RenderSystem.getDevice()
                    .createCommandEncoder()
                    .clearColorAndDepthTextures(this.texture, GuiRenderer.CLEAR_COLOR, this.depthTexture, 0.0);
        }
        return original.call(state);
    }

    @WrapOperation(
        method = "drawToSlot",
        at = @At(
            value = "INVOKE",
            target = "Lcom/mojang/renderpearl/api/commands/CommandEncoder;clearColorAndDepthTextures(Lcom/mojang/renderpearl/api/textures/GpuTexture;Lorg/joml/Vector4fc;Lcom/mojang/renderpearl/api/textures/GpuTexture;DIIIII)V"
        )
    )
    private void gluon$skipRedundantPerSlotClear(
            CommandEncoder encoder,
            GpuTexture colorTex,
            Vector4fc clearColor,
            GpuTexture depthTex,
            double clearDepth,
            int x,
            int y,
            int width,
            int height,
            int mipLevel,
            Operation<Void> original
    ) {
        if (this.gluon$isAnimatedAtlas && this.gluon$clearedThisFrame) {
            return;
        }
        original.call(encoder, colorTex, clearColor, depthTex, clearDepth, x, y, width, height, mipLevel);
    }
}
