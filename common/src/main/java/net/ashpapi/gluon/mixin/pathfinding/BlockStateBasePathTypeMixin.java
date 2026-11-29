package net.ashpapi.gluon.mixin.pathfinding;

import net.ashpapi.gluon.core.GluonTagEpoch;
import net.ashpapi.gluon.pathfinding.GluonBlockStatePathType;
import net.ashpapi.gluon.pathfinding.GluonPathTypeHelper;
import net.ashpapi.gluon.platform.GluonRuntimeHooks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathType;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BlockBehaviour.BlockStateBase.class, priority = 1500)
public abstract class BlockStateBasePathTypeMixin implements GluonBlockStatePathType {

    @Unique
    private static final byte GLUON$CACHEABLE_UNKNOWN = 0;

    @Unique
    private static final byte GLUON$CACHEABLE_YES = 1;

    @Unique
    private static final byte GLUON$CACHEABLE_NO = -1;

    @Shadow
    private boolean isAir;

    @Shadow
    public abstract Block getBlock();

    @Shadow
    public abstract FluidState getFluidState();

    @Unique
    private volatile long gluon$packedPathCache = 0L;

    @Unique
    private volatile byte gluon$cacheableState = GLUON$CACHEABLE_UNKNOWN;

    @Inject(method = "initCache", at = @At("RETURN"))
    private void gluon$resetPathTypeOnInitCache(CallbackInfo ci) {
        FluidState fluid = this.getFluidState();
        boolean vanillaFluid = fluid.isEmpty() || fluid.getType().getClass().getName().startsWith("net.minecraft.");
        boolean potentiallyCacheable = vanillaFluid && GluonPathTypeHelper.isPotentiallyCacheableBlock(this.getBlock());
        this.gluon$cacheableState = potentiallyCacheable ? GLUON$CACHEABLE_UNKNOWN : GLUON$CACHEABLE_NO;
        this.gluon$packedPathCache = 0L;
    }

    @Unique
    private boolean gluon$resolveCacheable() {
        if (!GluonRuntimeHooks.INSTANCE.hasDefaultAdjacentPathType(this.getBlock())) {
            this.gluon$cacheableState = GLUON$CACHEABLE_NO;
            return false;
        }
        if (GluonTagEpoch.isModInitComplete()) {
            this.gluon$cacheableState = GLUON$CACHEABLE_YES;
        }
        return true;
    }

    @Override
    public boolean gluon$isCacheable() {
        byte s = this.gluon$cacheableState;
        if (s != GLUON$CACHEABLE_UNKNOWN) {
            return s == GLUON$CACHEABLE_YES;
        }
        return this.gluon$resolveCacheable();
    }

    @Override
    public @Nullable PathType gluon$getCachedPathType(int epoch) {
        if (!this.gluon$isCacheable()) {
            return null;
        }
        if (this.isAir) {
            return PathType.OPEN;
        }
        long packed = this.gluon$packedPathCache;
        if ((int) (packed >>> 32) != epoch) {
            return null;
        }
        return GluonPathTypeHelper.bySlot((int) ((packed >>> 16) & 0xFFFFL));
    }

    @Override
    public void gluon$setCachedPathType(PathType type, int epoch) {
        if (this.gluon$isCacheable() && !this.isAir && type != null) {
            int selfSlot = GluonPathTypeHelper.toSlot(type) & 0xFFFF;
            long prev = this.gluon$packedPathCache;
            long neighborBits = ((int) (prev >>> 32) == epoch) ? (prev & 0xFFFFL) : 0L;
            this.gluon$packedPathCache = (((long) epoch) << 32) | (((long) selfSlot) << 16) | neighborBits;
        }
    }

    @Override
    public int gluon$getCachedNeighborSlot(int epoch) {
        if (!this.gluon$isCacheable()) {
            return GluonPathTypeHelper.NEIGHBOR_UNSET;
        }
        if (this.isAir) {
            return GluonPathTypeHelper.NEIGHBOR_NONE;
        }
        long packed = this.gluon$packedPathCache;
        if ((int) (packed >>> 32) != epoch) {
            return GluonPathTypeHelper.NEIGHBOR_UNSET;
        }
        return (int) (packed & 0xFFFFL);
    }

    @Override
    public void gluon$setCachedNeighborSlot(int slot, int epoch) {
        if (this.gluon$isCacheable() && !this.isAir) {
            long prev = this.gluon$packedPathCache;
            long selfBits = ((int) (prev >>> 32) == epoch) ? (prev & 0xFFFF0000L) : 0L;
            this.gluon$packedPathCache = (((long) epoch) << 32) | selfBits | ((long) (slot & 0xFFFF));
        }
    }
}
