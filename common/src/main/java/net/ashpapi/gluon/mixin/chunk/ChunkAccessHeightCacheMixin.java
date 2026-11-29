package net.ashpapi.gluon.mixin.chunk;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.levelgen.blending.BlendingData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ChunkAccess.class, priority = 1500)
public abstract class ChunkAccessHeightCacheMixin implements LevelHeightAccessor {

    @Shadow @Final protected LevelChunkSection[] sections;

    @Unique private int gluon$minY;
    @Unique private int gluon$height;
    @Unique private int gluon$maxY;
    @Unique private int gluon$minSectionY;
    @Unique private int gluon$maxSectionY;
    @Unique private int gluon$sectionsCount;
    @Unique private int gluon$minQuartY;
    @Unique private int gluon$maxQuartY;
    @Unique private boolean gluon$heightReady;

    @Inject(
        method = "<init>",
        at = @At(
            value = "INVOKE",
            target = "Ljava/lang/Object;<init>()V",
            shift = At.Shift.AFTER
        )
    )
    private void gluon$cacheHeightMetrics(
        ChunkPos chunkPos,
        UpgradeData upgradeData,
        LevelHeightAccessor levelHeightAccessor,
        PalettedContainerFactory containerFactory,
        long inhabitedTime,
        LevelChunkSection[] sections,
        BlendingData blendingData,
        CallbackInfo ci
    ) {
        int minY = levelHeightAccessor.getMinY();
        int height = levelHeightAccessor.getHeight();
        int maxY = minY + height - 1;
        int minSectionY = SectionPos.blockToSectionCoord(minY);
        int maxSectionY = SectionPos.blockToSectionCoord(maxY);
        this.gluon$minY = minY;
        this.gluon$height = height;
        this.gluon$maxY = maxY;
        this.gluon$minSectionY = minSectionY;
        this.gluon$maxSectionY = maxSectionY;
        this.gluon$sectionsCount = maxSectionY - minSectionY + 1;
        this.gluon$minQuartY = QuartPos.fromBlock(minY);
        this.gluon$maxQuartY = this.gluon$minQuartY + QuartPos.fromBlock(height) - 1;
        this.gluon$heightReady = true;
    }

    @WrapMethod(method = "getMinY()I")
    private int gluon$fastGetMinY(Operation<Integer> original) {
        return this.gluon$heightReady ? this.gluon$minY : original.call();
    }

    @WrapMethod(method = "getHeight()I")
    private int gluon$fastGetHeight(Operation<Integer> original) {
        return this.gluon$heightReady ? this.gluon$height : original.call();
    }

    @WrapMethod(method = "getNoiseBiome")
    private Holder<Biome> gluon$fastGetNoiseBiome(int quartX, int quartY, int quartZ, Operation<Holder<Biome>> original) {
        if (!this.gluon$heightReady) {
            return original.call(quartX, quartY, quartZ);
        }
        int clampedY = Mth.clamp(quartY, this.gluon$minQuartY, this.gluon$maxQuartY);
        int secIdx = (clampedY >> 2) - this.gluon$minSectionY;
        return this.sections[secIdx].getNoiseBiome(quartX & 3, clampedY & 3, quartZ & 3);
    }

    @Override
    public int getMaxY() {
        return this.gluon$heightReady ? this.gluon$maxY : this.getMinY() + this.getHeight() - 1;
    }

    @Override
    public int getMinSectionY() {
        return this.gluon$heightReady ? this.gluon$minSectionY : SectionPos.blockToSectionCoord(this.getMinY());
    }

    @Override
    public int getMaxSectionY() {
        return this.gluon$heightReady ? this.gluon$maxSectionY : SectionPos.blockToSectionCoord(this.getMaxY());
    }

    @Override
    public int getSectionsCount() {
        return this.gluon$heightReady ? this.gluon$sectionsCount : this.getMaxSectionY() - this.getMinSectionY() + 1;
    }

    @Override
    public boolean isInsideBuildHeight(int y) {
        if (!this.gluon$heightReady) {
            return y >= this.getMinY() && y <= this.getMaxY();
        }
        return y >= this.gluon$minY && y <= this.gluon$maxY;
    }

    @Override
    public boolean isOutsideBuildHeight(int y) {
        if (!this.gluon$heightReady) {
            return y < this.getMinY() || y > this.getMaxY();
        }
        return y < this.gluon$minY || y > this.gluon$maxY;
    }

    @Override
    public int getSectionIndex(int y) {
        return (y >> 4) - (this.gluon$heightReady ? this.gluon$minSectionY : this.getMinSectionY());
    }

    @Override
    public int getSectionIndexFromSectionY(int sectionY) {
        return sectionY - (this.gluon$heightReady ? this.gluon$minSectionY : this.getMinSectionY());
    }

    @Override
    public int getSectionYFromSectionIndex(int sectionIndex) {
        return sectionIndex + (this.gluon$heightReady ? this.gluon$minSectionY : this.getMinSectionY());
    }
}
