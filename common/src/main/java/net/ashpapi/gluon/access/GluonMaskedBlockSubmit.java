package net.ashpapi.gluon.access;

public interface GluonMaskedBlockSubmit {

    default byte gluon$getFaceMask() {
        return (byte) 0x7F;
    }

    default void gluon$setFaceMask(byte mask) {
    }
}
