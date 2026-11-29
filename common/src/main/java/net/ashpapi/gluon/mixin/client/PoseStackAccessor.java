package net.ashpapi.gluon.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = PoseStack.class, priority = 1500)
public interface PoseStackAccessor {

    @Accessor("lastIndex")
    int gluon$getLastIndex();
}
