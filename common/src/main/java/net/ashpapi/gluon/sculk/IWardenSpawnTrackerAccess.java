package net.ashpapi.gluon.sculk;

import net.minecraft.world.entity.monster.warden.WardenSpawnTracker;

public interface IWardenSpawnTrackerAccess {
    boolean gluon$onCooldown();
    void gluon$increaseWarningLevel();
    void gluon$copyData(WardenSpawnTracker copyFrom);
}
