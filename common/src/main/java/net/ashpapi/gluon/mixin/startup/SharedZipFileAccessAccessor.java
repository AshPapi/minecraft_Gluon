package net.ashpapi.gluon.mixin.startup;

import java.io.File;
import java.util.zip.ZipFile;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(targets = "net.minecraft.server.packs.FilePackResources$SharedZipFileAccess", priority = 1500)
public interface SharedZipFileAccessAccessor {

    @Invoker("getOrCreateZipFile")
    @Nullable ZipFile gluon$getOrCreateZipFile();

    @Accessor("file")
    File gluon$getFile();
}
