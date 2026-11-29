package net.ashpapi.gluon.mixin.entity;

import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.Map;
import net.ashpapi.gluon.access.GluonBrainMemoryTracker;
import net.ashpapi.gluon.core.GluonConditionSnapshot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Behavior.class, priority = 1500)
public abstract class BehaviorMemoryCacheMixin<E extends LivingEntity> {

    @Shadow @Final @Mutable
    protected Map<MemoryModuleType<?>, MemoryStatus> entryCondition;

    @Unique
    private volatile GluonConditionSnapshot gluon$snapshot = GluonConditionSnapshot.EMPTY;

    @Unique
    private @Nullable Brain<?> gluon$lastBrain;

    @Unique
    private long gluon$lastModCount;

    @Unique
    private boolean gluon$lastResult;

    @Inject(method = "<init>(Ljava/util/Map;II)V", at = @At("RETURN"))
    private void gluon$initConditionArrays(Map<MemoryModuleType<?>, MemoryStatus> entryCondition, int minDuration, int maxDuration, CallbackInfo ci) {
        if (this.entryCondition != null && !this.entryCondition.isEmpty()) {
            if (!(this.entryCondition instanceof Reference2ObjectOpenHashMap)) {
                this.entryCondition = new Reference2ObjectOpenHashMap<>(this.entryCondition);
            }
            this.gluon$rebuildSnapshot();
        }
    }

    @Unique
    private GluonConditionSnapshot gluon$rebuildSnapshot() {
        int size = this.entryCondition.size();
        if (size == 0) {
            this.gluon$snapshot = GluonConditionSnapshot.EMPTY;
            this.gluon$lastModCount = 0L;
            return GluonConditionSnapshot.EMPTY;
        }
        MemoryModuleType<?>[] keys = new MemoryModuleType<?>[size];
        MemoryStatus[] statuses = new MemoryStatus[size];
        int i = 0;
        for (Map.Entry<MemoryModuleType<?>, MemoryStatus> entry : this.entryCondition.entrySet()) {
            keys[i] = entry.getKey();
            statuses[i] = entry.getValue();
            i++;
        }
        GluonConditionSnapshot snap = new GluonConditionSnapshot(keys.length, keys, statuses);
        this.gluon$snapshot = snap;
        this.gluon$lastModCount = 0L;
        return snap;
    }

    @Inject(method = "hasRequiredMemories", at = @At("HEAD"), cancellable = true)
    private void gluon$fastHasRequiredMemories(E body, CallbackInfoReturnable<Boolean> cir) {
        int currentSize = this.entryCondition.size();
        if (currentSize == 0) {
            cir.setReturnValue(true);
            return;
        }

        GluonConditionSnapshot snap = this.gluon$snapshot;
        if (snap.sourceSize() != currentSize) {
            snap = this.gluon$rebuildSnapshot();
        }

        Brain<?> brain = body.getBrain();
        long modCount = 0L;
        if (brain instanceof GluonBrainMemoryTracker tracker) {
            modCount = tracker.gluon$getMemoryModCount();
            if (modCount != 0L && this.gluon$lastBrain == brain && this.gluon$lastModCount == modCount) {
                cir.setReturnValue(this.gluon$lastResult);
                return;
            }
        }

        MemoryModuleType<?>[] keys = snap.keys();
        MemoryStatus[] statuses = snap.statuses();
        boolean result = true;
        for (int i = 0, len = keys.length; i < len; i++) {
            if (!brain.checkMemory(keys[i], statuses[i])) {
                result = false;
                break;
            }
        }

        if (modCount != 0L) {
            this.gluon$lastBrain = brain;
            this.gluon$lastModCount = modCount;
            this.gluon$lastResult = result;
        }
        cir.setReturnValue(result);
    }
}
