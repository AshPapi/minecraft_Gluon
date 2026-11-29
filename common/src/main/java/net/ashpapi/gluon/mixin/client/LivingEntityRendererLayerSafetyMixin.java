package net.ashpapi.gluon.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.ashpapi.gluon.config.GluonConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = LivingEntityRenderer.class, priority = 1500)
public abstract class LivingEntityRendererLayerSafetyMixin {

    @Unique
    private static final Logger GLUON$LOGGER = LoggerFactory.getLogger("Gluon/LayerSafety");

    @Unique
    private static final Set<Class<?>> GLUON$WARNED_LAYER_CLASSES = ConcurrentHashMap.newKeySet();

    @Shadow
    @SuppressWarnings("rawtypes")
    protected abstract boolean addLayer(RenderLayer layer);

    @SuppressWarnings({"rawtypes", "unchecked"})
    @WrapMethod(method = "addLayer")
    private boolean gluon$ensureRenderThreadAddLayer(RenderLayer<?, ?> layer, Operation<Boolean> original) {
        if (!GluonConfig.modernFix() || layer == null) {
            return original.call(layer);
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && !mc.isSameThread() && !RenderSystem.isOnRenderThread()) {
            Class<?> layerClass = layer.getClass();
            if (GLUON$WARNED_LAYER_CLASSES.add(layerClass)) {
                GLUON$LOGGER.warn(
                        "[Gluon] Off-thread LivingEntityRenderer.addLayer({}) on thread '{}', marshalling to client thread",
                        layerClass.getName(),
                        Thread.currentThread().getName()
                );
            }
            mc.execute(() -> this.addLayer(layer));
            return true;
        }
        return original.call(layer);
    }
}
