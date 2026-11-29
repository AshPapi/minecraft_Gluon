package net.ashpapi.gluon.neoforge.mixin.poi;

import net.ashpapi.gluon.ai.GluonPoiColumnIndex;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.storage.SectionStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SectionStorage.class, priority = 1500)
public abstract class NeoForgeSectionStorageMixin {

    @Inject(method = "remove", at = @At("RETURN"))
    private void gluon$onRemoveChunk(ChunkPos pos, CallbackInfo ci) {
        if (this instanceof GluonPoiColumnIndex<?> idx) {
            idx.gluon$removeChunkColumn(pos.pack());
        }
    }
}
