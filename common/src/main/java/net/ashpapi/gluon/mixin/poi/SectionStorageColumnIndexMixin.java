package net.ashpapi.gluon.mixin.poi;

import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import java.util.Optional;
import net.ashpapi.gluon.access.GluonPoiSectionFast;
import net.ashpapi.gluon.ai.GluonPoiColumnIndex;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.storage.SectionStorage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SectionStorage.class, priority = 1500)
public abstract class SectionStorageColumnIndexMixin<R, P> implements GluonPoiColumnIndex<R> {

    @Shadow
    @Final
    private Long2ObjectMap<Optional<R>> storage;

    @Shadow
    @Final
    protected LevelHeightAccessor levelHeightAccessor;

    @Unique
    private Long2LongOpenHashMap gluon$columnMasks;

    @Unique
    private int gluon$minSectionY;

    @Unique
    private boolean gluon$bitIndexSupported;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void gluon$initColumnIndex(CallbackInfo ci) {
        int minSec = this.levelHeightAccessor.getMinSectionY();
        int maxSec = this.levelHeightAccessor.getMaxSectionY();
        int count = maxSec - minSec + 1;
        this.gluon$minSectionY = minSec;
        this.gluon$bitIndexSupported = count > 0 && count <= 63;
        Long2LongOpenHashMap map = new Long2LongOpenHashMap();
        map.defaultReturnValue(-1L);
        this.gluon$columnMasks = map;
    }

    @Override
    public long gluon$getColumnNonEmptyMask(long chunkKey) {
        if (!this.gluon$bitIndexSupported || this.gluon$columnMasks == null) {
            return -1L;
        }
        return this.gluon$columnMasks.get(chunkKey);
    }

    @Override
    public void gluon$setSectionNonEmpty(long chunkKey, int bit, boolean nonEmpty) {
        if (!this.gluon$bitIndexSupported || this.gluon$columnMasks == null || Integer.compareUnsigned(bit, 63) >= 0) {
            return;
        }
        long current = this.gluon$columnMasks.get(chunkKey);
        if (current < 0L) {
            return;
        }
        long flag = 1L << bit;
        long updated = nonEmpty ? (current | flag) : (current & ~flag);
        if (updated != current) {
            this.gluon$columnMasks.put(chunkKey, updated);
        }
    }

    @Override
    public Optional<R> gluon$getLoadedSectionDirect(long sectionKey) {
        return this.storage.get(sectionKey);
    }

    @Inject(
        method = "unpackChunk(Lnet/minecraft/world/level/ChunkPos;Lnet/minecraft/world/level/chunk/storage/SectionStorage$PackedChunk;)V",
        at = @At("RETURN")
    )
    private void gluon$onUnpackChunk(ChunkPos pos, @Coerce Object packedChunk, CallbackInfo ci) {
        if (!this.gluon$bitIndexSupported || this.gluon$columnMasks == null) {
            return;
        }
        int cx = pos.x();
        int cz = pos.z();
        long chunkKey = pos.pack();
        int minSec = this.gluon$minSectionY;
        int maxSec = this.levelHeightAccessor.getMaxSectionY();
        long mask = 0L;
        for (int secY = minSec; secY <= maxSec; secY++) {
            int bit = secY - minSec;
            Optional<R> opt = this.storage.get(SectionPos.asLong(cx, secY, cz));
            if (opt != null && opt.isPresent()) {
                R section = opt.get();
                if (section instanceof GluonPoiSectionFast poiSec) {
                    poiSec.gluon$bindColumnIndex(this, chunkKey, bit);
                    if (!poiSec.gluon$isEmpty()) {
                        mask |= (1L << bit);
                    }
                }
            }
        }
        this.gluon$columnMasks.put(chunkKey, mask);
    }

    @Inject(method = "getOrCreate", at = @At("RETURN"))
    private void gluon$onGetOrCreate(long sectionKey, CallbackInfoReturnable<R> cir) {
        if (!this.gluon$bitIndexSupported || this.gluon$columnMasks == null) {
            return;
        }
        R section = cir.getReturnValue();
        if (section instanceof GluonPoiSectionFast poiSec) {
            int bit = SectionPos.y(sectionKey) - this.gluon$minSectionY;
            if (Integer.compareUnsigned(bit, 63) < 0) {
                long chunkKey = ChunkPos.pack(SectionPos.x(sectionKey), SectionPos.z(sectionKey));
                poiSec.gluon$bindColumnIndex(this, chunkKey, bit);
                if (!poiSec.gluon$isEmpty()) {
                    gluon$setSectionNonEmpty(chunkKey, bit, true);
                }
            }
        }
    }

    @Override
    public void gluon$removeChunkColumn(long chunkKey) {
        if (this.gluon$columnMasks != null) {
            this.gluon$columnMasks.remove(chunkKey);
        }
    }
}
