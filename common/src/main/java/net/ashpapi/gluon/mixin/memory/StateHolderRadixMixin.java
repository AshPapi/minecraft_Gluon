package net.ashpapi.gluon.mixin.memory;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.ashpapi.gluon.access.GluonRadixStateHolder;
import net.ashpapi.gluon.memory.GluonRadixTable;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = StateHolder.class, priority = 1500)
public abstract class StateHolderRadixMixin<O, S> implements GluonRadixStateHolder<S> {

    @Shadow @Final protected O owner;
    @Shadow @Final private Comparable<?>[] propertyValues;
    @Shadow private S[][] neighbors;

    @Unique
    private GluonRadixTable<S> gluon$radixTable;

    @Unique
    private int gluon$stateIndex;

    @Override
    public void gluon$attachRadix(GluonRadixTable<S> table, int stateIndex) {
        this.gluon$radixTable = table;
        this.gluon$stateIndex = stateIndex;
        this.neighbors = null;
    }

    @Override
    public boolean gluon$hasRadix() {
        return this.gluon$radixTable != null;
    }

    @WrapMethod(method = "initializeNeighbors")
    private void gluon$skipNeighborsWhenRadixPresent(S[][] neighbors, Operation<Void> original) {
        if (this.gluon$radixTable == null) {
            original.call((Object) neighbors);
        }
    }

    @SuppressWarnings("unchecked")
    @WrapMethod(method = "setValueInternal")
    private <T extends Comparable<T>, V extends T> S gluon$fastSetValueInternal(
            Property<T> property,
            int propIdx,
            V value,
            Operation<S> original
    ) {
        GluonRadixTable<S> table = this.gluon$radixTable;
        if (table == null) {
            return original.call(property, propIdx, value);
        }
        if (Integer.compareUnsigned(propIdx, table.valueCounts.length) >= 0) {
            throw new IllegalArgumentException(
                    "Cannot set property " + property + " as it does not exist in " + this.owner
            );
        }
        if (this.propertyValues[propIdx] == value) {
            return (S) (Object) this;
        }
        int newInternal = property.getInternalIndex(value);
        int count = table.valueCounts[propIdx];
        if (Integer.compareUnsigned(newInternal, count) >= 0) {
            throw new IllegalArgumentException(
                    "Cannot set property " + property + " to " + value + " on " + this.owner + ", it is not an allowed value"
            );
        }
        int curIdx = this.gluon$stateIndex;
        if (table.bitMode) {
            int targetIdx = (curIdx & table.keepMasks[propIdx]) | (newInternal << table.shifts[propIdx]);
            return table.states[targetIdx];
        }
        int stride = table.strides[propIdx];
        int oldInternal = (curIdx / stride) % count;
        return table.states[curIdx + (newInternal - oldInternal) * stride];
    }
}
