package net.ashpapi.gluon.access;

public interface GluonShulkerRenderState {

    default boolean gluon$isBottomOccluded() {
        return false;
    }

    default void gluon$setBottomOccluded(boolean occluded) {
    }
}
