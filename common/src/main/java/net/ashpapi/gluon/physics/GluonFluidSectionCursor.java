package net.ashpapi.gluon.physics;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

public final class GluonFluidSectionCursor {

    public static final ThreadLocal<GluonFluidSectionCursor> LOCAL = ThreadLocal.withInitial(GluonFluidSectionCursor::new);

    public Level level;
    public int chunkX = Integer.MIN_VALUE;
    public int chunkZ = Integer.MIN_VALUE;
    public int secY = Integer.MIN_VALUE;
    public LevelChunk chunk;
    public LevelChunkSection section;

    public void reset() {
        this.level = null;
        this.chunk = null;
        this.section = null;
        this.chunkX = Integer.MIN_VALUE;
        this.chunkZ = Integer.MIN_VALUE;
        this.secY = Integer.MIN_VALUE;
    }

    public static FluidState fastGetFluidState(Level level, BlockPos pos) {
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        int cx = x >> 4;
        int cz = z >> 4;
        int sy = y >> 4;
        GluonFluidSectionCursor cursor = LOCAL.get();
        if (cursor.level != level || cursor.chunkX != cx || cursor.chunkZ != cz) {
            cursor.level = level;
            cursor.chunkX = cx;
            cursor.chunkZ = cz;
            cursor.secY = Integer.MIN_VALUE;
            cursor.chunk = level.getChunkSource().getChunkNow(cx, cz);
            cursor.section = null;
        }
        LevelChunk chunk = cursor.chunk;
        if (chunk == null) {
            return Fluids.EMPTY.defaultFluidState();
        }
        if (cursor.secY != sy) {
            cursor.secY = sy;
            int idx = chunk.getSectionIndexFromSectionY(sy);
            LevelChunkSection[] sections = chunk.getSections();
            cursor.section = (idx >= 0 && idx < sections.length) ? sections[idx] : null;
        }
        LevelChunkSection section = cursor.section;
        if (section == null || section.hasOnlyAir()) {
            return Fluids.EMPTY.defaultFluidState();
        }
        return section.getFluidState(x & 15, y & 15, z & 15);
    }
}
