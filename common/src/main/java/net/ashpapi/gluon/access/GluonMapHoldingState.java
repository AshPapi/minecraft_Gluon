package net.ashpapi.gluon.access;

public interface GluonMapHoldingState {

    int gluon$getUnobservedSinceTick();

    void gluon$setUnobservedSinceTick(int serverTick);

    void gluon$clearUnobserved();
}
