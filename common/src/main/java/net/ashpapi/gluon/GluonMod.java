package net.ashpapi.gluon;

import net.ashpapi.gluon.config.GluonConfig;
import net.ashpapi.gluon.core.GluonEncoderCacheCleaner;
import net.ashpapi.gluon.server.GluonMsptController;
import net.ashpapi.gluon.startup.GluonLazyDfuBridge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class GluonMod {

    public static final String MODID = "gluon";
    public static final String MOD_NAME = "Gluon";
    public static final String MOD_VERSION = "3.0.1";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

    private GluonMod() {}

    public static void init(String loaderName) {
        GluonConfig.ensureLoaded();
        LOGGER.info("[Gluon] Initialized v{} for {} 26.3.", MOD_VERSION, loaderName);
    }

    public static void onServerStopped() {
        GluonMsptController.reset();
        GluonEncoderCacheCleaner.clear();
        GluonLazyDfuBridge.evictCachesNow();
    }
}
