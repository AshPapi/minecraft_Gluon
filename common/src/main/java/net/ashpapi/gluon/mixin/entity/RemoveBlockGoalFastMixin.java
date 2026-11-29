package net.ashpapi.gluon.mixin.entity;

import java.util.function.Predicate;
import net.ashpapi.gluon.ai.FastBlockSearchHelper;
import net.ashpapi.gluon.ai.GluonPaletteGoalTarget;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.RemoveBlockGoal;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = RemoveBlockGoal.class, priority = 1500)
public abstract class RemoveBlockGoalFastMixin implements GluonPaletteGoalTarget {

    @Shadow
    @Final
    private Block blockToRemove;

    @Shadow
    @Final
    private Mob removerMob;

    @Unique
    private @Nullable Predicate<BlockState> gluon$cachedPredicate;

    @Unique
    private byte gluon$vanillaCheckState;

    @Override
    public @Nullable Predicate<BlockState> gluon$getPalettePredicate() {
        byte st = this.gluon$vanillaCheckState;
        if (st == 0) {
            boolean vanilla = FastBlockSearchHelper.isVanillaRemoveBlockGoal(((Object) this).getClass());
            st = vanilla ? (byte) 1 : (byte) 2;
            this.gluon$vanillaCheckState = st;
        }
        if (st != 1) {
            return null;
        }
        Predicate<BlockState> pred = this.gluon$cachedPredicate;
        if (pred == null) {
            Block target = this.blockToRemove;
            pred = state -> state.is(target);
            this.gluon$cachedPredicate = pred;
        }
        return pred;
    }

    @Override
    public boolean gluon$isValidCachedTarget(
            ChunkAccess cachedChunk,
            LevelReader level,
            BlockPos.MutableBlockPos scratchPos,
            int x,
            int y,
            int z
    ) {
        if (!FastBlockSearchHelper.getSectionState(cachedChunk, x, y, z).is(this.blockToRemove)) {
            return false;
        }
        if (!FastBlockSearchHelper.getSectionState(cachedChunk, x, y + 1, z).isAir()) {
            return false;
        }
        return FastBlockSearchHelper.getSectionState(cachedChunk, x, y + 2, z).isAir();
    }
}
