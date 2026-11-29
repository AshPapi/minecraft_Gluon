package net.ashpapi.gluon.mixin.pathfinding;

import net.ashpapi.gluon.pathfinding.GluonTrackedNavigatingMob;
import net.ashpapi.gluon.pathfinding.GluonTrackedNavigation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Mob.class, priority = 1500)
public abstract class MobNavigationTrackMixin extends LivingEntity implements GluonTrackedNavigatingMob {

    @Shadow
    protected PathNavigation navigation;

    @Unique
    private boolean gluon$trackedInServerLevel;

    protected MobNavigationTrackMixin(EntityType<? extends LivingEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public boolean gluon$isTrackedInServerLevel() {
        return this.gluon$trackedInServerLevel;
    }

    @Override
    public void gluon$setTrackedInServerLevel(boolean tracked) {
        this.gluon$trackedInServerLevel = tracked;
        if (tracked) {
            gluon$syncNavigation();
        } else {
            gluon$unregisterNavigation();
        }
    }

    @Override
    public @Nullable PathNavigation gluon$getRawNavigation() {
        return this.navigation;
    }

    @Override
    public void gluon$syncNavigation() {
        PathNavigation nav = this.navigation;
        if (nav instanceof GluonTrackedNavigation tracked) {
            tracked.gluon$syncActiveState();
        }
    }

    @Override
    public void gluon$unregisterNavigation() {
        PathNavigation nav = this.navigation;
        if (nav instanceof GluonTrackedNavigation tracked) {
            tracked.gluon$forceUnregister();
        }
    }

    @Inject(method = "startRiding(Lnet/minecraft/world/entity/Entity;ZZ)Z", at = @At("RETURN"))
    private void gluon$syncNavigationOnStartRiding(Entity vehicle, boolean force, boolean sendGameEvent, CallbackInfoReturnable<Boolean> cir) {
        if (this.level() instanceof ServerLevel) {
            this.gluon$syncNavigation();
        }
    }
}
