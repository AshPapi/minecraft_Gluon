package net.ashpapi.gluon.mixin.blockentity;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.Optional;
import net.ashpapi.gluon.access.GluonEpochContainer;
import net.ashpapi.gluon.access.GluonFurnaceSleepAccess;
import net.ashpapi.gluon.core.GluonRecipeEpoch;
import net.ashpapi.gluon.core.GluonTagEpoch;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = AbstractFurnaceBlockEntity.class, priority = 1500)
public abstract class FastFurnaceSleepMixin implements GluonFurnaceSleepAccess {

    @Shadow
    protected NonNullList<ItemStack> items;

    @Shadow
    private int litTimeRemaining;

    @Shadow
    private int cookingTimer;

    @Unique
    private @Nullable RecipeHolder<? extends AbstractCookingRecipe> gluon$curRecipe;

    @Unique
    private Optional<RecipeHolder<? extends AbstractCookingRecipe>> gluon$curRecipeOptional = Optional.empty();

    @Unique
    private long gluon$cachedEpoch = -1L;

    @Unique
    private boolean gluon$inputFailed;

    @Unique
    private @Nullable ItemStack gluon$failedInputSnapshot;

    @Unique
    private int gluon$failedInputCount;

    @Unique
    private boolean gluon$outputBlocked;

    @Unique
    private @Nullable ItemStack gluon$blockedInputSnapshot;

    @Unique
    private int gluon$blockedInputCount;

    @Unique
    private @Nullable ItemStack gluon$blockedOutputSnapshot;

    @Unique
    private int gluon$blockedOutputCount;

    @Unique
    private boolean gluon$fuelInvalid;

    @Unique
    private @Nullable ItemStack gluon$invalidFuelSnapshot;

    @Unique
    private int gluon$invalidFuelCount;

    @Unique
    private boolean gluon$burnAllowedThisTick;

    @Unique
    private static long gluon$currentCombinedEpoch() {
        return ((long) GluonRecipeEpoch.current() << 32) | (GluonTagEpoch.current() & 0xFFFFFFFFL);
    }

    @Unique
    private void gluon$syncEpoch(long epoch) {
        if (this.gluon$cachedEpoch != epoch) {
            this.gluon$cachedEpoch = epoch;
            this.gluon$curRecipe = null;
            this.gluon$curRecipeOptional = Optional.empty();
            this.gluon$clearFailedInput();
            this.gluon$clearBlockedOutput();
            this.gluon$clearInvalidFuel();
        }
    }

    @Unique
    private void gluon$clearFailedInput() {
        this.gluon$inputFailed = false;
        this.gluon$failedInputSnapshot = null;
        this.gluon$failedInputCount = 0;
    }

    @Unique
    private void gluon$clearBlockedOutput() {
        this.gluon$outputBlocked = false;
        this.gluon$blockedInputSnapshot = null;
        this.gluon$blockedInputCount = 0;
        this.gluon$blockedOutputSnapshot = null;
        this.gluon$blockedOutputCount = 0;
    }

    @Unique
    private void gluon$clearInvalidFuel() {
        this.gluon$fuelInvalid = false;
        this.gluon$invalidFuelSnapshot = null;
        this.gluon$invalidFuelCount = 0;
    }

    @Unique
    private boolean gluon$matchesFailedInput(ItemStack input) {
        ItemStack snap = this.gluon$failedInputSnapshot;
        return snap != null
                && this.gluon$failedInputCount == input.getCount()
                && ItemStack.isSameItemSameComponents(snap, input);
    }

    @Unique
    private boolean gluon$matchesBlockedInput(ItemStack input) {
        if (input.isEmpty()) {
            return this.gluon$blockedInputSnapshot == null && this.gluon$blockedInputCount == 0;
        }
        ItemStack snap = this.gluon$blockedInputSnapshot;
        return snap != null
                && this.gluon$blockedInputCount == input.getCount()
                && ItemStack.isSameItemSameComponents(snap, input);
    }

