package net.ashpapi.gluon.neoforge.mixin.crafting;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.ashpapi.gluon.access.FastRecipeMap;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RecipeMap.class, priority = 1500)
public abstract class NeoForgeRecipeMapMixin {

    @Inject(method = "order", at = @At("RETURN"))
    private void gluon$onOrder(Object2IntMap<ResourceKey<Recipe<?>>> map, CallbackInfo ci) {
        ((FastRecipeMap) this).gluon$invalidateOrderCache();
    }
}
