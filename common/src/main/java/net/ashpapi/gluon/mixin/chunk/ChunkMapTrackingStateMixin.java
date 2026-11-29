package net.ashpapi.gluon.mixin.chunk;

import java.util.IdentityHashMap;
import java.util.List;
import net.ashpapi.gluon.access.GluonChunkMapTrackingState;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ChunkMap.class, priority = 1500)
public abstract class ChunkMapTrackingStateMixin implements GluonChunkMapTrackingState {

    @Shadow
    @Final
    ServerLevel level;

    @Shadow
    private int getPlayerViewDistance(ServerPlayer player) {
        throw new AssertionError();
    }

    @Unique
    private int gluon$topologyEpoch = 1;

    @Unique
    private double gluon$cumulativeMaxMove = 0.0;

    @Unique
    private final IdentityHashMap<ServerPlayer, double[]> gluon$playerPosSnapshot = new IdentityHashMap<>();

    @Unique
    private int gluon$lastPlayerCount = -1;

    @Unique
    private void gluon$recordPlayerMove(ServerPlayer p) {
        double px = p.getX();
        double pz = p.getZ();
        int vd = this.getPlayerViewDistance(p);
        double[] snap = this.gluon$playerPosSnapshot.get(p);
        if (snap == null) {
            this.gluon$playerPosSnapshot.put(p, new double[]{px, pz, vd});
            this.gluon$topologyEpoch++;
            return;
        }
        if ((int) snap[2] != vd) {
            this.gluon$topologyEpoch++;
        }
        double dx = px - snap[0];
        double dz = pz - snap[1];
        double dSq = dx * dx + dz * dz;
        snap[0] = px;
        snap[1] = pz;
        snap[2] = vd;
        if (dSq > 0.0) {
            double step = Math.sqrt(dSq);
            this.gluon$cumulativeMaxMove += step;
            if (step > 64.0) {
                this.gluon$topologyEpoch++;
            }
        }
    }

    @Inject(method = "updatePlayerStatus", at = @At("HEAD"))
    private void gluon$onUpdatePlayerStatus(ServerPlayer player, boolean track, CallbackInfo ci) {
        this.gluon$topologyEpoch++;
        if (!track) {
            this.gluon$playerPosSnapshot.remove(player);
        }
    }

    @Inject(method = "move(Lnet/minecraft/server/level/ServerPlayer;)V", at = @At("HEAD"))
    private void gluon$onPlayerMove(ServerPlayer player, CallbackInfo ci) {
        gluon$recordPlayerMove(player);
    }

    @Inject(method = "tick()V", at = @At("HEAD"))
    private void gluon$updateTrackingEpochs(CallbackInfo ci) {
        List<ServerPlayer> players = this.level.players();
        int count = players.size();
        boolean topologyChanged = (count != this.gluon$lastPlayerCount);
        this.gluon$lastPlayerCount = count;
        if (count == 0) {
            if (!this.gluon$playerPosSnapshot.isEmpty()) {
                this.gluon$playerPosSnapshot.clear();
                this.gluon$topologyEpoch++;
            }
            return;
        }
        double maxStepSq = 0.0;
        for (int i = 0; i < count; i++) {
            ServerPlayer p = players.get(i);
            double px = p.getX();
            double pz = p.getZ();
            int vd = this.getPlayerViewDistance(p);
            double[] snap = this.gluon$playerPosSnapshot.get(p);
            if (snap == null) {
                snap = new double[]{px, pz, vd};
                this.gluon$playerPosSnapshot.put(p, snap);
                topologyChanged = true;
            } else {
                if ((int) snap[2] != vd) {
                    topologyChanged = true;
                }
                double dx = px - snap[0];
                double dz = pz - snap[1];
                double dSq = dx * dx + dz * dz;
                if (dSq > maxStepSq) {
                    maxStepSq = dSq;
                }
                snap[0] = px;
                snap[1] = pz;
                snap[2] = vd;
            }
        }
        if (this.gluon$playerPosSnapshot.size() > count) {
            this.gluon$playerPosSnapshot.keySet().removeIf(p -> p.isRemoved() || p.level() != this.level);
            topologyChanged = true;
        }
        if (topologyChanged) {
            this.gluon$topologyEpoch++;
        }
        if (maxStepSq > 0.0) {
            double step = Math.sqrt(maxStepSq);
            this.gluon$cumulativeMaxMove += step;
            if (step > 64.0) {
                this.gluon$topologyEpoch++;
            }
        }
    }

    @Override
    public int gluon$getTopologyEpoch() {
        return this.gluon$topologyEpoch;
    }

    @Override
    public double gluon$getCumulativeMaxMove() {
        return this.gluon$cumulativeMaxMove;
    }

    @Override
    public List<ServerPlayer> gluon$getAllLevelPlayers() {
        return this.level.players();
    }
}
