package net.ashpapi.gluon.mixin.map;

import java.util.List;
import java.util.Map;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = MapItemSavedData.class, priority = 1500)
public interface MapItemSavedDataAccessor {
    @Accessor("carriedByPlayers")
    Map<Player, MapItemSavedData.HoldingPlayer> getCarriedByPlayers();

    @Accessor("carriedBy")
    List<MapItemSavedData.HoldingPlayer> getCarriedBy();

    @Invoker("removeDecoration")
    void gluon$removeDecoration(String key);
}
