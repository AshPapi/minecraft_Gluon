package net.ashpapi.gluon.access;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

public interface GluonRenderBoxCache {
    AABB gluon$getOrComputeChestBox(BlockPos pos);
}
