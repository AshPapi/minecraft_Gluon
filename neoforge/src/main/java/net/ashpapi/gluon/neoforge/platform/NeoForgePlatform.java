package net.ashpapi.gluon.neoforge.platform;

import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.ashpapi.gluon.platform.GluonPlatform;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.fml.loading.LoadingModList;
import net.neoforged.neoforgespi.language.IConfigurable;
import net.neoforged.neoforgespi.language.IModInfo;

public final class NeoForgePlatform implements GluonPlatform {

    private static final String[] BAD_OPTIMIZATIONS_KEYS = {
            "lightmap",
            "sky_color",
            "entity_renderer",
            "block_entity_renderer",
            "enable_lightmap_caching",
            "enable_sky_color_caching",
            "enable_entity_renderer_caching",
            "enable_block_entity_renderer_caching"
    };

    @Override
    public boolean isModLoaded(String modId) {
        FMLLoader loader = FMLLoader.getCurrentOrNull();
        if (loader != null) {
            LoadingModList loadingModList = loader.getLoadingModList();
            if (loadingModList != null) {
                return loadingModList.getModFileById(modId) != null;
            }
        }
        ModList modList = ModList.get();
        return modList != null && modList.isLoaded(modId);
    }

    @Override
    public Path getConfigDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public boolean isClient() {
        return FMLLoader.getCurrent().getDist().isClient();
    }

    @Override
    public boolean isDevelopment() {
        return !FMLLoader.getCurrent().isProduction();
    }

    @Override
    public Set<String> getDisabledBadOptimizationsKeys() {
        FMLLoader loader = FMLLoader.getCurrentOrNull();
        LoadingModList loadingModList = loader != null ? loader.getLoadingModList() : null;
        if (loadingModList == null) {
            return Collections.emptySet();
        }
        Set<String> disabled = new LinkedHashSet<>();
        for (IModInfo mod : loadingModList.getMods()) {
            if (mod == null) {
                continue;
            }
            collectMapBoKeys(mod.getModProperties(), disabled);
            collectConfigBoKeys(mod.getConfig(), disabled);
        }
        return disabled.isEmpty() ? Collections.emptySet() : Collections.unmodifiableSet(disabled);
    }

    private static void collectMapBoKeys(Map<String, Object> props, Set<String> disabled) {
        if (props == null || !(props.get("badoptimizations") instanceof Map<?, ?> boMap)) {
            return;
        }
        for (String key : BAD_OPTIMIZATIONS_KEYS) {
            if (Boolean.FALSE.equals(boMap.get(key))) {
                disabled.add(key);
            }
        }
    }

    private static void collectConfigBoKeys(IConfigurable config, Set<String> disabled) {
        if (config == null) {
            return;
        }
        for (String key : BAD_OPTIMIZATIONS_KEYS) {
            Optional<?> opt = config.getConfigElement("modproperties", "badoptimizations", key);
            if (opt.isPresent() && Boolean.FALSE.equals(opt.get())) {
                disabled.add(key);
            }
        }
    }
}
