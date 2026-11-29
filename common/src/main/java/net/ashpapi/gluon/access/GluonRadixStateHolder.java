package net.ashpapi.gluon.access;

import net.ashpapi.gluon.memory.GluonRadixTable;

public interface GluonRadixStateHolder<S> {
    void gluon$attachRadix(GluonRadixTable<S> table, int stateIndex);

    boolean gluon$hasRadix();
}
