package net.ashpapi.gluon.mixin.lighting;

import net.ashpapi.gluon.access.GluonLightBlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BlockBehaviour.BlockStateBase.class, priority = 1500)
public abstract class BlockStateLightCacheMixin implements GluonLightBlockState {

    @Shadow @Final private boolean canOcclude;
    @Shadow @Final private boolean useShapeForLightOcclusion;
    @Shadow @Final private int lightEmission;

    @Unique
    private int gluon$lightFlags;

    @Inject(method = "initCache", at = @At("RETURN"))
    private void gluon$initLightFlags(CallbackInfo ci) {
        int flags = 256;
        if (!this.canOcclude || !this.useShapeForLightOcclusion) {
            flags |= 1;
        }
        if (this.canOcclude) {
            flags |= 2;
        }
        if (this.useShapeForLightOcclusion) {
            flags |= 4;
        }
        flags |= (this.lightEmission & 15) << 4;
        this.gluon$lightFlags = flags;
    }

    @Override
    public int gluon$getLightFlags() {
        int flags = this.gluon$lightFlags;
        if (flags != 0) {
            return flags;
        }
        int computed = 256;
        if (!this.canOcclude || !this.useShapeForLightOcclusion) {
            computed |= 1;
        }
        if (this.canOcclude) {
            computed |= 2;
        }
        if (this.useShapeForLightOcclusion) {
            computed |= 4;
        }
        computed |= (this.lightEmission & 15) << 4;
        this.gluon$lightFlags = computed;
        return computed;
    }
}
