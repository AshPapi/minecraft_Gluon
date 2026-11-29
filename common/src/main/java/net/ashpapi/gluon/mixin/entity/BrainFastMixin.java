package net.ashpapi.gluon.mixin.entity;

import com.mojang.datafixers.util.Pair;
import com.google.common.collect.ImmutableList;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceLinkedOpenHashMap;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.ashpapi.gluon.access.GluonBrainMemoryTracker;
import net.ashpapi.gluon.ai.GluonSleepableSensor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemorySlot;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.schedule.Activity;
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

@Mixin(value = Brain.class, priority = 1500)
public abstract class BrainFastMixin<E extends LivingEntity> implements GluonBrainMemoryTracker {

    @Unique
    @SuppressWarnings("rawtypes")
    private static final BehaviorControl[] GLUON$EMPTY_BEHAVIORS = new BehaviorControl[0];

    @Unique
    private static final MemorySlot<?>[] GLUON$EMPTY_SLOTS = new MemorySlot<?>[0];

    @Unique
    @SuppressWarnings("rawtypes")
    private static final Sensor[] GLUON$EMPTY_SENSORS = new Sensor[0];

    @Shadow @Final @Mutable private Map<MemoryModuleType<?>, MemorySlot<?>> memories;
    @Shadow @Final @Mutable private Map<SensorType<? extends Sensor<? super E>>, Sensor<? super E>> sensors;
    @Shadow @Final private Map<Integer, Map<Activity, Set<BehaviorControl<? super E>>>> availableBehaviorsByPriority;
    @Shadow @Final @Mutable private Map<Activity, Set<Pair<MemoryModuleType<?>, MemoryStatus>>> activityRequirements;
    @Shadow @Final private Set<Activity> activeActivities;

    @Shadow public abstract <U> void eraseMemory(MemoryModuleType<U> memoryType);

    @Unique private long gluon$memoryModCount = 1L;
    @Unique private MemorySlot<?> @Nullable [] gluon$slotArray;
    @Unique private int gluon$slotArraySourceSize = -1;
    @Unique private Sensor<? super E> @Nullable [] gluon$sensorArray;
    @Unique private int gluon$sensorArraySourceSize = -1;
    @Unique private BehaviorControl<? super E> @Nullable [] gluon$allBehaviors;
    @Unique private BehaviorControl<? super E> @Nullable [] gluon$activeBehaviors;
    @Unique private boolean gluon$activeSetExposed;
    @Unique private int gluon$lastActiveSetHash;
    @Unique private BehaviorControl<? super E> @Nullable [] gluon$runningBuffer;
    @Unique private boolean gluon$inRunningLoop;
    @Unique private byte gluon$ageSyncState;
    @Unique private byte gluon$goatItemsState;

    @Unique
    private void gluon$bumpMemoryModCount() {
        long next = this.gluon$memoryModCount + 1L;
        this.gluon$memoryModCount = next == 0L ? 1L : next;
    }

    @Override
    public long gluon$getMemoryModCount() {
        return this.gluon$memoryModCount;
    }

    @Override
    public void gluon$setSensorActive(SensorType<?> sensorType, boolean active) {
        Sensor<? super E> sensor = this.sensors.get(sensorType);
        if (sensor instanceof GluonSleepableSensor sleepable) {
            sleepable.gluon$setSensorSleeping(!active);
        }
    }

    @Inject(
        method = {
            "<init>(Ljava/util/Collection;Ljava/util/Collection;Ljava/util/List;Lnet/minecraft/world/entity/ai/memory/MemoryMap;Lnet/minecraft/util/RandomSource;)V",
            "<init>()V"
        },
        at = @At("RETURN")
    )
    private void gluon$optimizeCollectionsOnInit(CallbackInfo ci) {
        if (!(this.memories instanceof Reference2ObjectOpenHashMap)) {
            this.memories = new Reference2ObjectOpenHashMap<>(this.memories);
        }
        if (!(this.sensors instanceof Reference2ReferenceLinkedOpenHashMap)) {
            this.sensors = new Reference2ReferenceLinkedOpenHashMap<>(this.sensors);
        }
        if (!(this.activityRequirements instanceof Object2ObjectOpenHashMap)) {
            this.activityRequirements = new Object2ObjectOpenHashMap<>(this.activityRequirements);
        }
        this.gluon$slotArray = null;
        this.gluon$slotArraySourceSize = -1;
        this.gluon$sensorArray = null;
        this.gluon$sensorArraySourceSize = -1;
        this.gluon$allBehaviors = null;
        this.gluon$activeBehaviors = null;
        this.gluon$bumpMemoryModCount();
    }

