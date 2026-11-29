package net.ashpapi.gluon.access;

import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

public interface GluonFramedMapPlayer {

    void gluon$incrementFrameMapCount(MapId mapId);

    int gluon$decrementFrameMapCount(MapId mapId);

    boolean gluon$isTrackingFramedMap(MapId mapId);

    void gluon$registerHoldingMap(MapItemSavedData mapData);

    void gluon$unregisterHoldingMap(MapItemSavedData mapData);

    default void gluon$cleanupAllTrackedMaps() {
    }
}
