package net.ashpapi.gluon.mixin.math;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Direction.class, priority = 1500)
public abstract class DirectionFastMixin {

    @Shadow
    @Final
    private Vec3i normal;

    @Shadow
    @Final
    private int oppositeIndex;

    @Shadow
    public static Direction from3DDataValue(int index) {
        throw new AssertionError();
    }

    @Shadow
    public static Direction[] values() {
        throw new AssertionError();
    }

    @Unique
    private static Direction[] GLUON$ALL;

    @Unique
    private int gluon$stepX;

    @Unique
    private int gluon$stepY;

    @Unique
    private int gluon$stepZ;

    @Unique
    private Direction gluon$opposite;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void gluon$cacheStepComponents(CallbackInfo ci) {
        this.gluon$stepX = this.normal.getX();
        this.gluon$stepY = this.normal.getY();
        this.gluon$stepZ = this.normal.getZ();
    }

    @Inject(method = "<clinit>", at = @At("RETURN"))
    private static void gluon$cacheOpposites(CallbackInfo ci) {
        Direction[] all = values();
        GLUON$ALL = all;
        for (int i = 0; i < all.length; i++) {
            Direction dir = all[i];
            DirectionFastMixin m = (DirectionFastMixin) (Object) dir;
            m.gluon$opposite = from3DDataValue(m.oppositeIndex);
        }
    }

    @WrapMethod(method = "getStepX")
    private int gluon$fastGetStepX(Operation<Integer> original) {
        return this.gluon$stepX;
    }

    @WrapMethod(method = "getStepY")
    private int gluon$fastGetStepY(Operation<Integer> original) {
        return this.gluon$stepY;
    }

    @WrapMethod(method = "getStepZ")
    private int gluon$fastGetStepZ(Operation<Integer> original) {
        return this.gluon$stepZ;
    }

    @WrapMethod(method = "getOpposite")
    private Direction gluon$fastGetOpposite(Operation<Direction> original) {
        Direction opp = this.gluon$opposite;
        return opp != null ? opp : original.call();
    }

    @WrapMethod(method = "getRandom")
    private static Direction gluon$fastGetRandom(RandomSource random, Operation<Direction> original) {
        Direction[] all = GLUON$ALL;
        if (all != null) {
            return all[random.nextInt(all.length)];
        }
        return original.call(random);
    }
}
