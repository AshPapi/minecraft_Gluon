package net.ashpapi.gluon.mixin.physics;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.ashpapi.gluon.physics.GluonVoxelShapeExtension;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = Block.class, priority = 1500)
public abstract class BlockFullShapeCacheMixin {

    @WrapMethod(method = "isShapeFullBlock")
    private static boolean gluon$fastIsShapeFullBlock(VoxelShape shape, Operation<Boolean> original) {
        if (shape instanceof GluonVoxelShapeExtension ext) {
            return ext.gluon$isFullBlock();
        }
        return original.call(shape);
    }
}
