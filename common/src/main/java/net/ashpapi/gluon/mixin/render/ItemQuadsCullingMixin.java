package net.ashpapi.gluon.mixin.render;

import java.util.ArrayList;
import java.util.List;
import net.ashpapi.gluon.client.culling.GluonCullableItemQuads;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.core.Direction;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = ItemQuads.class, priority = 1500)
public abstract class ItemQuadsCullingMixin implements GluonCullableItemQuads {

    @Shadow
    @Final
    private List<BakedQuad> all;

    @Shadow
    @Final
    private List<BakedQuad> solid;

    @Shadow
    @Final
    private List<BakedQuad> translucent;

    @Unique
    private volatile ItemQuads @Nullable [] gluon$filteredCache;

    @Override
    public ItemQuads gluon$getFiltered(int dirMask6) {
        int mask = dirMask6 & 0x3F;
        if (mask == 0x3F || this.all.isEmpty()) {
            return (ItemQuads) (Object) this;
        }
        if (mask == 0) {
            return ItemQuads.EMPTY;
        }
        ItemQuads[] cache = this.gluon$filteredCache;
        if (cache == null) {
            cache = new ItemQuads[64];
            this.gluon$filteredCache = cache;
        }
        ItemQuads existing = cache[mask];
        if (existing != null) {
            return existing;
        }
        List<BakedQuad> fAll = gluon$filterQuadList(this.all, mask);
        ItemQuads created;
        if (fAll.isEmpty()) {
            created = ItemQuads.EMPTY;
        } else {
            List<BakedQuad> fSolid = this.solid.isEmpty() ? List.of() : gluon$filterQuadList(this.solid, mask);
            List<BakedQuad> fTrans = this.translucent.isEmpty() ? List.of() : gluon$filterQuadList(this.translucent, mask);
            created = new ItemQuads(fAll, fSolid, fTrans);
        }
        cache[mask] = created;
        return created;
    }

    @Unique
    private static List<BakedQuad> gluon$filterQuadList(List<BakedQuad> src, int mask) {
        int len = src.size();
        List<BakedQuad> dst = null;
        for (int i = 0; i < len; i++) {
            BakedQuad q = src.get(i);
            Direction d = q.direction();
            boolean keep = d == null || (mask & (1 << d.ordinal())) != 0;
            if (!keep) {
                if (dst == null) {
                    dst = new ArrayList<>(len - 1);
                    for (int j = 0; j < i; j++) {
                        dst.add(src.get(j));
                    }
                }
            } else if (dst != null) {
                dst.add(q);
            }
        }
        if (dst == null) {
            return src;
        }
        return dst.isEmpty() ? List.of() : List.copyOf(dst);
    }
}
