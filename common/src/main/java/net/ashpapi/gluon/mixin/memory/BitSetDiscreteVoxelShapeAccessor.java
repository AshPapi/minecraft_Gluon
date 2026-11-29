package net.ashpapi.gluon.mixin.memory;

import java.util.BitSet;
import net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = BitSetDiscreteVoxelShape.class, priority = 1500)
public interface BitSetDiscreteVoxelShapeAccessor {

    @Accessor("storage")
    BitSet gluon$getStorage();

    @Accessor("xMin")
    int gluon$getXMin();

    @Accessor("yMin")
    int gluon$getYMin();

    @Accessor("zMin")
    int gluon$getZMin();

    @Accessor("xMax")
    int gluon$getXMax();

    @Accessor("yMax")
    int gluon$getYMax();

    @Accessor("zMax")
    int gluon$getZMax();
}
