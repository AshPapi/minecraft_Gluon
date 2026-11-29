package net.ashpapi.gluon.sculk;

import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;

public interface GluonServerLevelListeners {
    void gluon$registerListenerChunk(long chunkKey, LevelChunk chunk);

    void gluon$unregisterListenerChunk(long chunkKey, LevelChunk chunk);

    boolean gluon$hasNoListenerChunks();

    @Nullable LevelChunk gluon$getListenerChunk(long chunkKey);
}
