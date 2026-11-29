package net.ashpapi.gluon.mixin.render;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.List;
import net.ashpapi.gluon.access.GluonReorderableGroupState;
import net.minecraft.client.renderer.feature.FeatureFrameContext;
import net.minecraft.client.renderer.feature.RenderTypeFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = RenderTypeFeatureRenderer.class, priority = 1500)
public abstract class RenderTypeFeatureRendererStateMixin implements GluonReorderableGroupState {

    @Unique
    private boolean gluon$currentGroupCanReorder;

    @WrapMethod(method = "prepareGroup")
    private void gluon$trackGroupReorderState(
            FeatureFrameContext context,
            List<?> submits,
            boolean keepOrder,
            Operation<Void> original
    ) {
        boolean prev = this.gluon$currentGroupCanReorder;
        this.gluon$currentGroupCanReorder = !keepOrder;
        try {
            original.call(context, submits, keepOrder);
        } finally {
            this.gluon$currentGroupCanReorder = prev;
        }
    }

    @Override
    public boolean gluon$isCurrentGroupCanReorder() {
        return this.gluon$currentGroupCanReorder;
    }
}
