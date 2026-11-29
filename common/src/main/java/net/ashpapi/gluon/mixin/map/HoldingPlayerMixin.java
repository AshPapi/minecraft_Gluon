package net.ashpapi.gluon.mixin.map;

import net.ashpapi.gluon.access.GluonFramedMapPlayer;
import net.ashpapi.gluon.access.GluonMapHoldingState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = MapItemSavedData.HoldingPlayer.class, priority = 1500)
public abstract class HoldingPlayerMixin implements GluonMapHoldingState {

    @Shadow
    @Final
    public Player player;

    @Unique
    private int gluon$unobservedSinceTick = Integer.MIN_VALUE;

    @Override
    public int gluon$getUnobservedSinceTick() {
        return this.gluon$unobservedSinceTick;
    }

    @Override
    public void gluon$setUnobservedSinceTick(int serverTick) {
        this.gluon$unobservedSinceTick = serverTick;
    }

    @Override
    public void gluon$clearUnobserved() {
        this.gluon$unobservedSinceTick = Integer.MIN_VALUE;
    }

    @Unique
    private static boolean gluon$hasMapIdInInventoryOrCarried(Player player, MapId mapId) {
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

    @Inject(method = "nextUpdatePacket", at = @At("HEAD"), cancellable = true)
    private void gluon$skipUnobservedMapUpdatePacket(MapId mapId, CallbackInfoReturnable<Packet<?>> cir) {
        if (!(this.player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        if (serverPlayer.isRemoved() || serverPlayer.hasDisconnected()) {
            cir.setReturnValue(null);
            return;
        }
        if (this.gluon$unobservedSinceTick != Integer.MIN_VALUE) {
            if ((serverPlayer instanceof GluonFramedMapPlayer fp && fp.gluon$isTrackingFramedMap(mapId))
                    || gluon$hasMapIdInInventoryOrCarried(serverPlayer, mapId)) {
                this.gluon$unobservedSinceTick = Integer.MIN_VALUE;
                return;
            }
            cir.setReturnValue(null);
        }
    }
}
