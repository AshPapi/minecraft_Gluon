package net.ashpapi.gluon.mixin.client;

import java.util.List;
import net.ashpapi.gluon.client.GluonClientLevelLeakCleaner;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value = ClientLevel.class, priority = 1500)
public abstract class ClientLevelLeakMixin implements GluonClientLevelLeakCleaner {

    @Shadow
    @Final
    private ClientChunkCache chunkSource;

    @Override
    public void gluon$clearRetainedLevelReferences() {
        if (this instanceof LevelLeakAccessor levelAccessor) {
            List<TickingBlockEntity> tickers = levelAccessor.gluon$getBlockEntityTickers();
            if (tickers != null) {
                tickers.clear();
            }
            List<TickingBlockEntity> pending = levelAccessor.gluon$getPendingBlockEntityTickers();
            if (pending != null) {
                pending.clear();
            }
        }
        if (this.chunkSource instanceof GluonClientLevelLeakCleaner cleaner) {
            cleaner.gluon$clearRetainedLevelReferences();
        }
    }
}
