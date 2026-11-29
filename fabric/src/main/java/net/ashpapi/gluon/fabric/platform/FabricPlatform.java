package net.ashpapi.gluon.fabric.platform;

import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import net.ashpapi.gluon.platform.GluonPlatform;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.CustomValue;
import net.fabricmc.loader.api.metadata.ModMetadata;

public final class FabricPlatform implements GluonPlatform {

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public Path getConfigDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public boolean isClient() {
        return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
    }

    @Override
    public boolean isDevelopment() {
        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public Set<String> getDisabledBadOptimizationsKeys() {
        Set<String> disabled = new LinkedHashSet<>();
        for (ModContainer container : FabricLoader.getInstance().getAllMods()) {
            ModMetadata meta = container.getMetadata();
            collectBoObjectKeys(meta, disabled);
            collectBoPrefixedKeys(meta, disabled);
        }
        return disabled.isEmpty() ? Collections.emptySet() : Collections.unmodifiableSet(disabled);
    }

    private static void collectBoObjectKeys(ModMetadata meta, Set<String> disabled) {
        if (!meta.containsCustomValue("badoptimizations")) {
            return;
        }
        CustomValue boObj = meta.getCustomValue("badoptimizations");
        if (boObj == null || boObj.getType() != CustomValue.CvType.OBJECT) {
            return;
        }
        for (Map.Entry<String, CustomValue> entry : boObj.getAsObject()) {
            if (isExplicitFalse(entry.getValue())) {
                addStrippedKey(entry.getKey(), disabled);
            }
        }
    }

    private static void collectBoPrefixedKeys(ModMetadata meta, Set<String> disabled) {
        for (Map.Entry<String, CustomValue> entry : meta.getCustomValues().entrySet()) {
            String key = entry.getKey();
            if (key == null) {
                continue;
            }
            if (!key.startsWith("badoptimizations:") && !key.startsWith("badoptimizations.")) {
                continue;
            }
            if (isExplicitFalse(entry.getValue())) {
                addStrippedKey(key, disabled);
            }
        }
    }

    private static boolean isExplicitFalse(CustomValue val) {
        return val != null && val.getType() == CustomValue.CvType.BOOLEAN && !val.getAsBoolean();
    }

    private static void addStrippedKey(String rawKey, Set<String> disabled) {
        if (rawKey == null || rawKey.isEmpty()) {
            return;
        }
        String stripped = stripBoPrefix(rawKey);
        if (!stripped.isEmpty()) {
            disabled.add(stripped);
        }
    }

    @Override
    public boolean hasCustomBlockRenderer() {
        for (ModContainer container : FabricLoader.getInstance().getAllMods()) {
            ModMetadata meta = container.getMetadata();
            String id = meta.getId();
            if ("fabric-renderer-indigo".equals(id) || "sodium".equals(id)) {
                continue;
            }
            if (!meta.containsCustomValue("fabric-renderer-api-v1:contains_renderer")) {
                continue;
            }
            CustomValue val = meta.getCustomValue("fabric-renderer-api-v1:contains_renderer");
            if (val == null || val.getType() != CustomValue.CvType.BOOLEAN || val.getAsBoolean()) {
                return true;
            }
        }
        return false;
    }

    private static String stripBoPrefix(String key) {
        if (key.startsWith("badoptimizations:")) {
            return key.substring("badoptimizations:".length());
        }
        if (key.startsWith("badoptimizations.")) {
            return key.substring("badoptimizations.".length());
        }
        return key;
    }
}
