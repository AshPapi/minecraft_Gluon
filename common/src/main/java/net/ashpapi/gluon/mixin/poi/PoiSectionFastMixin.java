package net.ashpapi.gluon.mixin.poi;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import it.unimi.dsi.fastutil.shorts.Short2ObjectMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.ashpapi.gluon.access.GluonPoiRecordOwner;
import net.ashpapi.gluon.access.GluonPoiSectionFast;
import net.ashpapi.gluon.ai.GluonPoiColumnIndex;
import net.ashpapi.gluon.ai.GluonSinglePoiTypeFilter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiSection;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = PoiSection.class, priority = 1500)
public abstract class PoiSectionFastMixin implements GluonPoiSectionFast {

    @Shadow
    @Final
    private Short2ObjectMap<PoiRecord> records;

    @Shadow
    @Final
    private Map<Holder<PoiType>, Set<PoiRecord>> byType;

    @Unique
    private boolean gluon$occupancyDirty = true;

    @Unique
    private boolean gluon$hasAnySpace;

    @Unique
    private boolean gluon$hasAnyOccupied;

    @Unique
    private @Nullable GluonPoiColumnIndex<?> gluon$columnIndex;

    @Unique
    private long gluon$chunkKey;

    @Unique
    private int gluon$sectionBit = -1;

    @Unique
    private void gluon$recomputeOccupancy() {
        boolean anySpace = false;
        boolean anyOccupied = false;
        if (!this.records.isEmpty()) {
            for (PoiRecord rec : this.records.values()) {
                if (rec.hasSpace()) {
                    anySpace = true;
                }
                if (rec.isOccupied()) {
                    anyOccupied = true;
                }
                if (anySpace && anyOccupied) {
                    break;
                }
            }
        }
        this.gluon$hasAnySpace = anySpace;
        this.gluon$hasAnyOccupied = anyOccupied;
        this.gluon$occupancyDirty = false;
    }

    @Override
    public boolean gluon$isEmpty() {
        return this.records.isEmpty();
    }

    @Override
    public boolean gluon$mayMatchOccupancy(PoiManager.Occupancy occupancy) {
        if (this.records.isEmpty()) {
            return false;
        }
        if (occupancy == PoiManager.Occupancy.ANY) {
            return true;
        }
        if (this.gluon$occupancyDirty) {
            gluon$recomputeOccupancy();
        }
        if (occupancy == PoiManager.Occupancy.HAS_SPACE) {
            return this.gluon$hasAnySpace;
        }
        if (occupancy == PoiManager.Occupancy.IS_OCCUPIED) {
            return this.gluon$hasAnyOccupied;
        }
        return true;
    }

    @Override
    public void gluon$markOccupancyDirty() {
        this.gluon$occupancyDirty = true;
    }

    @Override
    public void gluon$bindColumnIndex(@Nullable GluonPoiColumnIndex<?> columnIndex, long chunkKey, int sectionBit) {
        this.gluon$columnIndex = columnIndex;
        this.gluon$chunkKey = chunkKey;
        this.gluon$sectionBit = sectionBit;
    }

    @Override
    public void gluon$forEachMatchingRecord(
            Predicate<Holder<PoiType>> typePredicate,
            PoiManager.Occupancy occupancy,
            Consumer<PoiRecord> consumer
    ) {
        if (!gluon$mayMatchOccupancy(occupancy) || this.byType.isEmpty()) {
            return;
        }
        Predicate<? super PoiRecord> occTest = occupancy.getTest();
        if (typePredicate instanceof GluonSinglePoiTypeFilter single) {
            Set<PoiRecord> matchingSet = this.byType.get(single.targetType());
            if (matchingSet != null && !matchingSet.isEmpty()) {
                for (PoiRecord record : matchingSet) {
                    if (occTest.test(record)) {
                        consumer.accept(record);
                    }
                }
            }
            return;
        }
        for (Map.Entry<Holder<PoiType>, Set<PoiRecord>> entry : this.byType.entrySet()) {
            Set<PoiRecord> set = entry.getValue();
            if (!set.isEmpty() && typePredicate.test(entry.getKey())) {
                for (PoiRecord record : set) {
                    if (occTest.test(record)) {
                        consumer.accept(record);
                    }
                }
            }
        }
    }

    @Override
    public @Nullable PoiRecord gluon$getRecordAt(BlockPos pos) {
        if (this.records.isEmpty()) {
            return null;
        }
        return this.records.get(SectionPos.sectionRelativePos(pos));
    }

