package net.ashpapi.gluon.access;

import net.ashpapi.gluon.crafting.GluonRecipeIndex;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeType;

public interface FastRecipeMap {
    <I extends RecipeInput, T extends Recipe<I>> RecipeHolder<T>[] gluon$getRecipesArray(RecipeType<T> type);

    <I extends RecipeInput, T extends Recipe<I>> GluonRecipeIndex<I, T> gluon$getOrCreateIndex(RecipeType<T> type);

    default void gluon$invalidateOrderCache() {}
}
