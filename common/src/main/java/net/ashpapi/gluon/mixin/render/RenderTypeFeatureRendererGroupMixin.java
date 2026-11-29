package net.ashpapi.gluon.mixin.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.List;
import java.util.Objects;
import net.ashpapi.gluon.client.GluonClientCaches;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.rendertype.PreparedRenderType;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.client.renderer.feature.RenderTypeFeatureRenderer$Group", priority = 1500)
public abstract class RenderTypeFeatureRendererGroupMixin {

    @Shadow
    @Final
    private boolean canReorder;

    @Unique
    private @Nullable Object2IntOpenHashMap<PreparedRenderType> gluon$renderTypeIndices;

    @Unique
    private static int gluon$bannerViewEpoch = -1;

    @Unique
    private static @Nullable GpuTextureView gluon$cachedBannerView;

    @Unique
    private static boolean gluon$hasBannerSampler0(PreparedRenderType prt) {
        List<PreparedRenderType.Texture> texList = prt.textures();
        if (texList.isEmpty()) {
            return false;
        }
        int epoch = GluonClientCaches.epoch();
        GpuTextureView bannerView = gluon$cachedBannerView;
        if (bannerView == null || gluon$bannerViewEpoch != epoch) {
            Minecraft mc = Minecraft.getInstance();
            if (mc == null) {
                return false;
            }
            bannerView = mc.getTextureManager().getTexture(Sheets.BANNER_SHEET).getTextureView();
            gluon$cachedBannerView = bannerView;
            gluon$bannerViewEpoch = epoch;
        }
        for (int i = 0, n = texList.size(); i < n; i++) {
            PreparedRenderType.Texture tex = texList.get(i);
            if ("Sampler0".equals(tex.name())) {
                return tex.textureView() == bannerView;
            }
        }
        return false;
    }

    @WrapOperation(
        method = "getOrAddDraw",
        at = @At(value = "INVOKE", target = "Ljava/util/List;indexOf(Ljava/lang/Object;)I")
    )
    private int gluon$fastLookupPreparedRenderType(List<?> list, Object prepared, Operation<Integer> original) {
        if (!this.canReorder) {
            return original.call(list, prepared);
        }
        Object2IntOpenHashMap<PreparedRenderType> map = this.gluon$renderTypeIndices;
        if (list.isEmpty()) {
            if (map != null && !map.isEmpty()) {
                map.clear();
            }
            return -1;
        }
        if (prepared instanceof PreparedRenderType prt && gluon$hasBannerSampler0(prt)) {
            return -1;
        }
        if (map == null) {
            return original.call(list, prepared);
        }
        int idx = map.getInt(prepared);
        if (idx >= 0 && idx < list.size() && Objects.equals(list.get(idx), prepared)) {
            return idx;
        }
        int found = original.call(list, prepared);
        if (found >= 0 && prepared instanceof PreparedRenderType prt) {
            map.put(prt, found);
        }
        return found;
    }

    @WrapOperation(
        method = "getOrAddDraw",
        at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z", ordinal = 1)
    )
    private boolean gluon$recordPreparedRenderTypeIndex(List<Object> list, Object prepared, Operation<Boolean> original) {
        boolean added = original.call(list, prepared);
        if (added && this.canReorder && prepared instanceof PreparedRenderType prt && !gluon$hasBannerSampler0(prt)) {
            Object2IntOpenHashMap<PreparedRenderType> map = this.gluon$renderTypeIndices;
            if (map == null) {
                map = new Object2IntOpenHashMap<>(16);
                map.defaultReturnValue(-1);
                this.gluon$renderTypeIndices = map;
            }
            int newIndex = list.size() - 1;
            int prev = map.getInt(prt);
            if (prev < 0 || prev >= newIndex || !Objects.equals(list.get(prev), prt)) {
                map.put(prt, newIndex);
            }
        }
        return added;
    }
}
