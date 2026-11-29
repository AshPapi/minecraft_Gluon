package net.ashpapi.gluon.pathfinding;

import net.minecraft.world.level.pathfinder.PathType;
import org.jspecify.annotations.Nullable;

public interface GluonBlockStatePathType {
    boolean gluon$isCacheable();
    @Nullable PathType gluon$getCachedPathType(int epoch);
    void gluon$setCachedPathType(PathType type, int epoch);
    int gluon$getCachedNeighborSlot(int epoch);
    void gluon$setCachedNeighborSlot(int slot, int epoch);
}
