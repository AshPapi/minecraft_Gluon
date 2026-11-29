package net.ashpapi.gluon.access;

import org.jspecify.annotations.Nullable;

public interface GluonCullableBlockState {

    default int gluon$getCullFlags() {
        return 0;
    }

    default void gluon$setCullFlags(int flags) {
    }

    default void gluon$setCullData(int flags, long[] @Nullable [] faceMasks) {
    }

    default long @Nullable [] gluon$getFaceMask(int slot) {
        return null;
    }
}
