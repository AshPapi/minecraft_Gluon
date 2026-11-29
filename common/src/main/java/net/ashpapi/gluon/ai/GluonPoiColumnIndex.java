package net.ashpapi.gluon.ai;

import java.util.Optional;

public interface GluonPoiColumnIndex<R> {
    long gluon$getColumnNonEmptyMask(long chunkKey);
    void gluon$setSectionNonEmpty(long chunkKey, int bit, boolean nonEmpty);
    Optional<R> gluon$getLoadedSectionDirect(long sectionKey);
    default void gluon$removeChunkColumn(long chunkKey) {}
}
