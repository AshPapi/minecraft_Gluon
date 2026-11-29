package net.ashpapi.gluon.mixin.client;

import net.ashpapi.gluon.access.GluonEbeDynamicTracker;
import net.ashpapi.gluon.access.GluonRenderBoxCache;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = BlockEntity.class, priority = 1500)
public abstract class BlockEntityClientStateMixin implements GluonRenderBoxCache, GluonEbeDynamicTracker {

    @Unique
    private @Nullable AABB gluon$cachedChestBox;

    @Unique
    private long gluon$cachedBoxPos = Long.MIN_VALUE;

    @Unique
    private volatile boolean gluon$ebeDynamic;

    @Unique
    private volatile boolean gluon$ebeBaked;

    @Unique
    private int gluon$ebeRebuildTick = Integer.MIN_VALUE / 2;

    @Override
    public AABB gluon$getOrComputeChestBox(BlockPos pos) {
        long posLong = pos.asLong();
        if (posLong != this.gluon$cachedBoxPos) {
            this.gluon$cachedBoxPos = posLong;
            this.gluon$cachedChestBox = null;
        } else if (this.gluon$cachedChestBox != null) {
            return this.gluon$cachedChestBox;
        }
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        AABB box = new AABB(x - 1, y, z - 1, x + 2, y + 2, z + 2);
        this.gluon$cachedChestBox = box;
        return box;
    }

    @Override
    public boolean gluon$wasEbeDynamic() {
        return this.gluon$ebeDynamic;
    }

    @Override
    public void gluon$setEbeDynamic(boolean dynamic) {
        this.gluon$ebeDynamic = dynamic;
    }

    @Override
    public int gluon$getEbeRebuildTick() {
        return this.gluon$ebeRebuildTick;
    }

    @Override
    public void gluon$setEbeRebuildTick(int tick) {
        this.gluon$ebeRebuildTick = tick;
    }

    @Override
    public boolean gluon$isEbeBaked() {
        return this.gluon$ebeBaked;
    }

    @Override
    public void gluon$setEbeBaked(boolean baked) {
        this.gluon$ebeBaked = baked;
    }
}
