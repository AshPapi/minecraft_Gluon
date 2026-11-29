package net.ashpapi.gluon.mixin.core;

import net.ashpapi.gluon.access.GluonLevelBlockEpoch;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = Level.class, priority = 1500)
public abstract class LevelBlockEpochMixin implements GluonLevelBlockEpoch {

    @Unique
    private static final int GLUON$EPOCH_TABLE_SIZE = 4096;

    @Unique
    private static final int GLUON$EPOCH_TABLE_MASK = GLUON$EPOCH_TABLE_SIZE - 1;

    @Unique
    private final long[] gluon$blockEpochs = new long[GLUON$EPOCH_TABLE_SIZE];

    @Unique
    private long gluon$blockEpochSeq = 1L;

    @Unique
    private static int gluon$epochSlot(long posLong) {
        long z = (posLong ^ (posLong >>> 30)) * 0xbf58476d1ce4e5b9L;
        z = (z ^ (z >>> 27)) * 0x94d049bb133111ebL;
        return (int) (z ^ (z >>> 31)) & GLUON$EPOCH_TABLE_MASK;
    }

    @Override
    public long gluon$getBlockEpoch(long posLong) {
        return this.gluon$blockEpochs[gluon$epochSlot(posLong)];
    }

    @Override
    public void gluon$bumpBlockEpoch(long posLong) {
        long next = ++this.gluon$blockEpochSeq;
        this.gluon$blockEpochs[gluon$epochSlot(posLong)] = next;
    }
}
