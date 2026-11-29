package net.ashpapi.gluon.worldgen;

import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.world.level.levelgen.structure.placement.ConcentricRingsStructurePlacement;
import org.jspecify.annotations.Nullable;

public interface GluonRingSetAccess {
    @Nullable LongSet gluon$getRingChunkSet(ConcentricRingsStructurePlacement placement);
}
