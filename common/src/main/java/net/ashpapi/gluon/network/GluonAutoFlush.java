package net.ashpapi.gluon.network;

public interface GluonAutoFlush {

    void gluon$suspendAutoFlush();

    void gluon$resumeAutoFlush();
}
