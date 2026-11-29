package net.ashpapi.gluon.client;

public final class GluonTextSortBypass {

    private static final ThreadLocal<int[]> DEPTH = ThreadLocal.withInitial(() -> new int[1]);

    private GluonTextSortBypass() {}

    public static void enter() {
        DEPTH.get()[0]++;
    }

    public static void exit() {
        int[] holder = DEPTH.get();
        if (holder[0] > 0) {
            holder[0]--;
        }
    }

    public static boolean isActive() {
        return DEPTH.get()[0] > 0;
    }
}
