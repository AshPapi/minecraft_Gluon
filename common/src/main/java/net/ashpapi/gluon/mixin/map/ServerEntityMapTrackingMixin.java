package net.ashpapi.gluon.mixin.map;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.ashpapi.gluon.access.GluonFramedMapPlayer;
import net.ashpapi.gluon.access.GluonMapHoldingState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ServerEntity.class, priority = 1500)
public abstract class ServerEntityMapTrackingMixin {

    @Shadow
    @Final
    private Entity entity;

    @Shadow
    @Final
    private ServerLevel level;

    @Unique
    private final Set<ServerPlayer> gluon$trackingPlayers = new ReferenceOpenHashSet<>();

    @Unique
    private final ObjectArrayList<ServerPlayer> gluon$trackingPlayerList = new ObjectArrayList<>();

    @Unique
    private final List<ServerPlayer> gluon$trackingPlayersView = Collections.unmodifiableList(this.gluon$trackingPlayerList);

    @Unique
    private final Reference2ObjectOpenHashMap<ServerPlayer, MapId> gluon$countedFrameMaps =
            new Reference2ObjectOpenHashMap<>();

    @Unique
    private @Nullable MapId gluon$lastSyncedFrameMapId;

    @Unique
    private boolean gluon$pairingDirty;

    @Unique
    private static boolean gluon$playerHasMapById(ServerPlayer player, MapId mapId) {
        Inventory inv = player.getInventory();
        for (int i = 0, n = inv.getContainerSize(); i < n; i++) {
            ItemStack s = inv.getItem(i);
            if (!s.isEmpty() && mapId.equals(s.get(DataComponents.MAP_ID))) {
                return true;
            }
        }
        if (player.containerMenu != null) {
            ItemStack carried = player.containerMenu.getCarried();
            if (!carried.isEmpty() && mapId.equals(carried.get(DataComponents.MAP_ID))) {
                return true;
            }
        }
        return false;
    }

    @Unique
    private void gluon$evictPlayerIfUntracked(ServerPlayer player, MapId mapId) {
        GluonFramedMapPlayer framedPlayer = (player instanceof GluonFramedMapPlayer fp) ? fp : null;
        if (framedPlayer != null && framedPlayer.gluon$isTrackingFramedMap(mapId)) {
            return;
        }
        if (gluon$playerHasMapById(player, mapId)) {
            return;
        }
        MapItemSavedData data = this.level.getMapData(mapId);
        if (data == null) {
            return;
        }
        MapItemSavedDataAccessor accessor = (MapItemSavedDataAccessor) data;
        accessor.gluon$removeDecoration(player.getPlainTextName());
        if (player.isRemoved() || player.hasDisconnected()) {
            MapItemSavedData.HoldingPlayer hp = accessor.getCarriedByPlayers().remove(player);
            if (hp != null) {
                accessor.getCarriedBy().remove(hp);
            }
            if (framedPlayer != null) {
                framedPlayer.gluon$unregisterHoldingMap(data);
            }
            return;
        }
        MapItemSavedData.HoldingPlayer hp = accessor.getCarriedByPlayers().get(player);
        if (hp instanceof GluonMapHoldingState hs) {
            if (hs.gluon$getUnobservedSinceTick() == Integer.MIN_VALUE) {
                hs.gluon$setUnobservedSinceTick(this.level.getServer().getTickCount());
            }
        } else if (hp != null) {
            accessor.getCarriedByPlayers().remove(player);
            accessor.getCarriedBy().remove(hp);
            if (framedPlayer != null) {
                framedPlayer.gluon$unregisterHoldingMap(data);
            }
        }
    }

    @Inject(method = "addPairing", at = @At("HEAD"))
    private void gluon$onAddPairing(ServerPlayer player, CallbackInfo ci) {
        boolean added = this.gluon$trackingPlayers.add(player);
        if (added) {
            this.gluon$trackingPlayerList.add(player);
        }
        if (this.entity instanceof ItemFrame frame) {
            this.gluon$pairingDirty = true;
            if (!this.gluon$countedFrameMaps.containsKey(player)) {
                MapId mapId = frame.getItem().get(DataComponents.MAP_ID);
                if (added && this.gluon$trackingPlayerList.size() == 1) {
                    this.gluon$lastSyncedFrameMapId = mapId;
                }
                if (mapId != null) {
                    this.gluon$countedFrameMaps.put(player, mapId);
                    if (player instanceof GluonFramedMapPlayer fp) {
                        fp.gluon$incrementFrameMapCount(mapId);
                    }
                    MapItemSavedData data = this.level.getMapData(mapId);
                    if (data != null) {
                        MapItemSavedData.HoldingPlayer hp = ((MapItemSavedDataAccessor) data).getCarriedByPlayers().get(player);
                        if (hp instanceof GluonMapHoldingState hs) {
                            hs.gluon$clearUnobserved();
                        }
                    }
                }
            }
        }
    }

