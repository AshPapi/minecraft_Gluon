package net.ashpapi.gluon.access;

import net.minecraft.util.RandomSource;

public interface GluonLightningChunk {

    boolean gluon$shouldDoLightning(RandomSource random, int chance);
}
