package net.ashpapi.gluon.mixin.render;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.List;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value = Model.class, priority = 1500)
public abstract class ModelMixin {

    @Shadow
    @Final
    private List<ModelPart> allParts;

    @WrapMethod(method = "resetPose")
    private void gluon$fastResetPose(Operation<Void> original) {
        List<ModelPart> parts = this.allParts;
        for (int i = 0, n = parts.size(); i < n; i++) {
            parts.get(i).resetPose();
        }
    }
}
