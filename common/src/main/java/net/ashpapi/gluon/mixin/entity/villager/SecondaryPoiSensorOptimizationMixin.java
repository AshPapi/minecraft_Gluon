package net.ashpapi.gluon.mixin.entity.villager;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.SecondaryPoiSensor;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SecondaryPoiSensor.class, priority = 1500)
public class SecondaryPoiSensorOptimizationMixin {

    @Inject(method = "doTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/npc/villager/Villager;)V",
            at = @At("HEAD"), cancellable = true)
    private void gluon$fastSkipEmptySecondaryPoi(ServerLevel level, Villager villager, CallbackInfo ci) {
        VillagerProfession profession = villager.getVillagerData().profession().value();
        if (profession.secondaryPoi().isEmpty()) {
            villager.getBrain().eraseMemory(MemoryModuleType.SECONDARY_JOB_SITE);
            ci.cancel();
        }
    }
}
