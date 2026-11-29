package net.ashpapi.gluon.mixin.network;

import net.minecraft.network.Connection;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = ServerCommonPacketListenerImpl.class, priority = 1500)
public interface ServerCommonPacketListenerAccessor {
    @Accessor("connection")
    Connection gluon$getConnection();
}
