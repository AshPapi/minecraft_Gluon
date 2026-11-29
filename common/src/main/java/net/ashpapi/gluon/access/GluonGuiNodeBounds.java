package net.ashpapi.gluon.access;

public interface GluonGuiNodeBounds {

    int GLUON$CONTOUR_ELEMENTS = 0;
    int GLUON$CONTOUR_ITEMS = 1;
    int GLUON$CONTOUR_TEXTS = 2;
    int GLUON$CONTOUR_PIP = 3;

    int gluon$checkIntersection(int kind, int actualListSize, int left, int top, int right, int bottom);

    static long gluon$computeTileMask(int left, int top, int right, int bottom) {
        int x0 = Math.clamp(left >> 6, 0, 7);
        int x1 = Math.clamp((right - 1) >> 6, 0, 7);
        int y0 = Math.clamp(top >> 6, 0, 7);
        int y1 = Math.clamp((bottom - 1) >> 6, 0, 7);
        long rowBits = (2L << x1) - (1L << x0);
        long yMask = (-1L >>> ((7 - y1) << 3)) & (-1L << (y0 << 3));
        return (0x0101010101010101L * rowBits) & yMask;
    }
}
