package net.ashpapi.gluon.crafting;

import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.item.crafting.RecipeType;

public final class GluonRecipeMapCache {

    private final int epoch;
    private final ConcurrentHashMap<RecipeType<?>, GluonRecipeIndex<?, ?>> indices;

    public GluonRecipeMapCache(int epoch) {
        this.epoch = epoch;
        this.indices = new ConcurrentHashMap<>();
    }

    public int epoch() {
        return this.epoch;
    }

    public ConcurrentHashMap<RecipeType<?>, GluonRecipeIndex<?, ?>> indices() {
        return this.indices;
    }
}
