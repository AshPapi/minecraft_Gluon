package net.ashpapi.gluon.worldgen;

import java.util.List;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public final class GluonDebugStatesCache {

    private static volatile BlockState @Nullable [] cachedArray;

    private GluonDebugStatesCache() {}

    public static BlockState @Nullable [] getOrInit(@Nullable List<BlockState> allBlocks) {
        BlockState[] arr = cachedArray;
        if (arr == null && allBlocks != null) {
            arr = allBlocks.toArray(new BlockState[0]);
            cachedArray = arr;
        }
        return arr;
    }

    public static void refresh(@Nullable List<BlockState> allBlocks) {
        cachedArray = allBlocks != null ? allBlocks.toArray(new BlockState[0]) : null;
    }
}
