package net.ashpapi.gluon.mixin.chunk;

import net.ashpapi.gluon.access.GluonChunkMapTrackingState;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Set;

@Mixin(targets = "net.minecraft.server.level.ChunkMap$TrackedEntity", priority = 1500)
public abstract class ChunkMapTrackedEntityMixin {

    @Shadow @Final ChunkMap this$0;
    @Shadow @Final Entity entity;
    @Shadow @Final Set<?> seenBy;
    @Shadow public abstract int getEffectiveRange();
    @Shadow public abstract void updatePlayer(ServerPlayer player);

    @Unique
    private double gluon$lastEx = Double.NaN;

    @Unique
    private double gluon$lastEy = Double.NaN;

    @Unique
    private double gluon$lastEz = Double.NaN;

    @Unique
    private int gluon$lastRange = -1;

    @Unique
    private int gluon$lastTopologyEpoch = -1;

    @Unique
    private double gluon$safeUntilCumulativeMove = -1.0;

    @Unique
    private boolean gluon$canSkip;

    @Inject(method = "removePlayer(Lnet/minecraft/server/level/ServerPlayer;)V", at = @At("HEAD"))
    private void gluon$invalidateOnRemovePlayer(ServerPlayer player, CallbackInfo ci) {
        this.gluon$canSkip = false;
    }

    @Inject(method = "broadcastRemoved()V", at = @At("HEAD"))
    private void gluon$invalidateOnBroadcastRemoved(CallbackInfo ci) {
        this.gluon$canSkip = false;
    }

    @Inject(method = "updatePlayers(Ljava/util/List;)V", at = @At("HEAD"), cancellable = true)
    private void gluon$fastUpdatePlayers(List<ServerPlayer> players, CallbackInfo ci) {
        int size = players.size();
        if (size == 0) {
            ci.cancel();
            return;
        }
        GluonChunkMapTrackingState mapState = (this.this$0 instanceof GluonChunkMapTrackingState s) ? s : null;
        boolean skipEligible = mapState != null && !(this.entity instanceof ServerPlayer);
        double ex = this.entity.getX();
        double ey = this.entity.getY();
        double ez = this.entity.getZ();
        int range = this.getEffectiveRange();

        if (skipEligible && this.gluon$canSkip && this.seenBy.isEmpty()) {
            int topo = mapState.gluon$getTopologyEpoch();
            double cumMove = mapState.gluon$getCumulativeMaxMove();
            if (topo == this.gluon$lastTopologyEpoch
                    && range == this.gluon$lastRange
                    && ex == this.gluon$lastEx
                    && ey == this.gluon$lastEy
                    && ez == this.gluon$lastEz
                    && cumMove < this.gluon$safeUntilCumulativeMove) {
                ci.cancel();
                return;
            }
        }

        for (int i = 0; i < size; i++) {
            this.updatePlayer(players.get(i));
        }

        if (skipEligible && this.seenBy.isEmpty()) {
            List<ServerPlayer> allPlayers = mapState.gluon$getAllLevelPlayers();
            int allCount = allPlayers.size();
            double minOutsideDistSq = Double.MAX_VALUE;
            for (int i = 0; i < allCount; i++) {
                ServerPlayer p = allPlayers.get(i);
                if (p != this.entity) {
                    double dx = p.getX() - ex;
                    double dz = p.getZ() - ez;
                    double dSq = dx * dx + dz * dz;
                    if (dSq < minOutsideDistSq) {
                        minOutsideDistSq = dSq;
                    }
                }
            }
            this.gluon$lastEx = ex;
            this.gluon$lastEy = ey;
            this.gluon$lastEz = ez;
            this.gluon$lastRange = range;
            this.gluon$lastTopologyEpoch = mapState.gluon$getTopologyEpoch();
            double cumMove = mapState.gluon$getCumulativeMaxMove();
            if (minOutsideDistSq < Double.MAX_VALUE) {
                double margin = Math.sqrt(minOutsideDistSq) - (double) range;
                if (margin > 2.0) {
                    this.gluon$safeUntilCumulativeMove = cumMove + (margin - 1.0);
                    this.gluon$canSkip = true;
                } else {
                    this.gluon$safeUntilCumulativeMove = -1.0;
                    this.gluon$canSkip = false;
                }
            } else {
                this.gluon$safeUntilCumulativeMove = -1.0;
                this.gluon$canSkip = false;
            }
        } else {
            this.gluon$canSkip = false;
        }
        ci.cancel();
    }

    @Inject(method = "updatePlayer(Lnet/minecraft/server/level/ServerPlayer;)V", at = @At("RETURN"))
    private void gluon$invalidateSkipIfSeen(ServerPlayer player, CallbackInfo ci) {
        if (!this.seenBy.isEmpty()) {
            this.gluon$canSkip = false;
        }
    }

    @Inject(method = "updatePlayer(Lnet/minecraft/server/level/ServerPlayer;)V", at = @At("HEAD"), cancellable = true)
    private void gluon$fastUpdatePlayerHead(ServerPlayer player, CallbackInfo ci) {
        if (player == this.entity) {
            ci.cancel();
            return;
        }

        if (this.seenBy.isEmpty() || !this.seenBy.contains(player.connection)) {
            double range = (double) this.getEffectiveRange();
            double dx = Math.abs(player.getX() - this.entity.getX());
            double dz = Math.abs(player.getZ() - this.entity.getZ());
            if (dx > range || dz > range) {
                ci.cancel();
            }
        }
    }

    @Inject(method = "sendToTrackingPlayers(Lnet/minecraft/network/protocol/Packet;)V", at = @At("HEAD"), cancellable = true)
    private void gluon$fastSendToTrackingPlayers(net.minecraft.network.protocol.Packet<?> packet, CallbackInfo ci) {
        if (this.seenBy.isEmpty()) {
            ci.cancel();
        }
    }
}
