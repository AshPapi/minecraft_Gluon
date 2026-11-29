package net.ashpapi.gluon.mixin.client;

import java.util.Map;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.SkullBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = SkullBlockRenderer.class, priority = 1500)
public interface SkullBlockRendererAccessor {
    @Accessor("SKIN_BY_TYPE")
    static Map<SkullBlock.Type, Identifier> gluon$getSkinByType() {
        throw new AssertionError();
    }
}
