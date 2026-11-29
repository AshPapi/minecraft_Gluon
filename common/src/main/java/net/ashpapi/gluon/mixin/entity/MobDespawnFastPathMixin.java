package net.ashpapi.gluon.mixin.entity;

import java.util.List;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.ashpapi.gluon.platform.GluonRuntimeHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Mob.class, priority = 1500)
public abstract class MobDespawnFastPathMixin extends LivingEntity {

    protected MobDespawnFastPathMixin(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    @Shadow public abstract boolean isPersistenceRequired();
    @Shadow public abstract boolean requiresCustomPersistence();
    @Shadow public abstract boolean removeWhenFarAway(double distSqr);

    @Inject(method = "checkDespawn", at = @At("HEAD"), cancellable = true)
    private void gluon$fastCheckDespawn(CallbackInfo ci) {
        ci.cancel();

        if (GluonRuntimeHooks.INSTANCE.checkMobDespawn((Mob) (Object) this)) {
            return;
        }

        if (this.level().getDifficulty() == Difficulty.PEACEFUL && !this.getType().isAllowedInPeaceful()) {
            this.discard();
            return;
        }

        boolean persistent = this.isPersistenceRequired() || this.requiresCustomPersistence();

        int instantDespawnDist = this.getType().getCategory().getDespawnDistance();
        double maxDistSqr = (double) instantDespawnDist * instantDespawnDist;

        List<? extends Player> players = this.level().players();
        if (players.isEmpty()) {
            return;
        }

        int noDespawnDist = this.getType().getCategory().getNoDespawnDistance();
        double noDespawnDistSqr = (double) noDespawnDist * noDespawnDist;

        double mx = this.getX();
        double my = this.getY();
        double mz = this.getZ();

        if (persistent) {
            for (int i = 0; i < players.size(); i++) {
                Player player = players.get(i);
                if (player.isSpectator()) {
                    continue;
                }
                double dx = Math.abs(mx - player.getX());
                if (dx >= noDespawnDist) continue;
                double dz = Math.abs(mz - player.getZ());
                if (dz >= noDespawnDist) continue;
                double dy = Math.abs(my - player.getY());
                if (dy >= noDespawnDist) continue;
                if (dx * dx + dy * dy + dz * dz < noDespawnDistSqr) {
                    this.noActionTime = 0;
                    return;
                }
            }
            return;
        }

        double closestDistSqr = Double.MAX_VALUE;
        boolean hasNonSpectators = false;

        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            if (player.isSpectator()) {
                continue;
            }
            hasNonSpectators = true;

            double px = player.getX();
            double dx = Math.abs(mx - px);
            if (dx > instantDespawnDist) continue;

            double pz = player.getZ();
            double dz = Math.abs(mz - pz);
            if (dz > instantDespawnDist) continue;

            double py = player.getY();
            double dy = Math.abs(my - py);
            if (dy > instantDespawnDist) continue;

            double d2 = dx * dx + dy * dy + dz * dz;

            if (d2 < noDespawnDistSqr) {
                this.noActionTime = 0;
                return;
            }

            if (d2 < closestDistSqr) {
                closestDistSqr = d2;
            }
        }

        if (!hasNonSpectators) {
            return;
        }

        if (closestDistSqr > maxDistSqr) {
            if (closestDistSqr == Double.MAX_VALUE) {
                for (int i = 0; i < players.size(); i++) {
                    Player player = players.get(i);
                    if (player.isSpectator()) {
                        continue;
                    }
                    double dx = mx - player.getX();
                    double dy = my - player.getY();
                    double dz = mz - player.getZ();
                    double d2 = dx * dx + dy * dy + dz * dz;
                    if (d2 < closestDistSqr) {
                        closestDistSqr = d2;
                    }
                }
            }
            if (this.removeWhenFarAway(closestDistSqr)) {
                this.discard();
            }
            return;
        }

        if (this.noActionTime > 600 && this.getRandom().nextInt(800) == 0 && closestDistSqr > noDespawnDistSqr && this.removeWhenFarAway(closestDistSqr)) {
            this.discard();
        }
    }
}
