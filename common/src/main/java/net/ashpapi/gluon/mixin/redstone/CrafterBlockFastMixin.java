package net.ashpapi.gluon.mixin.redstone;

import net.minecraft.world.item.crafting.RecipeCache;
import net.minecraft.world.level.block.CrafterBlock;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CrafterBlock.class, priority = 1500)
public abstract class CrafterBlockFastMixin {

    @Shadow @Final @Mutable
    private static RecipeCache RECIPE_CACHE;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void gluon$expandRecipeCache(CallbackInfo ci) {
        RECIPE_CACHE = new RecipeCache(64);
    }
}
