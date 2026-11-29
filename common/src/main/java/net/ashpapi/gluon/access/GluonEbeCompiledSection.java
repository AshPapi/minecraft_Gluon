package net.ashpapi.gluon.access;

import java.util.List;
import org.jspecify.annotations.Nullable;

public interface GluonEbeCompiledSection {

    void gluon$addEbeBakedTracker(GluonEbeDynamicTracker tracker);

    void gluon$addEbeUnbakedTracker(GluonEbeDynamicTracker tracker);

    @Nullable List<GluonEbeDynamicTracker> gluon$getEbeBakedTrackers();

    @Nullable List<GluonEbeDynamicTracker> gluon$getEbeUnbakedTrackers();

    void gluon$copyEbeTrackersFrom(GluonEbeCompiledSection source);
}