    @Inject(method = "registerMemory", at = @At("HEAD"), cancellable = true)
    private void gluon$fastRegisterMemory(MemoryModuleType<?> type, CallbackInfo ci) {
        if (!this.memories.containsKey(type)) {
            this.memories.put(type, MemorySlot.create());
            this.gluon$slotArray = null;
            this.gluon$bumpMemoryModCount();
        }
        ci.cancel();
    }

    @Inject(
        method = "setMemoryInternal(Lnet/minecraft/world/entity/ai/memory/MemoryModuleType;Ljava/lang/Object;J)V",
        at = @At("HEAD")
    )
    private <U> void gluon$beforeSetMemoryTtl(
            MemoryModuleType<U> type,
            @Nullable U value,
            long ttl,
            CallbackInfo ci,
            @com.llamalad7.mixinextras.sugar.Share("hadVal") com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef hadValRef
    ) {
        MemorySlot<?> slot = this.memories.get(type);
        hadValRef.set(slot != null && slot.hasValue());
    }

    @Inject(
        method = "setMemoryInternal(Lnet/minecraft/world/entity/ai/memory/MemoryModuleType;Ljava/lang/Object;J)V",
        at = @At("RETURN")
    )
    private <U> void gluon$afterSetMemoryTtl(
            MemoryModuleType<U> type,
            @Nullable U value,
            long ttl,
            CallbackInfo ci,
            @com.llamalad7.mixinextras.sugar.Share("hadVal") com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef hadValRef
    ) {
        MemorySlot<?> slot = this.memories.get(type);
        if (slot != null && slot.hasValue() != hadValRef.get()) {
            this.gluon$bumpMemoryModCount();
        }
    }

    @Inject(
        method = "setMemoryInternal(Lnet/minecraft/world/entity/ai/memory/MemoryModuleType;Ljava/lang/Object;)V",
        at = @At("HEAD")
    )
    private <U> void gluon$beforeSetMemory(
            MemoryModuleType<U> type,
            @Nullable U value,
            CallbackInfo ci,
            @com.llamalad7.mixinextras.sugar.Share("hadVal") com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef hadValRef
    ) {
        MemorySlot<?> slot = this.memories.get(type);
        hadValRef.set(slot != null && slot.hasValue());
    }

    @Inject(
        method = "setMemoryInternal(Lnet/minecraft/world/entity/ai/memory/MemoryModuleType;Ljava/lang/Object;)V",
        at = @At("RETURN")
    )
    private <U> void gluon$afterSetMemory(
            MemoryModuleType<U> type,
            @Nullable U value,
            CallbackInfo ci,
            @com.llamalad7.mixinextras.sugar.Share("hadVal") com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef hadValRef
    ) {
        MemorySlot<?> slot = this.memories.get(type);
        if (slot != null && slot.hasValue() != hadValRef.get()) {
            this.gluon$bumpMemoryModCount();
        }
    }

    @Inject(method = "eraseMemory", at = @At("HEAD"), cancellable = true)
    private <U> void gluon$fastEraseMemory(MemoryModuleType<U> type, CallbackInfo ci) {
        MemorySlot<?> slot = this.memories.get(type);
        if (slot != null && slot.hasValue()) {
            slot.clear();
            this.gluon$bumpMemoryModCount();
        }
        ci.cancel();
    }

    @Inject(method = "clearMemories", at = @At("HEAD"), cancellable = true)
    private void gluon$fastClearMemories(CallbackInfo ci) {
        MemorySlot<?>[] slots = this.gluon$getSlotArray();
        boolean changed = false;
        for (int i = 0, len = slots.length; i < len; i++) {
            MemorySlot<?> slot = slots[i];
            if (slot.hasValue()) {
                slot.clear();
                changed = true;
            }
        }
        if (changed) {
            this.gluon$bumpMemoryModCount();
        }
        ci.cancel();
    }

