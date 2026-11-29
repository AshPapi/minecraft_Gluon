package net.ashpapi.gluon.mixin.redstone;

import net.ashpapi.gluon.access.GluonServerLevelRedstone;
import net.ashpapi.gluon.redstone.GluonRedstoneWavefront;
import net.minecraft.server.level.ServerLevel;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = ServerLevel.class, priority = 1500)
public abstract class ServerLevelRedstoneMixin implements GluonServerLevelRedstone {

    @Unique
    private GluonRedstoneWavefront.@Nullable Solver gluon$redstoneSolver;

    @Override
    public GluonRedstoneWavefront.Solver gluon$getRedstoneSolver() {
        GluonRedstoneWavefront.Solver solver = this.gluon$redstoneSolver;
        if (solver == null) {
            solver = new GluonRedstoneWavefront.Solver();
            this.gluon$redstoneSolver = solver;
        }
        return solver;
    }
}
