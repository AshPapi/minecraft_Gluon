package net.ashpapi.gluon.mixin.render;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.ashpapi.gluon.client.GluonTextSortBypass;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = RenderTypes.class, priority = 1500)
public abstract class RenderTypesTextSortMixin {

    @WrapMethod(method = "textPolygonOffset")
    private static RenderType gluon$bypassSortTextPolygonOffset(Identifier location, Operation<RenderType> original) {
        GluonTextSortBypass.enter();
        try {
            return original.call(location);
        } finally {
            GluonTextSortBypass.exit();
        }
    }

    @WrapMethod(method = "textGrayscalePolygonOffset")
    private static RenderType gluon$bypassSortTextGrayscalePolygonOffset(Identifier location, Operation<RenderType> original) {
        GluonTextSortBypass.enter();
        try {
            return original.call(location);
        } finally {
            GluonTextSortBypass.exit();
        }
    }

    @WrapMethod(method = "textGrayscaleSeeThrough")
    private static RenderType gluon$bypassSortTextGrayscaleSeeThrough(Identifier location, Operation<RenderType> original) {
        GluonTextSortBypass.enter();
        try {
            return original.call(location);
        } finally {
            GluonTextSortBypass.exit();
        }
    }
}
