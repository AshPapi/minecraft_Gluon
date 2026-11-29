package net.ashpapi.gluon.mixin.client;

import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = ClientLevel.class, priority = 1500)
public interface ClientLevelSkyFlashAccessor {

    @Accessor("skyFlashTime")
    int gluon$getSkyFlashTime();
}
