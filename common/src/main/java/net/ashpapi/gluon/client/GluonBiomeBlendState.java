package net.ashpapi.gluon.client;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;

public final class GluonBiomeBlendState {
    public final BlockPos.MutableBlockPos samplePos = new BlockPos.MutableBlockPos();
    public final Biome[] paletteBiomes = new Biome[8];
    public final int[] paletteCounts = new int[8];
}
