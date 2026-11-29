package net.ashpapi.gluon.access;

import java.util.function.Consumer;
import java.util.function.Predicate;
import net.ashpapi.gluon.ai.GluonPoiColumnIndex;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import org.jspecify.annotations.Nullable;

public interface GluonPoiSectionFast {

    boolean gluon$isEmpty();

    boolean gluon$mayMatchOccupancy(PoiManager.Occupancy occupancy);

    void gluon$markOccupancyDirty();

    void gluon$bindColumnIndex(@Nullable GluonPoiColumnIndex<?> columnIndex, long chunkKey, int sectionBit);

    void gluon$forEachMatchingRecord(
            Predicate<Holder<PoiType>> typePredicate,
            PoiManager.Occupancy occupancy,
            Consumer<PoiRecord> consumer
    );

    @Nullable PoiRecord gluon$getRecordAt(BlockPos pos);
}
