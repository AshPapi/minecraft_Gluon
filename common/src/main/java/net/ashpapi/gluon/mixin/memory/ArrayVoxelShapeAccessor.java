package net.ashpapi.gluon.mixin.memory;

import it.unimi.dsi.fastutil.doubles.DoubleList;
import net.minecraft.world.phys.shapes.ArrayVoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = ArrayVoxelShape.class, priority = 1500)
public interface ArrayVoxelShapeAccessor {

    @Accessor("xs")
    DoubleList gluon$getXs();

    @Accessor("xs")
    @Mutable
    void gluon$setXs(DoubleList xs);

    @Accessor("ys")
    DoubleList gluon$getYs();

    @Accessor("ys")
    @Mutable
    void gluon$setYs(DoubleList ys);

    @Accessor("zs")
    DoubleList gluon$getZs();

    @Accessor("zs")
    @Mutable
    void gluon$setZs(DoubleList zs);
}
