package net.ashpapi.gluon.mixin.worldgen;

import java.lang.ref.WeakReference;
import net.minecraft.world.attribute.EnvironmentAttributeProbe;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EnvironmentAttributeProbe.class, priority = 1500)
public abstract class EnvironmentAttributeProbeMixin {

    @Unique
    private WeakReference<Level> gluon$cachedLevel = new WeakReference<>(null);

    @Unique
    private double gluon$lastX = Double.NaN;

    @Unique
    private double gluon$lastY = Double.NaN;

    @Unique
    private double gluon$lastZ = Double.NaN;

    @Unique
    private long gluon$lastSampleTick = Long.MIN_VALUE;

    @Inject(method = "reset", at = @At("RETURN"))
    private void gluon$onReset(CallbackInfo ci) {
        this.gluon$cachedLevel = new WeakReference<>(null);
        this.gluon$lastX = Double.NaN;
        this.gluon$lastSampleTick = Long.MIN_VALUE;
    }

    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/attribute/SpatialAttributeInterpolator;clear()V"
            ),
            cancellable = true
    )
    private void gluon$skipRedundantBiomeSampling(Level level, Vec3 position, CallbackInfo ci) {
        long gameTime = level.getGameTime();
        if (this.gluon$cachedLevel.get() == level && (gameTime - this.gluon$lastSampleTick) < 20L && gameTime >= this.gluon$lastSampleTick) {
            double dx = position.x - this.gluon$lastX;
            double dy = position.y - this.gluon$lastY;
            double dz = position.z - this.gluon$lastZ;
            if (dx * dx + dy * dy + dz * dz < 1.0E-4) {
                ci.cancel();
                return;
            }
        }
        this.gluon$cachedLevel = new WeakReference<>(level);
        this.gluon$lastX = position.x;
        this.gluon$lastY = position.y;
        this.gluon$lastZ = position.z;
        this.gluon$lastSampleTick = gameTime;
    }
}
