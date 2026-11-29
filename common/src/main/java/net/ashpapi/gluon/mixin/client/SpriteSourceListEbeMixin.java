package net.ashpapi.gluon.mixin.client;

import java.util.ArrayList;
import java.util.List;
import net.ashpapi.gluon.client.ebe.GluonEbeRuntime;
import net.ashpapi.gluon.client.ebe.GluonEbeSpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSourceList;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SpriteSourceList.class, priority = 1500)
public abstract class SpriteSourceListEbeMixin {

    @Shadow
    @Final
    @Mutable
    private List<SpriteSource> sources;

    @Inject(
        method = "load(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/texture/atlas/SpriteSourceList;",
        at = @At("RETURN")
    )
    private static void gluon$appendBlockEntitySpritesToBlockAtlas(
            ResourceManager resourceManager,
            Identifier location,
            CallbackInfoReturnable<SpriteSourceList> cir
    ) {
        if (!AtlasIds.BLOCKS.equals(location)) {
            return;
        }
        SpriteSourceList list = cir.getReturnValue();
        if (list == null) {
            return;
        }
        SpriteSourceListEbeMixin acc = (SpriteSourceListEbeMixin) (Object) list;
        List<SpriteSource> src = acc.sources;
        if (!(src instanceof ArrayList<SpriteSource>)) {
            src = new ArrayList<>(src);
            acc.sources = src;
        }
        src.add(GluonEbeSpriteSource.INSTANCE);
        GluonEbeRuntime.markAtlasPatched();
    }
}
