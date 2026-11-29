package net.ashpapi.gluon.mixin.map;

import com.mojang.blaze3d.platform.NativeImage;
import net.ashpapi.gluon.access.GluonMapOpacity;
import net.ashpapi.gluon.client.map.GluonMapAtlasManager;
import net.ashpapi.gluon.config.GluonConfig;
import net.ashpapi.gluon.map.FastMapColorCache;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.MapTextureManager;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.resources.MapTextureManager$MapInstance", priority = 1500)
public abstract class MapInstanceTextureMixin {

    @Shadow
    private MapItemSavedData data;

    @Shadow
    @Final
    private DynamicTexture texture;

    @Shadow
    private boolean requiresUpload;

    @Unique
    private int gluon$mapId = Integer.MIN_VALUE;

    @Unique
    private boolean gluon$uploadedOnce;

    @Unique
    private @Nullable MapItemSavedData gluon$lastData;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void gluon$captureMapId(MapTextureManager outer, int id, MapItemSavedData data, CallbackInfo ci) {
        this.gluon$mapId = id;
    }

    @Inject(method = "updateTextureIfNeeded", at = @At("HEAD"), cancellable = true)
    private void gluon$incrementalDirtyRectAndAtlasUpload(CallbackInfo ci) {
        boolean useAtlas = GluonConfig.mapAtlas() && this.gluon$mapId != Integer.MIN_VALUE;
        if (!this.requiresUpload) {
            if (useAtlas && this.gluon$uploadedOnce && GluonMapAtlasManager.getPackedSlot(this.gluon$mapId) == -1) {
                NativeImage pixels = this.texture.getPixels();
                if (pixels != null && !pixels.isClosed()) {
                    GluonMapAtlasManager.uploadSlot(this.gluon$mapId, pixels);
                }
            }
            ci.cancel();
            return;
        }

        NativeImage pixels = this.texture.getPixels();
        MapItemSavedData currentData = this.data;
        if (pixels == null || pixels.isClosed() || currentData == null || currentData.colors == null || currentData.colors.length < 16384) {
            this.requiresUpload = false;
            ci.cancel();
            return;
        }

        int dirtyRect = currentData instanceof GluonMapOpacity op
                ? op.gluon$consumeDirtyRect()
                : GluonMapOpacity.GLUON$FULL_DIRTY_RECT;
        boolean fullScan = !this.gluon$uploadedOnce || currentData != this.gluon$lastData;
        byte[] colors = currentData.colors;
        boolean changed = false;

        if (fullScan) {
            for (int y = 0; y < 128; y++) {
                int rowOffset = y << 7;
                for (int x = 0; x < 128; x++) {
                    int argb = FastMapColorCache.getArgbColor(colors[rowOffset + x] & 0xFF);
                    pixels.setPixel(x, y, argb);
                }
            }
            this.gluon$uploadedOnce = true;
            this.gluon$lastData = currentData;
            changed = true;
        } else if (dirtyRect != GluonMapOpacity.GLUON$EMPTY_DIRTY_RECT) {
            int minX = Math.clamp(dirtyRect & 0xFF, 0, 127);
            int minY = Math.clamp((dirtyRect >>> 8) & 0xFF, 0, 127);
            int maxX = Math.clamp((dirtyRect >>> 16) & 0xFF, 0, 127);
            int maxY = Math.clamp((dirtyRect >>> 24) & 0xFF, 0, 127);
            if (minX <= maxX && minY <= maxY) {
                for (int y = minY; y <= maxY; y++) {
                    int rowOffset = y << 7;
                    for (int x = minX; x <= maxX; x++) {
                        int argb = FastMapColorCache.getArgbColor(colors[rowOffset + x] & 0xFF);
                        if (pixels.getPixel(x, y) != argb) {
                            pixels.setPixel(x, y, argb);
                            changed = true;
                        }
                    }
                }
            }
        }

        if (changed) {
            this.texture.upload();
            if (useAtlas) {
                GluonMapAtlasManager.uploadSlot(this.gluon$mapId, pixels);
            }
        } else if (useAtlas && GluonMapAtlasManager.getPackedSlot(this.gluon$mapId) == -1) {
            GluonMapAtlasManager.uploadSlot(this.gluon$mapId, pixels);
        }

        this.requiresUpload = false;
        ci.cancel();
    }
}
