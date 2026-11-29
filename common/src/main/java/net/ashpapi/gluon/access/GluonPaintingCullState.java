package net.ashpapi.gluon.access;

import org.jspecify.annotations.Nullable;

public interface GluonPaintingCullState {

    default long gluon$getSolidBackMask() {
        return 0L;
    }

    default void gluon$setSolidBackMask(long mask) {
    }

    default boolean @Nullable [] gluon$getLargeSolidBack() {
        return null;
    }

    default void gluon$setLargeSolidBack(boolean @Nullable [] mask) {
    }

    default byte gluon$getOccludedEdgesMask() {
        return 0;
    }

    default void gluon$setOccludedEdgesMask(byte mask) {
    }
}
