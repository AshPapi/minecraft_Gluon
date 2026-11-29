package net.ashpapi.gluon.mixin.network;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.ashpapi.gluon.network.GluonAutoFlush;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.PlayerChunkSender;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = PlayerChunkSender.class, priority = 1500)
public abstract class PlayerChunkSenderFlushMixin {

    @WrapMethod(method = "sendNextChunks")
    private void gluon$consolidateChunkBatchFlushes(ServerPlayer player, Operation<Void> original) {
        if (player.connection == null || !(((ServerCommonPacketListenerAccessor) player.connection).gluon$getConnection() instanceof GluonAutoFlush autoFlush)) {
            original.call(player);
            return;
        }
        autoFlush.gluon$suspendAutoFlush();
        try {
            original.call(player);
        } finally {
            autoFlush.gluon$resumeAutoFlush();
        }
    }
}
