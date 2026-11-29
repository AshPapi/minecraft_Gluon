package net.ashpapi.gluon.mixin.entity;

import net.ashpapi.gluon.core.ArmorStandSleepHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ArmorStand.class, priority = 1500)
public abstract class ArmorStandOptimizationMixin extends LivingEntity implements ArmorStandSleepHolder {

    @Shadow
    public abstract boolean isMarker();

    @Unique
    private volatile int gluon$sleepTicks = 0;

    @Unique
    private double gluon$sleepX = Double.NaN;

    @Unique
    private double gluon$sleepY = Double.NaN;

    @Unique
    private double gluon$sleepZ = Double.NaN;

    protected ArmorStandOptimizationMixin(EntityType<? extends LivingEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public int gluon$getSleepTicks() {
        return this.gluon$sleepTicks;
    }

    @Override
    public void gluon$setSleepTicks(int ticks) {
        this.gluon$sleepTicks = ticks;
    }

    @Override
    public void gluon$wakeUp() {
        this.gluon$sleepTicks = 0;
    }

    @Override
    public boolean gluon$isSleeping() {
        return this.gluon$sleepTicks > 0;
    }

    @Override
    public boolean gluon$hasMovedSinceSleep(double x, double y, double z) {
        return Math.abs(x - this.gluon$sleepX) > 1.0E-4
                || Math.abs(y - this.gluon$sleepY) > 1.0E-4
                || Math.abs(z - this.gluon$sleepZ) > 1.0E-4;
    }

    @Override
    public void gluon$recordSleepPos(double x, double y, double z) {
        this.gluon$sleepX = x;
        this.gluon$sleepY = y;
        this.gluon$sleepZ = z;
    }

    @Inject(method = "hurtServer", at = @At("HEAD"))
    private void gluon$wakeUpOnHurt(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        this.gluon$wakeUp();
    }

    @Inject(method = "interact", at = @At("HEAD"))
    private void gluon$wakeUpOnInteract(Player player, InteractionHand hand, Vec3 location, CallbackInfoReturnable<InteractionResult> cir) {
        this.gluon$wakeUp();
    }

    @Inject(method = "thunderHit", at = @At("HEAD"))
    private void gluon$wakeUpOnLightning(ServerLevel level, LightningBolt lightningBolt, CallbackInfo ci) {
        this.gluon$wakeUp();
    }

    @Inject(method = "pushEntities", at = @At("HEAD"), cancellable = true)
    private void gluon$cancelPushEntities(CallbackInfo ci) {
        if (this.isMarker() || this.gluon$isSleeping()) {
            ci.cancel();
        }
    }
}