    @Inject(method = "forgetOutdatedMemories", at = @At("HEAD"), cancellable = true)
    private void gluon$fastForgetOutdatedMemories(CallbackInfo ci) {
        MemorySlot<?>[] slots = this.gluon$getSlotArray();
        boolean expiredAny = false;
        for (int i = 0, len = slots.length; i < len; i++) {
            MemorySlot<?> slot = slots[i];
            if (slot.canExpire() && slot.hasValue()) {
                slot.tick();
                if (!slot.hasValue()) {
                    expiredAny = true;
                }
            }
        }
        if (expiredAny) {
            this.gluon$bumpMemoryModCount();
        }
        ci.cancel();
    }

    @Unique
    private MemorySlot<?>[] gluon$getSlotArray() {
        int size = this.memories.size();
        MemorySlot<?>[] arr = this.gluon$slotArray;
        if (arr != null && this.gluon$slotArraySourceSize == size) {
            return arr;
        }
        arr = size == 0 ? GLUON$EMPTY_SLOTS : this.memories.values().toArray(GLUON$EMPTY_SLOTS);
        this.gluon$slotArray = arr;
        this.gluon$slotArraySourceSize = size;
        return arr;
    }

    @SuppressWarnings("unchecked")
    @Unique
    private Sensor<? super E>[] gluon$getSensorArray() {
        int size = this.sensors.size();
        Sensor<? super E>[] arr = this.gluon$sensorArray;
        if (arr != null && this.gluon$sensorArraySourceSize == size) {
            return arr;
        }
        arr = size == 0 ? GLUON$EMPTY_SENSORS : this.sensors.values().toArray(GLUON$EMPTY_SENSORS);
        this.gluon$sensorArray = arr;
        this.gluon$sensorArraySourceSize = size;
        return arr;
    }

    @Inject(method = "tickSensors", at = @At("HEAD"), cancellable = true)
    private void gluon$fastTickSensors(ServerLevel level, E body, CallbackInfo ci) {
        if (body instanceof AgeableMob ageable) {
            byte curAgeState = ageable.isBaby() ? (byte) 1 : (byte) 2;
            if (this.gluon$ageSyncState != curAgeState) {
                this.gluon$ageSyncState = curAgeState;
                boolean baby = curAgeState == 1;
                this.gluon$setSensorActive(SensorType.NEAREST_ADULT, baby);
                this.gluon$setSensorActive(SensorType.VILLAGER_BABIES, baby);
                if (!baby) {
                    this.eraseMemory(MemoryModuleType.NEAREST_VISIBLE_ADULT);
                    this.eraseMemory(MemoryModuleType.VISIBLE_VILLAGER_BABIES);
                }
            }
        }
        if (body.getClass() == Goat.class) {
            byte desiredGoatState = ((Goat) body).canPickUpLoot() ? (byte) 1 : (byte) 2;
            if (this.gluon$goatItemsState != desiredGoatState) {
                this.gluon$goatItemsState = desiredGoatState;
                boolean wantItems = desiredGoatState == 1;
                this.gluon$setSensorActive(SensorType.NEAREST_ITEMS, wantItems);
                if (!wantItems) {
                    this.eraseMemory(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM);
                }
            }
        }

        Sensor<? super E>[] arr = this.gluon$getSensorArray();
        for (int i = 0, len = arr.length; i < len; i++) {
            Sensor<? super E> sensor = arr[i];
            if (sensor instanceof GluonSleepableSensor sleepable && sleepable.gluon$isSensorSleeping()) {
                continue;
            }
            sensor.tick(level, body);
        }
        ci.cancel();
    }

    @Inject(method = "addActivity", at = @At("RETURN"))
    private void gluon$invalidateOnAddActivity(
            Activity activity,
            ImmutableList<? extends Pair<Integer, ? extends BehaviorControl<? super E>>> pairs,
            Set<Pair<MemoryModuleType<?>, MemoryStatus>> conditions,
            Set<MemoryModuleType<?>> memoriesToErase,
            CallbackInfo ci
    ) {
        this.gluon$allBehaviors = null;
        this.gluon$activeBehaviors = null;
    }

    @Inject(method = "removeAllBehaviors", at = @At("RETURN"))
    private void gluon$invalidateOnRemoveAllBehaviors(CallbackInfo ci) {
        this.gluon$allBehaviors = null;
        this.gluon$activeBehaviors = null;
    }

