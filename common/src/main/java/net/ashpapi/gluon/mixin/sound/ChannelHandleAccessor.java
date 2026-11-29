package net.ashpapi.gluon.mixin.sound;

import com.mojang.blaze3d.audio.Channel;
import net.minecraft.client.sounds.ChannelAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ChannelAccess.ChannelHandle.class)
public interface ChannelHandleAccessor {

    @Accessor("channel")
    void gluon$setChannel(Channel channel);

    @Accessor("stopped")
    void gluon$setStopped(boolean stopped);
}
