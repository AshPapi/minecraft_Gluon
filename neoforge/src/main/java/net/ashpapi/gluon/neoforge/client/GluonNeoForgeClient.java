package net.ashpapi.gluon.neoforge.client;

import net.ashpapi.gluon.GluonMod;
import net.ashpapi.gluon.client.GluonClient;
import net.ashpapi.gluon.command.GluonStatusCommand;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.client.gui.components.debug.DebugScreenProfile;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterDebugEntriesEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = GluonMod.MODID, dist = Dist.CLIENT)
public final class GluonNeoForgeClient {

    public GluonNeoForgeClient(IEventBus modBus) {
        GluonClient.init();
        modBus.addListener(RegisterDebugEntriesEvent.class, GluonNeoForgeClient::onRegisterDebugEntries);
        NeoForge.EVENT_BUS.addListener(GluonNeoForgeClient::onRegisterClientCommands);
    }

    private static void onRegisterDebugEntries(RegisterDebugEntriesEvent event) {
        event.register(GluonClient.GLUON_ENTRY_ID, GluonClient.GLUON_DEBUG_ENTRY);
        event.includeInProfile(
                GluonClient.GLUON_ENTRY_ID,
                DebugScreenProfile.DEFAULT,
                DebugScreenEntryStatus.IN_OVERLAY
        );
        event.includeInProfile(
                GluonClient.GLUON_ENTRY_ID,
                DebugScreenProfile.PERFORMANCE,
                DebugScreenEntryStatus.IN_OVERLAY
        );
    }

    private static void onRegisterClientCommands(RegisterClientCommandsEvent event) {
        GluonStatusCommand.registerClient(event.getDispatcher());
    }
}
