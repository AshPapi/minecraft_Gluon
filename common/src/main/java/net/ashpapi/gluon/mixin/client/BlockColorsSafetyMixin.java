package net.ashpapi.gluon.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;
import net.ashpapi.gluon.config.GluonConfig;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = BlockColors.class, priority = 1500)
public abstract class BlockColorsSafetyMixin {

    @Unique
    private final ReentrantLock gluon$registerLock = new ReentrantLock();

    @WrapMethod(method = "register")
    private void gluon$threadSafeRegister(
            List<BlockTintSource> tintSources,
            Block[] blocks,
            Operation<Void> original
    ) {
        if (!GluonConfig.modernFix()) {
            original.call(tintSources, blocks);
            return;
        }
        this.gluon$registerLock.lock();
        try {
            original.call(tintSources, blocks);
        } finally {
            this.gluon$registerLock.unlock();
        }
    }
}
