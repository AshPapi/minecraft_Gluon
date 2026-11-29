package net.ashpapi.gluon.chunk;

import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;

public interface GluonChunkHolderFastAccess {
    @Nullable LevelChunk gluon$getFullChunkNow();
}
