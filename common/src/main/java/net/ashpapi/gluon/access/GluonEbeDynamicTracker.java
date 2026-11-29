package net.ashpapi.gluon.access;

public interface GluonEbeDynamicTracker {

    boolean gluon$wasEbeDynamic();

    void gluon$setEbeDynamic(boolean dynamic);

    int gluon$getEbeRebuildTick();

    void gluon$setEbeRebuildTick(int tick);

    boolean gluon$isEbeBaked();

    void gluon$setEbeBaked(boolean baked);
}
