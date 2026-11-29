package net.ashpapi.gluon.mixin.network;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelOutboundHandler;
import java.util.concurrent.atomic.AtomicInteger;
import net.ashpapi.gluon.network.GluonAutoFlush;
import net.minecraft.network.Connection;
import net.minecraft.network.Varint21LengthFieldPrepender;
import net.minecraft.network.protocol.Packet;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Connection.class, priority = 1500)
public abstract class ConnectionFlushConsolidationMixin implements GluonAutoFlush {

    @Unique
    private static final Varint21LengthFieldPrepender GLUON$SHARED_PREPENDER = new Varint21LengthFieldPrepender();

    @Shadow
    public abstract boolean isMemoryConnection();

    @Shadow
    public abstract boolean isConnected();

    @Shadow
    public abstract void flushChannel();

    @Unique
    private final AtomicInteger gluon$suspendDepth = new AtomicInteger(0);

    @Unique
    private volatile boolean gluon$hasDeferredFlush;

    @Override
    public void gluon$suspendAutoFlush() {
        this.gluon$suspendDepth.getAndIncrement();
    }

    @Override
    public void gluon$resumeAutoFlush() {
        int rem = this.gluon$suspendDepth.decrementAndGet();
        if (rem <= 0) {
            if (rem < 0) {
                this.gluon$suspendDepth.set(0);
            }
            if (this.gluon$hasDeferredFlush) {
                this.gluon$hasDeferredFlush = false;
                if (this.isConnected()) {
                    this.flushChannel();
                }
            }
        }
    }

    @WrapMethod(method = "createFrameEncoder")
    private static ChannelOutboundHandler gluon$sharePrepender(
            boolean local,
            Operation<ChannelOutboundHandler> original
    ) {
        if (!local) {
            return GLUON$SHARED_PREPENDER;
        }
        return original.call(true);
    }

    @WrapMethod(method = "send(Lnet/minecraft/network/protocol/Packet;Lio/netty/channel/ChannelFutureListener;Z)V")
    private void gluon$consolidatePhaseFlush(
            Packet<?> packet,
            @Nullable ChannelFutureListener listener,
            boolean flush,
            Operation<Void> original
    ) {
        if (this.gluon$suspendDepth.getAcquire() == 0) {
            original.call(packet, listener, flush);
            return;
        }
        if (flush && listener == null && !this.isMemoryConnection() && this.isConnected()) {
            this.gluon$hasDeferredFlush = true;
            original.call(packet, null, false);
            return;
        }
        if (flush) {
            this.gluon$hasDeferredFlush = false;
        }
        original.call(packet, listener, flush);
    }

    @Inject(method = "flushChannel", at = @At("HEAD"))
    private void gluon$clearDeferredOnExplicitFlush(CallbackInfo ci) {
        this.gluon$hasDeferredFlush = false;
    }
}
