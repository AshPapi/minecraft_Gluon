package net.ashpapi.gluon.neoforge.mixin.client;

import net.ashpapi.gluon.access.GluonLazySearchTreeAccess;
import net.minecraft.client.multiplayer.SessionSearchTrees;
import net.minecraft.client.searchtree.SearchTree;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SessionSearchTrees.class, priority = 1500)
public abstract class NeoForgeSessionSearchTreesMixin {

    @Inject(
            method = "creativeTagSearch(Lnet/minecraft/client/multiplayer/SessionSearchTrees$Key;)Lnet/minecraft/client/searchtree/SearchTree;",
            at = @At("HEAD")
    )
    private void gluon$ensureCreativeTagBuilt(
            SessionSearchTrees.Key key,
            CallbackInfoReturnable<SearchTree<ItemStack>> cir
    ) {
        ((GluonLazySearchTreeAccess) this).gluon$ensureSearchKeyBuilt(key);
    }

    @Inject(
            method = "creativeNameSearch(Lnet/minecraft/client/multiplayer/SessionSearchTrees$Key;)Lnet/minecraft/client/searchtree/SearchTree;",
            at = @At("HEAD")
    )
    private void gluon$ensureCreativeNameBuilt(
            SessionSearchTrees.Key key,
            CallbackInfoReturnable<SearchTree<ItemStack>> cir
    ) {
        ((GluonLazySearchTreeAccess) this).gluon$ensureSearchKeyBuilt(key);
    }
}
