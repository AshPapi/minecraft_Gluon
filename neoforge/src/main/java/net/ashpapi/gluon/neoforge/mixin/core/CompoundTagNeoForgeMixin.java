package net.ashpapi.gluon.neoforge.mixin.core;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CompoundTag.class, priority = 1500)
public abstract class CompoundTagNeoForgeMixin {

    @Shadow
    @Final
    @Mutable
    private Map<String, Tag> tags;

    @Inject(method = "<init>(I)V", at = @At("RETURN"))
    private void gluon$useFastMapSized(int expectedSize, CallbackInfo ci) {
        this.tags = new Object2ObjectOpenHashMap<>(Math.max(expectedSize, 0));
    }
}
