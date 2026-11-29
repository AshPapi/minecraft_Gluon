package net.ashpapi.gluon.mixin.memory;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import net.ashpapi.gluon.memory.GluonCompactThreadingDetector;
import net.minecraft.util.ThreadingDetector;
import net.minecraft.world.level.chunk.PalettedContainer;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = PalettedContainer.class, priority = 1500)
public abstract class PalettedContainerThreadingMixin {

    @Unique
    private static final @Nullable VarHandle GLUON$LOCK_STATE_HANDLE = gluon$resolveLockHandle();

    @Shadow
    @Final
    private @Nullable ThreadingDetector threadingDetector;

    @Unique
    @SuppressWarnings("unused")
    private volatile byte gluon$lockState;

    @Unique
    private static @Nullable VarHandle gluon$resolveLockHandle() {
        try {
            return MethodHandles.lookup().findVarHandle(PalettedContainer.class, "gluon$lockState", byte.class);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    @WrapOperation(
        method = "<init>*",
        at = @At(
            value = "NEW",
            target = "(Ljava/lang/String;)Lnet/minecraft/util/ThreadingDetector;"
        )
    )
    private static @Nullable ThreadingDetector gluon$suppressThreadingDetectorAllocation(
            String name,
            Operation<ThreadingDetector> original
    ) {
        if (GLUON$LOCK_STATE_HANDLE == null) {
            return original.call(name);
        }
        return null;
    }

    @WrapMethod(method = "acquire")
    private void gluon$fastAcquire(Operation<Void> original) {
        if (this.threadingDetector != null || GLUON$LOCK_STATE_HANDLE == null) {
            original.call();
            return;
        }
        if (!GLUON$LOCK_STATE_HANDLE.compareAndSet(this, GluonCompactThreadingDetector.UNLOCKED, GluonCompactThreadingDetector.LOCKED)) {
            GluonCompactThreadingDetector.handleAcquireContention(this, GLUON$LOCK_STATE_HANDLE, "PalettedContainer");
        }
    }

    @WrapMethod(method = "release")
    private void gluon$fastRelease(Operation<Void> original) {
        if (this.threadingDetector != null || GLUON$LOCK_STATE_HANDLE == null) {
            original.call();
            return;
        }
        if (!GLUON$LOCK_STATE_HANDLE.compareAndSet(this, GluonCompactThreadingDetector.LOCKED, GluonCompactThreadingDetector.UNLOCKED)) {
            GluonCompactThreadingDetector.handleReleaseContention(this, GLUON$LOCK_STATE_HANDLE, "PalettedContainer");
        }
    }
}
