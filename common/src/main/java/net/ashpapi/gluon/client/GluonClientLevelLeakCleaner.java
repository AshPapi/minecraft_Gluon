package net.ashpapi.gluon.client;

import org.jspecify.annotations.Nullable;

public interface GluonClientLevelLeakCleaner {

    void gluon$clearRetainedLevelReferences();

    default void gluon$setActiveStorage(@Nullable GluonClientLevelLeakCleaner storage) {}
}
