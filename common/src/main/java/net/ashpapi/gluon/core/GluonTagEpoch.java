package net.ashpapi.gluon.core;

import java.util.concurrent.atomic.AtomicInteger;
import net.ashpapi.gluon.platform.GluonRuntimeHooks;
import net.minecraft.world.level.block.Block;

public final class GluonTagEpoch {

    private static final AtomicInteger EPOCH = new AtomicInteger(1);
    private static volatile boolean modInitComplete;

    private static final ClassValue<Boolean> DEFAULT_PATH_TYPE_CACHE = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            if (!type.getName().startsWith("net.minecraft.")) {
                return Boolean.FALSE;
            }
            return GluonRuntimeHooks.INSTANCE.hasDefaultBlockPathType(type);
        }
    };

    private GluonTagEpoch() {}

    public static int current() {
        return EPOCH.get();
    }

    public static void bump() {
        modInitComplete = true;
        EPOCH.incrementAndGet();
    }

    public static boolean isModInitComplete() {
        return modInitComplete;
    }

    public static void markModInitComplete() {
        modInitComplete = true;
    }

    public static boolean isCacheableBlock(Block block) {
        return block != null && DEFAULT_PATH_TYPE_CACHE.get(block.getClass());
    }
}
