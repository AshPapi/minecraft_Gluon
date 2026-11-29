package net.ashpapi.gluon.core;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class FastConduitHandler {

    private FastConduitHandler() {}

    private static final int[] FRAME_DX = {
        -2, -2, -2, -2, -2, -2, -2, -2, -2,
        -1, -1, -1, -1,
         0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0,
         1,  1,  1,  1,
         2,  2,  2,  2,  2,  2,  2,  2,  2
    };

    private static final int[] FRAME_DY = {
        -2, -1,  0,  0,  0,  0,  0,  1,  2,
        -2,  0,  0,  2,
        -2, -2, -2, -2, -2, -1, -1,  0,  0,  1,  1,  2,  2,  2,  2,  2,
        -2,  0,  0,  2,
        -2, -1,  0,  0,  0,  0,  0,  1,  2
    };

    private static final int[] FRAME_DZ = {
         0,  0, -2, -1,  0,  1,  2,  0,  0,
         0, -2,  2,  0,
        -2, -1,  0,  1,  2, -2,  2, -2,  2, -2,  2, -2, -1,  0,  1,  2,
         0, -2,  2,  0,
         0,  0, -2, -1,  0,  1,  2,  0,  0
    };

    static {
        if (FRAME_DX.length != 42 || FRAME_DY.length != 42 || FRAME_DZ.length != 42) {
            throw new IllegalStateException("Conduit frame offset arrays must all have length 42");
        }
    }

    public static boolean updateShapeFast(Level level, BlockPos worldPosition, List<BlockPos> effectBlocks) {
        effectBlocks.clear();
        int px = worldPosition.getX();
        int py = worldPosition.getY();
        int pz = worldPosition.getZ();

        int mark = BlockPosPool.mark();
        try {
            BlockPos.MutableBlockPos mut = BlockPosPool.get();

            for (int ox = -1; ox <= 1; ox++) {
                for (int oy = -1; oy <= 1; oy++) {
                    for (int oz = -1; oz <= 1; oz++) {
                        mut.set(px + ox, py + oy, pz + oz);
                        if (!level.isWaterAt(mut)) {
                            return false;
                        }
                    }
                }
            }

            for (int i = 0; i < 42; i++) {
                mut.set(px + FRAME_DX[i], py + FRAME_DY[i], pz + FRAME_DZ[i]);
                BlockState state = level.getBlockState(mut);
                if (state.is(BlockTags.CONDUIT_EFFECT_BLOCK)) {
                    effectBlocks.add(mut.immutable());
                }
            }

            return effectBlocks.size() >= 16;
        } finally {
            BlockPosPool.reset(mark);
        }
    }

    public static void applyEffectsFast(Level level, BlockPos worldPosition, List<BlockPos> effectBlocks) {
        int activeSize = effectBlocks.size();
        int effectRange = activeSize / 7 * 16;
        if (effectRange <= 0) {
            return;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        List<ServerPlayer> players = serverLevel.players();
        if (players.isEmpty()) {
            return;
        }

        for (int i = 0; i < players.size(); i++) {
            ServerPlayer player = players.get(i);
            if (player.isSpectator() || !player.isAlive()) {
                continue;
            }
            if (worldPosition.closerThan(player.blockPosition(), (double) effectRange) && player.isInWaterOrRain()) {
                player.addEffect(new MobEffectInstance(MobEffects.CONDUIT_POWER, 260, 0, true, true));
            }
        }
    }
}
