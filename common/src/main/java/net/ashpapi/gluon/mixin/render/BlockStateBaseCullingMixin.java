package net.ashpapi.gluon.mixin.render;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.ashpapi.gluon.access.GluonCullableBlockState;
import net.ashpapi.gluon.client.culling.GluonBlockCullingCache;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = BlockBehaviour.BlockStateBase.class, priority = 1500)
public abstract class BlockStateBaseCullingMixin implements GluonCullableBlockState {

    @Shadow
    protected abstract BlockState asState();

    @Unique
    private volatile int gluon$cullFlags;

    @Unique
    private volatile long[] @Nullable [] gluon$faceMasks;

    @Override
    public int gluon$getCullFlags() {
        return this.gluon$cullFlags;
    }

    @Override
    public void gluon$setCullFlags(int flags) {
        this.gluon$cullFlags = flags;
    }

    @Override
    public void gluon$setCullData(int flags, long[] @Nullable [] faceMasks) {
        this.gluon$faceMasks = faceMasks;
        this.gluon$cullFlags = flags;
    }

    @Override
    public long @Nullable [] gluon$getFaceMask(int slot) {
        long[][] table = this.gluon$faceMasks;
        return (table != null && slot >= 0 && slot < table.length) ? table[slot] : null;
    }

    @WrapMethod(method = "skipRendering")
    private boolean gluon$cullByBakedStateMasks(
            BlockState adjacentState,
            Direction direction,
            Operation<Boolean> original
    ) {
        if (GluonBlockCullingCache.shouldSkipFaceLocal(this, this.asState(), adjacentState, direction)) {
            return true;
        }
        return original.call(adjacentState, direction);
    }
}