    @Inject(method = "setActiveActivity", at = @At("RETURN"))
    private void gluon$invalidateOnSetActiveActivity(Activity activity, CallbackInfo ci) {
        this.gluon$activeBehaviors = null;
    }

    @Inject(method = "setCoreActivities", at = @At("RETURN"))
    private void gluon$invalidateOnSetCoreActivities(Set<Activity> core, CallbackInfo ci) {
        this.gluon$activeBehaviors = null;
    }

    @Inject(method = "getActiveActivities", at = @At("HEAD"))
    private void gluon$markActiveSetExposed(CallbackInfoReturnable<Set<Activity>> cir) {
        this.gluon$activeSetExposed = true;
    }

    @SuppressWarnings("unchecked")
    @Unique
    private BehaviorControl<? super E>[] gluon$getAllBehaviors() {
        BehaviorControl<? super E>[] arr = this.gluon$allBehaviors;
        if (arr != null) {
            return arr;
        }
        int total = 0;
        for (Map<Activity, Set<BehaviorControl<? super E>>> byActivity : this.availableBehaviorsByPriority.values()) {
            for (Set<BehaviorControl<? super E>> set : byActivity.values()) {
                total += set.size();
            }
        }
        if (total == 0) {
            this.gluon$allBehaviors = GLUON$EMPTY_BEHAVIORS;
            return GLUON$EMPTY_BEHAVIORS;
        }
        arr = new BehaviorControl[total];
        int idx = 0;
        for (Map<Activity, Set<BehaviorControl<? super E>>> byActivity : this.availableBehaviorsByPriority.values()) {
            for (Set<BehaviorControl<? super E>> set : byActivity.values()) {
                for (BehaviorControl<? super E> b : set) {
                    arr[idx++] = b;
                }
            }
        }
        if (idx != total) {
            arr = Arrays.copyOf(arr, idx);
        }
        this.gluon$allBehaviors = arr;
        return arr;
    }

    @SuppressWarnings("unchecked")
    @Unique
    private BehaviorControl<? super E>[] gluon$getActiveBehaviors() {
        BehaviorControl<? super E>[] arr = this.gluon$activeBehaviors;
        if (arr != null) {
            if (!this.gluon$activeSetExposed) {
                return arr;
            }
            if (this.activeActivities.hashCode() == this.gluon$lastActiveSetHash) {
                return arr;
            }
        }
        int total = 0;
        for (Map<Activity, Set<BehaviorControl<? super E>>> byActivity : this.availableBehaviorsByPriority.values()) {
            for (Map.Entry<Activity, Set<BehaviorControl<? super E>>> entry : byActivity.entrySet()) {
                if (this.activeActivities.contains(entry.getKey())) {
                    total += entry.getValue().size();
                }
            }
        }
        if (total == 0) {
            this.gluon$activeBehaviors = GLUON$EMPTY_BEHAVIORS;
            if (this.gluon$activeSetExposed) {
                this.gluon$lastActiveSetHash = this.activeActivities.hashCode();
            }
            return GLUON$EMPTY_BEHAVIORS;
        }
        arr = new BehaviorControl[total];
        int idx = 0;
        for (Map<Activity, Set<BehaviorControl<? super E>>> byActivity : this.availableBehaviorsByPriority.values()) {
            for (Map.Entry<Activity, Set<BehaviorControl<? super E>>> entry : byActivity.entrySet()) {
                if (this.activeActivities.contains(entry.getKey())) {
                    for (BehaviorControl<? super E> b : entry.getValue()) {
                        arr[idx++] = b;
                    }
                }
            }
        }
        if (idx != total) {
            arr = Arrays.copyOf(arr, idx);
        }
        this.gluon$activeBehaviors = arr;
        if (this.gluon$activeSetExposed) {
            this.gluon$lastActiveSetHash = this.activeActivities.hashCode();
        }
        return arr;
    }

    @Inject(method = "getRunningBehaviors", at = @At("HEAD"), cancellable = true)
    private void gluon$fastGetRunningBehaviors(CallbackInfoReturnable<List<BehaviorControl<? super E>>> cir) {
        BehaviorControl<? super E>[] all = this.gluon$getAllBehaviors();
        ObjectArrayList<BehaviorControl<? super E>> running = new ObjectArrayList<>();
        for (int i = 0, len = all.length; i < len; i++) {
            BehaviorControl<? super E> behavior = all[i];
            if (behavior.getStatus() == Behavior.Status.RUNNING) {
                running.add(behavior);
            }
        }
        cir.setReturnValue(running);
    }

