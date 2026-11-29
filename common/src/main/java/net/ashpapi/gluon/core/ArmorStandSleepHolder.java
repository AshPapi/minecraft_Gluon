package net.ashpapi.gluon.core;

public interface ArmorStandSleepHolder {
    int gluon$getSleepTicks();
    void gluon$setSleepTicks(int ticks);
    void gluon$wakeUp();
    boolean gluon$isSleeping();
    boolean gluon$hasMovedSinceSleep(double x, double y, double z);
    void gluon$recordSleepPos(double x, double y, double z);
}
