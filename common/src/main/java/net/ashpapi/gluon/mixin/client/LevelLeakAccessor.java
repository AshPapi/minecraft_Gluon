package net.ashpapi.gluon.mixin.client;

import java.util.List;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = Level.class, priority = 1500)
public interface LevelLeakAccessor {

    @Accessor("blockEntityTickers")
    List<TickingBlockEntity> gluon$getBlockEntityTickers();

    @Accessor("pendingBlockEntityTickers")
    List<TickingBlockEntity> gluon$getPendingBlockEntityTickers();
}
