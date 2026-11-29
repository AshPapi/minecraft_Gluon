package net.ashpapi.gluon.server;

public final class GluonAutosaveState {

    private static final ThreadLocal<Boolean> IN_AUTOSAVE = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private GluonAutosaveState() {}

    public static boolean isInAutoSave() {
        return IN_AUTOSAVE.get();
    }

    public static void setInAutoSave(boolean active) {
        IN_AUTOSAVE.set(active);
    }
}
