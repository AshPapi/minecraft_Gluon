package net.ashpapi.gluon.mixin.crafting;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.Collection;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;
import net.ashpapi.gluon.access.FastRecipeMap;
import net.ashpapi.gluon.core.GluonTagEpoch;
import net.ashpapi.gluon.crafting.GluonRecipeIndex;
import net.ashpapi.gluon.crafting.GluonRecipeMapCache;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = RecipeMap.class, priority = 1500)
public abstract class RecipeMapMixin implements FastRecipeMap {

    @Shadow
    public abstract <I extends RecipeInput, T extends Recipe<I>> Collection<RecipeHolder<T>> byType(RecipeType<T> type);

    @Unique
    private final AtomicReference<GluonRecipeMapCache> gluon$cache = new AtomicReference<>(new GluonRecipeMapCache(-1));

    @Override
    public void gluon$invalidateOrderCache() {
        this.gluon$cache.set(new GluonRecipeMapCache(GluonTagEpoch.current()));
    }

    @WrapMethod(method = "getRecipesFor")
    private <I extends RecipeInput, T extends Recipe<I>> Stream<RecipeHolder<T>> gluon$fastGetRecipesFor(
            RecipeType<T> type,
            I input,
            Level level,
            Operation<Stream<RecipeHolder<T>>> original
    ) {
        if (input.isEmpty()) {
            return Stream.empty();
        }
        return this.gluon$getOrCreateIndex(type).findMatchingStream(input, level);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <I extends RecipeInput, T extends Recipe<I>> GluonRecipeIndex<I, T> gluon$getOrCreateIndex(RecipeType<T> type) {
        int currentEpoch = GluonTagEpoch.current();
        GluonRecipeMapCache cache = this.gluon$cache.get();
        if (cache.epoch() != currentEpoch) {
            GluonRecipeMapCache next = new GluonRecipeMapCache(currentEpoch);
            if (this.gluon$cache.compareAndSet(cache, next)) {
                cache = next;
            } else {
                cache = this.gluon$cache.get();
            }
        }
        GluonRecipeIndex<?, ?> index = cache.indices().get(type);
        if (index != null) {
            return (GluonRecipeIndex<I, T>) index;
        }
        GluonRecipeIndex<I, T> built = new GluonRecipeIndex<>(this.byType(type));
        if (!built.hadUnboundTag() && cache.epoch() == GluonTagEpoch.current()) {
            GluonRecipeIndex<?, ?> existing = cache.indices().putIfAbsent(type, built);
            if (existing != null) {
                return (GluonRecipeIndex<I, T>) existing;
            }
        }
        return built;
    }

    @Override
    public <I extends RecipeInput, T extends Recipe<I>> RecipeHolder<T>[] gluon$getRecipesArray(RecipeType<T> type) {
        return this.gluon$getOrCreateIndex(type).orderedRecipes();
    }
}
