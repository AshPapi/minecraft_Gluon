package net.ashpapi.gluon.worldgen;

import java.util.concurrent.atomic.AtomicInteger;

public final class GluonStructureEpoch {

    private static final AtomicInteger EPOCH = new AtomicInteger(1);

    private GluonStructureEpoch() {}

    public static int current() {
        return EPOCH.get();
    }

    public static void bump() {
        EPOCH.incrementAndGet();
    }
}
