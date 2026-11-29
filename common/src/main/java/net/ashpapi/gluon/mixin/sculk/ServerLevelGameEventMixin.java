package net.ashpapi.gluon.mixin.sculk;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.ashpapi.gluon.sculk.IChunkListenerAccess;
import net.ashpapi.gluon.sculk.GluonServerLevelListeners;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ServerLevel.class, priority = 1500)
public abstract class ServerLevelGameEventMixin implements GluonServerLevelListeners {

    @Unique
    private final Long2ObjectOpenHashMap<LevelChunk> gluon$listenerChunks = new Long2ObjectOpenHashMap<>();

    @Override
    public void gluon$registerListenerChunk(long chunkKey, LevelChunk chunk) {
        this.gluon$listenerChunks.put(chunkKey, chunk);
    }

    @Override
    public void gluon$unregisterListenerChunk(long chunkKey, LevelChunk chunk) {
        if (this.gluon$listenerChunks.get(chunkKey) == chunk) {
            this.gluon$listenerChunks.remove(chunkKey);
        }
    }

    @Override
    public boolean gluon$hasNoListenerChunks() {
        return this.gluon$listenerChunks.isEmpty();
    }

    @Override
    public @Nullable LevelChunk gluon$getListenerChunk(long chunkKey) {
        return this.gluon$listenerChunks.get(chunkKey);
    }

    @Inject(method = "startTickingChunk", at = @At("RETURN"))
    private void gluon$syncListenerChunkOnTickStart(LevelChunk chunk, CallbackInfo ci) {
        if (chunk instanceof IChunkListenerAccess access && access.gluon$hasAnyListenerRegistries()) {
            this.gluon$listenerChunks.put(chunk.getPos().pack(), chunk);
        }
    }

    @Inject(method = "unload", at = @At("HEAD"))
    private void gluon$removeListenerChunkOnUnload(LevelChunk chunk, CallbackInfo ci) {
        long key = chunk.getPos().pack();
        if (this.gluon$listenerChunks.get(key) == chunk) {
            this.gluon$listenerChunks.remove(key);
        }
    }
}
