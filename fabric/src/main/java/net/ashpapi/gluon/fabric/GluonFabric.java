package net.ashpapi.gluon.fabric;

import net.ashpapi.gluon.GluonMod;
import net.ashpapi.gluon.command.GluonStatusCommand;
import net.ashpapi.gluon.core.GluonTagEpoch;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.resources.Identifier;

public final class GluonFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        GluonMod.init("Fabric");
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, env) -> GluonStatusCommand.registerServer(dispatcher));
        CommonLifecycleEvents.TAGS_LOADED.register((registries, client) -> GluonTagEpoch.bump());

        Identifier latePhase = Identifier.fromNamespaceAndPath(GluonMod.MODID, "server_stopped_late");
        ServerLifecycleEvents.SERVER_STOPPED.addPhaseOrdering(Event.DEFAULT_PHASE, latePhase);
        ServerLifecycleEvents.SERVER_STOPPED.register(latePhase, server -> GluonMod.onServerStopped());
    }
}
