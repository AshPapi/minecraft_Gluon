package net.ashpapi.gluon.access;

import net.minecraft.world.entity.ai.sensing.SensorType;

public interface GluonBrainMemoryTracker {

    long gluon$getMemoryModCount();

    void gluon$setSensorActive(SensorType<?> sensorType, boolean active);
}
