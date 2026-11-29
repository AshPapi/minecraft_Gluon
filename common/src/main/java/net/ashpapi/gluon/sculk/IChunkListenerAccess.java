package net.ashpapi.gluon.sculk;

import net.minecraft.world.level.gameevent.GameEventListenerRegistry;
import org.jspecify.annotations.Nullable;

public interface IChunkListenerAccess {
    @Nullable
    GameEventListenerRegistry gluon$getListenerRegistryIfPresent(int sectionY);
    boolean gluon$hasAnyListenerRegistries();
}
