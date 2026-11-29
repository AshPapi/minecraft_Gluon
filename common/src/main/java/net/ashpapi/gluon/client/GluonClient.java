package net.ashpapi.gluon.client;

import java.util.Locale;
import net.ashpapi.gluon.GluonMod;
import net.ashpapi.gluon.client.ebe.GluonEbeRuntime;
import net.ashpapi.gluon.client.occlusion.GluonOcclusionEngine;
import net.ashpapi.gluon.command.GluonStatusCommand;
import net.ashpapi.gluon.config.GluonConfig;
import net.minecraft.client.gui.components.debug.DebugEntryCategory;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;

public final class GluonClient {

    public static final DebugEntryCategory GLUON_CATEGORY =
            new DebugEntryCategory(Component.literal("Gluon"), 9.5F);
    public static final Identifier GLUON_GROUP =
            Identifier.fromNamespaceAndPath(GluonMod.MODID, "culling_group");
    public static final Identifier GLUON_ENTRY_ID =
            Identifier.fromNamespaceAndPath(GluonMod.MODID, "occlusion_culling");

    public static final DebugScreenEntry GLUON_DEBUG_ENTRY = new DebugScreenEntry() {
        @Override
        public void display(
                DebugScreenDisplayer displayer,
                @Nullable Level level,
                @Nullable LevelChunk clientChunk,
                @Nullable LevelChunk serverChunk
        ) {
            if (!GluonConfig.f3DebugInfo()) {
                return;
            }
            long skipped = GluonOcclusionEngine.getLastTickSkippedEntities();
            long totalTick = skipped + GluonOcclusionEngine.getLastTickProcessedEntities();
            displayer.addToGroup(GLUON_GROUP, String.format(
                    Locale.ROOT,
                    "[Gluon] Cull E: %d | BE: %d | P: %d | TickSkip: %d/%d | Worker: %dus | EBE: %s",
                    GluonOcclusionEngine.getLastFrameCulledEntities(),
                    GluonOcclusionEngine.getLastFrameCulledBlockEntities(),
                    GluonOcclusionEngine.getLastFrameCulledParticles(),
                    skipped,
                    totalTick,
                    GluonOcclusionEngine.getLastWorkerPassMicros(),
                    GluonEbeRuntime.getActiveBackend()
            ));
        }

        @Override
        public boolean isAllowed(boolean reducedDebugInfo) {
            return !reducedDebugInfo;
        }

        @Override
        public DebugEntryCategory category() {
            return GLUON_CATEGORY;
        }
    };

    private GluonClient() {}

    public static void init() {
        GluonStatusCommand.registerClientStatusProvider(
                GluonEbeRuntime::getActiveBackend,
                GluonClient::formatOcclusionStats
        );
    }

    public static String formatOcclusionStats() {
        return String.format(
                Locale.ROOT,
                "ent=%d(%d), be=%d(%d), part=%d(%d), tickSkip=%d/%d, worker=%dus",
                GluonOcclusionEngine.getLastFrameCulledEntities(),
                GluonOcclusionEngine.getTotalCulledEntities(),
                GluonOcclusionEngine.getLastFrameCulledBlockEntities(),
                GluonOcclusionEngine.getTotalCulledBlockEntities(),
                GluonOcclusionEngine.getLastFrameCulledParticles(),
                GluonOcclusionEngine.getTotalCulledParticles(),
                GluonOcclusionEngine.getLastTickSkippedEntities(),
                GluonOcclusionEngine.getLastTickSkippedEntities() + GluonOcclusionEngine.getLastTickProcessedEntities(),
                GluonOcclusionEngine.getLastWorkerPassMicros()
        );
    }
}
