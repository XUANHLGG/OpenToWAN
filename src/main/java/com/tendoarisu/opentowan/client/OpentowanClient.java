package com.tendoarisu.opentowan.client;

import com.tendoarisu.opentowan.config.OpenToWanConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class OpentowanClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        OpenToWanConfig.load();
        ClientTickEvents.END_CLIENT_TICK.register(OpenToWanAutomation::tick);
    }
}
