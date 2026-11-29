package net.ashpapi.gluon.access;

import net.ashpapi.gluon.worldgen.NoisiumPaletteCursor;
import net.minecraft.world.level.block.state.BlockState;

public interface GluonNoisiumSection {
    void gluon$setBlockStateNoisium(int sectionX, int sectionY, int sectionZ, BlockState state, NoisiumPaletteCursor cursor);

    void gluon$setWriteOnlyNoisium(int sectionX, int sectionY, int sectionZ, BlockState state, NoisiumPaletteCursor cursor);

    void gluon$flushNoisiumCounts(NoisiumPaletteCursor cursor);
}
