package net.ashpapi.gluon.mixin.crafting;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.ashpapi.gluon.access.GluonContainerMenuAccess;
import net.ashpapi.gluon.access.GluonCraftingMenuCache;
import net.ashpapi.gluon.core.GluonRecipeEpoch;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CraftingMenu.class, priority = 1500)
public abstract class CraftingMenuCacheMixin {

    @SuppressWarnings("unchecked")
    @WrapMethod(method = "slotChangedCraftingGrid")
    private static void gluon$reuseLastMatchedRecipe(
            AbstractContainerMenu menu,
            ServerLevel level,
            Player player,
            CraftingContainer craftSlots,
            ResultContainer resultSlots,
            @Nullable RecipeHolder<CraftingRecipe> lastRecipe,
            Operation<Void> original
    ) {
        int epoch = GluonRecipeEpoch.current();
        GluonCraftingMenuCache resultCache = (resultSlots instanceof GluonCraftingMenuCache rc) ? rc : null;
        GluonCraftingMenuCache menuCache = (menu instanceof GluonCraftingMenuCache mc) ? mc : null;
        GluonCraftingMenuCache primaryCache = resultCache != null ? resultCache : menuCache;

        RecipeHolder<CraftingRecipe> effectiveLast = lastRecipe;
        if (effectiveLast == null && primaryCache != null) {
            if (primaryCache.gluon$getLastRecipeEpoch() == epoch) {
                effectiveLast = primaryCache.gluon$getLastRecipe();
            } else {
                primaryCache.gluon$setLastRecipe(null);
            }
            if (effectiveLast == null && menuCache != null && menuCache != primaryCache) {
                if (menuCache.gluon$getLastRecipeEpoch() == epoch) {
                    effectiveLast = menuCache.gluon$getLastRecipe();
                } else {
                    menuCache.gluon$setLastRecipe(null);
                }
            }
        }

        original.call(menu, level, player, craftSlots, resultSlots, effectiveLast);

        int postEpoch = GluonRecipeEpoch.current();
        if (postEpoch != epoch) {
            if (resultCache != null) {
                resultCache.gluon$setLastRecipe(null);
                resultCache.gluon$setLastRecipeEpoch(postEpoch);
            }
            if (menuCache != null) {
                menuCache.gluon$setLastRecipe(null);
                menuCache.gluon$setLastRecipeEpoch(postEpoch);
            }
        } else if (!resultSlots.getItem(0).isEmpty()) {
            RecipeHolder<?> used = resultSlots.getRecipeUsed();
            RecipeHolder<CraftingRecipe> nextCached =
                    (used != null && used.value() instanceof CraftingRecipe)
                            ? (RecipeHolder<CraftingRecipe>) used
                            : null;
            if (resultCache != null) {
                resultCache.gluon$setLastRecipe(nextCached);
                resultCache.gluon$setLastRecipeEpoch(postEpoch);
            }
            if (menuCache != null) {
                menuCache.gluon$setLastRecipe(nextCached);
                menuCache.gluon$setLastRecipeEpoch(postEpoch);
            }
        }
    }

    @Inject(
            method = "slotChangedCraftingGrid",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/inventory/AbstractContainerMenu;setRemoteSlot(ILnet/minecraft/world/item/ItemStack;)V"
            ),
            cancellable = true
    )
    private static void gluon$suppressRedundantSetSlotPacket(
            AbstractContainerMenu menu,
            ServerLevel level,
            Player player,
            CraftingContainer craftSlots,
            ResultContainer resultSlots,
            @Nullable RecipeHolder<CraftingRecipe> lastRecipe,
            CallbackInfo ci
    ) {
        if (menu instanceof GluonContainerMenuAccess access && access.gluon$isSuppressingRemoteUpdates()) {
            ci.cancel();
        }
    }
}
