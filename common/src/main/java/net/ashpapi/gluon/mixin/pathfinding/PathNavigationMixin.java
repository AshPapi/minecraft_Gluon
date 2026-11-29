package net.ashpapi.gluon.mixin.pathfinding;

import java.util.Set;
import net.ashpapi.gluon.access.GluonActiveNavigationHost;
import net.ashpapi.gluon.pathfinding.GluonPathTypeHelper;
import net.ashpapi.gluon.pathfinding.GluonTrackedNavigatingMob;
import net.ashpapi.gluon.pathfinding.GluonTrackedNavigation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = PathNavigation.class, priority = 1500)
public abstract class PathNavigationMixin implements GluonTrackedNavigation {

    @Shadow
    @Final
    protected Mob mob;

    @Shadow
    @Final
    protected Level level;

    @Shadow
    protected @Nullable Path path;

    @Shadow
    protected boolean hasDelayedRecomputation;

    @Unique
    private boolean gluon$registeredActive;

    @Unique
    private boolean gluon$computeShouldBeActive() {
        if (!(this.level instanceof ServerLevel)) {
            return false;
        }
        GluonTrackedNavigatingMob trackedMob = (GluonTrackedNavigatingMob) this.mob;
        if (!trackedMob.gluon$isTrackedInServerLevel()) {
            return false;
        }
        if (trackedMob.gluon$getRawNavigation() != (Object) this) {
            return false;
        }
        if (this.mob.getControlledVehicle() instanceof Mob) {
            return false;
        }
        if (GluonPathTypeHelper.hasCustomShouldRecomputePath(this.getClass())) {
            return true;
        }
        if (this.hasDelayedRecomputation) {
            return true;
        }
        Path p = this.path;
        return p != null && !p.isDone();
    }

    @Override
    public void gluon$syncActiveState() {
        boolean want = gluon$computeShouldBeActive();
        if (want != this.gluon$registeredActive) {
            this.gluon$registeredActive = want;
            if (this.level instanceof GluonActiveNavigationHost host) {
                PathNavigation self = (PathNavigation) (Object) this;
                if (want) {
                    host.gluon$addActiveNavigation(self);
                } else {
                    host.gluon$removeActiveNavigation(self);
                }
            }
        }
    }

    @Override
    public void gluon$forceUnregister() {
        if (this.gluon$registeredActive) {
            this.gluon$registeredActive = false;
            if (this.level instanceof GluonActiveNavigationHost host) {
                host.gluon$removeActiveNavigation((PathNavigation) (Object) this);
            }
        }
    }

    @Inject(method = "createPath(Ljava/util/Set;IZIF)Lnet/minecraft/world/level/pathfinder/Path;", at = @At("HEAD"), cancellable = true)
    private void gluon$fastExitEmptyTargets(Set<BlockPos> targets, int reachRange, boolean offsetUpward, int accuracy, float followRange, CallbackInfoReturnable<@Nullable Path> cir) {
        if (targets.isEmpty()) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "moveTo(Lnet/minecraft/world/level/pathfinder/Path;D)Z", at = @At("RETURN"))
    private void gluon$onMoveTo(Path newPath, double speed, CallbackInfoReturnable<Boolean> cir) {
        if (this.level instanceof ServerLevel) {
            this.gluon$syncActiveState();
        }
    }

    @Inject(method = "stop", at = @At("RETURN"))
    private void gluon$onStop(CallbackInfo ci) {
        if (this.gluon$registeredActive) {
            this.gluon$forceUnregister();
        }
    }

    @Inject(method = "recomputePath", at = @At("RETURN"))
    private void gluon$onRecomputePath(CallbackInfo ci) {
        if (this.level instanceof ServerLevel) {
            this.gluon$syncActiveState();
        }
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void gluon$onTickEnd(CallbackInfo ci) {
        if (this.level instanceof ServerLevel) {
            this.gluon$syncActiveState();
        }
    }
}
