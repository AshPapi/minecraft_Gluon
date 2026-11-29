package net.ashpapi.gluon.neoforge.mixin.render;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.ashpapi.gluon.access.GluonRenderBoxCache;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = ChestRenderer.class, priority = 1500)
public abstract class StaticBlockEntityRenderMixin {

    @WrapMethod(method = "getRenderBoundingBox(Lnet/minecraft/world/level/block/entity/BlockEntity;)Lnet/minecraft/world/phys/AABB;")
    private AABB gluon$fastChestRenderBox(BlockEntity blockEntity, Operation<AABB> original) {
        return ((GluonRenderBoxCache) blockEntity).gluon$getOrComputeChestBox(blockEntity.getBlockPos());
    }
}
