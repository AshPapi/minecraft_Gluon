package net.ashpapi.gluon.neoforge.mixin.chunk;

import net.minecraft.world.level.TicketStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = TicketStorage.class, priority = 1500)
public interface NeoForgeTicketStorageAccessor {

    @Invoker("updateForcedNaturalSpawning")
    void gluon$updateForcedNaturalSpawning();
}
