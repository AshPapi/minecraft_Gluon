package net.ashpapi.gluon.mixin.render;

import net.ashpapi.gluon.client.EntityTypeRendererCache;
import net.ashpapi.gluon.config.GluonConfig;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = EntityType.class, priority = 1500)
public abstract class EntityTypeMixin implements EntityTypeRendererCache {

    @Unique
    private volatile @Nullable Object gluon$rendererSlot;

    @Unique
    private volatile byte gluon$cullWhitelistState;

    @Unique
    private volatile byte gluon$tickCullState;

    @Unique
    private volatile @Nullable Class<?> gluon$tickCullSampleClass;

    @Override
    public @Nullable Object gluon$getRendererSlot() {
        return this.gluon$rendererSlot;
    }

    @Override
    public @Nullable EntityRenderer<?, ?> gluon$getRenderer() {
        Object slot = this.gluon$rendererSlot;
        return (slot == null || slot == GLUON$NO_RENDERER) ? null : (EntityRenderer<?, ?>) slot;
    }

    @Override
    public void gluon$setRenderer(@Nullable EntityRenderer<?, ?> renderer) {
        this.gluon$rendererSlot = renderer != null ? renderer : GLUON$NO_RENDERER;
        this.gluon$cullWhitelistState = 0;
        this.gluon$tickCullState = 0;
        this.gluon$tickCullSampleClass = null;
    }

    @Override
    public boolean gluon$isCullWhitelisted() {
        byte st = this.gluon$cullWhitelistState;
        if (st != 0) {
            return st == 2;
        }
        Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey((EntityType<?>) (Object) this);
        boolean wl = id != null && GluonConfig.entityCullWhitelistSet().contains(id.toString());
        this.gluon$cullWhitelistState = (byte) (wl ? 2 : 1);
        return wl;
    }

    @Override
    public boolean gluon$isTickCullAllowed(Entity sample) {
        Class<?> sampleCls = sample.getClass();
        byte st = this.gluon$tickCullState;
        if (st == 1) {
            return false;
        }
        if (st == 2 && this.gluon$tickCullSampleClass == sampleCls) {
            return true;
        }
        if (this.gluon$isCullWhitelisted()) {
            this.gluon$tickCullState = 1;
            return false;
        }
        Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey((EntityType<?>) (Object) this);
        if (id == null || GluonConfig.tickCullWhitelistSet().contains(id.toString())) {
            this.gluon$tickCullState = 1;
            return false;
        }
        String clsName = sampleCls.getName();
        boolean allowed = clsName.startsWith("net.minecraft.world.entity.")
                && !clsName.startsWith("net.minecraft.world.entity.projectile.")
                && !(sample instanceof Avatar)
                && !(sample instanceof VehicleEntity)
                && !(sample instanceof Display)
                && !(sample instanceof Projectile)
                && !(sample instanceof EyeOfEnder)
                && !(sample instanceof EvokerFangs)
                && !(sample instanceof LightningBolt)
                && !(sample instanceof AreaEffectCloud)
                && !(sample instanceof FallingBlockEntity)
                && !(sample instanceof PrimedTnt)
                && !(sample instanceof EndCrystal)
                && !(sample instanceof EnderDragon)
                && !(sample instanceof WitherBoss)
                && !(sample instanceof Warden)
                && !(sample instanceof Shulker)
                && !(sample instanceof Guardian);
        if (this.gluon$tickCullSampleClass == null) {
            this.gluon$tickCullSampleClass = sampleCls;
            this.gluon$tickCullState = (byte) (allowed ? 2 : 1);
        }
        return allowed;
    }
}
