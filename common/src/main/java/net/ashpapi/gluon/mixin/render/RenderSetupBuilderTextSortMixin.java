package net.ashpapi.gluon.mixin.render;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.ashpapi.gluon.client.GluonTextSortBypass;
import net.ashpapi.gluon.config.GluonConfig;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = RenderSetup.RenderSetupBuilder.class, priority = 1500)
public abstract class RenderSetupBuilderTextSortMixin {

    @WrapMethod(method = "sortOnUpload")
    private RenderSetup.RenderSetupBuilder gluon$skipWorldTextSortOnUpload(Operation<RenderSetup.RenderSetupBuilder> original) {
        if (GluonTextSortBypass.isActive() && GluonConfig.skipTextTranslucencySorting()) {
            return (RenderSetup.RenderSetupBuilder) (Object) this;
        }
        return original.call();
    }
}
