package net.ashpapi.gluon.mixin.map;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.ashpapi.gluon.access.GluonFramedMapPlayer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ServerPlayer.class, priority = 1500)
public abstract class ServerPlayerMapTrackingMixin implements GluonFramedMapPlayer {

    @Unique
    private @Nullable Object2IntOpenHashMap<MapId> gluon$frameMapCounts;

    @Unique
    private @Nullable ReferenceOpenHashSet<MapItemSavedData> gluon$activeMaps;

    @Override
    public void gluon$incrementFrameMapCount(MapId mapId) {
        Object2IntOpenHashMap<MapId> counts = this.gluon$frameMapCounts;
        if (counts == null) {
            counts = new Object2IntOpenHashMap<>(4);
            this.gluon$frameMapCounts = counts;
        }
        counts.addTo(mapId, 1);
    }

    @Override
    public int gluon$decrementFrameMapCount(MapId mapId) {
        Object2IntOpenHashMap<MapId> counts = this.gluon$frameMapCounts;
        if (counts == null) {
            return 0;
        }
        int remaining = counts.addTo(mapId, -1) - 1;
        if (remaining <= 0) {
            counts.removeInt(mapId);
            if (counts.isEmpty()) {
                this.gluon$frameMapCounts = null;
            }
            return 0;
        }
        return remaining;
    }

    @Override
    public boolean gluon$isTrackingFramedMap(MapId mapId) {
        Object2IntOpenHashMap<MapId> counts = this.gluon$frameMapCounts;
        return counts != null && counts.getInt(mapId) > 0;
    }

    @Override
    public void gluon$registerHoldingMap(MapItemSavedData mapData) {
        ReferenceOpenHashSet<MapItemSavedData> set = this.gluon$activeMaps;
        if (set == null) {
            set = new ReferenceOpenHashSet<>(4);
            this.gluon$activeMaps = set;
        }
        set.add(mapData);
    }

    @Override
    public void gluon$unregisterHoldingMap(MapItemSavedData mapData) {
        ReferenceOpenHashSet<MapItemSavedData> set = this.gluon$activeMaps;
        if (set != null && set.remove(mapData) && set.isEmpty()) {
            this.gluon$activeMaps = null;
        }
    }

    @Override
    public void gluon$cleanupAllTrackedMaps() {
        this.gluon$frameMapCounts = null;
        ReferenceOpenHashSet<MapItemSavedData> set = this.gluon$activeMaps;
        if (set == null || set.isEmpty()) {
            this.gluon$activeMaps = null;
            return;
        }
        this.gluon$activeMaps = null;
        ServerPlayer self = (ServerPlayer) (Object) this;
        String name = self.getPlainTextName();
        for (MapItemSavedData data : set) {
            MapItemSavedDataAccessor accessor = (MapItemSavedDataAccessor) data;
            MapItemSavedData.HoldingPlayer hp = accessor.getCarriedByPlayers().remove(self);
            if (hp != null) {
                accessor.getCarriedBy().remove(hp);
            }
            accessor.gluon$removeDecoration(name);
        }
    }

    @Inject(method = "disconnect", at = @At("RETURN"))
    private void gluon$onDisconnectCleanupMaps(CallbackInfo ci) {
        this.gluon$cleanupAllTrackedMaps();
    }
}
