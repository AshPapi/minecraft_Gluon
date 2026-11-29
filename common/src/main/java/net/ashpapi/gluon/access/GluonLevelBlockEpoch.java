package net.ashpapi.gluon.access;

public interface GluonLevelBlockEpoch {

    long gluon$getBlockEpoch(long posLong);

    void gluon$bumpBlockEpoch(long posLong);
}
