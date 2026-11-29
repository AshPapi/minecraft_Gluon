package net.ashpapi.gluon.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.ashpapi.gluon.access.GluonLazySearchTreeAccess;
import net.ashpapi.gluon.config.GluonConfig;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.multiplayer.SessionSearchTrees;
import net.minecraft.client.searchtree.SearchTree;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SessionSearchTrees.class, priority = 1500)
public abstract class SessionSearchTreesMixin implements GluonLazySearchTreeAccess {

    @Unique
    private static final @Nullable Object GLUON$KEY_RECIPES = gluon$readKeyConstant("RECIPE_COLLECTIONS");

    @Unique
    private static final @Nullable Object GLUON$KEY_CREATIVE_TAGS = gluon$readKeyConstant("CREATIVE_TAGS");

    @Unique
    private static final @Nullable Object GLUON$KEY_CREATIVE_NAMES = gluon$readKeyConstant("CREATIVE_NAMES");

    @Shadow
    @Final
    private Map<Object, Runnable> reloaders;

    @Unique
    private final Set<Object> gluon$dirtyKeys = ConcurrentHashMap.newKeySet();

    @Unique
    private static @Nullable Object gluon$readKeyConstant(String fieldName) {
        try {
            Field f = SessionSearchTrees.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            return MethodHandles.lookup().unreflectGetter(f).invoke();
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Override
    public void gluon$ensureSearchKeyBuilt(@Nullable Object key) {
        if (key == null || !this.gluon$dirtyKeys.contains(key)) {
            return;
        }
        synchronized (this) {
            if (!this.gluon$dirtyKeys.contains(key)) {
                return;
            }
            Runnable reloader = this.reloaders.get(key);
            try {
                if (reloader != null) {
                    reloader.run();
                }
            } finally {
                this.gluon$dirtyKeys.remove(key);
            }
        }
    }

    @Inject(method = "register", at = @At("HEAD"), cancellable = true)
    private void gluon$deferSearchTreeBuild(@Coerce Object key, Runnable reloader, CallbackInfo ci) {
        if (!GluonConfig.modernFix() || key == null || reloader == null) {
            return;
        }
        synchronized (this) {
            this.reloaders.put(key, reloader);
            this.gluon$dirtyKeys.add(key);
        }
        ci.cancel();
    }

    @WrapMethod(method = "rebuildAfterLanguageChange")
    private void gluon$deferLanguageRebuild(Operation<Void> original) {
        if (!GluonConfig.modernFix()) {
            original.call();
            return;
        }
        synchronized (this) {
            this.gluon$dirtyKeys.addAll(this.reloaders.keySet());
        }
    }

    @Inject(method = "recipes", at = @At("HEAD"))
    private void gluon$ensureRecipesBuilt(CallbackInfoReturnable<SearchTree<RecipeCollection>> cir) {
        this.gluon$ensureSearchKeyBuilt(GLUON$KEY_RECIPES);
    }

    @Inject(method = "creativeTagSearch()Lnet/minecraft/client/searchtree/SearchTree;", at = @At("HEAD"))
    private void gluon$ensureCreativeTagBuiltNoArg(CallbackInfoReturnable<SearchTree<ItemStack>> cir) {
        this.gluon$ensureSearchKeyBuilt(GLUON$KEY_CREATIVE_TAGS);
    }

    @Inject(method = "creativeNameSearch()Lnet/minecraft/client/searchtree/SearchTree;", at = @At("HEAD"))
    private void gluon$ensureCreativeNameBuiltNoArg(CallbackInfoReturnable<SearchTree<ItemStack>> cir) {
        this.gluon$ensureSearchKeyBuilt(GLUON$KEY_CREATIVE_NAMES);
    }
}
