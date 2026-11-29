package net.ashpapi.gluon.mixin.worldgen;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.ashpapi.gluon.worldgen.GluonRingSetAccess;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.placement.ConcentricRingsStructurePlacement;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = ConcentricRingsStructurePlacement.class, priority = 1500)
public abstract class ConcentricRingsPlacementMixin {

    @WrapMethod(method = "isPlacementChunk")
    private boolean gluon$fastIsPlacementChunk(
            ChunkGeneratorStructureState state,
            int chunkX,
            int chunkZ,
            Operation<Boolean> original
    ) {
        if (state instanceof GluonRingSetAccess ringAccess) {
            LongSet set = ringAccess.gluon$getRingChunkSet((ConcentricRingsStructurePlacement) (Object) this);
            return set != null && set.contains(ChunkPos.pack(chunkX, chunkZ));
        }
        return original.call(state, chunkX, chunkZ);
    }
}
