package net.ashpapi.gluon.access;

import java.util.List;
import net.minecraft.server.level.ServerPlayer;

public interface GluonChunkMapTrackingState {

    int gluon$getTopologyEpoch();

    double gluon$getCumulativeMaxMove();

    List<ServerPlayer> gluon$getAllLevelPlayers();
}
