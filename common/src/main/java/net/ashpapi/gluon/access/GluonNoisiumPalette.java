package net.ashpapi.gluon.access;

import net.ashpapi.gluon.worldgen.NoisiumPaletteCursor;
import net.minecraft.world.level.block.state.BlockState;

public interface GluonNoisiumPalette {
    BlockState gluon$setDirectNoisium(int index, BlockState state, NoisiumPaletteCursor cursor);

    void gluon$setWriteOnlyNoisium(int index, BlockState state, NoisiumPaletteCursor cursor);
}
