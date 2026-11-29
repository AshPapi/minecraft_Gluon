package net.ashpapi.gluon.mixin.network;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Queue;
import net.minecraft.network.PacketProcessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = PacketProcessor.class, priority = 1500)
public abstract class PacketProcessorMixin {

    @Unique
    private Object gluon$polled;

    @WrapOperation(
            method = "processQueuedPackets",
            at = @At(value = "INVOKE", target = "Ljava/util/Queue;isEmpty()Z")
    )
    private boolean gluon$pollOnceOnEmptyCheck(Queue<?> queue, Operation<Boolean> original) {
        Object next = queue.poll();
        this.gluon$polled = next;
        return next == null;
    }

    @WrapOperation(
            method = "processQueuedPackets",
            at = @At(value = "INVOKE", target = "Ljava/util/Queue;poll()Ljava/lang/Object;")
    )
    private Object gluon$consumePolledPacket(Queue<?> queue, Operation<Object> original) {
        Object next = this.gluon$polled;
        if (next != null) {
            this.gluon$polled = null;
            return next;
        }
        return original.call(queue);
    }
}
