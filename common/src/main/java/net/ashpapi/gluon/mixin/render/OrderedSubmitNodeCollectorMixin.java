package net.ashpapi.gluon.mixin.render;

import net.ashpapi.gluon.client.culling.GluonMaskedSubmitCollector;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = OrderedSubmitNodeCollector.class, priority = 1500)
public interface OrderedSubmitNodeCollectorMixin extends GluonMaskedSubmitCollector {
}
