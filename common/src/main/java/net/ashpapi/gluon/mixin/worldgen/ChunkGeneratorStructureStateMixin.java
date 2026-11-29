package net.ashpapi.gluon.mixin.worldgen;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.ashpapi.gluon.worldgen.GluonRingSetAccess;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.placement.ConcentricRingsStructurePlacement;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = ChunkGeneratorStructureState.class, priority = 1500)
public abstract class ChunkGeneratorStructureStateMixin implements GluonRingSetAccess {

    @Shadow
    public abstract @Nullable List<ChunkPos> getRingPositionsFor(ConcentricRingsStructurePlacement placement);

    @Unique
    private final Map<ConcentricRingsStructurePlacement, LongSet> gluon$ringSets = new ConcurrentHashMap<>();

    @Override
    public @Nullable LongSet gluon$getRingChunkSet(ConcentricRingsStructurePlacement placement) {
        LongSet cached = this.gluon$ringSets.get(placement);
        if (cached != null) {
            return cached;
        }
        List<ChunkPos> positions = this.getRingPositionsFor(placement);
        if (positions == null) {
            return null;
        }
        LongSet built;
        if (positions.isEmpty()) {
            built = LongSets.EMPTY_SET;
        } else {
            LongOpenHashSet set = new LongOpenHashSet(positions.size());
            for (int i = 0, len = positions.size(); i < len; i++) {
                set.add(positions.get(i).pack());
            }
            built = set;
        }
        this.gluon$ringSets.put(placement, built);
        return built;
    }
}
