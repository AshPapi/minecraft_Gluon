package net.ashpapi.gluon.pathfinding;

import net.minecraft.world.level.chunk.LevelChunkSection;
import org.jspecify.annotations.Nullable;

public interface GluonNavigationRegionAccess {
    @Nullable LevelChunkSection gluon$getSectionIfLoaded(int sectionX, int sectionY, int sectionZ);
    boolean gluon$isSectionGuaranteedAir(int sectionX, int sectionY, int sectionZ);
}
