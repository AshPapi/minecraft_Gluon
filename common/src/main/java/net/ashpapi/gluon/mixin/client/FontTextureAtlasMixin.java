package net.ashpapi.gluon.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import net.ashpapi.gluon.client.GluonFontAtlasSupport;
import net.minecraft.client.gui.font.FontTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(value = FontTexture.class, priority = 1500)
public abstract class FontTextureAtlasMixin {

    @Unique
    private int gluon$atlasSize;

    @Unique
    private float gluon$atlasSizeFloat = 256.0F;

    @Unique
    private int gluon$getOrInitAtlasSize(boolean colored) {
        int sz = this.gluon$atlasSize;
        if (sz <= 0) {
            sz = GluonFontAtlasSupport.computeAtlasSize(colored);
            this.gluon$atlasSize = sz;
            this.gluon$atlasSizeFloat = (float) sz;
        }
        return sz;
    }

    @ModifyArg(
        method = "<init>",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/texture/DynamicAtlasTree;<init>(IIII)V"
        ),
        index = 2
    )
    private int gluon$expandTreeWidth(int width, @Local(argsOnly = true) boolean colored) {
        return gluon$getOrInitAtlasSize(colored);
    }

    @ModifyArg(
        method = "<init>",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/texture/DynamicAtlasTree;<init>(IIII)V"
        ),
        index = 3
    )
    private int gluon$expandTreeHeight(int height, @Local(argsOnly = true) boolean colored) {
        return gluon$getOrInitAtlasSize(colored);
    }

    @ModifyArg(
        method = "<init>",
        at = @At(
            value = "INVOKE",
            target = "Lcom/mojang/renderpearl/api/device/GpuDevice;createTexture(Ljava/util/function/Supplier;ILcom/mojang/renderpearl/api/GpuFormat;IIII)Lcom/mojang/renderpearl/api/textures/GpuTexture;"
        ),
        index = 3
    )
    private int gluon$expandGpuTextureWidth(int width, @Local(argsOnly = true) boolean colored) {
        return gluon$getOrInitAtlasSize(colored);
    }

    @ModifyArg(
        method = "<init>",
        at = @At(
            value = "INVOKE",
            target = "Lcom/mojang/renderpearl/api/device/GpuDevice;createTexture(Ljava/util/function/Supplier;ILcom/mojang/renderpearl/api/GpuFormat;IIII)Lcom/mojang/renderpearl/api/textures/GpuTexture;"
        ),
        index = 4
    )
    private int gluon$expandGpuTextureHeight(int height, @Local(argsOnly = true) boolean colored) {
        return gluon$getOrInitAtlasSize(colored);
    }

    @ModifyConstant(method = "add", constant = @Constant(floatValue = 256.0F))
    private float gluon$scaleGlyphUvDivisor(float constant) {
        return this.gluon$atlasSizeFloat;
    }
}
