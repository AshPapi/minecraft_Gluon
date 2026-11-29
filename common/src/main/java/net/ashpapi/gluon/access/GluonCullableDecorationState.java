package net.ashpapi.gluon.access;

public interface GluonCullableDecorationState {

    default boolean gluon$isBackOccluded() {
        return false;
    }

    default void gluon$setBackOccluded(boolean occluded) {
    }
}
