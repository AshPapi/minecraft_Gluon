package net.ashpapi.gluon.access;

import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jspecify.annotations.Nullable;

public interface GluonCraftingMenuCache {
    @Nullable RecipeHolder<CraftingRecipe> gluon$getLastRecipe();
    void gluon$setLastRecipe(@Nullable RecipeHolder<CraftingRecipe> recipe);
    int gluon$getLastRecipeEpoch();
    void gluon$setLastRecipeEpoch(int epoch);
}
