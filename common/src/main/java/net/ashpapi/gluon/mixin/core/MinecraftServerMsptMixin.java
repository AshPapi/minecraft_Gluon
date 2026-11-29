package net.ashpapi.gluon.mixin.core;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.function.BooleanSupplier;
import net.ashpapi.gluon.server.GluonAutosaveState;
import net.ashpapi.gluon.server.GluonMsptController;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.util.thread.ReentrantBlockableEventLoop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MinecraftServer.class, priority = 1500)
public abstract class MinecraftServerMsptMixin extends ReentrantBlockableEventLoop<TickTask> {

    @Unique
    private long gluon$tickStartNanos;

    @Unique
    private volatile boolean gluon$inStopSaving;

    @Unique
    private volatile boolean gluon$finishedSaving;

    protected MinecraftServerMsptMixin(String name) {
        super(name, false);
    }

    @Inject(method = "runServer", at = @At("HEAD"))
    private void gluon$resetMsptOnServerStart(CallbackInfo ci) {
        this.gluon$inStopSaving = false;
        this.gluon$finishedSaving = false;
        GluonMsptController.reset();
    }

    @Inject(method = "stopServer", at = @At("HEAD"))
    private void gluon$beginStopServerSaving(CallbackInfo ci) {
        this.gluon$finishedSaving = false;
        this.gluon$inStopSaving = true;
    }

    @Inject(
            method = "stopServer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/MinecraftServer;saveAllChunks(ZZZ)Z",
                    shift = At.Shift.AFTER
            )
    )
    private void gluon$markFinishedSavingWorlds(CallbackInfo ci) {
        this.gluon$finishedSaving = true;
        this.gluon$inStopSaving = false;
    }

    @Inject(method = "stopServer", at = @At("RETURN"))
    private void gluon$finishStopServerSaving(CallbackInfo ci) {
        this.gluon$finishedSaving = true;
        this.gluon$inStopSaving = false;
    }

    @WrapMethod(method = "scheduleExecutables")
    private boolean gluon$keepScheduleExecutablesUntilSaved(Operation<Boolean> original) {
        if (original.call()) {
            return true;
        }
        return this.gluon$inStopSaving && !this.gluon$finishedSaving && super.scheduleExecutables();
    }

    @Inject(method = "tickServer", at = @At("HEAD"))
    private void gluon$markServerTickStart(BooleanSupplier haveTime, CallbackInfo ci) {
        this.gluon$tickStartNanos = System.nanoTime();
    }

    @Inject(method = "tickServer", at = @At("TAIL"))
    private void gluon$recordServerTickDuration(BooleanSupplier haveTime, CallbackInfo ci) {
        long start = this.gluon$tickStartNanos;
        if (start != 0L) {
            GluonMsptController.recordTickNanos(System.nanoTime() - start);
        }
    }

    @WrapMethod(method = "autoSave")
    private void gluon$markAutoSaveContext(Operation<Void> original) {
        boolean prev = GluonAutosaveState.isInAutoSave();
        GluonAutosaveState.setInAutoSave(true);
        try {
            original.call();
        } finally {
            GluonAutosaveState.setInAutoSave(prev);
        }
    }
}
