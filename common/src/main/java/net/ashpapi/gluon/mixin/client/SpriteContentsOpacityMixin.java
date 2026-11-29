package net.ashpapi.gluon.mixin.client;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.List;
import java.util.Optional;
import net.ashpapi.gluon.access.GluonSpriteOpacity;
import net.ashpapi.gluon.client.culling.GluonSpriteOpacityTracker;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SpriteContents.class, priority = 1500)
public abstract class SpriteContentsOpacityMixin implements GluonSpriteOpacity {

    @Unique
    private long gluon$opW0 = -1L;

    @Unique
    private long gluon$opW1 = -1L;

    @Unique
    private long gluon$opW2 = -1L;

    @Unique
    private long gluon$opW3 = -1L;

    @Unique
    private byte gluon$opFlags = GluonSpriteOpacityTracker.FLAG_FULLY_OPAQUE;

    @Inject(
            method = "<init>(Lnet/minecraft/resources/Identifier;Lnet/minecraft/client/resources/metadata/animation/FrameSize;Lcom/mojang/blaze3d/platform/NativeImage;Ljava/util/Optional;Ljava/util/List;Ljava/util/Optional;)V",
            at = @At("RETURN")
    )
    private void gluon$analyzeSpriteOpacity(
            Identifier name,
            FrameSize frameSize,
            NativeImage originalImage,
            Optional<AnimationMetadataSection> animationMeta,
            List<MetadataSectionType.WithValue<?>> additionalMeta,
            Optional<TextureMetadataSection> textureMeta,
            CallbackInfo ci
    ) {
        GluonSpriteOpacityTracker.analyze((SpriteContents) (Object) this, originalImage);
    }

    @Override
    public long gluon$getOpacityWord(int index) {
        return switch (index) {
            case 0 -> this.gluon$opW0;
            case 1 -> this.gluon$opW1;
            case 2 -> this.gluon$opW2;
            default -> this.gluon$opW3;
        };
    }

    @Override
    public byte gluon$getOpacityFlags() {
        return this.gluon$opFlags;
    }

    @Override
    public void gluon$setOpacityData(long w0, long w1, long w2, long w3, byte flags) {
        this.gluon$opW0 = w0;
        this.gluon$opW1 = w1;
        this.gluon$opW2 = w2;
        this.gluon$opW3 = w3;
        this.gluon$opFlags = flags;
    }
}
