package net.ashpapi.gluon.access;

import org.jspecify.annotations.Nullable;

public interface GluonContainerMenuAccess {

    boolean gluon$isSuppressingRemoteUpdates();

    default @Nullable GluonBatchCraftingContainer gluon$getBatchCraftSlots() {
        return null;
    }
}
