package net.ashpapi.gluon.mixin.startup;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.io.InputStream;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.ashpapi.gluon.startup.GluonZipPackIndex;
import net.minecraft.server.packs.FilePackResources;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.IoSupplier;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = FilePackResources.class, priority = 1500)
public abstract class FilePackResourcesMixin {

    @Unique
    private static final @Nullable MethodHandle GLUON$ZIP_ACCESS_GETTER = gluon$resolveZipAccessGetter();

    @Shadow
    @Final
    private static Logger LOGGER;

    @Shadow
    @Final
    private String prefix;

    @Unique
    private volatile @Nullable GluonZipPackIndex gluon$zipIndex;

    @Unique
    private static @Nullable MethodHandle gluon$resolveZipAccessGetter() {
        try {
            Field f = FilePackResources.class.getDeclaredField("zipFileAccess");
            f.setAccessible(true);
            return MethodHandles.lookup().unreflectGetter(f)
                    .asType(MethodType.methodType(Object.class, FilePackResources.class));
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Unique
    private @Nullable SharedZipFileAccessAccessor gluon$getZipAccess() {
        MethodHandle mh = GLUON$ZIP_ACCESS_GETTER;
        if (mh == null) {
            return null;
        }
        try {
            Object raw = mh.invokeExact((FilePackResources) (Object) this);
            return raw instanceof SharedZipFileAccessAccessor acc ? acc : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Unique
    private @Nullable GluonZipPackIndex gluon$getOrBuildIndex(ZipFile zipFile, SharedZipFileAccessAccessor acc) {
        GluonZipPackIndex idx = this.gluon$zipIndex;
        if (idx != null) {
            return idx;
        }
        synchronized (this) {
            idx = this.gluon$zipIndex;
            if (idx == null) {
                idx = GluonZipPackIndex.build(zipFile, this.prefix, acc.gluon$getFile(), LOGGER);
                this.gluon$zipIndex = idx;
            }
            return idx;
        }
    }

    @WrapMethod(method = "getResource(Ljava/lang/String;)Lnet/minecraft/server/packs/resources/IoSupplier;")
    private @Nullable IoSupplier<InputStream> gluon$fastGetResource(
            String resourcePath,
            Operation<IoSupplier<InputStream>> original
    ) {
        SharedZipFileAccessAccessor acc = this.gluon$getZipAccess();
        if (acc == null) {
            return original.call(resourcePath);
        }
        ZipFile zipFile = acc.gluon$getOrCreateZipFile();
        if (zipFile == null) {
            return null;
        }
        String fullPath = this.prefix.isEmpty() ? resourcePath : (this.prefix + "/" + resourcePath);
        GluonZipPackIndex idx = this.gluon$getOrBuildIndex(zipFile, acc);
        if (idx != null && !idx.containsFile(fullPath)) {
            return null;
        }
        ZipEntry entry = zipFile.getEntry(fullPath);
        return entry == null ? null : IoSupplier.create(zipFile, entry);
    }

    @WrapMethod(method = "getNamespaces(Lnet/minecraft/server/packs/PackType;)Ljava/util/Set;")
    private Set<String> gluon$fastGetNamespaces(PackType type, Operation<Set<String>> original) {
        SharedZipFileAccessAccessor acc = this.gluon$getZipAccess();
        if (acc == null) {
            return original.call(type);
        }
        ZipFile zipFile = acc.gluon$getOrCreateZipFile();
        if (zipFile == null) {
            return Collections.emptySet();
        }
        GluonZipPackIndex idx = this.gluon$getOrBuildIndex(zipFile, acc);
        return idx != null ? idx.getNamespaces(type) : original.call(type);
    }

    @WrapMethod(method = "listResources")
    private void gluon$fastListResources(
            PackType type,
            String namespace,
            String path,
            PackResources.ResourceOutput output,
            Operation<Void> original
    ) {
        SharedZipFileAccessAccessor acc = this.gluon$getZipAccess();
        if (acc == null) {
            original.call(type, namespace, path, output);
            return;
        }
        ZipFile zipFile = acc.gluon$getOrCreateZipFile();
        if (zipFile == null) {
            return;
        }
        GluonZipPackIndex idx = this.gluon$getOrBuildIndex(zipFile, acc);
        if (idx == null) {
            original.call(type, namespace, path, output);
            return;
        }
        idx.listResources(zipFile, this.prefix, type, namespace, path, output, LOGGER);
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void gluon$clearIndexOnClose(CallbackInfo ci) {
        this.gluon$zipIndex = null;
    }
}
