package net.ashpapi.gluon.mixin.render;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import net.ashpapi.gluon.client.ebe.GluonSodiumEbeBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.compile.tasks.ChunkBuilderMeshingTask", priority = 1500, remap = false)
public abstract class VitrailEbeMixin {

    @WrapMethod(
        method = "execute(Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/ChunkBuildContext;Lnet/caffeinemc/mods/sodium/client/util/task/CancellationToken;)Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/ChunkBuildOutput;",
        remap = false,
        require = 0
    )
    @Coerce
    private Object gluon$wrapVitrailEbeTask(
            @Coerce Object buildContext,
            @Coerce Object cancellationToken,
            Operation<Object> original
    ) {
        GluonSodiumEbeBridge.beginMeshTask("vitrail");
        Object result = null;
        try {
            result = original.call(buildContext, cancellationToken);
            return result;
        } finally {
            GluonSodiumEbeBridge.finishMeshTask(result);
        }
    }

    @Inject(
        method = "execute(Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/ChunkBuildContext;Lnet/caffeinemc/mods/sodium/client/util/task/CancellationToken;)Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/ChunkBuildOutput;",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;getRenderShape()Lnet/minecraft/world/level/block/RenderShape;"
        ),
        remap = false,
        require = 0
    )
    private void gluon$bakeStaticBlockEntityIntoVitrail(
            @Coerce Object buildContext,
            @Coerce Object cancellationToken,
            CallbackInfoReturnable<Object> cir,
            @Local(ordinal = 0) BlockPos.MutableBlockPos blockPos,
            @Local(ordinal = 1) BlockPos.MutableBlockPos modelOffset,
            @Local BlockState blockState
    ) {
        GluonSodiumEbeBridge.bakeIntoSodium(buildContext, blockPos, modelOffset, blockState);
    }
}
