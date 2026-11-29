package net.ashpapi.gluon.mixin.entity;

import net.ashpapi.gluon.ai.GluonSleepableSensor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.sensing.Sensor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = Sensor.class, priority = 1500)
public abstract class SensorFastMixin<E extends LivingEntity> implements GluonSleepableSensor {

    @Unique
    private static final long GLUON$SLEEP_OFFSET = 0x3FFFFFFFFFFFFFFFL;

    @Shadow
    private long timeToTick;

    @Unique
    private boolean gluon$sleeping;

    @Override
    public boolean gluon$isSensorSleeping() {
        return this.gluon$sleeping;
    }

    @Override
    public void gluon$setSensorSleeping(boolean sleeping) {
        if (sleeping) {
            if (!this.gluon$sleeping) {
                this.gluon$sleeping = true;
                if (this.timeToTick <= Long.MAX_VALUE - GLUON$SLEEP_OFFSET) {
                    this.timeToTick += GLUON$SLEEP_OFFSET;
                } else {
                    this.timeToTick = Long.MAX_VALUE;
                }
            }
        } else if (this.gluon$sleeping) {
            this.gluon$sleeping = false;
            if (this.timeToTick >= GLUON$SLEEP_OFFSET) {
                this.timeToTick -= GLUON$SLEEP_OFFSET;
            } else {
                this.timeToTick = 0L;
            }
        }
    }
}
