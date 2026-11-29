package net.ashpapi.gluon.mixin.weather;

import net.ashpapi.gluon.access.GluonLightningChunk;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = LevelChunk.class, priority = 1500)
public abstract class LevelChunkLightningMixin implements GluonLightningChunk {

    @Shadow
    @Final
    Level level;

    @Unique
    private int gluon$lightningTicks = -1;

    @Override
    public boolean gluon$shouldDoLightning(RandomSource random, int chance) {
        if (this.level.isClientSide()) {
            return false;
        }
        if (chance <= 1) {
            this.gluon$lightningTicks = -1;
            return true;
        }
        if (this.gluon$lightningTicks < 0) {
            this.gluon$lightningTicks = random.nextInt(chance);
        }
        if (this.gluon$lightningTicks-- <= 0) {
            int bound = chance < (Integer.MAX_VALUE >>> 1) ? (chance << 1) : Integer.MAX_VALUE;
            this.gluon$lightningTicks = random.nextInt(bound);
            return true;
        }
        return false;
    }
}
