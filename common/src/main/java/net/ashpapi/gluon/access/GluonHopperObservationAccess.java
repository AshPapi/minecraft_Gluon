package net.ashpapi.gluon.access;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public interface GluonHopperObservationAccess {
    void gluon$recordObservedPush(@Nullable Container container, boolean empty, BlockPos pos);

    void gluon$recordObservedPull(@Nullable Container container, boolean empty, BlockPos pos, BlockState state);
}
