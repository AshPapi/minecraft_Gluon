package net.ashpapi.gluon.mixin.client;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.ashpapi.gluon.client.GpuMemoryLeakHandler;
import net.ashpapi.gluon.client.GluonClientLevelLeakCleaner;
import net.ashpapi.gluon.config.GluonConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Minecraft.class, priority = 1500)
public abstract class MemoryLeakFixMixin {

    @Shadow
    public @Nullable ClientLevel level;

    @Inject(method = "disconnect(Lnet/minecraft/client/gui/screens/Screen;ZZ)V", at = @At("TAIL"))
    private void gluon$onDisconnectCleanup(Screen screen, boolean transfer, boolean isDisconnectingFromWorld, CallbackInfo ci) {
        GpuMemoryLeakHandler.getInstance().onDisconnect();
    }

    @Inject(method = "setLevel(Lnet/minecraft/client/multiplayer/ClientLevel;)V", at = @At("HEAD"))
    private void gluon$onSetLevelHead(ClientLevel newLevel, CallbackInfo ci, @Share("oldLevel") LocalRef<ClientLevel> oldLevelRef) {
        oldLevelRef.set(this.level);
        GpuMemoryLeakHandler.getInstance().onLevelChange();
    }

    @Inject(method = "setLevel(Lnet/minecraft/client/multiplayer/ClientLevel;)V", at = @At("TAIL"))
    private void gluon$onSetLevelTail(ClientLevel newLevel, CallbackInfo ci, @Share("oldLevel") LocalRef<ClientLevel> oldLevelRef) {
        ClientLevel oldLevel = oldLevelRef.get();
        if (oldLevel != null && oldLevel != this.level && GluonConfig.modernFix() && oldLevel instanceof GluonClientLevelLeakCleaner cleaner) {
            cleaner.gluon$clearRetainedLevelReferences();
        }
    }

    @Inject(method = "clearClientLevel(Lnet/minecraft/client/gui/screens/Screen;)V", at = @At("HEAD"))
    private void gluon$onClearClientLevelHead(Screen screen, CallbackInfo ci, @Share("oldLevel") LocalRef<ClientLevel> oldLevelRef) {
        oldLevelRef.set(this.level);
    }

    @Inject(method = "clearClientLevel(Lnet/minecraft/client/gui/screens/Screen;)V", at = @At("TAIL"))
    private void gluon$onClearClientLevelCleanup(Screen screen, CallbackInfo ci, @Share("oldLevel") LocalRef<ClientLevel> oldLevelRef) {
        ClientLevel oldLevel = oldLevelRef.get();
        if (oldLevel != null && oldLevel != this.level && GluonConfig.modernFix() && oldLevel instanceof GluonClientLevelLeakCleaner cleaner) {
            cleaner.gluon$clearRetainedLevelReferences();
        }
        GpuMemoryLeakHandler.getInstance().onDisconnect();
    }
}
