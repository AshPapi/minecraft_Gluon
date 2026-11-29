package net.ashpapi.gluon.mixin.sculk;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.ashpapi.gluon.sculk.SculkOcclusionHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = VibrationSystem.Listener.class, priority = 1500)
public abstract class VibrationListenerMixin {

    @WrapMethod(method = "isOccluded")
    private static boolean gluon$fastIsOccluded(
            Level level,
            Vec3 origin,
            Vec3 dest,
            Operation<Boolean> original
    ) {
        return SculkOcclusionHelper.isOccluded(level, origin, dest);
    }
}
