package net.ashpapi.gluon.access;

public interface GluonSpriteOpacity {

    default long gluon$getOpacityWord(int index) {
        return -1L;
    }

    default byte gluon$getOpacityFlags() {
        return 1;
    }

    default void gluon$setOpacityData(long w0, long w1, long w2, long w3, byte flags) {
    }
}
