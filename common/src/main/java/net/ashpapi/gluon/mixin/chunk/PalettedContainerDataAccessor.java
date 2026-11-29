package net.ashpapi.gluon.mixin.chunk;

import net.minecraft.util.BitStorage;
import net.minecraft.world.level.chunk.Palette;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.minecraft.world.level.chunk.PalettedContainer$Data", priority = 1500)
public interface PalettedContainerDataAccessor<T> {

    @Accessor("storage")
    BitStorage gluon$getStorage();

    @Accessor("palette")
    Palette<T> gluon$getPalette();
}
