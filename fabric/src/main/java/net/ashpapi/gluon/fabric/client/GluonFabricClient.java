package net.ashpapi.gluon.fabric.client;

import net.ashpapi.gluon.client.GluonClient;
import net.ashpapi.gluon.command.GluonStatusCommand;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

public final class GluonFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        GluonClient.init();
        ClientCommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess) -> GluonStatusCommand.registerClientGeneric(
                        dispatcher,
                        FabricClientCommandSource::sendFeedback
                )
        );
    }
}