    @Unique
    private boolean gluon$matchesBlockedOutput(ItemStack output) {
        if (output.isEmpty()) {
            return this.gluon$blockedOutputSnapshot == null && this.gluon$blockedOutputCount == 0;
        }
        ItemStack snap = this.gluon$blockedOutputSnapshot;
        return snap != null
                && this.gluon$blockedOutputCount == output.getCount()
                && ItemStack.isSameItemSameComponents(snap, output);
    }

    @Unique
    private boolean gluon$matchesInvalidFuel(ItemStack fuel) {
        ItemStack snap = this.gluon$invalidFuelSnapshot;
        return snap != null
                && this.gluon$invalidFuelCount == fuel.getCount()
                && ItemStack.isSameItemSameComponents(snap, fuel);
    }

    @WrapMethod(method = "serverTick")
    private static void gluon$sleepIdleFurnace(
            ServerLevel level,
            BlockPos pos,
            BlockState state,
            AbstractFurnaceBlockEntity furnace,
            Operation<Void> original
    ) {
        FastFurnaceSleepMixin access = (FastFurnaceSleepMixin) (Object) furnace;

        if (access.litTimeRemaining <= 0 && access.cookingTimer <= 0) {
            ItemStack input = access.items.get(0);
            ItemStack fuel = access.items.get(1);

            if (input.isEmpty()) {
                if (access.gluon$inputFailed) {
                    access.gluon$clearFailedInput();
                }
                if (access.gluon$outputBlocked) {
                    access.gluon$clearBlockedOutput();
                }
                return;
            }
            if (fuel.isEmpty()) {
                if (access.gluon$fuelInvalid) {
                    access.gluon$clearInvalidFuel();
                }
                return;
            }

            access.gluon$syncEpoch(gluon$currentCombinedEpoch());

            if (access.gluon$inputFailed) {
                if (access.gluon$matchesFailedInput(input)) {
                    return;
                }
                access.gluon$clearFailedInput();
            }

            if (access.gluon$outputBlocked) {
                if (access.gluon$matchesBlockedInput(input) && access.gluon$matchesBlockedOutput(access.items.get(2))) {
                    return;
                }
                access.gluon$clearBlockedOutput();
            }

            if (access.gluon$fuelInvalid) {
                if (access.gluon$matchesInvalidFuel(fuel)) {
                    return;
                }
                access.gluon$clearInvalidFuel();
            }

            access.gluon$burnAllowedThisTick = false;
            original.call(level, pos, state, furnace);

            if (access.gluon$burnAllowedThisTick && access.litTimeRemaining <= 0 && access.cookingTimer <= 0) {
                ItemStack postFuel = access.items.get(1);
                if (!postFuel.isEmpty()) {
                    access.gluon$fuelInvalid = true;
                    access.gluon$invalidFuelSnapshot = postFuel.copyWithCount(1);
                    access.gluon$invalidFuelCount = postFuel.getCount();
                }
            }
            return;
        }

        access.gluon$burnAllowedThisTick = false;
        original.call(level, pos, state, furnace);
    }

