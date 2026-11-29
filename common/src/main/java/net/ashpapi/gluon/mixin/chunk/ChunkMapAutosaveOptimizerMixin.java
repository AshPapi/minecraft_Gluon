package net.ashpapi.gluon.mixin.chunk;

import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.ashpapi.gluon.server.GluonAutosaveState;
import net.ashpapi.gluon.server.GluonMsptController;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Util;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ChunkMap.class, priority = 1500)
public abstract class ChunkMapAutosaveOptimizerMixin {

    @Unique
    private static final int GLUON$TRIM_PEAK_THRESHOLD = 1024;

    @Shadow
    private volatile Long2ObjectLinkedOpenHashMap<ChunkHolder> visibleChunkMap;

    @Shadow
    @Final
    private Long2LongMap nextChunkSaveTime;

    @Shadow
    @Final
    private ServerLevel level;

    @Shadow
    private boolean saveChunkIfNeeded(ChunkHolder chunk, long now) {
        throw new AssertionError();
    }

    @Unique
    private final LongArrayFIFOQueue gluon$autosaveQueue = new LongArrayFIFOQueue();

    @Unique
    private final LongOpenHashSet gluon$queuedPositions = new LongOpenHashSet();

    @Unique
    private int gluon$peakQueueSize;

    @Inject(method = "saveAllChunks", at = @At("HEAD"), cancellable = true)
    private void gluon$onSaveAllChunks(boolean flushStorage, CallbackInfo ci) {
        if (flushStorage || !GluonAutosaveState.isInAutoSave()) {
            this.gluon$autosaveQueue.clear();
            this.gluon$queuedPositions.clear();
            this.gluon$peakQueueSize = 0;
            return;
        }
        ci.cancel();
        for (ChunkHolder holder : this.visibleChunkMap.values()) {
            if (holder.wasAccessibleSinceLastSave() && holder.isReadyForSaving()) {
                ChunkAccess chunk = holder.getLatestChunk();
                if ((chunk instanceof ImposterProtoChunk || chunk instanceof LevelChunk) && chunk.isUnsaved()) {
                    long packed = holder.getPos().pack();
                    if (this.gluon$queuedPositions.add(packed)) {
                        this.gluon$autosaveQueue.enqueue(packed);
                    }
                }
            }
        }
        int qSize = this.gluon$autosaveQueue.size();
        if (qSize > this.gluon$peakQueueSize) {
            this.gluon$peakQueueSize = qSize;
        }
    }

    @Inject(method = "tick()V", at = @At("TAIL"))
    private void gluon$processPacedAutosave(CallbackInfo ci) {
        if (this.gluon$autosaveQueue.isEmpty()) {
            return;
        }
        if (this.level.noSave()) {
            this.gluon$autosaveQueue.clear();
            this.gluon$queuedPositions.clear();
            this.gluon$peakQueueSize = 0;
            return;
        }

        long now = Util.getMillis();
        int currentSize = this.gluon$autosaveQueue.size();
        if (currentSize > this.gluon$peakQueueSize) {
            this.gluon$peakQueueSize = currentSize;
        }
        int maxPerTick = GluonMsptController.getAutosaveBatchSize(currentSize);
        int processed = 0;
        while (!this.gluon$autosaveQueue.isEmpty() && processed < maxPerTick) {
            long pos = this.gluon$autosaveQueue.dequeueLong();
            this.gluon$queuedPositions.remove(pos);
            ChunkHolder holder = this.visibleChunkMap.get(pos);
            if (holder != null && holder.wasAccessibleSinceLastSave() && holder.isReadyForSaving()) {
                ChunkAccess chunk = holder.getLatestChunk();
                if ((chunk instanceof ImposterProtoChunk || chunk instanceof LevelChunk) && chunk.isUnsaved()) {
                    this.nextChunkSaveTime.remove(pos);
                    if (this.saveChunkIfNeeded(holder, now)) {
                        processed++;
                    }
                }
            }
        }
        if (this.gluon$autosaveQueue.isEmpty()) {
            if (this.gluon$peakQueueSize > GLUON$TRIM_PEAK_THRESHOLD) {
                this.gluon$autosaveQueue.trim();
                this.gluon$queuedPositions.trim();
            }
            this.gluon$peakQueueSize = 0;
        }
    }
}
