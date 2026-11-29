package net.ashpapi.gluon.mixin.physics;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import net.ashpapi.gluon.physics.CubePointRangePool;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.CubeVoxelShape;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CubeVoxelShape.class, priority = 1500)
public abstract class CubeVoxelShapeMixin extends VoxelShape {

    @Unique
    private DoubleList gluon$coordsX;

    @Unique
    private DoubleList gluon$coordsY;

    @Unique
    private DoubleList gluon$coordsZ;

    protected CubeVoxelShapeMixin(DiscreteVoxelShape shape) {
        super(shape);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void gluon$initPooledCoords(DiscreteVoxelShape discrete, CallbackInfo ci) {
        this.gluon$coordsX = CubePointRangePool.get(discrete.getSize(Direction.Axis.X));
        this.gluon$coordsY = CubePointRangePool.get(discrete.getSize(Direction.Axis.Y));
        this.gluon$coordsZ = CubePointRangePool.get(discrete.getSize(Direction.Axis.Z));
    }

    @WrapMethod(method = "getCoords")
    private DoubleList gluon$fastGetCoords(Direction.Axis axis, Operation<DoubleList> original) {
        return switch (axis.ordinal()) {
            case 0 -> {
                DoubleList cx = this.gluon$coordsX;
                if (cx == null) {
                    cx = CubePointRangePool.get(this.shape.getSize(Direction.Axis.X));
                    this.gluon$coordsX = cx;
                }
                yield cx;
            }
            case 1 -> {
                DoubleList cy = this.gluon$coordsY;
                if (cy == null) {
                    cy = CubePointRangePool.get(this.shape.getSize(Direction.Axis.Y));
                    this.gluon$coordsY = cy;
                }
                yield cy;
            }
            default -> {
                DoubleList cz = this.gluon$coordsZ;
                if (cz == null) {
                    cz = CubePointRangePool.get(this.shape.getSize(Direction.Axis.Z));
                    this.gluon$coordsZ = cz;
                }
                yield cz;
            }
        };
    }
}