    @Inject(method = "removePairing", at = @At("HEAD"))
    private void gluon$onRemovePairing(ServerPlayer player, CallbackInfo ci) {
        if (this.gluon$trackingPlayers.remove(player)) {
            int idx = this.gluon$trackingPlayerList.indexOf(player);
            if (idx >= 0) {
                int last = this.gluon$trackingPlayerList.size() - 1;
                if (idx != last) {
                    this.gluon$trackingPlayerList.set(idx, this.gluon$trackingPlayerList.get(last));
                }
                this.gluon$trackingPlayerList.remove(last);
            }
        }

        if (this.entity instanceof ItemFrame frame) {
            MapId countedId = this.gluon$countedFrameMaps.remove(player);
            if (countedId != null) {
                if (player instanceof GluonFramedMapPlayer fp) {
                    fp.gluon$decrementFrameMapCount(countedId);
                }
                this.gluon$evictPlayerIfUntracked(player, countedId);
            }

            ItemStack itemStack = frame.getItem();
            MapId currentId = itemStack.get(DataComponents.MAP_ID);
            if (currentId != null && !currentId.equals(countedId)) {
                this.gluon$evictPlayerIfUntracked(player, currentId);
            }

            if (this.gluon$trackingPlayerList.isEmpty()) {
                this.gluon$lastSyncedFrameMapId = null;
                this.gluon$pairingDirty = false;
            }
        }
    }

    @Inject(method = "sendChanges", at = @At("HEAD"))
    private void gluon$syncFrameMapIdOnChanges(CallbackInfo ci) {
        if (!(this.entity instanceof ItemFrame frame) || this.gluon$trackingPlayerList.isEmpty()) {
            return;
        }
        MapId currentId = frame.getItem().get(DataComponents.MAP_ID);
        if (!this.gluon$pairingDirty && Objects.equals(currentId, this.gluon$lastSyncedFrameMapId)) {
            return;
        }
        this.gluon$pairingDirty = false;
        this.gluon$lastSyncedFrameMapId = currentId;

        for (int i = 0, n = this.gluon$trackingPlayerList.size(); i < n; i++) {
            ServerPlayer player = this.gluon$trackingPlayerList.get(i);
            MapId oldId = this.gluon$countedFrameMaps.get(player);
            if (Objects.equals(oldId, currentId)) {
                continue;
            }
            if (currentId == null) {
                this.gluon$countedFrameMaps.remove(player);
            } else {
                this.gluon$countedFrameMaps.put(player, currentId);
            }
            if (oldId != null) {
                if (player instanceof GluonFramedMapPlayer fp) {
                    fp.gluon$decrementFrameMapCount(oldId);
                }
                this.gluon$evictPlayerIfUntracked(player, oldId);
            }
            if (currentId != null) {
                if (player instanceof GluonFramedMapPlayer fp) {
                    fp.gluon$incrementFrameMapCount(currentId);
                }
                MapItemSavedData data = this.level.getMapData(currentId);
                if (data != null) {
                    MapItemSavedData.HoldingPlayer hp = ((MapItemSavedDataAccessor) data).getCarriedByPlayers().get(player);
                    if (hp instanceof GluonMapHoldingState hs) {
                        hs.gluon$clearUnobserved();
                    }
                }
            }
        }
    }

    @WrapOperation(
            method = "sendChanges",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;players()Ljava/util/List;")
    )
    private List<ServerPlayer> gluon$wrapTrackingPlayers(ServerLevel serverLevel, Operation<List<ServerPlayer>> original) {
        if (this.entity instanceof ItemFrame) {
            return this.gluon$trackingPlayerList.isEmpty()
                    ? Collections.emptyList()
                    : this.gluon$trackingPlayersView;
        }
        return original.call(serverLevel);
    }
}
