package net.ashpapi.gluon.neoforge.mixin.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import it.unimi.dsi.fastutil.ints.IntList;
import net.ashpapi.gluon.client.culling.GluonMaskedBlockModelState;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = BlockModelRenderState.class, priority = 1500)
public abstract class NeoForgeBlockModelRenderStateMixin {

    @WrapOperation(
            method = "submitMultiLayer",
            at = @At(
                    value = "INVOKE",
                    target = "Lit/unimi/dsi/fastutil/ints/IntList;toArray([I)[I"
            )
    )
    private int[] gluon$reuseTintArrayMultiLayer(IntList instance, int[] fallback, Operation<int[]> original) {
        return ((GluonMaskedBlockModelState) this).gluon$resolveTintArray(instance);
    }
}
