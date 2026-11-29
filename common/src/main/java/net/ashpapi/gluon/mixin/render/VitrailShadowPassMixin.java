package net.ashpapi.gluon.mixin.render;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.ashpapi.gluon.client.occlusion.GluonOcclusionEngine;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Coerce;

@Pseudo
@Mixin(targets = "dev.vitrail.render.ShadowGeometry", priority = 1500, remap = false)
public abstract class VitrailShadowPassMixin {

    @WrapMethod(
        method = "gather(Lorg/joml/Matrix4f;Lnet/minecraft/world/phys/Vec3;Ldev/vitrail/pack/source/ShadowCasters;)V",
        remap = false,
        require = 0
    )
    private static void gluon$trackVitrailShadowGather(
            Matrix4f shadowMatrix,
            Vec3 cameraPos,
            @Coerce Object casters,
            Operation<Void> original
    ) {
        GluonOcclusionEngine.enterShadowPass();
        try {
            original.call(shadowMatrix, cameraPos, casters);
        } finally {
            GluonOcclusionEngine.exitShadowPass();
        }
    }

    @WrapMethod(
        method = "gatherBlockEntities(Ldev/vitrail/render/ShadowGeometry$BlockEntityWalk;)V",
        remap = false,
        require = 0
    )
    private static void gluon$trackVitrailShadowGatherBlockEntities(
            @Coerce Object walk,
            Operation<Void> original
    ) {
        GluonOcclusionEngine.enterShadowPass();
        try {
            original.call(walk);
        } finally {
            GluonOcclusionEngine.exitShadowPass();
        }
    }

    @WrapMethod(method = "draw(Lnet/minecraft/world/phys/Vec3;)V", remap = false, require = 0)
    private static void gluon$trackVitrailShadowDraw(Vec3 cameraPos, Operation<Void> original) {
        GluonOcclusionEngine.enterShadowPass();
        try {
            original.call(cameraPos);
        } finally {
            GluonOcclusionEngine.exitShadowPass();
        }
    }
}
