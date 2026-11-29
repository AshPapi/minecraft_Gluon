package net.ashpapi.gluon.mixin.client;

import net.ashpapi.gluon.client.GluonClientLevelLeakCleaner;
import net.minecraft.client.multiplayer.ClientChunkCache;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = ClientChunkCache.class, priority = 1500)
public abstract class ClientChunkCacheLeakMixin implements GluonClientLevelLeakCleaner {

    @Unique
    private volatile @Nullable GluonClientLevelLeakCleaner gluon$activeStorage;

    @Override
    public void gluon$setActiveStorage(@Nullable GluonClientLevelLeakCleaner storage) {
        this.gluon$activeStorage = storage;
    }

    @Override
    public void gluon$clearRetainedLevelReferences() {
        GluonClientLevelLeakCleaner storage = this.gluon$activeStorage;
        this.gluon$activeStorage = null;
        if (storage != null) {
            storage.gluon$clearRetainedLevelReferences();
        }
    }
}
