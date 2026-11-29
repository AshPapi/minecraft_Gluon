package net.ashpapi.gluon.mixin.memory;

import net.minecraft.world.phys.shapes.DiscreteVoxelShape;
import net.minecraft.world.phys.shapes.SubShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = SubShape.class, priority = 1500)
public interface SubShapeAccessor {

    @Accessor("parent")
    DiscreteVoxelShape gluon$getParent();

    @Accessor("parent")
    @Mutable
    void gluon$setParent(DiscreteVoxelShape parent);

    @Accessor("startX")
    int gluon$getStartX();

    @Accessor("startY")
    int gluon$getStartY();

    @Accessor("startZ")
    int gluon$getStartZ();

    @Accessor("endX")
    int gluon$getEndX();

    @Accessor("endY")
    int gluon$getEndY();

    @Accessor("endZ")
    int gluon$getEndZ();
}
