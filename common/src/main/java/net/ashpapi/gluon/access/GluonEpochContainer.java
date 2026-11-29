package net.ashpapi.gluon.access;

public interface GluonEpochContainer {

    long gluon$getChangeEpoch();

    void gluon$incrementEpoch();

    default int gluon$getCachedRedstoneSignal(long epoch, int maxStackSize) {
        return -1;
    }

    default void gluon$setCachedRedstoneSignal(long epoch, int maxStackSize, int signal) {
    }

    default int gluon$getPairedRedstoneSignal(Object partner, long epoch, int maxStackSize) {
        return -1;
    }

    default void gluon$setPairedRedstoneSignal(Object partner, long epoch, int maxStackSize, int signal) {
    }
}
