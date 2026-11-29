package net.ashpapi.gluon.core;

import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;

public record GluonConditionSnapshot(
        int sourceSize,
        MemoryModuleType<?>[] keys,
        MemoryStatus[] statuses
) {
    public static final GluonConditionSnapshot EMPTY = new GluonConditionSnapshot(
            0,
            new MemoryModuleType<?>[0],
            new MemoryStatus[0]
    );
}
