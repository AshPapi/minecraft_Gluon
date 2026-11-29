package net.ashpapi.gluon.mixin.crafting;

import net.ashpapi.gluon.core.GluonRecipeEpoch;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RecipeManager.class, priority = 1500)
public abstract class RecipeManagerEpochMixin {

    @Inject(method = "finalizeRecipeLoading", at = @At("TAIL"))
    private void gluon$bumpRecipeEpochOnReload(FeatureFlagSet enabledFeatures, CallbackInfo ci) {
        GluonRecipeEpoch.bump();
    }
}
