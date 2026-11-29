package net.ashpapi.gluon.neoforge;

import net.ashpapi.gluon.GluonMod;
import net.ashpapi.gluon.command.GluonStatusCommand;
import net.ashpapi.gluon.core.GluonTagEpoch;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

@Mod(GluonMod.MODID)
public final class GluonNeoForge {

    public GluonNeoForge() {
        GluonMod.init("NeoForge");
        NeoForge.EVENT_BUS.addListener(RegisterCommandsEvent.class, event -> GluonStatusCommand.registerServer(event.getDispatcher()));
        NeoForge.EVENT_BUS.addListener(TagsUpdatedEvent.class, event -> GluonTagEpoch.bump());
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, ServerStoppedEvent.class, event -> GluonMod.onServerStopped());
    }
}
