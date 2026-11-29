package net.ashpapi.gluon.client;

import net.ashpapi.gluon.client.ebe.GluonEbeRuntime;
import net.ashpapi.gluon.client.ebe.GluonSodiumEbeBridge;
import net.ashpapi.gluon.client.map.GluonMapAtlasManager;
import net.ashpapi.gluon.client.occlusion.GluonOcclusionEngine;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.DebugScreenOverlay;

public class GpuMemoryLeakHandler {

    private static final GpuMemoryLeakHandler INSTANCE = new GpuMemoryLeakHandler();

    public static GpuMemoryLeakHandler getInstance() {
        return INSTANCE;
    }

    private static void clearDebugChunkCache() {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null) {
            DebugScreenOverlay debugOverlay = mc.getDebugOverlay();
            if (debugOverlay != null) {
                debugOverlay.clearChunkCache();
            }
        }
    }

    private static void cleanupCaches() {
        MapDecorationCache.clear();
        GluonMapAtlasManager.reset();
        GluonOcclusionEngine.clear();
        GluonEbeRuntime.clearCache();
        GluonQuadCanonicalizer.clear();
        GluonClientCaches.invalidateAll();
        GluonClientCaches.invalidateEncoderCache();
        clearDebugChunkCache();
    }

    private static void cleanupLevelCaches() {
        GluonSodiumEbeBridge.clearPending();
        GluonEbeRuntime.resetFrameContext();
        GluonOcclusionEngine.clear();
        MapDecorationCache.clear();
        clearDebugChunkCache();
    }

    public void onLevelChange() {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && !mc.isSameThread()) {
            mc.execute(GpuMemoryLeakHandler::cleanupLevelCaches);
        } else {
            cleanupLevelCaches();
        }
    }

    public void onDisconnect() {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && !mc.isSameThread()) {
            mc.execute(GpuMemoryLeakHandler::cleanupCaches);
        } else {
            cleanupCaches();
        }
    }
}