    @Inject(method = "startEachNonRunningBehavior", at = @At("HEAD"), cancellable = true)
    private void gluon$fastStartEachNonRunningBehavior(ServerLevel level, E body, CallbackInfo ci) {
        long timestamp = level.getGameTime();
        BehaviorControl<? super E>[] active = this.gluon$getActiveBehaviors();
        for (int i = 0, len = active.length; i < len; i++) {
            BehaviorControl<? super E> behavior = active[i];
            if (behavior.getStatus() == Behavior.Status.STOPPED) {
                behavior.tryStart(level, body, timestamp);
            }
        }
        ci.cancel();
    }

    @SuppressWarnings("unchecked")
    @Inject(method = "tickEachRunningBehavior", at = @At("HEAD"), cancellable = true)
    private void gluon$fastTickEachRunningBehavior(ServerLevel level, E body, CallbackInfo ci) {
        ci.cancel();
        BehaviorControl<? super E>[] all = this.gluon$getAllBehaviors();
        int total = all.length;
        if (total == 0) {
            return;
        }
        long timestamp = level.getGameTime();
        boolean reentrant = this.gluon$inRunningLoop;
        BehaviorControl<? super E>[] buf;
        if (reentrant) {
            buf = new BehaviorControl[Math.min(total, 16)];
        } else {
            this.gluon$inRunningLoop = true;
            buf = this.gluon$runningBuffer;
            if (buf == null) {
                buf = new BehaviorControl[16];
                this.gluon$runningBuffer = buf;
            }
        }
        int count = 0;
        try {
            for (int i = 0; i < total; i++) {
                BehaviorControl<? super E> behavior = all[i];
                if (behavior.getStatus() == Behavior.Status.RUNNING) {
                    if (count == buf.length) {
                        buf = Arrays.copyOf(buf, buf.length << 1);
                        if (!reentrant) {
                            this.gluon$runningBuffer = buf;
                        }
                    }
                    buf[count++] = behavior;
                }
            }
            for (int i = 0; i < count; i++) {
                BehaviorControl<? super E> behavior = buf[i];
                buf[i] = null;
                behavior.tickOrStop(level, body, timestamp);
            }
        } finally {
            if (!reentrant) {
                Arrays.fill(buf, 0, count, null);
                this.gluon$inRunningLoop = false;
            }
        }
    }

    @SuppressWarnings("unchecked")
    @Inject(method = "stopAll", at = @At("HEAD"), cancellable = true)
    private void gluon$fastStopAll(ServerLevel level, E body, CallbackInfo ci) {
        ci.cancel();
        BehaviorControl<? super E>[] all = this.gluon$getAllBehaviors();
        int total = all.length;
        if (total == 0) {
            return;
        }
        long timestamp = body.level().getGameTime();
        boolean reentrant = this.gluon$inRunningLoop;
        BehaviorControl<? super E>[] buf;
        if (reentrant) {
            buf = new BehaviorControl[Math.min(total, 16)];
        } else {
            this.gluon$inRunningLoop = true;
            buf = this.gluon$runningBuffer;
            if (buf == null) {
                buf = new BehaviorControl[16];
                this.gluon$runningBuffer = buf;
            }
        }
        int count = 0;
        try {
            for (int i = 0; i < total; i++) {
                BehaviorControl<? super E> behavior = all[i];
                if (behavior.getStatus() == Behavior.Status.RUNNING) {
                    if (count == buf.length) {
                        buf = Arrays.copyOf(buf, buf.length << 1);
                        if (!reentrant) {
                            this.gluon$runningBuffer = buf;
                        }
                    }
                    buf[count++] = behavior;
                }
            }
            for (int i = 0; i < count; i++) {
                BehaviorControl<? super E> behavior = buf[i];
                buf[i] = null;
                behavior.doStop(level, body, timestamp);
            }
        } finally {
            if (!reentrant) {
                Arrays.fill(buf, 0, count, null);
                this.gluon$inRunningLoop = false;
            }
        }
    }
}
