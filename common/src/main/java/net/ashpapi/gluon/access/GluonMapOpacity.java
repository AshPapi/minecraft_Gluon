package net.ashpapi.gluon.access;

public interface GluonMapOpacity {

    int GLUON$FULL_DIRTY_RECT = (127 << 16) | (127 << 24);
    int GLUON$EMPTY_DIRTY_RECT = -1;

    default boolean gluon$hasTransparency() {
        return true;
    }

    default int gluon$consumeDirtyRect() {
        return GLUON$FULL_DIRTY_RECT;
    }
}
