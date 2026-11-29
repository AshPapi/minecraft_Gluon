package net.ashpapi.gluon.mixin.crafting;

import net.ashpapi.gluon.access.GluonBatchCraftingContainer;
import net.ashpapi.gluon.access.GluonContainerMenuAccess;
import net.ashpapi.gluon.access.GluonCraftingMenuCache;
import net.minecraft.world.inventory.AbstractCraftingMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = AbstractCraftingMenu.class, priority = 1500)
public abstract class AbstractCraftingMenuMixin implements GluonCraftingMenuCache, GluonContainerMenuAccess {

    @Shadow
    @Final
    protected CraftingContainer craftSlots;

    @Unique
    private @Nullable RecipeHolder<CraftingRecipe> gluon$lastRecipe;

    @Unique
    private int gluon$lastRecipeEpoch = -1;

    @Override
    public @Nullable RecipeHolder<CraftingRecipe> gluon$getLastRecipe() {
        return this.gluon$lastRecipe;
    }

    @Override
    public void gluon$setLastRecipe(@Nullable RecipeHolder<CraftingRecipe> recipe) {
        this.gluon$lastRecipe = recipe;
    }

    @Override
    public int gluon$getLastRecipeEpoch() {
        return this.gluon$lastRecipeEpoch;
    }

    @Override
    public void gluon$setLastRecipeEpoch(int epoch) {
        this.gluon$lastRecipeEpoch = epoch;
    }

    @Override
    public @Nullable GluonBatchCraftingContainer gluon$getBatchCraftSlots() {
        return (this.craftSlots instanceof GluonBatchCraftingContainer batch) ? batch : null;
    }
}
