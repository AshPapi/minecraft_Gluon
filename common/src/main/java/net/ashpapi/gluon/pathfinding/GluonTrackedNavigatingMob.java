package net.ashpapi.gluon.pathfinding;

import net.minecraft.world.entity.ai.navigation.PathNavigation;
import org.jspecify.annotations.Nullable;

public interface GluonTrackedNavigatingMob {
    boolean gluon$isTrackedInServerLevel();
    void gluon$setTrackedInServerLevel(boolean tracked);
    @Nullable PathNavigation gluon$getRawNavigation();
    void gluon$syncNavigation();
    void gluon$unregisterNavigation();
}
