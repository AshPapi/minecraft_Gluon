package net.ashpapi.gluon.mixin.core;

import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = CompoundTag.class, priority = 1500)
public interface CompoundTagAccessor {
    @Invoker("<init>")
    static CompoundTag gluon$create(Map<String, Tag> tags) {
        throw new AssertionError();
    }
}
