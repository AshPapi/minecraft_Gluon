package net.ashpapi.gluon.physics;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public interface GluonVoxelShapeExtension {
    @Nullable AABB gluon$getSingleBox();

    boolean gluon$isSingleBox();

    @Nullable AABB gluon$getCuboidBox();

    @Nullable AABB gluon$getBoundsBox();

    void gluon$initMovedState(byte state, @Nullable AABB singleOrCuboidBox, @Nullable AABB boundsBox);

    boolean gluon$isFullBlock();

    VoxelShape gluon$getDisplacedPistonShape(float absOffset, Direction direction);
}
