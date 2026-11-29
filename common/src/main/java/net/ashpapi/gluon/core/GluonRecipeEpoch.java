package net.ashpapi.gluon.core;

import java.util.concurrent.atomic.AtomicInteger;

public final class GluonRecipeEpoch {

    private static final AtomicInteger EPOCH = new AtomicInteger(1);

    private GluonRecipeEpoch() {}

    public static int current() {
        return EPOCH.get();
    }

    public static void bump() {
        EPOCH.incrementAndGet();
    }
}
