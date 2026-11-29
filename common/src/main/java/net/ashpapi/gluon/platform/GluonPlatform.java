package net.ashpapi.gluon.platform;

import java.nio.file.Path;
import java.util.ServiceLoader;
import java.util.Set;

public interface GluonPlatform {

    GluonPlatform INSTANCE = ServiceLoader.load(GluonPlatform.class, GluonPlatform.class.getClassLoader())
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("No GluonPlatform implementation found"));

    boolean isModLoaded(String modId);

    Path getConfigDir();

    boolean isClient();

    boolean isDevelopment();

    Set<String> getDisabledBadOptimizationsKeys();

    default boolean hasCustomBlockRenderer() {
        return false;
    }
}