    @Inject(method = "add(Lnet/minecraft/world/entity/ai/village/poi/PoiRecord;)Z", at = @At("RETURN"))
    private void gluon$onAddRecord(PoiRecord record, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && record != null) {
            ((GluonPoiRecordOwner) record).gluon$setOwnerSection(this);
            this.gluon$occupancyDirty = true;
            if (this.records.size() == 1 && this.gluon$columnIndex != null) {
                this.gluon$columnIndex.gluon$setSectionNonEmpty(this.gluon$chunkKey, this.gluon$sectionBit, true);
            }
        }
    }

    @WrapOperation(
        method = "remove",
        at = @At(
            value = "INVOKE",
            target = "Lit/unimi/dsi/fastutil/shorts/Short2ObjectMap;remove(S)Ljava/lang/Object;"
        )
    )
    private Object gluon$clearOwnerOnRemove(Short2ObjectMap<PoiRecord> map, short key, Operation<Object> original) {
        Object removedObj = original.call(map, key);
        if (removedObj instanceof PoiRecord removed) {
            ((GluonPoiRecordOwner) removed).gluon$setOwnerSection(null);
            this.gluon$occupancyDirty = true;
            if (map.isEmpty() && this.gluon$columnIndex != null) {
                this.gluon$columnIndex.gluon$setSectionNonEmpty(this.gluon$chunkKey, this.gluon$sectionBit, false);
            }
        }
        return removedObj;
    }

    @Inject(method = "release", at = @At("RETURN"))
    private void gluon$onRelease(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) {
            this.gluon$occupancyDirty = true;
        }
    }

    @Inject(method = "clear", at = @At("HEAD"))
    private void gluon$onClear(CallbackInfo ci) {
        if (!this.records.isEmpty()) {
            for (PoiRecord rec : this.records.values()) {
                ((GluonPoiRecordOwner) rec).gluon$setOwnerSection(null);
            }
        }
        this.gluon$hasAnySpace = false;
        this.gluon$hasAnyOccupied = false;
        this.gluon$occupancyDirty = false;
        if (this.gluon$columnIndex != null) {
            this.gluon$columnIndex.gluon$setSectionNonEmpty(this.gluon$chunkKey, this.gluon$sectionBit, false);
        }
    }

    @Inject(method = "refresh", at = @At("RETURN"))
    private void gluon$onRefresh(Consumer<BiConsumer<BlockPos, Holder<PoiType>>> consumer, CallbackInfo ci) {
        boolean nonEmpty = !this.records.isEmpty();
        if (nonEmpty) {
            for (PoiRecord rec : this.records.values()) {
                ((GluonPoiRecordOwner) rec).gluon$setOwnerSection(this);
            }
        }
        this.gluon$occupancyDirty = true;
        if (this.gluon$columnIndex != null) {
            this.gluon$columnIndex.gluon$setSectionNonEmpty(this.gluon$chunkKey, this.gluon$sectionBit, nonEmpty);
        }
    }

    @Inject(method = "getRecords", at = @At("HEAD"), cancellable = true)
    private void gluon$fastEmptyGetRecords(
            Predicate<Holder<PoiType>> typePredicate,
            PoiManager.Occupancy occupancy,
            CallbackInfoReturnable<Stream<PoiRecord>> cir
    ) {
        if (!gluon$mayMatchOccupancy(occupancy)) {
            cir.setReturnValue(Stream.empty());
        }
    }

    @Inject(method = "exists", at = @At("HEAD"), cancellable = true)
    private void gluon$fastEmptyExists(BlockPos pos, Predicate<Holder<PoiType>> predicate, CallbackInfoReturnable<Boolean> cir) {
        PoiRecord rec = gluon$getRecordAt(pos);
        cir.setReturnValue(rec != null && predicate.test(rec.getPoiType()));
    }

    @Inject(method = "getFreeTickets", at = @At("HEAD"), cancellable = true)
    private void gluon$fastEmptyFreeTickets(BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        PoiRecord rec = gluon$getRecordAt(pos);
        cir.setReturnValue(rec != null ? rec.getFreeTickets() : 0);
    }

    @Inject(method = "getType", at = @At("HEAD"), cancellable = true)
    private void gluon$fastEmptyGetType(BlockPos pos, CallbackInfoReturnable<Optional<Holder<PoiType>>> cir) {
        PoiRecord rec = gluon$getRecordAt(pos);
        cir.setReturnValue(rec != null ? Optional.of(rec.getPoiType()) : Optional.empty());
    }
}