    @SuppressWarnings("unchecked")
    @WrapOperation(
            method = {
                "serverTick",
                "getTotalCookTime(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;)I"
            },
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/crafting/RecipeManager$CachedCheck;getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/server/level/ServerLevel;)Ljava/util/Optional;"
            )
    )
    private static Optional<RecipeHolder<? extends AbstractCookingRecipe>> gluon$cachedFurnaceRecipeLookup(
            RecipeManager.CachedCheck<SingleRecipeInput, ? extends AbstractCookingRecipe> check,
            RecipeInput recipeInput,
            ServerLevel level,
            Operation<Optional<RecipeHolder<? extends AbstractCookingRecipe>>> original,
            @Local(argsOnly = true) AbstractFurnaceBlockEntity furnace
    ) {
        if (furnace == null || !(recipeInput instanceof SingleRecipeInput single)) {
            return original.call(check, recipeInput, level);
        }
        ItemStack input = single.item();
        if (input.isEmpty()) {
            return Optional.empty();
        }
        FastFurnaceSleepMixin access = (FastFurnaceSleepMixin) (Object) furnace;
        access.gluon$syncEpoch(gluon$currentCombinedEpoch());

        if (access.gluon$inputFailed) {
            if (access.gluon$matchesFailedInput(input)) {
                return Optional.empty();
            }
            access.gluon$clearFailedInput();
        }

        RecipeHolder<? extends AbstractCookingRecipe> cached = access.gluon$curRecipe;
        if (cached != null && ((RecipeHolder<AbstractCookingRecipe>) cached).value().matches(single, level)) {
            return access.gluon$curRecipeOptional;
        }

        Optional<RecipeHolder<? extends AbstractCookingRecipe>> result = original.call(check, recipeInput, level);
        if (result.isPresent()) {
            access.gluon$curRecipe = result.get();
            access.gluon$curRecipeOptional = result;
            access.gluon$clearFailedInput();
        } else {
            access.gluon$curRecipe = null;
            access.gluon$curRecipeOptional = Optional.empty();
            access.gluon$inputFailed = true;
            access.gluon$failedInputSnapshot = input.copyWithCount(1);
            access.gluon$failedInputCount = input.getCount();
            access.gluon$clearBlockedOutput();
        }
        return result;
    }

    @WrapOperation(
            method = "serverTick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;canBurn(Lnet/minecraft/core/NonNullList;ILnet/minecraft/world/item/ItemStack;)Z"
            )
    )
    private static boolean gluon$trackBlockedFurnaceOutput(
            NonNullList<ItemStack> items,
            int maxStackSize,
            ItemStack assembled,
            Operation<Boolean> original,
            @Local(argsOnly = true) AbstractFurnaceBlockEntity furnace
    ) {
        boolean canBurn = original.call(items, maxStackSize, assembled);
        if (furnace != null) {
            FastFurnaceSleepMixin access = (FastFurnaceSleepMixin) (Object) furnace;
            if (canBurn) {
                access.gluon$burnAllowedThisTick = true;
                if (access.gluon$outputBlocked) {
                    access.gluon$clearBlockedOutput();
                }
            } else {
                ItemStack in = items.get(0);
                ItemStack out = items.get(2);
                if (!access.gluon$outputBlocked
                        || !access.gluon$matchesBlockedInput(in)
                        || !access.gluon$matchesBlockedOutput(out)) {
                    access.gluon$outputBlocked = true;
                    if (in.isEmpty()) {
                        access.gluon$blockedInputSnapshot = null;
                        access.gluon$blockedInputCount = 0;
                    } else {
                        access.gluon$blockedInputSnapshot = in.copyWithCount(1);
                        access.gluon$blockedInputCount = in.getCount();
                    }
                    if (out.isEmpty()) {
                        access.gluon$blockedOutputSnapshot = null;
                        access.gluon$blockedOutputCount = 0;
                    } else {
                        access.gluon$blockedOutputSnapshot = out.copyWithCount(1);
                        access.gluon$blockedOutputCount = out.getCount();
                    }
                }
            }
        }
        return canBurn;
    }

    @Override
    public void gluon$onFurnaceSetItemHead(int slot) {
        if (slot == 0) {
            this.gluon$clearFailedInput();
            this.gluon$clearBlockedOutput();
        } else if (slot == 1) {
            this.gluon$clearInvalidFuel();
        } else if (slot == 2) {
            this.gluon$clearBlockedOutput();
        }
    }

    @Override
    public void gluon$onFurnaceSetItemReturn() {
        ((GluonEpochContainer) this).gluon$incrementEpoch();
    }

    @Inject(method = "setItems", at = @At("HEAD"))
    private void gluon$onFurnaceSetItems(NonNullList<ItemStack> items, CallbackInfo ci) {
        this.gluon$clearFailedInput();
        this.gluon$clearBlockedOutput();
        this.gluon$clearInvalidFuel();
    }
}
