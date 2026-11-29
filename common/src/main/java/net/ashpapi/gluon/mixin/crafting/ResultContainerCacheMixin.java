package net.ashpapi.gluon.mixin.crafting;

import net.ashpapi.gluon.access.GluonCraftingMenuCache;
import net.ashpapi.gluon.core.GluonRecipeEpoch;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ResultContainer.class, priority = 1500)
public abstract class ResultContainerCacheMixin implements GluonCraftingMenuCache {

    @Unique
    private @Nullable RecipeHolder<CraftingRecipe> gluon$lastCraftingRecipe;

    @Unique
    private int gluon$lastCraftingEpoch = -1;

    @SuppressWarnings("unchecked")
    @Inject(method = "setRecipeUsed", at = @At("HEAD"))
    private void gluon$captureNonNullCraftingRecipe(@Nullable RecipeHolder<?> recipe, CallbackInfo ci) {
        if (recipe != null && recipe.value() instanceof CraftingRecipe) {
            this.gluon$lastCraftingRecipe = (RecipeHolder<CraftingRecipe>) recipe;
            this.gluon$lastCraftingEpoch = GluonRecipeEpoch.current();
        }
    }

    @Override
    public @Nullable RecipeHolder<CraftingRecipe> gluon$getLastRecipe() {
        return this.gluon$lastCraftingRecipe;
    }

    @Override
    public void gluon$setLastRecipe(@Nullable RecipeHolder<CraftingRecipe> recipe) {
        this.gluon$lastCraftingRecipe = recipe;
    }

    @Override
    public int gluon$getLastRecipeEpoch() {
        return this.gluon$lastCraftingEpoch;
    }

    @Override
    public void gluon$setLastRecipeEpoch(int epoch) {
        this.gluon$lastCraftingEpoch = epoch;
    }
}
